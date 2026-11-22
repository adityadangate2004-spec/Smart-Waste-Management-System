package com.example.smartwaste;

import android.os.AsyncTask;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;

public class ViewVehicleActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    ArrayList<Vehicle> vehicleList;
    VehicleAdapter adapter;

    String GET_URL = "http://10.199.118.148/waste_api/get_all_vehicles.php"; // 🔥 IP बदलना

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_vehicle);

        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        vehicleList = new ArrayList<>();

        // 🔥 IMPORTANT: Context + List दोनों दे रहे हैं
        adapter = new VehicleAdapter(this, vehicleList, true);
        recyclerView.setAdapter(adapter);

        new FetchVehicles().execute();
    }

    private class FetchVehicles extends AsyncTask<Void, Void, String> {

        @Override
        protected String doInBackground(Void... voids) {
            try {

                URL url = new URL(GET_URL);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");

                BufferedReader reader =
                        new BufferedReader(new InputStreamReader(conn.getInputStream()));

                StringBuilder result = new StringBuilder();
                String line;

                while ((line = reader.readLine()) != null) {
                    result.append(line);
                }

                reader.close();
                return result.toString();

            } catch (Exception e) {
                e.printStackTrace();
                return null;
            }
        }

        @Override
        protected void onPostExecute(String response) {

            if (response == null) {
                Toast.makeText(ViewVehicleActivity.this,
                        "Network Error", Toast.LENGTH_SHORT).show();
                return;
            }

            try {

                JSONArray array = new JSONArray(response);
                vehicleList.clear();

                for (int i = 0; i < array.length(); i++) {

                    JSONObject obj = array.getJSONObject(i);

                    String vehicle_id = obj.getString("vehicle_id");
                    String vehicle_number = obj.getString("vehicle_number");
                    String driver_name = obj.getString("driver_name");
                    String driver_contact = obj.getString("driver_contact");
                    String status = obj.getString("status");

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

                adapter.notifyDataSetChanged();

            } catch (Exception e) {
                e.printStackTrace();
                Toast.makeText(ViewVehicleActivity.this,
                        "Data Parse Error", Toast.LENGTH_SHORT).show();
            }
        }
    }
}