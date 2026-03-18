package com.bookkeeping.ui.bill;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import com.bookkeeping.data.db.entity.Record;
import com.bookkeeping.data.db.entity.TypeSum;
import com.bookkeeping.data.repository.RecordRepository;
import com.bookkeeping.util.DateHelper;

import java.util.Calendar;
import java.util.List;

public class BillViewModel extends AndroidViewModel {

    private final RecordRepository recordRepository;

    // 当前选中的年月
    private final MutableLiveData<int[]> currentYearMonth = new MutableLiveData<>();

    // 时间维度：0=日, 1=周, 2=月
    private final MutableLiveData<Integer> timeDimension = new MutableLiveData<>(0);

    // 当前月份的记录列表
    private final LiveData<List<Record>> records;

    // 当前月份的收支汇总
    private final LiveData<List<TypeSum>> typeSums;

    // 月份标题文本
    private final MutableLiveData<String> monthTitle = new MutableLiveData<>();

    public BillViewModel(@NonNull Application application) {
        super(application);
        recordRepository = new RecordRepository(application);

        // 默认当前月
        int year = DateHelper.getCurrentYear();
        int month = DateHelper.getCurrentMonth();
        currentYearMonth.setValue(new int[]{year, month});
        updateMonthTitle(year, month);

        // 记录列表：根据月份变化自动查询
        records = Transformations.switchMap(currentYearMonth, ym -> {
            long start = DateHelper.getMonthStart(ym[0], ym[1]);
            long end = DateHelper.getMonthEnd(ym[0], ym[1]);
            return recordRepository.getRecordsByDateRange(start, end);
        });

        // 收支汇总
        typeSums = Transformations.switchMap(currentYearMonth, ym -> {
            long start = DateHelper.getMonthStart(ym[0], ym[1]);
            long end = DateHelper.getMonthEnd(ym[0], ym[1]);
            return recordRepository.getSumByTypeInRange(start, end);
        });
    }

    public void prevMonth() {
        int[] ym = currentYearMonth.getValue();
        if (ym == null) return;
        Calendar cal = Calendar.getInstance();
        cal.set(ym[0], ym[1], 1);
        cal.add(Calendar.MONTH, -1);
        int newYear = cal.get(Calendar.YEAR);
        int newMonth = cal.get(Calendar.MONTH);
        currentYearMonth.setValue(new int[]{newYear, newMonth});
        updateMonthTitle(newYear, newMonth);
    }

    public void nextMonth() {
        int[] ym = currentYearMonth.getValue();
        if (ym == null) return;
        Calendar cal = Calendar.getInstance();
        cal.set(ym[0], ym[1], 1);
        cal.add(Calendar.MONTH, 1);
        int newYear = cal.get(Calendar.YEAR);
        int newMonth = cal.get(Calendar.MONTH);
        currentYearMonth.setValue(new int[]{newYear, newMonth});
        updateMonthTitle(newYear, newMonth);
    }

    private void updateMonthTitle(int year, int month) {
        monthTitle.setValue(String.format("%d年%d月", year, month + 1));
    }

    public LiveData<List<Record>> getRecords() {
        return records;
    }

    public LiveData<List<TypeSum>> getTypeSums() {
        return typeSums;
    }

    public LiveData<String> getMonthTitle() {
        return monthTitle;
    }

    public LiveData<Integer> getTimeDimension() {
        return timeDimension;
    }

    public void setTimeDimension(int dimension) {
        timeDimension.setValue(dimension);
    }

    public void deleteRecord(Record record) {
        recordRepository.delete(record);
    }
}
