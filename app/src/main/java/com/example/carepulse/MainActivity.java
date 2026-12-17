package com.example.carepulse;

import android.Manifest;
import android.content.*;
import android.content.pm.PackageManager;
import android.hardware.*;
import android.location.Location;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.telephony.SmsManager;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.google.android.gms.location.*;

public class MainActivity extends AppCompatActivity {

    Button btnSOS, btnAdd, btnOther;
    FusedLocationProviderClient locationClient;

    SensorManager sensorManager;
    Sensor accelerometer;

    MediaPlayer siren;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_main);

        btnSOS = findViewById(R.id.btnSOS);
        btnAdd = findViewById(R.id.btnAdd);
        btnOther = findViewById(R.id.btnOther);

        locationClient = LocationServices.getFusedLocationProviderClient(this);

        // 🔐 Permissions
        ActivityCompat.requestPermissions(this,
                new String[]{
                        Manifest.permission.SEND_SMS,
                        Manifest.permission.CALL_PHONE,
                        Manifest.permission.ACCESS_FINE_LOCATION
                }, 1);

        // 🚨 Siren
        siren = MediaPlayer.create(this, R.raw.siren);

        // 🔴 SOS BUTTON
        btnSOS.setOnClickListener(v -> {
            siren.start();
            sendSOS();
        });

        // ➕ Add Contacts
        btnAdd.setOnClickListener(v ->
                startActivity(new Intent(this, AddContactActivity.class)));

        // 🧠 Symptoms
        btnOther.setOnClickListener(v ->
                startActivity(new Intent(this, SymptomActivity.class)));

        // 📳 SHAKE DETECTION
        sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);

        sensorManager.registerListener(new SensorEventListener() {
            @Override
            public void onSensorChanged(SensorEvent e) {

                float x = e.values[0];
                float y = e.values[1];
                float z = e.values[2];

                float force = (float) Math.sqrt(x*x + y*y + z*z);

                if (force > 15) {
                    siren.start();
                    sendSOS();
                }
            }

            public void onAccuracyChanged(Sensor s, int a) {}
        }, accelerometer, SensorManager.SENSOR_DELAY_NORMAL);
    }

    private void sendSOS() {

        if (ActivityCompat.checkSelfPermission(this,
                Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED)
            return;

        locationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
                .addOnSuccessListener(location -> {

                    String msg;

                    if (location != null) {
                        double lat = location.getLatitude();
                        double lon = location.getLongitude();

                        msg = "🚨 EMERGENCY!\nMy Location:\nhttps://maps.google.com/?q="
                                + lat + "," + lon;
                    } else {
                        msg = "🚨 Location not available";
                    }

                    SharedPreferences sp = getSharedPreferences("contacts", MODE_PRIVATE);
                    String data = sp.getString("nums", "");
                    String[] numbers = data.split(",");

                    for (String num : numbers) {

                        if (num.isEmpty()) continue;

                        // 📩 SMS BACKUP (OFFLINE)
                        try {
                            SmsManager.getDefault().sendTextMessage(num, null, msg, null, null);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }

                        // 📲 WHATSAPP
                        try {
                            Intent intent = new Intent(Intent.ACTION_VIEW);
                            intent.setData(Uri.parse("https://wa.me/" + num + "?text=" + Uri.encode(msg)));
                            startActivity(intent);
                        } catch (Exception e) {
                            Toast.makeText(this, "WhatsApp not installed", Toast.LENGTH_SHORT).show();
                        }

                        // 📞 CALL
                        String callNumber = num.startsWith("+") ? num : "+" + num;

                        Intent call = new Intent(Intent.ACTION_CALL);
                        call.setData(Uri.parse("tel:" + callNumber));

                        if (ActivityCompat.checkSelfPermission(this,
                                Manifest.permission.CALL_PHONE) == PackageManager.PERMISSION_GRANTED) {
                            startActivity(call);
                        }

                        break; // avoid crash
                    }
                });
    }
}