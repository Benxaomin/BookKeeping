package com.bookkeeping.ui.record;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.bookkeeping.data.db.AppDatabase;
import com.bookkeeping.data.db.entity.Account;
import com.bookkeeping.data.db.entity.Record;
import com.bookkeeping.data.repository.AccountRepository;
import com.bookkeeping.data.repository.RecordRepository;

import java.util.List;

public class AddRecordViewModel extends AndroidViewModel {

    private final RecordRepository recordRepository;
    private final AccountRepository accountRepository;
    private final LiveData<List<Account>> allAccounts;

    public AddRecordViewModel(@NonNull Application application) {
        super(application);
        recordRepository = new RecordRepository(application);
        accountRepository = new AccountRepository(application);
        allAccounts = accountRepository.getAllAccounts();
    }

    public LiveData<List<Account>> getAllAccounts() {
        return allAccounts;
    }

    public void saveRecord(int type, double amount, String category,
                           long accountId, String note, String payer, long date) {
        Record record = new Record(type, amount, category, accountId, note, payer, date);
        recordRepository.insert(record);
    }

    public void updateRecord(Record record) {
        recordRepository.update(record);
    }

    /** 在后台线程获取待编辑的记录 */
    public void loadRecord(long recordId, OnRecordLoadedCallback callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            Record record = recordRepository.getRecordById(recordId);
            if (callback != null) {
                callback.onRecordLoaded(record);
            }
        });
    }

    public interface OnRecordLoadedCallback {
        void onRecordLoaded(Record record);
    }
}
