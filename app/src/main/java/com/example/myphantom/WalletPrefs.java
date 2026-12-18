package com.example.myphantom;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.List;

/** Local demo-wallet display values. No real wallet or funds are involved. */
public final class WalletPrefs {
    private static final String PREFS = "editable_demo_wallet";
    private static final String ACCOUNT = "account_name";
    private static final String USERNAME = "username";
    private static final String WELCOME = "welcome_name";
    private static final String ACTIVITY = "activity_rows";
    private static final String[] SYMBOLS = {"BTC", "ETH", "POL", "SOL", "SUI"};
    private final SharedPreferences prefs;

    public WalletPrefs(Context context) {
        prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public String getAccountName() { return prefs.getString(ACCOUNT, "Account 1"); }
    public void setAccountName(String value) { prefs.edit().putString(ACCOUNT, value).apply(); }
    public String getUsername() { return prefs.getString(USERNAME, "@USERNAME-HERE"); }
    public void setUsername(String value) { prefs.edit().putString(USERNAME, value).apply(); }
    public String getWelcomeName() { return prefs.getString(WELCOME, "@ValuedLava90"); }
    public void setWelcomeName(String value) { prefs.edit().putString(WELCOME, value).apply(); }

    public String getTokenAmount(int index) {
        return prefs.getString("amount_" + SYMBOLS[index], "0 " + SYMBOLS[index]);
    }
    public String getTokenValue(int index) {
        return prefs.getString("value_" + SYMBOLS[index], "$0.00");
    }
    public void setToken(int index, String amount, String value) {
        prefs.edit().putString("amount_" + SYMBOLS[index], amount)
                .putString("value_" + SYMBOLS[index], value).apply();
    }
    public static String[] getSymbols() { return SYMBOLS.clone(); }

    public String getActivityText() { return prefs.getString(ACTIVITY, ""); }
    public void setActivityText(String value) { prefs.edit().putString(ACTIVITY, value).apply(); }

    public List<String[]> getActivityRows() {
        List<String[]> rows = new ArrayList<>();
        String raw = getActivityText().trim();
        if (raw.isEmpty()) return rows;
        for (String line : raw.split("\\r?\\n")) {
            String[] fields = line.split("\\s*\\|\\s*", 3);
            if (fields.length == 3 && !fields[0].trim().isEmpty()) {
                rows.add(new String[]{fields[0].trim(), fields[1].trim(), fields[2].trim()});
            }
        }
        return rows;
    }

    public void reset() {
        prefs.edit().clear().apply();
    }
}
