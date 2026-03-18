package com.bookkeeping.ui.bill;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bookkeeping.R;
import com.bookkeeping.data.db.entity.Record;
import com.bookkeeping.util.CategoryHelper;
import com.bookkeeping.util.DateHelper;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class BillAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int TYPE_HEADER = 0;
    private static final int TYPE_ITEM = 1;

    private final List<Object> items = new ArrayList<>();
    private OnRecordActionListener listener;

    public interface OnRecordActionListener {
        void onEdit(Record record);
        void onDelete(Record record);
    }

    public void setOnRecordActionListener(OnRecordActionListener listener) {
        this.listener = listener;
    }

    public void setRecords(List<Record> records) {
        items.clear();
        if (records == null || records.isEmpty()) {
            notifyDataSetChanged();
            return;
        }

        // 按日期分组
        Map<String, List<Record>> grouped = new LinkedHashMap<>();
        for (Record record : records) {
            String dateKey = DateHelper.formatDate(record.date);
            grouped.computeIfAbsent(dateKey, k -> new ArrayList<>()).add(record);
        }

        for (Map.Entry<String, List<Record>> entry : grouped.entrySet()) {
            items.add(entry.getKey()); // Header (日期字符串)
            items.addAll(entry.getValue()); // Records
        }

        notifyDataSetChanged();
    }

    @Override
    public int getItemViewType(int position) {
        return items.get(position) instanceof String ? TYPE_HEADER : TYPE_ITEM;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == TYPE_HEADER) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(android.R.layout.simple_list_item_1, parent, false);
            return new HeaderViewHolder(view);
        } else {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_record, parent, false);
            return new RecordViewHolder(view);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        if (holder instanceof HeaderViewHolder) {
            ((HeaderViewHolder) holder).bind((String) items.get(position));
        } else if (holder instanceof RecordViewHolder) {
            Record record = (Record) items.get(position);
            ((RecordViewHolder) holder).bind(record);

            // 长按事件 - 编辑/删除
            holder.itemView.setOnLongClickListener(v -> {
                if (listener != null) {
                    showActionDialog(v, record);
                }
                return true;
            });
        }
    }

    private void showActionDialog(View view, Record record) {
        android.widget.PopupMenu popup = new android.widget.PopupMenu(view.getContext(), view);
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
        return items.size();
    }

    static class HeaderViewHolder extends RecyclerView.ViewHolder {
        TextView tvDate;

        HeaderViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDate = itemView.findViewById(android.R.id.text1);
        }

        void bind(String date) {
            tvDate.setText(date);
            tvDate.setTextSize(16);
            tvDate.setTextColor(0xFF757575);
            tvDate.setPadding(32, 24, 32, 8);
        }
    }

    static class RecordViewHolder extends RecyclerView.ViewHolder {
        ImageView ivIcon;
        TextView tvCategory, tvNote, tvAmount;

        RecordViewHolder(@NonNull View itemView) {
            super(itemView);
            ivIcon = itemView.findViewById(R.id.iv_category_icon);
            tvCategory = itemView.findViewById(R.id.tv_category_name);
            tvNote = itemView.findViewById(R.id.tv_note);
            tvAmount = itemView.findViewById(R.id.tv_amount);
        }

        void bind(Record record) {
            ivIcon.setImageResource(CategoryHelper.getIcon(record.category));
            tvCategory.setText(record.category);

            // 备注或汇款人信息
            String subText = "";
            if (record.payer != null && !record.payer.isEmpty()) {
                subText = "汇款人: " + record.payer;
            } else if (record.note != null && !record.note.isEmpty()) {
                subText = record.note;
            } else {
                subText = DateHelper.formatDateTime(record.date);
            }
            tvNote.setText(subText);

            if (record.type == 1) {
                tvAmount.setText(String.format(Locale.CHINA, "+￥%.2f", record.amount));
                tvAmount.setTextColor(0xFF4CAF50);
            } else {
                tvAmount.setText(String.format(Locale.CHINA, "-￥%.2f", record.amount));
                tvAmount.setTextColor(0xFFF44336);
            }
        }
    }
}
