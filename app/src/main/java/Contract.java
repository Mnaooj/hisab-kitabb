package com.hisabkitab.db;

import android.provider.BaseColumns;

/**
 * Database contract for Hisab-Kitab (tables and columns).
 */
public final class Contract {

    private Contract() {}

    public static class UserEntry implements BaseColumns {
        public static final String TABLE_NAME = "users";
        public static final String COLUMN_USERNAME = "username";
        public static final String COLUMN_PASSWORD_HASH = "password_hash";
        public static final String COLUMN_CREATED_AT = "created_at";
    }

    public static class CategoryEntry implements BaseColumns {
        public static final String TABLE_NAME = "categories";
        public static final String COLUMN_NAME = "name";
        public static final String COLUMN_ICON = "icon"; // optional icon name
    }

    public static class TransactionEntry implements BaseColumns {
        public static final String TABLE_NAME = "transactions";
        public static final String COLUMN_USER_ID = "user_id";
        public static final String COLUMN_TYPE = "type";       // "income" or "expense"
        public static final String COLUMN_AMOUNT = "amount";
        public static final String COLUMN_CATEGORY_ID = "category_id";
        public static final String COLUMN_NOTE = "note";
        public static final String COLUMN_DATE = "date";       // stored as ISO string or long
    }
}
