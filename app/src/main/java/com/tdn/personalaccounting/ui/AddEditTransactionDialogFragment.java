package com.tdn.personalaccounting.ui;

import android.app.DatePickerDialog;
import android.app.Dialog;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.DialogFragment;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.card.MaterialCardView;
import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.model.CategoryWithTranslation;
import com.tdn.personalaccounting.model.LedgerWithTranslation;
import com.tdn.personalaccounting.repository.AppDatabase;
import com.tdn.personalaccounting.repository.DatabaseClient;
import com.tdn.personalaccounting.repository.entity.Ledger;
import com.tdn.personalaccounting.repository.entity.TransactionType;
import com.tdn.personalaccounting.ui.ledger.SelectLedgerBottomSheet;
import com.tdn.personalaccounting.util.ChartColorUtils;
import com.tdn.personalaccounting.util.IconUtils;
import com.tdn.personalaccounting.util.ThemeUtils;
import com.tdn.personalaccounting.viewmodel.AddTransactionViewModel;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public class AddEditTransactionDialogFragment extends DialogFragment {

    private EditText amountInput, exchangeRateInput, descriptionInput;
    private TextView debitLedgerName, creditLedgerName, dateText, categoryName, currencyText, currencySymbol, dialogTitle;
    private TextView debitLedgerLabel, creditLedgerLabel, exchangeRateLabel, convertedAmountLabel, convertedAmountText;
    private ImageView debitIcon, creditIcon, categoryIcon;
    private View debitLedgerCard, creditLedgerCard, dateCard, categoryCard, currencyCard, exchangeRateContainer, convertedAmountContainer, btnCancel, btnConfirm, btnSyncRate;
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

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_dialog_add_edit_transaction, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(AddTransactionViewModel.class);

        initViews(view);
        setupClickListeners();
        setupObservers();

        if (getArguments() != null) {
            transactionId = getArguments().getLong("transactionId", -1);
            if (transactionId != -1) {
                dialogTitle.setText(R.string.edit_transaction);
                loadTransactionData();
            } else {
                viewModel.setTransactionType(currentType);
            }
        }
    }

    @Override
    public void onStart() {
        super.onStart();
        Dialog dialog = getDialog();
        if (dialog != null) {
            int width = WindowManager.LayoutParams.MATCH_PARENT;
            int height = WindowManager.LayoutParams.WRAP_CONTENT;
            dialog.getWindow().setLayout(width, height);
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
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
        currencyText = view.findViewById(R.id.currency_text);
        currencySymbol = view.findViewById(R.id.currency_symbol);
        dialogTitle = view.findViewById(R.id.dialog_title);

        exchangeRateInput = view.findViewById(R.id.exchange_rate_input);
        exchangeRateLabel = view.findViewById(R.id.exchange_rate_label);
        exchangeRateContainer = view.findViewById(R.id.exchange_rate_container);

        convertedAmountContainer = view.findViewById(R.id.converted_amount_container);
        convertedAmountLabel = view.findViewById(R.id.converted_amount_label);
        convertedAmountText = view.findViewById(R.id.converted_amount_text);

        debitIcon = view.findViewById(R.id.debit_icon);
        creditIcon = view.findViewById(R.id.credit_icon);
        categoryIcon = view.findViewById(R.id.category_icon);

        debitLedgerCard = view.findViewById(R.id.debit_ledger_card);
        creditLedgerCard = view.findViewById(R.id.credit_ledger_card);
        dateCard = view.findViewById(R.id.date_card);
        categoryCard = view.findViewById(R.id.category_card);
        currencyCard = view.findViewById(R.id.currency_card);
        btnCancel = view.findViewById(R.id.btn_cancel);
        btnConfirm = view.findViewById(R.id.btn_confirm);
        btnSyncRate = view.findViewById(R.id.btn_sync_rate);

        debitIconContainer = view.findViewById(R.id.debit_icon_container);
        creditIconContainer = view.findViewById(R.id.credit_icon_container);
        typeToggle = view.findViewById(R.id.transaction_type_toggle);

        typeToggle.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (isChecked) {
                if (checkedId == R.id.btn_type_expense) currentType = TransactionType.EXPENSE;
                else if (checkedId == R.id.btn_type_income) currentType = TransactionType.INCOME;
                else if (checkedId == R.id.btn_type_financial)
                    currentType = TransactionType.FINANCIAL;
                viewModel.setTransactionType(currentType);
                updateTypeUI();
                updateConfirmButtonState();
            }
        });

        amountInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                updateConfirmButtonState();
                updateConvertedAmountDisplay();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        if (exchangeRateInput != null) {
            exchangeRateInput.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                }

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                }

                @Override
                public void afterTextChanged(Editable s) {
                    try {
                        if (s.length() > 0) {
                            viewModel.setExchangeRate(new BigDecimal(s.toString()));
                            updateConvertedAmountDisplay();
                        }
                    } catch (NumberFormatException ignored) {
                    }
                }
            });
        }

        updateTypeUI();
        updateConfirmButtonState();
    }

    private void updateTypeUI() {
        if (currentType == TransactionType.FINANCIAL) {
            creditLedgerLabel.setText(getString(R.string.label_from_ledger));
            debitLedgerLabel.setText(getString(R.string.label_to_ledger));
        } else if (currentType == TransactionType.INCOME) {
            creditLedgerLabel.setText(getString(R.string.label_from_income_source));
            debitLedgerLabel.setText(getString(R.string.label_to_asset_ledger));
        } else {
            creditLedgerLabel.setText(getString(R.string.label_from_ledger));
            debitLedgerLabel.setText(getString(R.string.label_to_expense_category));
        }
    }

    private void updateConfirmButtonState() {
        if (btnConfirm == null) return;
        String amountStr = amountInput.getText().toString().trim();
        boolean isValid = false;
        try {
            if (!amountStr.isEmpty()) {
                double amount = Double.parseDouble(amountStr);
                isValid = amount > 0;
            }
        } catch (NumberFormatException ignored) {
        }

        if (isValid) {
            isValid = viewModel.getSelectedDebitLedger().getValue() != null && viewModel.getSelectedCreditLedger().getValue() != null;
        }

        btnConfirm.setEnabled(isValid);
        btnConfirm.setAlpha(isValid ? 1.0f : 0.5f);
    }

    private void setupClickListeners() {
        btnCancel.setOnClickListener(v -> dismiss());
        btnConfirm.setOnClickListener(v -> saveTransaction());
        if (btnSyncRate != null) {
            btnSyncRate.setOnClickListener(v -> viewModel.syncExchangeRate());
        }

        debitLedgerCard.setOnClickListener(v -> showLedgerSelection(true));
        creditLedgerCard.setOnClickListener(v -> showLedgerSelection(false));
        dateCard.setOnClickListener(v -> showDatePicker());
        categoryCard.setOnClickListener(v -> showCategorySelection());
        currencyCard.setOnClickListener(v -> showCurrencySelection());
    }

    private void setupObservers() {
        // Observe lists to keep LiveData active, allowing getValue() to work on clicks
        viewModel.getLedgerList().observe(getViewLifecycleOwner(), ledgers -> {
        });
        viewModel.getCategoryList().observe(getViewLifecycleOwner(), categories -> {
        });

        viewModel.getSelectedDebitLedger().observe(getViewLifecycleOwner(), awt -> {
            updateDebitLedgerUI(awt);
            updateConfirmButtonState();
        });
        viewModel.getSelectedCreditLedger().observe(getViewLifecycleOwner(), awt -> {
            updateCreditLedgerUI(awt);
            updateConfirmButtonState();
        });
        viewModel.getSelectedCategory().observe(getViewLifecycleOwner(), this::updateCategoryUI);
        viewModel.getSelectedDate().observe(getViewLifecycleOwner(), this::updateDateUI);
        viewModel.getSelectedCurrency().observe(getViewLifecycleOwner(), currency -> {
            if (currencyText != null) currencyText.setText(currency);
            if (currencySymbol != null) {
                currencySymbol.setText(com.tdn.personalaccounting.util.CurrencyUtils.getSymbol(currency));
            }
            updateExchangeRateVisibility(currency);
        });

        viewModel.getExchangeRate().observe(getViewLifecycleOwner(), rate -> {
            if (exchangeRateInput != null && rate != null) {
                String currentVal = exchangeRateInput.getText().toString();
                String newVal = rate.toPlainString();
                if (!currentVal.equals(newVal)) {
                    exchangeRateInput.setText(newVal);
                }
            }
        });

        viewModel.getValidationError().observe(getViewLifecycleOwner(), error -> {
            if (error != null) {
                Toast.makeText(requireContext(), error, Toast.LENGTH_LONG).show();
            }
        });

        viewModel.getTransactionSaved().observe(getViewLifecycleOwner(), saved -> {
            if (saved) {
                // Refresh all activity-scoped ViewModels to ensure global UI consistency
                ViewModelProvider activityProvider = new ViewModelProvider(requireActivity());
                try { activityProvider.get(com.tdn.personalaccounting.viewmodel.JournalViewModel.class).refresh(); } catch (Exception ignored) {}
                try { activityProvider.get(com.tdn.personalaccounting.viewmodel.BalanceSheetViewModel.class).refresh(); } catch (Exception ignored) {}
                try { activityProvider.get(com.tdn.personalaccounting.viewmodel.ProfitLossViewModel.class).refresh(); } catch (Exception ignored) {}
                try { activityProvider.get(com.tdn.personalaccounting.viewmodel.GeneralLedgerSummaryViewModel.class).refresh(); } catch (Exception ignored) {}

                hideKeyboard();
                dismiss();
            }
        });
    }

    private void hideKeyboard() {
        View view = getDialog() != null ? getDialog().getCurrentFocus() : null;
        if (view != null) {
            android.view.inputmethod.InputMethodManager imm = (android.view.inputmethod.InputMethodManager) requireContext().getSystemService(android.content.Context.INPUT_METHOD_SERVICE);
            imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
        }
    }

    private void updateDebitLedgerUI(LedgerWithTranslation awt) {
        if (awt != null) {
            debitLedgerName.setText(awt.translatedName);
            int color = ThemeUtils.getThemeColorForLedger(requireContext(), awt.ledger.getType());
            String svgPath = (awt.icon != null) ? awt.icon.getSvgPath() : null;
            int resId = (awt.icon != null) ? awt.icon.getResId() : R.drawable.ic_ledger_balance;
            debitIcon.setImageDrawable(IconUtils.getLedgerIcon(requireContext(), svgPath, resId, color));
            debitIcon.setImageTintList(ColorStateList.valueOf(color));
            debitIconContainer.setCardBackgroundColor(ChartColorUtils.getAlphaColor(color, 0.15f));
        } else {
            debitLedgerName.setText(R.string.choose_ledger);
            debitIcon.setImageResource(R.drawable.ic_payments);
            debitIcon.setImageTintList(ColorStateList.valueOf(ContextCompat.getColor(requireContext(), R.color.text_gray)));
            debitIconContainer.setCardBackgroundColor(ContextCompat.getColor(requireContext(), R.color.surface_container_low));
        }
    }

    private void updateCreditLedgerUI(LedgerWithTranslation awt) {
        if (awt != null) {
            creditLedgerName.setText(awt.translatedName);
            int color = ThemeUtils.getThemeColorForLedger(requireContext(), awt.ledger.getType());
            String svgPath = (awt.icon != null) ? awt.icon.getSvgPath() : null;
            int resId = (awt.icon != null) ? awt.icon.getResId() : R.drawable.ic_ledger_balance;
            creditIcon.setImageDrawable(IconUtils.getLedgerIcon(requireContext(), svgPath, resId, color));
            creditIcon.setImageTintList(ColorStateList.valueOf(color));
            creditIconContainer.setCardBackgroundColor(ChartColorUtils.getAlphaColor(color, 0.15f));
        } else {
            creditLedgerName.setText(R.string.choose_ledger);
            creditIcon.setImageResource(R.drawable.ic_payments);
            creditIcon.setImageTintList(ColorStateList.valueOf(ContextCompat.getColor(requireContext(), R.color.text_gray)));
            creditIconContainer.setCardBackgroundColor(ContextCompat.getColor(requireContext(), R.color.surface_container_low));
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

        if (today.get(Calendar.YEAR) == selected.get(Calendar.YEAR) && today.get(Calendar.DAY_OF_YEAR) == selected.get(Calendar.DAY_OF_YEAR)) {
            dateText.setText(R.string.label_today);
        } else {
            dateText.setText(sdf.format(date));
        }
    }

    private void showLedgerSelection(boolean isDebit) {
        List<LedgerWithTranslation> ledgers = viewModel.getLedgerList().getValue();
        if (ledgers == null || ledgers.isEmpty()) {
            Toast.makeText(requireContext(), R.string.msg_loading_ledgers, Toast.LENGTH_SHORT).show();
            return;
        }

        Ledger.LedgerType[] filterTypes = null;
        if (currentType == TransactionType.EXPENSE) {
            if (isDebit) {
                filterTypes = new Ledger.LedgerType[]{Ledger.LedgerType.EXPENSE};
            } else {
                filterTypes = new Ledger.LedgerType[]{Ledger.LedgerType.CURRENT_ASSET, Ledger.LedgerType.FIX_ASSET, Ledger.LedgerType.CURRENT_LIABILITY, Ledger.LedgerType.LONG_TERM_LIABILITY};
            }
        } else if (currentType == TransactionType.INCOME) {
            if (isDebit) {
                filterTypes = new Ledger.LedgerType[]{Ledger.LedgerType.CURRENT_ASSET, Ledger.LedgerType.FIX_ASSET};
            } else {
                filterTypes = new Ledger.LedgerType[]{Ledger.LedgerType.INCOME};
            }
        } else if (currentType == TransactionType.FINANCIAL) {
            if (isDebit) {
                filterTypes = new Ledger.LedgerType[]{Ledger.LedgerType.CURRENT_ASSET, Ledger.LedgerType.FIX_ASSET, Ledger.LedgerType.CURRENT_LIABILITY, Ledger.LedgerType.LONG_TERM_LIABILITY};
            } else {
                filterTypes = new Ledger.LedgerType[]{Ledger.LedgerType.CURRENT_ASSET, Ledger.LedgerType.FIX_ASSET, Ledger.LedgerType.CURRENT_LIABILITY, Ledger.LedgerType.LONG_TERM_LIABILITY};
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

    private void showCurrencySelection() {
        String currentCurrency = viewModel.getSelectedCurrency().getValue();
        if (currentCurrency == null) currentCurrency = "USD";

        com.tdn.personalaccounting.ui.settings.SelectCurrencyBottomSheet bottomSheet = com.tdn.personalaccounting.ui.settings.SelectCurrencyBottomSheet.newInstance(currentCurrency);
        bottomSheet.setListener(currencyCode -> {
            viewModel.selectCurrency(currencyCode);
        });
        bottomSheet.show(getChildFragmentManager(), "SELECT_CURRENCY");
    }

    private void showCategorySelection() {
        List<CategoryWithTranslation> categories = viewModel.getCategoryList().getValue();
        if (categories == null) {
            Toast.makeText(requireContext(), R.string.msg_loading_categories, Toast.LENGTH_SHORT).show();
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
                viewModel.addNewCategory(name, iconResName, com.tdn.personalaccounting.util.Constants.DEFAULT_CATEGORY_COLOR, translations);
            }
        });
        bottomSheet.show(getChildFragmentManager(), "SELECT_CATEGORY");
    }

    private void loadTransactionData() {
        DatabaseClient.getInstance(requireContext()).getAppDatabase().transactionDao().get(transactionId).observe(getViewLifecycleOwner(), t -> {
            if (t != null) {
                // Use originalAmount if available, fallback to journal entry amount
                BigDecimal originalAmount = t.transaction.getOriginalAmount();
                if (originalAmount == null || originalAmount.compareTo(BigDecimal.ZERO) == 0) {
                    originalAmount = t.journalEntries.get(0).getAmount();
                }
                amountInput.setText(originalAmount.toPlainString());

                descriptionInput.setText(t.transaction.getDescription());
                viewModel.selectDate(t.transaction.getDate());

                if (t.transaction.getCurrency() != null) {
                    viewModel.selectCurrency(t.transaction.getCurrency());

                    // The saved rate is Functional / Transaction. 
                    // We need to convert it to Display / Transaction for the UI.
                    BigDecimal savedRate = t.transaction.getExchangeRate();
                    if (savedRate != null) {
                        // Calculate UI rate relative to current reporting currency
                        android.content.SharedPreferences prefs = requireContext().getSharedPreferences(com.tdn.personalaccounting.util.Constants.GLOBAL_PREFS, android.content.Context.MODE_PRIVATE);
                        String displayCurrency = prefs.getString(com.tdn.personalaccounting.util.Constants.CURRENCY_KEY, "USD");

                        CompletableFuture.runAsync(() -> {
                            AppDatabase db = DatabaseClient.getInstance(requireContext()).getAppDatabase();
                            com.tdn.personalaccounting.repository.entity.ExchangeRate displayRateEntity = db.exchangeRateDao().getByCurrency(displayCurrency);
                            BigDecimal fToD = (displayRateEntity != null) ? displayRateEntity.getRate() : BigDecimal.ONE;

                            // UI Rate (Display/Trans) = Saved Rate (Functional/Trans) * (Display/Functional)
                            BigDecimal uiRate = savedRate.multiply(fToD).setScale(6, java.math.RoundingMode.HALF_UP);

                            new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> {
                                viewModel.setExchangeRate(uiRate);
                                updateConvertedAmountDisplay();
                            });
                        });
                    }
                }
                if (t.transaction.getType() != null) {
                    currentType = t.transaction.getType();
                    int checkedId = R.id.btn_type_expense;
                    if (currentType == TransactionType.INCOME) checkedId = R.id.btn_type_income;
                    else if (currentType == TransactionType.FINANCIAL)
                        checkedId = R.id.btn_type_financial;
                    typeToggle.check(checkedId);
                    viewModel.setTransactionType(currentType);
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
        String amountStr = amountInput.getText().toString().trim();
        String desc = descriptionInput.getText().toString();
        Date date = viewModel.getSelectedDate().getValue();

        String rateStr = exchangeRateInput != null ? exchangeRateInput.getText().toString().trim() : "1";
        BigDecimal rate = BigDecimal.ONE;
        try {
            if (!rateStr.isEmpty()) rate = new BigDecimal(rateStr);
        } catch (NumberFormatException ignored) {
        }

        if (amountStr.isEmpty()) {
            Toast.makeText(requireContext(), R.string.msg_enter_amount, Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double amount = Double.parseDouble(amountStr);
            if (amount <= 0) {
                Toast.makeText(requireContext(), R.string.msg_enter_valid_amount, Toast.LENGTH_SHORT).show();
                return;
            }
        } catch (NumberFormatException e) {
            Toast.makeText(requireContext(), R.string.msg_invalid_amount_format, Toast.LENGTH_SHORT).show();
            return;
        }

        if (viewModel.getSelectedDebitLedger().getValue() == null || viewModel.getSelectedCreditLedger().getValue() == null) {
            Toast.makeText(requireContext(), R.string.msg_select_both_ledgers, Toast.LENGTH_SHORT).show();
            return;
        }

        viewModel.setExchangeRate(rate);
        viewModel.saveTransaction(transactionId, desc, amountStr, date, currentType);
    }

    private void updateExchangeRateVisibility(String currency) {
        android.content.SharedPreferences prefs = requireContext().getSharedPreferences(com.tdn.personalaccounting.util.Constants.GLOBAL_PREFS, android.content.Context.MODE_PRIVATE);
        String displayCurrency = prefs.getString(com.tdn.personalaccounting.util.Constants.CURRENCY_KEY, "USD");

        if (exchangeRateContainer != null) {
            boolean isDifferent = !currency.equals(displayCurrency);
            exchangeRateContainer.setVisibility(isDifferent ? View.VISIBLE : View.GONE);
            if (convertedAmountContainer != null) {
                convertedAmountContainer.setVisibility(isDifferent ? View.VISIBLE : View.GONE);
            }

            if (isDifferent) {
                if (exchangeRateLabel != null) {
                    // Show rate: 1 Transaction = X Display
                    exchangeRateLabel.setText(String.format("1 %s = ? %s", currency, displayCurrency));
                }
                if (convertedAmountLabel != null) {
                    convertedAmountLabel.setText(getString(R.string.label_converted_to, displayCurrency));
                }
                updateConvertedAmountDisplay();
            }
        }
    }

    private void updateConvertedAmountDisplay() {
        if (convertedAmountText == null) return;

        String amountStr = amountInput.getText().toString().trim();
        BigDecimal uiRate = viewModel.getExchangeRate().getValue();

        if (amountStr.isEmpty() || uiRate == null || uiRate.compareTo(BigDecimal.ZERO) <= 0) {
            convertedAmountText.setText("0.00");
            return;
        }

        try {
            BigDecimal originalAmount = new BigDecimal(amountStr);
            // Converted (Display) = Amount (Trans) * Rate
            BigDecimal convertedInDisplay = originalAmount.multiply(uiRate);

            android.content.SharedPreferences prefs = requireContext().getSharedPreferences(com.tdn.personalaccounting.util.Constants.GLOBAL_PREFS, android.content.Context.MODE_PRIVATE);
            String displayCurrency = prefs.getString(com.tdn.personalaccounting.util.Constants.CURRENCY_KEY, "USD");

            convertedAmountText.setText(com.tdn.personalaccounting.util.CurrencyUtils.formatAmount(convertedInDisplay, displayCurrency));
        } catch (Exception ignored) {
            convertedAmountText.setText("0.00");
        }
    }

}
