package com.bookkeeping.ui.home;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import com.bookkeeping.data.db.entity.AccountBalance;
import com.bookkeeping.data.db.entity.Record;
import com.bookkeeping.data.db.entity.TypeSum;
import com.bookkeeping.data.repository.AccountRepository;
import com.bookkeeping.data.repository.RecordRepository;
import com.bookkeeping.util.DateHelper;
import com.bookkeeping.data.db.entity.Account;

import java.util.List;

public class HomeViewModel extends AndroidViewModel {

    private final RecordRepository recordRepository;
    private final AccountRepository accountRepository;

    // 金额可见性
    private final MutableLiveData<Boolean> amountVisible = new MutableLiveData<>(false);

    // 余额计算的时间范围
    private final MutableLiveData<long[]> balanceDateRange = new MutableLiveData<>();

    // 今日收支
    private final LiveData<List<TypeSum>> todaySums;

    // 最近5条记录
    private final LiveData<List<Record>> recentRecords;

    // 账户余额（按时间范围动态计算）
    private final LiveData<List<AccountBalance>> accountBalances;

    // 所有账户
    private final LiveData<List<Account>> allAccounts;

    // 时间范围显示文本
    private final MutableLiveData<String> dateRangeText = new MutableLiveData<>();

    public HomeViewModel(@NonNull Application application) {
        super(application);
        recordRepository = new RecordRepository(application);
        accountRepository = new AccountRepository(application);

        // 默认时间范围为当前年
        int year = DateHelper.getCurrentYear();
        balanceDateRange.setValue(new long[]{
                DateHelper.getYearStart(year),
                DateHelper.getYearEnd(year)
        });
        dateRangeText.setValue(year + "年1月～" + year + "年12月");

        // 今日收支
        todaySums = recordRepository.getSumByTypeInRange(
                DateHelper.getTodayStart(), DateHelper.getTodayEnd());

        // 最近5条记录
        recentRecords = recordRepository.getRecentRecords(5);

        // 账户余额：根据时间范围变化自动重新查询
        accountBalances = Transformations.switchMap(balanceDateRange, range ->
                recordRepository.getAccountBalanceByDateRange(range[0], range[1]));

        // 所有账户
        allAccounts = accountRepository.getAllAccounts();
    }

    public LiveData<Boolean> getAmountVisible() {
        return amountVisible;
    }

    public void toggleAmountVisibility() {
        Boolean current = amountVisible.getValue();
        amountVisible.setValue(current == null || !current);
    }

    public void setBalanceDateRange(long start, long end, String displayText) {
        balanceDateRange.setValue(new long[]{start, end});
        dateRangeText.setValue(displayText);
    }

    public LiveData<String> getDateRangeText() {
        return dateRangeText;
    }

    public LiveData<List<TypeSum>> getTodaySums() {
        return todaySums;
    }

    public LiveData<List<Record>> getRecentRecords() {
        return recentRecords;
    }

    public LiveData<List<AccountBalance>> getAccountBalances() {
        return accountBalances;
    }

    public LiveData<List<Account>> getAllAccounts() {
        return allAccounts;
    }

    public void deleteRecord(Record record) {
        recordRepository.delete(record);
    }
}
