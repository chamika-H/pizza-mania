package com.example.pizzamania;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class PizzaAdapter extends RecyclerView.Adapter<PizzaAdapter.PizzaViewHolder> {

    private final Context context;
    private final List<Pizza> items;
    private final List<Pizza> fullList;
    private final CartUpdateListener listener; // notify cart updates
    private OnBuyClickListener onBuyClickListener; // new listener for details page

    public PizzaAdapter(Context context, List<Pizza> items, CartUpdateListener listener) {
        this.context = context;
        this.items = items;
        this.fullList = new ArrayList<>(items);
        this.listener = listener;
    }

    @NonNull
    @Override
    public PizzaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.pizza_item, parent, false);
        return new PizzaViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull PizzaViewHolder holder, int position) {
        Pizza p = items.get(position);
        holder.name.setText(p.getName());
        holder.desc.setText(p.getDescription());
        holder.price.setText("Rs." + String.format("%.2f", p.getPrice()));
        holder.image.setImageResource(p.getImageResId());

        // Add to cart
        holder.buy.setOnClickListener(v -> {
            // Only trigger the listener to open PizzaDetailsActivity
            if (onBuyClickListener != null) {
                onBuyClickListener.onBuyClick(holder.getAdapterPosition());
            }
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    // Filter function for search bar
    public void filter(String query) {
        items.clear();
        if (query == null || query.trim().isEmpty()) {
            items.addAll(fullList);
        } else {
            String q = query.toLowerCase();
            for (Pizza p : fullList) {
                if (p.getName().toLowerCase().contains(q) ||
                        p.getDescription().toLowerCase().contains(q)) {
                    items.add(p);
                }
            }
        }
        notifyDataSetChanged();
    }

    public Pizza getItem(int position) {
        return items.get(position);
    }

    // Listener interface for Buy button click
    public interface OnBuyClickListener {
        void onBuyClick(int position);
    }

    public void setOnBuyClickListener(OnBuyClickListener listener) {
        this.onBuyClickListener = listener;
    }

    static class PizzaViewHolder extends RecyclerView.ViewHolder {
        ImageView image;
        TextView name, desc, price;
        Button buy;

        PizzaViewHolder(@NonNull View itemView) {
            super(itemView);
            image = itemView.findViewById(R.id.pizzaImage);
            name = itemView.findViewById(R.id.pizzaName);
            desc = itemView.findViewById(R.id.pizzaDesc);
            price = itemView.findViewById(R.id.pizzaPrice);
            buy = itemView.findViewById(R.id.btnBuy);
        }
    }
}