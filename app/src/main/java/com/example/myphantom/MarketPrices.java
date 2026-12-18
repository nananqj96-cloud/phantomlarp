package com.example.myphantom;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Fetches public USD spot quotes; cached quotes are never replaced with made-up values. */
public final class MarketPrices {
    private static final long REFRESH_INTERVAL_MS = 60_000L;
    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final String API_URL = "https://api.coingecko.com/api/v3/simple/price"
            + "?ids=bitcoin,ethereum,polygon-ecosystem-token,solana,sui,usd-coin"
            + "&vs_currencies=usd&include_last_updated_at=true&include_24hr_change=true";

    private MarketPrices() { }

    public static void refresh(Context context, Runnable onComplete) {
        Context appContext = context.getApplicationContext();
        WalletPrefs wallet = new WalletPrefs(appContext);
        long now = System.currentTimeMillis();
        if (now - wallet.getPriceLastAttempt() < REFRESH_INTERVAL_MS) {
            if (onComplete != null) MAIN.post(onComplete);
            return;
        }
        wallet.setPriceLastAttempt(now);
        EXECUTOR.execute(() -> {
            HttpURLConnection connection = null;
            try {
                connection = (HttpURLConnection) new URL(API_URL).openConnection();
                connection.setRequestMethod("GET");
                connection.setConnectTimeout(10_000);
                connection.setReadTimeout(10_000);
                connection.setRequestProperty("Accept", "application/json");
                connection.setRequestProperty("User-Agent", "LedgerLive-Demo-Android/1.0");
                int status = connection.getResponseCode();
                if (status != HttpURLConnection.HTTP_OK) throw new IllegalStateException("Price service HTTP " + status);
                StringBuilder body = new StringBuilder();
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8))) {
                    String line;
                    while ((line = reader.readLine()) != null) body.append(line);
                }
                JSONObject root = new JSONObject(body.toString());
                save(wallet, root, "bitcoin", "BTC");
                save(wallet, root, "ethereum", "ETH");
                save(wallet, root, "ethereum", "BASE"); // Base's native asset is ETH.
                save(wallet, root, "polygon-ecosystem-token", "POL");
                save(wallet, root, "solana", "SOL");
                save(wallet, root, "sui", "SUI");
                save(wallet, root, "usd-coin", "USDC");
                wallet.setPriceUpdatedAt(System.currentTimeMillis());
            } catch (Exception ignored) {
                // Keep the last successfully fetched quote, if any; never substitute a fixed estimate.
            } finally {
                if (connection != null) connection.disconnect();
                if (onComplete != null) MAIN.post(onComplete);
            }
        });
    }

    private static void save(WalletPrefs wallet, JSONObject root, String coinId, String symbol) {
        JSONObject coin = root.optJSONObject(coinId);
        if (coin == null) return;
        double price = coin.optDouble("usd", Double.NaN);
        if (Double.isFinite(price) && price > 0) wallet.setMarketPrice(symbol, Double.toString(price));
        double change = coin.optDouble("usd_24h_change", Double.NaN);
        if (Double.isFinite(change)) wallet.setMarketChange(symbol, Double.toString(change));
    }
}
