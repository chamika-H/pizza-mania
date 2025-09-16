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

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationView;

import java.util.ArrayList;
import java.util.List;

public class MenuActivity extends AppCompatActivity implements CartUpdateListener {

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private BottomNavigationView bottomNavigation;
    private PizzaAdapter adapter;
    private TextView cartBadge;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_menu);

        drawerLayout = findViewById(R.id.drawerLayout);
        navigationView = findViewById(R.id.navigationView);
        bottomNavigation = findViewById(R.id.bottomNavigation);

        ImageButton menuButton = findViewById(R.id.menuButton);
        ImageButton cartButton = findViewById(R.id.cartButton);
        RecyclerView rv = findViewById(R.id.recyclerViewPizzas);
        EditText search = findViewById(R.id.searchBar);
        cartBadge = findViewById(R.id.cartBadge);

        dbHelper = new DatabaseHelper(this);

        // Drawer
        menuButton.setOnClickListener(v -> drawerLayout.openDrawer(GravityCompat.START));

        navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_logout) {
                Cart.clear();
                SharedPreferences prefs = getSharedPreferences("PizzaManiaPrefs", MODE_PRIVATE);
                prefs.edit().clear().apply();
                Intent intent = new Intent(MenuActivity.this, customer.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }
            drawerLayout.closeDrawer(GravityCompat.START);
            return true;
        });

        // Bottom Navigation
        bottomNavigation.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_profile) {
                startActivity(new Intent(MenuActivity.this, ViewProfileActivity.class));
            } else if (id == R.id.nav_orders) {
                startActivity(new Intent(MenuActivity.this, HistoryActivity.class));
            }
            return true;
        });

        // Cart
        cartButton.setOnClickListener(v -> startActivity(new Intent(MenuActivity.this, CartActivity.class)));

        // Load Pizzas
        List<Pizza> data = loadPizzasFromDB();
        if (data.isEmpty()) {
            insertDefaultPizzas();
            data = loadPizzasFromDB();
        }

        adapter = new PizzaAdapter(this, new ArrayList<>(data), dbHelper, false);
        rv.setLayoutManager(new GridLayoutManager(this, 2));
        rv.setAdapter(adapter);

        adapter.setOnBuyClickListener(position -> {
            Pizza selectedPizza = adapter.getItem(position);
            Intent it = new Intent(MenuActivity.this, PizzaDetailsActivity.class);

            if (selectedPizza.getDbImage() != null && selectedPizza.getDbImage().length > 0) {
                it.putExtra("pizza_id", selectedPizza.getId());
            } else {
                it.putExtra("selectedPizza", selectedPizza);
            }
            startActivity(it);
        });

        // Search filter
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
                        byte[] dbImage = cursor.getBlob(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_IMAGE));

                        if (dbImage != null && dbImage.length > 0) {
                            pizzas.add(new Pizza(id, name, price, desc, dbImage));
                        } else {
                            int resId = getDefaultPizzaResId(name);
                            pizzas.add(new Pizza(id, name, price, desc, resId));
                        }
                    } while (cursor.moveToNext());
                }
            } finally {
                cursor.close();
            }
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
    public void onCartUpdated() {
        updateCartBadge();
    }
}
