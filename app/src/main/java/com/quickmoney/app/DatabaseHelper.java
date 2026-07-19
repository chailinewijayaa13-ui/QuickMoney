package com.quickmoney.app;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "QuickMoney.db";
    private static final int DATABASE_VERSION = 3; // Bumping to v3 for full country list

    public static final String TABLE_TRANSACTIONS = "transactions";
    public static final String COLUMN_ID = "id";
    public static final String COLUMN_TYPE = "type";
    public static final String COLUMN_NOMINAL = "nominal";
    public static final String COLUMN_TOTAL = "total";
    public static final String COLUMN_TIME = "time";
    public static final String COLUMN_BRANCH = "branch";

    public static final String TABLE_KURS = "kurs";
    public static final String COLUMN_CURRENCY = "currency_name";
    public static final String COLUMN_RATE = "rate";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_TRANSACTIONS_TABLE = "CREATE TABLE " + TABLE_TRANSACTIONS + "("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_TYPE + " TEXT,"
                + COLUMN_NOMINAL + " TEXT,"
                + COLUMN_TOTAL + " TEXT,"
                + COLUMN_TIME + " TEXT,"
                + COLUMN_BRANCH + " TEXT" + ")";
        
        String CREATE_KURS_TABLE = "CREATE TABLE " + TABLE_KURS + "("
                + COLUMN_CURRENCY + " TEXT PRIMARY KEY,"
                + COLUMN_RATE + " TEXT" + ")";

        db.execSQL(CREATE_TRANSACTIONS_TABLE);
        db.execSQL(CREATE_KURS_TABLE);

        seedInitialKurs(db);
    }

    private void seedInitialKurs(SQLiteDatabase db) {
        String[][] initialData = {
            {"🇺🇸 USD", "16.200"}, {"🇪🇺 EUR", "17.800"}, {"🇬🇧 GBP", "20.100"},
            {"🇦🇺 AUD", "10.500"}, {"🇯🇵 JPY", "105"}, {"🇸🇬 SGD", "12.000"},
            {"🇨🇳 CNY", "2.250"}, {"🇲🇾 MYR", "3.450"}, {"🇨🇦 CAD", "11.800"},
            {"🇨🇭 CHF", "18.100"}, {"🇭🇰 HKD", "2.050"}, {"🇰🇷 KRW", "12"},
            {"🇹🇭 THB", "440"}, {"🇸🇦 SAR", "4.300"}
        };
        for (String[] data : initialData) {
            ContentValues values = new ContentValues();
            values.put(COLUMN_CURRENCY, data[0]);
            values.put(COLUMN_RATE, data[1]);
            db.insertWithOnConflict(TABLE_KURS, null, values, SQLiteDatabase.CONFLICT_REPLACE);
        }
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 3) {
            // Re-seed to ensure all countries are present in v3
            seedInitialKurs(db);
        }
    }

    public void addTransaction(String type, String nominal, String total, String branch) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_TYPE, type);
        values.put(COLUMN_NOMINAL, nominal);
        String cleanTotal = total.replace("Rp ", "").replace(".", "");
        values.put(COLUMN_TOTAL, cleanTotal);
        values.put(COLUMN_TIME, String.valueOf(System.currentTimeMillis()));
        values.put(COLUMN_BRANCH, branch);
        db.insert(TABLE_TRANSACTIONS, null, values);
        db.close();
    }

    public long getSumByType(String branch, String category) {
        SQLiteDatabase db = this.getReadableDatabase();
        long sum = 0;
        String query = "SELECT SUM(" + COLUMN_TOTAL + ") FROM " + TABLE_TRANSACTIONS 
                     + " WHERE " + COLUMN_BRANCH + " = ? AND " + COLUMN_TYPE + " LIKE ?";
        Cursor cursor = db.rawQuery(query, new String[]{branch, "%" + category + "%"});
        if (cursor.moveToFirst()) {
            sum = cursor.getLong(0);
        }
        cursor.close();
        return sum;
    }

    public List<TransactionModel> getLatestTransactions(String branch, int limit) {
        List<TransactionModel> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_TRANSACTIONS + " WHERE " + COLUMN_BRANCH + " = ? ORDER BY " + COLUMN_ID + " DESC LIMIT " + limit;
        Cursor cursor = db.rawQuery(query, new String[]{branch});
        if (cursor.moveToFirst()) {
            do {
                list.add(new TransactionModel(
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TYPE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOMINAL)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TOTAL)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TIME))
                ));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public List<TransactionModel> getAllTransactionsByBranch(String branch) {
        List<TransactionModel> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_TRANSACTIONS + " WHERE " + COLUMN_BRANCH + " = ? ORDER BY " + COLUMN_ID + " DESC";
        Cursor cursor = db.rawQuery(query, new String[]{branch});
        if (cursor.moveToFirst()) {
            do {
                list.add(new TransactionModel(
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TYPE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOMINAL)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TOTAL)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TIME))
                ));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public List<TransactionModel> getAllTransactions() {
        List<TransactionModel> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_TRANSACTIONS + " ORDER BY " + COLUMN_ID + " DESC", null);
        if (cursor.moveToFirst()) {
            do {
                list.add(new TransactionModel(
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TYPE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOMINAL)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TOTAL)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TIME))
                ));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public void updateOrInsertKurs(String name, String rate) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_CURRENCY, name);
        values.put(COLUMN_RATE, rate);
        db.insertWithOnConflict(TABLE_KURS, null, values, SQLiteDatabase.CONFLICT_REPLACE);
        db.close();
    }

    public List<KursModel> getAllKurs() {
        List<KursModel> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_KURS, null);
        if (cursor.moveToFirst()) {
            do {
                list.add(new KursModel(
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CURRENCY)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_RATE))
                ));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }
}