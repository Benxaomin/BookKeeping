package com.bookkeeping.ui.record;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bookkeeping.R;
import com.bookkeeping.util.CategoryHelper;

public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.ViewHolder> {

    private String[] categories;
    private int selectedPosition = -1;
    private OnCategorySelectedListener listener;

    public interface OnCategorySelectedListener {
        void onCategorySelected(String category, int position);
    }

    public CategoryAdapter(String[] categories) {
        this.categories = categories;
    }

    public void setCategories(String[] categories, int defaultSelected) {
        this.categories = categories;
        this.selectedPosition = defaultSelected;
        notifyDataSetChanged();
    }

    public void setOnCategorySelectedListener(OnCategorySelectedListener listener) {
        this.listener = listener;
    }

    public String getSelectedCategory() {
        if (selectedPosition >= 0 && selectedPosition < categories.length) {
            return categories[selectedPosition];
        }
        return null;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_category, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        String category = categories[position];
        holder.tvName.setText(category);
        holder.ivIcon.setImageResource(CategoryHelper.getIcon(category));

        // 选中状态
        holder.itemView.setBackgroundResource(position == selectedPosition ?
                R.drawable.bg_category_selected : R.drawable.bg_category_normal);

        holder.itemView.setOnClickListener(v -> {
            int oldPos = selectedPosition;
            selectedPosition = holder.getAdapterPosition();
            notifyItemChanged(oldPos);
            notifyItemChanged(selectedPosition);
            if (listener != null) {
                listener.onCategorySelected(category, selectedPosition);
            }
        });
    }

    @Override
    public int getItemCount() {
        return categories != null ? categories.length : 0;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivIcon;
        TextView tvName;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivIcon = itemView.findViewById(R.id.iv_icon);
            tvName = itemView.findViewById(R.id.tv_name);
        }
    }
}
