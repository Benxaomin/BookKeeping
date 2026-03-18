package com.bookkeeping.ui.home;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.NumberPicker;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bookkeeping.R;
import com.bookkeeping.data.db.entity.Account;
import com.bookkeeping.data.db.entity.AccountBalance;
import com.bookkeeping.data.db.entity.Record;
import com.bookkeeping.data.db.entity.TypeSum;
import com.bookkeeping.ui.record.AddRecordActivity;
import com.bookkeeping.util.CategoryHelper;
import com.bookkeeping.util.DateHelper;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class HomeFragment extends Fragment {

    private HomeViewModel viewModel;
    private TextView tvTodayIncome, tvTodayExpense, tvDateRange, tvNoRecords;
    private ImageButton btnToggleVisibility;
    private LinearLayout layoutAccounts;
    private RecyclerView rvRecentRecords;
    private RecentRecordAdapter adapter;

    private boolean isAmountVisible = false;

    // 保存账户余额卡片引用
    private final Map<Long, TextView> accountBalanceViews = new HashMap<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(HomeViewModel.class);

        initViews(view);
        setupListeners(view);
        observeData();
    }

    private void initViews(View view) {
        tvTodayIncome = view.findViewById(R.id.tv_today_income);
        tvTodayExpense = view.findViewById(R.id.tv_today_expense);
        tvDateRange = view.findViewById(R.id.tv_date_range);
        tvNoRecords = view.findViewById(R.id.tv_no_records);
        btnToggleVisibility = view.findViewById(R.id.btn_toggle_visibility);
        layoutAccounts = view.findViewById(R.id.layout_accounts);

        rvRecentRecords = view.findViewById(R.id.rv_recent_records);
        rvRecentRecords.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new RecentRecordAdapter();
        adapter.setOnRecordActionListener(new RecentRecordAdapter.OnRecordActionListener() {
            @Override
            public void onEdit(Record record) {
                Intent intent = new Intent(requireContext(), AddRecordActivity.class);
                intent.putExtra("record_id", record.id);
                intent.putExtra("type", record.type);
                startActivity(intent);
            }

            @Override
            public void onDelete(Record record) {
                new MaterialAlertDialogBuilder(requireContext())
                        .setTitle(R.string.delete_confirm_title)
                        .setMessage(R.string.delete_confirm_msg)
                        .setPositiveButton(R.string.confirm, (dialog, which) ->
                                viewModel.deleteRecord(record))
                        .setNegativeButton(R.string.cancel, null)
                        .show();
            }
        });
        rvRecentRecords.setAdapter(adapter);
    }

    private void setupListeners(View view) {
        // 收入按钮
        view.findViewById(R.id.btn_income).setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), AddRecordActivity.class);
            intent.putExtra("type", 1); // 收入
            startActivity(intent);
        });

        // 支出按钮
        view.findViewById(R.id.btn_expense).setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), AddRecordActivity.class);
            intent.putExtra("type", 0); // 支出
            startActivity(intent);
        });

        // 小眼睛切换
        btnToggleVisibility.setOnClickListener(v -> viewModel.toggleAmountVisibility());

        // 时间范围选择器
        tvDateRange.setOnClickListener(v -> showMonthRangePicker());
    }

    private void showMonthRangePicker() {
        View dialogView = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_month_range_picker, null);

        NumberPicker npStartYear = dialogView.findViewById(R.id.np_start_year);
        NumberPicker npStartMonth = dialogView.findViewById(R.id.np_start_month);
        NumberPicker npEndYear = dialogView.findViewById(R.id.np_end_year);
        NumberPicker npEndMonth = dialogView.findViewById(R.id.np_end_month);

        int currentYear = DateHelper.getCurrentYear();
        int currentMonth = DateHelper.getCurrentMonth() + 1; // 转为1-12

        // 年份范围：2020 ~ 当前年+1
        int minYear = 2020;
        int maxYear = currentYear + 1;

        // 设置起始年份
        npStartYear.setMinValue(minYear);
        npStartYear.setMaxValue(maxYear);
        npStartYear.setValue(currentYear);
        npStartYear.setWrapSelectorWheel(false);

        // 设置起始月份
        npStartMonth.setMinValue(1);
        npStartMonth.setMaxValue(12);
        npStartMonth.setValue(1);
        npStartMonth.setDisplayedValues(new String[]{
                "1月", "2月", "3月", "4月", "5月", "6月",
                "7月", "8月", "9月", "10月", "11月", "12月"
        });
        npStartMonth.setWrapSelectorWheel(false);

        // 设置结束年份
        npEndYear.setMinValue(minYear);
        npEndYear.setMaxValue(maxYear);
        npEndYear.setValue(currentYear);
        npEndYear.setWrapSelectorWheel(false);

        // 设置结束月份
        npEndMonth.setMinValue(1);
        npEndMonth.setMaxValue(12);
        npEndMonth.setValue(currentMonth);
        npEndMonth.setDisplayedValues(new String[]{
                "1月", "2月", "3月", "4月", "5月", "6月",
                "7月", "8月", "9月", "10月", "11月", "12月"
        });
        npEndMonth.setWrapSelectorWheel(false);

        // 起止时间互相约束
        // 当起始年月变化时，约束结束时间不能早于起始时间
        NumberPicker.OnValueChangeListener startChangeListener = (picker, oldVal, newVal) -> {
            constrainEndDate(npStartYear, npStartMonth, npEndYear, npEndMonth, minYear, maxYear);
        };
        npStartYear.setOnValueChangedListener(startChangeListener);
        npStartMonth.setOnValueChangedListener(startChangeListener);

        // 当结束年月变化时，约束起始时间不能晚于结束时间
        NumberPicker.OnValueChangeListener endChangeListener = (picker, oldVal, newVal) -> {
            constrainStartDate(npStartYear, npStartMonth, npEndYear, npEndMonth, minYear, maxYear);
        };
        npEndYear.setOnValueChangedListener(endChangeListener);
        npEndMonth.setOnValueChangedListener(endChangeListener);

        new MaterialAlertDialogBuilder(requireContext())
                .setView(dialogView)
                .setPositiveButton(R.string.confirm, (dialog, which) -> {
                    int startYear = npStartYear.getValue();
                    int startMonth = npStartMonth.getValue(); // 1-12
                    int endYear = npEndYear.getValue();
                    int endMonth = npEndMonth.getValue(); // 1-12

                    // 转为Calendar月份(0-11)
                    long start = DateHelper.getMonthStart(startYear, startMonth - 1);
                    long end = DateHelper.getMonthEnd(endYear, endMonth - 1);

                    String displayText = startYear + "年" + startMonth + "月～"
                            + endYear + "年" + endMonth + "月";
                    viewModel.setBalanceDateRange(start, end, displayText);
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    /** 约束结束日期不能早于起始日期 */
    private void constrainEndDate(NumberPicker npStartYear, NumberPicker npStartMonth,
                                   NumberPicker npEndYear, NumberPicker npEndMonth,
                                   int minYear, int maxYear) {
        int startYear = npStartYear.getValue();
        int startMonth = npStartMonth.getValue();
        int endYear = npEndYear.getValue();
        int endMonth = npEndMonth.getValue();

        // 如果结束年份小于起始年份，拉到起始年份
        if (endYear < startYear) {
            npEndYear.setValue(startYear);
            endYear = startYear;
        }

        // 如果同年，结束月份不能小于起始月份
        if (endYear == startYear && endMonth < startMonth) {
            npEndMonth.setValue(startMonth);
        }
    }

    /** 约束起始日期不能晚于结束日期 */
    private void constrainStartDate(NumberPicker npStartYear, NumberPicker npStartMonth,
                                     NumberPicker npEndYear, NumberPicker npEndMonth,
                                     int minYear, int maxYear) {
        int startYear = npStartYear.getValue();
        int startMonth = npStartMonth.getValue();
        int endYear = npEndYear.getValue();
        int endMonth = npEndMonth.getValue();

        // 如果起始年份大于结束年份，拉到结束年份
        if (startYear > endYear) {
            npStartYear.setValue(endYear);
            startYear = endYear;
        }

        // 如果同年，起始月份不能大于结束月份
        if (startYear == endYear && startMonth > endMonth) {
            npStartMonth.setValue(endMonth);
        }
    }

    private void observeData() {
        // 今日收支
        viewModel.getTodaySums().observe(getViewLifecycleOwner(), typeSums -> {
            double income = 0, expense = 0;
            if (typeSums != null) {
                for (TypeSum sum : typeSums) {
                    if (sum.type == 1) income = sum.total;
                    else expense = sum.total;
                }
            }
            tvTodayIncome.setText(String.format(Locale.CHINA, "￥%.2f", income));
            tvTodayExpense.setText(String.format(Locale.CHINA, "￥%.2f", expense));
        });

        // 时间范围文本
        viewModel.getDateRangeText().observe(getViewLifecycleOwner(),
                text -> tvDateRange.setText(text));

        // 金额可见性
        viewModel.getAmountVisible().observe(getViewLifecycleOwner(), visible -> {
            isAmountVisible = visible;
            btnToggleVisibility.setImageResource(visible ?
                    R.drawable.ic_visibility : R.drawable.ic_visibility_off);
            updateAccountBalanceDisplay();
        });

        // 所有账户
        viewModel.getAllAccounts().observe(getViewLifecycleOwner(), this::buildAccountCards);

        // 账户余额
        viewModel.getAccountBalances().observe(getViewLifecycleOwner(),
                balances -> updateAccountBalanceDisplay());

        // 最近记录
        viewModel.getRecentRecords().observe(getViewLifecycleOwner(), records -> {
            adapter.setRecords(records);
            tvNoRecords.setVisibility(records == null || records.isEmpty() ?
                    View.VISIBLE : View.GONE);
            rvRecentRecords.setVisibility(records == null || records.isEmpty() ?
                    View.GONE : View.VISIBLE);
        });
    }

    private void buildAccountCards(List<Account> accounts) {
        layoutAccounts.removeAllViews();
        accountBalanceViews.clear();

        if (accounts == null) return;

        LayoutInflater inflater = LayoutInflater.from(requireContext());
        for (Account account : accounts) {
            View card = inflater.inflate(R.layout.item_account_card, layoutAccounts, false);

            TextView tvName = card.findViewById(R.id.tv_account_name);
            TextView tvBalance = card.findViewById(R.id.tv_account_balance);
            LinearLayout bgLayout = card.findViewById(R.id.card_account_bg);

            tvName.setText(account.name);
            tvBalance.setText("****");

            // 设置不同的背景颜色
            int bgColorRes = CategoryHelper.getAccountBgColor(account.name);
            bgLayout.setBackgroundColor(ContextCompat.getColor(requireContext(), bgColorRes));

            accountBalanceViews.put(account.id, tvBalance);
            layoutAccounts.addView(card);
        }
    }

    private void updateAccountBalanceDisplay() {
        List<AccountBalance> balances = viewModel.getAccountBalances().getValue();
        Map<Long, Double> balanceMap = new HashMap<>();
        if (balances != null) {
            for (AccountBalance ab : balances) {
                balanceMap.put(ab.accountId, ab.balance);
            }
        }

        for (Map.Entry<Long, TextView> entry : accountBalanceViews.entrySet()) {
            long accountId = entry.getKey();
            TextView tv = entry.getValue();
            double balance = balanceMap.containsKey(accountId) ? balanceMap.get(accountId) : 0;

            if (isAmountVisible) {
                tv.setText(String.format(Locale.CHINA, "￥%.2f", balance));
            } else {
                tv.setText("****");
            }
        }
    }
}
