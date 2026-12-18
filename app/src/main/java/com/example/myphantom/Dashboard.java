package com.example.myphantom;

import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.MotionEvent;
import android.view.ViewConfiguration;
import android.view.Window;
import android.widget.FrameLayout;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class Dashboard extends AppCompatActivity implements HomeFragment.OnFragmentInteractionListener {
    private BottomNavigationView bottomNavigationView;
    private final Handler holdHandler = new Handler(Looper.getMainLooper());
    private float touchDownX;
    private float touchDownY;
    private boolean editorOpened;
    private final Runnable openEditor = () -> {
        editorOpened = true;
        startActivity(new android.content.Intent(Dashboard.this, EditWallet.class));
    };
    private FrameLayout navHostFragment;

    @Override
    public boolean dispatchTouchEvent(MotionEvent event) {
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                editorOpened = false;
                touchDownX = event.getX();
                touchDownY = event.getY();
                holdHandler.removeCallbacks(openEditor);
                holdHandler.postDelayed(openEditor, 2000);
                break;
            case MotionEvent.ACTION_MOVE:
                float slop = ViewConfiguration.get(this).getScaledTouchSlop();
                if (Math.abs(event.getX() - touchDownX) > slop || Math.abs(event.getY() - touchDownY) > slop) {
                    holdHandler.removeCallbacks(openEditor);
                }
                break;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                holdHandler.removeCallbacks(openEditor);
                break;
        }
        return super.dispatchTouchEvent(event);
    }

    @Override
    protected void onPause() {
        holdHandler.removeCallbacks(openEditor);
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        holdHandler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);
        Window window = getWindow();
        window.setNavigationBarColor(Color.parseColor("#1C1C1C"));
        bottomNavigationView = findViewById(R.id.bottom_navigation);
        navHostFragment = findViewById(R.id.nav_host_fragment);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            Fragment selectedFragment = null;
            String tag = "";

            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                selectedFragment = new HomeFragment();
                tag = "HOME";
            } else if (itemId == R.id.nav_feed) {
                selectedFragment = new FeedFragment();
                tag = "FEED";
            } else if (itemId == R.id.nav_trending) {
                selectedFragment = new SwapFragment();
                tag = "TRENDING";
            } else if (itemId == R.id.nav_history) {
                selectedFragment = new HistoryFragment();
                tag = "HISTORY";
            } else if (itemId == R.id.nav_search) {
                selectedFragment = new SearchFragment();
                tag = "SEARCH";
            }
            if (selectedFragment != null) {
                loadFragment(selectedFragment, tag);
                return true;
            }
            return false;
        });
        if (savedInstanceState == null) {
            bottomNavigationView.setSelectedItemId(R.id.nav_home);
        }
    }

    private void loadFragment(Fragment fragment, String tag) {
        FragmentManager fragmentManager = getSupportFragmentManager();
        Fragment currentFragment = fragmentManager.findFragmentById(R.id.nav_host_fragment);
        FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
        if (currentFragment != null && currentFragment.getClass().equals(fragment.getClass())) {
            return;
        }
        fragmentTransaction.setCustomAnimations(
                R.anim.slide_in_right,
                R.anim.slide_out_left,
                R.anim.slide_in_left,
                R.anim.slide_out_right
        );

        fragmentTransaction.replace(R.id.nav_host_fragment, fragment, tag);
        fragmentTransaction.commit();
    }
    @Override
    public void onNavigateToFragment(int menuItemId) {
        // When HomeFragment tells us to navigate, set the selected item in BottomNavigationView
        bottomNavigationView.setSelectedItemId(menuItemId);
    }
}