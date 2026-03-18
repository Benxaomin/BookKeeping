package com.bookkeeping.data.db.entity;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "records",
        foreignKeys = @ForeignKey(
                entity = Account.class,
                parentColumns = "id",
                childColumns = "accountId",
                onDelete = ForeignKey.CASCADE),
        indices = {@Index("accountId"), @Index("date")})
public class Record {

    @PrimaryKey(autoGenerate = true)
    public long id;

    /** 0 = 支出, 1 = 收入 */
    public int type;

    /** 金额 */
    public double amount;

    /** 分类名称 */
    public String category;

    /** 关联的账户ID */
    public long accountId;

    /** 备注 */
    public String note;

    /** 汇款人信息（收入-客户汇款时填写，如姓名/微信号/手机号） */
    public String payer;

    /** 记账日期时间戳（毫秒） */
    public long date;

    /** 创建时间戳（毫秒） */
    public long createdAt;

    public Record() {
    }

    @Ignore
    public Record(int type, double amount, String category, long accountId,
                  String note, String payer, long date) {
        this.type = type;
        this.amount = amount;
        this.category = category;
        this.accountId = accountId;
        this.note = note;
        this.payer = payer;
        this.date = date;
        this.createdAt = System.currentTimeMillis();
    }
}
