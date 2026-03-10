package com.example.ecostayretreat;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

public class BookingDetailsActivity extends AppCompatActivity {

    DatabaseHelper dbHelper;
    LinearLayout bookingsContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_booking_details);

        bookingsContainer = findViewById(R.id.bookingsContainer);
        dbHelper = new DatabaseHelper(this);

        loadRoomBookings();
        loadServiceBookings();
    }

    private void loadRoomBookings() {
        Cursor cursor = dbHelper.getAllRooms();
        if (cursor != null && cursor.moveToFirst()) {
            addSectionTitle("Room Bookings");
            do {
                String roomName = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ROOM_NAME));
                String bookedBy = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ROOM_BOOKED_BY));
                String start = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_TRAVEL_START));
                String end = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_TRAVEL_END));
                int guests = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_NUM_GUESTS));

                if (bookedBy != null && !bookedBy.isEmpty()) {
                    TextView tv = new TextView(this);
                    tv.setText("Room: " + roomName +
                            "\nBooked by: " + bookedBy +
                            "\nGuests: " + guests +
                            "\nFrom: " + start + " To: " + end);
                    tv.setPadding(16, 16, 16, 16);
                    tv.setBackgroundResource(android.R.drawable.dialog_holo_light_frame);

                    LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                    );
                    params.setMargins(0, 0, 0, 16);
                    tv.setLayoutParams(params);

                    bookingsContainer.addView(tv);
                }

            } while (cursor.moveToNext());
            cursor.close();
        } else {
            Toast.makeText(this, "No room bookings found", Toast.LENGTH_SHORT).show();
        }
    }

    private void loadServiceBookings() {
        Cursor cursor = dbHelper.getAllServices();
        if (cursor != null && cursor.moveToFirst()) {
            addSectionTitle("Service Bookings");
            do {
                String serviceName = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_SERVICE_NAME));
                String bookedBy = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_SERVICE_BOOKED_BY));
                String bookingDate = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_SERVICE_BOOKING_DATE));

                if (bookedBy != null && !bookedBy.isEmpty()) {
                    TextView tv = new TextView(this);
                    tv.setText("Service: " + serviceName +
                            "\nBooked by: " + bookedBy +
                            "\nDate: " + bookingDate);
                    tv.setPadding(16, 16, 16, 16);
                    tv.setBackgroundResource(android.R.drawable.dialog_holo_light_frame);

                    LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                    );
                    params.setMargins(0, 0, 0, 16);
                    tv.setLayoutParams(params);

                    bookingsContainer.addView(tv);
                }

            } while (cursor.moveToNext());
            cursor.close();
        } else {
            Toast.makeText(this, "No service bookings found", Toast.LENGTH_SHORT).show();
        }
    }

    private void addSectionTitle(String title) {
        TextView sectionTitle = new TextView(this);
        sectionTitle.setText(title);
        sectionTitle.setTextSize(18);
        sectionTitle.setPadding(16, 32, 16, 16);
        bookingsContainer.addView(sectionTitle);
    }
}
