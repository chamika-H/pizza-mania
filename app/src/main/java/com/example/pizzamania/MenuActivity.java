package com.example.pizzamania;

import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.navigation.NavigationView;

import java.util.ArrayList;
import java.util.List;

public class MenuActivity extends AppCompatActivity implements CartUpdateListener {

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private PizzaAdapter adapter;
    private TextView cartBadge;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_menu);

        drawerLayout = findViewById(R.id.drawerLayout);
        navigationView = findViewById(R.id.navigationView);
        ImageButton menuButton = findViewById(R.id.menuButton);
        ImageButton cartButton = findViewById(R.id.cartButton);
        RecyclerView rv = findViewById(R.id.recyclerViewPizzas);
        EditText search = findViewById(R.id.searchBar);
        cartBadge = findViewById(R.id.cartBadge);

        dbHelper = new DatabaseHelper(this);

        menuButton.setOnClickListener(v -> drawerLayout.openDrawer(GravityCompat.START));
        cartButton.setOnClickListener(v -> startActivity(new Intent(MenuActivity.this, CartActivity.class)));

        navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_profile) startActivity(new Intent(this, ProfileActivity.class));
            else if (id == R.id.nav_history) startActivity(new Intent(this, HistoryActivity.class));
            else if (id == R.id.nav_settings) startActivity(new Intent(this, SettingsActivity.class));
            else if (id == R.id.nav_logout) {
                // Clear cart
                Cart.clear();

                // Clear user session
                SharedPreferences prefs = getSharedPreferences("PizzaManiaPrefs", MODE_PRIVATE);
                prefs.edit().clear().apply();

                // Redirect to LoginActivity and clear all previous activities
                Intent intent = new Intent(MenuActivity.this, LoginActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);

                // Finish this activity
                finish();
            }
            drawerLayout.closeDrawer(GravityCompat.START);
            return true;
        });

        List<Pizza> data = loadPizzasFromDB();
        if (data.isEmpty()) {
            insertDefaultPizzas();
            data = loadPizzasFromDB();
        }

        adapter = new PizzaAdapter(this, new ArrayList<>(data), dbHelper);
        rv.setLayoutManager(new GridLayoutManager(this, 2));
        rv.setAdapter(adapter);

        adapter.setOnBuyClickListener(position -> {
            Pizza selectedPizza = adapter.getItem(position);
            Intent intent = new Intent(MenuActivity.this, PizzaDetailsActivity.class);
            intent.putExtra("selectedPizza", selectedPizza);
            startActivity(intent);
        });

        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) { adapter.filter(s.toString()); }
            @Override public void afterTextChanged(Editable s) {}
        });

        updateCartBadge();
    }

    private List<Pizza> loadPizzasFromDB() {
        List<Pizza> pizzas = new ArrayList<>();
        Cursor cursor = dbHelper.getAllPizzas();
        if (cursor != null) {
            try {
                if (cursor.moveToFirst()) {
                    do {
                        int id = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_ID));
                        String name = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_NAME));
                        String desc = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_DESC));
                        double price = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_PRICE));
                        int resId = getDefaultPizzaResId(name);
                        pizzas.add(new Pizza(id, name, price, desc, resId));
                    } while (cursor.moveToNext());
                }
            } finally { cursor.close(); }
        }
        return pizzas;
    }

    private int getDefaultPizzaResId(String name) {
        switch (name) {
            case "Margherita": return R.drawable.pizza_margherita;
            case "Pepperoni": return R.drawable.pizza_pepperoni;
            case "BBQ Chicken": return R.drawable.pizza_bbq;
            case "Veggie": return R.drawable.pizza_veggie;
            case "Hawaiian": return R.drawable.pizza_hawaiian;
            case "Chicken Supreme": return R.drawable.pizza_chicken;
            default: return R.drawable.pizza_placeholder;
        }
    }

    private void insertDefaultPizzas() {
        dbHelper.addPizza("Margherita", 2500.00, "Classic cheese & tomato", null);
        dbHelper.addPizza("Pepperoni", 2250.00, "Loaded with pepperoni", null);
        dbHelper.addPizza("BBQ Chicken", 3500.00, "Smoky BBQ sauce & chicken", null);
        dbHelper.addPizza("Veggie", 2000.00, "Fresh veggies everywhere", null);
        dbHelper.addPizza("Hawaiian", 3300.00, "Ham & pineapple", null);
        dbHelper.addPizza("Chicken Supreme", 4000.00, "Chicken, peppers, onions", null);
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateCartBadge();
    }

    private void updateCartBadge() {
        int count = Cart.getCount();
        cartBadge.setVisibility(count > 0 ? View.VISIBLE : View.GONE);
        cartBadge.setText(count > 0 ? String.valueOf(count) : "");
    }

    @Override
    public void onCartUpdated() { updateCartBadge(); }
}
