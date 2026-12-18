package com.example.myphantom;

import android.content.Context;
import android.content.SharedPreferences;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/** Local-only editable values for this non-custodial demo UI. */
public final class WalletPrefs {
    private static final String PREFS = "editable_demo_wallet";
    private static final String ACCOUNT = "account_name";
    private static final String USERNAME = "username";
    private static final String WELCOME = "welcome_name";
    private static final String ACTIVITY = "activity_rows";
    private static final String[] SYMBOLS = {"BTC", "ETH", "BASE", "POL", "SOL", "SUI", "USDC"};
    private static final String[] NAMES = {"Bitcoin", "Ethereum", "Base", "Polygon", "Solana", "Sui", "USD Coin"};
    // Fixed illustrative prices for the demo UI only. No live price feed or funds are used.
    private static final String[] DEMO_PRICES = {"100000", "3000", "1", "0.5", "150", "3", "1"};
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

    public static String[] getSymbols() { return SYMBOLS.clone(); }
    public static String[] getNames() { return NAMES.clone(); }
    public static int getIndex(String symbol) {
        for (int i = 0; i < SYMBOLS.length; i++) if (SYMBOLS[i].equalsIgnoreCase(symbol)) return i;
        return -1;
    }

    public String getTokenQuantity(String symbol) {
        int index = getIndex(symbol);
        if (index < 0) return "0";
        String value = prefs.getString("amount_" + SYMBOLS[index], "0");
        // Accept balance strings written by older editor builds, e.g. "999 BTC".
        value = value.replaceAll("(?i)\\s*" + SYMBOLS[index] + "\\s*", "").replace(",", "").trim();
        try { return new BigDecimal(value.isEmpty() ? "0" : value).stripTrailingZeros().toPlainString(); }
        catch (NumberFormatException ignored) { return "0"; }
    }

    public String getTokenAmount(int index) {
        String symbol = SYMBOLS[index];
        return getTokenQuantity(symbol) + " " + symbol;
    }

    public boolean setTokenAmount(String symbol, String quantity) {
        int index = getIndex(symbol);
        if (index < 0) return false;
        try {
            BigDecimal amount = new BigDecimal(quantity.trim().replace(",", ""));
            if (amount.signum() < 0) return false;
            prefs.edit().putString("amount_" + SYMBOLS[index], amount.stripTrailingZeros().toPlainString()).apply();
            return true;
        } catch (Exception ignored) { return false; }
    }

    public boolean adjustTokenAmount(String symbol, BigDecimal delta) {
        int index = getIndex(symbol);
        if (index < 0) return false;
        BigDecimal updated = new BigDecimal(getTokenQuantity(symbol)).add(delta);
        if (updated.signum() < 0) return false;
        return setTokenAmount(symbol, updated.toPlainString());
    }

    public String getTokenValue(int index) {
        String symbol = SYMBOLS[index];
        BigDecimal value = new BigDecimal(getTokenQuantity(symbol))
                .multiply(new BigDecimal(DEMO_PRICES[index])).setScale(2, RoundingMode.HALF_UP);
        return NumberFormat.getCurrencyInstance(Locale.US).format(value);
    }

    public String getTokenUnitPrice(int index) {
        return NumberFormat.getCurrencyInstance(Locale.US).format(new BigDecimal(DEMO_PRICES[index]));
    }

    public BigDecimal getDemoUnitPrice(String symbol) {
        int index = getIndex(symbol);
        return index < 0 ? BigDecimal.ZERO : new BigDecimal(DEMO_PRICES[index]);
    }

    /** Kept for compatibility with callers from the earlier editor. */
    public String getTokenValue(String symbol) {
        int index = getIndex(symbol);
        return index < 0 ? "$0.00" : getTokenValue(index);
    }

    public void setToken(int index, String amount, String ignoredValue) {
        String symbol = SYMBOLS[index];
        String clean = amount.replaceAll("(?i)\\s*" + symbol + "\\s*", "").trim();
        setTokenAmount(symbol, clean.isEmpty() ? "0" : clean);
    }

    public String getActivityText() { return prefs.getString(ACTIVITY, ""); }
    public void setActivityText(String value) { prefs.edit().putString(ACTIVITY, value).apply(); }

    public void addActivity(String title, String subtitle) {
        String time = new SimpleDateFormat("MMM d, yyyy · h:mm a", Locale.getDefault()).format(new Date());
        String newLine = title + " | " + subtitle.replace("|", " ") + " | " + time;
        String current = getActivityText().trim();
        setActivityText(current.isEmpty() ? newLine : newLine + "\n" + current);
    }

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

    public void reset() { prefs.edit().clear().apply(); }
}
