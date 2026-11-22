package com.example.smartwaste;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;

public class UserVehicleListActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    ArrayList<Vehicle> vehicleList;
    VehicleAdapter adapter;

    String GET_URL = "http://10.199.118.148/waste_api/get_vehicles.php?area=";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_vehicle_list);

        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        vehicleList = new ArrayList<>();

        String area = getIntent().getStringExtra("area");


        loadVehicles(area);

    }

    private void loadVehicles(String area) {
        new Thread(() -> {
            try {
                URL url = new URL(GET_URL + area);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();

                BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder result = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) {
                    result.append(line);
                }
                br.close();

                JSONArray array = new JSONArray(result.toString());

                vehicleList.clear();

                for (int i = 0; i < array.length(); i++) {
                    JSONObject obj = array.getJSONObject(i);

                    vehicleList.add(new Vehicle(
                            obj.getString("vehicle_id"),
                            obj.getString("vehicle_number"),
                            obj.getString("driver_name"),
                            obj.getString("driver_contact"),
                            obj.getString("area"),
                            obj.getString("status"),
                            obj.getString("last_updated")
                    ));
                }

                runOnUiThread(() -> {
                    adapter = new VehicleAdapter(this, vehicleList, false);
                    recyclerView.setAdapter(adapter);
                });

            } catch (Exception e) {
                runOnUiThread(() ->
                        Toast.makeText(this, "Load Failed", Toast.LENGTH_LONG).show());
            }
        }).start();
    }
}