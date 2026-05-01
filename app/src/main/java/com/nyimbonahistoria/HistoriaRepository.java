package com.nyimbonahistoria;

import android.content.Context;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class HistoriaRepository {

    private static Map<Integer, Historia> cache = null;

    public static Historia getForHymn(Context context, int hymnNumber) {
        if (cache == null) cache = load(context);
        return cache.get(hymnNumber);
    }

    private static Map<Integer, Historia> load(Context context) {
        Map<Integer, Historia> map = new HashMap<>();
        try {
            InputStream is  = context.getResources().openRawResource(R.raw.historia);
            byte[] buf = new byte[is.available()];
            //noinspection ResultOfMethodCallIgnored
            is.read(buf);
            is.close();

            JSONArray arr = new JSONArray(new String(buf, StandardCharsets.UTF_8));
            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = arr.getJSONObject(i);
                int    number    = obj.getInt("number");
                String mwandishi = obj.optString("mwandishi", "");
                String maelezo   = obj.optString("maelezo", "");
                map.put(number, new Historia(number, mwandishi, maelezo));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return map;
    }
}