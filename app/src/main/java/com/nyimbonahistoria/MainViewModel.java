package com.nyimbonahistoria;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainViewModel extends AndroidViewModel {

    private final MutableLiveData<List<Hymn>> hymns = new MutableLiveData<>();
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    public MainViewModel(@NonNull Application application) {
        super(application);
        loadHymns();
    }

    public LiveData<List<Hymn>> getHymns() {
        return hymns;
    }

    public void loadHymns() {
        if (HymnRepository.isCached()) {
            hymns.setValue(HymnRepository.loadFromRaw(getApplication(), R.raw.hymns_sw));
            return;
        }

        executor.execute(() -> {
            List<Hymn> loadedHymns = HymnRepository.loadFromRaw(getApplication(), R.raw.hymns_sw);
            hymns.postValue(loadedHymns);
        });
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        executor.shutdownNow();
    }
}
