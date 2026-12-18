package com.example.myphantom;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class BuyWithSol extends AppCompatActivity {
    private final StringBuilder usdAmount = new StringBuilder();
    private TextView usdDisplay;
    private TextView solDisplay;
    private BigDecimal solPrice;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_buy_with_sol);
        Window window = getWindow();
        window.setNavigationBarColor(Color.parseColor("#1C1C1C"));
        solPrice = new WalletPrefs(this).getMarketPrice("SOL");
        MarketPrices.refresh(this, () -> {
            solPrice = new WalletPrefs(this).getMarketPrice("SOL");
            updateDisplays();
        });
        usdDisplay = findViewById(R.id.display_amount_usd);
        solDisplay = findViewById(R.id.display_amount_sol);
        ImageView back = findViewById(R.id.back_button_buy_sol);
        back.setOnClickListener(v -> finish());

        bindAmountButton(R.id.btn_amount_25, "25");
        bindAmountButton(R.id.btn_amount_50, "50");
        bindAmountButton(R.id.btn_amount_100, "100");
        bindKey(R.id.key_0, "0");
        bindKey(R.id.key_1, "1");
        bindKey(R.id.key_2, "2");
        bindKey(R.id.key_3, "3");
        bindKey(R.id.key_4, "4");
        bindKey(R.id.key_5, "5");
        bindKey(R.id.key_6, "6");
        bindKey(R.id.key_7, "7");
        bindKey(R.id.key_8, "8");
        bindKey(R.id.key_9, "9");
        bindKey(R.id.key_dot, ".");
        findViewById(R.id.key_backspace).setOnClickListener(v -> {
            if (usdAmount.length() > 0) usdAmount.deleteCharAt(usdAmount.length() - 1);
            updateDisplays();
        });
        Button addSol = findViewById(R.id.add_demo_sol_button);
        addSol.setOnClickListener(v -> applyLocalSolBalance());
        updateDisplays();
    }

    private void bindAmountButton(int id, String amount) {
        Button button = findViewById(id);
        button.setOnClickListener(v -> {
            usdAmount.setLength(0);
            usdAmount.append(amount);
            updateDisplays();
        });
    }

    private void bindKey(int id, String key) {
        findViewById(id).setOnClickListener(v -> {
            if (".".equals(key) && usdAmount.toString().contains(".")) return;
            if (usdAmount.length() < 12) usdAmount.append(key);
            updateDisplays();
        });
    }

    private BigDecimal readUsd() {
        try { return new BigDecimal(usdAmount.length() == 0 ? "0" : usdAmount.toString()); }
        catch (NumberFormatException ignored) { return BigDecimal.ZERO; }
    }

    private void updateDisplays() {
        BigDecimal usd = readUsd();
        usdDisplay.setText("$" + usd.stripTrailingZeros().toPlainString());
        if (solPrice.signum() <= 0) {
            solDisplay.setText("Current SOL price unavailable");
        } else {
            BigDecimal sol = usd.divide(solPrice, 8, RoundingMode.DOWN).stripTrailingZeros();
            solDisplay.setText(sol.toPlainString() + " SOL · at " + new WalletPrefs(this).getTokenUnitPrice(WalletPrefs.getIndex("SOL")));
        }
    }

    private void applyLocalSolBalance() {
        BigDecimal usd = readUsd();
        if (usd.signum() <= 0 || solPrice.signum() <= 0) {
            Toast.makeText(this, "Enter an amount above zero.", Toast.LENGTH_SHORT).show();
            return;
        }
        BigDecimal sol = usd.divide(solPrice, 8, RoundingMode.DOWN).stripTrailingZeros();
        WalletPrefs wallet = new WalletPrefs(this);
        wallet.adjustTokenAmount("SOL", sol);
        wallet.addActivity("Local balance +" + sol.toPlainString() + " SOL", "No purchase or transfer was made");
        Toast.makeText(this, "Displayed SOL balance updated; no payment was made.", Toast.LENGTH_LONG).show();
        finish();
    }
}
