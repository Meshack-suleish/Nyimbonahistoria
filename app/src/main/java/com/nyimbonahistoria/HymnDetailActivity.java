package com.nyimbonahistoria;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MenuItem;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.nyimbonahistoria.databinding.ActivityHymnDetailBinding;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class HymnDetailActivity extends AppCompatActivity {

    public static final String EXTRA_HYMN_NUMBER  = "hymn_number";
    public static final String EXTRA_HYMN_TITLE   = "hymn_title";
    public static final String EXTRA_HYMN_CONTENT = "hymn_content";
    public static final String EXTRA_IS_FAVORITE  = "is_favorite";
    private static final String PREFS_NAME = "hymn_favorites";
    private static final String KEY_FAVS   = "favorites";
    private ActivityHymnDetailBinding binding;
    private BottomSheetBehavior<LinearLayout> sheetBehavior;
    private SharedPreferences prefs;
    private boolean isFavorite;
    private int hymnNumber;

    public static void start(Context ctx, Hymn hymn) {
        String title = hymn.getTitles().get("sw");
        if (title == null) title = "";
        Intent intent = new Intent(ctx, HymnDetailActivity.class);
        intent.putExtra(EXTRA_HYMN_NUMBER,  hymn.getNumber());
        intent.putExtra(EXTRA_HYMN_TITLE,   title);
        intent.putExtra(EXTRA_HYMN_CONTENT, hymn.getHtmlContent());
        intent.putExtra(EXTRA_IS_FAVORITE,  hymn.isFavorite());
        ctx.startActivity(intent);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityHymnDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        Intent intent = getIntent();
        hymnNumber    = intent.getIntExtra(EXTRA_HYMN_NUMBER, 0);
        String content = intent.getStringExtra(EXTRA_HYMN_CONTENT);

        // ── Read favorite state from SharedPreferences (not the Intent) ──
        // Intent value can be stale if toggled elsewhere; prefs is always current
        isFavorite = isSavedFavorite(hymnNumber);

        binding.toolbar.setTitle(getString(R.string.hymn_number_label, hymnNumber));

        renderBlocks(HymnContentParser.parse(content));
        setupBottomSheet(hymnNumber);

        // FAB
        updateFabIcon();
        binding.fabFavorite.setOnClickListener(v -> toggleFavorite());
    }

    // ── Toggle + persist + update icon ───────────────────────────────
    private void toggleFavorite() {
        isFavorite = !isFavorite;
        saveFavorite(hymnNumber, isFavorite);
        updateFabIcon();
    }

    private void updateFabIcon() {
        binding.fabFavorite.clearColorFilter();
        binding.fabFavorite.setImageResource(
                isFavorite ? R.drawable.favorite_filled : R.drawable.favorite);
    }

    // ── SharedPreferences helpers ─────────────────────────────────────
    private boolean isSavedFavorite(int number) {
        Set<String> saved = prefs.getStringSet(KEY_FAVS, new HashSet<>());
        return saved.contains(String.valueOf(number));
    }

    private void saveFavorite(int number, boolean favorite) {
        // Must copy — SharedPreferences set reference is not safe to mutate directly
        Set<String> current = new HashSet<>(
                prefs.getStringSet(KEY_FAVS, new HashSet<>()));
        if (favorite) {
            current.add(String.valueOf(number));
        } else {
            current.remove(String.valueOf(number));
        }
        prefs.edit().putStringSet(KEY_FAVS, current).apply();
    }

    // ── Bottom Sheet
    private void setupBottomSheet(int hymnNumber) {
        sheetBehavior = BottomSheetBehavior.from(binding.bottomSheet);
        int maxHeight = (int) (getResources().getDisplayMetrics().heightPixels * 0.85);
        sheetBehavior.setMaxHeight(maxHeight);
        sheetBehavior.setPeekHeight(dp(64));
        sheetBehavior.setHideable(false);
        sheetBehavior.setState(BottomSheetBehavior.STATE_COLLAPSED);

        Historia historia = HistoriaRepository.getForHymn(this, hymnNumber);
        if (historia != null) {
            binding.tvMwandishi.setText(historia.getMwandishi());
            binding.tvMaelezo.setText(historia.getMaelezo());
            binding.tvMwandishi.setVisibility(View.VISIBLE);
            binding.tvMwandishiLabel.setVisibility(View.VISIBLE);
            binding.tvMaelezo.setVisibility(View.VISIBLE);
            binding.layoutNoHistoria.setVisibility(View.GONE);
        } else {
            binding.tvMwandishi.setVisibility(View.GONE);
            binding.tvMwandishiLabel.setVisibility(View.GONE);
            binding.tvMaelezo.setVisibility(View.GONE);
            binding.layoutNoHistoria.setVisibility(View.VISIBLE);
        }

        sheetBehavior.addBottomSheetCallback(new BottomSheetBehavior.BottomSheetCallback() {
            @Override public void onStateChanged(View bottomSheet, int newState) {}
            @Override public void onSlide(View bottomSheet, float slideOffset) {
                binding.tvHistoriaHint.setAlpha(1f - slideOffset);
            }
        });
    }

    // ── Render hymn blocks ────────────────────────────────────────────
    private void renderBlocks(List<HymnContentParser.Block> blocks) {
        LinearLayout container = binding.layoutContent;
        container.removeAllViews();
        for (HymnContentParser.Block block : blocks) {
            switch (block.type) {
                case TITLE:        container.addView(makeTitleView(hymnNumber + ". " + block.text)); break;
                case VERSE_NUM:    container.addView(makeVerseNumView(block.text));     break;
                case LYRIC_LINE:   container.addView(makeLyricView(block.text, false)); break;
                case CHORUS_LABEL: container.addView(makeChorusLabelView(block.text));  break;
                case CHORUS_LINE:  container.addView(makeLyricView(block.text, true));  break;
                case SPACER:       container.addView(makeSpacerView());                 break;
            }
        }
    }

    // ── View factories ────────────────────────────────────────────────
    private TextView makeTitleView(String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
        tv.setTypeface(null, Typeface.BOLD);
        tv.setTextColor(themeColor(R.attr.hymnTextPrimary));
        tv.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(10);
        tv.setLayoutParams(lp);
        return tv;
    }

    private TextView makeVerseNumView(String num) {
        TextView tv = new TextView(this);
        tv.setText(num);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        tv.setTypeface(null, Typeface.BOLD);
        tv.setTextColor(ContextCompat.getColor(this, R.color.primary));
        tv.setBackgroundResource(R.drawable.bg_verse_num_pill);
        tv.setPadding(dp(10), dp(2), dp(10), dp(2));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.topMargin    = dp(16);
        lp.bottomMargin = dp(6);
        tv.setLayoutParams(lp);
        return tv;
    }

    private TextView makeLyricView(String text, boolean isChorus) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        tv.setLineSpacing(dp(2), 1f);
        if (isChorus) {
            tv.setTypeface(null, Typeface.ITALIC);
            tv.setTextColor(themeColor(R.attr.hymnTextSecondary));
            tv.setPaddingRelative(dp(16), 0, 0, 0);
        } else {
            tv.setTextColor(themeColor(R.attr.hymnTextPrimary));
        }
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(2);
        tv.setLayoutParams(lp);
        return tv;
    }

    private TextView makeChorusLabelView(String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        tv.setTypeface(null, Typeface.BOLD);
        tv.setTextColor(themeColor(R.attr.hymnChorusLabel));
        tv.setAllCaps(true);
        tv.setLetterSpacing(0.1f);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.topMargin    = dp(12);
        lp.bottomMargin = dp(4);
        tv.setLayoutParams(lp);
        return tv;
    }

    private View makeSpacerView() {
        View v = new View(this);
        v.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(8)));
        return v;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) { finish(); return true; }
        return super.onOptionsItemSelected(item);
    }

    private int dp(int value) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, value,
                getResources().getDisplayMetrics()));
    }

    private int themeColor(int attrResId) {
        TypedValue tv = new TypedValue();
        getTheme().resolveAttribute(attrResId, tv, true);
        return tv.data;
    }
}