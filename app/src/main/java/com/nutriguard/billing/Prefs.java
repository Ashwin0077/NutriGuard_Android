
package com.nutriguard.billing;

import android.content.Context;
import android.content.SharedPreferences;

public class Prefs {
    private static final String P = "ng_prefs";
    public static int nextInvoiceNumber(Context ctx){
        SharedPreferences sp = ctx.getSharedPreferences(P, Context.MODE_PRIVATE);
        int next = sp.getInt("inv_no", 70);
        sp.edit().putInt("inv_no", next+1).apply();
        return next;
    }
}
