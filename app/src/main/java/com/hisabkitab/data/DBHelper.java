package com.hisabkitab.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DBHelper extends SQLiteOpenHelper {
    private static final String DB_NAME = "hisabkitab.db";
    private static final int DB_VERSION = 1;

    public DBHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE transactions (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "amount REAL NOT NULL," +
                "type TEXT NOT NULL," +
                "category TEXT NOT NULL," +
                "note TEXT," +
                "method TEXT," +
                "timestamp INTEGER NOT NULL" +
                ")");
        db.execSQL("CREATE TABLE user_auth (" +
                "id INTEGER PRIMARY KEY," +
                "password_hash TEXT NOT NULL," +
                "salt TEXT NOT NULL" +
                ")");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS transactions");
        db.execSQL("DROP TABLE IF EXISTS user_auth");
        onCreate(db);
    }

    public long insertTransaction(Transaction t) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("amount", t.amount);
        cv.put("type", t.type);
        cv.put("category", t.category);
        cv.put("note", t.note);
        cv.put("method", t.method);
        cv.put("timestamp", t.timestamp);
        return db.insert("transactions", null, cv);
    }

    public int updateTransaction(Transaction t) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("amount", t.amount);
        cv.put("type", t.type);
        cv.put("category", t.category);
        cv.put("note", t.note);
        cv.put("method", t.method);
        cv.put("timestamp", t.timestamp);
        return db.update("transactions", cv, "id=?", new String[]{String.valueOf(t.id)});
    }

    public int deleteTransaction(long id) {
        SQLiteDatabase db = getWritableDatabase();
        return db.delete("transactions", "id=?", new String[]{String.valueOf(id)});
    }

    public List<Transaction> getAllTransactionsDesc() {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT id, amount, type, category, note, method, timestamp FROM transactions ORDER BY timestamp DESC", null);
        List<Transaction> list = new ArrayList<>();
        try {
            while (c.moveToNext()) {
                list.add(new Transaction(
                        c.getLong(0),
                        c.getDouble(1),
                        c.getString(2),
                        c.getString(3),
                        c.getString(4),
                        c.getString(5),
                        c.getLong(6)
                ));
            }
        } finally {
            c.close();
        }
        return list;
    }

    public double[] computeTotals() {
        SQLiteDatabase db = getReadableDatabase();
        Cursor inc = db.rawQuery("SELECT IFNULL(SUM(amount),0) FROM transactions WHERE type='INCOME'", null);
        Cursor exp = db.rawQuery("SELECT IFNULL(SUM(amount),0) FROM transactions WHERE type='EXPENSE'", null);
        double income = 0;
        double expense = 0;
        try {
            if (inc.moveToFirst()) income = inc.getDouble(0);
        } finally {
            inc.close();
        }
        try {
            if (exp.moveToFirst()) expense = exp.getDouble(0);
        } finally {
            exp.close();
        }
        return new double[]{income, expense, income - expense};
    }

    public Map<String, Double> categorySumsForExpenses() {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT category, IFNULL(SUM(amount),0) FROM transactions WHERE type='EXPENSE' GROUP BY category", null);
        Map<String, Double> map = new HashMap<>();
        try {
            while (c.moveToNext()) {
                map.put(c.getString(0), c.getDouble(1));
            }
        } finally {
            c.close();
        }
        return map;
    }

    public void savePasscode(String hash, String salt) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("id", 1);
        cv.put("password_hash", hash);
        cv.put("salt", salt);
        db.insertWithOnConflict("user_auth", null, cv, SQLiteDatabase.CONFLICT_REPLACE);
    }

    public String[] getPasscode() {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT password_hash, salt FROM user_auth WHERE id=1", null);
        try {
            if (c.moveToFirst()) return new String[]{c.getString(0), c.getString(1)};
        } finally {
            c.close();
        }
        return null;
    }
}
