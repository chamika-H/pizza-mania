package com.example.pizzamania;

import android.content.Context;
import android.database.Cursor;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;

public class OrderItemAdapter extends RecyclerView.Adapter<OrderItemAdapter.ViewHolder> {

    private Context context;
    private Cursor cursor;

    public OrderItemAdapter(Context context, Cursor cursor) {
        this.context = context;
        this.cursor = cursor;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_order_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        if (!cursor.moveToPosition(position)) return;

        String name = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.ITEM_NAME));
        String desc = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.ITEM_DESC));
        int qty = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.ITEM_QTY));
        double price = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.ITEM_PRICE));
        int imageRes = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.ITEM_IMAGE));

        holder.tvName.setText(name);
        holder.tvDesc.setText(desc);
        holder.tvQty.setText("Qty: " + qty);
        holder.tvPrice.setText("Price: " + String.format("%.2f", price));
        holder.ivImage.setImageResource(imageRes); // set the pizza image
    }

    @Override
    public int getItemCount() {
        return cursor.getCount();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivImage;
        TextView tvName, tvDesc, tvQty, tvPrice;

        public ViewHolder(View itemView) {
            super(itemView);
            ivImage = itemView.findViewById(R.id.ivItemImage);
            tvName = itemView.findViewById(R.id.tvItemName);
            tvDesc = itemView.findViewById(R.id.tvItemDesc);
            tvQty = itemView.findViewById(R.id.tvItemQty);
            tvPrice = itemView.findViewById(R.id.tvItemPrice);
        }
    }
}
