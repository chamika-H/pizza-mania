package com.example.pizzamania;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

public class MainActivity extends AppCompatActivity {

    Button btnAddPizza, btnViewPizzas;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        btnAddPizza = findViewById(R.id.btnAddPizza);
        btnViewPizzas = findViewById(R.id.btnViewPizzas);

        btnAddPizza.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, AddPizzaActivity.class)));
        btnViewPizzas.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, ViewPizzasActivity.class)));
    }
}
