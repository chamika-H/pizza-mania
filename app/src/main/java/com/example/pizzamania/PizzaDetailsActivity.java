package com.example.pizzamania;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class PizzaDetailsActivity extends AppCompatActivity {

    private Pizza pizza;
    private RadioGroup sizeGroup, crustGroup;
    private LinearLayout toppingsContainer;
    private NumberPicker qtyPicker;
    private DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pizza_details);

        db = new DatabaseHelper(this);

        sizeGroup = findViewById(R.id.sizeGroup);
        crustGroup = findViewById(R.id.crustGroup);
        toppingsContainer = findViewById(R.id.toppingsContainer);
        qtyPicker = findViewById(R.id.qtyPicker);
        Button addBtn = findViewById(R.id.addToCartBtn);

        ImageView pizzaImage = findViewById(R.id.pizzaImage);
        TextView pizzaName = findViewById(R.id.pizzaName);
        TextView pizzaDesc = findViewById(R.id.pizzaDesc);
        TextView basePrice = findViewById(R.id.basePrice);

        // ---------------- Database Pizza ----------------
        if (getIntent().hasExtra("pizza_id")) {
            int pizzaId = getIntent().getIntExtra("pizza_id", -1);
            pizza = db.getPizzaById(pizzaId);

            if (pizza == null) {
                Toast.makeText(this, "Pizza not found in DB!", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }

            loadPizzaImage(pizzaImage, pizza);

            // Customer can select size and crust for DB pizza
            ((RadioButton) findViewById(R.id.sizeSmall)).setChecked(true);
            ((RadioButton) findViewById(R.id.crustThin)).setChecked(true);

            // Extra toppings for DB pizza
            List<String> toppings = getExtraToppingsForDatabasePizza(pizza);
            for (String t : toppings) {
                CheckBox cb = new CheckBox(this);
                cb.setText(t + " (+100)");
                toppingsContainer.addView(cb);
            }

            // ---------------- Default Drawable Pizza ----------------
        } else if (getIntent().hasExtra("selectedPizza")) {
            pizza = getIntent().getParcelableExtra("selectedPizza");

            if (pizza == null) {
                Toast.makeText(this, "Invalid pizza selection!", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }

            loadPizzaImage(pizzaImage, pizza);

            // Customer can select size and crust
            ((RadioButton) findViewById(R.id.sizeSmall)).setChecked(true);
            ((RadioButton) findViewById(R.id.crustThin)).setChecked(true);

            // Extra toppings for default pizza
            List<String> toppings = getExtraToppingsFor(pizza);
            for (String t : toppings) {
                CheckBox cb = new CheckBox(this);
                cb.setText(t + " (+100)");
                toppingsContainer.addView(cb);
            }

        } else {
            Toast.makeText(this, "No pizza data!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // ---------------- Common Setup ----------------
        pizzaName.setText(pizza.getName());
        pizzaDesc.setText(pizza.getDescription());
        basePrice.setText(String.format("Base: %.2f", pizza.getPrice()));

        qtyPicker.setMinValue(1);
        qtyPicker.setMaxValue(20);
        qtyPicker.setValue(1);

        addBtn.setOnClickListener(v -> {
            String size = ((RadioButton) findViewById(sizeGroup.getCheckedRadioButtonId())).getText().toString();
            String crust = ((RadioButton) findViewById(crustGroup.getCheckedRadioButtonId())).getText().toString();

            List<String> chosenToppings = new ArrayList<>();
            for (int i = 0; i < toppingsContainer.getChildCount(); i++) {
                if (toppingsContainer.getChildAt(i) instanceof CheckBox) {
                    CheckBox cb = (CheckBox) toppingsContainer.getChildAt(i);
                    if (cb.isChecked()) {
                        chosenToppings.add(cb.getText().toString().replace(" (+100)", ""));
                    }
                }
            }

            CartItem item = new CartItem(pizza, size, crust, chosenToppings, qtyPicker.getValue());
            Cart.addItem(item);

            startActivity(new Intent(PizzaDetailsActivity.this, CartActivity.class));
            finish();
        });
    }

    private void loadPizzaImage(ImageView pizzaImage, Pizza pizza) {
        if (pizza.getDbImage() != null && pizza.getDbImage().length > 0) {
            Bitmap bmp = BitmapFactory.decodeByteArray(pizza.getDbImage(), 0, pizza.getDbImage().length);
            pizzaImage.setImageBitmap(bmp);
        } else if (pizza.getImageResId() != 0) {
            pizzaImage.setImageResource(pizza.getImageResId());
        } else {
            pizzaImage.setImageResource(R.drawable.pizza_placeholder);
        }
    }

    private List<String> getExtraToppingsFor(Pizza p) {
        String name = p.getName();
        if (name.contains("Margherita")) return Arrays.asList("Extra Cheese", "Basil", "Tomatoes");
        if (name.contains("Pepperoni")) return Arrays.asList("Extra Pepperoni", "Jalapeños", "Onions");
        if (name.contains("BBQ")) return Arrays.asList("Sweet Corn", "Bacon Bits", "Red Onion");
        if (name.contains("Veggie")) return Arrays.asList("Mushrooms", "Olives", "Capsicum");
        if (name.contains("Hawaiian")) return Arrays.asList("Extra Pineapple", "Ham", "Green Onion");
        if (name.contains("Chicken")) return Arrays.asList("Grilled Chicken", "Garlic", "Sweet Corn");
        return Arrays.asList("Mushrooms", "Olives", "Extra Cheese");
    }

    private List<String> getExtraToppingsForDatabasePizza(Pizza p) {
        // You can customize per DB pizza here
        return Arrays.asList("Cheese", "Tomato", "Onion", "Mushroom");
    }
}
