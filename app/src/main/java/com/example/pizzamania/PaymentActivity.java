package com.example.pizzamania;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.BitmapDrawable;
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

        SharedPreferences prefs = getSharedPreferences("UserSession", MODE_PRIVATE);
        userId = prefs.getLong("user_id", -1);
        totalAmount = getIntent().getDoubleExtra("total_amount", 0);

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

        long orderId = db.insertOrder(userId, Cart.getBranch(), Cart.getTotal(), time);

        for (CartItem item : Cart.getItems()) {
            StringBuilder desc = new StringBuilder()
                    .append("Size: ").append(item.getSize())
                    .append(" | Crust: ").append(item.getCrust());
            if (!item.getToppings().isEmpty()) {
                desc.append(" | Toppings: ").append(String.join(", ", item.getToppings()));
            }

            Bitmap bitmap = null;
            int resId = item.getPizza().getImageResId();
            if (resId != 0) {
                bitmap = BitmapFactory.decodeResource(getResources(), resId);
            }
            byte[] imageBytes = bitmapToBytes(bitmap);

            db.insertOrderItem(
                    orderId,
                    item.getPizza().getName(),
                    desc.toString(),
                    item.getQuantity(),
                    item.getLineTotal(),
                    imageBytes
            );
        }

        String receipt = "ORDER RECEIPT\n\n"
                + "Order ID: " + orderId + "\n"
                + "Branch: " + Cart.getBranch() + "\n"
                + "Date: " + time + "\n"
                + "Payment: " + paymentMethod + "\n\n"
                + "Subtotal: Rs. " + String.format("%.2f", Cart.getSubtotal()) + "\n"
                + "Tax: Rs. " + String.format("%.2f", Cart.getTax()) + "\n"
                + "Delivery: Rs. " + String.format("%.2f", Cart.getDeliveryFee()) + "\n\n"
                + "TOTAL: Rs. " + String.format("%.2f", Cart.getTotal());

        new AlertDialog.Builder(this)
                .setTitle("Payment Successful")
                .setMessage(receipt)
                .setCancelable(false)
                .setPositiveButton("Go to Tracking", (dialog, which) -> {
                    // Start TrackingActivity first
                    Intent it = new Intent(PaymentActivity.this, TrackingActivity.class);
                    it.putExtra("order_id", orderId);
                    startActivity(it);

                    // THEN clear the cart
                    Cart.clear();

                    finish();
                })
                .show();
    }


    private byte[] bitmapToBytes(Bitmap bitmap) {
        if (bitmap == null) return null;
        ByteArrayOutputStream stream = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream);
        return stream.toByteArray();
    }
}