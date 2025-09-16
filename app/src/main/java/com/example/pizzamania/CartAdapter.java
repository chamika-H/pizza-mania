package com.example.pizzamania;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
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

        // ✅ Load image (handle database pizza or default drawable)
        if (it.getPizza().getDbImage() != null && it.getPizza().getDbImage().length > 0) {
            Bitmap bitmap = BitmapFactory.decodeByteArray(it.getPizza().getDbImage(), 0, it.getPizza().getDbImage().length);
            h.image.setImageBitmap(bitmap);
        } else {
            int imageResId = it.getPizza().getImageResId();
            h.image.setImageResource(imageResId != 0 ? imageResId : R.drawable.pizza_placeholder);
        }

        // Plus button
        h.btnPlus.setOnClickListener(v -> {
            int index = h.getAdapterPosition();
            if (index == RecyclerView.NO_POSITION) return;

            CartItem current = items.get(index);
            current.setQuantity(current.getQuantity() + 1);
            notifyItemChanged(index);
            if (listener != null) listener.onCartChanged();
        });

        // Minus button
        h.btnMinus.setOnClickListener(v -> {
            int index = h.getAdapterPosition();
            if (index == RecyclerView.NO_POSITION || index >= items.size()) return;

            CartItem current = items.get(index);
            if (current.getQuantity() > 1) {
                current.setQuantity(current.getQuantity() - 1);
                notifyItemChanged(index);
            } else {
                if (index >= 0 && index < items.size()) {
                    Cart.removeAt(index);
                    items.remove(index);
                    notifyItemRemoved(index);
                }
            }
            if (listener != null) listener.onCartChanged();
        });

        // Remove button
        h.btnRemove.setOnClickListener(v -> {
            int index = h.getAdapterPosition();
            if (index == RecyclerView.NO_POSITION || index >= items.size()) return;

            if (index >= 0 && index < items.size()) {
                Cart.removeAt(index);
                items.remove(index);
                notifyItemRemoved(index);
            }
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
