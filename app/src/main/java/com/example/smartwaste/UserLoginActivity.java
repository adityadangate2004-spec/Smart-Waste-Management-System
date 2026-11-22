package com.example.smartwaste;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import org.json.JSONObject;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;

public class UserLoginActivity extends AppCompatActivity {

    EditText etEmail, etPassword;
    Button btnLogin, btnRegister;

    String LOGIN_URL = "http://10.199.118.148/waste_api/login_user.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_login);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        btnRegister = findViewById(R.id.btnRegister);

        btnLogin.setOnClickListener(v -> loginUser());

        btnRegister.setOnClickListener(v -> {
            startActivity(new Intent(this, UserRegisterActivity.class));
        });
    }

    private void loginUser(){

        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        new Thread(() -> {

            try{

                URL url = new URL(LOGIN_URL);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();

                conn.setRequestMethod("POST");
                conn.setDoOutput(true);

                OutputStream os = conn.getOutputStream();
                BufferedWriter writer = new BufferedWriter(
                        new OutputStreamWriter(os,"UTF-8"));

                writer.write("email="+email+"&password="+password);
                writer.flush();
                writer.close();
                os.close();

                BufferedReader br = new BufferedReader(
                        new InputStreamReader(conn.getInputStream()));

                StringBuilder result = new StringBuilder();
                String line;

                while ((line = br.readLine()) != null) {
                    result.append(line);
                }

                String response = result.toString();
                Log.d("API_RESPONSE", response);

                br.close();

                runOnUiThread(() -> {

                    try{

                        if(response.equals("Invalid")){
                            Toast.makeText(this,"Invalid Login",Toast.LENGTH_LONG).show();
                        }else{

                            JSONObject obj = new JSONObject(response);

                            String phone = obj.getString("phone_number");
                            String area = obj.getString("address");
                            String name = obj.getString("name");
                            String lane = obj.getString("lane_no");

                            SharedPreferences prefs =
                                    getSharedPreferences("user", MODE_PRIVATE);

                            prefs.edit()
                                    .putString("phone",phone)
                                    .putString("name",name)
                                    .putString("lane",lane)
                                    .apply();

                            Intent intent = new Intent(this, UserVehicleListActivity.class);
                            intent.putExtra("area",area);
                            startActivity(intent);
                            finish();

                        }

                    }catch(Exception e){
                        Toast.makeText(this,"Response Error",Toast.LENGTH_LONG).show();
                    }

                });

            }catch(Exception e){
                runOnUiThread(() ->
                        Toast.makeText(this,"Server Error",Toast.LENGTH_LONG).show());
            }

        }).start();
    }
}