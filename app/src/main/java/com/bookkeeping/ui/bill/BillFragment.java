package com.bookkeeping.ui.bill;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bookkeeping.R;
import com.bookkeeping.data.db.entity.Record;
import com.bookkeeping.data.db.entity.TypeSum;
import com.bookkeeping.ui.record.AddRecordActivity;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.List;
import java.util.Locale;

public class BillFragment extends Fragment {

    private BillViewModel viewModel;
    private TextView tvMonthTitle, tvBillIncome, tvBillExpense, tvBillProfit, tvBillEmpty;
    private Button tabDay, tabWeek, tabMonth;
    private RecyclerView rvBillRecords;
    private BillAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_bill, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(BillViewModel.class);

        initViews(view);
        setupListeners(view);
        observeData();
    }

    private void initViews(View view) {
        tvMonthTitle = view.findViewById(R.id.tv_month_title);
        tvBillIncome = view.findViewById(R.id.tv_bill_income);
        tvBillExpense = view.findViewById(R.id.tv_bill_expense);
        tvBillProfit = view.findViewById(R.id.tv_bill_profit);
        tvBillEmpty = view.findViewById(R.id.tv_bill_empty);

        tabDay = view.findViewById(R.id.tab_day);
        tabWeek = view.findViewById(R.id.tab_week);
        tabMonth = view.findViewById(R.id.tab_month);

        rvBillRecords = view.findViewById(R.id.rv_bill_records);
        rvBillRecords.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new BillAdapter();
        adapter.setOnRecordActionListener(new BillAdapter.OnRecordActionListener() {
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
        rvBillRecords.setAdapter(adapter);

        // 默认选中"按日"
        updateTabStyle(0);
    }

    private void setupListeners(View view) {
        view.findViewById(R.id.btn_prev_month).setOnClickListener(v -> viewModel.prevMonth());
        view.findViewById(R.id.btn_next_month).setOnClickListener(v -> viewModel.nextMonth());

        tabDay.setOnClickListener(v -> {
            viewModel.setTimeDimension(0);
            updateTabStyle(0);
        });
        tabWeek.setOnClickListener(v -> {
            viewModel.setTimeDimension(1);
            updateTabStyle(1);
        });
        tabMonth.setOnClickListener(v -> {
            viewModel.setTimeDimension(2);
            updateTabStyle(2);
        });
    }

    private void updateTabStyle(int selected) {
        Button[] tabs = {tabDay, tabWeek, tabMonth};
        for (int i = 0; i < tabs.length; i++) {
            if (i == selected) {
                tabs[i].setBackgroundResource(R.drawable.bg_tab_selected);
                tabs[i].setTextColor(ContextCompat.getColor(requireContext(), R.color.text_white));
            } else {
                tabs[i].setBackgroundResource(R.drawable.bg_tab_normal);
                tabs[i].setTextColor(ContextCompat.getColor(requireContext(), R.color.text_secondary));
            }
        }
    }

    private void observeData() {
        viewModel.getMonthTitle().observe(getViewLifecycleOwner(),
                title -> tvMonthTitle.setText(title));

        viewModel.getTypeSums().observe(getViewLifecycleOwner(), typeSums -> {
            double income = 0, expense = 0;
            if (typeSums != null) {
                for (TypeSum sum : typeSums) {
                    if (sum.type == 1) income = sum.total;
                    else expense = sum.total;
                }
            }
            double profit = income - expense;
            tvBillIncome.setText(String.format(Locale.CHINA, "￥%.2f", income));
            tvBillExpense.setText(String.format(Locale.CHINA, "￥%.2f", expense));
            tvBillProfit.setText(String.format(Locale.CHINA, "￥%.2f", profit));
        });

        viewModel.getRecords().observe(getViewLifecycleOwner(), records -> {
            adapter.setRecords(records);
            boolean empty = records == null || records.isEmpty();
            tvBillEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
            rvBillRecords.setVisibility(empty ? View.GONE : View.VISIBLE);
        });
    }
}
