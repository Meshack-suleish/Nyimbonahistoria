package com.nyimbonahistoria;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatDelegate;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.nyimbonahistoria.databinding.LayoutSettingsSheetBinding;

public class SettingsBottomSheet extends BottomSheetDialogFragment {

    private LayoutSettingsSheetBinding binding;

    private static final String KEY_NIGHT_MODE = "night_mode";
    private static final String PREFS_NAME     = "com.nyimbonahistoria_preferences";
    private static final String DEVELOPER_MAIL = "meshackmussa21@gmail.com";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = LayoutSettingsSheetBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        setupThemeToggle();
        setupAppVersion();
        setupClickListeners();
    }

    private void setupThemeToggle() {
        int current = AppCompatDelegate.getDefaultNightMode();

        binding.switchDarkMode.setOnCheckedChangeListener(null);
        binding.switchDarkMode.setChecked(current == AppCompatDelegate.MODE_NIGHT_YES);

        binding.switchDarkMode.setOnCheckedChangeListener((btn, isChecked) -> {
            int currentMode = AppCompatDelegate.getDefaultNightMode();
            int newMode = isChecked
                    ? AppCompatDelegate.MODE_NIGHT_YES
                    : AppCompatDelegate.MODE_NIGHT_NO;

            if (currentMode == newMode) return;

            requireContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    .edit()
                    .putInt(KEY_NIGHT_MODE, newMode)
                    .apply();

            AppCompatDelegate.setDefaultNightMode(newMode);
        });
    }

    private void setupAppVersion() {
        try {
            String version = requireContext().getPackageManager()
                    .getPackageInfo(requireContext().getPackageName(), 0).versionName;
            binding.tvAppVersion.setText(version);
        } catch (Exception e) {
            binding.tvAppVersion.setText("1.0.0");
        }
    }

    private void setupClickListeners() {
        binding.rowContact.setOnClickListener(v -> sendMail());
        binding.rowRate.setOnClickListener(v -> sendMail());
    }

    private void sendMail() {
        Intent intent = new Intent(Intent.ACTION_SENDTO);
        intent.setData(Uri.parse("mailto:"));
        intent.putExtra(Intent.EXTRA_EMAIL, new String[]{DEVELOPER_MAIL});
        intent.putExtra(Intent.EXTRA_SUBJECT, "Nyimbo na Historia App");
        startActivity(intent);
    }

    @Override
    public int getTheme() {
        return R.style.BottomSheetDialogTheme;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}