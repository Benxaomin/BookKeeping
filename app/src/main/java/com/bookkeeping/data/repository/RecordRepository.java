package com.bookkeeping.data.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.bookkeeping.data.db.AppDatabase;
import com.bookkeeping.data.db.dao.RecordDao;
import com.bookkeeping.data.db.entity.AccountBalance;
import com.bookkeeping.data.db.entity.CategorySum;
import com.bookkeeping.data.db.entity.Record;
import com.bookkeeping.data.db.entity.TypeSum;

import java.util.List;

public class RecordRepository {

    private final RecordDao recordDao;

    public RecordRepository(Application application) {
        AppDatabase db = AppDatabase.getDatabase(application);
        recordDao = db.recordDao();
    }

    // ========== 插入/更新/删除 ==========

    public void insert(Record record) {
        AppDatabase.databaseWriteExecutor.execute(() -> recordDao.insert(record));
    }

    public void update(Record record) {
        AppDatabase.databaseWriteExecutor.execute(() -> recordDao.update(record));
    }

    public void delete(Record record) {
        AppDatabase.databaseWriteExecutor.execute(() -> recordDao.delete(record));
    }

    // ========== 查询 ==========

    public LiveData<List<Record>> getRecordsByDateRange(long start, long end) {
        return recordDao.getRecordsByDateRange(start, end);
    }

    public LiveData<List<Record>> getRecentRecords(int limit) {
        return recordDao.getRecentRecords(limit);
    }

    public LiveData<List<TypeSum>> getSumByTypeInRange(long start, long end) {
        return recordDao.getSumByTypeInRange(start, end);
    }

    public LiveData<List<CategorySum>> getExpenseSumByCategory(long start, long end) {
        return recordDao.getExpenseSumByCategory(start, end);
    }

    public LiveData<List<CategorySum>> getIncomeSumByCategory(long start, long end) {
        return recordDao.getIncomeSumByCategory(start, end);
    }

    public LiveData<List<AccountBalance>> getAccountBalanceByDateRange(long start, long end) {
        return recordDao.getAccountBalanceByDateRange(start, end);
    }

    public LiveData<Double> getTotalIncomeInRange(long start, long end) {
        return recordDao.getTotalIncomeInRange(start, end);
    }

    public LiveData<Double> getTotalExpenseInRange(long start, long end) {
        return recordDao.getTotalExpenseInRange(start, end);
    }

    /** 同步获取单条记录（在后台线程调用） */
    public Record getRecordById(long id) {
        return recordDao.getRecordById(id);
    }
}
