package com.hisabkitab.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.hisabkitab.R;
import com.hisabkitab.data.DBHelper;
import com.hisabkitab.data.Transaction;

public class AddEditTransactionActivity extends AppCompatActivity {
    private DBHelper db;
    private long editingId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit);
        db = new DBHelper(this);

        RadioGroup rgType = findViewById(R.id.rgType);
        RadioButton rbIncome = findViewById(R.id.rbIncome);
        RadioButton rbExpense = findViewById(R.id.rbExpense);
        EditText etAmount = findViewById(R.id.etAmount);
        Spinner spCategory = findViewById(R.id.spCategory);
        Spinner spMethod = findViewById(R.id.spMethod);
        EditText etNote = findViewById(R.id.etNote);
        Button btnSave = findViewById(R.id.btnSave);

        String[] categories = new String[]{getString(R.string.categories_food), getString(R.string.categories_transport), getString(R.string.categories_bills), getString(R.string.categories_shopping), getString(R.string.categories_other)};
        spCategory.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, categories));
        String[] methods = new String[]{"Cash", "Bank", "UPI", "Card"};
        spMethod.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, methods));

        if (getIntent() != null && getIntent().hasExtra("id")) {
            editingId = getIntent().getLongExtra("id", -1);
        }

        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String type = rgType.getCheckedRadioButtonId() == R.id.rbIncome ? "INCOME" : "EXPENSE";
                String amtStr = etAmount.getText().toString().trim();
                if (amtStr.isEmpty()) {
                    Toast.makeText(AddEditTransactionActivity.this, "Enter amount", Toast.LENGTH_SHORT).show();
                    return;
                }
                double amount = Double.parseDouble(amtStr);
                String category = spCategory.getSelectedItem().toString();
                String method = spMethod.getSelectedItem().toString();
                String note = etNote.getText().toString().trim();
                long now = System.currentTimeMillis();

                Transaction t = new Transaction(editingId, amount, type, category, note, method, now);
                if (editingId > 0) {
                    db.updateTransaction(t);
                } else {
                    db.insertTransaction(t);
                }
                finish();
            }
        });
    }
}
