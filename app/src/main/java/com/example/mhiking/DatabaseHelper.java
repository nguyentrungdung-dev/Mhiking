package com.example.mhiking;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.text.TextUtils;
import androidx.annotation.Nullable;

import com.example.mhiking.model.Hike;
import com.example.mhiking.model.Observation;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "mhike.db";
    private static final int DB_VERSION = 3;

    private static final String TABLE_USERS = "Users";
    private static final String COLUMN_USER_ID = "id";
    private static final String COLUMN_USERNAME = "username";
    private static final String COLUMN_PASSWORD = "password";

    public static final String TABLE_HIKES = "Hikes";
    public static final String H_COL_ID = "ID";
    public static final String H_COL_NAME = "Name";
    public static final String H_COL_LOCATION = "Location";
    public static final String H_COL_DATE = "Date";
    public static final String H_COL_PARKING = "ParkingAvailable";
    public static final String H_COL_LENGTH = "Length";
    public static final String H_COL_DIFFICULTY = "Difficulty";
    public static final String H_COL_DESCRIPTION = "Description";
    public static final String H_COL_CUSTOM1 = "CustomField1";
    public static final String H_COL_CUSTOM2 = "CustomField2";

    public static final String TABLE_OBS = "Observations";
    public static final String O_COL_ID = "ID";
    public static final String O_COL_HIKEID = "HikeID";
    public static final String O_COL_OBSERVATION = "Observation";
    public static final String O_COL_TIME = "TimeOfObservation";
    public static final String O_COL_COMMENTS = "AdditionalComments";

    public DatabaseHelper(@Nullable Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createUsers = "CREATE TABLE " + TABLE_USERS + "("
                + COLUMN_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_USERNAME + " TEXT UNIQUE, "
                + COLUMN_PASSWORD + " TEXT)";

        String createHikes = "CREATE TABLE " + TABLE_HIKES + " ("
                + H_COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + H_COL_NAME + " TEXT NOT NULL, "
                + H_COL_LOCATION + " TEXT NOT NULL, "
                + H_COL_DATE + " TEXT NOT NULL, "
                + H_COL_PARKING + " TEXT NOT NULL, "
                + H_COL_LENGTH + " REAL NOT NULL, "
                + H_COL_DIFFICULTY + " TEXT NOT NULL, "
                + H_COL_DESCRIPTION + " TEXT, "
                + H_COL_CUSTOM1 + " TEXT, "
                + H_COL_CUSTOM2 + " TEXT"
                + ");";

        String createObs = "CREATE TABLE " + TABLE_OBS + " ("
                + O_COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + O_COL_HIKEID + " INTEGER NOT NULL, "
                + O_COL_OBSERVATION + " TEXT NOT NULL, "
                + O_COL_TIME + " TEXT NOT NULL, "
                + O_COL_COMMENTS + " TEXT, "
                + "FOREIGN KEY(" + O_COL_HIKEID + ") REFERENCES " + TABLE_HIKES + "(" + H_COL_ID + ") ON DELETE CASCADE"
                + ");";

        db.execSQL(createUsers);
        db.execSQL(createHikes);
        db.execSQL(createObs);

        // enable foreign keys on creation (for older Androids)
        db.execSQL("PRAGMA foreign_keys=ON;");
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // simple drop & recreate for coursework; production: migrate properly
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_OBS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_HIKES);
        onCreate(db);
    }

    // ------------------- CRUD USERS -------------------

    public boolean registerUser(String username, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COLUMN_USERNAME, username);
        cv.put(COLUMN_PASSWORD, password);
        long result = db.insert(TABLE_USERS, null, cv);
        return result != -1;
    }

    public boolean checkUser(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_USERS + " WHERE username=? AND password=?",
                new String[]{username, password});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    // ------------- Hike CRUD ----------------

    public long insertHike(Hike h) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(H_COL_NAME, h.getName());
        cv.put(H_COL_LOCATION, h.getLocation());
        cv.put(H_COL_DATE, h.getDate());
        cv.put(H_COL_PARKING, h.getParkingAvailable());
        cv.put(H_COL_LENGTH, h.getLength());
        cv.put(H_COL_DIFFICULTY, h.getDifficulty());
        cv.put(H_COL_DESCRIPTION, h.getDescription());
        cv.put(H_COL_CUSTOM1, h.getCustomField1());
        cv.put(H_COL_CUSTOM2, h.getCustomField2());
        return db.insert(TABLE_HIKES, null, cv);
    }

    public ArrayList<Hike> getAllHikes() {
        ArrayList<Hike> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(TABLE_HIKES, null, null, null, null, null, H_COL_DATE + " DESC");
        if (c != null) {
            while (c.moveToNext()) {
                list.add(cursorToHike(c));
            }
            c.close();
        }
        return list;
    }

    public Hike getHikeById(long id) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(TABLE_HIKES, null, H_COL_ID + "=?", new String[]{String.valueOf(id)}, null, null, null);
        Hike h = null;
        if (c != null) {
            if (c.moveToFirst()) h = cursorToHike(c);
            c.close();
        }
        return h;
    }

    public int updateHike(Hike h) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(H_COL_NAME, h.getName());
        cv.put(H_COL_LOCATION, h.getLocation());
        cv.put(H_COL_DATE, h.getDate());
        cv.put(H_COL_PARKING, h.getParkingAvailable());
        cv.put(H_COL_LENGTH, h.getLength());
        cv.put(H_COL_DIFFICULTY, h.getDifficulty());
        cv.put(H_COL_DESCRIPTION, h.getDescription());
        cv.put(H_COL_CUSTOM1, h.getCustomField1());
        cv.put(H_COL_CUSTOM2, h.getCustomField2());
        return db.update(TABLE_HIKES, cv, H_COL_ID + "=?", new String[]{String.valueOf(h.getId())});
    }

    public int deleteHike(long id) {
        SQLiteDatabase db = getWritableDatabase();
        // Observations have foreign key ON DELETE CASCADE; ensure enabled
        return db.delete(TABLE_HIKES, H_COL_ID + "=?", new String[]{String.valueOf(id)});
    }

    public void resetDatabase() {
        SQLiteDatabase db = getWritableDatabase();
        db.execSQL("DELETE FROM " + TABLE_OBS);
        db.execSQL("DELETE FROM " + TABLE_HIKES);
        // optional: vacuum
        db.execSQL("VACUUM");
    }

    private Hike cursorToHike(Cursor c) {
        Hike h = new Hike();
        h.setId(c.getLong(c.getColumnIndexOrThrow(H_COL_ID)));
        h.setName(c.getString(c.getColumnIndexOrThrow(H_COL_NAME)));
        h.setLocation(c.getString(c.getColumnIndexOrThrow(H_COL_LOCATION)));
        h.setDate(c.getString(c.getColumnIndexOrThrow(H_COL_DATE)));
        h.setParkingAvailable(c.getString(c.getColumnIndexOrThrow(H_COL_PARKING)));
        h.setLength(c.getDouble(c.getColumnIndexOrThrow(H_COL_LENGTH)));
        h.setDifficulty(c.getString(c.getColumnIndexOrThrow(H_COL_DIFFICULTY)));
        h.setDescription(c.getString(c.getColumnIndexOrThrow(H_COL_DESCRIPTION)));
        h.setCustomField1(c.getString(c.getColumnIndexOrThrow(H_COL_CUSTOM1)));
        h.setCustomField2(c.getString(c.getColumnIndexOrThrow(H_COL_CUSTOM2)));
        return h;
    }

    // ------------- Observation CRUD ----------------

    public long insertObservation(Observation o) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(O_COL_HIKEID, o.getHikeId());
        cv.put(O_COL_OBSERVATION, o.getObservation());
        if (TextUtils.isEmpty(o.getTimeOfObservation())) {
            o.setTimeOfObservation(nowString());
        }
        cv.put(O_COL_TIME, o.getTimeOfObservation());
        cv.put(O_COL_COMMENTS, o.getAdditionalComments());
        return db.insert(TABLE_OBS, null, cv);
    }

    public ArrayList<Observation> getObservationsForHike(long hikeId) {
        ArrayList<Observation> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(TABLE_OBS, null, O_COL_HIKEID + "=?", new String[]{String.valueOf(hikeId)}, null, null, O_COL_TIME + " DESC");
        if (c != null) {
            while (c.moveToNext()) list.add(cursorToObservation(c));
            c.close();
        }
        return list;
    }

    public Observation getObservationById(long id) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(TABLE_OBS, null, O_COL_ID + "=?", new String[]{String.valueOf(id)}, null, null, null);
        Observation o = null;
        if (c != null) {
            if (c.moveToFirst()) o = cursorToObservation(c);
            c.close();
        }
        return o;
    }

    public int updateObservation(Observation o) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(O_COL_OBSERVATION, o.getObservation());
        cv.put(O_COL_TIME, o.getTimeOfObservation());
        cv.put(O_COL_COMMENTS, o.getAdditionalComments());
        return db.update(TABLE_OBS, cv, O_COL_ID + "=?", new String[]{String.valueOf(o.getId())});
    }

    public int deleteObservation(long id) {
        SQLiteDatabase db = getWritableDatabase();
        return db.delete(TABLE_OBS, O_COL_ID + "=?", new String[]{String.valueOf(id)});
    }

    private Observation cursorToObservation(Cursor c) {
        Observation o = new Observation();
        o.setId(c.getLong(c.getColumnIndexOrThrow(O_COL_ID)));
        o.setHikeId(c.getLong(c.getColumnIndexOrThrow(O_COL_HIKEID)));
        o.setObservation(c.getString(c.getColumnIndexOrThrow(O_COL_OBSERVATION)));
        o.setTimeOfObservation(c.getString(c.getColumnIndexOrThrow(O_COL_TIME)));
        o.setAdditionalComments(c.getString(c.getColumnIndexOrThrow(O_COL_COMMENTS)));
        return o;
    }

    // ------------- Search ----------------
    // Basic substring search by name, and optional filters by location, length range, date
    public ArrayList<Hike> searchHikes(String nameQuery, String location, Double lengthMin, Double lengthMax, String date) {
        ArrayList<Hike> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        StringBuilder where = new StringBuilder();
        ArrayList<String> args = new ArrayList<>();

        if (!isEmpty(nameQuery)) {
            where.append(H_COL_NAME + " LIKE ?");
            args.add("%" + nameQuery + "%");
        }
        if (!isEmpty(location)) {
            if (where.length() > 0) where.append(" AND ");
            where.append(H_COL_LOCATION + " LIKE ?");
            args.add("%" + location + "%");
        }
        if (lengthMin != null) {
            if (where.length() > 0) where.append(" AND ");
            where.append(H_COL_LENGTH + " >= ?");
            args.add(String.valueOf(lengthMin));
        }
        if (lengthMax != null) {
            if (where.length() > 0) where.append(" AND ");
            where.append(H_COL_LENGTH + " <= ?");
            args.add(String.valueOf(lengthMax));
        }
        if (!isEmpty(date)) {
            if (where.length() > 0) where.append(" AND ");
            where.append(H_COL_DATE + " = ?");
            args.add(date);
        }

        Cursor c = db.query(TABLE_HIKES, null, where.length() == 0 ? null : where.toString(), args.size() == 0 ? null : args.toArray(new String[0]), null, null, H_COL_DATE + " DESC");
        if (c != null) {
            while (c.moveToNext()) list.add(cursorToHike(c));
            c.close();
        }
        return list;
    }

    private boolean isEmpty(String s) {
        return s == null || s.trim().length() == 0;
    }

    private String nowString() {
        SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        return fmt.format(new Date());
    }
}
