package com.bookkeeping.data.db.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "accounts")
public class Account {

    @PrimaryKey(autoGenerate = true)
    public long id;

    /** 账户名称 */
    public String name;

    /** 账户图标资源名称 */
    public String icon;

    /** 排序顺序 */
    public int sortOrder;

    public Account() {
    }

    public Account(String name, String icon, int sortOrder) {
        this.name = name;
        this.icon = icon;
        this.sortOrder = sortOrder;
    }
}
