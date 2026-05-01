package com.nyimbonahistoria;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.MenuItem;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.nyimbonahistoria.databinding.ActivityFavoritesBinding;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class FavoritesActivity extends AppCompatActivity {

    private static final String PREFS_NAME    = "hymn_favorites";
    private static final String KEY_FAVS      = "favorites";
    private static final String KEY_NIGHT_MODE = "night_mode";

    private ActivityFavoritesBinding binding;
    private HymnAdapter adapter;
    private List<Hymn> allHymns = new ArrayList<>();

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    /** Optional static launcher for consistency with HymnDetailActivity.start() pattern. */
    public static void start(Context context) {
        context.startActivity(new Intent(context, FavoritesActivity.class));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
//        applyStoredTheme();
        super.onCreate(savedInstanceState);
        binding = ActivityFavoritesBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        setupRecycler();
        loadHymns();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Re-filter whenever user returns from a detail screen (favorite may have changed)
        if (!allHymns.isEmpty()) refreshFavorites();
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
        int stored = getPreferences(MODE_PRIVATE)
                .getInt(KEY_NIGHT_MODE, AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
        AppCompatDelegate.setDefaultNightMode(stored);
    }

    private void setupRecycler() {
        adapter = new HymnAdapter(
                this,
                new ArrayList<>(),
                hymn -> HymnDetailActivity.start(this, hymn)
        );
        binding.rvFavorites.setLayoutManager(new LinearLayoutManager(this));
        binding.rvFavorites.setAdapter(adapter);
    }

    // ─────────────────────────────────────────────
    //  Data loading
    // ─────────────────────────────────────────────

    private void loadHymns() {
        executor.execute(() -> {
            List<Hymn> hymns = HymnRepository.loadFromRaw(this, R.raw.hymns_sw);
            mainHandler.post(() -> {
                allHymns = hymns;
                refreshFavorites();
            });
        });
    }

    // ─────────────────────────────────────────────
    //  UI updates
    // ─────────────────────────────────────────────

    private void refreshFavorites() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        Set<String> saved = prefs.getStringSet(KEY_FAVS, new HashSet<>());

        List<Hymn> favorites = new ArrayList<>();
        for (Hymn hymn : allHymns) {
            if (saved.contains(String.valueOf(hymn.getNumber()))) {
                hymn.setFavorite(true);
                favorites.add(hymn);
            }
        }

        adapter.updateList(favorites);

        boolean isEmpty = favorites.isEmpty();
        binding.rvFavorites.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        binding.layoutEmpty.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
    }

    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) { finish(); return true; }
        return super.onOptionsItemSelected(item);
    }
}