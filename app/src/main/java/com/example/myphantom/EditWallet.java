package com.example.myphantom;

import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

/** Hidden editor for locally displayed account and balance values. */
public class EditWallet extends AppCompatActivity {
    public static final String EXTRA_SYMBOL = "edit_wallet_symbol";

    private EditText amountField;
    private EditText accountName;
    private EditText username;
    private EditText welcomeName;
    private EditText activityRows;
    private TextView amountSummary;
    private Spinner coinPicker;
    private WalletPrefs prefs;
    private String[] symbols;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = new WalletPrefs(this);
        symbols = WalletPrefs.getSymbols();
        getWindow().setNavigationBarColor(Color.rgb(28, 28, 28));
        getWindow().setStatusBarColor(Color.rgb(18, 18, 18));

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(Color.rgb(18, 18, 18));
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(20), dp(18), dp(20), dp(28));
        scroll.addView(page);

        page.addView(label("Edit Wallet", 24, true), matchWrap());
        TextView note = label("Balances are stored locally · no wallet is connected", 13, false);
        note.setTextColor(Color.LTGRAY);
        addGap(page, 6);
        page.addView(note, matchWrap());

        addSection(page, "SET A COIN BALANCE");
        String[] names = WalletPrefs.getNames();
        String[] choices = new String[symbols.length];
        for (int i = 0; i < symbols.length; i++) choices[i] = names[i] + " · " + WalletPrefs.getDisplaySymbol(symbols[i]);
        coinPicker = new Spinner(this);
        ArrayAdapter<String> adapter = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, choices) {
            @Override public android.view.View getView(int position, android.view.View convertView, ViewGroup parent) {
                TextView text = (TextView) super.getView(position, convertView, parent);
                text.setTextColor(Color.WHITE);
                text.setPadding(dp(12), dp(8), dp(12), dp(8));
                return text;
            }
            @Override public android.view.View getDropDownView(int position, android.view.View convertView, ViewGroup parent) {
                TextView text = (TextView) super.getDropDownView(position, convertView, parent);
                text.setTextColor(Color.WHITE);
                text.setBackgroundColor(Color.rgb(43, 43, 43));
                text.setPadding(dp(12), dp(12), dp(12), dp(12));
                return text;
            }
        };
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        coinPicker.setAdapter(adapter);
        int initialTokenIndex = WalletPrefs.getIndex(getIntent().getStringExtra(EXTRA_SYMBOL));
        if (initialTokenIndex >= 0) coinPicker.setSelection(initialTokenIndex);
        coinPicker.setBackgroundColor(Color.rgb(43, 43, 43));
        page.addView(coinPicker, matchWidth());

        amountField = addField(page, "Amount you have (e.g. 999)", "0", true);
        bindAutoSave(amountField, () -> {
            String amount = amountField.getText().toString().trim();
            prefs.setTokenAmount(selectedSymbol(), amount.isEmpty() ? "0" : amount);
        });
        amountSummary = label("", 13, false);
        amountSummary.setTextColor(Color.LTGRAY);
        page.addView(amountSummary, matchWrap());
        Button saveAmount = button("Save coin amount");
        LinearLayout.LayoutParams saveAmountParams = matchWidth();
        saveAmountParams.topMargin = dp(8);
        page.addView(saveAmount, saveAmountParams);
        saveAmount.setOnClickListener(v -> saveSelectedAmount());

        coinPicker.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(android.widget.AdapterView<?> parent, android.view.View view, int position, long id) {
                loadSelectedAmount();
            }
            @Override public void onNothingSelected(android.widget.AdapterView<?> parent) { }
        });

        addSection(page, "ACCOUNT");
        accountName = addField(page, "Account name", prefs.getAccountName(), false);
        username = addField(page, "Username / handle", prefs.getUsername(), false);
        welcomeName = addField(page, "Welcome name", prefs.getWelcomeName(), false);
        bindAutoSave(accountName, () -> prefs.setAccountName(accountName.getText().toString().trim()));
        bindAutoSave(username, () -> prefs.setUsername(username.getText().toString().trim()));
        bindAutoSave(welcomeName, () -> prefs.setWelcomeName(welcomeName.getText().toString().trim()));

        addSection(page, "RECENT ACTIVITY");
        TextView help = label("One row per line: Title | Subtitle | Timestamp. Leave blank for no activity.", 13, false);
        help.setTextColor(Color.LTGRAY);
        page.addView(help, matchWrap());
        activityRows = addField(page, "Activity rows", prefs.getActivityText(), false);
        activityRows.setMinLines(4);
        activityRows.setGravity(android.view.Gravity.TOP | android.view.Gravity.START);
        bindAutoSave(activityRows, () -> prefs.setActivityText(activityRows.getText().toString().trim()));

        Button saveOther = button("Save account and activity");
        LinearLayout.LayoutParams saveOtherParams = matchWidth();
        saveOtherParams.topMargin = dp(8);
        page.addView(saveOther, saveOtherParams);
        saveOther.setOnClickListener(v -> {
            saveSelectedAmount();
            prefs.setAccountName(accountName.getText().toString().trim());
            prefs.setUsername(username.getText().toString().trim());
            prefs.setWelcomeName(welcomeName.getText().toString().trim());
            prefs.setActivityText(activityRows.getText().toString().trim());
            Toast.makeText(this, "Saved", Toast.LENGTH_SHORT).show();
            finish();
        });

        Button reset = button("Reset to defaults");
        LinearLayout.LayoutParams resetParams = matchWidth();
        resetParams.topMargin = dp(10);
        page.addView(reset, resetParams);
        reset.setOnClickListener(v -> {
            prefs.reset();
            Toast.makeText(this, "Balances reset", Toast.LENGTH_SHORT).show();
            finish();
        });

        setContentView(scroll);
    }

    private void bindAutoSave(EditText field, Runnable save) {
        field.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { }
            @Override public void afterTextChanged(Editable value) { save.run(); }
        });
    }

    private void loadSelectedAmount() {
        if (amountField == null || coinPicker == null) return;
        String symbol = selectedSymbol();
        amountField.setText(prefs.getTokenQuantity(symbol));
        updateAmountSummary();
    }

    private String selectedSymbol() {
        int position = coinPicker == null ? 0 : coinPicker.getSelectedItemPosition();
        return symbols[Math.max(0, Math.min(position, symbols.length - 1))];
    }

    private void updateAmountSummary() {
        String symbol = selectedSymbol();
        int index = WalletPrefs.getIndex(symbol);
        String usd = index < 0 ? "—" : prefs.getTokenValue(index);
        amountSummary.setText("Current: " + prefs.getTokenAmount(index) + "  ·  current market value " + usd);
    }

    private boolean saveSelectedAmount() {
        String symbol = selectedSymbol();
        String quantity = amountField.getText().toString().trim();
        if (!prefs.setTokenAmount(symbol, quantity.isEmpty() ? "0" : quantity)) {
            Toast.makeText(this, "Enter a valid amount", Toast.LENGTH_SHORT).show();
            return false;
        }
        updateAmountSummary();
        Toast.makeText(this, WalletPrefs.getDisplaySymbol(symbol) + " balance saved", Toast.LENGTH_SHORT).show();
        return true;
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
        if (decimal) field.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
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
