
package com.nutriguard.billing;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.Holder> {
    public interface OnQtyChange { void onChanged(); }
    private final List<Product> data; private final OnQtyChange cb;
    public CartAdapter(List<Product> data, OnQtyChange cb){ this.data=data; this.cb=cb; }

    @NonNull @Override public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_cart, parent, false));
    }
    @Override public void onBindViewHolder(@NonNull Holder h, int pos) {
        Product p = data.get(pos);
        h.name.setText(p.getName());
        h.price.setText(String.format("₹ %.2f", p.getPrice()));
        h.qty.setText(String.valueOf(p.getQuantity()));
        h.plus.setOnClickListener(v -> { p.setQuantity(p.getQuantity()+1); notifyItemChanged(h.getAdapterPosition()); cb.onChanged(); });
        h.minus.setOnClickListener(v -> {
            p.setQuantity(p.getQuantity()-1);
            int position = h.getAdapterPosition();
            if (p.getQuantity()<=0) { data.remove(position); notifyItemRemoved(position); }
            else notifyItemChanged(position);
            cb.onChanged();
        });
        h.lineTotal.setText(String.format("₹ %.2f", p.getPrice()*p.getQuantity()));
    }
    @Override public int getItemCount(){ return data.size(); }

    static class Holder extends RecyclerView.ViewHolder{
        TextView name, price, qty, lineTotal; ImageButton plus, minus;
        Holder(@NonNull View v){ super(v);
            name=v.findViewById(R.id.tvName); price=v.findViewById(R.id.tvPrice); qty=v.findViewById(R.id.tvQty);
            lineTotal=v.findViewById(R.id.tvLineTotal); plus=v.findViewById(R.id.btnPlus); minus=v.findViewById(R.id.btnMinus);
        }
    }
}
