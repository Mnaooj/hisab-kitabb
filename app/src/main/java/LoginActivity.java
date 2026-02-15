package com.hisabkitab.auth;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.hisabkitab.MainActivity;
import com.hisabkitab.R;
import com.hisabkitab.db.Contract.UserEntry;
import com.hisabkitab.db.DatabaseHelper;

/**
 * Login screen. On success stores current user id and launches MainActivity.
 */
public class LoginActivity extends AppCompatActivity {

    public static final String PREFS_NAME = "HisabKitabPrefs";
    public static final String KEY_USER_ID = "user_id";
    public static final String KEY_USERNAME = "username";

    private EditText etUsername, etPassword;
    private DatabaseHelper dbHelper;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        dbHelper = new DatabaseHelper(this);
        prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        etUsername = findViewById(R.id.login_username);
        etPassword = findViewById(R.id.login_password);
        Button btnLogin = findViewById(R.id.login_btn);
        Button btnRegister = findViewById(R.id.login_register);

        btnLogin.setOnClickListener(v -> attemptLogin());
        btnRegister.setOnClickListener(v -> {
            startActivity(new Intent(this, RegisterActivity.class));
        });
    }

    private void attemptLogin() {
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString();
        if (username.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, R.string.login_fill_all, Toast.LENGTH_SHORT).show();
            return;
        }
        android.database.Cursor c = dbHelper.getReadableDatabase().query(
                UserEntry.TABLE_NAME,
                new String[]{UserEntry._ID, UserEntry.COLUMN_USERNAME, UserEntry.COLUMN_PASSWORD_HASH},
                UserEntry.COLUMN_USERNAME + "=?",
                new String[]{username},
                null, null, null
        );
        if (!c.moveToFirst()) {
            c.close();
            Toast.makeText(this, R.string.login_invalid, Toast.LENGTH_SHORT).show();
            return;
        }
        long userId = c.getLong(c.getColumnIndexOrThrow(UserEntry._ID));
        String storedHash = c.getString(c.getColumnIndexOrThrow(UserEntry.COLUMN_PASSWORD_HASH));
        c.close();
        if (!AuthHelper.verifyPassword(password, storedHash)) {
            Toast.makeText(this, R.string.login_invalid, Toast.LENGTH_SHORT).show();
            return;
        }
        prefs.edit()
                .putLong(KEY_USER_ID, userId)
                .putString(KEY_USERNAME, username)
                .apply();
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}
