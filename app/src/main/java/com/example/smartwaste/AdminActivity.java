package com.example.smartwaste;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;

public class AdminActivity extends AppCompatActivity {
    Button btnAddVehicle, btnViewStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);
        btnAddVehicle = findViewById(R.id.btnAddVehicle);
        btnViewStatus = findViewById(R.id.btnViewStatus);
        btnAddVehicle.setOnClickListener(v -> {
            Intent intent = new Intent(AdminActivity.this, AddVehicleActivity.class);
            startActivity(intent);
        });


        Button btnViewStatus = findViewById(R.id.btnViewStatus);

        btnViewStatus.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(AdminActivity.this, ViewVehicleActivity.class);
                startActivity(intent);
            }
        });

    }
}
