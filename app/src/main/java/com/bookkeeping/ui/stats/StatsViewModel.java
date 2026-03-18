package com.bookkeeping.ui.stats;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import com.bookkeeping.data.db.entity.CategorySum;
import com.bookkeeping.data.db.entity.TypeSum;
import com.bookkeeping.data.repository.RecordRepository;
import com.bookkeeping.util.DateHelper;

import java.util.Calendar;
import java.util.List;

public class StatsViewModel extends AndroidViewModel {

    private final RecordRepository recordRepository;

    // 统计模式：0=按月, 1=按年
    private final MutableLiveData<Integer> statsMode = new MutableLiveData<>(0);

    // 当前查询的时间范围
    private final MutableLiveData<long[]> dateRange = new MutableLiveData<>();

    // 标题文本
    private final MutableLiveData<String> periodTitle = new MutableLiveData<>();

    // 当前年、月
    private int currentYear;
    private int currentMonth;

    // 收支汇总
    private final LiveData<List<TypeSum>> typeSums;

    // 支出分类汇总
    private final LiveData<List<CategorySum>> expenseCategories;

    public StatsViewModel(@NonNull Application application) {
        super(application);
        recordRepository = new RecordRepository(application);

        currentYear = DateHelper.getCurrentYear();
        currentMonth = DateHelper.getCurrentMonth();

        // 默认月度模式
        updateDateRange();

        // 收支汇总
        typeSums = Transformations.switchMap(dateRange, range ->
                recordRepository.getSumByTypeInRange(range[0], range[1]));

        // 支出分类汇总
        expenseCategories = Transformations.switchMap(dateRange, range ->
                recordRepository.getExpenseSumByCategory(range[0], range[1]));
    }

    /** 切换统计模式 */
    public void setStatsMode(int mode) {
        if (mode != getStatsModeValue()) {
            statsMode.setValue(mode);
            currentYear = DateHelper.getCurrentYear();
            currentMonth = DateHelper.getCurrentMonth();
            updateDateRange();
        }
    }

    public LiveData<Integer> getStatsMode() {
        return statsMode;
    }

    private int getStatsModeValue() {
        Integer v = statsMode.getValue();
        return v != null ? v : 0;
    }

    /** 上一个时间段 */
    public void prevPeriod() {
        if (getStatsModeValue() == 0) {
            // 月度：上一月
            Calendar cal = Calendar.getInstance();
            cal.set(currentYear, currentMonth, 1);
            cal.add(Calendar.MONTH, -1);
            currentYear = cal.get(Calendar.YEAR);
            currentMonth = cal.get(Calendar.MONTH);
        } else {
            // 年度：上一年
            currentYear--;
        }
        updateDateRange();
    }

    /** 下一个时间段 */
    public void nextPeriod() {
        if (getStatsModeValue() == 0) {
            Calendar cal = Calendar.getInstance();
            cal.set(currentYear, currentMonth, 1);
            cal.add(Calendar.MONTH, 1);
            currentYear = cal.get(Calendar.YEAR);
            currentMonth = cal.get(Calendar.MONTH);
        } else {
            currentYear++;
        }
        updateDateRange();
    }

    private void updateDateRange() {
        long start, end;
        String title;

        if (getStatsModeValue() == 0) {
            // 月度
            start = DateHelper.getMonthStart(currentYear, currentMonth);
            end = DateHelper.getMonthEnd(currentYear, currentMonth);
            title = String.format("%d年%d月", currentYear, currentMonth + 1);
        } else {
            // 年度
            start = DateHelper.getYearStart(currentYear);
            end = DateHelper.getYearEnd(currentYear);
            title = currentYear + "年";
        }

        dateRange.setValue(new long[]{start, end});
        periodTitle.setValue(title);
    }

    public LiveData<String> getPeriodTitle() {
        return periodTitle;
    }

    public LiveData<List<TypeSum>> getTypeSums() {
        return typeSums;
    }

    public LiveData<List<CategorySum>> getExpenseCategories() {
        return expenseCategories;
    }
}
