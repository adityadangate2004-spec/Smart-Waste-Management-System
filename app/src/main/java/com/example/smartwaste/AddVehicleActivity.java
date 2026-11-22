package com.example.smartwaste;   // ⚠️ अपना package name check करो
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import java.util.HashMap;
import java.util.Map;

public class AddVehicleActivity extends AppCompatActivity {

    EditText etVehicle, etDriver, etContact, etArea, etLane, etStatus;
    Button btnSave;

    // ⚠️ अपना laptop IP डालो (same WiFi होना चाहिए)
    String url = "http://10.199.118.148/waste_api/add_vehicle.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_vehicle);

        etVehicle = findViewById(R.id.etVehicleNumber);
        etDriver = findViewById(R.id.etDriverName);
        etContact = findViewById(R.id.etDriverContact);
        etArea = findViewById(R.id.etArea);
        etLane = findViewById(R.id.etLane);
        etStatus = findViewById(R.id.etStatus);
        btnSave = findViewById(R.id.btnSave);


        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                addVehicle();
            }
        });
    }

    private void addVehicle() {

        String vehicle = etVehicle.getText().toString().trim();
        String driver = etDriver.getText().toString().trim();
        String contact = etContact.getText().toString().trim();
        String status = etStatus.getText().toString().trim();

        if (vehicle.isEmpty() || driver.isEmpty() || contact.isEmpty() || status.isEmpty()) {
            Toast.makeText(this, "All fields required", Toast.LENGTH_SHORT).show();
            return;
        }

        StringRequest stringRequest = new StringRequest(Request.Method.POST, url,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Toast.makeText(AddVehicleActivity.this, response, Toast.LENGTH_LONG).show();
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Toast.makeText(AddVehicleActivity.this, "Error: " + error.getMessage(), Toast.LENGTH_LONG).show();
                    }
                }) {

            @Override
            protected Map<String, String> getParams() {

                Map<String, String> params = new HashMap<>();
                params.put("vehicle_number", etVehicle.getText().toString().trim());
                params.put("driver_name", etDriver.getText().toString().trim());
                params.put("driver_contact", etContact.getText().toString().trim());
                params.put("area", etArea.getText().toString().trim());
                params.put("lane_no",etLane.getText().toString().trim());
                params.put("status", etStatus.getText().toString().trim());

                return params;
            }
        };

        RequestQueue requestQueue = Volley.newRequestQueue(this);
        requestQueue.add(stringRequest);
    }
}