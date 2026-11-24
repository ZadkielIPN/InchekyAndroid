package com.example.inchekyandroid.ui.home;

import android.os.Build;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

final class ImeInsetsHelper {
    private ImeInsetsHelper() {
    }

    static void configure(Window window, View insetTarget) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
            setLegacyResizeMode(window);
            return;
        }

        window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_NOTHING);
        int left = insetTarget.getPaddingLeft();
        int top = insetTarget.getPaddingTop();
        int right = insetTarget.getPaddingRight();
        int bottom = insetTarget.getPaddingBottom();
        ViewCompat.setOnApplyWindowInsetsListener(insetTarget, (view, windowInsets) -> {
            Insets ime = windowInsets.getInsets(WindowInsetsCompat.Type.ime());
            Insets navigation = windowInsets.getInsets(
                    WindowInsetsCompat.Type.navigationBars());
            int bottomInset = Math.max(0, ime.bottom - navigation.bottom);
            view.setPadding(left, top, right, bottom + bottomInset);
            return windowInsets;
        });
        ViewCompat.requestApplyInsets(insetTarget);
    }

    // API 26-29 need adjustResize to expose IME insets to AndroidX compat.
    @SuppressWarnings("deprecation")
    private static void setLegacyResizeMode(Window window) {
        window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
    }
}
