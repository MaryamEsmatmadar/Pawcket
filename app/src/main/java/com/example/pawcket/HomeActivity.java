package com.example.pawcket;

import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class HomeActivity extends AppCompatActivity {
    private static final String DATA_PREFS = "PawcketData";
    private static final String KEY_TRANSACTIONS = "transactions_json";
    private static final String KEY_BUDGET = "monthly_budget";
    private static final String KEY_SELECTED_LEDGER = "selected_ledger";
    private String selectedLedger = "all"; // "all" یا "default"

    private FrameLayout pageContainer;
    private View homeContent;
    private LinearLayout navHome, navRecord, navMeow, navBudget, navSettings;

    private final ArrayList<Transaction> transactions = new ArrayList<>();
    private final DecimalFormat moneyFormat = new DecimalFormat("#,##0.##");
    private final SimpleDateFormat timeFormat = new SimpleDateFormat("MMM dd, HH:mm", Locale.ENGLISH);
    private ActivityResultLauncher<Intent> addTransactionLauncher;

    private int selectedTab = 0;


    private static class Transaction {
        String title, type;
        double amount;
        long time;

        Transaction(String title, String type, double amount, long time) {
            this.title = title;
            this.type = type;
            this.amount = amount;
            this.time = time;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        pageContainer = findViewById(R.id.pageContainer);
        homeContent = findViewById(R.id.homeContent);
        navHome = findViewById(R.id.navHome);
        navRecord = findViewById(R.id.navRecord);
        navMeow = findViewById(R.id.navMeow);
        navBudget = findViewById(R.id.navBudget);
        navSettings = findViewById(R.id.navSettings);

        addTransactionLauncher =
                registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Intent data = result.getData();
                        if (data.getBooleanExtra("open_income", false)) {
                            addTransactionLauncher.launch(new Intent(HomeActivity.this, AddIncomeActivity.class));
                            return;
                        }
                        String title = data.getStringExtra(AddTransactionActivity.EXTRA_TITLE);
                        String type = data.getStringExtra(AddTransactionActivity.EXTRA_TYPE);
                        double amount = data.getDoubleExtra(AddTransactionActivity.EXTRA_AMOUNT, 0);
                        long time = data.getLongExtra(AddTransactionActivity.EXTRA_TIME, System.currentTimeMillis());

                        if (title == null || title.trim().isEmpty()) {
                            title = "expense".equals(type) ? "Expense" : "Income";
                        }
                        if (type == null || type.trim().isEmpty()) {
                            type = "expense";
                        }

                        if (amount > 0) {
                            transactions.add(new Transaction(title, type, amount, time));
                            saveTransactions();
                            showTab(0);
                        }
                    }
                });

        loadTransactions();

        navHome.setOnClickListener(v -> showTab(0));
        navRecord.setOnClickListener(v -> showTab(1));
        navMeow.setOnClickListener(v -> showTab(2));
        navBudget.setOnClickListener(v -> showTab(3));
        navSettings.setOnClickListener(v -> showTab(4));

        showTab(0);
    }

    private void showTab(int tab) {
        selectedTab = tab;
        pageContainer.removeAllViews();

        switch (tab) {
            case 0:
                if (homeContent != null) {
                    if (homeContent.getParent() instanceof ViewGroup) {
                        ((ViewGroup) homeContent.getParent()).removeView(homeContent);
                    }
                    pageContainer.addView(homeContent);
                    bindHome(homeContent);
                }
                break;
            case 1:
                showRecords();
                break;
            case 2:
                showMeow();
                break;
            case 3:
                showBudget();
                break;
            default:
                showSettings();
                break;
        }

        int[] ids = {R.id.navHome, R.id.navRecord, R.id.navMeow, R.id.navBudget, R.id.navSettings};
        int[] indicatorIds = {
                R.id.navHomeIndicator,
                R.id.navRecordIndicator,
                R.id.navMeowIndicator,
                R.id.navBudgetIndicator,
                R.id.navSettingsIndicator
        };

        for (int i = 0; i < ids.length; i++) {
            LinearLayout item = findViewById(ids[i]);
            if (item == null) continue;
            if (item.getChildCount() > 1 && item.getChildAt(1) instanceof TextView) {
                TextView label = (TextView) item.getChildAt(1);
                label.setTextColor(i == tab ? getColor(R.color.pink) : getColor(R.color.text_gray));
            }
            View indicator = findViewById(indicatorIds[i]);
            if (indicator != null) indicator.setVisibility(i == tab ? View.VISIBLE : View.GONE);
        }
    }

    private void bindHome(View root) {

        if (root == null) return;

        TextView month = root.findViewById(R.id.tvHomeMonth);
        if (month != null) {
            String monthName = new SimpleDateFormat("MMM", Locale.getDefault()).format(Calendar.getInstance().getTime());
            month.setText(monthName + " · Expenses");
        }

        TextView expenseTv = root.findViewById(R.id.tvExpenseTotal);
        if (expenseTv != null) expenseTv.setText(moneyFormat.format(total("expense")));

        TextView incomeTv = root.findViewById(R.id.tvIncomeTotal);
        if (incomeTv != null) incomeTv.setText(moneyFormat.format(total("income")));

        View addBtn = findViewById(R.id.btnAddTransaction);
        if (addBtn != null) {
            addBtn.setOnClickListener(v -> {
                Intent intent = new Intent(HomeActivity.this, AddTransactionActivity.class);
                addTransactionLauncher.launch(intent);
            });
        }

        View notifications = root.findViewById(R.id.btnNotifications);
        if (notifications != null)
            notifications.setOnClickListener(v -> Toast.makeText(this, "No new notifications", Toast.LENGTH_SHORT).show());

        View ledgers = root.findViewById(R.id.btnAllLedgers);
        TextView ledgerLabel = root.findViewById(R.id.tvSelectedLedger);
        if (ledgerLabel != null) {
            ledgerLabel.setText("default".equals(selectedLedger) ? "Default Ledger" : "All Ledgers");
        }

        if (ledgers != null) {
            ledgers.setOnClickListener(v -> showLedgerMenu(v, ledgerLabel));
        }

        int[] shortcuts = {
                R.id.shortcutLedger,
                R.id.shortcutRecurring,
                R.id.shortcutCategory,
                R.id.shortcutReimburse,
                R.id.shortcutBookmarks
        };
        for (int id : shortcuts) {
            View v = root.findViewById(id);
            if (v != null) v.setOnClickListener(view -> showTab(1));
        }

        LinearLayout chartHost = root.findViewById(R.id.chartHost);
        if (chartHost != null) {
            chartHost.removeAllViews();
            chartHost.addView(
                    new MonthlyChartView(this),
                    new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT)
            );
        }

        View seeAll = root.findViewById(R.id.btnSeeAllActivity);
        if (seeAll != null) seeAll.setOnClickListener(v -> showTab(1));

        bindRecentTransactions(root);
    }

    private void showLedgerMenu(View anchor, TextView ledgerLabel) {
        View popupView = getLayoutInflater().inflate(R.layout.popup_ledger_menu, null, false);

        android.widget.PopupWindow popupWindow = new android.widget.PopupWindow(
                popupView,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                true
        );
        popupWindow.setElevation(12f);
        popupWindow.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT));
        popupWindow.setOutsideTouchable(true);

        View optAll = popupView.findViewById(R.id.optionAllLedgers);
        View optDefault = popupView.findViewById(R.id.optionDefaultLedger);
        TextView tvAll = popupView.findViewById(R.id.tvOptionAllLedgers);
        TextView tvDefault = popupView.findViewById(R.id.tvOptionDefaultLedger);
        View checkAll = popupView.findViewById(R.id.checkAllLedgers);
        View checkDefault = popupView.findViewById(R.id.checkDefaultLedger);

        boolean isDefault = "default".equals(selectedLedger);
        checkAll.setVisibility(isDefault ? View.GONE : View.VISIBLE);
        checkDefault.setVisibility(isDefault ? View.VISIBLE : View.GONE);
        tvAll.setTextColor(getColor(isDefault ? R.color.text_dark : R.color.pink));
        tvDefault.setTextColor(getColor(isDefault ? R.color.pink : R.color.text_dark));

        optAll.setOnClickListener(v -> {
            selectedLedger = "all";
            if (ledgerLabel != null) ledgerLabel.setText("All Ledgers");
            saveSelectedLedger();
            popupWindow.dismiss();
            showTab(0);
        });

        optDefault.setOnClickListener(v -> {
            selectedLedger = "default";
            if (ledgerLabel != null) ledgerLabel.setText("Default Ledger");
            saveSelectedLedger();
            popupWindow.dismiss();
            showTab(0);
        });

        int offsetY = (int) (6 * getResources().getDisplayMetrics().density);
        popupWindow.showAsDropDown(anchor, 0, offsetY);
    }

    private void saveSelectedLedger() {
        getSharedPreferences(DATA_PREFS, MODE_PRIVATE)
                .edit()
                .putString(KEY_SELECTED_LEDGER, selectedLedger)
                .apply();
    }

    private void bindRecentTransactions(View root) {
        ViewGroup container = root.findViewById(R.id.recentTransactionsContainer);
        if (container == null) return;

        container.removeAllViews();

        if (transactions.isEmpty()) {
            container.addView(body("No transactions yet."));
            return;
        }

        int shown = 0;
        for (int i = transactions.size() - 1; i >= 0 && shown < 5; i--, shown++) {
            Transaction t = transactions.get(i);
            View row = getLayoutInflater().inflate(R.layout.item_recent_activity, container, false);

            ImageView icon = row.findViewById(R.id.ivCategoryIcon);
            TextView titleTv = row.findViewById(R.id.tvActivityTitle);
            TextView timeTv = row.findViewById(R.id.tvActivityTime);
            TextView amountTv = row.findViewById(R.id.tvActivityAmount);

            titleTv.setText(t.title);
            timeTv.setText(timeFormat.format(new Date(t.time)));

            boolean isIncome = "income".equals(t.type);
            String prefix = isIncome ? "+" : "-";
            amountTv.setText(prefix + String.format(Locale.ENGLISH, "%.2f", t.amount));
            amountTv.setTextColor(isIncome ? 0xFF3A9D72 : 0xFFE06C75);

            icon.setBackgroundResource(isIncome ? R.drawable.bg_category_mint : R.drawable.bg_category_cream);
            icon.setImageResource(resolveCategoryIcon(t.title, isIncome));

            container.addView(row);
        }
    }

    private int resolveCategoryIcon(String title, boolean isIncome) {
        String lower = title.toLowerCase(Locale.ROOT);
        if (isIncome) {
            if (lower.contains("cash")) return R.drawable.ic_category_cash;
            if (lower.contains("coffer")) return R.drawable.ic_category_coffer;
            if (lower.contains("deposit")) return R.drawable.ic_category_deposit;
            if (lower.contains("interest")) return R.drawable.ic_category_interest;
            if (lower.contains("bonus")) return R.drawable.ic_category_bonus;
            if (lower.contains("sales")) return R.drawable.ic_category_sales;
            if (lower.contains("stock")) return R.drawable.ic_category_stock;
            if (lower.contains("salary")) return R.drawable.ic_category_salary;
            if (lower.contains("bond")) return R.drawable.ic_category_bond;
            return R.drawable.ic_category_other;
        }
        if (lower.contains("burger")) return R.drawable.ic_category_burger;
        if (lower.contains("fruit")) return R.drawable.ic_category_fruit;
        if (lower.contains("drink")) return R.drawable.ic_category_drink;
        if (lower.contains("dessert")) return R.drawable.ic_category_dessert;
        if (lower.contains("saving")) return R.drawable.ic_category_saving;
        if (lower.contains("greens")) return R.drawable.ic_category_greens;
        if (lower.contains("coffee")) return R.drawable.ic_category_coffee;
        if (lower.contains("transport") || lower.contains("bus")) return R.drawable.ic_category_bus;
        if (lower.contains("study")) return R.drawable.ic_category_study;
        if (lower.contains("plane")) return R.drawable.ic_category_plane;
        if (lower.contains("shoes")) return R.drawable.ic_category_shoes;
        if (lower.contains("clothes")) return R.drawable.ic_category_clothes;
        if (lower.contains("watch")) return R.drawable.ic_category_watch;
        if (lower.contains("cosmetics")) return R.drawable.ic_category_cosmetic;
        if (lower.contains("game")) return R.drawable.ic_category_game;
        if (lower.contains("sport")) return R.drawable.ic_category_sport;
        if (lower.contains("clean")) return R.drawable.ic_category_clean;
        if (lower.contains("medical")) return R.drawable.ic_category_medical;
        if (lower.contains("party")) return R.drawable.ic_category_party;
        return R.drawable.ic_category_other;
    }


    private double total(String type) {
        double sum = 0;
        Calendar now = Calendar.getInstance();
        for (Transaction t : transactions) {
            Calendar date = Calendar.getInstance();
            date.setTimeInMillis(t.time);
            if (t.type.equals(type)
                    && date.get(Calendar.YEAR) == now.get(Calendar.YEAR)
                    && date.get(Calendar.MONTH) == now.get(Calendar.MONTH)) {
                sum += t.amount;
            }
        }
        return sum;
    }

    private void showRecords() {
        LinearLayout page = page("Records", "Your income and expenses");
        Button add = button("+  Add transaction");
        add.setOnClickListener(v -> showAddTransactionDialog());
        page.addView(add);

        if (transactions.isEmpty())
            page.addView(body("No transactions yet. Add your first income or expense."));

        for (int i = transactions.size() - 1; i >= 0; i--) {
            Transaction t = transactions.get(i);
            String clock = timeFormat.format(new Date(t.time));
            String prefix = "income".equals(t.type) ? "♥  INCOME   " : "●  EXPENSE   ";
            TextView row = body(prefix + clock + "  " + t.title + "     " + moneyFormat.format(t.amount));
            page.addView(row);
        }
        pageContainer.addView(page);
    }

    private void showMeow() {
        LinearLayout page = page("Meow", "A little corner for your pet life");
        ImageView cat = new ImageView(this);
        cat.setImageResource(R.drawable.ic_meow_cat);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(190, 190);
        p.gravity = Gravity.CENTER;
        p.topMargin = 24;
        page.addView(cat, p);
        page.addView(body("Meow features can live here: pet profile, care reminders and favorite items."));
        pageContainer.addView(page);
    }

    private void showBudget() {
        LinearLayout page = page("Budget", "Set a monthly spending limit");
        EditText amount = new EditText(this);
        amount.setSingleLine(true);
        amount.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        amount.setHint("Monthly budget");

        double saved = getSharedPreferences(DATA_PREFS, MODE_PRIVATE).getFloat(KEY_BUDGET, 0f);
        if (saved > 0) amount.setText(moneyFormat.format(saved));

        page.addView(amount);
        page.addView(body("This month's expenses: " + moneyFormat.format(total("expense"))));

        Button save = button("Save budget");
        save.setOnClickListener(v -> {
            String value = amount.getText().toString().trim();
            if (value.isEmpty()) {
                amount.setError("Enter a budget amount");
                return;
            }
            try {
                getSharedPreferences(DATA_PREFS, MODE_PRIVATE).edit().putFloat(KEY_BUDGET, Float.parseFloat(value)).apply();
                Toast.makeText(this, "Budget saved", Toast.LENGTH_SHORT).show();
            } catch (NumberFormatException e) {
                amount.setError("Enter a valid number");
            }
        });
        page.addView(save);
        pageContainer.addView(page);
    }

    private void showSettings() {
        LinearLayout page = page("Settings", "Manage your Pawcket session");
        page.addView(body("Your transaction data is currently stored locally on this device."));
        Button logout = button("Log out");
        logout.setOnClickListener(v -> {
            getSharedPreferences("PawcketLoginPrefs", MODE_PRIVATE).edit()
                    .putBoolean("remember_me", false)
                    .putBoolean("session_active", false)
                    .remove("login_identifier")
                    .apply();
            getSharedPreferences("PawcketSession", MODE_PRIVATE).edit().clear().apply();
            Toast.makeText(this, "Logged out", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
        page.addView(logout);
        pageContainer.addView(page);
    }

    private LinearLayout page(String title, String subtitle) {
        LinearLayout p = new LinearLayout(this);
        p.setOrientation(LinearLayout.VERTICAL);
        p.setPadding(24, 28, 24, 24);
        TextView h = body(title);
        h.setTextSize(28);
        h.setTypeface(null, Typeface.BOLD);
        p.addView(h);
        TextView s = body(subtitle);
        s.setTextColor(getColor(R.color.text_gray));
        p.addView(s);
        return p;
    }

    private TextView body(String text) {
        TextView v = new TextView(this);
        v.setText(text);
        v.setTextColor(getColor(R.color.text_dark));
        v.setTextSize(16);
        v.setPadding(8, 14, 8, 14);
        return v;
    }

    private Button button(String text) {
        Button b = new Button(this);
        b.setText(text);
        return b;
    }

    private void showAddTransactionDialog() {
        LinearLayout form = new LinearLayout(this);
        form.setPadding(20, 8, 20, 0);
        form.setOrientation(LinearLayout.VERTICAL);

        EditText title = new EditText(this);
        title.setHint("Title (e.g. Groceries)");
        form.addView(title);

        EditText amount = new EditText(this);
        amount.setHint("Amount");
        amount.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        form.addView(amount);

        final String[] type = {"expense"};
        new AlertDialog.Builder(this)
                .setTitle("Add transaction")
                .setView(form)
                .setSingleChoiceItems(new String[]{"Expense", "Income"}, 0, (d, which) -> type[0] = which == 0 ? "expense" : "income")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Save", (d, which) -> {
                    String name = title.getText().toString().trim();
                    String value = amount.getText().toString().trim();
                    if (name.isEmpty() || value.isEmpty()) {
                        Toast.makeText(this, "Enter a title and amount", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    try {
                        double number = Double.parseDouble(value);
                        if (number <= 0) throw new NumberFormatException();
                        transactions.add(new Transaction(name, type[0], number, System.currentTimeMillis()));
                        saveTransactions();
                        showTab(selectedTab);
                    } catch (NumberFormatException e) {
                        Toast.makeText(this, "Enter a valid positive amount", Toast.LENGTH_SHORT).show();
                    }
                })
                .show();
    }

    private void loadTransactions() {
        String raw = getSharedPreferences(DATA_PREFS, MODE_PRIVATE).getString(KEY_TRANSACTIONS, "[]");
        try {
            JSONArray a = new JSONArray(raw);
            for (int i = 0; i < a.length(); i++) {
                JSONObject o = a.getJSONObject(i);
                transactions.add(new Transaction(
                        o.optString("title"),
                        o.optString("type"),
                        o.optDouble("amount"),
                        o.optLong("time")
                ));
            }
        } catch (Exception ignored) {
            transactions.clear();
        }
    }

    private void saveTransactions() {
        JSONArray a = new JSONArray();
        try {
            for (Transaction t : transactions) {
                JSONObject o = new JSONObject();
                o.put("title", t.title);
                o.put("type", t.type);
                o.put("amount", t.amount);
                o.put("time", t.time);
                a.put(o);
            }
        } catch (Exception ignored) {
        }
        getSharedPreferences(DATA_PREFS, MODE_PRIVATE).edit().putString(KEY_TRANSACTIONS, a.toString()).apply();
    }

    private class MonthlyChartView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        MonthlyChartView(android.content.Context c) {
            super(c);
            setMinimumHeight(170);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float w = getWidth(), h = getHeight();
            paint.setColor(0xFFEEDDD2);
            paint.setStrokeWidth(2);
            canvas.drawLine(12, h - 24, w - 12, h - 24, paint);

            Calendar now = Calendar.getInstance();
            float max = 1f;
            float[] expenses = new float[6];
            for (Transaction t : transactions) {
                Calendar d = Calendar.getInstance();
                d.setTimeInMillis(t.time);
                int diff = (now.get(Calendar.YEAR) - d.get(Calendar.YEAR)) * 12 + now.get(Calendar.MONTH) - d.get(Calendar.MONTH);
                if ("expense".equals(t.type) && diff >= 0 && diff < 6)
                    expenses[5 - diff] += (float) t.amount;
            }
            for (float v : expenses) max = Math.max(max, v);

            float slot = (w - 36) / 6f, base = h - 26, chartH = h - 48;
            for (int i = 0; i < 6; i++) {
                float barH = chartH * expenses[i] / max;
                float left = 18 + i * slot + slot * .22f;
                paint.setColor(0xFFF2B9B8);
                canvas.drawRoundRect(new RectF(left, base - barH, left + slot * .56f, base), 14, 14, paint);
            }
        }

    }
}

