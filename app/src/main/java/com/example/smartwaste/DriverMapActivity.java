package com.example.smartwaste;

import androidx.appcompat.app.AppCompatActivity;
import android.Manifest;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.os.Handler;
import android.widget.Toast;
import androidx.core.app.ActivityCompat;

import com.android.volley.*;
import com.android.volley.toolbox.*;
import com.google.android.gms.location.*;

import java.util.HashMap;
import java.util.Map;

public class DriverMapActivity extends AppCompatActivity {

    FusedLocationProviderClient client;
    Handler handler = new Handler();

    String vehicleNumber = "";
    String UPDATE_URL = "http://10.199.118.148/waste_api/update_location.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_driver_map);

        SharedPreferences prefs = getSharedPreferences("driver", MODE_PRIVATE);
        vehicleNumber = prefs.getString("vehicle","");

        client = LocationServices.getFusedLocationProviderClient(this);

        startSendingLocation();
    }

    private void startSendingLocation(){

        handler.postDelayed(new Runnable() {
            @Override
            public void run() {

                if (ActivityCompat.checkSelfPermission(
                        DriverMapActivity.this,
                        Manifest.permission.ACCESS_FINE_LOCATION)
                        != PackageManager.PERMISSION_GRANTED) {

                    ActivityCompat.requestPermissions(
                            DriverMapActivity.this,
                            new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                            1);
                    return;
                }

                client.getLastLocation().addOnSuccessListener(location -> {

                    if(location != null){

                        double lat = location.getLatitude();
                        double lng = location.getLongitude();

                        sendToServer(lat, lng);
                    }

                });

                handler.postDelayed(this, 5000);

            }
        }, 2000);
    }

    private void sendToServer(double lat, double lng){

        StringRequest request = new StringRequest(Request.Method.POST, UPDATE_URL,

                response -> {
                    Toast.makeText(this,"Live Location Sent",Toast.LENGTH_SHORT).show();
                },

                error -> {
                    Toast.makeText(this,"Server Error",Toast.LENGTH_SHORT).show();
                }){

            protected Map<String,String> getParams(){

                Map<String,String> map = new HashMap<>();
                map.put("vehicle_number", vehicleNumber);
                map.put("latitude", String.valueOf(lat));
                map.put("longitude", String.valueOf(lng));
                map.put("lane_no", "Lane 1");

                return map;
            }
        };

        Volley.newRequestQueue(this).add(request);
    }
}