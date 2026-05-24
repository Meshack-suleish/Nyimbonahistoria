package com.nyimbonahistoria;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.nyimbonahistoria.databinding.ActivitySearchBinding;

import java.util.ArrayList;

public class SearchActivity extends AppCompatActivity {

    private ActivitySearchBinding binding;
    private HymnAdapter hymnAdapter;
    private SearchViewModel viewModel;

    private final Handler searchHandler = new Handler(Looper.getMainLooper());
    private Runnable searchRunnable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySearchBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        viewModel = new ViewModelProvider(this).get(SearchViewModel.class);

        setupRecyclerView();
        setupSearch();
        setupActions();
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
                    hymnAdapter.updateList(new ArrayList<>());
                    binding.layoutEmpty.setVisibility(View.GONE);
                    return;
                }

                searchRunnable = () -> viewModel.filter(query);
                searchHandler.postDelayed(searchRunnable, 300);
            }
        });

        binding.btnClearSearch.setOnClickListener(v -> binding.etSearch.setText(""));
    }

    private void setupActions() {
        binding.btnBack.setOnClickListener(v -> finish());
    }

    private void observeViewModel() {
        viewModel.getSearchResults().observe(this, hymns -> {
            hymnAdapter.updateList(hymns);
            binding.layoutEmpty.setVisibility(hymns.isEmpty() && 
                    !binding.etSearch.getText().toString().isEmpty() ? View.VISIBLE : View.GONE);
        });
    }
}