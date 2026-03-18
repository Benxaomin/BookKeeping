package com.bookkeeping.ui.stats;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.bookkeeping.R;
import com.bookkeeping.data.db.entity.CategorySum;
import com.bookkeeping.data.db.entity.TypeSum;
import com.bookkeeping.util.CategoryHelper;

import java.util.List;
import java.util.Locale;

public class StatsFragment extends Fragment {

    private StatsViewModel viewModel;
    private Button btnByMonth, btnByYear;
    private TextView tvStatsPeriod, tvStatsIncome, tvStatsExpense, tvStatsProfit, tvNoExpense;
    private LinearLayout layoutExpenseCategories;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_stats, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(StatsViewModel.class);

        initViews(view);
        setupListeners(view);
        observeData();
    }

    private void initViews(View view) {
        btnByMonth = view.findViewById(R.id.btn_by_month);
        btnByYear = view.findViewById(R.id.btn_by_year);
        tvStatsPeriod = view.findViewById(R.id.tv_stats_period);
        tvStatsIncome = view.findViewById(R.id.tv_stats_income);
        tvStatsExpense = view.findViewById(R.id.tv_stats_expense);
        tvStatsProfit = view.findViewById(R.id.tv_stats_profit);
        tvNoExpense = view.findViewById(R.id.tv_stats_no_expense);
        layoutExpenseCategories = view.findViewById(R.id.layout_expense_categories);

        // 默认选中"按月"
        updateModeButtons(0);
    }

    private void setupListeners(View view) {
        btnByMonth.setOnClickListener(v -> {
            viewModel.setStatsMode(0);
            updateModeButtons(0);
        });

        btnByYear.setOnClickListener(v -> {
            viewModel.setStatsMode(1);
            updateModeButtons(1);
        });

        view.findViewById(R.id.btn_stats_prev).setOnClickListener(v -> viewModel.prevPeriod());
        view.findViewById(R.id.btn_stats_next).setOnClickListener(v -> viewModel.nextPeriod());
    }

    private void updateModeButtons(int mode) {
        if (mode == 0) {
            btnByMonth.setBackgroundResource(R.drawable.bg_tab_selected);
            btnByMonth.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_white));
            btnByYear.setBackgroundResource(R.drawable.bg_tab_normal);
            btnByYear.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_secondary));
        } else {
            btnByYear.setBackgroundResource(R.drawable.bg_tab_selected);
            btnByYear.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_white));
            btnByMonth.setBackgroundResource(R.drawable.bg_tab_normal);
            btnByMonth.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_secondary));
        }
    }

    private void observeData() {
        viewModel.getPeriodTitle().observe(getViewLifecycleOwner(),
                title -> tvStatsPeriod.setText(title));

        viewModel.getTypeSums().observe(getViewLifecycleOwner(), typeSums -> {
            double income = 0, expense = 0;
            if (typeSums != null) {
                for (TypeSum sum : typeSums) {
                    if (sum.type == 1) income = sum.total;
                    else expense = sum.total;
                }
            }
            double profit = income - expense;

            tvStatsIncome.setText(String.format(Locale.CHINA, "￥%.2f", income));
            tvStatsExpense.setText(String.format(Locale.CHINA, "￥%.2f", expense));
            tvStatsProfit.setText(String.format(Locale.CHINA, "￥%.2f", profit));
        });

        viewModel.getExpenseCategories().observe(getViewLifecycleOwner(), this::buildExpenseList);
    }

    private void buildExpenseList(List<CategorySum> categories) {
        layoutExpenseCategories.removeAllViews();

        if (categories == null || categories.isEmpty()) {
            tvNoExpense.setVisibility(View.VISIBLE);
            return;
        }
        tvNoExpense.setVisibility(View.GONE);

        // 计算总支出
        double total = 0;
        for (CategorySum cat : categories) {
            total += cat.total;
        }

        LayoutInflater inflater = LayoutInflater.from(requireContext());

        for (CategorySum cat : categories) {
            View item = inflater.inflate(R.layout.item_expense_category,
                    layoutExpenseCategories, false);

            ImageView ivIcon = item.findViewById(R.id.iv_cat_icon);
            TextView tvName = item.findViewById(R.id.tv_cat_name);
            TextView tvAmount = item.findViewById(R.id.tv_cat_amount);
            TextView tvPercent = item.findViewById(R.id.tv_cat_percent);
            ProgressBar progressBar = item.findViewById(R.id.progress_cat);

            ivIcon.setImageResource(CategoryHelper.getIcon(cat.category));
            tvName.setText(cat.category);
            tvAmount.setText(String.format(Locale.CHINA, "￥%.2f", cat.total));

            double percent = total > 0 ? (cat.total / total * 100) : 0;
            tvPercent.setText(String.format(Locale.CHINA, "%.1f%%", percent));
            progressBar.setProgress((int) percent);

            layoutExpenseCategories.addView(item);
        }
    }
}
