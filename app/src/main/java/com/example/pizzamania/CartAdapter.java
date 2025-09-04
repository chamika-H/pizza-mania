package com.example.pizzamania;

import android.content.Context;
import android.graphics.Bitmap;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.VH> {

    public interface CartChangedListener { void onCartChanged(); }

    private final Context ctx;
    private final List<CartItem> items;
    private final CartChangedListener listener;

    public CartAdapter(Context ctx, List<CartItem> items, CartChangedListener listener) {
        this.ctx = ctx;
        this.items = items;
        this.listener = listener;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(ctx).inflate(R.layout.row_cart_item, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        CartItem it = items.get(pos);

        h.name.setText(it.getPizza().getName());

        StringBuilder opts = new StringBuilder();
        opts.append("Size: ").append(it.getSize()).append(" | ");
        opts.append("Crust: ").append(it.getCrust());
        if (!it.getToppings().isEmpty()) {
            opts.append("\nToppings: ").append(String.join(", ", it.getToppings()));
        }
        h.options.setText(opts.toString());

        h.qty.setText(String.valueOf(it.getQuantity()));
        h.price.setText(String.format("%.2f", it.getLineTotal()));

        // ✅ Show Bitmap image
        Bitmap bitmap = it.getPizza().getImage();
        if (bitmap != null) {
            h.image.setImageBitmap(bitmap);
        } else {
            h.image.setImageResource(R.drawable.pizza_placeholder); // fallback
        }

        h.btnPlus.setOnClickListener(v -> {
            it.setQuantity(it.getQuantity() + 1);
            notifyItemChanged(h.getAdapterPosition());
            if (listener != null) listener.onCartChanged();
        });

        h.btnMinus.setOnClickListener(v -> {
            if (it.getQuantity() > 1) {
                it.setQuantity(it.getQuantity() - 1);
                notifyItemChanged(h.getAdapterPosition());
            } else {
                int index = h.getAdapterPosition();
                Cart.removeAt(index);
                notifyItemRemoved(index);
            }
            if (listener != null) listener.onCartChanged();
        });

        h.btnRemove.setOnClickListener(v -> {
            int index = h.getAdapterPosition();
            Cart.removeAt(index);
            notifyItemRemoved(index);
            if (listener != null) listener.onCartChanged();
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        ImageView image;
        TextView name, options, price, qty;
        ImageButton btnMinus, btnPlus, btnRemove;

        VH(@NonNull View v) {
            super(v);
            image = v.findViewById(R.id.itemImage);
            name = v.findViewById(R.id.itemName);
            options = v.findViewById(R.id.itemOptions);
            price = v.findViewById(R.id.itemPrice);
            qty = v.findViewById(R.id.itemQty);
            btnMinus = v.findViewById(R.id.btnMinus);
            btnPlus = v.findViewById(R.id.btnPlus);
            btnRemove = v.findViewById(R.id.btnRemove);
        }
    }
}
