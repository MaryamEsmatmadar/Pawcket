package com.example.pawcket;

import android.app.DatePickerDialog;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;

import java.util.Calendar;
import java.util.Locale;
import android.content.Intent;

public class AddTransactionActivity extends AppCompatActivity {

    public static final String EXTRA_TITLE = "extra_title";
    public static final String EXTRA_TYPE = "extra_type";
    public static final String EXTRA_AMOUNT = "extra_amount";
    public static final String EXTRA_TIME = "extra_time";
    public static final String EXTRA_REMARK = "extra_remark";

    private EditText etAmount, etRemark;

    private TextView tabExpenses, tabIncome, tabTransfer;
    private TextView btnBack, btnDate, btnLedger, btnAccount;
    private TextView btnReimburse, btnConfirm;

    private GridLayout categoryGrid;

    private String selectedCategory = "Food";
    private String selectedType = "Expenses";

    private boolean isNegative = false;
    private boolean isReimbursed = false;

    private String currentLedger = "Default ledger";
    private String currentAccount = "Cash";

    // Original category colors, in grid order
    private final int[] categoryBackgrounds = {
            R.drawable.bg_selected_tab,
            R.drawable.bg_category_cream,
            R.drawable.bg_category_blue,
            R.drawable.bg_category_pink,

            R.drawable.bg_category_cream,
            R.drawable.bg_category_mint,
            R.drawable.bg_category_cream,
            R.drawable.bg_category_blue,

            R.drawable.bg_category_cream,
            R.drawable.bg_category_blue,
            R.drawable.bg_category_lavender,
            R.drawable.bg_category_pink,

            R.drawable.bg_category_lavender,
            R.drawable.bg_category_pink,
            R.drawable.bg_category_cream,
            R.drawable.bg_category_mint,

            R.drawable.bg_category_mint,
            R.drawable.bg_category_pink,
            R.drawable.bg_category_pink,
            R.drawable.bg_category_cream
    };

    private Typeface nunitoRegular;
    private Typeface nunitoMedium;
    private Typeface nunitoBold;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_transaction);

//        initializeFonts();
        initializeViews();
//        applyNunitoToScreen(getWindow().getDecorView());

        setupTabs();
        setupCategories();
        setupKeypad();
        setupDetails();

        // Hide the system keyboard when using our custom keypad
        etAmount.setShowSoftInputOnFocus(false);
        etAmount.setInputType(
                android.text.InputType.TYPE_CLASS_NUMBER |
                        android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL |
                        android.text.InputType.TYPE_NUMBER_FLAG_SIGNED
        );

        etRemark.setShowSoftInputOnFocus(false);
    }

