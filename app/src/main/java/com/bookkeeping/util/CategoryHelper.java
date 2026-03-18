package com.bookkeeping.util;

import com.bookkeeping.R;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 分类辅助工具类，管理分类名称、图标、颜色的映射
 */
public class CategoryHelper {

    // 支出分类
    public static final String[] EXPENSE_CATEGORIES = {
            "进货采购", "房租水电", "人工工资", "运输物流", "餐饮招待", "杂费其他"
    };

    // 收入分类
    public static final String[] INCOME_CATEGORIES = {
            "客户汇款", "营业收入"
    };

    private static final Map<String, Integer> ICON_MAP = new LinkedHashMap<>();
    private static final Map<String, Integer> COLOR_MAP = new LinkedHashMap<>();

    static {
        // 支出图标
        ICON_MAP.put("进货采购", R.drawable.ic_purchase);
        ICON_MAP.put("房租水电", R.drawable.ic_rent);
        ICON_MAP.put("人工工资", R.drawable.ic_salary);
        ICON_MAP.put("运输物流", R.drawable.ic_transport);
        ICON_MAP.put("餐饮招待", R.drawable.ic_food);
        ICON_MAP.put("杂费其他", R.drawable.ic_other);

        // 收入图标
        ICON_MAP.put("客户汇款", R.drawable.ic_transfer);
        ICON_MAP.put("营业收入", R.drawable.ic_sales);

        // 分类颜色
        COLOR_MAP.put("进货采购", 0xFFFF9800);
        COLOR_MAP.put("房租水电", 0xFF795548);
        COLOR_MAP.put("人工工资", 0xFF3F51B5);
        COLOR_MAP.put("运输物流", 0xFF607D8B);
        COLOR_MAP.put("餐饮招待", 0xFFE91E63);
        COLOR_MAP.put("杂费其他", 0xFF9E9E9E);
        COLOR_MAP.put("客户汇款", 0xFF4CAF50);
        COLOR_MAP.put("营业收入", 0xFF2196F3);
    }

    public static int getIcon(String category) {
        Integer icon = ICON_MAP.get(category);
        return icon != null ? icon : R.drawable.ic_other;
    }

    public static int getColor(String category) {
        Integer color = COLOR_MAP.get(category);
        return color != null ? color : 0xFF9E9E9E;
    }

    /** 获取账户对应的背景颜色资源ID */
    public static int getAccountBgColor(String accountName) {
        switch (accountName) {
            case "现金": return R.color.account_cash_bg;
            case "银行卡": return R.color.account_bank_bg;
            case "微信": return R.color.account_wechat_bg;
            case "支付宝": return R.color.account_alipay_bg;
            default: return R.color.surface;
        }
    }
}
