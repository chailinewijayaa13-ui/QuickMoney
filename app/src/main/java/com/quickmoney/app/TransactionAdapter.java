package com.quickmoney.app;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class TransactionAdapter extends RecyclerView.Adapter<TransactionAdapter.ViewHolder> {

    private List<TransactionModel> list;

    public TransactionAdapter(List<TransactionModel> list) {
        this.list = list;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_transaction, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        TransactionModel model = list.get(position);
        holder.tvType.setText(model.getType());
        holder.tvTime.setText(model.getFormattedTime());
        holder.tvAmount.setText(model.getTotal());
        
        // Color coding
        if (model.getType().toLowerCase().contains("purchase")) {
            holder.tvAmount.setTextColor(0xFFF44336); // Red for purchase (expense)
            holder.tvIcon.setText("📉");
        } else {
            holder.tvAmount.setTextColor(0xFF4CAF50); // Green for sale (income)
            holder.tvIcon.setText("📈");
        }
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvType, tvTime, tvAmount, tvIcon;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvType = itemView.findViewById(R.id.tvType);
            tvTime = itemView.findViewById(R.id.tvTime);
            tvAmount = itemView.findViewById(R.id.tvAmount);
            tvIcon = itemView.findViewById(R.id.tvIcon);
        }
    }
}