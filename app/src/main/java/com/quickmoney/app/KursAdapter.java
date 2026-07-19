package com.quickmoney.app;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class KursAdapter extends RecyclerView.Adapter<KursAdapter.ViewHolder> {

    private List<KursModel> list;

    public KursAdapter(List<KursModel> list) {
        this.list = list;
    }

    public void filterList(List<KursModel> filteredList) {
        this.list = filteredList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_kurs, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        KursModel model = list.get(position);
        holder.tvName.setText(model.getName());
        holder.tvRate.setText(model.getRate());
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvRate;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvCurrencyName);
            tvRate = itemView.findViewById(R.id.tvRate);
        }
    }
}