package com.hisabkitab.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.hisabkitab.R;
import com.hisabkitab.data.DBHelper;
import com.hisabkitab.util.Crypto;

public class LoginActivity extends AppCompatActivity {
    private DBHelper db;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        db = new DBHelper(this);
        EditText et = findViewById(R.id.etPasscode);
        Button btn = findViewById(R.id.btnVerify);
        String[] saved = db.getPasscode();
        btn.setOnClickListener(v -> {
            String input = et.getText().toString();
            if (input.isEmpty()) {
                Toast.makeText(this, "Enter passcode", Toast.LENGTH_SHORT).show();
                return;
            }
            if (saved == null) {
                String salt = Crypto.generateSalt();
                String hash = Crypto.hash(input.toCharArray(), salt);
                db.savePasscode(hash, salt);
                proceed();
            } else {
                String hash = Crypto.hash(input.toCharArray(), saved[1]);
                if (hash.equals(saved[0])) {
                    proceed();
                } else {
                    Toast.makeText(this, "Wrong passcode", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void proceed() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}
