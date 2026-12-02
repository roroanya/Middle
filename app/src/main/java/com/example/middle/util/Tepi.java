package com.example.middle.util;

import android.view.View;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public final class Tepi {
    private Tepi() {}

    public static void terapkan(View root) {
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets b = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            float d = v.getResources().getDisplayMetrics().density;
            int samping = (int) (20 * d);
            int vertikal = (int) (16 * d);
            v.setPadding(b.left + samping, b.top + vertikal,
                    b.right + samping, b.bottom + vertikal);
            return insets;
        });
    }
}