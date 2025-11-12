package com.example.students.data;

import android.content.ContentProvider;
import android.content.ContentUris;
import android.content.ContentValues;
import android.content.UriMatcher;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import android.provider.BaseColumns;

public class StudentProvider extends ContentProvider {
    private static final int STUDENTS = 100;
    private static final int STUDENT_ID = 101;

    private static final UriMatcher URI_MATCHER = new UriMatcher(UriMatcher.NO_MATCH);

    static {
        URI_MATCHER.addURI(StudentContract.AUTHORITY, StudentContract.TABLE, STUDENTS);
        URI_MATCHER.addURI(StudentContract.AUTHORITY, StudentContract.TABLE + "/#", STUDENT_ID);
    }

    private DBHelper dbHelper;

    @Override
    public boolean onCreate() {
        dbHelper = new DBHelper(getContext());
        return true;
    }

    @Override
    public Cursor query(Uri uri, String[] projection, String selection,
                        String[] selectionArgs, String sortOrder) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor;

        switch (URI_MATCHER.match(uri)) {
            case STUDENTS:
                cursor = db.query(StudentContract.TABLE, projection, selection,
                        selectionArgs, null, null, sortOrder);
                break;
            case STUDENT_ID:
                long id = ContentUris.parseId(uri);
                cursor = db.query(StudentContract.TABLE, projection,
                        BaseColumns._ID + "=?",
                        new String[]{String.valueOf(id)}, null, null, sortOrder);
                break;
            default:
                throw new IllegalArgumentException("Unknown URI: " + uri);
        }

        cursor.setNotificationUri(getContext().getContentResolver(), uri);
        return cursor;
    }

    @Override
    public Uri insert(Uri uri, ContentValues values) {
        if (URI_MATCHER.match(uri) != STUDENTS) {
            throw new IllegalArgumentException("Invalid URI for insert: " + uri);
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        long id = db.insert(StudentContract.TABLE, null, values);

        if (id > 0) {
            Uri newUri = ContentUris.withAppendedId(StudentContract.CONTENT_URI, id);
            getContext().getContentResolver().notifyChange(newUri, null);
            return newUri;
        }

        throw new RuntimeException("Insert failed: " + uri);
    }

    @Override
    public int update(Uri uri, ContentValues values, String selection,
                      String[] selectionArgs) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int count;

        switch (URI_MATCHER.match(uri)) {
            case STUDENTS:
                count = db.update(StudentContract.TABLE, values, selection, selectionArgs);
                break;
            case STUDENT_ID:
                long id = ContentUris.parseId(uri);
                count = db.update(StudentContract.TABLE, values,
                        BaseColumns._ID + "=?",
                        new String[]{String.valueOf(id)});
                break;
            default:
                throw new IllegalArgumentException("Invalid URI for update: " + uri);
        }

        if (count > 0) {
            getContext().getContentResolver().notifyChange(uri, null);
        }

        return count;
    }

    @Override
    public int delete(Uri uri, String selection, String[] selectionArgs) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int count;

        switch (URI_MATCHER.match(uri)) {
            case STUDENTS:
                count = db.delete(StudentContract.TABLE, selection, selectionArgs);
                break;
            case STUDENT_ID:
                long id = ContentUris.parseId(uri);
                count = db.delete(StudentContract.TABLE,
                        BaseColumns._ID + "=?",
                        new String[]{String.valueOf(id)});
                break;
            default:
                throw new IllegalArgumentException("Invalid URI for delete: " + uri);
        }

        if (count > 0) {
            getContext().getContentResolver().notifyChange(uri, null);
        }

        return count;
    }

    @Override
    public String getType(Uri uri) {
        switch (URI_MATCHER.match(uri)) {
            case STUDENTS:
                return "vnd.android.cursor.dir/vnd." + StudentContract.AUTHORITY + ".student";
            case STUDENT_ID:
                return "vnd.android.cursor.item/vnd." + StudentContract.AUTHORITY + ".student";
            default:
                throw new IllegalArgumentException("Unknown URI: " + uri);
        }
    }
}