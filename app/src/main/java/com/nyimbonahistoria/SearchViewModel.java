package com.nyimbonahistoria;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SearchViewModel extends AndroidViewModel {

    private final MutableLiveData<List<Hymn>> searchResults = new MutableLiveData<>();
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private List<Hymn> allHymns = new ArrayList<>();

    public SearchViewModel(@NonNull Application application) {
        super(application);
        loadHymns();
    }

    public LiveData<List<Hymn>> getSearchResults() {
        return searchResults;
    }

    private void loadHymns() {
        executor.execute(() -> {
            allHymns = HymnRepository.loadFromRaw(getApplication(), R.raw.hymns_sw);
        });
    }

    public void filter(String query) {
        if (query == null || query.trim().isEmpty()) {
            searchResults.postValue(new ArrayList<>());
            return;
        }

        executor.execute(() -> {
            String lowerQuery = query.toLowerCase().trim();
            List<Hymn> filtered = new ArrayList<>();
            
            for (Hymn hymn : allHymns) {
                String title = hymn.getTitles().get("sw");
                boolean titleMatch = title != null && title.toLowerCase().contains(lowerQuery);
                boolean numberMatch = String.valueOf(hymn.getNumber()).contains(lowerQuery);
                
                if (titleMatch || numberMatch) {
                    filtered.add(hymn);
                }
            }
            searchResults.postValue(filtered);
        });
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        executor.shutdownNow();
    }
}
