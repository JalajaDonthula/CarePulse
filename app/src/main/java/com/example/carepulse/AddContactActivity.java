package com.example.carepulse;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

public class AddContactActivity extends AppCompatActivity {

    EditText input;
    Button save;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_add_contact);

        input = findViewById(R.id.numberInput);
        save = findViewById(R.id.saveBtn);

        save.setOnClickListener(v -> {
            String num = input.getText().toString().trim();

// Add country code automatically
            if (!num.startsWith("91")) {
                num = "91" + num;
            }

// Validate number
            if (num.length() != 12) {
                Toast.makeText(this, "Enter valid number", Toast.LENGTH_SHORT).show();
                return;
            }

// Save number
            SharedPreferences sp = getSharedPreferences("contacts", MODE_PRIVATE);
            String old = sp.getString("nums", "");

            old += num + ",";
            sp.edit().putString("nums", old).apply();

            Toast.makeText(this, "Saved Successfully", Toast.LENGTH_SHORT).show();
        });
    }
}