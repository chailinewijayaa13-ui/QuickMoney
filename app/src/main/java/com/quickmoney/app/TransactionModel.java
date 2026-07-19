package com.quickmoney.app;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class TransactionModel {
    private String type;
    private String nominal;
    private String total;
    private String time;

    public TransactionModel(String type, String nominal, String total, String time) {
        this.type = type;
        this.nominal = nominal;
        this.total = total;
        this.time = time;
    }

    public String getType() { return type; }
    public String getNominal() { return nominal; }
    
    public String getTotal() { 
        try {
            long val = Long.parseLong(total);
            return String.format(Locale.getDefault(), "Rp %,d", val).replace(",", ".");
        } catch (Exception e) {
            return "Rp " + total; 
        }
    }

    public String total_raw() { return total; }
    public String time_raw() { return time; }

    public String getFormattedTime() {
        try {
            long t = Long.parseLong(time);
            return new SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault()).format(new Date(t));
        } catch (Exception e) {
            return time;
        }
    }
}