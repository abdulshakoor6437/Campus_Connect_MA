package com.example.campusconnect;

import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.appbar.MaterialToolbar;

/** Shared toolbar and window-inset setup for the new tool screens. */
public abstract class ToolActivity extends AppCompatActivity {

    protected void setUpScreen(View root, MaterialToolbar toolbar) {
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, windowInsets) -> {
            Insets insets = windowInsets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(insets.left, insets.top, insets.right, insets.bottom);
            return windowInsets;
        });
        toolbar.setNavigationOnClickListener(v -> finish());
    }
}
