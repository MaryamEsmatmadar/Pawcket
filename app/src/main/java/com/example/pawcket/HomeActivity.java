package com.example.pawcket;

import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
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
import android.widget.PopupWindow;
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
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Locale;

public class HomeActivity extends AppCompatActivity {

    private static final String DATA_PREFS = "PawcketData";
    private static final String KEY_TRANSACTIONS = "transactions_json";
    private static final String KEY_BUDGET = "monthly_budget";
    private static final String KEY_SELECTED_LEDGER = "selected_ledger";

    private String selectedLedger = "all";

    private FrameLayout pageContainer;
    private View homeContent;

    private LinearLayout navHome;
    private LinearLayout navRecord;
    private LinearLayout navMeow;
    private LinearLayout navBudget;
    private LinearLayout navSettings;

    private final ArrayList<Transaction> transactions = new ArrayList<>();
    private final DecimalFormat moneyFormat = new DecimalFormat("#,##0.##");
    private final SimpleDateFormat timeFormat =
            new SimpleDateFormat("MMM dd, HH:mm", Locale.ENGLISH);
    private ActivityResultLauncher<Intent> addTransactionLauncher;

    private int selectedTab = 0;

    // The Record XML calendar is currently fixed to December 2026.
    // Keep the data calculations aligned with that calendar.
    private final Calendar recordMonth = createRecordMonth();

    // Tracks the only selected date cell. The calendar cells themselves
    // are declared in activity_record_content.xml.
    private View selectedRecordDay;

