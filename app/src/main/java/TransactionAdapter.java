package com.hisabkitab.transaction;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.hisabkitab.R;
import com.hisabkitab.model.Transaction;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * List adapter for transaction items (amount, category, date, type).
 */
public class TransactionAdapter extends ArrayAdapter<Transaction> {

    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());

    public TransactionAdapter(Context context, List<Transaction> list) {
        super(context, 0, list != null ? list : new ArrayList<>());
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_transaction, parent, false);
        }
        Transaction t = getItem(position);
        if (t == null) return convertView;

        TextView tvAmount = convertView.findViewById(R.id.item_amount);
        TextView tvCategory = convertView.findViewById(R.id.item_category);
        TextView tvDate = convertView.findViewById(R.id.item_date);
        TextView tvType = convertView.findViewById(R.id.item_type);

        tvAmount.setText(String.format(Locale.getDefault(), "%.2f", t.getAmount()));
        tvCategory.setText(t.getCategoryName() != null ? t.getCategoryName() : "");
        tvDate.setText(dateFormat.format(new Date(t.getDate())));
        tvType.setText(Transaction.TYPE_INCOME.equals(t.getType()) ? "+" : "-");
        tvAmount.setTextColor(getContext().getColor(
                Transaction.TYPE_INCOME.equals(t.getType()) ? android.R.color.holo_green_dark : android.R.color.holo_red_dark));

        return convertView;
    }
}
