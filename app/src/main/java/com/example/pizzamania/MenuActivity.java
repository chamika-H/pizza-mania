package com.example.pizzamania;

import android.content.Intent;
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

        // Open drawer when hamburger clicked
        menuButton.setOnClickListener(v -> drawerLayout.openDrawer(GravityCompat.START));

        // Handle navigation item clicks
        navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_profile) {
                startActivity(new Intent(this, ProfileActivity.class));
            } else if (id == R.id.nav_history) {
                startActivity(new Intent(this, HistoryActivity.class));
            } else if (id == R.id.nav_settings) {
                startActivity(new Intent(this, SettingsActivity.class));
            } else if (id == R.id.nav_logout) {
                // Handle logout (example: go back to login)
                Intent intent = new Intent(this, LoginActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }
            drawerLayout.closeDrawer(GravityCompat.START);
            return true;
        });

        // Cart button -> open cart
        cartButton.setOnClickListener(v -> startActivity(new Intent(MenuActivity.this, CartActivity.class)));

        // Pizza Data
        List<Pizza> data = new ArrayList<>();
        data.add(new Pizza("Margherita", "Classic cheese & tomato", 2500.00, R.drawable.pizza_margherita));
        data.add(new Pizza("Pepperoni", "Loaded with pepperoni", 2250.00, R.drawable.pizza_pepperoni));
        data.add(new Pizza("BBQ Chicken", "Smoky BBQ sauce & chicken", 3500.00, R.drawable.pizza_bbq));
        data.add(new Pizza("Veggie", "Fresh veggies everywhere", 2000.00, R.drawable.pizza_veggie));
        data.add(new Pizza("Hawaiian", "Ham & pineapple", 3300.00, R.drawable.pizza_hawaiian));
        data.add(new Pizza("Chicken Supreme", "Chicken, peppers, onions", 4000.00, R.drawable.pizza_chicken));

        adapter = new PizzaAdapter(this, data, this);
        rv.setLayoutManager(new GridLayoutManager(this, 2));
        rv.setAdapter(adapter);

        // Buy button click -> go to PizzaDetailsActivity
        adapter.setOnBuyClickListener(position -> {
            Pizza selectedPizza = adapter.getItem(position);
            Intent intent = new Intent(MenuActivity.this, PizzaDetailsActivity.class);
            intent.putExtra("selectedPizza", selectedPizza);
            startActivity(intent);
        });

        // Search filtering
        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) {
                adapter.filter(s.toString());
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        updateCartBadge();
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