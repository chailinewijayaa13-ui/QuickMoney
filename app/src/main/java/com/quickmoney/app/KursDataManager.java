package com.quickmoney.app;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class KursDataManager {
    private static final String PREF_NAME = "kurs_prefs";
    private static final String KEY_CURRENCIES = "currencies";

    public static void saveKurs(Context context, String name, String rate) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        Set<String> set = prefs.getStringSet(KEY_CURRENCIES, new HashSet<>());
        Set<String> newSet = new HashSet<>(set);
        
        // Format: NAME|RATE
        // Check if already exists to update
        String toRemove = null;
        for (String s : newSet) {
            if (s.startsWith(name + "|")) {
                toRemove = s;
                break;
            }
        }
        if (toRemove != null) newSet.remove(toRemove);
        
        newSet.add(name + "|" + rate);
        prefs.edit().putStringSet(KEY_CURRENCIES, newSet).apply();
    }

    public static List<KursModel> getKursList(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        Set<String> set = prefs.getStringSet(KEY_CURRENCIES, null);
        
        List<KursModel> list = new ArrayList<>();
        if (set == null) {
            // Default list if empty
            list.add(new KursModel("🇺🇸 USD", "16.200"));
            list.add(new KursModel("🇦🇺 AUD", "10.500"));
            list.add(new KursModel("🇬🇧 GBP", "20.100"));
            list.add(new KursModel("🇪🇺 EUR", "17.800"));
        } else {
            for (String s : set) {
                String[] parts = s.split("\\|");
                if (parts.length == 2) {
                    list.add(new KursModel(parts[0], parts[1]));
                }
            }
        }
        return list;
    }
}