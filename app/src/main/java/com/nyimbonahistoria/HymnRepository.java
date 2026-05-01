package com.nyimbonahistoria;

import android.content.Context;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class HymnRepository {

    private static List<Hymn> cache = null;

    /**
     * Loads hymns from a raw JSON resource.
     * Returns the cached list instantly on subsequent calls (e.g. after theme recreate).
     * @param context  any context
     * @param rawResId e.g. R.raw.hymns_sw
     */
    public static List<Hymn> loadFromRaw(Context context, int rawResId) {
        if (cache != null) return cache;

        List<Hymn> hymns = new ArrayList<>();
        try {
            InputStream is  = context.getResources().openRawResource(rawResId);
            byte[]      buf = new byte[is.available()];
            //noinspection ResultOfMethodCallIgnored
            is.read(buf);
            is.close();

            String    json = new String(buf, StandardCharsets.UTF_8);
            JSONArray arr  = new JSONArray(json);

            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = arr.getJSONObject(i);

                int    number  = obj.getInt("number");
                String title   = obj.getString("title");
                String content = obj.getString("content");

                // Strip any leading "NUMBER - " or "NUMBER. " or just "NUMBER " from title
                String cleanTitle = title
                        .replaceFirst("^\\d+\\s*[-–—.]?\\s*", "")
                        .trim();

                Map<String, String> titles = new HashMap<>();
                titles.put("sw", cleanTitle);

                int verseCount = countVerses(content);
                hymns.add(new Hymn(number, titles, "", verseCount, content));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        cache = hymns;
        return cache;
    }
    public static boolean isCached() {
        return cache != null;
    }

    /** Call this if you ever need to force a fresh reload (e.g. in tests). */
    public static void clearCache() {
        cache = null;
    }

    /** Counts verse blocks by counting green-colored <font> tags in the HTML. */
    private static int countVerses(String html) {
        int count = 0;
        int idx   = 0;
        // Verse numbers are wrapped in <font color=#0B6138>
        String marker = "color=#0B6138";
        while ((idx = html.indexOf(marker, idx)) != -1) {
            count++;
            idx += marker.length();
        }
        return Math.max(count, 1);
    }
}