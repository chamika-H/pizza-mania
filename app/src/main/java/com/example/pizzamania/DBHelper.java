//package com.example.pizzamania;
//
//import android.content.ContentValues;
//import android.content.Context;
//import android.database.Cursor;
//import android.database.sqlite.SQLiteDatabase;
//import android.database.sqlite.SQLiteOpenHelper;
//
//public class DBHelper extends SQLiteOpenHelper {
//
//    private static final String DATABASE_NAME = "PizzaMania.db";
//    private static final int DATABASE_VERSION = 2; // increment version
//
//    // Pizza Table
//    public static final String TABLE_PIZZA = "pizzas";
//    public static final String COL_ID = "id";
//    public static final String COL_NAME = "name";
//    public static final String COL_PRICE = "price";
//    public static final String COL_DESC = "description";
//    public static final String COL_IMAGE = "image";
//
//    public DBHelper(Context context) {
//        super(context, DATABASE_NAME, null, DATABASE_VERSION);
//    }
//
//    @Override
//    public void onCreate(SQLiteDatabase db) {
//        // Pizza table
//        String createTable = "CREATE TABLE " + TABLE_PIZZA + " (" +
//                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
//                COL_NAME + " TEXT, " +
//                COL_PRICE + " REAL, " +
//                COL_DESC + " TEXT, " +
//                COL_IMAGE + " BLOB)";
//        db.execSQL(createTable);
//
//        // Admin table
//        String createAdminTable = "CREATE TABLE IF NOT EXISTS admin (" +
//                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
//                "username TEXT NOT NULL," +
//                "password TEXT NOT NULL," +
//                "branch TEXT NOT NULL)";
//        db.execSQL(createAdminTable);
//
//        // Insert default admins
//        db.execSQL("INSERT INTO admin (username, password, branch) VALUES ('colomboAdmin','col123','Colombo')");
//        db.execSQL("INSERT INTO admin (username, password, branch) VALUES ('galleAdmin','galle123','Galle')");
//    }
//
//    @Override
//    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
//        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PIZZA);
//        db.execSQL("DROP TABLE IF EXISTS admin");
//        onCreate(db);
//    }
//
//    // -------------------- Pizza Methods --------------------
//    public boolean addPizza(String name, double price, String desc, byte[] image) {
//        SQLiteDatabase db = this.getWritableDatabase();
//        ContentValues cv = new ContentValues();
//        cv.put(COL_NAME, name);
//        cv.put(COL_PRICE, price);
//        cv.put(COL_DESC, desc);
//        cv.put(COL_IMAGE, image);
//        long result = db.insert(TABLE_PIZZA, null, cv);
//        return result != -1;
//    }
//
//    public Cursor getAllPizzas() {
//        SQLiteDatabase db = this.getReadableDatabase();
//        return db.query(TABLE_PIZZA, null, null, null, null, null, null);
//    }
//
//    public boolean updatePizza(int id, String name, double price, String desc, byte[] image) {
//        SQLiteDatabase db = this.getWritableDatabase();
//        ContentValues cv = new ContentValues();
//        cv.put(COL_NAME, name);
//        cv.put(COL_PRICE, price);
//        cv.put(COL_DESC, desc);
//        cv.put(COL_IMAGE, image);
//        int result = db.update(TABLE_PIZZA, cv, COL_ID + "=?", new String[]{String.valueOf(id)});
//        return result > 0;
//    }
//
//    public boolean deletePizza(int id) {
//        SQLiteDatabase db = this.getWritableDatabase();
//        int result = db.delete(TABLE_PIZZA, COL_ID + "=?", new String[]{String.valueOf(id)});
//        return result > 0;
//    }
//
//    // -------------------- Admin Methods --------------------
//    public boolean checkAdminLogin(String username, String password, String branch) {
//        SQLiteDatabase db = this.getReadableDatabase();
//        Cursor cursor = db.rawQuery(
//                "SELECT * FROM admin WHERE username=? AND password=? AND branch=?",
//                new String[]{username, password, branch});
//        boolean result = cursor.getCount() > 0;
//        cursor.close();
//        return result;
//    }
//}
