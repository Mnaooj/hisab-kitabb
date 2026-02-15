package com.hisabkitab.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.hisabkitab.R;
import com.hisabkitab.data.DBHelper;
import com.hisabkitab.data.Transaction;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    private DBHelper db;
    private final List<Transaction> items = new ArrayList<>();
    private TransactionAdapter adapter;
    private TextView tvIncome;
    private TextView tvExpense;
    private TextView tvBalance;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        db = new DBHelper(this);
        ensureSeedData();
        tvIncome = findViewById(R.id.tvIncome);
        tvExpense = findViewById(R.id.tvExpense);
        tvBalance = findViewById(R.id.tvBalance);
        RecyclerView rv = findViewById(R.id.rvTransactions);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new TransactionAdapter(items, t -> {
            Intent i = new Intent(this, AddEditTransactionActivity.class);
            i.putExtra("id", t.id);
            startActivity(i);
        });
        rv.setAdapter(adapter);
        FloatingActionButton fab = findViewById(R.id.fabAdd);
        fab.setOnClickListener(v -> {
            Intent i = new Intent(this, AddEditTransactionActivity.class);
            startActivity(i);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    private void refresh() {
        items.clear();
        items.addAll(db.getAllTransactionsDesc());
        adapter.notifyDataSetChanged();
        double[] totals = db.computeTotals();
        tvIncome.setText(getString(R.string.income) + " " + formatMoney(totals[0]));
        tvExpense.setText(getString(R.string.expense) + " " + formatMoney(totals[1]));
        tvBalance.setText(getString(R.string.total_balance) + " " + formatMoney(totals[2]));
    }

    private String formatMoney(double v) {
        return "₹" + String.format(java.util.Locale.getDefault(), "%,.2f", v);
    }

    private void ensureSeedData() {
        if (db.getAllTransactionsDesc().size() == 0) {
            db.insertTransaction(new Transaction(0, 30000, "INCOME", "Income", "Salary Credit", "Bank", System.currentTimeMillis() - 86400000));
            db.insertTransaction(new Transaction(0, 450, "EXPENSE", getString(R.string.categories_food), "Lunch at Restaurant", "Cash", System.currentTimeMillis() - 3600000));
            db.insertTransaction(new Transaction(0, 2000, "EXPENSE", getString(R.string.categories_transport), "Petrol Fill", "Card", System.currentTimeMillis() - 7200000));
        }
    }
}
