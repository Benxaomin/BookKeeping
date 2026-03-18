package com.bookkeeping.data.db;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

import com.bookkeeping.data.db.dao.AccountDao;
import com.bookkeeping.data.db.dao.RecordDao;
import com.bookkeeping.data.db.entity.Account;
import com.bookkeeping.data.db.entity.Record;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Database(entities = {Record.class, Account.class}, version = 2, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    public abstract RecordDao recordDao();
    public abstract AccountDao accountDao();

    private static volatile AppDatabase INSTANCE;

    public static final ExecutorService databaseWriteExecutor =
            Executors.newFixedThreadPool(4);

    /** 数据库迁移：v1 -> v2，调整账户排序顺序为 微信→支付宝→银行卡→现金 */
    static final Migration MIGRATION_1_2 = new Migration(1, 2) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            database.execSQL("UPDATE accounts SET sortOrder = 0 WHERE name = '微信'");
            database.execSQL("UPDATE accounts SET sortOrder = 1 WHERE name = '支付宝'");
            database.execSQL("UPDATE accounts SET sortOrder = 2 WHERE name = '银行卡'");
            database.execSQL("UPDATE accounts SET sortOrder = 3 WHERE name = '现金'");
        }
    };

    public static AppDatabase getDatabase(final Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    "bookkeeping_db")
                            .addMigrations(MIGRATION_1_2)
                            .addCallback(new RoomDatabase.Callback() {
                                @Override
                                public void onCreate(@NonNull SupportSQLiteDatabase db) {
                                    super.onCreate(db);
                                    // 首次创建数据库时预填充默认账户
                                    // 顺序：微信→支付宝→银行卡→现金
                                    databaseWriteExecutor.execute(() -> {
                                        AccountDao accountDao = INSTANCE.accountDao();
                                        if (accountDao.getAccountCount() == 0) {
                                            List<Account> defaults = new ArrayList<>();
                                            defaults.add(new Account("微信", "wechat", 0));
                                            defaults.add(new Account("支付宝", "alipay", 1));
                                            defaults.add(new Account("银行卡", "bank", 2));
                                            defaults.add(new Account("现金", "cash", 3));
                                            accountDao.insertAll(defaults);
                                        }
                                    });
                                }
                            })
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}
