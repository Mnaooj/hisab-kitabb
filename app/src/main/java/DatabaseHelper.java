package com.hisabkitab.db;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.hisabkitab.db.Contract.CategoryEntry;
import com.hisabkitab.db.Contract.TransactionEntry;
import com.hisabkitab.db.Contract.UserEntry;

/**
 * SQLite helper for Hisab-Kitab. Creates and upgrades DB for users, categories, and transactions.
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "hisab_kitab.db";
    private static final int DATABASE_VERSION = 1;

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createUsers = "CREATE TABLE " + UserEntry.TABLE_NAME + " ("
                + UserEntry._ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + UserEntry.COLUMN_USERNAME + " TEXT UNIQUE NOT NULL, "
                + UserEntry.COLUMN_PASSWORD_HASH + " TEXT NOT NULL, "
                + UserEntry.COLUMN_CREATED_AT + " INTEGER NOT NULL);";
        db.execSQL(createUsers);

        String createCategories = "CREATE TABLE " + CategoryEntry.TABLE_NAME + " ("
                + CategoryEntry._ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + CategoryEntry.COLUMN_NAME + " TEXT NOT NULL, "
                + CategoryEntry.COLUMN_ICON + " TEXT);";
        db.execSQL(createCategories);

        String createTransactions = "CREATE TABLE " + TransactionEntry.TABLE_NAME + " ("
                + TransactionEntry._ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + TransactionEntry.COLUMN_USER_ID + " INTEGER NOT NULL, "
                + TransactionEntry.COLUMN_TYPE + " TEXT NOT NULL, "
                + TransactionEntry.COLUMN_AMOUNT + " REAL NOT NULL, "
                + TransactionEntry.COLUMN_CATEGORY_ID + " INTEGER NOT NULL, "
                + TransactionEntry.COLUMN_NOTE + " TEXT, "
                + TransactionEntry.COLUMN_DATE + " INTEGER NOT NULL, "
                + "FOREIGN KEY (" + TransactionEntry.COLUMN_USER_ID + ") REFERENCES "
                + UserEntry.TABLE_NAME + "(" + UserEntry._ID + "), "
                + "FOREIGN KEY (" + TransactionEntry.COLUMN_CATEGORY_ID + ") REFERENCES "
                + CategoryEntry.TABLE_NAME + "(" + CategoryEntry._ID + "));";
        db.execSQL(createTransactions);

        // Seed default categories: food, transport, bills, shopping, others
        String[] categories = {"Food", "Transport", "Bills", "Shopping", "Others"};
        for (String name : categories) {
            db.execSQL("INSERT INTO " + CategoryEntry.TABLE_NAME + " ("
                    + CategoryEntry.COLUMN_NAME + ") VALUES (?);", new String[]{name});
        }
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TransactionEntry.TABLE_NAME);
        db.execSQL("DROP TABLE IF EXISTS " + CategoryEntry.TABLE_NAME);
        db.execSQL("DROP TABLE IF EXISTS " + UserEntry.TABLE_NAME);
        onCreate(db);
    }
}
