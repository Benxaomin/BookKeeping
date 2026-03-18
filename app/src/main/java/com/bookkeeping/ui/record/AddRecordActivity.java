package com.bookkeeping.ui.record;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewTreeObserver;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bookkeeping.R;
import com.bookkeeping.data.db.entity.Account;
import com.bookkeeping.data.db.entity.Record;
import com.bookkeeping.ui.widget.NumberKeyboard;
import com.bookkeeping.util.CategoryHelper;
import com.bookkeeping.util.DateHelper;
import com.google.android.material.textfield.TextInputLayout;

import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class AddRecordActivity extends AppCompatActivity {

    private AddRecordViewModel viewModel;

    private TextView tvAmountDisplay, tvDate;
    private Button tabExpense, tabIncome;
    private RecyclerView rvCategories;
    private TextInputLayout layoutPayer;
    private EditText etPayer, etNote;
    private LinearLayout layoutAccountSelect;
    private NumberKeyboard numberKeyboard;
    private View layoutAmountArea;

    private CategoryAdapter categoryAdapter;
    private int currentType = 0; // 0=支出, 1=收入
    private long selectedAccountId = -1;
    private long selectedDate;
    private StringBuilder amountStr = new StringBuilder();

    // 编辑模式
    private long editRecordId = -1;
    private Record editingRecord;

    // 标记系统软键盘是否正在显示
    private boolean isSoftKeyboardVisible = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_record);

        viewModel = new ViewModelProvider(this).get(AddRecordViewModel.class);

        // 获取传入的类型（收入/支出）
        currentType = getIntent().getIntExtra("type", 0);
        editRecordId = getIntent().getLongExtra("record_id", -1);

        // 默认日期为今天
        selectedDate = System.currentTimeMillis();

        initViews();
        setupKeyboard();
        setupTypeTabs();
        setupCategories();
        observeAccounts();

        // 如果是编辑模式，加载记录数据
        if (editRecordId > 0) {
            loadEditRecord();
        }
    }

    private void initViews() {
        tvAmountDisplay = findViewById(R.id.tv_amount_display);
        tvDate = findViewById(R.id.tv_date);
        tabExpense = findViewById(R.id.tab_expense);
        tabIncome = findViewById(R.id.tab_income);
        rvCategories = findViewById(R.id.rv_categories);
        layoutPayer = findViewById(R.id.layout_payer);
        etPayer = findViewById(R.id.et_payer);
        etNote = findViewById(R.id.et_note);
        layoutAccountSelect = findViewById(R.id.layout_account_select);
        numberKeyboard = findViewById(R.id.number_keyboard);
        layoutAmountArea = findViewById(R.id.layout_amount_area);

        // 返回按钮
        findViewById(R.id.btn_back).setOnClickListener(v -> finish());

        // 日期
        tvDate.setText(DateHelper.formatDate(selectedDate));
        tvDate.setOnClickListener(v -> showDatePicker());

        // 分类RecyclerView设置为3列网格
        rvCategories.setLayoutManager(new GridLayoutManager(this, 3));

        // ===== 键盘冲突修复（增强版） =====
        // 当EditText获得焦点时，隐藏自定义数字键盘
        View.OnFocusChangeListener editTextFocusListener = (v, hasFocus) -> {
            if (hasFocus) {
                numberKeyboard.setVisibility(View.GONE);
            }
        };
        etPayer.setOnFocusChangeListener(editTextFocusListener);
        etNote.setOnFocusChangeListener(editTextFocusListener);

        // 监测软键盘状态变化
        final View rootView = findViewById(android.R.id.content);
        rootView.getViewTreeObserver().addOnGlobalLayoutListener(() -> {
            int heightDiff = rootView.getRootView().getHeight() - rootView.getHeight();
            boolean currentlyVisible = heightDiff > 200;

            if (isSoftKeyboardVisible && !currentlyVisible) {
                // 软键盘刚刚收起 → 无论EditText是否有焦点，都清除焦点并恢复数字键盘
                isSoftKeyboardVisible = false;
                etPayer.clearFocus();
                etNote.clearFocus();
                numberKeyboard.setVisibility(View.VISIBLE);
            } else if (!isSoftKeyboardVisible && currentlyVisible) {
                isSoftKeyboardVisible = true;
            }
        });

        // 点击金额显示区域时，收起系统键盘并恢复数字键盘
        layoutAmountArea.setOnClickListener(v -> {
            clearEditTextFocus();
        });

        // 点击ScrollView空白区域时，收起软键盘并恢复数字键盘
        findViewById(R.id.scroll_content).setOnClickListener(v -> {
            clearEditTextFocus();
        });
    }

    private void setupKeyboard() {
        updateConfirmButtonColor();

        numberKeyboard.setOnKeyboardListener(new NumberKeyboard.OnKeyboardListener() {
            @Override
            public void onNumberClick(String number) {
                // 限制小数点后两位
                if (amountStr.toString().contains(".")) {
                    int dotIndex = amountStr.indexOf(".");
                    if (amountStr.length() - dotIndex > 2) return;
                }
                // 防止输入过长
                if (amountStr.length() > 10) return;
                amountStr.append(number);
                updateAmountDisplay();
            }

            @Override
            public void onDotClick() {
                if (amountStr.toString().contains(".")) return;
                if (amountStr.length() == 0) amountStr.append("0");
                amountStr.append(".");
                updateAmountDisplay();
            }

            @Override
            public void onBackspaceClick() {
                if (amountStr.length() > 0) {
                    amountStr.deleteCharAt(amountStr.length() - 1);
                    updateAmountDisplay();
                }
            }

            @Override
            public void onConfirmClick() {
                saveRecord();
            }
        });
    }

    private void updateAmountDisplay() {
        String display = amountStr.length() == 0 ? "0" : amountStr.toString();
        tvAmountDisplay.setText("￥" + display);
    }

    private void setupTypeTabs() {
        updateTabUI();

        tabExpense.setOnClickListener(v -> {
            if (currentType != 0) {
                currentType = 0;
                updateTabUI();
                setupCategories();
                updateConfirmButtonColor();
                layoutPayer.setVisibility(View.GONE);
            }
        });

        tabIncome.setOnClickListener(v -> {
            if (currentType != 1) {
                currentType = 1;
                updateTabUI();
                setupCategories();
                updateConfirmButtonColor();
                // 收入模式下默认选客户汇款，显示汇款人输入框
                layoutPayer.setVisibility(View.VISIBLE);
            }
        });
    }

    private void updateTabUI() {
        if (currentType == 0) {
            tabExpense.setBackgroundResource(R.drawable.bg_btn_expense);
            tabIncome.setBackgroundResource(R.drawable.bg_tab_normal);
            tabExpense.setTextColor(ContextCompat.getColor(this, R.color.text_white));
            tabIncome.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));
            layoutAmountArea.setBackgroundColor(ContextCompat.getColor(this, R.color.primary));
        } else {
            tabIncome.setBackgroundResource(R.drawable.bg_btn_income);
            tabExpense.setBackgroundResource(R.drawable.bg_tab_normal);
            tabIncome.setTextColor(ContextCompat.getColor(this, R.color.text_white));
            tabExpense.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));
            layoutAmountArea.setBackgroundColor(ContextCompat.getColor(this, R.color.income_green_dark));
        }
    }

    private void updateConfirmButtonColor() {
        int color = currentType == 0 ?
                ContextCompat.getColor(this, R.color.expense_red) :
                ContextCompat.getColor(this, R.color.income_green);
        numberKeyboard.setConfirmButtonColor(color);
    }

    private void setupCategories() {
        String[] cats;
        int defaultSelected;

        if (currentType == 0) {
            cats = CategoryHelper.EXPENSE_CATEGORIES;
            defaultSelected = 0;
        } else {
            cats = CategoryHelper.INCOME_CATEGORIES;
            defaultSelected = 0; // 默认选中"客户汇款"
        }

        categoryAdapter = new CategoryAdapter(cats);
        categoryAdapter.setCategories(cats, defaultSelected);
        categoryAdapter.setOnCategorySelectedListener((category, position) -> {
            // 收入模式下，选中"客户汇款"时显示汇款人输入框
            if (currentType == 1) {
                layoutPayer.setVisibility("客户汇款".equals(category) ?
                        View.VISIBLE : View.GONE);
            }
            // 点击分类时，清除EditText焦点并恢复数字键盘
            clearEditTextFocus();
        });
        rvCategories.setAdapter(categoryAdapter);
    }

    private void observeAccounts() {
        viewModel.getAllAccounts().observe(this, accounts -> {
            buildAccountButtons(accounts);
        });
    }

    private void buildAccountButtons(List<Account> accounts) {
        layoutAccountSelect.removeAllViews();
        if (accounts == null || accounts.isEmpty()) return;

        // 默认选中第一个
        if (selectedAccountId < 0) {
            selectedAccountId = accounts.get(0).id;
        }

        for (Account account : accounts) {
            View btn = LayoutInflater.from(this)
                    .inflate(android.R.layout.simple_list_item_1, layoutAccountSelect, false);

            TextView tv = btn.findViewById(android.R.id.text1);
            tv.setText(account.name);
            tv.setTextSize(16);
            tv.setGravity(android.view.Gravity.CENTER);
            tv.setPadding(16, 16, 16, 16);

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            params.setMargins(4, 0, 4, 0);
            btn.setLayoutParams(params);

            updateAccountBtnStyle(tv, account.id == selectedAccountId);

            btn.setOnClickListener(v -> {
                selectedAccountId = account.id;
                // 点击账户时恢复数字键盘
                clearEditTextFocus();
                // 更新所有按钮样式
                for (int i = 0; i < layoutAccountSelect.getChildCount(); i++) {
                    View child = layoutAccountSelect.getChildAt(i);
                    TextView childTv = child.findViewById(android.R.id.text1);
                    Account acc = accounts.get(i);
                    updateAccountBtnStyle(childTv, acc.id == selectedAccountId);
                }
            });

            layoutAccountSelect.addView(btn);
        }
    }

    private void updateAccountBtnStyle(TextView tv, boolean selected) {
        tv.setBackgroundResource(selected ?
                R.drawable.bg_account_selected : R.drawable.bg_account_normal);
        tv.setTextColor(ContextCompat.getColor(this, selected ?
                R.color.primary_light : R.color.text_secondary));
    }

    private void showDatePicker() {
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(selectedDate);

        DatePickerDialog dialog = new DatePickerDialog(this,
                (view, year, month, dayOfMonth) -> {
                    Calendar selected = Calendar.getInstance();
                    selected.set(year, month, dayOfMonth);
                    selectedDate = selected.getTimeInMillis();
                    tvDate.setText(DateHelper.formatDate(selectedDate));
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH));
        dialog.show();
    }

    /** 清除EditText焦点并关闭软键盘，恢复数字键盘 */
    private void clearEditTextFocus() {
        etPayer.clearFocus();
        etNote.clearFocus();
        InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        View currentFocus = getCurrentFocus();
        if (currentFocus != null) {
            imm.hideSoftInputFromWindow(currentFocus.getWindowToken(), 0);
        }
        numberKeyboard.setVisibility(View.VISIBLE);
    }

    private void saveRecord() {
        // 验证金额
        if (amountStr.length() == 0) {
            Toast.makeText(this, "请输入金额", Toast.LENGTH_SHORT).show();
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(amountStr.toString());
        } catch (NumberFormatException e) {
            Toast.makeText(this, "金额格式不正确", Toast.LENGTH_SHORT).show();
            return;
        }

        if (amount <= 0) {
            Toast.makeText(this, "金额必须大于0", Toast.LENGTH_SHORT).show();
            return;
        }

        // 验证分类
        String category = categoryAdapter.getSelectedCategory();
        if (category == null) {
            Toast.makeText(this, "请选择分类", Toast.LENGTH_SHORT).show();
            return;
        }

        // 验证账户
        if (selectedAccountId < 0) {
            Toast.makeText(this, "请选择账户", Toast.LENGTH_SHORT).show();
            return;
        }

        // 获取备注和汇款人信息
        String note = etNote.getText().toString().trim();
        String payer = "";
        if (currentType == 1 && "客户汇款".equals(category)) {
            payer = etPayer.getText().toString().trim();
        }

        if (editingRecord != null) {
            // 编辑模式
            editingRecord.type = currentType;
            editingRecord.amount = amount;
            editingRecord.category = category;
            editingRecord.accountId = selectedAccountId;
            editingRecord.note = note;
            editingRecord.payer = payer;
            editingRecord.date = selectedDate;
            viewModel.updateRecord(editingRecord);
        } else {
            // 新增模式
            viewModel.saveRecord(currentType, amount, category,
                    selectedAccountId, note, payer, selectedDate);
        }

        Toast.makeText(this, "保存成功", Toast.LENGTH_SHORT).show();
        finish();
    }

    private void loadEditRecord() {
        viewModel.loadRecord(editRecordId, record -> {
            if (record != null) {
                editingRecord = record;
                runOnUiThread(() -> fillEditData(record));
            }
        });
    }

    private void fillEditData(Record record) {
        currentType = record.type;
        updateTabUI();
        updateConfirmButtonColor();

        // 设置金额
        amountStr = new StringBuilder(String.valueOf(record.amount));
        // 去掉末尾的 .0
        if (amountStr.toString().endsWith(".0")) {
            amountStr.delete(amountStr.length() - 2, amountStr.length());
        }
        updateAmountDisplay();

        // 设置分类
        setupCategories();

        // 设置账户
        selectedAccountId = record.accountId;

        // 设置日期
        selectedDate = record.date;
        tvDate.setText(DateHelper.formatDate(selectedDate));

        // 设置备注
        if (record.note != null) etNote.setText(record.note);

        // 设置汇款人信息
        if (record.payer != null && !record.payer.isEmpty()) {
            layoutPayer.setVisibility(View.VISIBLE);
            etPayer.setText(record.payer);
        }
    }
}
