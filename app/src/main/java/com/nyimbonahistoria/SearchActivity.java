package com.nyimbonahistoria;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.nyimbonahistoria.databinding.ActivitySearchBinding;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SearchActivity extends AppCompatActivity {

    private ActivitySearchBinding binding;
    private HymnAdapter hymnAdapter;
    private List<Hymn> allHymns = new ArrayList<>();

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final Handler searchHandler = new Handler(Looper.getMainLooper());
    private Runnable searchRunnable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySearchBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        loadHymns();
        setupRecyclerView();
        setupSearch();
        setupActions();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdownNow();
    }

    // ─────────────────────────────────────────────
    //  Setup
    // ─────────────────────────────────────────────

    private void setupRecyclerView() {
        binding.rvResults.setLayoutManager(new LinearLayoutManager(this));
        hymnAdapter = new HymnAdapter(
                this,
                new ArrayList<>(),                               // start empty
                hymn -> HymnDetailActivity.start(this, hymn)
        );
        binding.rvResults.setAdapter(hymnAdapter);
    }

    private void setupSearch() {
        // Auto-open keyboard and focus
        binding.etSearch.requestFocus();

        binding.etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void afterTextChanged(Editable s) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String query = s != null ? s.toString().trim() : "";
                binding.btnClearSearch.setVisibility(query.isEmpty() ? View.GONE : View.VISIBLE);

                if (searchRunnable != null) searchHandler.removeCallbacks(searchRunnable);

                if (query.isEmpty()) {
                    // Clear results — show nothing until user types
                    hymnAdapter.updateList(new ArrayList<>());
                    binding.layoutEmpty.setVisibility(View.GONE);
                    return;
                }

                searchRunnable = () -> filterHymns(query);
                searchHandler.postDelayed(searchRunnable, 300);
            }
        });

        binding.btnClearSearch.setOnClickListener(v -> binding.etSearch.setText(""));
    }

    private void setupActions() {
        binding.btnBack.setOnClickListener(v -> finish());
    }

    // ─────────────────────────────────────────────
    //  Data
    // ─────────────────────────────────────────────

    private void loadHymns() {
        // HymnRepository caches after first load — likely instant here
        if (HymnRepository.isCached()) {
            allHymns = HymnRepository.loadFromRaw(this, R.raw.hymns_sw);
            return;
        }
        executor.execute(() -> {
            List<Hymn> hymns = HymnRepository.loadFromRaw(this, R.raw.hymns_sw);
            mainHandler.post(() -> allHymns = hymns);
        });
    }

    // ─────────────────────────────────────────────
    //  Search / filter
    // ─────────────────────────────────────────────

    private void filterHymns(String query) {
        executor.execute(() -> {
            String lower = query.toLowerCase();
            List<Hymn> filtered = new ArrayList<>();
            for (Hymn hymn : allHymns) {
                String title = hymn.getTitles().get("sw");
                boolean titleMatch  = title != null && title.toLowerCase().contains(lower);
                boolean numberMatch = String.valueOf(hymn.getNumber()).contains(query);
                if (titleMatch || numberMatch) filtered.add(hymn);
            }
            mainHandler.post(() -> {
                hymnAdapter.updateList(filtered);
                binding.layoutEmpty.setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);
            });
        });
    }
}