package com.example.pr17_sommer_23101;

import android.app.Activity;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

public class MainActivity extends Activity implements View.OnClickListener {

    final String LOG_TAG = "myLogs";

    Button btnAdd, btnRead, btnClear;
    EditText etName, etEmail, etAge, etRating;
    TextView tvResult;

    DBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        btnAdd = findViewById(R.id.btn_add);
        btnAdd.setOnClickListener(this);

        btnRead = findViewById(R.id.btn_read);
        btnRead.setOnClickListener(this);

        btnClear = findViewById(R.id.btn_clear);
        btnClear.setOnClickListener(this);

        etName = findViewById(R.id.ET_Name);
        etEmail = findViewById(R.id.ET_Email);
        etAge = findViewById(R.id.ET_Age);
        etRating = findViewById(R.id.ET_Rating);
        tvResult = findViewById(R.id.TV_result);

        dbHelper = new DBHelper(this);
    }

    @Override
    public void onClick(View v) {
        ContentValues cv = new ContentValues();

        String name = etName.getText().toString();
        String email = etEmail.getText().toString();
        String ageStr = etAge.getText().toString();
        String ratingStr = etRating.getText().toString();

        SQLiteDatabase db = dbHelper.getWritableDatabase();

        int id = v.getId();
        if (id == R.id.btn_add) {
            Log.d(LOG_TAG, "--- Insert in mytable: ---");
            cv.put("name", name);
            cv.put("email", email);
            cv.put("age", ageStr.isEmpty() ? 0 : Integer.parseInt(ageStr));
            cv.put("rating", ratingStr.isEmpty() ? 0 : Integer.parseInt(ratingStr));

            long rowID = db.insert("mytable", null, cv);
            Log.d(LOG_TAG, "row inserted, ID = " + rowID);
            tvResult.setText("Добавлено, ID = " + rowID);

        } else if (id == R.id.btn_read) {
            Log.d(LOG_TAG, "--- Rows in mytable: ---");
            Cursor c = db.query("mytable", null, null, null, null, null, null);

            if (c.moveToFirst()) {
                int idColIndex = c.getColumnIndex("id");
                int nameColIndex = c.getColumnIndex("name");
                int emailColIndex = c.getColumnIndex("email");
                int ageColIndex = c.getColumnIndex("age");
                int RatingColIndex = c.getColumnIndex("rating");

                StringBuilder result = new StringBuilder();
                do {
                    String row = "ID = " + c.getInt(idColIndex) +
                            ", name = " + c.getString(nameColIndex) +
                            ", email = " + c.getString(emailColIndex) +
                            ", age = " + c.getInt(ageColIndex) +
                            ", rating = " + c.getInt(RatingColIndex);
                    Log.d(LOG_TAG, row);
                    result.append(row).append("\n");
                } while (c.moveToNext());
                tvResult.setText(result.toString());
            } else {
                Log.d(LOG_TAG, "0 rows");
                tvResult.setText("Таблица пуста");
            }
            c.close();

        } else if (id == R.id.btn_clear) {
            Log.d(LOG_TAG, "--- Clear mytable: ---");
            int clearCount = db.delete("mytable", null, null);
            Log.d(LOG_TAG, "deleted rows count = " + clearCount);
            tvResult.setText("Удалено записей: " + clearCount);
        }

        dbHelper.close();
    }

    class DBHelper extends SQLiteOpenHelper {

        public DBHelper(Context context) {
            super(context, "myDB", null, 1);
        }

        @Override
        public void onCreate(SQLiteDatabase db) {
            Log.d(LOG_TAG, "--- onCreate database ---");
            db.execSQL("create table mytable ("
                    + "id integer primary key autoincrement,"
                    + "name text,"
                    + "email text,"
                    + "age integer,"
                    + "rating integer" + ");");
        }

        @Override
        public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        }
    }
}