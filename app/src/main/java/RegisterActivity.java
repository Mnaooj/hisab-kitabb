package com.hisabkitab.auth;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.hisabkitab.R;
import com.hisabkitab.db.Contract.UserEntry;
import com.hisabkitab.db.DatabaseHelper;

/**
 * Register new user. Stores username and hashed password in SQLite.
 */
public class RegisterActivity extends AppCompatActivity {

    private EditText etUsername, etPassword, etConfirmPassword;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        dbHelper = new DatabaseHelper(this);
        etUsername = findViewById(R.id.register_username);
        etPassword = findViewById(R.id.register_password);
        etConfirmPassword = findViewById(R.id.register_confirm_password);
        Button btnRegister = findViewById(R.id.register_btn);

        btnRegister.setOnClickListener(v -> attemptRegister());
    }

    private void attemptRegister() {
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString();
        String confirm = etConfirmPassword.getText().toString();
        if (username.isEmpty()) {
            Toast.makeText(this, R.string.register_username_required, Toast.LENGTH_SHORT).show();
            return;
        }
        if (password.length() < 4) {
            Toast.makeText(this, R.string.register_password_short, Toast.LENGTH_SHORT).show();
            return;
        }
        if (!password.equals(confirm)) {
            Toast.makeText(this, R.string.register_password_mismatch, Toast.LENGTH_SHORT).show();
            return;
        }
        String hash = AuthHelper.hashPassword(password);
        long createdAt = System.currentTimeMillis();
        try {
            dbHelper.getWritableDatabase().execSQL(
                    "INSERT INTO " + UserEntry.TABLE_NAME + " ("
                            + UserEntry.COLUMN_USERNAME + ", "
                            + UserEntry.COLUMN_PASSWORD_HASH + ", "
                            + UserEntry.COLUMN_CREATED_AT + ") VALUES (?, ?, ?);",
                    new Object[]{username, hash, createdAt}
            );
            Toast.makeText(this, R.string.register_success, Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        } catch (Exception e) {
            Toast.makeText(this, R.string.register_username_taken, Toast.LENGTH_SHORT).show();
        }
    }
}
