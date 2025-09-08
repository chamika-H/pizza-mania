package com.example.pizzamania;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.Toast;

import java.util.ArrayList;

public class ViewPizzasActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    PizzaAdapter adapter;
    ArrayList<Pizza> pizzaList;
    DatabaseHelper dbHelper; // your database helper class

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_pizzas);

        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        dbHelper = new DatabaseHelper(this);
        pizzaList = new ArrayList<>();

        loadPizzas();
    }

    private void loadPizzas() {
        pizzaList.clear();
        Cursor cursor = dbHelper.getAllPizzas(); // Make sure this returns columns: ID, NAME, PRICE, DESC, IMAGE
        if (cursor != null && cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_ID));
                String name = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_NAME));
                double price = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_PRICE));
                String desc = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_DESC));
                int imageResId = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_IMAGE));

                // Create Pizza using the constructor with imageResId
                pizzaList.add(new Pizza(id, name, price, desc, imageResId));

            } while (cursor.moveToNext());
            cursor.close();
        } else {
            Toast.makeText(this, "No pizzas found!", Toast.LENGTH_SHORT).show();
        }

        adapter = new PizzaAdapter(this, pizzaList, dbHelper);
        recyclerView.setAdapter(adapter);
    }
}