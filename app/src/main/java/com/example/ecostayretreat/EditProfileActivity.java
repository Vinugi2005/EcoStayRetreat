package com.example.ecostayretreat;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Calendar;

public class EditProfileActivity extends AppCompatActivity {

    EditText etName, etEmail, etPhone, etStartDate, etEndDate, etCurrentPassword, etNewPassword;
    Button btnUpdate;
    DatabaseHelper dbHelper;
    String userEmail; // dynamically loaded

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPhone = findViewById(R.id.etPhone);
        etStartDate = findViewById(R.id.etStartDate);
        etEndDate = findViewById(R.id.etEndDate);
        etCurrentPassword = findViewById(R.id.etCurrentPassword);
        etNewPassword = findViewById(R.id.etNewPassword);
        btnUpdate = findViewById(R.id.btnUpdate);

        dbHelper = new DatabaseHelper(this);

        // ✅ Get logged-in email from SharedPreferences
        SharedPreferences prefs = getSharedPreferences("UserSession", MODE_PRIVATE);
        userEmail = prefs.getString("email", null);

        if (userEmail == null) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Set email in field (not editable)
        etEmail.setText(userEmail);
        etEmail.setEnabled(false);

        // Load existing user data
        Cursor cursor = dbHelper.getUserByEmail(userEmail);
        if (cursor != null && cursor.moveToFirst()) {
            etName.setText(cursor.getString(cursor.getColumnIndexOrThrow("name")));
            etPhone.setText(cursor.getString(cursor.getColumnIndexOrThrow("phone")));
            etStartDate.setText(cursor.getString(cursor.getColumnIndexOrThrow("travel_start")));
            etEndDate.setText(cursor.getString(cursor.getColumnIndexOrThrow("travel_end")));
            cursor.close();
        }

        // Date pickers
        etStartDate.setOnClickListener(v -> showDatePicker(etStartDate));
        etEndDate.setOnClickListener(v -> showDatePicker(etEndDate));

        // Update profile logic
        btnUpdate.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String phone = etPhone.getText().toString().trim();
            String start = etStartDate.getText().toString().trim();
            String end = etEndDate.getText().toString().trim();
            String currentPassword = etCurrentPassword.getText().toString().trim();
            String newPassword = etNewPassword.getText().toString().trim();

            if (name.isEmpty() || phone.isEmpty()) {
                Toast.makeText(this, "Fill in all required fields", Toast.LENGTH_SHORT).show();
                return;
            }

            // Update profile
            boolean profileUpdated = dbHelper.updateUserProfile(userEmail, name, phone, start, end);
            Log.d("PROFILE_UPDATE", "Profile updated? " + profileUpdated);

            boolean passwordUpdated = false;

            // Password update only if fields are filled
            if (!currentPassword.isEmpty() && !newPassword.isEmpty()) {
                Cursor pwdCursor = dbHelper.getUserByEmail(userEmail);
                if (pwdCursor != null && pwdCursor.moveToFirst()) {
                    String storedPwd = pwdCursor.getString(pwdCursor.getColumnIndexOrThrow("password"));
                    if (storedPwd.equals(currentPassword)) {
                        passwordUpdated = dbHelper.updateUserPassword(userEmail, newPassword);
                    } else {
                        Toast.makeText(this, "Current password is incorrect", Toast.LENGTH_SHORT).show();
                        pwdCursor.close();
                        return;
                    }
                }
                if (pwdCursor != null) pwdCursor.close();
            }

            if (profileUpdated || passwordUpdated) {
                Toast.makeText(this, "Profile updated" + (passwordUpdated ? " with password" : ""), Toast.LENGTH_SHORT).show();
                startActivity(new Intent(this, HomeActivity.class));
                finish();
            } else {
                Toast.makeText(this, "Update failed", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Date picker helper
    private void showDatePicker(EditText field) {
        Calendar c = Calendar.getInstance();
        new DatePickerDialog(this, (DatePicker view, int y, int m, int d) ->
                field.setText(d + "/" + (m + 1) + "/" + y),
                c.get(Calendar.YEAR),
                c.get(Calendar.MONTH),
                c.get(Calendar.DAY_OF_MONTH)).show();
    }
}
