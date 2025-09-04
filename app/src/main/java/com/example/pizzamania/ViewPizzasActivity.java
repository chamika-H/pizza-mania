package com.example.pizzamania;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.widget.Toast;
import java.util.ArrayList;

public class ViewPizzasActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    PizzaAdapter adapter;
    ArrayList<Pizza> pizzaList;
    DBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_pizzas);

        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        dbHelper = new DBHelper(this);
        pizzaList = new ArrayList<>();

        loadPizzas();
    }

    private void loadPizzas() {
        pizzaList.clear();
        Cursor cursor = dbHelper.getAllPizzas();
        if (cursor != null && cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(DBHelper.COL_ID));
                String name = cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COL_NAME));
                double price = cursor.getDouble(cursor.getColumnIndexOrThrow(DBHelper.COL_PRICE));
                String desc = cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COL_DESC));
                byte[] imageBytes = cursor.getBlob(cursor.getColumnIndexOrThrow(DBHelper.COL_IMAGE));

                // Convert byte[] to Bitmap
                Bitmap bitmap = null;
                if(imageBytes != null){
                    bitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.length);
                }

                pizzaList.add(new Pizza(id, name, price, desc, bitmap));

            } while (cursor.moveToNext());
            cursor.close();
        } else {
            Toast.makeText(this, "No pizzas found!", Toast.LENGTH_SHORT).show();
        }

        adapter = new PizzaAdapter(this, pizzaList, dbHelper);
        recyclerView.setAdapter(adapter);

    }

}
