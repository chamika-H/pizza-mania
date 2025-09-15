/*
package com.example.pizzamania;

import android.Manifest;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.gms.maps.*;
import com.google.android.gms.maps.model.*;

import java.util.ArrayList;
import java.util.List;

public class TrackingActivity extends AppCompatActivity implements OnMapReadyCallback {

    public static final String STATUS_PLACED = "PLACED";
    public static final String STATUS_BAKING = "BAKING";
    public static final String STATUS_DISPATCHED = "DISPATCHED";
    public static final String STATUS_DELIVERED = "DELIVERED";

    private static final int LOCATION_PERMISSION_REQUEST = 1001;

    private long orderId;
    private DatabaseHelper db;

    private TextView tvOrderHeader, tvOrderTotal, tvOrderTime, tvBranch;
    private LinearLayout itemsContainer;
    private TextView stepPlaced, stepBaking, stepDispatched, stepDelivered;
    private Button btnNextStep;

    private String branch;
    private String status;
    private double total;
    private String time;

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
        itemsContainer = findViewById(R.id.itemsContainer);

        stepPlaced = findViewById(R.id.stepPlaced);
        stepBaking = findViewById(R.id.stepBaking);
        stepDispatched = findViewById(R.id.stepDispatched);
        stepDelivered = findViewById(R.id.stepDelivered);
        btnNextStep = findViewById(R.id.btnNextStep);

        // Map setup
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }

        loadOrder();
        loadItems();
        renderStepper();

        btnNextStep.setOnClickListener(v -> {
            String next = nextStatus(status);
            if (next.equals(status)) {
                Toast.makeText(this, "Order already delivered 🎉", Toast.LENGTH_SHORT).show();
                return;
            }
            boolean ok = db.updateOrderStatus(orderId, next);
            if (ok) {
                status = next;
                renderStepper();
                Toast.makeText(this, "Updated to " + status, Toast.LENGTH_SHORT).show();
                updateMapMarker();
            } else {
                Toast.makeText(this, "Failed to update status", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadOrder() {
        Cursor c = db.getOrder(orderId);
        if (c.moveToFirst()) {
            branch = c.getString(c.getColumnIndexOrThrow(DatabaseHelper.ORDER_BRANCH));
            total = c.getDouble(c.getColumnIndexOrThrow(DatabaseHelper.ORDER_TOTAL));
            time = c.getString(c.getColumnIndexOrThrow(DatabaseHelper.ORDER_TIME));
            int idxStatus = c.getColumnIndex(DatabaseHelper.ORDER_STATUS);
            status = (idxStatus >= 0) ? c.getString(idxStatus) : STATUS_PLACED;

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

    private void renderStepper() {
        setStepState(stepPlaced, isReached(STATUS_PLACED));
        setStepState(stepBaking, isReached(STATUS_BAKING));
        setStepState(stepDispatched, isReached(STATUS_DISPATCHED));
        setStepState(stepDelivered, isReached(STATUS_DELIVERED));

        btnNextStep.setText(nextStatus(status).equals(status) ? "Completed" : "Advance Status");
    }

    private boolean isReached(String step) {
        List<String> order = stepOrder();
        return order.indexOf(status) >= order.indexOf(step);
    }

    private String nextStatus(String current) {
        List<String> order = stepOrder();
        int i = order.indexOf(current);
        if (i < 0 || i == order.size() - 1) return current;
        return order.get(i + 1);
    }

    private List<String> stepOrder() {
        ArrayList<String> list = new ArrayList<>();
        list.add(STATUS_PLACED);
        list.add(STATUS_BAKING);
        list.add(STATUS_DISPATCHED);
        list.add(STATUS_DELIVERED);
        return list;
    }

    private void setStepState(TextView tv, boolean reached) {
        tv.setAlpha(reached ? 1f : 0.4f);
        tv.setCompoundDrawablesWithIntrinsicBounds(
                reached ? android.R.drawable.checkbox_on_background : android.R.drawable.checkbox_off_background,
                0, 0, 0
        );
    }

    // Map callback
    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        map = googleMap;
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED &&
                ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
                        != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION},
                    LOCATION_PERMISSION_REQUEST);
        } else {
            updateMapMarker();
        }
    }

    private void updateMapMarker() {
        if (map == null || branch == null) return;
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

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                updateMapMarker();
            } else {
                Toast.makeText(this, "Location permission denied, map may not work correctly", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
*/
package com.example.pizzamania;

import android.Manifest;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.gms.maps.*;
import com.google.android.gms.maps.model.*;

import java.util.ArrayList;
import java.util.List;

