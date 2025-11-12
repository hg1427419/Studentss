package com.example.students.data;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DBHelper extends SQLiteOpenHelper {
    private static final String DB_NAME = "students.db";
    private static final int DB_VERSION = 1;

    public DBHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + StudentContract.TABLE + " (" +
                StudentContract.Columns._ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                StudentContract.Columns.NAME + " TEXT NOT NULL, " +
                StudentContract.Columns.EMAIL + " TEXT UNIQUE NOT NULL, " +
                StudentContract.Columns.YEAR + " INTEGER NOT NULL)";

        db.execSQL(createTable);

        // Insert sample data
        db.execSQL("INSERT INTO " + StudentContract.TABLE + " (" +
                StudentContract.Columns.NAME + ", " +
                StudentContract.Columns.EMAIL + ", " +
                StudentContract.Columns.YEAR + ") VALUES " +
                "('Aina', 'aina@poliku.edu', 1), " +
                "('Hafiz', 'hafiz@poliku.edu', 2)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + StudentContract.TABLE);
        onCreate(db);
    }
}