//    // ------------------------------------
//    // FONT SETUP
//    // ------------------------------------
//
//    private void initializeFonts() {
//        nunitoRegular = ResourcesCompat.getFont(this, R.font.nunito_regular);
//        nunitoMedium = ResourcesCompat.getFont(this, R.font.nunito_medium);
//        nunitoBold = ResourcesCompat.getFont(this, R.font.nunito_bold);
//    }
//
//    private void applyNunitoToScreen(View view) {
//
//        if (view instanceof TextView) {
//
//            TextView textView = (TextView) view;
//
//            Typeface oldTypeface = textView.getTypeface();
//
//            if (oldTypeface != null &&
//                    (oldTypeface.getStyle() & Typeface.BOLD) != 0) {
//                textView.setTypeface(nunitoBold);
//            } else {
//                textView.setTypeface(nunitoMedium);
//            }
//        }
//
//        if (view instanceof ViewGroup) {
//
//            ViewGroup group = (ViewGroup) view;
//
//            for (int i = 0; i < group.getChildCount(); i++) {
//                applyNunitoToScreen(group.getChildAt(i));
//            }
//        }
//    }

    // ------------------------------------
    // INITIALIZE VIEWS
    // ------------------------------------

    private void initializeViews() {

        etAmount = findViewById(R.id.etAmount);
        etRemark = findViewById(R.id.etRemark);

        tabExpenses = findViewById(R.id.tabExpenses);
        tabIncome = findViewById(R.id.tabIncome);
        tabTransfer = findViewById(R.id.tabTransfer);
        btnBack = findViewById(R.id.btnBack);
        btnDate = findViewById(R.id.btnDate);
        btnLedger = findViewById(R.id.btnLedger);
        btnAccount = findViewById(R.id.btnAccount);
        btnReimburse = findViewById(R.id.btnReimburse);

        btnConfirm = findViewById(R.id.btnConfirm);

        categoryGrid = findViewById(R.id.categoryGrid);
    }

    // ------------------------------------
    // TRANSACTION TABS
    // ------------------------------------

    private void setupTabs() {

        btnBack.setOnClickListener(v -> finish());

        tabExpenses.setOnClickListener(v ->
                selectTransactionType("Expenses"));

        tabIncome.setOnClickListener(v ->
                selectTransactionType("Income"));

        tabTransfer.setOnClickListener(v ->
                selectTransactionType("Transfer"));

        selectTransactionType("Expenses");

        tabIncome.setOnClickListener(v -> {
            Intent intent = new Intent();
            intent.putExtra("open_income", true);
            setResult(RESULT_OK, intent);
            finish();
        });
    }

    private void selectTransactionType(String type) {

        selectedType = type;

        TextView[] tabs = {
                tabExpenses,
                tabIncome,
                tabTransfer
        };

        String[] names = {
                "Expenses",
                "Income",
                "Transfer"
        };

        for (int i = 0; i < tabs.length; i++) {

            if (names[i].equals(type)) {

                tabs[i].setBackgroundResource(
                        R.drawable.bg_selected_tab
                );

                tabs[i].setTextColor(Color.WHITE);

            } else {

                tabs[i].setBackgroundColor(Color.TRANSPARENT);

                tabs[i].setTextColor(
                        Color.rgb(89, 68, 62)
                );
            }
        }

        // Update the heading when transaction type changes
        View root = findViewById(android.R.id.content);

        TextView heading = findHeading(root);

        if (heading != null) {

            if (type.equals("Expenses")) {
                heading.setText("What did you\nspend on today? ♡");
            } else if (type.equals("Income")) {
                heading.setText("What did you\nearn today? ♡");
            } else {
                heading.setText("What did you\ntransfer today? ♡");
            }
        }
    }

    private TextView findHeading(View view) {

        if (view instanceof TextView) {

            TextView text = (TextView) view;

            if (text.getText().toString().startsWith("What did you")) {
                return text;
            }
        }

        if (view instanceof ViewGroup) {

            ViewGroup group = (ViewGroup) view;

            for (int i = 0; i < group.getChildCount(); i++) {

                TextView result = findHeading(group.getChildAt(i));

                if (result != null) {
                    return result;
                }
            }
        }

        return null;
    }

    // ------------------------------------
    // CATEGORY SELECTION
    // ------------------------------------

    private void setupCategories() {

        for (int i = 0; i < categoryGrid.getChildCount(); i++) {

            final int position = i;

            View category = categoryGrid.getChildAt(i);

            TextView categoryName = getCategoryName(category);

            if (categoryName == null) continue;

            category.setOnClickListener(v -> {

                selectedCategory =
                        categoryName.getText().toString();

                updateSelectedCategory(position);

            });
        }

        updateSelectedCategory(0);
    }

    private TextView getCategoryName(View category) {

        if (!(category instanceof LinearLayout)) {
            return null;
        }

        LinearLayout layout = (LinearLayout) category;

        if (layout.getChildCount() == 0) {
            return null;
        }

        View lastChild =
                layout.getChildAt(layout.getChildCount() - 1);

        if (lastChild instanceof TextView) {
            return (TextView) lastChild;
        }

        return null;
    }

    private void updateSelectedCategory(int selectedPosition) {

        for (int i = 0; i < categoryGrid.getChildCount(); i++) {

            View category = categoryGrid.getChildAt(i);

            TextView name = getCategoryName(category);

            if (name == null) continue;

            if (i == selectedPosition) {

                category.setBackgroundResource(
                        R.drawable.bg_selected_tab
                );

                name.setTextColor(Color.WHITE);

            } else {

                category.setBackgroundResource(
                        categoryBackgrounds[i]
                );

                name.setTextColor(
                        Color.rgb(53, 32, 30)
                );
            }
        }
    }

    // ------------------------------------
    // CUSTOM NUMERIC KEYPAD
    // ------------------------------------

    private void setupKeypad() {

        int[] numberIds = {
                R.id.key1,
                R.id.key2,
                R.id.key3,
                R.id.key4,
                R.id.key5,
                R.id.key6,
                R.id.key7,
                R.id.key8,
                R.id.key9,
                R.id.key0
        };

        String[] numbers = {
                "1", "2", "3",
                "4", "5", "6",
                "7", "8", "9",
                "0"
        };

        for (int i = 0; i < numberIds.length; i++) {

            final String number = numbers[i];

            TextView key = findViewById(numberIds[i]);

            key.setOnClickListener(v ->
                    appendToAmount(number)
            );
        }

        // Decimal point
        findViewById(R.id.btnDecimal).setOnClickListener(v -> {

            String amount = etAmount.getText().toString();

            if (!amount.contains(".")) {

                if (amount.isEmpty()) {
                    appendToAmount("0.");
                } else {
                    appendToAmount(".");
                }
            }
        });

        // Delete last character
        findViewById(R.id.btnDelete).setOnClickListener(v -> {

            String amount = etAmount.getText().toString();

            if (!amount.isEmpty()) {

                amount = amount.substring(0, amount.length() - 1);

                etAmount.setText(amount);
                etAmount.setSelection(amount.length());
            }
        });

        // Positive amount
        findViewById(R.id.btnAdd).setOnClickListener(v -> {

            isNegative = false;
            updateAmountSign();

        });

        // Negative amount
        findViewById(R.id.btnSubtract).setOnClickListener(v -> {

            isNegative = !isNegative;
            updateAmountSign();

        });

        // Confirm
        btnConfirm.setOnClickListener(v -> confirmTransaction());
    }

    private void appendToAmount(String value) {

        String amount = etAmount.getText().toString();

        // Keep only one decimal point
        if (value.equals(".") && amount.contains(".")) {
            return;
        }

        amount += value;

        etAmount.setText(amount);
        etAmount.setSelection(amount.length());
    }

    private void updateAmountSign() {

        String amount = etAmount.getText().toString();

        if (amount.isEmpty()) return;

        if (isNegative && !amount.startsWith("-")) {
            amount = "-" + amount;
        } else if (!isNegative && amount.startsWith("-")) {
            amount = amount.substring(1);
        }

        etAmount.setText(amount);
        etAmount.setSelection(amount.length());
    }

    // ------------------------------------
    // DATE, LEDGER, ACCOUNT, REIMBURSEMENT
    // ------------------------------------

    private void setupDetails() {

        btnDate.setOnClickListener(v -> showDatePicker());

        btnLedger.setOnClickListener(v -> {

            currentLedger = currentLedger.equals("Default ledger")
                    ? "Personal ledger"
                    : "Default ledger";

            btnLedger.setText("▣   " + currentLedger);
        });

        btnAccount.setOnClickListener(v -> {

            currentAccount = currentAccount.equals("Cash")
                    ? "Bank"
                    : "Cash";

            btnAccount.setText("▣   " + currentAccount);
        });

        btnReimburse.setOnClickListener(v -> {

            isReimbursed = !isReimbursed;

            btnReimburse.setText(
                    isReimbursed
                            ? "✓   Reimbursed"
                            : "▣   Reimburse"
            );
        });
    }

    private void showDatePicker() {

        Calendar calendar = Calendar.getInstance();

        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, year, month, day) -> {

                    String date = String.format(
                            Locale.getDefault(),
                            "%02d/%02d/%04d",
                            day,
                            month + 1,
                            year
                    );

                    btnDate.setText("▣   " + date);

                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );

        dialog.show();
    }

    // ------------------------------------
    // CONFIRM TRANSACTION
    // ------------------------------------

    private void confirmTransaction() {
        String amount = etAmount.getText().toString().trim();
        String remark = etRemark.getText().toString().trim();

        if (amount.isEmpty() || amount.equals("-")) {
            etAmount.setError("Enter an amount");
            return;
        }

        double numericAmount;
        try {
            numericAmount = Double.parseDouble(amount);
        } catch (NumberFormatException e) {
            etAmount.setError("Invalid amount");
            return;
        }

        if (numericAmount == 0) {
            etAmount.setError("Amount must be greater than zero");
            return;
        }

        String normalizedType;
        if ("Income".equalsIgnoreCase(selectedType)) {
            normalizedType = "income";
        } else if ("Transfer".equalsIgnoreCase(selectedType)) {
            normalizedType = "transfer";
        } else {
            normalizedType = "expense";
        }

        String title = remark.isEmpty() ? selectedCategory : (selectedCategory + " · " + remark);
        long recordedAt = System.currentTimeMillis();

        Intent result = new Intent();
        result.putExtra(EXTRA_TITLE, title);
        result.putExtra(EXTRA_TYPE, normalizedType);
        result.putExtra(EXTRA_AMOUNT, Math.abs(numericAmount));
        result.putExtra(EXTRA_TIME, recordedAt);
        result.putExtra(EXTRA_REMARK, remark);

        setResult(RESULT_OK, result);
        finish();
    }
}
