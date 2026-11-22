package com.example.smartwaste;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class AdminLoginActivity extends AppCompatActivity {

    EditText etEmail, etPassword;
    Button btnLogin;

    String adminEmail = "anuj@gmail.com";
    String adminPassword = "Anuj@123";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_login);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);

        btnLogin.setOnClickListener(v -> {

            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if(email.equals(adminEmail) && password.equals(adminPassword)){

                Toast.makeText(AdminLoginActivity.this,"Login Successful",Toast.LENGTH_SHORT).show();

                Intent intent = new Intent(AdminLoginActivity.this, AdminActivity.class);
                startActivity(intent);

                finish(); // IMPORTANT → login screen close

            } else {

                Toast.makeText(AdminLoginActivity.this,"Invalid Email or Password",Toast.LENGTH_SHORT).show();

            }

        });

    }
}