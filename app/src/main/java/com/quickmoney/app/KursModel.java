package com.quickmoney.app;

public class KursModel {
    private String name;
    private String rate;

    public KursModel(String name, String rate) {
        this.name = name;
        this.rate = rate;
    }

    public String getName() { return name; }
    public String getRate() { return rate; }
}