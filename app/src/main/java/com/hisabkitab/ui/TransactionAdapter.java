package com.hisabkitab.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.hisabkitab.data.Transaction;
import com.hisabkitab.R;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class TransactionAdapter extends RecyclerView.Adapter<TransactionAdapter.VH> {
    public interface OnItemClick {
        void onClick(Transaction t);
    }

    private final List<Transaction> data;
    private final OnItemClick onItemClick;
    private final SimpleDateFormat sdf = new SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault());

    public TransactionAdapter(List<Transaction> data, OnItemClick onItemClick) {
        this.data = data;
        this.onItemClick = onItemClick;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_transaction, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        Transaction t = data.get(position);
        holder.title.setText(t.note == null || t.note.isEmpty() ? (t.type.equals("INCOME") ? "Income" : "Expense") : t.note);
        String subtitle = t.category + " • " + sdf.format(new Date(t.timestamp));
        holder.subtitle.setText(subtitle);
        String prefix = t.isIncome() ? "+" : "-";
        holder.amount.setText(prefix + String.format(Locale.getDefault(), "%.2f", Math.abs(t.amount)));
        holder.amount.setTextColor(holder.amount.getResources().getColor(t.isIncome() ? R.color.incomeGreen : R.color.expenseRed));
        holder.itemView.setOnClickListener(v -> {
            if (onItemClick != null) onItemClick.onClick(t);
        });
    }

    @Override
    public int getItemCount() {
        return data.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView title;
        TextView subtitle;
        TextView amount;
        VH(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.tvTitle);
            subtitle = itemView.findViewById(R.id.tvSubtitle);
            amount = itemView.findViewById(R.id.tvAmount);
        }
    }
}
