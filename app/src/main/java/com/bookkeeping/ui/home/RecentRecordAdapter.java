package com.bookkeeping.ui.home;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bookkeeping.R;
import com.bookkeeping.data.db.entity.Record;
import com.bookkeeping.util.CategoryHelper;
import com.bookkeeping.util.DateHelper;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class RecentRecordAdapter extends RecyclerView.Adapter<RecentRecordAdapter.ViewHolder> {

    private List<Record> records = new ArrayList<>();
    private OnRecordActionListener listener;

    public interface OnRecordActionListener {
        void onEdit(Record record);
        void onDelete(Record record);
    }

    public void setOnRecordActionListener(OnRecordActionListener listener) {
        this.listener = listener;
    }

    public void setRecords(List<Record> records) {
        this.records = records != null ? records : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_record, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Record record = records.get(position);

        // 分类图标
        holder.ivCategoryIcon.setImageResource(CategoryHelper.getIcon(record.category));

        // 分类名称
        holder.tvCategoryName.setText(record.category);

        // 备注/汇款人信息
        String subText = "";
        if (record.payer != null && !record.payer.isEmpty()) {
            subText = record.payer;
        } else if (record.note != null && !record.note.isEmpty()) {
            subText = record.note;
        } else {
            subText = DateHelper.formatDateTime(record.date);
        }
        holder.tvNote.setText(subText);

        // 金额
        String amountText;
        if (record.type == 1) {
            amountText = String.format(Locale.CHINA, "+￥%.2f", record.amount);
            holder.tvAmount.setTextColor(holder.itemView.getContext()
                    .getResources().getColor(R.color.income_green, null));
        } else {
            amountText = String.format(Locale.CHINA, "-￥%.2f", record.amount);
            holder.tvAmount.setTextColor(holder.itemView.getContext()
                    .getResources().getColor(R.color.expense_red, null));
        }
        holder.tvAmount.setText(amountText);

        // 长按事件 - 弹出编辑/删除菜单
        holder.itemView.setOnLongClickListener(v -> {
            if (listener != null) {
                showActionPopup(v, record);
            }
            return true;
        });
    }

    private void showActionPopup(View view, Record record) {
        PopupMenu popup = new PopupMenu(view.getContext(), view);
        popup.getMenu().add(0, 1, 0, "编辑");
        popup.getMenu().add(0, 2, 1, "删除");
        popup.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == 1 && listener != null) {
                listener.onEdit(record);
                return true;
            } else if (item.getItemId() == 2 && listener != null) {
                listener.onDelete(record);
                return true;
            }
            return false;
        });
        popup.show();
    }

    @Override
    public int getItemCount() {
        return records.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivCategoryIcon;
        TextView tvCategoryName;
        TextView tvNote;
        TextView tvAmount;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivCategoryIcon = itemView.findViewById(R.id.iv_category_icon);
            tvCategoryName = itemView.findViewById(R.id.tv_category_name);
            tvNote = itemView.findViewById(R.id.tv_note);
            tvAmount = itemView.findViewById(R.id.tv_amount);
        }
    }
}
