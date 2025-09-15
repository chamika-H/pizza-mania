package com.example.pizzamania;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    // ---------- DB INFO ----------
    public static final String DB_NAME = "PizzaMania.db";
    private static final int DB_VERSION = 7; // bumped version since we added pizzas + admin

    // ---------- Users ----------
    public static final String TABLE_USERS = "users";
    public static final String COL_1 = "ID";
    public static final String COL_2 = "USERNAME";
    public static final String COL_3 = "PASSWORD";

    //---------OrderStatus-----------

    public static final String STATUS_PLACED = "PLACED";
    public static final String STATUS_BAKING = "BAKING";
    public static final String STATUS_DISPATCHED = "DISPATCHED";
    public static final String STATUS_DELIVERED = "DELIVERED";


    // ---------- Orders ----------
    public static final String TABLE_ORDERS = "orders";
    public static final String ORDER_ID = "order_id";
    public static final String ORDER_BRANCH = "branch";
    public static final String ORDER_TOTAL = "total";
    public static final String ORDER_TIME = "time";
    public static final String ORDER_STATUS = "status"; // PLACED, BAKING, DISPATCHED, DELIVERED
    public static final String ORDER_USER_ID = "user_id"; // FK -> users.ID

    // ---------- Order Items ----------
    public static final String TABLE_ITEMS = "order_items";
    public static final String ITEM_ID = "item_id";
    public static final String ITEM_NAME = "name";
    public static final String ITEM_DESC = "description";
    public static final String ITEM_QTY = "quantity";
    public static final String ITEM_PRICE = "price";
    public static final String ITEM_IMAGE = "image_res";
    public static final String ITEM_ORDER_ID = "order_id"; // FK -> orders.order_id

    // ---------- Pizzas ----------
    public static final String TABLE_PIZZA = "pizzas";
    public static final String COL_ID = "id";
    public static final String COL_NAME = "name";
    public static final String COL_PRICE = "price";
    public static final String COL_DESC = "description";
    public static final String COL_IMAGE = "image"; // BLOB

    // ---------- Admin ----------
    public static final String TABLE_ADMIN = "admin";
    public static final String ADMIN_ID = "id";
    public static final String ADMIN_USERNAME = "username";
    public static final String ADMIN_PASSWORD = "password";
    public static final String ADMIN_BRANCH = "branch";

    // ---------- Branches ----------
    public static final String TABLE_BRANCH = "branch";
    public static final String BRANCH_ID = "id";
    public static final String BRANCH_NAME = "name";
    public static final String BRANCH_LOCATION = "location";
    public static final String BRANCH_PHONE = "phone";
    public static final String BRANCH_MANAGER = "manager";


    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Users
        db.execSQL("CREATE TABLE " + TABLE_USERS + " (" +
                COL_1 + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "EMAIL TEXT, " +
                COL_2 + " TEXT, " +
                COL_3 + " TEXT, " +
                "ADDRESS TEXT, " +
                "PHONE TEXT, " +
                "PROFILE_PIC TEXT)");

        // Orders
        db.execSQL("CREATE TABLE " + TABLE_ORDERS + " (" +
                ORDER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                ORDER_BRANCH + " TEXT, " +
                ORDER_TOTAL + " REAL, " +
                ORDER_TIME + " TEXT, " +
                ORDER_STATUS + " TEXT DEFAULT 'PLACED', " +
                ORDER_USER_ID + " INTEGER, " +
                "FOREIGN KEY(" + ORDER_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + COL_1 + "))");

        // Order Items
        db.execSQL("CREATE TABLE " + TABLE_ITEMS + " (" +
                ITEM_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                ITEM_NAME + " TEXT, " +
                ITEM_DESC + " TEXT, " +
                ITEM_QTY + " INTEGER, " +
                ITEM_PRICE + " REAL, " +
                ITEM_IMAGE + " INTEGER, " +
                ITEM_ORDER_ID + " INTEGER, " +
                "FOREIGN KEY(" + ITEM_ORDER_ID + ") REFERENCES " + TABLE_ORDERS + "(" + ORDER_ID + "))");

        // Pizzas
        db.execSQL("CREATE TABLE " + TABLE_PIZZA + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_NAME + " TEXT, " +
                COL_PRICE + " REAL, " +
                COL_DESC + " TEXT, " +
                COL_IMAGE + " BLOB)");

        // Branches
        db.execSQL("CREATE TABLE " + TABLE_BRANCH + " (" +
                BRANCH_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                BRANCH_NAME + " TEXT NOT NULL, " +
                BRANCH_LOCATION + " TEXT NOT NULL, " +
                BRANCH_PHONE + " TEXT NOT NULL, " +
                BRANCH_MANAGER + " TEXT NOT NULL)");

        // Admin
        db.execSQL("CREATE TABLE " + TABLE_ADMIN + " (" +
                ADMIN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                ADMIN_USERNAME + " TEXT NOT NULL," +
                ADMIN_PASSWORD + " TEXT NOT NULL," +
                ADMIN_BRANCH + " TEXT NOT NULL)");

        // Insert default admins
        db.execSQL("INSERT INTO " + TABLE_ADMIN + " (" + ADMIN_USERNAME + "," + ADMIN_PASSWORD + "," + ADMIN_BRANCH + ") " +
                "VALUES ('colomboAdmin','col123','Colombo')");
        db.execSQL("INSERT INTO " + TABLE_ADMIN + " (" + ADMIN_USERNAME + "," + ADMIN_PASSWORD + "," + ADMIN_BRANCH + ") " +
                "VALUES ('galleAdmin','galle123','Galle')");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldV, int newV) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ORDERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ITEMS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PIZZA);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ADMIN);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BRANCH);

        onCreate(db);
    }

    // -------------------- User Methods --------------------
    public boolean insertData(String email, String username, String password, String address, String phone) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("EMAIL", email);
        cv.put(COL_2, username);
        cv.put(COL_3, password);
        cv.put("ADDRESS", address);
        cv.put("PHONE", phone);
        long result = db.insert(TABLE_USERS, null, cv);
        return result != -1;
    }

    public boolean checkUser(String identifier, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM " + TABLE_USERS +
                        " WHERE (USERNAME=? OR EMAIL=?) AND PASSWORD=?",
                new String[]{identifier, identifier, password});
        boolean exists = c.getCount() > 0;
        c.close();
        return exists;
    }

    public long getUserId(String identifier, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT " + COL_1 + " FROM " + TABLE_USERS +
                        " WHERE (USERNAME=? OR EMAIL=?) AND PASSWORD=?",
                new String[]{identifier, identifier, password});
        long userId = -1;
        if (c.moveToFirst()) {
            userId = c.getLong(c.getColumnIndexOrThrow(COL_1));
        }
        c.close();
        return userId;
    }

    // ✅ Get full user by ID (for ViewProfile)
    public User getUserById(long userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM " + TABLE_USERS + " WHERE " + COL_1 + "=?",
                new String[]{String.valueOf(userId)});
        User user = null;

        if (c != null && c.moveToFirst()) {
            String username = getColumnValueSafely(c, COL_2);
            String email = getColumnValueSafely(c, "EMAIL");
            String password = getColumnValueSafely(c, COL_3);
            String profilePic = getColumnValueSafely(c, "PROFILE_PIC");
            String address = getColumnValueSafely(c, "ADDRESS");
            String phone = getColumnValueSafely(c, "PHONE");

            user = new User(
                    c.getLong(c.getColumnIndexOrThrow(COL_1)),
                    username,
                    email,
                    password,
                    profilePic,
                    address,
                    phone
            );
            c.close();
        }
        return user;
    }

    // ✅ Update all profile fields (excluding password) – only ONE definition now
    public boolean updateUserDetails(long id, String username, String email, String address, String phone, String profilePic) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_2, username);
        values.put("EMAIL", email);
        values.put("ADDRESS", address);
        values.put("PHONE", phone);
        values.put("PROFILE_PIC", profilePic);
        int rows = db.update(TABLE_USERS, values, COL_1 + "=?", new String[]{String.valueOf(id)});
        return rows > 0;
    }

    // Helper to avoid crashes if column doesn't exist
    private String getColumnValueSafely(Cursor c, String columnName) {
        int index = c.getColumnIndex(columnName);
        if (index != -1) {
            return c.getString(index);
        }
        return null;
    }

    // -------------------- Update user (including password) --------------------
    public boolean updateUser(long id, String email, String password, String profilePic) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("email", email);
        values.put("password", password);
        values.put("profile_pic", profilePic);
        int rows = db.update(TABLE_USERS, values, "ID=?", new String[]{String.valueOf(id)});
        return rows > 0;
    }

    // -------------------- Orders Methods --------------------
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

    public void insertOrderItem(long orderId, String name, String desc, int qty, double price, byte[] imageBlob) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(ITEM_NAME, name);
        cv.put(ITEM_DESC, desc);
        cv.put(ITEM_QTY, qty);
        cv.put(ITEM_PRICE, price);
        cv.put(ITEM_IMAGE, imageBlob);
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


    // Get all orders for a specific branch
    public Cursor getOrdersByBranch(String branch) {
        if (branch == null) branch = ""; // safety fallback
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM orders WHERE branch = ?", new String[]{branch});
    }

    public boolean updateOrderStatus(int orderId, String newStatus) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(ORDER_STATUS, newStatus);
        int rows = db.update(TABLE_ORDERS, cv, ORDER_ID + "=?", new String[]{String.valueOf(orderId)});

        // Optional: if delivered, do something (like logging or notifications)
        if (newStatus.equals(STATUS_DELIVERED)) {
            // Order is now part of “history” – no extra table needed
        }

        return rows > 0;
    }

    // Fetch active (non-delivered) orders for a branch
    public Cursor getActiveOrdersByBranch(String branch) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_ORDERS +
                        " WHERE " + ORDER_BRANCH + "=? AND " + ORDER_STATUS + "!=? ORDER BY " + ORDER_ID + " DESC",
                new String[]{branch, STATUS_DELIVERED});
    }

    // Fetch historical (delivered) orders for a branch
    public Cursor getDeliveredOrdersByBranch(String branch) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_ORDERS +
                        " WHERE " + ORDER_BRANCH + "=? AND " + ORDER_STATUS + "=? ORDER BY " + ORDER_ID + " DESC",
                new String[]{branch, STATUS_DELIVERED});
    }




    // -------------------- Order Methods --------------------

    // Mark an order as delivered instead of moving it to a new table
    public boolean markOrderAsDelivered(long orderId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(ORDER_STATUS, STATUS_DELIVERED);
        int rows = db.update(TABLE_ORDERS, cv, ORDER_ID + "=?", new String[]{String.valueOf(orderId)});
        return rows > 0;
    }


    // -------------------- Pizza Methods --------------------
    public boolean addPizza(String name, double price, String desc, byte[] image) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_NAME, name);
        values.put(COL_PRICE, price);
        values.put(COL_DESC, desc);
        values.put(COL_IMAGE, image);
        long result = db.insert(TABLE_PIZZA, null, values);
        return result != -1;
    }

    public Cursor getAllPizzas() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.query(TABLE_PIZZA, null, null, null, null, null, null);
    }

    public boolean updatePizza(int id, String name, double price, String desc, byte[] image) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_NAME, name);
        cv.put(COL_PRICE, price);
        cv.put(COL_DESC, desc);
        cv.put(COL_IMAGE, image);
        int result = db.update(TABLE_PIZZA, cv, COL_ID + "=?", new String[]{String.valueOf(id)});
        return result > 0;
    }

    public boolean deletePizza(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete(TABLE_PIZZA, COL_ID + "=?", new String[]{String.valueOf(id)});
        return result > 0;
    }

    // -------------------- Branch Methods --------------------
    public boolean insertBranch(String name, String location, String phone, String manager) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(BRANCH_NAME, name);
        values.put(BRANCH_LOCATION, location);
        values.put(BRANCH_PHONE, phone);
        values.put(BRANCH_MANAGER, manager);
        long result = db.insert(TABLE_BRANCH, null, values);
        return result != -1;
    }

    public Cursor getAllBranches() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_BRANCH, null);
    }

    public boolean updateBranch(int id, String name, String location, String phone, String manager) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(BRANCH_NAME, name);
        values.put(BRANCH_LOCATION, location);
        values.put(BRANCH_PHONE, phone);
        values.put(BRANCH_MANAGER, manager);
        int rows = db.update(TABLE_BRANCH, values, BRANCH_ID + "=?", new String[]{String.valueOf(id)});
        return rows > 0;
    }

    public boolean deleteBranch(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE_BRANCH, BRANCH_ID + "=?", new String[]{String.valueOf(id)});
        return rows > 0;
    }

    // -------------------- Admin Methods --------------------
    public boolean checkAdminLogin(String username, String password, String branch) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_ADMIN + " WHERE " +
                        ADMIN_USERNAME + "=? AND " +
                        ADMIN_PASSWORD + "=? AND " +
                        ADMIN_BRANCH + "=?",
                new String[]{username, password, branch});
        boolean result = cursor.getCount() > 0;
        cursor.close();
        return result;
    }

    public Pizza getPizzaById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(
                TABLE_PIZZA,
                new String[]{COL_ID, COL_NAME, COL_PRICE, COL_DESC, COL_IMAGE},
                COL_ID + "=?",
                new String[]{String.valueOf(id)},
                null, null, null
        );

        Pizza pizza = null;
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                String name = cursor.getString(cursor.getColumnIndexOrThrow(COL_NAME));
                double price = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_PRICE));
                String desc = cursor.getString(cursor.getColumnIndexOrThrow(COL_DESC));
                byte[] image = cursor.getBlob(cursor.getColumnIndexOrThrow(COL_IMAGE));
                pizza = new Pizza(id, name, price, desc, image);
            }
            cursor.close();
        }
        return pizza;
    }
}
