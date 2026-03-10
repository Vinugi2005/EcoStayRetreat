package com.example.ecostayretreat;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

public class DatabaseHelper extends SQLiteOpenHelper {

    // Database
    private static final String DATABASE_NAME = "ecostay.db";
    private static final int DATABASE_VERSION = 4; // bumped for schema updates

    // --- User Table ---
    private static final String USER_TABLE = "users";
    public static final String COLUMN_USER_ID = "user_id";
    public static final String COLUMN_USER_NAME = "name";
    public static final String COLUMN_USER_EMAIL = "email";
    public static final String COLUMN_USER_PASSWORD = "password";
    public static final String COLUMN_USER_PHONE = "phone";
    public static final String COLUMN_TRAVEL_START = "travel_start";
    public static final String COLUMN_TRAVEL_END = "travel_end";

    // --- Room Table ---
    private static final String ROOM_TABLE = "rooms";
    public static final String COLUMN_ROOM_ID = "room_id";
    public static final String COLUMN_ROOM_NAME = "room_name";
    public static final String COLUMN_ROOM_TYPE = "room_type";
    public static final String COLUMN_ROOM_PRICE = "room_price";
    public static final String COLUMN_ROOM_BOOKED_BY = "booked_by";
    public static final String COLUMN_ROOM_BOOKING_DATE = "booking_date";
    public static final String COLUMN_NUM_GUESTS = "num_guests";

