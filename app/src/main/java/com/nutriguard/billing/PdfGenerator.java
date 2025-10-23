
package com.nutriguard.billing;

import android.content.ContentValues;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.os.Environment;
import android.provider.MediaStore;
import android.widget.Toast;
import java.io.OutputStream;
import java.time.LocalDate;
import java.util.List;

public class PdfGenerator {

    public static void createInvoice(Context ctx,
                                     String business, String address, String gstin,
                                     String invoiceNo, String customer,
                                     List<Product> items,
                                     double subtotal, double sgst, double cgst, double total) {

        PdfDocument pdf = new PdfDocument();
        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(595, 842, 1).create(); // A4
        PdfDocument.Page page = pdf.startPage(pageInfo);
        Canvas c = page.getCanvas();

        Paint title = new Paint(); title.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD)); title.setTextSize(20);
        Paint small = new Paint(); small.setTextSize(12);
        Paint bold = new Paint(); bold.setTextSize(12); bold.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));

        int y = 40;

        // Logo (drawable/logo.png). It's okay if not found.
        try {
            Bitmap logo = BitmapFactory.decodeResource(ctx.getResources(), R.drawable.logo);
            if (logo != null) {
                int logoWidth = 120;
                int logoHeight = 120;
                Bitmap scaled = Bitmap.createScaledBitmap(logo, logoWidth, logoHeight, true);

                // Center logo horizontally on A4 (595px width)
                int xCenter = (595 - logoWidth) / 2;
                c.drawBitmap(scaled, xCenter, 30, null);
            }
        } catch (Exception ignored){}

        y=180;
        c.drawText(business, 230, y, title); y += 18;
        c.drawText(address, 230, y, small); y += 16;
        c.drawText("GSTIN: " + gstin, 230, y, small); y += 24;
        y=y+20;

        c.drawText("Invoice No: " + invoiceNo, 40, y, small);
        c.drawText("Date: " + LocalDate.now(), 420, y, small); y += 18;
        c.drawText("Billed To: " + customer, 40, y, small); y += 22;

        // Table header

        c.drawText("Sl", 30, y, bold);
        c.drawText("Description", 60, y, bold);
        c.drawText("Qty", 270, y, bold);
        c.drawText("Rate", 310, y, bold);
        c.drawText("CGST", 370, y, bold);
        c.drawText("SGST", 430, y, bold);
        c.drawText("Total", 500, y, bold);
        y += 12;
        c.drawLine(30, y, 555, y, small);
        y += 16;

        int sl = 1;
        double totalSgst = 0;
        double totalCgst = 0;
        double totalOverall = 0;


        // Table Content
        for (Product p : items) {
            if (p.getQuantity() <= 0) continue;

            double rate = p.getPrice();
            double lineTotal = rate * p.getQuantity();
            double cgst1 = 0;
            double sgst1 = 0;
            if (!p.getName().toLowerCase().startsWith("dried ripe banana")) {
                cgst1 = lineTotal * 0.025;
                sgst1 = lineTotal * 0.025;
            }
            double total1 = Math.round(lineTotal + cgst1 + sgst1);

            c.drawText(String.valueOf(sl++), 30, y, small);
            c.drawText(p.getName(), 60, y, small);
            c.drawText(String.valueOf(p.getQuantity()), 270, y, small);
            c.drawText(String.format("₹ %.2f", rate), 310, y, small);
            c.drawText(String.format("%.2f", cgst1), 370, y, small);
            c.drawText(String.format("%.2f", sgst1), 430, y, small);
            c.drawText(String.format("₹ %.0f", total1), 500, y, small);


            y += 16;
            totalSgst += sgst1;
            totalCgst += cgst1;
            totalOverall += total1;
        }

      //  y += 10; c.drawLine(320, y, 555, y, small); y += 18;
        //c.drawText("Subtotal:", 360, y, bold); c.drawText(String.format("₹ %.2f", subtotal), 490, y, small); y += 18;
        //c.drawText("SGST (2.5%):", 360, y, bold); c.drawText(String.format("₹ %.2f", sgst), 490, y, small); y += 18;
        //c.drawText("CGST (2.5%):", 360, y, bold); c.drawText(String.format("₹ %.2f", cgst), 490, y, small); y += 18;
        c.drawLine(320, y, 555, y, small); y += 18;
        title.setTextSize(16);
        c.drawText("Total: ₹ " + String.format("%.2f", totalOverall), 360, y, title); y += 40;

        small.setTextAlign(Paint.Align.LEFT);
        c.drawText("Amount in words: " + Words.toIndianRupees(totalOverall), 40, y, small); y += 40;
        c.drawText("For " + business, 420, y, small); y += 50;
        c.drawText("Authorised Signatory", 420, y, small);

        pdf.finishPage(page);

        try {
            String filename = "Invoice_" + invoiceNo + ".pdf";
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
                // Android 10 and above → Use MediaStore
                ContentValues values = new ContentValues();
                values.put(MediaStore.Downloads.DISPLAY_NAME, filename);
                values.put(MediaStore.Downloads.MIME_TYPE, "application/pdf");
                Uri uri = ctx.getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
                OutputStream os = ctx.getContentResolver().openOutputStream(uri);
                pdf.writeTo(os);
                os.close();
                Toast.makeText(ctx, "Saved to Downloads/" + filename, Toast.LENGTH_LONG).show();

            } else {
                // Older Android → Use legacy external storage
                java.io.File downloads = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                java.io.File file = new java.io.File(downloads, filename);
                java.io.FileOutputStream os = new java.io.FileOutputStream(file);
                pdf.writeTo(os);
                os.close();
                Toast.makeText(ctx, "Saved to " + file.getAbsolutePath(), Toast.LENGTH_LONG).show();
            }
        } catch (Exception e) {
            Toast.makeText(ctx, "Failed to save PDF: " + e.getMessage(), Toast.LENGTH_LONG).show();
        } finally {
            pdf.close();
        }
    }
}
