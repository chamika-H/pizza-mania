package com.example.pizzamania;

import android.database.Cursor;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.ViewHolder> {

    private Cursor cursor;
    private OnOrderClickListener listener;

    public interface OnOrderClickListener {
        void onOrderClick(long orderId);
    }

    public OrderAdapter(Cursor cursor, OnOrderClickListener listener) {
        this.cursor = cursor;
        this.listener = listener;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_order, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        if (cursor == null || !cursor.moveToPosition(position)) return;

        long orderId = cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.ORDER_ID));
        String branch = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.ORDER_BRANCH));
        String time = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.ORDER_TIME));
        double total = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.ORDER_TOTAL));
        String status = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.ORDER_STATUS));

        holder.tvBranch.setText("Branch: " + branch);
        holder.tvTime.setText("Time: " + time);
        holder.tvTotal.setText("Total: Rs. " + String.format("%.2f", total));
        holder.tvStatus.setText("Status: " + status);

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onOrderClick(orderId);
        });
    }

    @Override
    public int getItemCount() {
        return (cursor != null) ? cursor.getCount() : 0;
    }

    public void closeCursor() {
        if (cursor != null && !cursor.isClosed()) cursor.close();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvBranch, tvTime, tvTotal, tvStatus;

        public ViewHolder(View itemView) {
            super(itemView);
            tvBranch = itemView.findViewById(R.id.tvBranch);
            tvTime = itemView.findViewById(R.id.tvTime);
            tvTotal = itemView.findViewById(R.id.tvTotal);
            tvStatus = itemView.findViewById(R.id.tvStatus);
        }
    }
}
