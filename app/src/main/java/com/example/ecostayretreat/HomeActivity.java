package com.example.ecostayretreat;


import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class HomeActivity extends AppCompatActivity {

    Button btnBookingRooms, btnReserveActivities, btnLocalInfo, btnEditProfile, btnBookingDetails;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home); // Your ScrollView XML

        // Initialize buttons
        btnBookingRooms = findViewById(R.id.btnBookingRooms);
        btnReserveActivities = findViewById(R.id.btnReserveActivities);
        btnLocalInfo = findViewById(R.id.btnLocalInfo);
        btnEditProfile = findViewById(R.id.btnEditProfile);
        btnBookingDetails = findViewById(R.id.btnBookingDetails);

        // Navigate to Room Booking Activity
        btnBookingRooms.setOnClickListener(v ->
                startActivity(new Intent(HomeActivity.this, RoomBookingActivity.class)));

        // Navigate to Activity Reservation
        btnReserveActivities.setOnClickListener(v ->
                startActivity(new Intent(HomeActivity.this, ActivityReservationActivity.class)));

        // Navigate to Local Nature & Resort Info
        btnLocalInfo.setOnClickListener(v ->
                startActivity(new Intent(HomeActivity.this, LocalInfoActivity.class)));

        // Navigate to Edit Profile
        btnEditProfile.setOnClickListener(v ->
                startActivity(new Intent(HomeActivity.this, EditProfileActivity.class)));

        // Navigate to Booking Details
        btnBookingDetails.setOnClickListener(v ->
                startActivity(new Intent(HomeActivity.this, BookingDetailsActivity.class)));
    }
}
