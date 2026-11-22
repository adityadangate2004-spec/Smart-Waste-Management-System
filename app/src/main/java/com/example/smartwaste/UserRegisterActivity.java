package com.example.smartwaste;

import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import java.util.HashMap;
import java.util.Map;

public class UserRegisterActivity extends AppCompatActivity {

    EditText etName,etEmail,etPhone,etAddress,etLane,etPassword;
    Button btnRegister;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_register);

        etName=findViewById(R.id.etName);
        etEmail=findViewById(R.id.etEmail);
        etPhone=findViewById(R.id.etPhone);
        etAddress=findViewById(R.id.etAddress);
        etLane=findViewById(R.id.etLane);
        etPassword=findViewById(R.id.etPassword);

        btnRegister=findViewById(R.id.btnRegister);

        btnRegister.setOnClickListener(v -> registerUser());
    }

    private void registerUser(){

        String name=etName.getText().toString();
        String email=etEmail.getText().toString();
        String phone=etPhone.getText().toString();
        String address=etAddress.getText().toString();
        String lane=etLane.getText().toString();
        String password=etPassword.getText().toString();

        String url="http://10.199.118.148/waste_api/register_user.php";

        StringRequest request=new StringRequest(Request.Method.POST,url,

                response -> Toast.makeText(this,response,Toast.LENGTH_LONG).show(),

                error -> Toast.makeText(this,error.toString(),Toast.LENGTH_LONG).show())

        {
            protected Map<String,String> getParams(){

                Map<String,String> params=new HashMap<>();

                params.put("name",name);
                params.put("email",email);
                params.put("phone",phone);
                params.put("address",address);
                params.put("lane_no",lane);
                params.put("password",password);

                return params;
            }
        };

        RequestQueue queue= Volley.newRequestQueue(this);
        queue.add(request);
    }
}