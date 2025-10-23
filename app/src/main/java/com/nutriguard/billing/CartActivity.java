
package com.nutriguard.billing;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;

public class CartActivity extends AppCompatActivity implements CartAdapter.OnQtyChange {
    private ArrayList<Product> cart;
    private TextView tvSubtotal, tvSgst, tvCgst, tvTotal;
    private double subtotal, sgst, cgst, total;

    @Override protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        cart = getIntent().getParcelableArrayListExtra("cart");
        if (cart == null) cart = new ArrayList<>();

        RecyclerView rv = findViewById(R.id.rvCart);
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(new CartAdapter(cart, this));

        tvSubtotal = findViewById(R.id.tvSubtotal);
        tvSgst = findViewById(R.id.tvSgst);
        tvCgst = findViewById(R.id.tvCgst);
        tvTotal = findViewById(R.id.tvTotal);
        Button btnCheckout = findViewById(R.id.btnCheckout);

        recalc();
        btnCheckout.setOnClickListener(v -> {
            Intent i = new Intent(this, InvoiceActivity.class);
            i.putParcelableArrayListExtra("cart", cart);
            i.putExtra("subtotal", subtotal);
            i.putExtra("sgst", sgst);
            i.putExtra("cgst", cgst);
            i.putExtra("total", total);
            startActivity(i);
        });
    }

    private void recalc() {
        subtotal = 0;
        sgst = 0;
        cgst = 0;
        total = 0;

        for (Product p : cart) {
            if (p.getQuantity() <= 0) continue; // skip items with zero quantity

            double lineTotal = p.getPrice() * p.getQuantity();
            subtotal += lineTotal;

            // ✅ Apply GST only if NOT "Dried Ripe Banana"
            if (!p.getName().toLowerCase().contains("banana")) {
                sgst += lineTotal * 0.025;
                cgst += lineTotal * 0.025;
            }
        }

        // ✅ Grand total
        total = subtotal + sgst + cgst;

        // ✅ Round off total to nearest rupee
        total = Math.round(total);

        // ✅ Update UI
        tvSubtotal.setText(String.format("₹ %.2f", subtotal));
        tvSgst.setText(String.format("₹ %.2f", sgst));
        tvCgst.setText(String.format("₹ %.2f", cgst));
        tvTotal.setText(String.format("Total  ₹ %.0f", total));
    }


    @Override public void onChanged() { recalc(); }
}
