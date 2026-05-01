package com.nyimbonahistoria;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.nyimbonahistoria.databinding.ActivityMainBinding;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private HymnAdapter hymnAdapter;
    private SkeletonAdapter skeletonAdapter;
    private List<Hymn> allHymns = new ArrayList<>();

    private static final String KEY_NIGHT_MODE = "night_mode";
    private static final String PREFS_NAME     = "com.nyimbonahistoria_preferences";

    private final ExecutorService executor   = Executors.newSingleThreadExecutor();
    private final Handler mainHandler        = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        applyStoredTheme();
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setupRecyclerView();
        setupSearchCard();
        setupAppBarActions();
        loadHymns();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (hymnAdapter != null) hymnAdapter.refreshFavoriteStates();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdownNow();
    }

    // ─────────────────────────────────────────────
    //  Setup
    // ─────────────────────────────────────────────

    private void applyStoredTheme() {
        int stored = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
                .getInt(KEY_NIGHT_MODE, AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
        AppCompatDelegate.setDefaultNightMode(stored);
    }

    private void setupRecyclerView() {
        binding.rvHymns.setLayoutManager(new LinearLayoutManager(this));
        skeletonAdapter = new SkeletonAdapter();
        binding.rvHymns.setAdapter(skeletonAdapter);
    }

    /** Search card is now a passive tap-target — no text input in MainActivity. */
    private void setupSearchCard() {
        // Disable editing; the whole card opens SearchActivity
        binding.etSearch.setFocusable(false);
        binding.etSearch.setClickable(false);

        binding.cardSearch.setOnClickListener(v ->
                startActivity(new Intent(this, SearchActivity.class)));
    }

    private void setupAppBarActions() {
        binding.btnFavorites.setOnClickListener(v ->
                startActivity(new Intent(this, FavoritesActivity.class)));

        binding.btnSettings.setOnClickListener(v ->
                startActivity(new Intent(this, SettingsActivity.class)));
    }

    // ─────────────────────────────────────────────
    //  Data loading
    // ─────────────────────────────────────────────

    private void loadHymns() {
        if (HymnRepository.isCached()) {
            allHymns = HymnRepository.loadFromRaw(this, R.raw.hymns_sw);
            swapToRealAdapter();
            return;
        }
        executor.execute(() -> {
            List<Hymn> hymns = HymnRepository.loadFromRaw(this, R.raw.hymns_sw);
            mainHandler.post(() -> {
                allHymns = hymns;
                swapToRealAdapter();
            });
        });
    }

    private void swapToRealAdapter() {
        hymnAdapter = new HymnAdapter(
                this,
                new ArrayList<>(allHymns),
                hymn -> HymnDetailActivity.start(this, hymn)
        );
        binding.rvHymns.setAdapter(hymnAdapter);
    }
}