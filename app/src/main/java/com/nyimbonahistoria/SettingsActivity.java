package com.nyimbonahistoria;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.nyimbonahistoria.databinding.ActivitySettingsBinding;

public class SettingsActivity extends AppCompatActivity {

    private ActivitySettingsBinding binding;

    private static final String KEY_NIGHT_MODE  = "night_mode";
    private static final String PREFS_NAME    = "com.nyimbonahistoria_preferences";
    private static final String DEVELOPER_MAIL  = "meshackmussa21@gmail.com";

    public static void start(Context context) {
        context.startActivity(new Intent(context, SettingsActivity.class));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
//        applyStoredTheme();
        super.onCreate(savedInstanceState);
        binding = ActivitySettingsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        setupThemeToggle();
        setupAppVersion();
        setupClickListeners();
    }

    // ─────────────────────────────────────────────
    //  Setup
    // ─────────────────────────────────────────────

    private void setupThemeToggle() {
        int current = AppCompatDelegate.getDefaultNightMode();

        // Set initial state without triggering the listener
        binding.switchDarkMode.setOnCheckedChangeListener(null);
        binding.switchDarkMode.setChecked(current == AppCompatDelegate.MODE_NIGHT_YES);

        binding.switchDarkMode.setOnCheckedChangeListener((btn, isChecked) -> {
            int currentMode = AppCompatDelegate.getDefaultNightMode();
            int newMode = isChecked
                    ? AppCompatDelegate.MODE_NIGHT_YES
                    : AppCompatDelegate.MODE_NIGHT_NO;

            // Guard: skip if already in the requested mode
            if (currentMode == newMode) return;

            getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
                    .edit()
                    .putInt(KEY_NIGHT_MODE, newMode)
                    .apply();

            AppCompatDelegate.setDefaultNightMode(newMode);
        });
    }

    private void setupAppVersion() {
        try {
            String version = getPackageManager()
                    .getPackageInfo(getPackageName(), 0).versionName;
            binding.tvAppVersion.setText(version);
        } catch (Exception e) {
            binding.tvAppVersion.setText("1.0.0");
        }
    }

    private void setupClickListeners() {
        binding.rowContact.setOnClickListener(v -> sendMail());
        binding.rowRate.setOnClickListener(v -> openPlayStore());
    }

    // ─────────────────────────────────────────────
    //  Actions
    // ─────────────────────────────────────────────

    private void sendMail() {
        Intent intent = new Intent(Intent.ACTION_SENDTO);
        intent.setData(Uri.parse("mailto:"));
        intent.putExtra(Intent.EXTRA_EMAIL, new String[]{DEVELOPER_MAIL});
        intent.putExtra(Intent.EXTRA_SUBJECT, "Nyimbo na Historia App");
        startActivity(intent);
    }

    private void openPlayStore() {
        Toast.makeText(this, "Coming soon!", Toast.LENGTH_SHORT).show();
    }

    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) { finish(); return true; }
        return super.onOptionsItemSelected(item);
    }
}