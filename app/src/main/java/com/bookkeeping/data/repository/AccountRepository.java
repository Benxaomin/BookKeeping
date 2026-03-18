package com.bookkeeping.data.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.bookkeeping.data.db.AppDatabase;
import com.bookkeeping.data.db.dao.AccountDao;
import com.bookkeeping.data.db.entity.Account;

import java.util.List;

public class AccountRepository {

    private final AccountDao accountDao;

    public AccountRepository(Application application) {
        AppDatabase db = AppDatabase.getDatabase(application);
        accountDao = db.accountDao();
    }

    public LiveData<List<Account>> getAllAccounts() {
        return accountDao.getAllAccounts();
    }

    public List<Account> getAllAccountsSync() {
        return accountDao.getAllAccountsSync();
    }

    public Account getAccountById(long id) {
        return accountDao.getAccountById(id);
    }
}
