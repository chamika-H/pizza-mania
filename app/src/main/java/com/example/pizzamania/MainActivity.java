package com.example.pizzamania;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

public class MainActivity extends AppCompatActivity {

    Button btnAddPizza, btnViewPizzas, btnCustomerOrders, btnLogout, btnViewBranches;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize buttons
        btnAddPizza = findViewById(R.id.btnAddPizza);
        btnViewPizzas = findViewById(R.id.btnViewPizzas);
        btnCustomerOrders = findViewById(R.id.btnCustomerOrders);
        btnLogout = findViewById(R.id.btnLogout);
        btnViewBranches = findViewById(R.id. btnViewBranches);


        // Add Pizza button
        btnAddPizza.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, AddPizzaActivity.class))
        );

        // View Pizzas button
        btnViewPizzas.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, ViewPizzasActivity.class))
        );

        // View Customer Orders button
        btnCustomerOrders.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, CustomerOrdersActivity.class))
        );

        // Logout button → go to AdminLoginActivity
        btnLogout.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AdminLoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        // View branches
        btnViewBranches.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, ViewBranchesActivity.class))
        );

    }
}
