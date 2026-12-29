package com.example.pawcket;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class AddIncomeActivity extends AppCompatActivity {

    private EditText etAmount, etRemark;
    private TextView btnBack, btnConfirm, tabExpenses, tabTransfer;
    private GridLayout categoryGrid;

    private String selectedCategory = "Cash";

    private final int[] categoryBackgrounds = {
            R.drawable.bg_category_blue,
            R.drawable.bg_category_cream,
            R.drawable.bg_category_blue,
            R.drawable.bg_category_pink,
            R.drawable.bg_category_cream,
            R.drawable.bg_category_mint,
            R.drawable.bg_category_cream,
            R.drawable.bg_category_blue,
            R.drawable.bg_category_cream,
            R.drawable.bg_category_blue
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_income);

        etAmount = findViewById(R.id.etAmount);
        etRemark = findViewById(R.id.etRemark);
        btnBack = findViewById(R.id.btnBack);
        btnConfirm = findViewById(R.id.btnConfirm);
        tabExpenses = findViewById(R.id.tabExpenses);
        tabTransfer = findViewById(R.id.tabTransfer);
        categoryGrid = findViewById(R.id.categoryGrid);

        etAmount.setShowSoftInputOnFocus(false);

        btnBack.setOnClickListener(v -> finish());

        // سوئیچ به صفحه Expense
        if (tabExpenses != null) {
            tabExpenses.setOnClickListener(v -> {
                startActivity(new Intent(this, AddTransactionActivity.class));
                finish();
            });
        }

        if (tabTransfer != null) {
            tabTransfer.setOnClickListener(v -> finish());
        }

        setupCategories();
        setupKeypad();
    }

    private void setupCategories() {
        for (int i = 0; i < categoryGrid.getChildCount(); i++) {
            final int pos = i;
            View child = categoryGrid.getChildAt(i);
            if (!(child instanceof LinearLayout)) continue;
            LinearLayout item = (LinearLayout) child;
            TextView label = null;
            for (int j = 0; j < item.getChildCount(); j++) {
                if (item.getChildAt(j) instanceof TextView) {
                    label = (TextView) item.getChildAt(j);
                }
            }
            if (label == null) continue;
            final String name = label.getText().toString();

            item.setOnClickListener(v -> {
                selectedCategory = name;
                updateCategorySelection(pos);
            });
        }
        updateCategorySelection(0);
    }

    private void updateCategorySelection(int selectedPos) {
        for (int i = 0; i < categoryGrid.getChildCount(); i++) {
            View child = categoryGrid.getChildAt(i);
            if (!(child instanceof LinearLayout)) continue;
            LinearLayout item = (LinearLayout) child;
            TextView label = null;
            for (int j = 0; j < item.getChildCount(); j++) {
                if (item.getChildAt(j) instanceof TextView) {
                    label = (TextView) item.getChildAt(j);
                }
            }
            if (label == null) continue;

            if (i == selectedPos) {
                item.setBackgroundResource(R.drawable.bg_selected_tab);
                label.setTextColor(Color.WHITE);
            } else {
                int bg = i < categoryBackgrounds.length ? categoryBackgrounds[i] : R.drawable.bg_category_cream;
                item.setBackgroundResource(bg);
                label.setTextColor(Color.rgb(53, 32, 30));
            }
        }
    }

    private void setupKeypad() {
        int[] keys = {
                R.id.key1, R.id.key2, R.id.key3,
                R.id.key4, R.id.key5, R.id.key6,
                R.id.key7, R.id.key8, R.id.key9, R.id.key0
        };
        String[] digits = {"1", "2", "3", "4", "5", "6", "7", "8", "9", "0"};

        for (int i = 0; i < keys.length; i++) {
            View v = findViewById(keys[i]);
            final String d = digits[i];
            if (v != null) {
                v.setOnClickListener(view -> {
                    String cur = etAmount.getText().toString();
                    etAmount.setText(cur + d);
                    etAmount.setSelection(etAmount.getText().length());
                });
            }
        }

        View btnDecimal = findViewById(R.id.btnDecimal);
        if (btnDecimal != null) {
            btnDecimal.setOnClickListener(v -> {
                String cur = etAmount.getText().toString();
                if (!cur.contains(".")) {
                    etAmount.setText(cur.isEmpty() ? "0." : cur + ".");
                    etAmount.setSelection(etAmount.getText().length());
                }
            });
        }

        View btnDelete = findViewById(R.id.btnDelete);
        if (btnDelete != null) {
            btnDelete.setOnClickListener(v -> {
                String cur = etAmount.getText().toString();
                if (!cur.isEmpty()) {
                    String next = cur.substring(0, cur.length() - 1);
                    etAmount.setText(next);
                    etAmount.setSelection(next.length());
                }
            });
        }

        btnConfirm.setOnClickListener(v -> confirmIncome());
    }

    private void confirmIncome() {
        String amountStr = etAmount.getText().toString().trim();
        String remark = etRemark.getText().toString().trim();

        if (amountStr.isEmpty()) {
            etAmount.setError("Enter an amount");
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(amountStr);
        } catch (NumberFormatException e) {
            etAmount.setError("Invalid amount");
            return;
        }

        if (amount <= 0) {
            etAmount.setError("Amount must be greater than zero");
            return;
        }

        String title = remark.isEmpty() ? selectedCategory : (selectedCategory + " · " + remark);

        Intent data = new Intent();
        data.putExtra(AddTransactionActivity.EXTRA_TITLE, title);
        data.putExtra(AddTransactionActivity.EXTRA_TYPE, "income");
        data.putExtra(AddTransactionActivity.EXTRA_AMOUNT, amount);
        data.putExtra(AddTransactionActivity.EXTRA_TIME, System.currentTimeMillis());
        data.putExtra(AddTransactionActivity.EXTRA_REMARK, remark);

        setResult(RESULT_OK, data);
        finish();
    }
}