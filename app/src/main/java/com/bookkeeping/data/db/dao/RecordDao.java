package com.bookkeeping.data.db.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.bookkeeping.data.db.entity.AccountBalance;
import com.bookkeeping.data.db.entity.CategorySum;
import com.bookkeeping.data.db.entity.Record;
import com.bookkeeping.data.db.entity.TypeSum;

import java.util.List;

@Dao
public interface RecordDao {

    @Insert
    long insert(Record record);

    @Update
    void update(Record record);

    @Delete
    void delete(Record record);

    @Query("SELECT * FROM records WHERE id = :id")
    Record getRecordById(long id);

    /** 按日期范围查询所有记录，按日期降序 */
    @Query("SELECT * FROM records WHERE date BETWEEN :start AND :end ORDER BY date DESC")
    LiveData<List<Record>> getRecordsByDateRange(long start, long end);

    /** 查询最近N条记录 */
    @Query("SELECT * FROM records ORDER BY date DESC, createdAt DESC LIMIT :limit")
    LiveData<List<Record>> getRecentRecords(int limit);

    /** 按类型汇总：指定时间范围内的收入/支出总和 */
    @Query("SELECT type, SUM(amount) as total FROM records WHERE date BETWEEN :start AND :end GROUP BY type")
    LiveData<List<TypeSum>> getSumByTypeInRange(long start, long end);

    /** 按分类汇总支出：指定时间范围内每个分类的支出总和 */
    @Query("SELECT category, SUM(amount) as total FROM records WHERE type = 0 AND date BETWEEN :start AND :end GROUP BY category ORDER BY total DESC")
    LiveData<List<CategorySum>> getExpenseSumByCategory(long start, long end);

    /** 按分类汇总收入：指定时间范围内每个分类的收入总和 */
    @Query("SELECT category, SUM(amount) as total FROM records WHERE type = 1 AND date BETWEEN :start AND :end GROUP BY category ORDER BY total DESC")
    LiveData<List<CategorySum>> getIncomeSumByCategory(long start, long end);

    /** 按账户+时间范围计算余额（收入总和 - 支出总和） */
    @Query("SELECT accountId, " +
            "SUM(CASE WHEN type = 1 THEN amount ELSE 0 END) - " +
            "SUM(CASE WHEN type = 0 THEN amount ELSE 0 END) as balance " +
            "FROM records WHERE date BETWEEN :start AND :end GROUP BY accountId")
    LiveData<List<AccountBalance>> getAccountBalanceByDateRange(long start, long end);

    /** 指定时间范围内的总收入 */
    @Query("SELECT COALESCE(SUM(amount), 0) FROM records WHERE type = 1 AND date BETWEEN :start AND :end")
    LiveData<Double> getTotalIncomeInRange(long start, long end);

    /** 指定时间范围内的总支出 */
    @Query("SELECT COALESCE(SUM(amount), 0) FROM records WHERE type = 0 AND date BETWEEN :start AND :end")
    LiveData<Double> getTotalExpenseInRange(long start, long end);
}
