package com.example.pizzamania;

import android.content.Context;
import android.database.Cursor;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

public class OrderItemAdapter extends RecyclerView.Adapter<OrderItemAdapter.ViewHolder> {

    private Cursor cursor;
    private Context context;

    public OrderItemAdapter(Context context, Cursor cursor) {
        this.context = context;
        this.cursor = cursor;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_order_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        if (cursor == null || !cursor.moveToPosition(position)) return;

        String name = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.ITEM_NAME));
        String desc = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.ITEM_DESC));
        int qty = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.ITEM_QTY));
        double price = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.ITEM_PRICE));

        holder.tvName.setText(name);
        holder.tvDesc.setText(desc);
        holder.tvQty.setText("Qty: " + qty);
        holder.tvPrice.setText("Price: Rs. " + String.format("%.2f", price));
    }

    @Override
    public int getItemCount() {
        return (cursor != null) ? cursor.getCount() : 0;
    }

    public void closeCursor() {
        if (cursor != null && !cursor.isClosed()) cursor.close();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvDesc, tvQty, tvPrice;

        public ViewHolder(View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvItemName);
            tvDesc = itemView.findViewById(R.id.tvItemDesc);
            tvQty = itemView.findViewById(R.id.tvItemQty);
            tvPrice = itemView.findViewById(R.id.tvItemPrice);
        }
    }
}
