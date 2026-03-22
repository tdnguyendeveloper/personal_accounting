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

import com.google.android.material.card.MaterialCardView;
import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.model.AccountWithTranslation;
import com.tdn.personalaccounting.repository.DatabaseClient;
import com.tdn.personalaccounting.repository.entity.Category;
import com.tdn.personalaccounting.ui.ledger.SelectAccountBottomSheet;
import com.tdn.personalaccounting.util.IconUtils;
import com.tdn.personalaccounting.viewmodel.AddTransactionViewModel;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AddEditTransactionDialogFragment extends DialogFragment {

    private EditText amountInput;
    private EditText descriptionInput;
    private TextView debitAccountName, creditAccountName, dateText, categoryName, dialogTitle;
    private ImageView debitIcon, creditIcon, categoryIcon;
    private View debitAccountCard, creditAccountCard, dateCard, categoryCard, btnRecord, btnClose, btnSave;
    private MaterialCardView debitIconContainer, creditIconContainer;

    private AddTransactionViewModel viewModel;
    private long transactionId = -1;
    private final Calendar calendar = Calendar.getInstance();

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
                dialogTitle.setText("Edit Transaction");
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
            // Removed R.style.DialogAnimation_SlideUp to fix build error
            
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
        debitAccountName = view.findViewById(R.id.debit_account_name);
        creditAccountName = view.findViewById(R.id.credit_account_name);
        dateText = view.findViewById(R.id.date_text);
        categoryName = view.findViewById(R.id.category_name);
        dialogTitle = view.findViewById(R.id.dialog_title);

        debitIcon = view.findViewById(R.id.debit_icon);
        creditIcon = view.findViewById(R.id.credit_icon);
        categoryIcon = view.findViewById(R.id.category_icon);

        debitAccountCard = view.findViewById(R.id.debit_account_card);
        creditAccountCard = view.findViewById(R.id.credit_account_card);
        dateCard = view.findViewById(R.id.date_card);
        categoryCard = view.findViewById(R.id.category_card);
        btnRecord = view.findViewById(R.id.btn_record);
        btnClose = view.findViewById(R.id.btn_close);
        btnSave = view.findViewById(R.id.btn_save);

        debitIconContainer = view.findViewById(R.id.debit_icon_container);
        creditIconContainer = view.findViewById(R.id.credit_icon_container);
    }

    private void setupClickListeners() {
        btnClose.setOnClickListener(v -> dismiss());
        btnSave.setOnClickListener(v -> saveTransaction());
        btnRecord.setOnClickListener(v -> saveTransaction());

        debitAccountCard.setOnClickListener(v -> showAccountSelection(true));
        creditAccountCard.setOnClickListener(v -> showAccountSelection(false));
        dateCard.setOnClickListener(v -> showDatePicker());
        categoryCard.setOnClickListener(v -> showCategorySelection());
    }

    private void setupObservers() {
        // Observe lists to keep LiveData active, allowing getValue() to work on clicks
        viewModel.getAccountList().observe(getViewLifecycleOwner(), accounts -> {});
        viewModel.getCategoryList().observe(getViewLifecycleOwner(), categories -> {});

        viewModel.getSelectedDebitAccount().observe(getViewLifecycleOwner(), this::updateDebitAccountUI);
        viewModel.getSelectedCreditAccount().observe(getViewLifecycleOwner(), this::updateCreditAccountUI);
        viewModel.getSelectedCategory().observe(getViewLifecycleOwner(), this::updateCategoryUI);
        viewModel.getSelectedDate().observe(getViewLifecycleOwner(), this::updateDateUI);

        viewModel.getTransactionSaved().observe(getViewLifecycleOwner(), saved -> {
            if (saved) {
                dismiss();
            }
        });
    }

    private void updateDebitAccountUI(AccountWithTranslation awt) {
        if (awt != null) {
            debitAccountName.setText(awt.translatedName);
            int color = getThemeColorForAccount(awt.account.getType());
            String svgPath = (awt.icon != null) ? awt.icon.getSvgPath() : null;
            int resId = (awt.icon != null) ? awt.icon.getResId() : R.drawable.ic_account_balance;
            debitIcon.setImageDrawable(IconUtils.getAccountIcon(requireContext(), svgPath, resId, color));
            debitIcon.setImageTintList(ColorStateList.valueOf(color));
            debitIconContainer.setCardBackgroundColor(getAlphaColor(color, 0.15f));
        }
    }

    private void updateCreditAccountUI(AccountWithTranslation awt) {
        if (awt != null) {
            creditAccountName.setText(awt.translatedName);
            int color = getThemeColorForAccount(awt.account.getType());
            String svgPath = (awt.icon != null) ? awt.icon.getSvgPath() : null;
            int resId = (awt.icon != null) ? awt.icon.getResId() : R.drawable.ic_account_balance;
            creditIcon.setImageDrawable(IconUtils.getAccountIcon(requireContext(), svgPath, resId, color));
            creditIcon.setImageTintList(ColorStateList.valueOf(color));
            creditIconContainer.setCardBackgroundColor(getAlphaColor(color, 0.15f));
        }
    }

    private void updateCategoryUI(Category category) {
        if (category != null) {
            categoryName.setText(category.getName());
            if (category.getColor() != null) {
                int color = Color.parseColor(category.getColor());
                categoryIcon.setImageTintList(ColorStateList.valueOf(color));
            }
        } else {
            categoryName.setText("Choose Category");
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

    private void showAccountSelection(boolean isDebit) {
        List<AccountWithTranslation> accounts = viewModel.getAccountList().getValue();
        if (accounts == null || accounts.isEmpty()) {
            Toast.makeText(requireContext(), "Loading accounts...", Toast.LENGTH_SHORT).show();
            return;
        }

        AccountWithTranslation current = isDebit ? viewModel.getSelectedDebitAccount().getValue() : viewModel.getSelectedCreditAccount().getValue();
        long currentId = current != null ? current.account.getId() : -1;

        SelectAccountBottomSheet bottomSheet = SelectAccountBottomSheet.newInstance(accounts, currentId);
        bottomSheet.setListener(awt -> {
            if (isDebit) viewModel.selectDebitAccount(awt);
            else viewModel.selectCreditAccount(awt);
        });
        bottomSheet.show(getChildFragmentManager(), "SELECT_ACCOUNT");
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
        List<Category> categories = viewModel.getCategoryList().getValue();
        if (categories == null || categories.isEmpty()) {
            Toast.makeText(requireContext(), "Loading categories...", Toast.LENGTH_SHORT).show();
            return;
        }

        Category current = viewModel.getSelectedCategory().getValue();
        long currentId = current != null ? current.getId() : -1;

        SelectCategoryBottomSheet bottomSheet = SelectCategoryBottomSheet.newInstance(categories, currentId);
        bottomSheet.setListener(viewModel::selectCategory);
        bottomSheet.show(getChildFragmentManager(), "SELECT_CATEGORY");
    }

    private void loadTransactionData() {
        DatabaseClient.getInstance(requireContext()).getAppDatabase().transactionDao().get(transactionId).observe(getViewLifecycleOwner(), t -> {
            if (t != null) {
                amountInput.setText(t.journalEntries.get(0).getAmount().toPlainString());
                descriptionInput.setText(t.transaction.getDescription());
                viewModel.selectDate(t.transaction.getDate());
                
                viewModel.getAccountList().observe(getViewLifecycleOwner(), accounts -> {
                    if (accounts != null) {
                        long debitId = -1, creditId = -1;
                        for (var je : t.journalEntries) {
                            if (je.getType() == com.tdn.personalaccounting.repository.entity.JournalEntry.EntryType.DEBIT) debitId = je.getAccountId();
                            else creditId = je.getAccountId();
                        }
                        for (AccountWithTranslation awt : accounts) {
                            if (awt.account.getId() == debitId) viewModel.selectDebitAccount(awt);
                            if (awt.account.getId() == creditId) viewModel.selectCreditAccount(awt);
                        }
                    }
                });

                if (t.transaction.getCategoryId() != null) {
                    viewModel.getCategoryList().observe(getViewLifecycleOwner(), categories -> {
                        if (categories != null) {
                            for (Category cat : categories) {
                                if (cat.getId() == t.transaction.getCategoryId()) {
                                    viewModel.selectCategory(cat);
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

        if (viewModel.getSelectedDebitAccount().getValue() == null || viewModel.getSelectedCreditAccount().getValue() == null) {
            Toast.makeText(requireContext(), "Please select both accounts", Toast.LENGTH_SHORT).show();
            return;
        }

        viewModel.saveTransaction(transactionId, desc, amountStr, date);
    }

    private int getThemeColorForAccount(com.tdn.personalaccounting.repository.entity.Account.AccountType type) {
        switch (type) {
            case CURRENT_ASSET: case FIX_ASSET: case EQUITY:
                return ContextCompat.getColor(requireContext(), R.color.color_assets);
            case CURRENT_LIABILITY: case LONG_TERM_LIABILITY:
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
