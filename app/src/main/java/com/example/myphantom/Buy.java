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
        text.setText("Ethereum on Base  ·  ETH (Base)");
        text.setTextColor(Color.WHITE);
        text.setTextSize(16);
        row.addView(text, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        TextView asset = new TextView(this);
        asset.setText("ETH");
        asset.setTextColor(Color.LTGRAY);
        row.addView(asset);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = 8;
        list.addView(row, params);
        row.setOnClickListener(v -> showDemoBuyDialog("Ethereum on Base", "BASE"));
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
        note.setText("This changes only the balance displayed in this app. No payment or blockchain transfer occurs.");
        form.addView(note);
        EditText quantity = new EditText(this);
        quantity.setHint("Amount of " + symbol + " to add");
        quantity.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        form.addView(quantity);
        new AlertDialog.Builder(this)
                .setTitle("Add " + name + " balance")
                .setView(form)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Update displayed balance", (dialog, which) -> {
                    try {
                        BigDecimal amount = new BigDecimal(quantity.getText().toString().trim());
                        if (amount.signum() <= 0) throw new NumberFormatException();
                        WalletPrefs wallet = new WalletPrefs(this);
                        wallet.adjustTokenAmount(symbol, amount);
                        wallet.addActivity("Local balance +" + amount.stripTrailingZeros().toPlainString() + " " + WalletPrefs.getDisplaySymbol(symbol), "No purchase or transfer was made");
                        Toast.makeText(this, "Displayed balance updated; no payment was made.", Toast.LENGTH_LONG).show();
                    } catch (Exception ignored) {
                        Toast.makeText(this, "Enter a valid amount.", Toast.LENGTH_SHORT).show();
                    }
                })
                .show();
    }
}
