package com.nyimbonahistoria;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.HashSet;
import java.util.Set;

public class FavoriteManager {
    private static final String PREFS_NAME = "hymn_favorites";
    private static final String KEY_FAVS   = "favorites";
    
    private static FavoriteManager instance;
    private final SharedPreferences prefs;

    private FavoriteManager(Context context) {
        this.prefs = context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static synchronized FavoriteManager getInstance(Context context) {
        if (instance == null) {
            instance = new FavoriteManager(context);
        }
        return instance;
    }

    public boolean isFavorite(int hymnNumber) {
        return getFavorites().contains(String.valueOf(hymnNumber));
    }

    public void setFavorite(int hymnNumber, boolean isFavorite) {
        Set<String> current = new HashSet<>(getFavorites());
        if (isFavorite) {
            current.add(String.valueOf(hymnNumber));
        } else {
            current.remove(String.valueOf(hymnNumber));
        }
        prefs.edit().putStringSet(KEY_FAVS, current).apply();
    }

    public Set<String> getFavorites() {
        return prefs.getStringSet(KEY_FAVS, new HashSet<>());
    }
}
