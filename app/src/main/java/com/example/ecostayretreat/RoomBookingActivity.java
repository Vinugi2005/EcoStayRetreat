package com.example.ecostayretreat;


import android.annotation.SuppressLint;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.SharedPreferences;

import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

public class RoomBookingActivity extends AppCompatActivity {

    Spinner roomTypeSpinner;
    CheckBox availabilityCheckBox;
    SeekBar priceSeekBar;
    TextView priceLabel;

    Button btnBookMountainCabin, btnBookEcoPod, btnBookDeluxeRoom, btnBookFamilySuite, btnBookStandardRoom;
    View mountainCabinCard, ecoPodCard, deluxeCard, familySuiteCard, standardCard;

    int maxPrice = 100000;
    DatabaseHelper dbHelper;
    String loggedInUserEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_room_booking);

        dbHelper = new DatabaseHelper(this);

        // Get logged-in user email
        SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
        loggedInUserEmail = prefs.getString("email", "default@email.com");

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.mainRoomBooking), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize UI
        roomTypeSpinner = findViewById(R.id.roomTypeSpinner);
        availabilityCheckBox = findViewById(R.id.availabilityCheckBox);
        priceSeekBar = findViewById(R.id.priceSeekBar);
        priceLabel = findViewById(R.id.priceLabel);

        btnBookMountainCabin = findViewById(R.id.btnBookMountainCabin);
        btnBookEcoPod = findViewById(R.id.btnBookEcoPod);
        btnBookDeluxeRoom = findViewById(R.id.btnBookDeluxeRoom);
        btnBookFamilySuite = findViewById(R.id.btnBookFamilySuite);
        btnBookStandardRoom = findViewById(R.id.btnBookStandardRoom);

        // Get card views from buttons
        mountainCabinCard = (View) btnBookMountainCabin.getParent().getParent();
        ecoPodCard = (View) btnBookEcoPod.getParent().getParent();
        deluxeCard = (View) btnBookDeluxeRoom.getParent().getParent();
        familySuiteCard = (View) btnBookFamilySuite.getParent().getParent();
        standardCard = (View) btnBookStandardRoom.getParent().getParent();

        // Spinner setup
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                new String[]{"All", "Cabin", "Pod", "Suite", "Deluxe", "Standard"}
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        roomTypeSpinner.setAdapter(adapter);

        // Set click listeners for booking
        btnBookMountainCabin.setOnClickListener(v -> showDatePickerAndBook("Mountain-View Cabin", "Cabin", 70000));
        btnBookEcoPod.setOnClickListener(v -> showDatePickerAndBook("Eco-Pod", "Pod", 50000));
        btnBookDeluxeRoom.setOnClickListener(v -> showDatePickerAndBook("Deluxe Room", "Deluxe", 60000));
        btnBookFamilySuite.setOnClickListener(v -> showDatePickerAndBook("Family Suite", "Suite", 100000));
        btnBookStandardRoom.setOnClickListener(v -> showDatePickerAndBook("Standard Room", "Standard", 50000));

        // Price SeekBar
        priceSeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @SuppressLint("SetTextI18n")
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                maxPrice = progress;
                priceLabel.setText("Max Price: LKR " + progress);
                applyFilters();
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        roomTypeSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                applyFilters();
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        availabilityCheckBox.setOnCheckedChangeListener((buttonView, isChecked) -> applyFilters());

        applyFilters();
    }

    private void showDatePickerAndBook(String roomName, String roomType, int price) {
        final Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                RoomBookingActivity.this,
                (view, year1, monthOfYear, dayOfMonth) -> {
                    String selectedDate = year1 + "-" + String.format("%02d", (monthOfYear + 1)) + "-" + String.format("%02d", dayOfMonth);
                    @SuppressLint("SimpleDateFormat") SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                    String bookingDateTime = sdf.format(new Date());

                    boolean bookingSuccess = dbHelper.bookRoom(
                            roomName, roomType, price, loggedInUserEmail,
                            selectedDate + " " + bookingDateTime
                    );

                    if (bookingSuccess) {
                        Toast.makeText(RoomBookingActivity.this, roomName + " booked for " + selectedDate + "!", Toast.LENGTH_SHORT).show();
                        startActivity(new Intent(RoomBookingActivity.this, ActivityReservationActivity.class));
                    } else {
                        Toast.makeText(RoomBookingActivity.this, "Booking failed! Please try again.", Toast.LENGTH_SHORT).show();
                    }
                },
                year, month, day
        );

        datePickerDialog.show();
    }

    private void applyFilters() {
        String selectedType = roomTypeSpinner.getSelectedItem().toString();
        boolean showAvailableOnly = availabilityCheckBox.isChecked();

        // Simulated availability
        filterCard(mountainCabinCard, selectedType, "Cabin", 70000, showAvailableOnly, true);
        filterCard(ecoPodCard, selectedType, "Pod", 50000, showAvailableOnly, true);
        filterCard(deluxeCard, selectedType, "Deluxe", 60000, showAvailableOnly, true);
        filterCard(familySuiteCard, selectedType, "Suite", 100000, showAvailableOnly, true);
        filterCard(standardCard, selectedType, "Standard", 50000, showAvailableOnly, true);
    }

    private void filterCard(View card, String selectedType, String roomType, int price, boolean checkAvailability, boolean isAvailable) {
        boolean matchesType = selectedType.equals("All") || selectedType.equals(roomType);
        boolean matchesPrice = price <= maxPrice;
        boolean matchesAvailability = !checkAvailability || isAvailable;

        card.setVisibility((matchesType && matchesPrice && matchesAvailability) ? View.VISIBLE : View.GONE);
    }
}
