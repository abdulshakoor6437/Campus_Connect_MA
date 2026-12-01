package com.example.campusconnect;

import android.os.Bundle;
import android.view.MenuItem;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.campusconnect.databinding.ActivityNotificationsBinding;

/**
 * NotificationsActivity: Thin host Activity embedding {@link NotificationsFragment}
 * so existing explicit Intents to NotificationsActivity continue to work seamlessly.
 *
 * <p>Assignment 3 (Tab & Fragment Reuse): Delegates SQLite-backed list, PopupMenu,
 * and read/unread click handling to {@link NotificationsFragment}.
 */
public class NotificationsActivity extends AppCompatActivity {

    private ActivityNotificationsBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        EdgeToEdge.enable(this);
        super.onCreate(savedInstanceState);
        binding = ActivityNotificationsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.layoutNotificationsRoot, (v, windowInsets) -> {
            Insets insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());
            binding.toolbarNotifications.setPadding(
                    binding.toolbarNotifications.getPaddingLeft(),
                    insets.top,
                    binding.toolbarNotifications.getPaddingRight(),
                    binding.toolbarNotifications.getPaddingBottom()
            );
            v.setPadding(insets.left, 0, insets.right, insets.bottom);
            return windowInsets;
        });

        setupToolbar();

        if (savedInstanceState == null) {
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragmentContainerNotifications, new NotificationsFragment())
                    .commit();
        }
    }

    private void setupToolbar() {
        setSupportActionBar(binding.toolbarNotifications);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        binding.toolbarNotifications.setNavigationOnClickListener(v -> finish());
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
