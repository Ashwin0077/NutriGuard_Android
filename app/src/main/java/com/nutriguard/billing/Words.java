
package com.nutriguard.billing;

public class Words {
    private static final String[] ONES = {"","one","two","three","four","five","six","seven","eight","nine","ten",
            "eleven","twelve","thirteen","fourteen","fifteen","sixteen","seventeen","eighteen","nineteen"};
    private static final String[] TENS = {"","","twenty","thirty","forty","fifty","sixty","seventy","eighty","ninety"};

    private static String two(int n){
        if(n<20) return ONES[n];
        return TENS[n/10] + (n%10!=0? " " + ONES[n%10]:"");
    }
    private static String three(int n){
        if(n==0) return "";
        if(n<100) return two(n);
        return ONES[n/100] + " hundred" + (n%100!=0? " " + two(n%100):"");
    }

    public static String toIndianRupees(double amount){
        long rupees = Math.round(Math.floor(amount));
        int paise = (int)Math.round((amount - rupees)*100);

        int crore = (int)(rupees/10000000);
        int lakh = (int)((rupees/100000)%100);
        int thousand = (int)((rupees/1000)%100);
        int hundred = (int)(rupees%1000);

        StringBuilder sb = new StringBuilder();
        if(crore>0) sb.append(two(crore)).append(" crore ");
        if(lakh>0) sb.append(two(lakh)).append(" lakh ");
        if(thousand>0) sb.append(two(thousand)).append(" thousand ");
        if(hundred>0) sb.append(three(hundred));

        String res = sb.toString().trim();
        if(res.isEmpty()) res = "zero";

        res = Character.toUpperCase(res.charAt(0)) + res.substring(1) + " rupees";
        if(paise>0) res += " and " + two(paise) + " paise";
        return res + " only";
    }
}
