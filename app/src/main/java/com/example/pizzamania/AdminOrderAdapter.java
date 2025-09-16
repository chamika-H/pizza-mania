package com.example.pizzamania;

import android.database.Cursor;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

public class AdminOrderAdapter extends RecyclerView.Adapter<AdminOrderAdapter.OrderViewHolder> {

    private Cursor cursor;
    private OnOrderClickListener listener;

    public interface OnOrderClickListener {
        void onOrderClick(long orderId);
    }

    public AdminOrderAdapter(Cursor cursor, OnOrderClickListener listener) {
        this.cursor = cursor;
        this.listener = listener;
    }

    @Override
    public OrderViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.order_item_admin, parent, false);
        return new OrderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(OrderViewHolder holder, int position) {
        if (!cursor.moveToPosition(position)) return;

        long orderId = cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.ORDER_ID));
        String orderDetails = "Total: $" + cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.ORDER_TOTAL));
        String status = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.ORDER_STATUS));

        holder.tvOrderTitle.setText("Order #" + orderId);
        holder.tvOrderDetails.setText(orderDetails);
        holder.tvOrderStatus.setText(status);

        // Highlight status color
        int color;
        switch (status) {
            case "PLACED":
                color = Color.parseColor("#FF9800"); // Orange
                break;
            case "BAKING":
                color = Color.parseColor("#FFC107"); // Yellow
                break;
            case "DISPATCHED":
                color = Color.parseColor("#03A9F4"); // Blue
                break;
            case "DELIVERED":
                color = Color.parseColor("#4CAF50"); // Green
                break;
            default:
                color = Color.GRAY;
                break;
        }
        holder.tvOrderStatus.setBackgroundColor(color);

        holder.itemView.setOnClickListener(v -> listener.onOrderClick(orderId));
    }

    @Override
    public int getItemCount() {
        return cursor.getCount();
    }

    public static class OrderViewHolder extends RecyclerView.ViewHolder {
        TextView tvOrderTitle, tvOrderDetails, tvOrderStatus;

        public OrderViewHolder(View itemView) {
            super(itemView);
            tvOrderTitle = itemView.findViewById(R.id.tvOrderTitle);
            tvOrderDetails = itemView.findViewById(R.id.tvOrderDetails);
            tvOrderStatus = itemView.findViewById(R.id.tvOrderStatus);
        }
    }
}
