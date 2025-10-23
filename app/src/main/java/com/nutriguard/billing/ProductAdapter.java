
package com.nutriguard.billing;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.Holder> {
    public interface OnQtyChange { void onChanged(); }
    private final List<Product> data; private final OnQtyChange cb;
    public ProductAdapter(List<Product> data, OnQtyChange cb){ this.data=data; this.cb=cb; }

    @NonNull @Override public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_product, parent, false));
    }
    @Override public void onBindViewHolder(@NonNull Holder h, int pos) {
        Product p = data.get(pos);
        h.name.setText(p.getName());
        h.price.setText(String.format("₹ %.2f / %s", p.getPrice(), p.getUnit()));
        h.qty.setText(String.valueOf(p.getQuantity()));
        h.plus.setOnClickListener(v -> { p.setQuantity(p.getQuantity()+1); h.qty.setText(""+p.getQuantity()); cb.onChanged(); });
        h.minus.setOnClickListener(v -> { p.setQuantity(p.getQuantity()-1); h.qty.setText(""+p.getQuantity()); cb.onChanged(); });
    }
    @Override public int getItemCount(){ return data.size(); }

    static class Holder extends RecyclerView.ViewHolder{
        TextView name, price, qty; ImageButton plus, minus;
        Holder(@NonNull View v){ super(v);
            name=v.findViewById(R.id.tvName); price=v.findViewById(R.id.tvPrice); qty=v.findViewById(R.id.tvQty);
            plus=v.findViewById(R.id.btnPlus); minus=v.findViewById(R.id.btnMinus);
        }
    }
}
