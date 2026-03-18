package com.bookkeeping.data.db.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.bookkeeping.data.db.entity.Account;

import java.util.List;

@Dao
public interface AccountDao {

    @Insert
    long insert(Account account);

    @Insert
    void insertAll(List<Account> accounts);

    @Query("SELECT * FROM accounts ORDER BY sortOrder ASC")
    LiveData<List<Account>> getAllAccounts();

    @Query("SELECT * FROM accounts ORDER BY sortOrder ASC")
    List<Account> getAllAccountsSync();

    @Query("SELECT * FROM accounts WHERE id = :id")
    Account getAccountById(long id);

    @Query("SELECT COUNT(*) FROM accounts")
    int getAccountCount();
}
