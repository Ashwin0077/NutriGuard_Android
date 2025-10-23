
package com.nutriguard.billing;

import android.os.Parcel;
import android.os.Parcelable;

public class Product implements Parcelable {
    private String name;
    private double price;
    private String unit;
    private int quantity;

    public Product(String name, double price, String unit) {
        this.name = name;
        this.price = price;
        this.unit = unit;
        this.quantity = 0;
    }

    public Product copy() { Product p = new Product(name, price, unit); p.quantity = quantity; return p; }

    protected Product(Parcel in) {
        name = in.readString();
        price = in.readDouble();
        unit = in.readString();
        quantity = in.readInt();
    }
    public static final Creator<Product> CREATOR = new Creator<Product>() {
        public Product createFromParcel(Parcel in) { return new Product(in); }
        public Product[] newArray(int size) { return new Product[size]; }
    };
    public String getName() { return name; }
    public double getPrice() { return price; }
    public String getUnit() { return unit; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int q) { quantity = Math.max(0, q); }
    @Override public int describeContents() { return 0; }
    @Override public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(name); dest.writeDouble(price); dest.writeString(unit); dest.writeInt(quantity);
    }
}
