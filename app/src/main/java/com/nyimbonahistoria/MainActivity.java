package com.nyimbonahistoria;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.nyimbonahistoria.databinding.ActivityMainBinding;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private HymnAdapter hymnAdapter;
    private SkeletonAdapter skeletonAdapter;
    private List<Hymn> allHymns = new ArrayList<>();
    private MainViewModel viewModel;

    private static final String KEY_NIGHT_MODE = "night_mode";
    private static final String PREFS_NAME     = "com.nyimbonahistoria_preferences";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        applyStoredTheme();
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        viewModel = new ViewModelProvider(this).get(MainViewModel.class);

        setupRecyclerView();
        setupSearchCard();
        setupAppBarActions();
        observeViewModel();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (hymnAdapter != null) hymnAdapter.refreshFavoriteStates();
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

        // If data is already in ViewModel (e.g., after theme change), skip skeleton
        if (viewModel != null && viewModel.getHymns().getValue() != null && !viewModel.getHymns().getValue().isEmpty()) {
            allHymns = viewModel.getHymns().getValue();
            swapToRealAdapter();
        } else {
            skeletonAdapter = new SkeletonAdapter();
            binding.rvHymns.setAdapter(skeletonAdapter);
        }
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

        binding.btnSettings.setOnClickListener(v -> {
            if (getSupportFragmentManager().findFragmentByTag("SettingsBottomSheet") == null) {
                SettingsBottomSheet bottomSheet = new SettingsBottomSheet();
                bottomSheet.show(getSupportFragmentManager(), "SettingsBottomSheet");
            }
        });
    }

    // ─────────────────────────────────────────────
    //  Data loading
    // ─────────────────────────────────────────────

    private void observeViewModel() {
        viewModel.getHymns().observe(this, hymns -> {
            if (hymns != null && !hymns.isEmpty()) {
                allHymns = hymns;
                // Only swap if we aren't already showing the real list
                if (!(binding.rvHymns.getAdapter() instanceof HymnAdapter)) {
                    swapToRealAdapter();
                }
            }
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