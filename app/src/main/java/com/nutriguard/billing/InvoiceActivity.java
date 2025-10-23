
package com.nutriguard.billing;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;

public class InvoiceActivity extends AppCompatActivity {
    private ArrayList<Product> cart;
    private double subtotal, sgst, cgst, total;

    @Override protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_invoice);

        cart = getIntent().getParcelableArrayListExtra("cart");
        subtotal = getIntent().getDoubleExtra("subtotal", 0);
        sgst = getIntent().getDoubleExtra("sgst", 0);
        cgst = getIntent().getDoubleExtra("cgst", 0);
        total = getIntent().getDoubleExtra("total", 0);

        TextView tvTotals = findViewById(R.id.tvTotals);
        EditText etCustomer = findViewById(R.id.etCustomer);

        EditText invoiceNo= findViewById(R.id.etInvoiceNo);//new Line

        Button btnPdf = findViewById(R.id.btnPdf);

        String info = String.format("Subtotal: ₹ %.2f\nSGST 2.5%%: ₹ %.2f\nCGST 2.5%%: ₹ %.2f\nTotal: ₹ %.2f",
                subtotal, sgst, cgst, total);
        tvTotals.setText(info);

        btnPdf.setOnClickListener(v -> {
            String customer = etCustomer.getText().toString().trim();
            if (customer.isEmpty()) customer = "Walk-in Customer";

            String invoiceInput = invoiceNo.getText().toString().trim(); // ✅ renamed
            String invoiceNo1; // ✅ the final invoice number we’ll use

            // ✅ If user enters manually, use that value
            if (!invoiceInput.isEmpty()) {
                invoiceNo1 = invoiceInput;
            } else {
                // Otherwise, auto-generate from Prefs
                invoiceNo1 = String.format("%03d", Prefs.nextInvoiceNumber(this));
            }

            PdfGenerator.createInvoice(
                    this,
                    "Nutri Guard",
                    "Kottayam, Kerala – 686561",
                    "32ACWPG1947J1ZB",
                    invoiceNo1,
                    customer,
                    cart,
                    subtotal, sgst, cgst, total
            );
        });
    }
}
