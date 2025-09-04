package com.example.pizzamania;

import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.View;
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

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pizza_details);

        pizza = (Pizza) getIntent().getSerializableExtra("selectedPizza");

        ImageView pizzaImage = findViewById(R.id.pizzaImage);
        TextView pizzaName = findViewById(R.id.pizzaName);
        TextView pizzaDesc = findViewById(R.id.pizzaDesc);
        TextView basePrice = findViewById(R.id.basePrice);

        sizeGroup = findViewById(R.id.sizeGroup);
        crustGroup = findViewById(R.id.crustGroup);
        toppingsContainer = findViewById(R.id.toppingsContainer);
        qtyPicker = findViewById(R.id.qtyPicker);
        Button addBtn = findViewById(R.id.addToCartBtn);

        // Set Bitmap image
        Bitmap bmp = pizza.getImage(); // use Bitmap
        if (bmp != null) pizzaImage.setImageBitmap(bmp);

        pizzaName.setText(pizza.getName());
        pizzaDesc.setText(pizza.getDescription());
        basePrice.setText(String.format("Base: %.2f", pizza.getPrice()));

        // default selections
        ((RadioButton) findViewById(R.id.sizeSmall)).setChecked(true);
        ((RadioButton) findViewById(R.id.crustThin)).setChecked(true);

        // qty picker
        qtyPicker.setMinValue(1);
        qtyPicker.setMaxValue(20);
        qtyPicker.setValue(1);

        // dynamic toppings depending on pizza
        for (String t : getExtraToppingsFor(pizza)) {
            CheckBox cb = new CheckBox(this);
            cb.setText(t + " (+100)");
            toppingsContainer.addView(cb);
        }

        addBtn.setOnClickListener(v -> {
            String size = ((RadioButton) findViewById(sizeGroup.getCheckedRadioButtonId()))
                    .getText().toString();
            String crust = ((RadioButton) findViewById(crustGroup.getCheckedRadioButtonId()))
                    .getText().toString();

            List<String> chosen = new ArrayList<>();
            for (int i = 0; i < toppingsContainer.getChildCount(); i++) {
                View child = toppingsContainer.getChildAt(i);
                if (child instanceof CheckBox) {
                    CheckBox cb = (CheckBox) child;
                    if (cb.isChecked()) {
                        String label = cb.getText().toString().replace(" (+100)", "");
                        chosen.add(label);
                    }
                }
            }

            CartItem item = new CartItem(pizza, size, crust, chosen, qtyPicker.getValue());
            Cart.addItem(item);

            // Go to Cart
            Intent it = new Intent(PizzaDetailsActivity.this, CartActivity.class);
            startActivity(it);
            finish();
        });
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
}
