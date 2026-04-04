package com.tdn.personalaccounting.ui;

import android.app.DatePickerDialog;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.DialogFragment;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.card.MaterialCardView;
import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.model.LedgerWithTranslation;
import com.tdn.personalaccounting.model.CategoryWithTranslation;
import com.tdn.personalaccounting.repository.DatabaseClient;
import com.tdn.personalaccounting.repository.entity.Ledger;
import com.tdn.personalaccounting.repository.entity.TransactionType;
import com.tdn.personalaccounting.ui.ledger.SelectLedgerBottomSheet;
import com.tdn.personalaccounting.util.IconUtils;
import com.tdn.personalaccounting.viewmodel.AddTransactionViewModel;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class AddEditTransactionDialogFragment extends DialogFragment {

    private EditText amountInput;
    private EditText descriptionInput;
    private TextView debitLedgerName, creditLedgerName, dateText, categoryName, dialogTitle;
    private TextView debitLedgerLabel, creditLedgerLabel;
    private ImageView debitIcon, creditIcon, categoryIcon;
    private View debitLedgerCard, creditLedgerCard, dateCard, categoryCard, btnCancel, btnConfirm;
    private MaterialCardView debitIconContainer, creditIconContainer;
    private MaterialButtonToggleGroup typeToggle;

    private AddTransactionViewModel viewModel;
    private long transactionId = -1;
    private final Calendar calendar = Calendar.getInstance();
    private TransactionType currentType = TransactionType.EXPENSE;

    public static AddEditTransactionDialogFragment newInstance(long transactionId) {
        AddEditTransactionDialogFragment fragment = new AddEditTransactionDialogFragment();
        Bundle args = new Bundle();
        args.putLong("transactionId", transactionId);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(DialogFragment.STYLE_NORMAL, R.style.FullScreenDialog);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_dialog_add_edit_transaction, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Fix collision with status bar by applying top padding equal to status bar height
        ViewCompat.setOnApplyWindowInsetsListener(view, (v, insets) -> {
            int statusBarHeight = insets.getInsets(WindowInsetsCompat.Type.statusBars()).top;
            v.setPadding(0, statusBarHeight, 0, 0);
            return insets;
        });

        viewModel = new ViewModelProvider(this).get(AddTransactionViewModel.class);

        initViews(view);
        setupClickListeners();
        setupObservers();

        if (getArguments() != null) {
            transactionId = getArguments().getLong("transactionId", -1);
            if (transactionId != -1) {
                dialogTitle.setText(R.string.edit_transaction);
                loadTransactionData();
            }
        }
    }

    @Override
    public void onStart() {
        super.onStart();
        Window window = getDialog() != null ? getDialog().getWindow() : null;
        if (window != null) {
            window.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT);

            // Ensure content doesn't collide with status bar
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            window.setStatusBarColor(Color.TRANSPARENT);

            View decorView = window.getDecorView();
            int flags = decorView.getSystemUiVisibility();
            flags |= View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN;
            // Dark icons for status bar
            flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            decorView.setSystemUiVisibility(flags);
        }
    }

    private void initViews(View view) {
        amountInput = view.findViewById(R.id.amount_input);
        descriptionInput = view.findViewById(R.id.description_input);
        debitLedgerName = view.findViewById(R.id.debit_ledger_name);
        creditLedgerName = view.findViewById(R.id.credit_ledger_name);
        debitLedgerLabel = view.findViewById(R.id.debit_ledger_label);
        creditLedgerLabel = view.findViewById(R.id.credit_ledger_label);
        dateText = view.findViewById(R.id.date_text);
        categoryName = view.findViewById(R.id.category_name);
        dialogTitle = view.findViewById(R.id.dialog_title);

        debitIcon = view.findViewById(R.id.debit_icon);
        creditIcon = view.findViewById(R.id.credit_icon);
        categoryIcon = view.findViewById(R.id.category_icon);

        debitLedgerCard = view.findViewById(R.id.debit_ledger_card);
        creditLedgerCard = view.findViewById(R.id.credit_ledger_card);
        dateCard = view.findViewById(R.id.date_card);
        categoryCard = view.findViewById(R.id.category_card);
        btnCancel = view.findViewById(R.id.btn_cancel);
        btnConfirm = view.findViewById(R.id.btn_confirm);

        debitIconContainer = view.findViewById(R.id.debit_icon_container);
        creditIconContainer = view.findViewById(R.id.credit_icon_container);
        typeToggle = view.findViewById(R.id.transaction_type_toggle);

        // Remove placeholder/hint on focus
        View.OnFocusChangeListener focusListener = (v, hasFocus) -> {
            EditText et = (EditText) v;
            if (hasFocus) {
                et.setTag(et.getHint());
                et.setHint("");
            } else {
                Object hint = et.getTag();
                if (hint != null) et.setHint(hint.toString());
            }
        };
        amountInput.setOnFocusChangeListener(focusListener);
        descriptionInput.setOnFocusChangeListener(focusListener);

        typeToggle.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (isChecked) {
                if (checkedId == R.id.btn_type_expense) currentType = TransactionType.EXPENSE;
                else if (checkedId == R.id.btn_type_income) currentType = TransactionType.INCOME;
                else if (checkedId == R.id.btn_type_transfer)
                    currentType = TransactionType.TRANSFER;
                updateTypeUI();
            }
        });
        updateTypeUI();
    }

    private void updateTypeUI() {
        if (currentType == TransactionType.TRANSFER) {
            creditLedgerLabel.setText(getString(R.string.label_from_ledger));
            debitLedgerLabel.setText(getString(R.string.label_to_asset_liab_ledger));
        } else if (currentType == TransactionType.INCOME) {
            creditLedgerLabel.setText(getString(R.string.label_from_income_source));
            debitLedgerLabel.setText(getString(R.string.label_to_asset_ledger));
        } else {
            creditLedgerLabel.setText(getString(R.string.label_from_asset_liab_ledger));
            debitLedgerLabel.setText(getString(R.string.label_to_expense_category));
        }
    }

    private void setupClickListeners() {
        btnCancel.setOnClickListener(v -> dismiss());
        btnConfirm.setOnClickListener(v -> saveTransaction());

        debitLedgerCard.setOnClickListener(v -> showLedgerSelection(true));
        creditLedgerCard.setOnClickListener(v -> showLedgerSelection(false));
        dateCard.setOnClickListener(v -> showDatePicker());
        categoryCard.setOnClickListener(v -> showCategorySelection());
    }

    private void setupObservers() {
        // Observe lists to keep LiveData active, allowing getValue() to work on clicks
        viewModel.getLedgerList().observe(getViewLifecycleOwner(), ledgers -> {
        });
        viewModel.getCategoryList().observe(getViewLifecycleOwner(), categories -> {
        });

        viewModel.getSelectedDebitLedger().observe(getViewLifecycleOwner(), this::updateDebitLedgerUI);
        viewModel.getSelectedCreditLedger().observe(getViewLifecycleOwner(), this::updateCreditLedgerUI);
        viewModel.getSelectedCategory().observe(getViewLifecycleOwner(), this::updateCategoryUI);
        viewModel.getSelectedDate().observe(getViewLifecycleOwner(), this::updateDateUI);

        viewModel.getTransactionSaved().observe(getViewLifecycleOwner(), saved -> {
            if (saved) {
                dismiss();
            }
        });
    }

    private void updateDebitLedgerUI(LedgerWithTranslation awt) {
        if (awt != null) {
            debitLedgerName.setText(awt.translatedName);
            int color = getThemeColorForLedger(awt.ledger.getType());
            String svgPath = (awt.icon != null) ? awt.icon.getSvgPath() : null;
            int resId = (awt.icon != null) ? awt.icon.getResId() : R.drawable.ic_ledger_balance;
            debitIcon.setImageDrawable(IconUtils.getLedgerIcon(requireContext(), svgPath, resId, color));
            debitIcon.setImageTintList(ColorStateList.valueOf(color));
            debitIconContainer.setCardBackgroundColor(getAlphaColor(color, 0.15f));
        }
    }

    private void updateCreditLedgerUI(LedgerWithTranslation awt) {
        if (awt != null) {
            creditLedgerName.setText(awt.translatedName);
            int color = getThemeColorForLedger(awt.ledger.getType());
            String svgPath = (awt.icon != null) ? awt.icon.getSvgPath() : null;
            int resId = (awt.icon != null) ? awt.icon.getResId() : R.drawable.ic_ledger_balance;
            creditIcon.setImageDrawable(IconUtils.getLedgerIcon(requireContext(), svgPath, resId, color));
            creditIcon.setImageTintList(ColorStateList.valueOf(color));
            creditIconContainer.setCardBackgroundColor(getAlphaColor(color, 0.15f));
        }
    }

    private void updateCategoryUI(CategoryWithTranslation cwt) {
        if (cwt != null) {
            String name = (cwt.translatedName != null && !cwt.translatedName.isEmpty()) ? cwt.translatedName : cwt.category.getName();
            categoryName.setText(name);
            if (cwt.category.getColor() != null) {
                int color = Color.parseColor(cwt.category.getColor());
                categoryIcon.setImageTintList(ColorStateList.valueOf(color));
            }
        } else {
            categoryName.setText(R.string.choose_category);
            categoryIcon.setImageTintList(ColorStateList.valueOf(ContextCompat.getColor(requireContext(), R.color.on_surface)));
        }
    }

    private void updateDateUI(Date date) {
        SimpleDateFormat sdf = new SimpleDateFormat("MMM d, yyyy", Locale.getDefault());
        Calendar today = Calendar.getInstance();
        Calendar selected = Calendar.getInstance();
        selected.setTime(date);

        if (today.get(Calendar.YEAR) == selected.get(Calendar.YEAR) &&
                today.get(Calendar.DAY_OF_YEAR) == selected.get(Calendar.DAY_OF_YEAR)) {
            dateText.setText("Today");
        } else {
            dateText.setText(sdf.format(date));
        }
    }

    private void showLedgerSelection(boolean isDebit) {
        List<LedgerWithTranslation> ledgers = viewModel.getLedgerList().getValue();
        if (ledgers == null || ledgers.isEmpty()) {
            Toast.makeText(requireContext(), "Loading ledgers...", Toast.LENGTH_SHORT).show();
            return;
        }

        Ledger.LedgerType[] filterTypes = null;
        if (currentType == TransactionType.EXPENSE) {
            if (isDebit) { // To (Debit)
                filterTypes = new Ledger.LedgerType[]{Ledger.LedgerType.EXPENSE};
            } else { // From (Credit)
                filterTypes = new Ledger.LedgerType[]{Ledger.LedgerType.CURRENT_ASSET, Ledger.LedgerType.FIX_ASSET, Ledger.LedgerType.CURRENT_LIABILITY, Ledger.LedgerType.LONG_TERM_LIABILITY};
            }
        } else if (currentType == TransactionType.INCOME) {
            if (isDebit) { // To (Debit)
                filterTypes = new Ledger.LedgerType[]{Ledger.LedgerType.CURRENT_ASSET, Ledger.LedgerType.FIX_ASSET};
            } else { // From (Credit)
                filterTypes = new Ledger.LedgerType[]{Ledger.LedgerType.INCOME};
            }
        } else if (currentType == TransactionType.TRANSFER) {
            if (isDebit) { // To (Debit)
                filterTypes = new Ledger.LedgerType[]{Ledger.LedgerType.CURRENT_ASSET, Ledger.LedgerType.FIX_ASSET, Ledger.LedgerType.CURRENT_LIABILITY, Ledger.LedgerType.LONG_TERM_LIABILITY};
            } else { // From (Credit)
                filterTypes = new Ledger.LedgerType[]{Ledger.LedgerType.CURRENT_ASSET, Ledger.LedgerType.FIX_ASSET};
            }
        }

        LedgerWithTranslation current = isDebit ? viewModel.getSelectedDebitLedger().getValue() : viewModel.getSelectedCreditLedger().getValue();
        long currentId = current != null ? current.ledger.getId() : -1;

        SelectLedgerBottomSheet bottomSheet = SelectLedgerBottomSheet.newInstance(ledgers, currentId, filterTypes);
        bottomSheet.setListener(awt -> {
            if (isDebit) viewModel.selectDebitLedger(awt);
            else viewModel.selectCreditLedger(awt);
        });
        bottomSheet.show(getChildFragmentManager(), "SELECT_LEDGER");
    }

    private void showDatePicker() {
        Date current = viewModel.getSelectedDate().getValue();
        if (current != null) calendar.setTime(current);

        new DatePickerDialog(requireContext(), (view, year, month, dayOfMonth) -> {
            calendar.set(Calendar.YEAR, year);
            calendar.set(Calendar.MONTH, month);
            calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
            viewModel.selectDate(calendar.getTime());
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void showCategorySelection() {
        List<CategoryWithTranslation> categories = viewModel.getCategoryList().getValue();
        if (categories == null) {
            Toast.makeText(requireContext(), "Loading categories...", Toast.LENGTH_SHORT).show();
            return;
        }

        CategoryWithTranslation current = viewModel.getSelectedCategory().getValue();
        long currentId = current != null ? current.category.getId() : -1;

        SelectCategoryBottomSheet bottomSheet = SelectCategoryBottomSheet.newInstance(categories, currentId);
        bottomSheet.setListener(new SelectCategoryBottomSheet.OnCategorySelectedListener() {
            @Override
            public void onCategorySelected(CategoryWithTranslation category) {
                viewModel.selectCategory(category);
            }

            @Override
            public void onAddCategoryRequested(String name, String iconResName, Map<String, String> translations) {
                viewModel.addNewCategory(name, iconResName, "#006b47", translations);
            }
        });
        bottomSheet.show(getChildFragmentManager(), "SELECT_CATEGORY");
    }

    private void loadTransactionData() {
        DatabaseClient.getInstance(requireContext()).getAppDatabase().transactionDao().get(transactionId).observe(getViewLifecycleOwner(), t -> {
            if (t != null) {
                amountInput.setText(t.journalEntries.get(0).getAmount().toPlainString());
                descriptionInput.setText(t.transaction.getDescription());
                viewModel.selectDate(t.transaction.getDate());
                if (t.transaction.getType() != null) {
                    currentType = t.transaction.getType();
                    int checkedId = R.id.btn_type_expense;
                    if (currentType == TransactionType.INCOME) checkedId = R.id.btn_type_income;
                    else if (currentType == TransactionType.TRANSFER)
                        checkedId = R.id.btn_type_transfer;
                    typeToggle.check(checkedId);
                }

                viewModel.getLedgerList().observe(getViewLifecycleOwner(), ledgers -> {
                    if (ledgers != null) {
                        long debitId = -1, creditId = -1;
                        for (var je : t.journalEntries) {
                            if (je.getType() == com.tdn.personalaccounting.repository.entity.JournalEntry.EntryType.DEBIT)
                                debitId = je.getLedgerId();
                            else creditId = je.getLedgerId();
                        }
                        for (LedgerWithTranslation awt : ledgers) {
                            if (awt.ledger.getId() == debitId) viewModel.selectDebitLedger(awt);
                            if (awt.ledger.getId() == creditId) viewModel.selectCreditLedger(awt);
                        }
                    }
                });

                if (t.transaction.getCategoryId() != null) {
                    viewModel.getCategoryList().observe(getViewLifecycleOwner(), categories -> {
                        if (categories != null) {
                            for (CategoryWithTranslation cwt : categories) {
                                if (cwt.category.getId() == t.transaction.getCategoryId()) {
                                    viewModel.selectCategory(cwt);
                                    break;
                                }
                            }
                        }
                    });
                }
            }
        });
    }

    private void saveTransaction() {
        String amountStr = amountInput.getText().toString();
        String desc = descriptionInput.getText().toString();
        Date date = viewModel.getSelectedDate().getValue();

        if (amountStr.isEmpty()) {
            Toast.makeText(requireContext(), "Please enter an amount", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double amount = Double.parseDouble(amountStr);
            if (amount <= 0) {
                Toast.makeText(requireContext(), "Please enter a valid amount", Toast.LENGTH_SHORT).show();
                return;
            }
        } catch (NumberFormatException e) {
            Toast.makeText(requireContext(), "Invalid amount format", Toast.LENGTH_SHORT).show();
            return;
        }

        if (viewModel.getSelectedDebitLedger().getValue() == null || viewModel.getSelectedCreditLedger().getValue() == null) {
            Toast.makeText(requireContext(), "Please select both ledgers", Toast.LENGTH_SHORT).show();
            return;
        }

        viewModel.saveTransaction(transactionId, desc, amountStr, date, currentType);
    }

    private int getThemeColorForLedger(Ledger.LedgerType type) {
        switch (type) {
            case CURRENT_ASSET:
            case FIX_ASSET:
            case EQUITY:
                return ContextCompat.getColor(requireContext(), R.color.color_assets);
            case CURRENT_LIABILITY:
            case LONG_TERM_LIABILITY:
                return ContextCompat.getColor(requireContext(), R.color.color_liabilities);
            case INCOME:
                return ContextCompat.getColor(requireContext(), R.color.color_income);
            case EXPENSE:
                return ContextCompat.getColor(requireContext(), R.color.color_expenses);
            default:
                return ContextCompat.getColor(requireContext(), R.color.primary);
        }
    }

    private int getAlphaColor(int color, float alpha) {
        return Color.argb(Math.round(Color.alpha(color) * alpha), Color.red(color), Color.green(color), Color.blue(color));
    }
}
