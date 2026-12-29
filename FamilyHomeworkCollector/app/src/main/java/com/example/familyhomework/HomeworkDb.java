package com.example.familyhomework;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.List;

public class HomeworkDb extends SQLiteOpenHelper {
    private static final String DB_NAME = "homework_collector.db";
    public HomeworkDb(Context context) { super(context, DB_NAME, null, 1); }

    @Override public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE notices (id INTEGER PRIMARY KEY AUTOINCREMENT, dedupe TEXT UNIQUE, time TEXT, title TEXT, body TEXT)");
    }
    @Override public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {}

    public synchronized boolean add(String dedupe, String time, String title, String body) {
        ContentValues v = new ContentValues();
        v.put("dedupe", dedupe); v.put("time", time); v.put("title", title); v.put("body", body);
        return getWritableDatabase().insertWithOnConflict("notices", null, v, SQLiteDatabase.CONFLICT_IGNORE) != -1;
    }

    public synchronized List<String[]> recent(int limit) {
        List<String[]> rows = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery(
            "SELECT time,title,body FROM notices ORDER BY id DESC LIMIT ?", new String[]{String.valueOf(limit)});
        try {
            while (c.moveToNext()) rows.add(new String[]{c.getString(0), c.getString(1), c.getString(2)});
        } finally { c.close(); }
        return rows;
    }

    public synchronized int count() {
        Cursor c = getReadableDatabase().rawQuery("SELECT COUNT(*) FROM notices", null);
        try { return c.moveToFirst() ? c.getInt(0) : 0; } finally { c.close(); }
    }

    public synchronized void clearAll() { getWritableDatabase().delete("notices", null, null); }
}
