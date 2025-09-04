package com.example.pizzamania;

import android.content.Intent;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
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

        // Open drawer when hamburger clicked
        menuButton.setOnClickListener(v -> drawerLayout.openDrawer(GravityCompat.START));

        // Navigation items
        navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_profile) startActivity(new Intent(this, ProfileActivity.class));
            else if (id == R.id.nav_history) startActivity(new Intent(this, HistoryActivity.class));
            else if (id == R.id.nav_settings) startActivity(new Intent(this, SettingsActivity.class));
            else if (id == R.id.nav_logout) {
                Intent intent = new Intent(this, LoginActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }
            drawerLayout.closeDrawer(GravityCompat.START);
            return true;
        });

        // Cart button
        cartButton.setOnClickListener(v -> startActivity(new Intent(MenuActivity.this, CartActivity.class)));

        // Load pizzas from DB
        List<Pizza> data = loadPizzasFromDB();

        // If DB empty, insert default pizzas
        if (data.isEmpty()) {
            insertDefaultPizzas();
            data = loadPizzasFromDB();
        }

        // Set up adapter
        adapter = new PizzaAdapter(this, new ArrayList<>(data), dbHelper);
        rv.setLayoutManager(new GridLayoutManager(this, 2));
        rv.setAdapter(adapter);

        // Buy button click
        adapter.setOnBuyClickListener(position -> {
            Pizza selectedPizza = adapter.getItem(position);
            Intent intent = new Intent(MenuActivity.this, PizzaDetailsActivity.class);
            intent.putExtra("selectedPizza", selectedPizza);
            startActivity(intent);
        });

        // Search filter
        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) {
                adapter.filter(s.toString());
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        updateCartBadge();
    }

    private List<Pizza> loadPizzasFromDB() {
        List<Pizza> pizzas = new ArrayList<>();
        Cursor cursor = dbHelper.getAllPizzas();
        if (cursor != null && cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_ID));
                String name = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_NAME));
                String desc = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_DESC));
                double price = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_PRICE));
                byte[] imageBytes = cursor.getBlob(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_IMAGE));

                Bitmap bitmap;
                if (imageBytes != null && imageBytes.length > 0) {
                    bitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.length);
                } else {
                    // Assign default drawable per pizza
                    switch (name) {
                        case "Margherita":
                            bitmap = BitmapFactory.decodeResource(getResources(), R.drawable.pizza_margherita);
                            break;
                        case "Pepperoni":
                            bitmap = BitmapFactory.decodeResource(getResources(), R.drawable.pizza_pepperoni);
                            break;
                        case "BBQ Chicken":
                            bitmap = BitmapFactory.decodeResource(getResources(), R.drawable.pizza_bbq);
                            break;
                        case "Veggie":
                            bitmap = BitmapFactory.decodeResource(getResources(), R.drawable.pizza_veggie);
                            break;
                        case "Hawaiian":
                            bitmap = BitmapFactory.decodeResource(getResources(), R.drawable.pizza_hawaiian);
                            break;
                        case "Chicken Supreme":
                            bitmap = BitmapFactory.decodeResource(getResources(), R.drawable.pizza_chicken);
                            break;
                        default:
                            bitmap = BitmapFactory.decodeResource(getResources(), R.drawable.pizza_placeholder);
                    }
                }

                pizzas.add(new Pizza(id, name, price, desc, bitmap));

            } while (cursor.moveToNext());
            cursor.close();
        }
        return pizzas;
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
