package com.example.myphantom;

import android.graphics.Color;
import android.os.Bundle;
import android.text.InputType;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

/** Hidden editor for the static demo wallet UI. */
public class EditWallet extends AppCompatActivity {
    private final EditText[] tokenAmounts = new EditText[5];
    private final EditText[] tokenValues = new EditText[5];
    private EditText accountName;
    private EditText username;
    private EditText welcomeName;
    private EditText activityRows;
    private WalletPrefs prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = new WalletPrefs(this);
        getWindow().setNavigationBarColor(Color.rgb(28, 28, 28));
        getWindow().setStatusBarColor(Color.rgb(18, 18, 18));

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(Color.rgb(18, 18, 18));
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(20), dp(18), dp(20), dp(28));
        scroll.addView(page);

        TextView title = label("Edit Wallet", 24, true);
        page.addView(title, matchWrap());
        TextView note = label("Demo display settings · saved on this device", 13, false);
        note.setTextColor(Color.LTGRAY);
        addGap(page, 6);
        page.addView(note, matchWrap());

        addSection(page, "ACCOUNT");
        accountName = addField(page, "Account name", prefs.getAccountName(), false);
        username = addField(page, "Username / handle", prefs.getUsername(), false);
        welcomeName = addField(page, "Welcome name", prefs.getWelcomeName(), false);

        addSection(page, "TOKEN BALANCES & VALUES");
        String[] symbols = WalletPrefs.getSymbols();
        for (int i = 0; i < symbols.length; i++) {
            tokenAmounts[i] = addField(page, symbols[i] + " amount", prefs.getTokenAmount(i).replace(" " + symbols[i], ""), true);
            tokenValues[i] = addField(page, symbols[i] + " displayed value", prefs.getTokenValue(i).replace("$", ""), true);
        }

        addSection(page, "RECENT ACTIVITY");
        TextView help = label("One row per line: Title | Subtitle | Timestamp. Leave blank for no activity.", 13, false);
        help.setTextColor(Color.LTGRAY);
        page.addView(help, matchWrap());
        activityRows = addField(page, "Activity rows", prefs.getActivityText(), false);
        activityRows.setMinLines(4);
        activityRows.setGravity(android.view.Gravity.TOP | android.view.Gravity.START);

        Button save = button("Save changes");
        save.setOnClickListener(v -> saveAndClose());
        page.addView(save, matchWidth());
        Button reset = button("Reset to defaults");
        reset.setOnClickListener(v -> {
            prefs.reset();
            Toast.makeText(this, "Demo wallet reset", Toast.LENGTH_SHORT).show();
            finish();
        });
        LinearLayout.LayoutParams resetParams = matchWidth();
        resetParams.topMargin = dp(10);
        page.addView(reset, resetParams);

        setContentView(scroll);
    }

    private void saveAndClose() {
        prefs.setAccountName(accountName.getText().toString().trim());
        prefs.setUsername(username.getText().toString().trim());
        prefs.setWelcomeName(welcomeName.getText().toString().trim());
        for (int i = 0; i < tokenAmounts.length; i++) {
            String amount = tokenAmounts[i].getText().toString().trim();
            String value = tokenValues[i].getText().toString().trim();
            String symbol = WalletPrefs.getSymbols()[i];
            if (!amount.isEmpty() && !amount.toUpperCase().contains(symbol)) amount += " " + symbol;
            if (!value.isEmpty() && !value.startsWith("$")) value = "$" + value;
            prefs.setToken(i, amount, value);
        }
        prefs.setActivityText(activityRows.getText().toString().trim());
        Toast.makeText(this, "Changes saved", Toast.LENGTH_SHORT).show();
        finish();
    }

    private void addSection(LinearLayout parent, String text) {
        TextView section = label(text, 14, true);
        section.setTextColor(Color.rgb(170, 160, 255));
        LinearLayout.LayoutParams params = matchWrap();
        params.topMargin = dp(22);
        params.bottomMargin = dp(8);
        parent.addView(section, params);
    }

    private EditText addField(LinearLayout parent, String hint, String value, boolean decimal) {
        EditText field = new EditText(this);
        field.setSingleLine(!hint.equals("Activity rows"));
        field.setText(value);
        field.setHint(hint);
        field.setHintTextColor(Color.GRAY);
        field.setTextColor(Color.WHITE);
        field.setTextSize(15);
        field.setPadding(dp(12), dp(10), dp(12), dp(10));
        field.setBackgroundColor(Color.rgb(43, 43, 43));
        if (decimal) field.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL | InputType.TYPE_NUMBER_FLAG_SIGNED);
        LinearLayout.LayoutParams params = matchWidth();
        params.bottomMargin = dp(8);
        parent.addView(field, params);
        return field;
    }

    private TextView label(String text, int size, boolean bold) {
        TextView view = new TextView(this);
        view.setText(text);
        view.setTextColor(Color.WHITE);
        view.setTextSize(size);
        if (bold) view.setTypeface(null, android.graphics.Typeface.BOLD);
        return view;
    }

    private Button button(String text) {
        Button button = new Button(this);
        button.setText(text);
        button.setTextColor(Color.WHITE);
        button.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(111, 91, 255)));
        return button;
    }

    private void addGap(LinearLayout parent, int height) {
        TextView gap = new TextView(this);
        parent.addView(gap, new LinearLayout.LayoutParams(1, dp(height)));
    }

    private LinearLayout.LayoutParams matchWidth() {
        return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    private LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    private int dp(int value) { return Math.round(value * getResources().getDisplayMetrics().density); }
}
