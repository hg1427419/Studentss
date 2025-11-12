package com.example.students.data;

import android.net.Uri;
import android.provider.BaseColumns;

public final class StudentContract {
    private StudentContract() {}

    public static final String AUTHORITY = "com.example.students.provider";
    public static final String SCHEME = "content";
    public static final String TABLE = "students";

    public static final Uri CONTENT_URI = Uri.parse(SCHEME + "://" + AUTHORITY + "/" + TABLE);

    public static final class Columns implements BaseColumns {
        public static final String NAME = "name";
        public static final String EMAIL = "email";
        public static final String YEAR = "year";
    }
}