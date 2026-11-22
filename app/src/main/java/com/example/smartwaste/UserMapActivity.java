package com.example.smartwaste;

import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.fragment.app.FragmentActivity;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.location.Location;
import android.os.Bundle;
import android.os.Handler;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.example.smartwaste.databinding.ActivityUserMapBinding;
import android.animation.ValueAnimator;
import org.json.JSONObject;
import android.view.animation.LinearInterpolator;
import android.content.Intent;
import android.net.Uri;
import android.speech.tts.TextToSpeech;
import java.util.Calendar;
import java.util.Locale;
import android.widget.TextView;

public class UserMapActivity extends FragmentActivity implements OnMapReadyCallback {

    private GoogleMap mMap;
    private ActivityUserMapBinding binding;
    double userLat = 0;
    double userLng = 0;
    Marker truckMarker;
    boolean alertShown = false;
    boolean callDone= false;
    String phoneNumber = "";
    String userName="";
    String userLane = "";
    TextToSpeech tts;
    TextView tvStatus, tvDistance, tvWelcome, tvLane;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityUserMapBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());


        // Notification permission
        if (android.os.Build.VERSION.SDK_INT >= 33) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.POST_NOTIFICATIONS}, 2);
        }

        // CALL permission
        ActivityCompat.requestPermissions(this,
                new String[]{Manifest.permission.CALL_PHONE},1);

        // LOCATION setup
        FusedLocationProviderClient fusedLocationClient =
                LocationServices.getFusedLocationProviderClient(this);

        if (ActivityCompat.checkSelfPermission(this,
                Manifest.permission.CALL_PHONE)
                != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.CALL_PHONE}, 1);
        }

        fusedLocationClient.getLastLocation()
                .addOnSuccessListener(location -> {
                    if(location != null){
                        userLat = location.getLatitude();
                        userLng = location.getLongitude();

                        loadTrucks();   // ✅ अब सही जगह
                        handler.post(runnable);
                    } else {
                        Toast.makeText(this,"Location null",Toast.LENGTH_LONG).show();
                    }
                });

        SupportMapFragment mapFragment = (SupportMapFragment)
                getSupportFragmentManager().findFragmentById(R.id.map);
        mapFragment.getMapAsync(this);

        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {

                tts.setLanguage(new Locale("hi","IN")); // या ENGLISH

                tts.setSpeechRate(0.6f);   // 👈 SPEED कम
                tts.setPitch(1.0f);        // normal voice
            }
        });

        SharedPreferences prefs = getSharedPreferences("user", MODE_PRIVATE);
        phoneNumber = prefs.getString("phone","");
        userName = prefs.getString("name","");
        userLane = prefs.getString("lane","");

        tvStatus = findViewById(R.id.tvStatus);
        tvDistance = findViewById(R.id.tvDistance);
        tvWelcome = findViewById(R.id.tvWelcome);
        tvLane = findViewById(R.id.tvLane);

        tvWelcome.setText("Hello " + userName);
        tvLane.setText("Lane: " + userLane);

    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        mMap.setMyLocationEnabled(true);
    }

    private void loadTrucks(){

        String url = "http://10.199.118.148/waste_api/get_location.php";

        RequestQueue queue = Volley.newRequestQueue(this);

        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, url, null,

                response -> {

                    try {

                        for(int i=0;i<response.length();i++){

                            JSONObject obj = response.getJSONObject(i);

                            String truckLane = obj.optString("lane_no","");
                            double lat = obj.getDouble("latitude");
                            double lng = obj.getDouble("longitude");
                            String vehicle = obj.getString("vehicle_number");

                            LatLng location = new LatLng(lat,lng);

                            moveMarkerSmooth(location);

                            float[] results = new float[1];

                            Location.distanceBetween(
                                    userLat, userLng,
                                    lat, lng,
                                    results
                            );

                            float distance = results[0];

// UI update
                            runOnUiThread(() -> {
                                tvDistance.setText("Distance: " + (int)distance + " m");
                            });

                            if(distance < 3000 && !alertShown && userLane.equals(truckLane)){

                                runOnUiThread(() -> {
                                    tvStatus.setText("Truck Arriving 🚛");
                                });

                                sendNotification("Garbage truck reached your lane");

                                Calendar c = Calendar.getInstance();
                                int hour = c.get(Calendar.HOUR_OF_DAY);

                                String greeting;

                                if(hour < 12){
                                    greeting = "Good morning";
                                }else if(hour < 18){
                                    greeting = "Good afternoon";
                                }else{
                                    greeting = "Good evening";
                                }

                                String message = greeting + " " + userName +
                                        ", kachra gaadi aapke area me pahunch chuki hai. Kripya apna kachra bahar nikale.";

                                tts.speak(message,
                                        TextToSpeech.QUEUE_FLUSH,
                                        null, null);

                                alertShown = true;
                            }

                            if(i==0){
                                mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(location,14));
                            }

                        }

                    } catch (Exception e) {
                        e.printStackTrace();
                    }

                }, error -> error.printStackTrace());

        queue.add(request);

    }

    Handler handler = new Handler();
    Runnable runnable = new Runnable() {
        @Override
        public void run() {
            loadTrucks();
            handler.postDelayed(this, 5000);
        }
    };
    private void moveMarkerSmooth(LatLng newPosition){

        if(truckMarker == null){

            Bitmap bitmap = BitmapFactory.decodeResource(getResources(), R.drawable.truck_icon_64);
            Bitmap smallMarker = Bitmap.createScaledBitmap(bitmap, 100, 100, false);

            truckMarker = mMap.addMarker(new MarkerOptions()
                    .position(newPosition)
                    .icon(BitmapDescriptorFactory.fromBitmap(smallMarker))
                    .title("Garbage Truck")
                    .flat(true));

        }else{

            LatLng startPosition = truckMarker.getPosition();

            float bearing = getBearing(startPosition, newPosition);

            truckMarker.setRotation(bearing);
            truckMarker.setPosition(newPosition);
        }

        LatLng startPosition = truckMarker.getPosition();

        ValueAnimator animator = ValueAnimator.ofFloat(0,1);
        animator.setDuration(2000);

        animator.addUpdateListener(animation -> {

            float v = (float) animation.getAnimatedValue();

            double lat = v * newPosition.latitude + (1-v) * startPosition.latitude;
            double lng = v * newPosition.longitude + (1-v) * startPosition.longitude;

            LatLng current = new LatLng(lat,lng);

            truckMarker.setPosition(current);

        });

        animator.start();
    }
    private float getBearing(LatLng start, LatLng end) {

        double lat = Math.abs(start.latitude - end.latitude);
        double lng = Math.abs(start.longitude - end.longitude);

        if(start.latitude < end.latitude && start.longitude < end.longitude)
            return (float)(Math.toDegrees(Math.atan(lng / lat)));

        else if(start.latitude >= end.latitude && start.longitude < end.longitude)
            return (float)((90 - Math.toDegrees(Math.atan(lng / lat))) + 90);

        else if(start.latitude >= end.latitude && start.longitude >= end.longitude)
            return (float)(Math.toDegrees(Math.atan(lng / lat)) + 180);

        else if(start.latitude < end.latitude && start.longitude >= end.longitude)
            return (float)((90 - Math.toDegrees(Math.atan(lng / lat))) + 270);

        return -1;
    }
    private void sendNotification(String message){

        NotificationManager manager =
                (NotificationManager) getSystemService(NOTIFICATION_SERVICE);

        String channelId = "truck_alert";

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {

            NotificationChannel channel =
                    new NotificationChannel(channelId,
                            "Truck Alert",
                            NotificationManager.IMPORTANCE_HIGH);

            manager.createNotificationChannel(channel);
        }

        NotificationCompat.Builder builder =
                new NotificationCompat.Builder(this, channelId)
                        .setSmallIcon(R.drawable.truck_icon_64)
                        .setContentTitle("Garbage Truck Alert")
                        .setContentText(message)
                        .setPriority(NotificationCompat.PRIORITY_HIGH)
                        .setAutoCancel(true);

        manager.notify(1, builder.build());

    }
    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           String[] permissions,
                                           int[] grantResults) {

        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if(requestCode == 1){

            if(grantResults.length > 0 &&
                    grantResults[0] == PackageManager.PERMISSION_GRANTED){

                Toast.makeText(this,"Permission Granted",Toast.LENGTH_SHORT).show();

            }else{

                Toast.makeText(this,"Permission Denied",Toast.LENGTH_SHORT).show();
            }
        }
    }
    @Override
    protected void onDestroy() {
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
        super.onDestroy();
    }
}