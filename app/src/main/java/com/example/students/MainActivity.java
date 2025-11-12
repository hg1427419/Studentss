package com.example.students;

import android.content.ContentUris;
import android.content.ContentValues;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.example.students.data.StudentContract;

public class MainActivity extends AppCompatActivity {
    private EditText etId, etName, etEmail, etYear;
    private TextView tvData;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etId = findViewById(R.id.etId);
        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etYear = findViewById(R.id.etYear);
        tvData = findViewById(R.id.tvData);

        Button btnInsert = findViewById(R.id.btnInsert);
        Button btnUpdate = findViewById(R.id.btnUpdate);
        Button btnDelete = findViewById(R.id.btnDelete);
        Button btnDeleteAll = findViewById(R.id.btnDeleteAll);
        Button btnLoad = findViewById(R.id.btnLoad);

        // Example quick insert on startup
        long idSiti = insertStudent("Siti", "siti@poliku.edu", 3);
        updateStudent(idSiti, "Siti A.", "siti@poliku.edu", 4);

        // tvData initial load
        tvData.setText(queryAll());

        btnInsert.setOnClickListener(v -> {
            if (TextUtils.isEmpty(etName.getText()) ||
                    TextUtils.isEmpty(etEmail.getText()) ||
                    TextUtils.isEmpty(etYear.getText())) return;

            ContentValues values = new ContentValues();
            values.put(StudentContract.Columns.NAME, etName.getText().toString().trim());
            values.put(StudentContract.Columns.EMAIL, etEmail.getText().toString().trim());
            values.put(StudentContract.Columns.YEAR, Integer.parseInt(etYear.getText().toString().trim()));

            getContentResolver().insert(StudentContract.CONTENT_URI, values);
            tvData.setText(queryAll());
        });

        btnUpdate.setOnClickListener(v -> {
            if (TextUtils.isEmpty(etId.getText())) return;

            ContentValues values = new ContentValues();
            if (!TextUtils.isEmpty(etName.getText()))
                values.put(StudentContract.Columns.NAME, etName.getText().toString().trim());
            if (!TextUtils.isEmpty(etEmail.getText()))
                values.put(StudentContract.Columns.EMAIL, etEmail.getText().toString().trim());
            if (!TextUtils.isEmpty(etYear.getText()))
                values.put(StudentContract.Columns.YEAR, Integer.parseInt(etYear.getText().toString().trim()));

            Uri itemUri = ContentUris.withAppendedId(StudentContract.CONTENT_URI,
                    Long.parseLong(etId.getText().toString().trim()));
            getContentResolver().update(itemUri, values, null, null);
            tvData.setText(queryAll());
        });

        btnDelete.setOnClickListener(v -> {
            if (TextUtils.isEmpty(etId.getText())) return;

            Uri itemUri = ContentUris.withAppendedId(StudentContract.CONTENT_URI,
                    Long.parseLong(etId.getText().toString().trim()));
            getContentResolver().delete(itemUri, null, null);
            tvData.setText(queryAll());
        });

        btnDeleteAll.setOnClickListener(v -> {
            getContentResolver().delete(StudentContract.CONTENT_URI, null, null);
            tvData.setText(queryAll());
        });

        btnLoad.setOnClickListener(v -> tvData.setText(queryAll()));
    }

    private long insertStudent(String name, String email, int year) {
        ContentValues v = new ContentValues();
        v.put(StudentContract.Columns.NAME, name);
        v.put(StudentContract.Columns.EMAIL, email);
        v.put(StudentContract.Columns.YEAR, year);
        Uri uri = getContentResolver().insert(StudentContract.CONTENT_URI, v);
        return ContentUris.parseId(uri);
    }

    private int updateStudent(long id, String name, String email, int year) {
        ContentValues v = new ContentValues();
        v.put(StudentContract.Columns.NAME, name);
        v.put(StudentContract.Columns.EMAIL, email);
        v.put(StudentContract.Columns.YEAR, year);
        Uri itemUri = ContentUris.withAppendedId(StudentContract.CONTENT_URI, id);
        return getContentResolver().update(itemUri, v, null, null);
    }

    private String queryAll() {
        Cursor c = getContentResolver().query(
                StudentContract.CONTENT_URI,
                new String[]{
                        StudentContract.Columns._ID,
                        StudentContract.Columns.NAME,
                        StudentContract.Columns.EMAIL,
                        StudentContract.Columns.YEAR
                },
                null, null,
                StudentContract.Columns.NAME + " ASC"
        );

        StringBuilder sb = new StringBuilder("ID | Name | Email | Year\n");
        if (c != null) {
            int id = c.getColumnIndexOrThrow(StudentContract.Columns._ID);
            int nm = c.getColumnIndexOrThrow(StudentContract.Columns.NAME);
            int em = c.getColumnIndexOrThrow(StudentContract.Columns.EMAIL);
            int yr = c.getColumnIndexOrThrow(StudentContract.Columns.YEAR);

            while (c.moveToNext()) {
                sb.append(c.getLong(id)).append(" | ")
                        .append(c.getString(nm)).append(" | ")
                        .append(c.getString(em)).append(" | ")
                        .append(c.getInt(yr)).append("\n");
            }
            c.close();
        }
        return sb.toString();
    }
}