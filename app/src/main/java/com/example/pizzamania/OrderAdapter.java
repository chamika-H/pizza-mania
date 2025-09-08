package com.example.pizzamania;

import android.database.Cursor;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.OrderViewHolder> {

    private Cursor cursor;
    private OnOrderClickListener listener;

    public interface OnOrderClickListener {
        void onOrderClick(long orderId);
    }

    public OrderAdapter(Cursor cursor, OnOrderClickListener listener) {
        this.cursor = cursor;
        this.listener = listener;
    }

    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_order, parent, false);
        return new OrderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        if (!cursor.moveToPosition(position)) return;

        long orderId = cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.ORDER_ID));
        String branch = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.ORDER_BRANCH));
        double total = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.ORDER_TOTAL));
        String time = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.ORDER_TIME));
        String status = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.ORDER_STATUS));

        holder.tvOrderId.setText("Order #" + orderId);
        holder.tvBranch.setText("Branch: " + branch);
        holder.tvTotal.setText(String.format("Rs. %.2f", total));
        holder.tvStatus.setText("Status: " + status);
        holder.tvTime.setText("Time: " + time);

        holder.itemView.setOnClickListener(v -> listener.onOrderClick(orderId));
    }

    @Override
    public int getItemCount() {
        return cursor == null ? 0 : cursor.getCount();
    }

    public static class OrderViewHolder extends RecyclerView.ViewHolder {
        TextView tvOrderId, tvBranch, tvTotal, tvStatus, tvTime;

        public OrderViewHolder(@NonNull View itemView) {
            super(itemView);
            tvOrderId = itemView.findViewById(R.id.tvOrderId);
            tvBranch = itemView.findViewById(R.id.tvBranch);
            tvTotal = itemView.findViewById(R.id.tvTotal);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvTime = itemView.findViewById(R.id.tvTime);
        }
    }
}