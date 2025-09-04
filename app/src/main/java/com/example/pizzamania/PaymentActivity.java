package com.example.pizzamania;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.io.ByteArrayOutputStream;

public class PaymentActivity extends AppCompatActivity {

    private RadioGroup paymentMethods;
    private LinearLayout cardDetailsLayout;
    private EditText etCardNumber, etExpiry, etCvv;
    private Button btnConfirm;

    private long userId;
    private double totalAmount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment);

        paymentMethods = findViewById(R.id.paymentMethods);
        cardDetailsLayout = findViewById(R.id.cardDetailsLayout);
        etCardNumber = findViewById(R.id.etCardNumber);
        etExpiry = findViewById(R.id.etExpiry);
        etCvv = findViewById(R.id.etCvv);
        btnConfirm = findViewById(R.id.btnConfirm);

        // Get user ID & total amount
        SharedPreferences prefs = getSharedPreferences("UserSession", MODE_PRIVATE);
        userId = prefs.getLong("user_id", -1);
        totalAmount = getIntent().getDoubleExtra("total_amount", 0);

        // Show/hide card details if "Card" is selected
        paymentMethods.setOnCheckedChangeListener((group, checkedId) ->
                cardDetailsLayout.setVisibility(checkedId == R.id.rbCard ? View.VISIBLE : View.GONE)
        );

        btnConfirm.setOnClickListener(v -> {
            int selectedId = paymentMethods.getCheckedRadioButtonId();
            if (selectedId == -1) {
                Toast.makeText(this, "Please select a payment method", Toast.LENGTH_SHORT).show();
                return;
            }

            String method = "Cash on Delivery";
            if (selectedId == R.id.rbCard) {
                if (etCardNumber.getText().toString().isEmpty() ||
                        etExpiry.getText().toString().isEmpty() ||
                        etCvv.getText().toString().isEmpty()) {
                    Toast.makeText(this, "Enter all card details", Toast.LENGTH_SHORT).show();
                    return;
                }
                method = "Card Payment";
            }

            saveOrder(method);
        });
    }

    private void saveOrder(String paymentMethod) {
        DatabaseHelper db = new DatabaseHelper(this);
        String time = java.text.DateFormat.getDateTimeInstance().format(new java.util.Date());

        // Insert order
        long orderId = db.insertOrder(userId, Cart.getBranch(), Cart.getTotal(), time);

        // Insert each cart item
        for (CartItem item : Cart.getItems()) {
            StringBuilder desc = new StringBuilder()
                    .append("Size: ").append(item.getSize())
                    .append(" | Crust: ").append(item.getCrust());
            if (!item.getToppings().isEmpty()) {
                desc.append(" | Toppings: ").append(String.join(", ", item.getToppings()));
            }

            // Convert Bitmap to byte[] to store in DB
            byte[] imageBytes = bitmapToBytes(item.getPizza().getImage());

            db.insertOrderItem(
                    orderId,
                    item.getPizza().getName(),
                    desc.toString(),
                    item.getQuantity(),
                    item.getLineTotal(),
                    imageBytes // ✅ now passing byte[] instead of resource ID
            );
        }

        // Build receipt
        String receipt = "ORDER RECEIPT\n\n"
                + "Order ID: " + orderId + "\n"
                + "Branch: " + Cart.getBranch() + "\n"
                + "Date: " + time + "\n"
                + "Payment: " + paymentMethod + "\n\n"
                + "Subtotal: Rs. " + String.format("%.2f", Cart.getSubtotal()) + "\n"
                + "Tax: Rs. " + String.format("%.2f", Cart.getTax()) + "\n"
                + "Delivery: Rs. " + String.format("%.2f", Cart.getDeliveryFee()) + "\n\n"
                + "TOTAL: Rs. " + String.format("%.2f", Cart.getTotal());

        // Clear cart
        Cart.clear();

        // Show receipt dialog
        new AlertDialog.Builder(this)
                .setTitle("Payment Successful")
                .setMessage(receipt)
                .setCancelable(false)
                .setPositiveButton("Go to Tracking", (dialog, which) -> {
                    Intent it = new Intent(PaymentActivity.this, TrackingActivity.class);
                    it.putExtra("order_id", orderId);
                    startActivity(it);
                    finish();
                })
                .show();
    }

    // Helper: convert Bitmap → byte[]
    private byte[] bitmapToBytes(Bitmap bitmap) {
        if (bitmap == null) return null;
        ByteArrayOutputStream stream = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream);
        return stream.toByteArray();
    }
}
