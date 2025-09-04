package com.example.pizzamania;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class CartActivity extends AppCompatActivity implements CartAdapter.CartChangedListener {

    private TextView tvSubtotal, tvTax, tvDelivery, tvTotal, tvEmpty;
    private Spinner branchSpinner;
    private CartAdapter adapter;
    private RecyclerView rv;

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
        Button btnContinue = findViewById(R.id.btnContinueShopping);
        Button btnProceed = findViewById(R.id.btnProceed);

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

        int initialPos = "Galle".equals(Cart.getBranch()) ? 1 : 0;
        branchSpinner.setSelection(initialPos);

        branchSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String branch = (String) parent.getItemAtPosition(position);
                Cart.setBranch(branch);

                if ("Colombo".equals(branch)) {
                    Cart.setDeliveryFee(250);
                } else {
                    Cart.setDeliveryFee(300);
                }

                refreshTotals();
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void setupButtons() {
        // Continue shopping
        findViewById(R.id.btnContinueShopping).setOnClickListener(v -> {
            Intent it = new Intent(CartActivity.this, MenuActivity.class);
            it.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(it);
            finish();
        });

        // Proceed to checkout
        findViewById(R.id.btnProceed).setOnClickListener(v -> {
            if (Cart.getItems().isEmpty()) {
                Toast.makeText(this, "Cart is empty", Toast.LENGTH_SHORT).show();
                return;
            }

            if (Cart.getBranch() == null || Cart.getBranch().isEmpty()) {
                Toast.makeText(this, "Please select a branch", Toast.LENGTH_SHORT).show();
                return;
            }

            // Get logged-in user ID
            SharedPreferences prefs = getSharedPreferences("UserSession", MODE_PRIVATE);
            long userId = prefs.getLong("user_id", -1);
            if (userId == -1) {
                Toast.makeText(this, "User not logged in!", Toast.LENGTH_SHORT).show();
                return;
            }

            // Payment summary
            String summary = "Branch: " + Cart.getBranch() +
                    "\nSubtotal: " + String.format("%.2f", Cart.getSubtotal()) +
                    "\nTax: " + String.format("%.2f", Cart.getTax()) +
                    "\nDelivery: " + String.format("%.2f", Cart.getDeliveryFee()) +
                    "\n\nTOTAL: " + String.format("%.2f", Cart.getTotal());

            new AlertDialog.Builder(this)
                    .setTitle("Confirm Payment")
                    .setMessage(summary)
                    .setPositiveButton("Pay", (d, w) -> saveOrder(userId))
                    .setNegativeButton("Cancel", null)
                    .show();
        });
    }

    private void saveOrder(long userId) {
        DatabaseHelper db = new DatabaseHelper(this);
        String time = java.text.DateFormat.getDateTimeInstance().format(new java.util.Date());

        // Save order with user ID
        long orderId = db.insertOrder(userId, Cart.getBranch(), Cart.getTotal(), time);

        // Save each cart item
        for (CartItem item : Cart.getItems()) {
            StringBuilder desc = new StringBuilder()
                    .append("Size: ").append(item.getSize())
                    .append(" | Crust: ").append(item.getCrust());
            if (!item.getToppings().isEmpty()) {
                desc.append(" | Toppings: ").append(String.join(", ", item.getToppings()));
            }
            db.insertOrderItem(
                    orderId,
                    item.getPizza().getName(),
                    desc.toString(),
                    item.getQuantity(),
                    item.getLineTotal(),
                    item.getPizza().getImageResId()
            );
        }

        Cart.clear();

        // Go to Tracking page
        Intent it = new Intent(CartActivity.this, TrackingActivity.class);
        it.putExtra("order_id", orderId);
        startActivity(it);
        finish();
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
