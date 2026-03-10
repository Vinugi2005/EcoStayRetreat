package com.example.ecostayretreat;

import android.app.DatePickerDialog;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

public class ActivityReservationActivity extends AppCompatActivity {

    Button btnBookGuidedHike, btnBookBirdWatching, btnBookWorkshop, btnBookCanoeing, btnBookEcoTour;
    DatabaseHelper dbHelper;
    String loggedInUserEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reservation);

        dbHelper = new DatabaseHelper(this);

        // Get logged-in user email from SharedPreferences
        SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
        loggedInUserEmail = prefs.getString("email", "default@email.com");

        // Initialize buttons
        btnBookGuidedHike = findViewById(R.id.btnBookGuidedHike);
        btnBookBirdWatching = findViewById(R.id.btnBookBirdWatching);
        btnBookWorkshop = findViewById(R.id.btnBookWorkshop);
        btnBookCanoeing = findViewById(R.id.btnBookCanoeing);
        btnBookEcoTour = findViewById(R.id.btnBookEcoTour);

        // Set click listeners
        btnBookGuidedHike.setOnClickListener(v -> showDatePickerAndBook("Guided Hike"));
        btnBookBirdWatching.setOnClickListener(v -> showDatePickerAndBook("Bird Watching Tour"));
        btnBookWorkshop.setOnClickListener(v -> showDatePickerAndBook("Sustainability Workshop"));
        btnBookCanoeing.setOnClickListener(v -> showDatePickerAndBook("Eco Canoeing"));
        btnBookEcoTour.setOnClickListener(v -> showDatePickerAndBook("Eco Tour"));
    }

    private void showDatePickerAndBook(String activityName) {
        final Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                ActivityReservationActivity.this,
                (view, year1, monthOfYear, dayOfMonth) -> {
                    // Format selected date
                    String selectedDate = year1 + "-" + String.format("%02d", (monthOfYear + 1)) + "-" + String.format("%02d", dayOfMonth);

                    // Current timestamp
                    String bookingDateTime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());

                    // Map activity name to ID
                    int activityId = getActivityIdByName(activityName);

                    if (activityId != -1) {
                        boolean success = dbHelper.bookService(activityId, loggedInUserEmail, selectedDate + " " + bookingDateTime);
                        if (success) {
                            Toast.makeText(this, activityName + " booked for " + selectedDate + "!", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(this, "Booking failed! Please try again.", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(this, "Activity not found.", Toast.LENGTH_SHORT).show();
                    }
                },
                year, month, day
        );

        datePickerDialog.show();
    }

    private int getActivityIdByName(String activityName) {
        int activityId = -1;
        Cursor cursor = dbHelper.getAllServices(); // Explicit type
        if (cursor != null && cursor.moveToFirst()) {
            do {
                String name = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_SERVICE_NAME));
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_SERVICE_ID));
                if (name.equals(activityName)) {
                    activityId = id;
                    break;
                }
            } while (cursor.moveToNext());
            cursor.close();
        }
        return activityId;
    }
}
