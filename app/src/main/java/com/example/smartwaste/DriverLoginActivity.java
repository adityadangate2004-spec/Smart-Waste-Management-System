package com.example.smartwaste;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONObject;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;

public class DriverLoginActivity extends AppCompatActivity {

    EditText etPhone, etPassword;
    Button btnLogin;

    String LOGIN_URL = "http://10.199.118.148/waste_api/driver_login.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_driver_login);

        etPhone = findViewById(R.id.etPhone);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);

        btnLogin.setOnClickListener(v -> loginDriver());
    }

    private void loginDriver(){

        String phone = etPhone.getText().toString();
        String password = etPassword.getText().toString();

        new Thread(() -> {

            try{

                URL url = new URL(LOGIN_URL);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();

                conn.setRequestMethod("POST");
                conn.setDoOutput(true);

                OutputStream os = conn.getOutputStream();
                BufferedWriter writer = new BufferedWriter(
                        new OutputStreamWriter(os,"UTF-8"));

                writer.write("phone="+phone+"&password="+password);

                writer.flush();
                writer.close();
                os.close();

                BufferedReader br = new BufferedReader(
                        new InputStreamReader(conn.getInputStream()));

                String response = br.readLine();
                br.close();

                runOnUiThread(() -> {

                    try{

                        if(response.equals("Invalid")){
                            Toast.makeText(this,"Invalid Login",Toast.LENGTH_SHORT).show();
                        }else{

                            JSONObject obj = new JSONObject(response);

                            String vehicle = obj.getString("vehicle_number");

                            SharedPreferences prefs = getSharedPreferences("driver", MODE_PRIVATE);
                            prefs.edit().putString("vehicle",vehicle).apply();

                            startActivity(new Intent(this, DriverActivity.class));
                            finish();
                        }

                    }catch(Exception e){
                        Toast.makeText(this,"Error",Toast.LENGTH_SHORT).show();
                    }

                });

            }catch(Exception e){
                runOnUiThread(() ->
                        Toast.makeText(this,"Server Error",Toast.LENGTH_SHORT).show());
            }

        }).start();
    }
}