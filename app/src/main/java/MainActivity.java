package com.hisabkitab;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.hisabkitab.auth.LoginActivity;
import com.hisabkitab.db.DatabaseHelper;
import com.hisabkitab.model.Transaction;
import com.hisabkitab.transaction.AddEditTransactionActivity;
import com.hisabkitab.transaction.TransactionAdapter;
import com.hisabkitab.transaction.TransactionRepository;

import java.util.List;
import java.util.Locale;

/**
 * Main dashboard: list transactions, summary, add transaction, logout.
 */
public class MainActivity extends AppCompatActivity {

    private static final int REQUEST_ADD = 1;

    private long userId;
    private TransactionRepository repo;
    private TransactionAdapter adapter;
    private TextView tvSummary;
    private ListView listView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        SharedPreferences prefs = getSharedPreferences(LoginActivity.PREFS_NAME, MODE_PRIVATE);
        userId = prefs.getLong(LoginActivity.KEY_USER_ID, -1);
        if (userId < 0) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        DatabaseHelper dbHelper = new DatabaseHelper(this);
        repo = new TransactionRepository(dbHelper);

        TextView tvWelcome = findViewById(R.id.main_welcome);
        tvWelcome.setText(getString(R.string.main_welcome_format, prefs.getString(LoginActivity.KEY_USERNAME, "")));

        tvSummary = findViewById(R.id.main_summary);
        listView = findViewById(R.id.main_list);
        Button btnAdd = findViewById(R.id.main_add);
        Button btnLogout = findViewById(R.id.main_logout);

        adapter = new TransactionAdapter(this, repo.getTransactionsForUser(userId));
        listView.setAdapter(adapter);
        updateSummary();

        btnAdd.setOnClickListener(v -> {
            Intent i = new Intent(this, AddEditTransactionActivity.class);
            i.putExtra(AddEditTransactionActivity.EXTRA_USER_ID, userId);
            startActivityForResult(i, REQUEST_ADD);
        });

        btnLogout.setOnClickListener(v -> {
            prefs.edit().remove(LoginActivity.KEY_USER_ID).remove(LoginActivity.KEY_USERNAME).apply();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });

        listView.setOnItemClickListener((parent, view, position, id) -> {
            Transaction t = adapter.getItem(position);
            if (t == null) return;
            Intent i = new Intent(this, AddEditTransactionActivity.class);
            i.putExtra(AddEditTransactionActivity.EXTRA_USER_ID, userId);
            i.putExtra(AddEditTransactionActivity.EXTRA_TRANSACTION_ID, t.getId());
            startActivityForResult(i, REQUEST_ADD);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (repo != null && userId >= 0) {
            adapter.clear();
            adapter.addAll(repo.getTransactionsForUser(userId));
            adapter.notifyDataSetChanged();
            updateSummary();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_ADD && resultCode == RESULT_OK) {
            adapter.clear();
            adapter.addAll(repo.getTransactionsForUser(userId));
            adapter.notifyDataSetChanged();
            updateSummary();
        }
    }

    private void updateSummary() {
        List<Transaction> list = repo.getTransactionsForUser(userId);
        double income = 0, expense = 0;
        for (Transaction t : list) {
            if (Transaction.TYPE_INCOME.equals(t.getType())) income += t.getAmount();
            else expense += t.getAmount();
        }
        tvSummary.setText(getString(R.string.main_summary_format,
                String.format(Locale.getDefault(), "%.2f", income),
                String.format(Locale.getDefault(), "%.2f", expense)));
    }
}