public class TrackingActivity extends AppCompatActivity implements OnMapReadyCallback {

    public static final String STATUS_PLACED = "PLACED";
    public static final String STATUS_BAKING = "BAKING";
    public static final String STATUS_DISPATCHED = "DISPATCHED";
    public static final String STATUS_DELIVERED = "DELIVERED";

    private static final int LOCATION_PERMISSION_REQUEST = 1001;

    private long orderId;
    private DatabaseHelper db;

    private TextView tvOrderHeader, tvOrderTotal, tvOrderTime, tvBranch;
    private LinearLayout itemsContainer;

    private ProgressBar orderProgressBar;
    private TextView stepPlaced, stepBaking, stepDispatched, stepDelivered;
    private Button btnNextStep;

    private String branch;
    private String status;
    private double total;
    private String time;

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
        itemsContainer = findViewById(R.id.itemsContainer);

        orderProgressBar = findViewById(R.id.orderProgressBar);


        stepPlaced = findViewById(R.id.stepPlaced);
        stepBaking = findViewById(R.id.stepBaking);
        stepDispatched = findViewById(R.id.stepDispatched);
        stepDelivered = findViewById(R.id.stepDelivered);
        btnNextStep = findViewById(R.id.btnNextStep);

        // Map setup
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }

        loadOrder();
        loadItems();
        renderStepper();

        btnNextStep.setOnClickListener(v -> {
            String next = nextStatus(status);
            if (status != null && status.equals(next)) {
                Toast.makeText(this, "Order already delivered 🎉", Toast.LENGTH_SHORT).show();
                return;
            }
            boolean ok = db.updateOrderStatus(orderId, next);
            if (ok) {
                status = next;
                renderStepper();
                Toast.makeText(this, "Updated to " + status, Toast.LENGTH_SHORT).show();
                updateMapMarker();
            } else {
                Toast.makeText(this, "Failed to update status", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadOrder() {
        Cursor c = db.getOrder(orderId);
        if (c.moveToFirst()) {
            branch = c.getString(c.getColumnIndexOrThrow(DatabaseHelper.ORDER_BRANCH));
            total = c.getDouble(c.getColumnIndexOrThrow(DatabaseHelper.ORDER_TOTAL));
            time = c.getString(c.getColumnIndexOrThrow(DatabaseHelper.ORDER_TIME));

            int idxStatus = c.getColumnIndex(DatabaseHelper.ORDER_STATUS);
            if (idxStatus >= 0) {
                status = c.getString(idxStatus);
            }
            if (status == null) {
                status = STATUS_PLACED; // fallback if DB has null or missing
            }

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

    private void renderStepper() {
        if (status == null) {
            status = STATUS_PLACED; // safety fallback
        }

        setStepState(stepPlaced, isReached(STATUS_PLACED));
        setStepState(stepBaking, isReached(STATUS_BAKING));
        setStepState(stepDispatched, isReached(STATUS_DISPATCHED));
        setStepState(stepDelivered, isReached(STATUS_DELIVERED));

        // Update button text
        btnNextStep.setText(
                status.equals(nextStatus(status)) ? "Completed" : "Advance Status"
        );

        // Update progress bar
        List<String> order = stepOrder();
        int progress = order.indexOf(status);
        orderProgressBar.setProgress(progress);
    }


    private boolean isReached(String step) {
        List<String> order = stepOrder();
        return order.indexOf(status) >= order.indexOf(step);
    }

    private String nextStatus(String current) {
        List<String> order = stepOrder();
        int i = order.indexOf(current);
        if (i < 0 || i == order.size() - 1) return current;
        return order.get(i + 1);
    }

    private List<String> stepOrder() {
        ArrayList<String> list = new ArrayList<>();
        list.add(STATUS_PLACED);
        list.add(STATUS_BAKING);
        list.add(STATUS_DISPATCHED);
        list.add(STATUS_DELIVERED);
        return list;
    }

    private void setStepState(TextView tv, boolean reached) {
        tv.setAlpha(1f); // always visible
        tv.setCompoundDrawablesWithIntrinsicBounds(
                reached ? R.drawable.circle_filled : R.drawable.circle_outline,
                0, 0, 0
        );
    }


    // Map callback
    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        map = googleMap;
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED &&
                ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
                        != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION},
                    LOCATION_PERMISSION_REQUEST);
        } else {
            updateMapMarker();
        }
    }

    private void updateMapMarker() {
        if (map == null || branch == null) return;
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

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                updateMapMarker();
            } else {
                Toast.makeText(this, "Location permission denied, map may not work correctly", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
