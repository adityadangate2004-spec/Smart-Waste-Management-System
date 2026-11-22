package com.example.smartwaste;

import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;

import java.util.HashMap;
import java.util.Map;

public class DriverActivity extends AppCompatActivity {

    EditText etVehicleNumber;
    Button btnStartDuty;

    FusedLocationProviderClient fusedLocationClient;
    LocationRequest locationRequest;
    LocationCallback locationCallback;

    String vehicleNumber;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_driver);

        etVehicleNumber = findViewById(R.id.etVehicleNumber);
        btnStartDuty = findViewById(R.id.btnStartDuty);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        locationRequest = new LocationRequest.Builder(5000)
                .setMinUpdateIntervalMillis(3000)
                .setPriority(Priority.PRIORITY_HIGH_ACCURACY)
                .build();

        locationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(LocationResult locationResult) {

                if (locationResult == null) return;

                for (Location location : locationResult.getLocations()) {

                    double lat = location.getLatitude();
                    double lng = location.getLongitude();

                    sendLocation(vehicleNumber, lat, lng);
                }
            }
        };

        btnStartDuty.setOnClickListener(v -> {

            vehicleNumber = etVehicleNumber.getText().toString();

            if(vehicleNumber.isEmpty()){
                Toast.makeText(this,"Enter Vehicle Number",Toast.LENGTH_SHORT).show();
                return;
            }

            startLocationUpdates();

        });
    }

    private void startLocationUpdates() {

        if (ActivityCompat.checkSelfPermission(this,
                Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},1);
            return;
        }

        fusedLocationClient.requestLocationUpdates(
                locationRequest,
                locationCallback,
                null
        );

        Toast.makeText(this,"Tracking Started",Toast.LENGTH_SHORT).show();
    }

    private void sendLocation(String vehicleNumber,double lat,double lng){

        String url="http://10.199.118.148/waste_api/update_location.php";

        StringRequest request=new StringRequest(Request.Method.POST,url,

                response -> {
                    // Toast.makeText(this,response,Toast.LENGTH_SHORT).show();
                },

                error -> Toast.makeText(this,"Server Error",Toast.LENGTH_SHORT).show())

        {
            protected Map<String,String> getParams(){

                Map<String,String> params=new HashMap<>();

                params.put("vehicle_number",vehicleNumber);
                params.put("latitude",String.valueOf(lat));
                params.put("longitude",String.valueOf(lng));

                return params;
            }
        };

        RequestQueue queue= Volley.newRequestQueue(this);
        queue.add(request);
    }
}