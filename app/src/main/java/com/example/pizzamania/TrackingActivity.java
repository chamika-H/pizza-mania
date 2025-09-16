package com.example.pizzamania;

import android.content.Intent;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.maps.*;
import com.google.android.gms.maps.model.*;

public class TrackingActivity extends AppCompatActivity implements OnMapReadyCallback {

    private long orderId;
    private DatabaseHelper db;

    private TextView tvOrderHeader, tvOrderTotal, tvOrderTime, tvBranch;
    private TextView tvCustomerName, tvCustomerAddress, tvCustomerPhone; // new fields
    private LinearLayout itemsContainer;
    private Button btnViewOrder;

    private GoogleMap map;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tracking);

        orderId = getIntent().getLongExtra("order_id", -1L);
        db = new DatabaseHelper(this);

        tvOrderHeader = findViewById(R.id.tvOrderHeader);
        tvOrderTotal = findViewById(R.id.tvOrderTotal);
        tvOrderTime = findViewById(R.id.tvOrderTime);
        tvBranch = findViewById(R.id.tvBranch);
        tvCustomerName = findViewById(R.id.tvCustomerName);       // new
        tvCustomerAddress = findViewById(R.id.tvCustomerAddress); // new
        tvCustomerPhone = findViewById(R.id.tvCustomerPhone);     // new
        itemsContainer = findViewById(R.id.itemsContainer);
        btnViewOrder = findViewById(R.id.btnViewOrder);

        // Setup Google Map
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }

        loadOrder();
        loadItems();
        loadCustomerDetails(); // new
        updateMapMarker();

        btnViewOrder.setOnClickListener(v -> {
            Intent intent = new Intent(TrackingActivity.this, HistoryActivity.class);
            startActivity(intent);
        });
    }

    private void loadOrder() {
        Cursor c = db.getOrder(orderId);
        if (c.moveToFirst()) {
            String branch = c.getString(c.getColumnIndexOrThrow(DatabaseHelper.ORDER_BRANCH));
            double total = c.getDouble(c.getColumnIndexOrThrow(DatabaseHelper.ORDER_TOTAL));
            String time = c.getString(c.getColumnIndexOrThrow(DatabaseHelper.ORDER_TIME));

            tvOrderHeader.setText("Order #" + orderId);
            tvOrderTotal.setText(String.format("Total: Rs. %.2f", total));
            tvOrderTime.setText("Time: " + time);
            tvBranch.setText("Branch: " + branch);
        }
        c.close();
    }

    private void loadItems() {
        itemsContainer.removeAllViews();
        Cursor items = db.getOrderItems(orderId);
        while (items.moveToNext()) {
            String name = items.getString(items.getColumnIndexOrThrow(DatabaseHelper.ITEM_NAME));
            String desc = items.getString(items.getColumnIndexOrThrow(DatabaseHelper.ITEM_DESC));
            int qty = items.getInt(items.getColumnIndexOrThrow(DatabaseHelper.ITEM_QTY));
            double price = items.getDouble(items.getColumnIndexOrThrow(DatabaseHelper.ITEM_PRICE));
            byte[] imgBytes = items.getBlob(items.getColumnIndexOrThrow(DatabaseHelper.ITEM_IMAGE));

            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setPadding(0, 16, 0, 16);

            ImageView iv = new ImageView(this);
            if (imgBytes != null) {
                Bitmap bmp = BitmapFactory.decodeByteArray(imgBytes, 0, imgBytes.length);
                iv.setImageBitmap(bmp);
            } else {
                iv.setImageResource(R.drawable.pizza_placeholder);
            }
            int dp64 = (int) (64 * getResources().getDisplayMetrics().density);
            LinearLayout.LayoutParams imgLp = new LinearLayout.LayoutParams(dp64, dp64);
            iv.setLayoutParams(imgLp);

            LinearLayout col = new LinearLayout(this);
            col.setOrientation(LinearLayout.VERTICAL);
            col.setPadding(24, 0, 0, 0);
            TextView t1 = new TextView(this);
            t1.setText(name + "  ×" + qty);
            t1.setTextSize(16f);
            TextView t2 = new TextView(this);
            t2.setText(desc);
            TextView t3 = new TextView(this);
            t3.setText(String.format("Rs. %.2f", price));

            col.addView(t1);
            col.addView(t2);
            col.addView(t3);

            row.addView(iv);
            row.addView(col);

            itemsContainer.addView(row);
        }
        items.close();
    }

    // ----------------- Load customer info -----------------
    private void loadCustomerDetails() {
        Cursor c = db.getOrder(orderId);
        if (c.moveToFirst()) {
            long userId = c.getLong(c.getColumnIndexOrThrow(DatabaseHelper.ORDER_USER_ID));
            User user = db.getUserById(userId);
            if (user != null) {
                tvCustomerName.setText("Name: " + user.getUsername());
                tvCustomerAddress.setText("Address: " + user.getAddress());
                tvCustomerPhone.setText("Phone: " + user.getPhone());
            }
        }
        c.close();
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        map = googleMap;
        updateMapMarker();
    }

    private void updateMapMarker() {
        if (map == null || tvBranch.getText() == null) return;
        String branch = tvBranch.getText().toString().replace("Branch: ", "");
        LatLng pos = branchLatLng(branch);
        map.clear();
        map.addMarker(new MarkerOptions().position(pos).title(branch + " Branch"));
        map.moveCamera(CameraUpdateFactory.newLatLngZoom(pos, 13f));
    }

    private LatLng branchLatLng(String b) {
        if ("Colombo".equalsIgnoreCase(b)) return new LatLng(6.9271, 79.8612);
        if ("Galle".equalsIgnoreCase(b)) return new LatLng(6.0535, 80.2210);
        return new LatLng(7.8731, 80.7718); // fallback center of Sri Lanka
    }
}
