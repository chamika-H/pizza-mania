package com.example.pizzamania;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    public static final String DB_NAME = "UserDB.db";
    private static final int DB_VERSION = 4; // bumped to 4

    // ---- Users ----
    public static final String TABLE_USERS = "users";
    public static final String COL_1 = "ID";
    public static final String COL_2 = "USERNAME";
    public static final String COL_3 = "PASSWORD";

    // ---- Orders ----
    public static final String TABLE_ORDERS = "orders";
    public static final String ORDER_ID = "order_id";
    public static final String ORDER_BRANCH = "branch";
    public static final String ORDER_TOTAL = "total";
    public static final String ORDER_TIME = "time";
    public static final String ORDER_STATUS = "status"; // PLACED, BAKING, DISPATCHED, DELIVERED
    public static final String ORDER_USER_ID = "user_id"; // FK -> users.ID

    // ---- Order Items ----
    public static final String TABLE_ITEMS = "order_items";
    public static final String ITEM_ID = "item_id";
    public static final String ITEM_NAME = "name";
    public static final String ITEM_DESC = "description";
    public static final String ITEM_QTY = "quantity";
    public static final String ITEM_PRICE = "price";
    public static final String ITEM_IMAGE = "image_res";
    public static final String ITEM_ORDER_ID = "order_id"; // FK -> orders.order_id

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Users table
        db.execSQL("CREATE TABLE " + TABLE_USERS + " (" +
                COL_1 + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_2 + " TEXT, " +
                COL_3 + " TEXT)");

        // Orders table with user_id
        db.execSQL("CREATE TABLE " + TABLE_ORDERS + " (" +
                ORDER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                ORDER_BRANCH + " TEXT, " +
                ORDER_TOTAL + " REAL, " +
                ORDER_TIME + " TEXT, " +
                ORDER_STATUS + " TEXT DEFAULT 'PLACED', " +
                ORDER_USER_ID + " INTEGER, " +
                "FOREIGN KEY(" + ORDER_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + COL_1 + "))");

        // Order items
        db.execSQL("CREATE TABLE " + TABLE_ITEMS + " (" +
                ITEM_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                ITEM_NAME + " TEXT, " +
                ITEM_DESC + " TEXT, " +
                ITEM_QTY + " INTEGER, " +
                ITEM_PRICE + " REAL, " +
                ITEM_IMAGE + " INTEGER, " +
                ITEM_ORDER_ID + " INTEGER, " +
                "FOREIGN KEY(" + ITEM_ORDER_ID + ") REFERENCES " + TABLE_ORDERS + "(" + ORDER_ID + "))");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldV, int newV) {
        if (oldV < 2) {
            // Create orders + items if upgrading from users-only DB
            db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_ORDERS + " (" +
                    ORDER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    ORDER_BRANCH + " TEXT, " +
                    ORDER_TOTAL + " REAL, " +
                    ORDER_TIME + " TEXT)");
            db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_ITEMS + " (" +
                    ITEM_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    ITEM_NAME + " TEXT, " +
                    ITEM_DESC + " TEXT, " +
                    ITEM_QTY + " INTEGER, " +
                    ITEM_PRICE + " REAL, " +
                    ITEM_IMAGE + " INTEGER, " +
                    ITEM_ORDER_ID + " INTEGER, " +
                    "FOREIGN KEY(" + ITEM_ORDER_ID + ") REFERENCES " + TABLE_ORDERS + "(" + ORDER_ID + "))");
        }
        if (oldV < 3) {
            // Add status column if missing
            try {
                db.execSQL("ALTER TABLE " + TABLE_ORDERS + " ADD COLUMN " + ORDER_STATUS + " TEXT DEFAULT 'PLACED'");
            } catch (Exception ignored) {}
        }
        if (oldV < 4) {
            // Add user_id column
            try {
                db.execSQL("ALTER TABLE " + TABLE_ORDERS + " ADD COLUMN " + ORDER_USER_ID + " INTEGER");
            } catch (Exception ignored) {}
        }
    }

    // ---------- User functions ----------
    public boolean insertData(String username, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_2, username);
        cv.put(COL_3, password);
        long result = db.insert(TABLE_USERS, null, cv);
        return result != -1;
    }

    public boolean checkUser(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM " + TABLE_USERS + " WHERE USERNAME=? AND PASSWORD=?",
                new String[]{username, password});
        boolean exists = c.getCount() > 0;
        c.close();
        return exists;
    }

    // ---------- NEW getUserId method ----------
    public long getUserId(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT " + COL_1 + " FROM " + TABLE_USERS +
                        " WHERE " + COL_2 + "=? AND " + COL_3 + "=?",
                new String[]{username, password});
        long userId = -1;
        if (c.moveToFirst()) {
            userId = c.getLong(c.getColumnIndexOrThrow(COL_1));
        }
        c.close();
        return userId;
    }

    // ---------- Orders API ----------
    public long insertOrder(long userId, String branch, double total, String time) {
        return insertOrderWithStatus(userId, branch, total, time, "PLACED");
    }

    public long insertOrderWithStatus(long userId, String branch, double total, String time, String status) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(ORDER_BRANCH, branch);
        cv.put(ORDER_TOTAL, total);
        cv.put(ORDER_TIME, time);
        cv.put(ORDER_STATUS, status);
        cv.put(ORDER_USER_ID, userId);
        return db.insert(TABLE_ORDERS, null, cv);
    }

    public void insertOrderItem(long orderId, String name, String desc, int qty, double price, int imageRes) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(ITEM_NAME, name);
        cv.put(ITEM_DESC, desc);
        cv.put(ITEM_QTY, qty);
        cv.put(ITEM_PRICE, price);
        cv.put(ITEM_IMAGE, imageRes);
        cv.put(ITEM_ORDER_ID, orderId);
        db.insert(TABLE_ITEMS, null, cv);
    }

    public Cursor getOrders() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_ORDERS + " ORDER BY " + ORDER_ID + " DESC", null);
    }

    public Cursor getOrdersByUser(long userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_ORDERS +
                        " WHERE " + ORDER_USER_ID + "=? ORDER BY " + ORDER_ID + " DESC",
                new String[]{String.valueOf(userId)});
    }

    public Cursor getOrder(long orderId) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_ORDERS + " WHERE " + ORDER_ID + "=?",
                new String[]{String.valueOf(orderId)});
    }

    public Cursor getOrderItems(long orderId) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_ITEMS + " WHERE " + ITEM_ORDER_ID + "=?",
                new String[]{String.valueOf(orderId)});
    }

    public boolean updateOrderStatus(long orderId, String status) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(ORDER_STATUS, status);
        int rows = db.update(TABLE_ORDERS, cv, ORDER_ID + "=?",
                new String[]{String.valueOf(orderId)});
        return rows > 0;
    }
}
