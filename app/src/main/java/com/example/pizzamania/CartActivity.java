package com.example.pizzamania;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.io.ByteArrayOutputStream;

public class CartActivity extends AppCompatActivity implements CartAdapter.CartChangedListener {

    private TextView tvSubtotal, tvTax, tvDelivery, tvTotal, tvEmpty;
    private Spinner branchSpinner;
    private CartAdapter adapter;
    private RecyclerView rv;

    private DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        rv = findViewById(R.id.cartRecycler);
        tvSubtotal = findViewById(R.id.tvSubtotal);
        tvTax = findViewById(R.id.tvTax);
        tvDelivery = findViewById(R.id.tvDelivery);
        tvTotal = findViewById(R.id.tvTotal);
        tvEmpty = findViewById(R.id.tvEmpty);
        branchSpinner = findViewById(R.id.branchSpinner);

        db = new DatabaseHelper(this);

        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new CartAdapter(this, Cart.getItems(), this);
        rv.setAdapter(adapter);

        setupBranchSpinner();
        setupButtons();
        refreshTotals();
    }

    private void setupBranchSpinner() {
        ArrayAdapter<String> spAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                new String[]{"Colombo", "Galle"}
        );
        branchSpinner.setAdapter(spAdapter);
        branchSpinner.setSelection("Galle".equals(Cart.getBranch()) ? 1 : 0);

        branchSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String branch = (String) parent.getItemAtPosition(position);
                Cart.setBranch(branch);
                Cart.setDeliveryFee("Colombo".equals(branch) ? 250 : 300);
                refreshTotals();
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void setupButtons() {
        findViewById(R.id.btnContinueShopping).setOnClickListener(v -> {
            startActivity(new Intent(CartActivity.this, MenuActivity.class));
            finish();
        });

        findViewById(R.id.btnProceed).setOnClickListener(v -> {
            if (Cart.getItems().isEmpty()) {
                Toast.makeText(this, "Cart is empty", Toast.LENGTH_SHORT).show();
                return;
            }

            SharedPreferences prefs = getSharedPreferences("PizzaManiaPrefs", MODE_PRIVATE);
            long userId = prefs.getLong("user_id", -1);
            if (userId == -1) {
                Toast.makeText(this, "User not logged in!", Toast.LENGTH_SHORT).show();
                Cart.clear();
                Intent intent = new Intent(CartActivity.this, LoginActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
                return;
            }

            saveOrder(userId);
        });
    }

    private void saveOrder(long userId) {
        String time = java.text.DateFormat.getDateTimeInstance().format(new java.util.Date());

        // Calculate totals BEFORE clearing the cart
        double subtotal = Cart.getSubtotal();
        double tax = Cart.getTax();
        double delivery = Cart.getDeliveryFee();
        double total = Cart.getTotal();
        String branch = Cart.getBranch();

        long orderId = db.insertOrder(userId, branch, total, time);

        for (CartItem item : Cart.getItems()) {
            StringBuilder desc = new StringBuilder()
                    .append("Size: ").append(item.getSize())
                    .append(" | Crust: ").append(item.getCrust());
            if (!item.getToppings().isEmpty()) {
                desc.append(" | Toppings: ").append(String.join(", ", item.getToppings()));
            }

            byte[] imageBlob = bitmapToBytesFromPizza(item.getPizza());

            db.insertOrderItem(orderId, item.getPizza().getName(), desc.toString(),
                    item.getQuantity(), item.getLineTotal(), imageBlob);
        }

        // Go to PaymentActivity with totals passed
        Intent it = new Intent(CartActivity.this, PaymentActivity.class);
        it.putExtra("order_id", orderId);
        it.putExtra("subtotal", subtotal);
        it.putExtra("tax", tax);
        it.putExtra("delivery", delivery);
        it.putExtra("total", total);
        it.putExtra("branch", branch);

        // Clear cart AFTER sending intent
        Cart.clear();

        startActivity(it);
        finish();
    }

    private byte[] bitmapToBytesFromPizza(Pizza pizza) {
        if (pizza == null) return null;

        try {
            if (pizza.getDbImage() != null && pizza.getDbImage().length > 0) {
                return pizza.getDbImage();
            } else if (pizza.getImageResId() != 0) {
                Bitmap bitmap = BitmapFactory.decodeResource(getResources(), pizza.getImageResId());
                ByteArrayOutputStream stream = new ByteArrayOutputStream();
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream);
                return stream.toByteArray();
            } else {
                return null;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private void refreshTotals() {
        tvSubtotal.setText(String.format("%.2f", Cart.getSubtotal()));
        tvTax.setText(String.format("%.2f", Cart.getTax()));
        tvDelivery.setText(String.format("%.2f", Cart.getDeliveryFee()));
        tvTotal.setText(String.format("%.2f", Cart.getTotal()));
        toggleEmptyState();
    }

    private void toggleEmptyState() {
        boolean empty = Cart.getItems().isEmpty();
        tvEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
        rv.setVisibility(empty ? View.GONE : View.VISIBLE);
    }

    @Override
    public void onCartChanged() {
        refreshTotals();
    }
}
