package com.hisabkitab.transaction;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.hisabkitab.R;
import com.hisabkitab.db.DatabaseHelper;
import com.hisabkitab.model.Category;
import com.hisabkitab.model.Transaction;

import java.util.ArrayList;
import java.util.List;

/**
 * Add or edit a transaction (income/expense, amount, category, note, date).
 */
public class AddEditTransactionActivity extends AppCompatActivity {

    public static final String EXTRA_USER_ID = "user_id";
    public static final String EXTRA_TRANSACTION_ID = "transaction_id";

    private long userId;
    private Long transactionId;
    private TransactionRepository repo;
    private List<Category> categories;
    private Spinner spinnerCategory;
    private RadioGroup radioType;
    private EditText etAmount, etNote;
    private Button btnSave, btnDelete;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_transaction);

        userId = getIntent().getLongExtra(EXTRA_USER_ID, -1);
        transactionId = getIntent().hasExtra(EXTRA_TRANSACTION_ID)
                ? getIntent().getLongExtra(EXTRA_TRANSACTION_ID, -1) : null;
        if (transactionId != null && transactionId < 0) transactionId = null;

        repo = new TransactionRepository(new DatabaseHelper(this));
        categories = repo.getAllCategories();

        radioType = findViewById(R.id.add_type);
        etAmount = findViewById(R.id.add_amount);
        etNote = findViewById(R.id.add_note);
        spinnerCategory = findViewById(R.id.add_category);
        btnSave = findViewById(R.id.add_save);
        btnDelete = findViewById(R.id.add_delete);

        List<String> names = new ArrayList<>();
        for (Category c : categories) names.add(c.getName());
        spinnerCategory.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, names));

        if (transactionId != null) {
            setTitle(R.string.edit_transaction);
            btnDelete.setVisibility(android.view.View.VISIBLE);
            Transaction t = repo.getTransactionById(transactionId);
            if (t != null) {
                etAmount.setText(String.valueOf(t.getAmount()));
                etNote.setText(t.getNote());
                if (Transaction.TYPE_INCOME.equals(t.getType())) radioType.check(R.id.add_type_income);
                else radioType.check(R.id.add_type_expense);
                for (int i = 0; i < categories.size(); i++) {
                    if (categories.get(i).getId() == t.getCategoryId()) {
                        spinnerCategory.setSelection(i);
                        break;
                    }
                }
            }
        } else {
            setTitle(R.string.add_transaction);
            btnDelete.setVisibility(android.view.View.GONE);
            radioType.check(R.id.add_type_expense);
        }

        btnSave.setOnClickListener(v -> save());
        btnDelete.setOnClickListener(v -> delete());
    }

    private void save() {
        String type = radioType.getCheckedRadioButtonId() == R.id.add_type_income
                ? Transaction.TYPE_INCOME : Transaction.TYPE_EXPENSE;
        String amountStr = etAmount.getText().toString().trim();
        if (amountStr.isEmpty()) {
            Toast.makeText(this, R.string.add_amount_required, Toast.LENGTH_SHORT).show();
            return;
        }
        double amount;
        try {
            amount = Double.parseDouble(amountStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, R.string.add_amount_invalid, Toast.LENGTH_SHORT).show();
            return;
        }
        if (amount <= 0) {
            Toast.makeText(this, R.string.add_amount_positive, Toast.LENGTH_SHORT).show();
            return;
        }
        int pos = spinnerCategory.getSelectedItemPosition();
        long categoryId = pos >= 0 && pos < categories.size() ? categories.get(pos).getId() : categories.get(0).getId();
        String note = etNote.getText().toString().trim();
        long date = System.currentTimeMillis();

        if (transactionId != null) {
            repo.updateTransaction(transactionId, type, amount, categoryId, note, date);
            Toast.makeText(this, R.string.transaction_updated, Toast.LENGTH_SHORT).show();
        } else {
            repo.insertTransaction(userId, type, amount, categoryId, note, date);
            Toast.makeText(this, R.string.transaction_added, Toast.LENGTH_SHORT).show();
        }
        setResult(RESULT_OK);
        finish();
    }

    private void delete() {
        if (transactionId == null) return;
        repo.deleteTransaction(transactionId);
        Toast.makeText(this, R.string.transaction_deleted, Toast.LENGTH_SHORT).show();
        setResult(RESULT_OK);
        finish();
    }
}
