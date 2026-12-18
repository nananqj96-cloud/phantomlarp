package com.example.myphantom;

import android.graphics.Color;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.math.BigDecimal;

public class Buy extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_buy);
        getWindow().setNavigationBarColor(Color.parseColor("#1C1C1C"));
        ImageView back = findViewById(R.id.back_button_select_token);
        back.setOnClickListener(v -> finish());

        bindDemoBuy(R.id.card_solana, "Solana", "SOL");
        bindDemoBuy(R.id.card_usdc, "USD Coin", "USDC");
        bindDemoBuy(R.id.list_item_ethereum, "Ethereum", "ETH");
        bindDemoBuy(R.id.list_item_sui, "Sui", "SUI");
        bindDemoBuy(R.id.list_item_polygon, "Polygon", "POL");
        bindDemoBuy(R.id.list_item_bitcoin, "Bitcoin", "BTC");

        addBaseOption();
    }

    private void addBaseOption() {
        LinearLayout list = findViewById(R.id.buy_popular_list);
        if (list == null) return;
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(android.view.Gravity.CENTER_VERTICAL);
        row.setPadding(16, 14, 16, 14);
        row.setBackgroundResource(R.drawable.rounded_button_secondary);
        TextView text = new TextView(this);
        text.setText("Base  ·  BASE");
        text.setTextColor(Color.WHITE);
        text.setTextSize(16);
        row.addView(text, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        TextView demo = new TextView(this);
        demo.setText("DEMO");
        demo.setTextColor(Color.LTGRAY);
        row.addView(demo);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = 8;
        list.addView(row, params);
        row.setOnClickListener(v -> showDemoBuyDialog("Base", "BASE"));
    }

    private void bindDemoBuy(int viewId, String name, String symbol) {
        View item = findViewById(viewId);
        if (item != null) item.setOnClickListener(v -> showDemoBuyDialog(name, symbol));
    }

    private void showDemoBuyDialog(String name, String symbol) {
        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        int pad = Math.round(20 * getResources().getDisplayMetrics().density);
        form.setPadding(pad, 0, pad, 0);
        TextView note = new TextView(this);
        note.setText("Demo only — this adds a local balance without charging or transferring funds.");
        form.addView(note);
        EditText quantity = new EditText(this);
        quantity.setHint("Amount of " + symbol + " to add");
        quantity.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        form.addView(quantity);
        new AlertDialog.Builder(this)
                .setTitle("Add demo " + name)
                .setView(form)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Add to demo wallet", (dialog, which) -> {
                    try {
                        BigDecimal amount = new BigDecimal(quantity.getText().toString().trim());
                        if (amount.signum() <= 0) throw new NumberFormatException();
                        WalletPrefs wallet = new WalletPrefs(this);
                        wallet.adjustTokenAmount(symbol, amount);
                        wallet.addActivity("Added " + amount.stripTrailingZeros().toPlainString() + " " + symbol + " (demo)", "No payment or transfer");
                        Toast.makeText(this, "Demo balance updated. No real purchase was made.", Toast.LENGTH_LONG).show();
                    } catch (Exception ignored) {
                        Toast.makeText(this, "Enter a valid amount.", Toast.LENGTH_SHORT).show();
                    }
                })
                .show();
    }
}
