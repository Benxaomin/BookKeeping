package com.bookkeeping.ui.widget;

import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;

import com.bookkeeping.R;

/**
 * 自定义大数字键盘，专为中老年用户设计
 */
public class NumberKeyboard extends LinearLayout {

    private OnKeyboardListener listener;
    private Button btnConfirm;

    public interface OnKeyboardListener {
        void onNumberClick(String number);
        void onDotClick();
        void onBackspaceClick();
        void onConfirmClick();
    }

    public NumberKeyboard(Context context) {
        super(context);
        init(context);
    }

    public NumberKeyboard(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public NumberKeyboard(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        LayoutInflater.from(context).inflate(R.layout.widget_number_keyboard, this, true);

        // 数字按键 0-9
        int[] keyIds = {
                R.id.key_0, R.id.key_1, R.id.key_2, R.id.key_3, R.id.key_4,
                R.id.key_5, R.id.key_6, R.id.key_7, R.id.key_8, R.id.key_9
        };

        for (int i = 0; i < keyIds.length; i++) {
            final String number = String.valueOf(i);
            findViewById(keyIds[i]).setOnClickListener(v -> {
                if (listener != null) listener.onNumberClick(number);
            });
        }

        // 小数点
        findViewById(R.id.key_dot).setOnClickListener(v -> {
            if (listener != null) listener.onDotClick();
        });

        // 退格
        findViewById(R.id.key_backspace).setOnClickListener(v -> {
            if (listener != null) listener.onBackspaceClick();
        });

        // 确认
        btnConfirm = findViewById(R.id.key_confirm);
        btnConfirm.setOnClickListener(v -> {
            if (listener != null) listener.onConfirmClick();
        });
    }

    public void setOnKeyboardListener(OnKeyboardListener listener) {
        this.listener = listener;
    }

    /** 设置确认按钮的颜色（收入绿/支出红） */
    public void setConfirmButtonColor(int color) {
        btnConfirm.setBackgroundColor(color);
    }
}