    // --- Service Table ---
    private static final String SERVICE_TABLE = "services";
    public static final String COLUMN_SERVICE_ID = "service_id";
    public static final String COLUMN_SERVICE_NAME = "service_name";
    public static final String COLUMN_SERVICE_PRICE = "service_price";
    public static final String COLUMN_SERVICE_BOOKED_BY = "booked_by";
    public static final String COLUMN_SERVICE_BOOKING_DATE = "booking_date";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        createUserTable(db);
        createRoomTable(db);
        createServiceTable(db);
        insertSampleData(db);
    }

    private void createUserTable(SQLiteDatabase db) {
        String query = "CREATE TABLE " + USER_TABLE + " (" +
                COLUMN_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                COLUMN_USER_NAME + " TEXT NOT NULL," +
                COLUMN_USER_EMAIL + " TEXT UNIQUE NOT NULL," +
                COLUMN_USER_PASSWORD + " TEXT NOT NULL," +
                COLUMN_USER_PHONE + " TEXT," +
                COLUMN_TRAVEL_START + " TEXT," +
                COLUMN_TRAVEL_END + " TEXT)";
        db.execSQL(query);
    }

    private void createRoomTable(SQLiteDatabase db) {
        String query = "CREATE TABLE " + ROOM_TABLE + " (" +
                COLUMN_ROOM_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                COLUMN_ROOM_NAME + " TEXT NOT NULL," +
                COLUMN_ROOM_TYPE + " TEXT NOT NULL," +
                COLUMN_ROOM_PRICE + " INTEGER NOT NULL," +
                COLUMN_ROOM_BOOKED_BY + " TEXT," +
                COLUMN_ROOM_BOOKING_DATE + " TEXT," +
                COLUMN_NUM_GUESTS + " INTEGER," +
                COLUMN_TRAVEL_START + " TEXT," +
                COLUMN_TRAVEL_END + " TEXT)";
        db.execSQL(query);
    }

    private void createServiceTable(SQLiteDatabase db) {
        String query = "CREATE TABLE " + SERVICE_TABLE + " (" +
                COLUMN_SERVICE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                COLUMN_SERVICE_NAME + " TEXT NOT NULL," +
                COLUMN_SERVICE_PRICE + " INTEGER NOT NULL," +
                COLUMN_SERVICE_BOOKED_BY + " TEXT," +
                COLUMN_SERVICE_BOOKING_DATE + " TEXT)";
        db.execSQL(query);
    }

    private void insertSampleData(SQLiteDatabase db) {
        // Sample rooms
        String[][] rooms = {
                {"Mountain-View Cabin", "Cabin", "70000"},
                {"Eco-Pod", "Pod", "50000"},
                {"Deluxe Room", "Deluxe", "60000"},
                {"Family Suite", "Suite", "100000"},
                {"Standard Room", "Standard", "50000"}
        };
        for (String[] room : rooms) {
            ContentValues values = new ContentValues();
            values.put(COLUMN_ROOM_NAME, room[0]);
            values.put(COLUMN_ROOM_TYPE, room[1]);
            values.put(COLUMN_ROOM_PRICE, room[2]);
            db.insert(ROOM_TABLE, null, values);
        }

        // Sample services
        String[][] services = {
                {"Guided Hike", "500"},
                {"Bird Watching Tour", "700"},
                {"Sustainability Workshop", "1000"},
                {"Eco Canoeing", "800"}
        };
        for (String[] service : services) {
            ContentValues values = new ContentValues();
            values.put(COLUMN_SERVICE_NAME, service[0]);
            values.put(COLUMN_SERVICE_PRICE, service[1]);
            db.insert(SERVICE_TABLE, null, values);
        }
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + USER_TABLE);
        db.execSQL("DROP TABLE IF EXISTS " + ROOM_TABLE);
        db.execSQL("DROP TABLE IF EXISTS " + SERVICE_TABLE);
        onCreate(db);
    }

    // --- User Methods ---
    public boolean registerUser(String name, String email, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        try {
            ContentValues values = new ContentValues();
            values.put(COLUMN_USER_NAME, name);
            values.put(COLUMN_USER_EMAIL, email);
            values.put(COLUMN_USER_PASSWORD, password);
            long result = db.insert(USER_TABLE, null, values);
            return result != -1;
        } catch (SQLException e) {
            Log.e("DB_ERROR", "Registration failed: " + e.getMessage());
            return false;
        } finally {
            db.close();
        }
    }

    public boolean loginUser(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + USER_TABLE +
                " WHERE " + COLUMN_USER_EMAIL + "=? AND " + COLUMN_USER_PASSWORD + "=?", new String[]{email, password});
        boolean exists = cursor.moveToFirst();
        cursor.close();
        db.close();
        return exists;
    }

    public Cursor getUserByEmail(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + USER_TABLE + " WHERE " + COLUMN_USER_EMAIL + "=?", new String[]{email});
    }

    public boolean updateUserProfile(String email, String name, String phone, String start, String end) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USER_NAME, name);
        values.put(COLUMN_USER_PHONE, phone);
        values.put(COLUMN_TRAVEL_START, start);
        values.put(COLUMN_TRAVEL_END, end);
        int rows = db.update(USER_TABLE, values, COLUMN_USER_EMAIL + "=?", new String[]{email});
        db.close();
        return rows > 0;
    }

    public boolean updateUserPassword(String email, String newPassword) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USER_PASSWORD, newPassword);
        int rows = db.update(USER_TABLE, values, COLUMN_USER_EMAIL + "=?", new String[]{email});
        db.close();
        return rows > 0;
    }

    // --- Room Methods ---
    public boolean bookRoom(String roomName, String bookedBy, int numGuests, String startDate, String endDate) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_ROOM_BOOKED_BY, bookedBy);
        values.put(COLUMN_NUM_GUESTS, numGuests);
        values.put(COLUMN_TRAVEL_START, startDate);
        values.put(COLUMN_TRAVEL_END, endDate);
        int rows = db.update(ROOM_TABLE, values, COLUMN_ROOM_NAME + "=?", new String[]{roomName});
        db.close();
        return rows > 0;
    }

    public Cursor getAllRooms() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + ROOM_TABLE, null);
    }

    // --- Service Methods ---
    public boolean bookService(int serviceId, String bookedBy, String bookingDate) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_SERVICE_BOOKED_BY, bookedBy);
        values.put(COLUMN_SERVICE_BOOKING_DATE, bookingDate);
        int rows = db.update(SERVICE_TABLE, values, COLUMN_SERVICE_ID + "=?", new String[]{String.valueOf(serviceId)});
        db.close();
        return rows > 0;
    }

    public Cursor getAllServices() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + SERVICE_TABLE, null);
    }
}
