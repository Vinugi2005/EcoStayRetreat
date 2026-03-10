package com.example.ecostayretreat;

import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class LocalInfoActivity extends AppCompatActivity {

    Button btnSubscribeNotifications;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_local_info); // Your XML layout

        // Initialize button
        btnSubscribeNotifications = findViewById(R.id.btnSubscribeNotifications);

        // Set click listener
        btnSubscribeNotifications.setOnClickListener(v -> {
            Toast.makeText(LocalInfoActivity.this,
                    "You are subscribed to eco-friendly updates!",
                    Toast.LENGTH_SHORT).show();
        });
    }
}
