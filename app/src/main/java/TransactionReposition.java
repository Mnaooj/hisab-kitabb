package com.hisabkitab.transaction;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.hisabkitab.db.Contract.CategoryEntry;
import com.hisabkitab.db.Contract.TransactionEntry;
import com.hisabkitab.db.DatabaseHelper;
import com.hisabkitab.model.Category;
import com.hisabkitab.model.Transaction;

import java.util.ArrayList;
import java.util.List;

/**
 * CRUD for transactions and categories. All data is stored locally (offline).
 */
public class TransactionRepository {

    private final DatabaseHelper dbHelper;

    public TransactionRepository(DatabaseHelper dbHelper) {
        this.dbHelper = dbHelper;
    }

    public long insertTransaction(long userId, String type, double amount, long categoryId, String note, long date) {
        ContentValues cv = new ContentValues();
        cv.put(TransactionEntry.COLUMN_USER_ID, userId);
        cv.put(TransactionEntry.COLUMN_TYPE, type);
        cv.put(TransactionEntry.COLUMN_AMOUNT, amount);
        cv.put(TransactionEntry.COLUMN_CATEGORY_ID, categoryId);
        cv.put(TransactionEntry.COLUMN_NOTE, note != null ? note : "");
        cv.put(TransactionEntry.COLUMN_DATE, date);
        return dbHelper.getWritableDatabase().insert(TransactionEntry.TABLE_NAME, null, cv);
    }

    public int updateTransaction(long id, String type, double amount, long categoryId, String note, long date) {
        ContentValues cv = new ContentValues();
        cv.put(TransactionEntry.COLUMN_TYPE, type);
        cv.put(TransactionEntry.COLUMN_AMOUNT, amount);
        cv.put(TransactionEntry.COLUMN_CATEGORY_ID, categoryId);
        cv.put(TransactionEntry.COLUMN_NOTE, note != null ? note : "");
        cv.put(TransactionEntry.COLUMN_DATE, date);
        return dbHelper.getWritableDatabase().update(
                TransactionEntry.TABLE_NAME, cv, TransactionEntry._ID + "=?", new String[]{String.valueOf(id)});
    }

    public int deleteTransaction(long id) {
        return dbHelper.getWritableDatabase().delete(
                TransactionEntry.TABLE_NAME, TransactionEntry._ID + "=?", new String[]{String.valueOf(id)});
    }

    public List<Transaction> getTransactionsForUser(long userId, int limit = 200) {
        String sql = "SELECT t." + TransactionEntry._ID + ", t." + TransactionEntry.COLUMN_USER_ID
                + ", t." + TransactionEntry.COLUMN_TYPE + ", t." + TransactionEntry.COLUMN_AMOUNT
                + ", t." + TransactionEntry.COLUMN_CATEGORY_ID + ", t." + TransactionEntry.COLUMN_NOTE
                + ", t." + TransactionEntry.COLUMN_DATE + ", c." + CategoryEntry.COLUMN_NAME + " AS cat_name"
                + " FROM " + TransactionEntry.TABLE_NAME + " t"
                + " LEFT JOIN " + CategoryEntry.TABLE_NAME + " c ON t." + TransactionEntry.COLUMN_CATEGORY_ID + "= c." + CategoryEntry._ID
                + " WHERE t." + TransactionEntry.COLUMN_USER_ID + "=?"
                + " ORDER BY t." + TransactionEntry.COLUMN_DATE + " DESC LIMIT ?";
        Cursor c = dbHelper.getReadableDatabase().rawQuery(sql, new String[]{String.valueOf(userId), String.valueOf(limit)});
        List<Transaction> list = new ArrayList<>();
        while (c.moveToNext()) {
            Transaction t = new Transaction(
                    c.getLong(c.getColumnIndexOrThrow(TransactionEntry._ID)),
                    c.getLong(c.getColumnIndexOrThrow(TransactionEntry.COLUMN_USER_ID)),
                    c.getString(c.getColumnIndexOrThrow(TransactionEntry.COLUMN_TYPE)),
                    c.getDouble(c.getColumnIndexOrThrow(TransactionEntry.COLUMN_AMOUNT)),
                    c.getLong(c.getColumnIndexOrThrow(TransactionEntry.COLUMN_CATEGORY_ID)),
                    c.getString(c.getColumnIndexOrThrow(TransactionEntry.COLUMN_NOTE)),
                    c.getLong(c.getColumnIndexOrThrow(TransactionEntry.COLUMN_DATE))
            );
            t.setCategoryName(c.getString(c.getColumnIndexOrThrow("cat_name")));
            list.add(t);
        }
        c.close();
        return list;
    }

    public Transaction getTransactionById(long id) {
        Cursor c = dbHelper.getReadableDatabase().query(
                TransactionEntry.TABLE_NAME,
                null, TransactionEntry._ID + "=?", new String[]{String.valueOf(id)}, null, null, null);
        if (!c.moveToFirst()) { c.close(); return null; }
        Transaction t = fromCursor(c);
        c.close();
        return t;
    }

    private static Transaction fromCursor(Cursor c) {
        return new Transaction(
                c.getLong(c.getColumnIndexOrThrow(TransactionEntry._ID)),
                c.getLong(c.getColumnIndexOrThrow(TransactionEntry.COLUMN_USER_ID)),
                c.getString(c.getColumnIndexOrThrow(TransactionEntry.COLUMN_TYPE)),
                c.getDouble(c.getColumnIndexOrThrow(TransactionEntry.COLUMN_AMOUNT)),
                c.getLong(c.getColumnIndexOrThrow(TransactionEntry.COLUMN_CATEGORY_ID)),
                c.getString(c.getColumnIndexOrThrow(TransactionEntry.COLUMN_NOTE)),
                c.getLong(c.getColumnIndexOrThrow(TransactionEntry.COLUMN_DATE))
        );
    }

    public List<Category> getAllCategories() {
        Cursor c = dbHelper.getReadableDatabase().query(
                CategoryEntry.TABLE_NAME,
                new String[]{CategoryEntry._ID, CategoryEntry.COLUMN_NAME, CategoryEntry.COLUMN_ICON},
                null, null, null, null, CategoryEntry.COLUMN_NAME);
        List<Category> list = new ArrayList<>();
        while (c.moveToNext()) {
            list.add(new Category(
                    c.getLong(c.getColumnIndexOrThrow(CategoryEntry._ID)),
                    c.getString(c.getColumnIndexOrThrow(CategoryEntry.COLUMN_NAME)),
                    c.isNull(c.getColumnIndexOrThrow(CategoryEntry.COLUMN_ICON)) ? null : c.getString(c.getColumnIndexOrThrow(CategoryEntry.COLUMN_ICON))
            ));
        }
        c.close();
        return list;
    }
}
