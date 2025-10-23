
package com.nutriguard.billing;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageButton;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.Arrays;

public class MainActivity extends AppCompatActivity implements ProductAdapter.OnQtyChange {
    private final ArrayList<Product> products = new ArrayList<>();
    private ProductAdapter adapter;

    @Override protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        products.addAll(Arrays.asList(
                new Product("Kanjimix Veg+ 500g", 228.60, "Bottle"),
                new Product("Kanjimix Veg+ 400g", 190.50, "Bottle"),
                new Product("Kanjimix Veg+ 250g",114.30,"Packet"),
                new Product("Dried Ripe Banana 300g", 300, "Packet"),
                new Product("Dried Ripe Banana 200g", 200, "Packet"),
                new Product("Millet Muesli 400g", 220.98, "Packet"),
                new Product("Millet Muesli 200g",114.30,"Packet"),
                new Product("TwinSpice Garlic & Ginger 100g", 95.23, "Packet"),
                new Product("TwinSpice Garlic & Ginger 80g", 76.19, "Packet"),

                new Product("Jackfruit Pouch 250g", 114.30, "Packet")

                ));

        RecyclerView rv = findViewById(R.id.rvProducts);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ProductAdapter(products, this);
        rv.setAdapter(adapter);

        ImageButton cartBtn = findViewById(R.id.btnCart);
        cartBtn.setOnClickListener(v -> {
            ArrayList<Product> cart = new ArrayList<>();
            for (Product p : products) if (p.getQuantity() > 0) cart.add(p.copy());
            Intent i = new Intent(this, CartActivity.class);
            i.putParcelableArrayListExtra("cart", cart);
            startActivity(i);
        });
    }

    @Override public void onChanged() { }
}
