package com.example.myphantom;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

public class HomeFragment extends Fragment {

    public interface OnFragmentInteractionListener {
        void onNavigateToFragment(int menuItemId);
    }

    private OnFragmentInteractionListener listener;
    private TextView tokensTab;
    private TextView collectionTab;
    private LinearLayout tokensContentContainer;
    private LinearLayout collectionsContentContainer;
    private TextView homeBtcAmount;
    private TextView homeBtcValue;
    private boolean isBalanceHidden = false; // Track balance visibility state
    private final Handler priceHandler = new Handler(Looper.getMainLooper());
    private final Runnable priceRefresh = new Runnable() {
        @Override public void run() {
            if (isAdded() && isResumed() && getView() != null) {
                refreshEditableValues(getView());
                priceHandler.postDelayed(this, 60_000L);
            }
        }
    };

    public HomeFragment() {}

    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        if (context instanceof OnFragmentInteractionListener) {
            listener = (OnFragmentInteractionListener) context;
        } else {
            throw new RuntimeException(context.toString()
                    + " must implement OnFragmentInteractionListener");
        }
    }

    @Override
    public void onDetach() {
        super.onDetach();
        listener = null;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        ImageView searchBtn = view.findViewById(R.id.searchbtn);
        ImageView scanQr = view.findViewById(R.id.scanqr);
        ImageView myProfileBtn = view.findViewById(R.id.myprofilebtn);
        Button buySolWithCashBtn = view.findViewById(R.id.buysolwithcashbtn);
        Button transferCryptoBtn = view.findViewById(R.id.transfercryptobtn);
        LinearLayout swapBtn = view.findViewById(R.id.swapbtn);
        LinearLayout receiveBtn = view.findViewById(R.id.receivebtn);
        LinearLayout sendBtn = view.findViewById(R.id.sendbtn);
        LinearLayout buyBtn = view.findViewById(R.id.buybtn);

        tokensTab = view.findViewById(R.id.tokens_tab);
        collectionTab = view.findViewById(R.id.collection_tab);
        tokensContentContainer = view.findViewById(R.id.tokens_content_container);
        homeBtcAmount = view.findViewById(R.id.home_btc_amount);
        homeBtcValue = view.findViewById(R.id.home_btc_value);
        addDemoAssetRow("Ethereum on Base", "ETH (Base)", R.drawable.ic_base, R.id.assestBase, 2);
        addDemoAssetRow("USD Coin", "USDC", R.drawable.ic_usdc, R.id.assestUsdc, -1);
        collectionsContentContainer = view.findViewById(R.id.collections_content_container);

        bindHoldToEdit(view.findViewById(R.id.home_btc_card), "BTC");
        int[] assetRowIds = {
                R.id.assestBitcoin, R.id.assestEthereum, R.id.assestBase,
                R.id.assestPolygon, R.id.assestSolana, R.id.assestSui, R.id.assestUsdc
        };
        String[] assetSymbols = WalletPrefs.getSymbols();
        for (int i = 0; i < assetRowIds.length; i++) {
            bindHoldToEdit(tokensContentContainer.findViewById(assetRowIds[i]), assetSymbols[i]);
        }

        // Apply press effects to buttons and tabs
        ViewUtils.addPressEffect(swapBtn);
        ViewUtils.addPressEffect(sendBtn);
        ViewUtils.addPressEffect(buyBtn);
        ViewUtils.addPressEffect(receiveBtn);
        ViewUtils.addPressEffect(buySolWithCashBtn);
        ViewUtils.addPressEffect(transferCryptoBtn);
        ViewUtils.addPressEffect(tokensTab);
        ViewUtils.addPressEffect(collectionTab);

        selectTab(tokensTab);

        tokensTab.setOnClickListener(v -> selectTab(tokensTab));
        collectionTab.setOnClickListener(v -> selectTab(collectionTab));

        searchBtn.setOnClickListener(v -> startActivity(new Intent(requireActivity(), Search.class)));
        scanQr.setOnClickListener(v -> startActivity(new Intent(requireActivity(), ScanQr.class)));
        myProfileBtn.setOnClickListener(v -> startActivity(new Intent(requireActivity(), Profile.class)));
        buySolWithCashBtn.setOnClickListener(v -> startActivity(new Intent(requireActivity(), BuyWithSol.class)));
        transferCryptoBtn.setOnClickListener(v -> startActivity(new Intent(requireActivity(), Receive.class)));
        receiveBtn.setOnClickListener(v -> startActivity(new Intent(requireActivity(), Receive.class)));
        sendBtn.setOnClickListener(v -> startActivity(new Intent(requireActivity(), Send.class)));
        buyBtn.setOnClickListener(v -> startActivity(new Intent(requireActivity(), Buy.class)));

        swapBtn.setOnClickListener(v -> {
            if (listener != null) {
                listener.onNavigateToFragment(R.id.nav_trending);
            }
        });

        refreshEditableValues(view);

        ImageView collectionOptions = view.findViewById(R.id.collection_options);
        collectionOptions.setOnClickListener(v -> showCollectionOptionsMenu(v));

        return view;
    }

    private void addDemoAssetRow(String name, String symbol, int iconRes, int viewId, int index) {
        LinearLayout row = new LinearLayout(requireContext());
        row.setId(viewId);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        int pad = Math.round(16 * getResources().getDisplayMetrics().density);
        row.setPadding(pad, pad, pad, pad);
        row.setBackgroundResource(R.drawable.rounded_button_options);
        android.widget.LinearLayout.LayoutParams rowParams = new android.widget.LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rowParams.bottomMargin = Math.round(8 * getResources().getDisplayMetrics().density);
        rowParams.leftMargin = Math.round(4 * getResources().getDisplayMetrics().density);
        rowParams.rightMargin = Math.round(4 * getResources().getDisplayMetrics().density);

        ImageView icon = new ImageView(requireContext());
        icon.setImageResource(iconRes);
        row.addView(icon, new LinearLayout.LayoutParams(dp(36), dp(36)));

        LinearLayout labels = new LinearLayout(requireContext());
        labels.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams labelsParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        labelsParams.leftMargin = dp(16);
        TextView title = new TextView(requireContext());
        title.setText(name);
        title.setTextColor(Color.WHITE);
        title.setTextSize(16);
        TextView amount = new TextView(requireContext());
        amount.setText("0 " + symbol);
        amount.setTextColor(Color.LTGRAY);
        amount.setTextSize(14);
        labels.addView(title);
        labels.addView(amount);
        row.addView(labels, labelsParams);

        LinearLayout values = new LinearLayout(requireContext());
        values.setOrientation(LinearLayout.VERTICAL);
        values.setGravity(Gravity.END);
        TextView total = new TextView(requireContext());
        total.setText("$0.00");
        total.setTextColor(Color.WHITE);
        total.setTextSize(16);
        TextView unit = new TextView(requireContext());
        unit.setTextColor(Color.LTGRAY);
        unit.setTextSize(14);
        values.addView(total);
        values.addView(unit);
        row.addView(values);
        if (index < 0 || index >= tokensContentContainer.getChildCount()) {
            tokensContentContainer.addView(row, rowParams);
        } else {
            tokensContentContainer.addView(row, index, rowParams);
        }
    }

    private void bindHoldToEdit(View target, String symbol) {
        if (target == null) return;
        target.setOnLongClickListener(v -> {
            Intent intent = new Intent(requireActivity(), EditWallet.class);
            intent.putExtra(EditWallet.EXTRA_SYMBOL, symbol);
            startActivity(intent);
            return true;
        });
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private void selectTab(TextView selectedTab) {
        TextView previouslySelectedTab = (tokensContentContainer.getVisibility() == View.VISIBLE) ? tokensTab : collectionTab;
        LinearLayout previouslyVisibleContent = (tokensContentContainer.getVisibility() == View.VISIBLE) ? tokensContentContainer : collectionsContentContainer;
        LinearLayout newlyVisibleContent = (selectedTab.getId() == R.id.tokens_tab) ? tokensContentContainer : collectionsContentContainer;

        if (previouslySelectedTab == selectedTab) {
            return; // Do nothing if the same tab is clicked
        }

        // Apply fade-out animation to previously visible content
        if (previouslyVisibleContent.getVisibility() == View.VISIBLE) {
            Animation fadeOut = AnimationUtils.loadAnimation(requireContext(), R.anim.fade_out);
            fadeOut.setAnimationListener(new Animation.AnimationListener() {
                @Override
                public void onAnimationStart(Animation animation) {}

                @Override
                public void onAnimationEnd(Animation animation) {
                    previouslyVisibleContent.setVisibility(View.GONE);
                    // After fade-out, update tab states and show new content
                    updateTabStatesAndContent(selectedTab, newlyVisibleContent);
                }

                @Override
                public void onAnimationRepeat(Animation animation) {}
            });
            previouslyVisibleContent.startAnimation(fadeOut);
        } else {
            updateTabStatesAndContent(selectedTab, newlyVisibleContent);
        }
    }

    private void updateTabStatesAndContent(TextView selectedTab, LinearLayout newlyVisibleContent) {
        // Reset all tabs to unselected state
        tokensTab.setBackgroundResource(R.drawable.tab_unselected_background);
        tokensTab.setTextColor(Color.parseColor("#AAAAAA"));

        collectionTab.setBackgroundResource(R.drawable.tab_unselected_background);
        collectionTab.setTextColor(Color.parseColor("#AAAAAA"));

        // Set the selected tab's background and text color
        selectedTab.setBackgroundResource(R.drawable.tab_selected_background);
        selectedTab.setTextColor(Color.WHITE);

        // Show newly visible content with fade-in animation
        newlyVisibleContent.setVisibility(View.VISIBLE);
        Animation fadeIn = AnimationUtils.loadAnimation(requireContext(), R.anim.fade_in);
        newlyVisibleContent.startAnimation(fadeIn);

        // Update balance visibility based on isBalanceHidden
        updateBalanceVisibility();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (getView() != null) {
            refreshEditableValues(getView());
            priceHandler.removeCallbacks(priceRefresh);
            priceHandler.postDelayed(priceRefresh, 60_000L);
        }
    }

    @Override
    public void onPause() {
        priceHandler.removeCallbacks(priceRefresh);
        super.onPause();
    }

    private void refreshEditableValues(View root) {
        WalletPrefs prefs = new WalletPrefs(requireContext());
        TextView handle = root.findViewById(R.id.username_header);
        TextView account = root.findViewById(R.id.account_name_header);
        TextView welcome = root.findViewById(R.id.welcome_name);
        if (handle != null) handle.setText(prefs.getUsername());
        if (account != null) account.setText(prefs.getAccountName());
        if (welcome != null) welcome.setText("Welcome,\n" + prefs.getWelcomeName());
        updateBalanceVisibility();
        updateMarketStatus(root, prefs);
        MarketPrices.refresh(requireContext(), () -> {
            if (isAdded() && getView() != null) {
                WalletPrefs refreshed = new WalletPrefs(requireContext());
                updateBalanceVisibility();
                updateMarketStatus(getView(), refreshed);
            }
        });
    }

    private void updateMarketStatus(View root, WalletPrefs prefs) {
        TextView status = root.findViewById(R.id.market_status);
        if (status == null) return;
        long updated = prefs.getPriceUpdatedAt();
        if (updated > 0) {
            String time = new java.text.SimpleDateFormat("h:mm a", java.util.Locale.getDefault())
                    .format(new java.util.Date(updated));
            status.setText("Live market prices · Updated " + time + " · Wallet not connected");
        } else if (System.currentTimeMillis() - prefs.getPriceLastAttempt() < 15_000) {
            status.setText("Fetching live prices · Wallet not connected");
        } else {
            status.setText("Live prices unavailable · Wallet not connected");
        }
    }

    private void updateBalanceVisibility() {
        if (!isAdded()) return;
        WalletPrefs prefs = new WalletPrefs(requireContext());
        if (homeBtcAmount != null) {
            homeBtcAmount.setText(isBalanceHidden ? "****" : prefs.getTokenAmount(0));
        }
        if (homeBtcValue != null) {
            homeBtcValue.setText(isBalanceHidden ? "****" : prefs.getTokenValue(0));
        }
        if (tokensContentContainer == null) return;
        LinearLayout[] assetLayouts = {
                tokensContentContainer.findViewById(R.id.assestBitcoin),
                tokensContentContainer.findViewById(R.id.assestEthereum),
                tokensContentContainer.findViewById(R.id.assestBase),
                tokensContentContainer.findViewById(R.id.assestPolygon),
                tokensContentContainer.findViewById(R.id.assestSolana),
                tokensContentContainer.findViewById(R.id.assestSui),
                tokensContentContainer.findViewById(R.id.assestUsdc)
        };
        for (int i = 0; i < assetLayouts.length; i++) {
            LinearLayout assetLayout = assetLayouts[i];
            if (assetLayout == null) continue;
            LinearLayout middleColumn = (LinearLayout) assetLayout.getChildAt(1);
            LinearLayout rightColumn = (LinearLayout) assetLayout.getChildAt(2);
            TextView amount = (TextView) middleColumn.getChildAt(1);
            TextView value = (TextView) rightColumn.getChildAt(0);
            TextView secondaryValue = (TextView) rightColumn.getChildAt(1);
            amount.setText(isBalanceHidden ? "****" : prefs.getTokenAmount(i));
            value.setText(isBalanceHidden ? "****" : prefs.getTokenValue(i));
            secondaryValue.setText(isBalanceHidden ? "****" : prefs.getTokenUnitPrice(i));
        }
    }

    private void showCollectionOptionsMenu(View anchorView) {
        LayoutInflater inflater = (LayoutInflater) requireContext().getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View popupView = inflater.inflate(R.layout.custom_collection_menu, null);

        final PopupWindow popupWindow = new PopupWindow(
                popupView,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                true
        );

        popupWindow.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));

        LinearLayout manageTokens = popupView.findViewById(R.id.menu_manage_tokens);
        LinearLayout hideBalances = popupView.findViewById(R.id.menu_hide_balances);
        LinearLayout walletSettings = popupView.findViewById(R.id.menu_wallet_settings);
        ImageView hideBalancesIcon = hideBalances.findViewById(R.id.menu_icon);
        TextView hideBalancesText = hideBalances.findViewById(R.id.menu_text);

        if (isBalanceHidden) {
            hideBalancesText.setText("Show Balances");
            hideBalancesIcon.setImageResource(R.drawable.ic_public);
        } else {
            hideBalancesText.setText("Hide Balances");
            hideBalancesIcon.setImageResource(R.drawable.ic_hide);
        }

        manageTokens.setOnClickListener(v -> {
            Intent intent = new Intent(requireActivity(), ManageTokens.class);
            startActivity(intent);
            popupWindow.dismiss();
        });

        hideBalances.setOnClickListener(v -> {
            isBalanceHidden = !isBalanceHidden; // Toggle the state
            // Update menu text and icon
            hideBalancesText.setText(isBalanceHidden ? "Show Balances" : "Hide Balances");
            hideBalancesIcon.setImageResource(isBalanceHidden ? R.drawable.ic_public : R.drawable.ic_hide);
            // Update balance visibility
            updateBalanceVisibility();
            Toast.makeText(requireContext(), isBalanceHidden ? "Balances Hidden" : "Balances Shown", Toast.LENGTH_SHORT).show();
            popupWindow.dismiss();
        });

        walletSettings.setOnClickListener(v -> {
            Intent intent = new Intent(requireActivity(), Setting.class);
            startActivity(intent);
            popupWindow.dismiss();
        });

        int xOffset = anchorView.getWidth();
        int yOffset = anchorView.getHeight() / 2;

        popupWindow.showAsDropDown(anchorView, -xOffset, -yOffset, Gravity.END);
    }
}