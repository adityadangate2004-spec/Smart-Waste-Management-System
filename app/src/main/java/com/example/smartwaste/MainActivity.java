package com.example.smartwaste;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    Button btnAdmin, btnUser, btnDriver;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        btnAdmin = findViewById(R.id.btnAdmin);
        btnUser = findViewById(R.id.btnUser);
        btnDriver = findViewById(R.id.btnDriver);

        btnAdmin.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, AdminLoginActivity.class));
        });

        btnUser.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, UserLoginActivity.class));
        });

        btnDriver.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, DriverLoginActivity.class));
        });

    }
}