    private static Calendar createRecordMonth() {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.DAY_OF_MONTH, 1);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar;
    }

    private static class CategorySummary {
        String category;
        double amount;

        CategorySummary(String category, double amount) {
            this.category = category;
            this.amount = amount;
        }
    }

    private static class Transaction {
        String title;
        String type;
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

        selectedLedger = getSharedPreferences(DATA_PREFS, MODE_PRIVATE)
                .getString(KEY_SELECTED_LEDGER, "all");

        loadTransactions();

        addTransactionLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() != RESULT_OK
                            || result.getData() == null) {
                        return;
                    }

                    Intent data = result.getData();

                    // AddTransactionActivity can route the user to AddIncomeActivity.
                    if (data.getBooleanExtra("open_income", false)) {
                        Intent incomeIntent = new Intent(
                                HomeActivity.this,
                                AddIncomeActivity.class
                        );
                        addTransactionLauncher.launch(incomeIntent);
                        return;
                    }

                    String type = data.getStringExtra(AddTransactionActivity.EXTRA_TYPE);
                    if (!"income".equals(type)) {
                        type = "expense";
                    }

                    String title = data.getStringExtra(AddTransactionActivity.EXTRA_TITLE);
                    if (title == null || title.trim().isEmpty()) {
                        title = "income".equals(type) ? "Income" : "Expense";
                    }

                    double amount = data.getDoubleExtra(
                            AddTransactionActivity.EXTRA_AMOUNT, 0
                    );
                    long time = data.getLongExtra(
                            AddTransactionActivity.EXTRA_TIME,
                            System.currentTimeMillis()
                    );

                    if (amount > 0 && !Double.isNaN(amount)
                            && !Double.isInfinite(amount)) {
                        transactions.add(new Transaction(
                                title.trim(), type, amount, time
                        ));
                        saveTransactions();
                        showTab(0);
                    }
                }
        );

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

        int[] navIds = {
                R.id.navHome,
                R.id.navRecord,
                R.id.navMeow,
                R.id.navBudget,
                R.id.navSettings
        };

        int[] indicatorIds = {
                R.id.navHomeIndicator,
                R.id.navRecordIndicator,
                R.id.navMeowIndicator,
                R.id.navBudgetIndicator,
                R.id.navSettingsIndicator
        };

        for (int i = 0; i < navIds.length; i++) {
            LinearLayout item = findViewById(navIds[i]);
            if (item == null || item.getChildCount() < 2) {
                continue;
            }

            TextView label = (TextView) item.getChildAt(1);
            label.setTextColor(
                    i == tab
                            ? getColor(R.color.pink)
                            : getColor(R.color.text_gray)
            );

            View indicator = findViewById(indicatorIds[i]);
            if (indicator != null) {
                indicator.setVisibility(i == tab ? View.VISIBLE : View.GONE);
            }
        }
    }

    private void bindHome(View root) {
        if (root == null) return;

        TextView month = root.findViewById(R.id.tvHomeMonth);
        if (month != null) {
            String monthName = new SimpleDateFormat("MMM", Locale.getDefault())
                    .format(Calendar.getInstance().getTime());
            month.setText(monthName + " · Expenses");
        }

        TextView expenseTotal = root.findViewById(R.id.tvExpenseTotal);
        if (expenseTotal != null) {
            expenseTotal.setText(moneyFormat.format(total("expense")));
        }

        TextView incomeTotal = root.findViewById(R.id.tvIncomeTotal);
        if (incomeTotal != null) {
            incomeTotal.setText(moneyFormat.format(total("income")));
        }

        View addButton = findViewById(R.id.btnAddTransaction);
        if (addButton != null) {
            addButton.setOnClickListener(v -> {
                Intent intent = new Intent(
                        HomeActivity.this,
                        AddTransactionActivity.class
                );
                addTransactionLauncher.launch(intent);
            });
        }

        View notifications = root.findViewById(R.id.btnNotifications);
        if (notifications != null) {
            notifications.setOnClickListener(v -> Toast.makeText(
                    this, "No new notifications", Toast.LENGTH_SHORT
            ).show());
        }

        View ledgers = root.findViewById(R.id.btnAllLedgers);
        TextView ledgerLabel = root.findViewById(R.id.tvSelectedLedger);
        if (ledgerLabel != null) {
            ledgerLabel.setText(
                    "default".equals(selectedLedger)
                            ? "Default Ledger" : "All Ledgers"
            );
        }
        if (ledgers != null) {
            ledgers.setOnClickListener(v -> showLedgerMenu(v, ledgerLabel));
        }

        int[] shortcutIds = {
                R.id.shortcutLedger,
                R.id.shortcutRecurring,
                R.id.shortcutCategory,
                R.id.shortcutReimburse,
                R.id.shortcutBookmarks
        };
        for (int id : shortcutIds) {
            View shortcut = root.findViewById(id);
            if (shortcut != null) shortcut.setOnClickListener(v -> showTab(1));
        }

        LinearLayout chartHost = root.findViewById(R.id.chartHost);
        if (chartHost != null) {
            chartHost.removeAllViews();
            chartHost.addView(
                    new MonthlyChartView(this),
                    new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.MATCH_PARENT
                    )
            );
        }

        View seeAll = root.findViewById(R.id.btnSeeAllActivity);
        if (seeAll != null) seeAll.setOnClickListener(v -> showTab(1));

        bindRecentTransactions(root);
    }

    private void showLedgerMenu(View anchor, TextView ledgerLabel) {
        View popupView = getLayoutInflater().inflate(
                R.layout.popup_ledger_menu, null, false
        );

        PopupWindow popupWindow = new PopupWindow(
                popupView,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                true
        );
        popupWindow.setElevation(12f);
        popupWindow.setBackgroundDrawable(
                new ColorDrawable(android.graphics.Color.TRANSPARENT)
        );
        popupWindow.setOutsideTouchable(true);

        View optionAll = popupView.findViewById(R.id.optionAllLedgers);
        View optionDefault = popupView.findViewById(R.id.optionDefaultLedger);
        TextView textAll = popupView.findViewById(R.id.tvOptionAllLedgers);
        TextView textDefault = popupView.findViewById(R.id.tvOptionDefaultLedger);
        View checkAll = popupView.findViewById(R.id.checkAllLedgers);
        View checkDefault = popupView.findViewById(R.id.checkDefaultLedger);

        boolean isDefault = "default".equals(selectedLedger);
        checkAll.setVisibility(isDefault ? View.GONE : View.VISIBLE);
        checkDefault.setVisibility(isDefault ? View.VISIBLE : View.GONE);
        textAll.setTextColor(getColor(isDefault ? R.color.text_dark : R.color.pink));
        textDefault.setTextColor(getColor(isDefault ? R.color.pink : R.color.text_dark));

        optionAll.setOnClickListener(v -> {
            selectedLedger = "all";
            if (ledgerLabel != null) ledgerLabel.setText("All Ledgers");
            saveSelectedLedger();
            popupWindow.dismiss();
            showTab(0);
        });

        optionDefault.setOnClickListener(v -> {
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
            Transaction transaction = transactions.get(i);
            View row = getLayoutInflater().inflate(
                    R.layout.item_recent_activity, container, false
            );

            ImageView icon = row.findViewById(R.id.ivCategoryIcon);
            TextView titleView = row.findViewById(R.id.tvActivityTitle);
            TextView timeView = row.findViewById(R.id.tvActivityTime);
            TextView amountView = row.findViewById(R.id.tvActivityAmount);

            titleView.setText(transaction.title);
            timeView.setText(timeFormat.format(new Date(transaction.time)));

            boolean isIncome = "income".equals(transaction.type);
            amountView.setText(
                    (isIncome ? "+" : "-")
                            + String.format(Locale.ENGLISH, "%.2f", transaction.amount)
            );
            amountView.setTextColor(isIncome ? 0xFF3A9D72 : 0xFFE06C75);

            icon.setBackgroundResource(
                    isIncome ? R.drawable.bg_category_mint : R.drawable.bg_category_cream
            );
            icon.setImageResource(resolveCategoryIcon(transaction.title, isIncome));

            container.addView(row);
        }
    }

    // These are the drawable resources already present in the Pawcket project.
    private int resolveCategoryIcon(String title, boolean isIncome) {
        String lower = title == null ? "" : title.toLowerCase(Locale.ROOT);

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
            if (lower.contains("other")) return R.drawable.ic_category_other;
            if (lower.contains("saving")) return R.drawable.ic_category_saving;
            return R.drawable.ic_budget_money;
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
        if (lower.contains("cosmetic")) return R.drawable.ic_category_cosmetic;
        if (lower.contains("game")) return R.drawable.ic_category_game;
        if (lower.contains("sport")) return R.drawable.ic_category_sport;
        if (lower.contains("clean")) return R.drawable.ic_category_clean;
        if (lower.contains("medical")) return R.drawable.ic_category_medical;
        if (lower.contains("party")) return R.drawable.ic_category_party;

        return R.drawable.ic_budget_money;
    }

    private double total(String type) {
        double sum = 0;
        Calendar now = Calendar.getInstance();

        for (Transaction transaction : transactions) {
            Calendar date = Calendar.getInstance();
            date.setTimeInMillis(transaction.time);

            if (transaction.type.equals(type)
                    && date.get(Calendar.YEAR) == now.get(Calendar.YEAR)
                    && date.get(Calendar.MONTH) == now.get(Calendar.MONTH)) {
                sum += transaction.amount;
            }
        }

        return sum;
    }

    // -------------------------------------------------------------------------
    // Record page
    // All Record-page views (income rows, legend rows and calendar cells)
    // are declared in activity_record_content.xml. Java only binds data
    // and handles date selection; it does not create Record-page layouts.
    // -------------------------------------------------------------------------

    private void showRecords() {
        View page = getLayoutInflater().inflate(
                R.layout.activity_record_content,
                pageContainer,
                false
        );

        pageContainer.addView(page);
        bindRecords(page);
    }

    private void bindRecords(View root) {
        selectedRecordDay = null;

        bindRecordCalendarSelection(root);
        bindRecordCharts(root);
    }

    private void bindRecordCalendarSelection(View root) {
        int[] dayViewIds = {
                R.id.recordDay01, R.id.recordDay02, R.id.recordDay03,
                R.id.recordDay04, R.id.recordDay05, R.id.recordDay06,
                R.id.recordDay07, R.id.recordDay08, R.id.recordDay09,
                R.id.recordDay10, R.id.recordDay11, R.id.recordDay12,
                R.id.recordDay13, R.id.recordDay14, R.id.recordDay15,
                R.id.recordDay16, R.id.recordDay17, R.id.recordDay18,
                R.id.recordDay19, R.id.recordDay20, R.id.recordDay21,
                R.id.recordDay22, R.id.recordDay23, R.id.recordDay24,
                R.id.recordDay25, R.id.recordDay26, R.id.recordDay27,
                R.id.recordDay28, R.id.recordDay29, R.id.recordDay30,
                R.id.recordDay31
        };

        for (int dayViewId : dayViewIds) {
            View dayView = root.findViewById(dayViewId);
            if (dayView != null) {
                dayView.setBackgroundResource(R.drawable.bg_input);
                dayView.setOnClickListener(this::onRecordDaySelected);
            }
        }
    }

    private void onRecordDaySelected(View selectedDay) {
        if (selectedRecordDay != null) {
            selectedRecordDay.setBackgroundResource(R.drawable.bg_input);
        }

        selectedDay.setBackgroundResource(R.drawable.bg_pink_round);
        selectedRecordDay = selectedDay;
    }

    private ArrayList<Transaction> recordsForMonth(String type) {
        ArrayList<Transaction> result = new ArrayList<>();

        if (transactions.isEmpty()) {
            return result;
        }

        // Check if there are matching transactions in the current recordMonth
        boolean hasMatch = false;
        for (Transaction transaction : transactions) {
            if (type == null || type.equals(transaction.type)) {
                Calendar date = Calendar.getInstance();
                date.setTimeInMillis(transaction.time);
                if (date.get(Calendar.YEAR) == recordMonth.get(Calendar.YEAR)
                        && date.get(Calendar.MONTH) == recordMonth.get(Calendar.MONTH)) {
                    hasMatch = true;
                    break;
                }
            }
        }

        // If no match in current recordMonth, align recordMonth to the latest matching transaction's month
        if (!hasMatch) {
            for (int i = transactions.size() - 1; i >= 0; i--) {
                Transaction transaction = transactions.get(i);
                if (type == null || type.equals(transaction.type)) {
                    recordMonth.setTimeInMillis(transaction.time);
                    recordMonth.set(Calendar.DAY_OF_MONTH, 1);
                    break;
                }
            }
        }

        for (Transaction transaction : transactions) {
            Calendar date = Calendar.getInstance();
            date.setTimeInMillis(transaction.time);

            boolean matchesType = type == null || type.equals(transaction.type);
            boolean matchesMonth =
                    date.get(Calendar.YEAR) == recordMonth.get(Calendar.YEAR)
                            && date.get(Calendar.MONTH) == recordMonth.get(Calendar.MONTH);

            if (matchesType && matchesMonth) {
                result.add(transaction);
            }
        }

        Collections.sort(
                result,
                (first, second) -> Long.compare(second.time, first.time)
        );

        return result;
    }

    private void bindRecordCharts(View root) {
        ArrayList<Transaction> income = recordsForMonth("income");

        TextView monthTv = root.findViewById(R.id.tvRecordMonth);
        if (monthTv != null) {
            String monthStr = new SimpleDateFormat("MMM yyyy", Locale.ENGLISH)
                    .format(recordMonth.getTime());
            monthTv.setText("Monthly\n" + monthStr);
        }

        double totalIncome = 0;
        for (Transaction transaction : income) {
            totalIncome += transaction.amount;
        }

        TextView totalView = root.findViewById(R.id.tvRecordIncomeTotal);
        if (totalView != null) {
            totalView.setText(moneyFormat.format(totalIncome));
        }

        // Group income by category name for Donut Chart and Legend
        ArrayList<CategorySummary> summaries = new ArrayList<>();
        LinkedHashMap<String, Double> categoryMap = new LinkedHashMap<>();

        for (Transaction transaction : income) {
            String cat = transaction.title;
            if (cat != null && cat.contains(" · ")) {
                cat = cat.split(" · ")[0];
            }
            if (cat == null || cat.trim().isEmpty()) {
                cat = "Income";
            }
            Double prev = categoryMap.get(cat);
            categoryMap.put(cat, (prev != null ? prev : 0.0) + transaction.amount);
        }

        for (Map.Entry<String, Double> entry : categoryMap.entrySet()) {
            summaries.add(new CategorySummary(entry.getKey(), entry.getValue()));
        }

        Collections.sort(summaries, (a, b) -> Double.compare(b.amount, a.amount));

        // Update the Donut Custom View
        IncomeDonutView donut = root.findViewById(R.id.recordIncomeDonut);
        if (donut != null) {
            ArrayList<Double> donutValues = new ArrayList<>();
            for (int i = 0; i < Math.min(4, summaries.size()); i++) {
                donutValues.add(summaries.get(i).amount);
            }

            if (summaries.size() > 4) {
                double otherAmount = 0;
                for (int i = 4; i < summaries.size(); i++) {
                    otherAmount += summaries.get(i).amount;
                }
                donutValues.add(otherAmount);
            }

            donut.setValues(donutValues);
        }

        // Update the five Legend rows
        int[] legendNameIds = {
                R.id.recordLegendName1,
                R.id.recordLegendName2,
                R.id.recordLegendName3,
                R.id.recordLegendName4,
                R.id.recordLegendName5
        };

        int[] legendPercentIds = {
                R.id.recordLegendPercent1,
                R.id.recordLegendPercent2,
                R.id.recordLegendPercent3,
                R.id.recordLegendPercent4,
                R.id.recordLegendPercent5
        };

        for (int i = 0; i < 5; i++) {
            String legendName = "-----";
            double legendAmount = 0;

            if (i < Math.min(4, summaries.size())) {
                legendName = summaries.get(i).category;
                legendAmount = summaries.get(i).amount;
            } else if (i == 4 && summaries.size() > 4) {
                legendName = "Other";

                for (int j = 4; j < summaries.size(); j++) {
                    legendAmount += summaries.get(j).amount;
                }
            }

            double share = totalIncome > 0 ? legendAmount * 100d / totalIncome : 0;

            TextView nameView = root.findViewById(legendNameIds[i]);
            TextView percentView = root.findViewById(legendPercentIds[i]);

            if (nameView != null) nameView.setText(legendName);
            if (percentView != null) {
                percentView.setText(String.format(Locale.getDefault(), "%.2f%%", share));
            }
        }

        // Update top 3 income item rows
        int[] incomeNameIds = {
                R.id.recordIncomeName1,
                R.id.recordIncomeName2,
                R.id.recordIncomeName3
        };

        int[] incomeAmountIds = {
                R.id.recordIncomeAmount1,
                R.id.recordIncomeAmount2,
                R.id.recordIncomeAmount3
        };

        int[] incomePercentIds = {
                R.id.recordIncomePercent1,
                R.id.recordIncomePercent2,
                R.id.recordIncomePercent3
        };

        for (int i = 0; i < 3; i++) {
            String title = "No Record";
            double amount = 0;
            double share = 0;

            if (i < summaries.size()) {
                title = summaries.get(i).category;
                amount = summaries.get(i).amount;
                share = totalIncome > 0 ? amount * 100d / totalIncome : 0;
            }

            TextView nameView = root.findViewById(incomeNameIds[i]);
            TextView amountView = root.findViewById(incomeAmountIds[i]);
            TextView percentView = root.findViewById(incomePercentIds[i]);

            if (nameView != null) nameView.setText(title);
            if (amountView != null) amountView.setText(moneyFormat.format(amount));
            if (percentView != null) {
                percentView.setText(String.format(Locale.getDefault(), "%.2f%%", share));
            }
        }

        // Update curve view
        double[] weeklyIncome = new double[5];

        for (Transaction transaction : income) {
            Calendar date = Calendar.getInstance();
            date.setTimeInMillis(transaction.time);

            int week = Math.min(4, (date.get(Calendar.DAY_OF_MONTH) - 1) / 7);
            weeklyIncome[week] += transaction.amount;
        }

        IncomeCurveView curve = root.findViewById(R.id.recordIncomeCurve);
        if (curve != null) {
            curve.setValues(weeklyIncome);
        }
    }

    // -------------------------------------------------------------------------
    // Other tabs
    // -------------------------------------------------------------------------

    private void showMeow() {
        LinearLayout page = page(
                "Meow",
                "A little corner for your pet life"
        );

        ImageView cat = new ImageView(this);
        cat.setImageResource(R.drawable.ic_meow_cat);

        LinearLayout.LayoutParams imageParams =
                new LinearLayout.LayoutParams(190, 190);
        imageParams.gravity = Gravity.CENTER;
        imageParams.topMargin = 24;

        page.addView(cat, imageParams);
        page.addView(body(
                "Meow features can live here: pet profile, care reminders and favorite items."
        ));

        pageContainer.addView(page);
    }

    private void showBudget() {
        LinearLayout page = page(
                "Budget",
                "Set a monthly spending limit"
        );

        EditText amount = new EditText(this);
        amount.setSingleLine(true);
        amount.setInputType(
                InputType.TYPE_CLASS_NUMBER
                        | InputType.TYPE_NUMBER_FLAG_DECIMAL
        );
        amount.setHint("Monthly budget");

        double saved = getSharedPreferences(DATA_PREFS, MODE_PRIVATE)
                .getFloat(KEY_BUDGET, 0f);

        if (saved > 0) {
            amount.setText(moneyFormat.format(saved));
        }

        page.addView(amount);
        page.addView(body(
                "This month's expenses: " + moneyFormat.format(total("expense"))
        ));

        Button save = button("Save budget");
        save.setOnClickListener(v -> {
            String value = amount.getText().toString().trim();

            if (value.isEmpty()) {
                amount.setError("Enter a budget amount");
                return;
            }

            try {
                float budget = Float.parseFloat(value);

                if (budget <= 0) {
                    throw new NumberFormatException();
                }

                getSharedPreferences(DATA_PREFS, MODE_PRIVATE)
                        .edit()
                        .putFloat(KEY_BUDGET, budget)
                        .apply();

                Toast.makeText(
                        this,
                        "Budget saved",
                        Toast.LENGTH_SHORT
                ).show();

            } catch (NumberFormatException e) {
                amount.setError("Enter a valid positive number");
            }
        });

        page.addView(save);
        pageContainer.addView(page);
    }

    private void showSettings() {
        LinearLayout page = page(
                "Settings",
                "Manage your Pawcket session"
        );

        page.addView(body(
                "Your transaction data is currently stored locally on this device."
        ));

        Button logout = button("Log out");
        logout.setOnClickListener(v -> {
            getSharedPreferences("PawcketLoginPrefs", MODE_PRIVATE)
                    .edit()
                    .putBoolean("remember_me", false)
                    .putBoolean("session_active", false)
                    .remove("login_identifier")
                    .apply();

            getSharedPreferences("PawcketSession", MODE_PRIVATE)
                    .edit()
                    .clear()
                    .apply();

            Toast.makeText(
                    this,
                    "Logged out",
                    Toast.LENGTH_SHORT
            ).show();

            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK
                            | Intent.FLAG_ACTIVITY_CLEAR_TASK
            );
            startActivity(intent);
        });

        page.addView(logout);
        pageContainer.addView(page);
    }

    private LinearLayout page(String title, String subtitle) {
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(24, 28, 24, 24);

        TextView heading = body(title);
        heading.setTextSize(28);
        heading.setTypeface(null, Typeface.BOLD);
        page.addView(heading);

        TextView description = body(subtitle);
        description.setTextColor(getColor(R.color.text_gray));
        page.addView(description);

        return page;
    }

    private TextView body(String text) {
        TextView view = new TextView(this);
        view.setText(text);
        view.setTextColor(getColor(R.color.text_dark));
        view.setTextSize(16);
        view.setPadding(8, 14, 8, 14);
        return view;
    }

    private Button button(String text) {
        Button button = new Button(this);
        button.setText(text);
        return button;
    }

    // -------------------------------------------------------------------------
    // Local transaction storage
    // -------------------------------------------------------------------------

    private void loadTransactions() {
        String raw = getSharedPreferences(DATA_PREFS, MODE_PRIVATE)
                .getString(KEY_TRANSACTIONS, "[]");

        try {
            JSONArray array = new JSONArray(raw);

            for (int i = 0; i < array.length(); i++) {
                JSONObject object = array.getJSONObject(i);

                transactions.add(new Transaction(
                        object.optString("title"),
                        object.optString("type"),
                        object.optDouble("amount"),
                        object.optLong("time")
                ));
            }

        } catch (Exception ignored) {
            transactions.clear();
        }
    }

    private void saveTransactions() {
        JSONArray array = new JSONArray();

        try {
            for (Transaction transaction : transactions) {
                JSONObject object = new JSONObject();
                object.put("title", transaction.title);
                object.put("type", transaction.type);
                object.put("amount", transaction.amount);
                object.put("time", transaction.time);
                array.put(object);
            }

        } catch (Exception ignored) {
            // Keep the current stored data if serialization fails.
        }

        getSharedPreferences(DATA_PREFS, MODE_PRIVATE)
                .edit()
                .putString(KEY_TRANSACTIONS, array.toString())
                .apply();
    }

    // Existing Home-page chart. Record's Donut and Curve are separate
    // Custom Views declared directly in activity_record_content.xml.
    private class MonthlyChartView extends View {

        private final Paint paint =
                new Paint(Paint.ANTI_ALIAS_FLAG);

        MonthlyChartView(android.content.Context context) {
            super(context);
            setMinimumHeight(170);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);

            float width = getWidth();
            float height = getHeight();

            paint.setColor(0xFFEEDDD2);
            paint.setStrokeWidth(2);
            canvas.drawLine(
                    12,
                    height - 24,
                    width - 12,
                    height - 24,
                    paint
            );

            Calendar now = Calendar.getInstance();
            float max = 1f;
            float[] monthlyExpenses = new float[6];

            for (Transaction transaction : transactions) {
                Calendar date = Calendar.getInstance();
                date.setTimeInMillis(transaction.time);

                int difference =
                        (now.get(Calendar.YEAR) - date.get(Calendar.YEAR)) * 12
                                + now.get(Calendar.MONTH)
                                - date.get(Calendar.MONTH);

                if ("expense".equals(transaction.type)
                        && difference >= 0
                        && difference < 6) {
                    monthlyExpenses[5 - difference] +=
                            (float) transaction.amount;
                }
            }

            for (float value : monthlyExpenses) {
                max = Math.max(max, value);
            }

            float slot = (width - 36) / 6f;
            float baseline = height - 26;
            float chartHeight = height - 48;

            for (int i = 0; i < monthlyExpenses.length; i++) {
                float barHeight = chartHeight * monthlyExpenses[i] / max;
                float left = 18 + i * slot + slot * 0.22f;

                paint.setColor(0xFFF2B9B8);

                canvas.drawRoundRect(
                        new RectF(
                                left,
                                baseline - barHeight,
                                left + slot * 0.56f,
                                baseline
                        ),
                        14,
                        14,
                        paint
                );
            }
        }
    }
}
