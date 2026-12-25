package com.example.campusconnect;

import android.Manifest;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.os.Build;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.core.content.ContextCompat;

import com.example.campusconnect.databinding.ActivitySyncBinding;

import java.text.DateFormat;
import java.util.Date;

/** Cloud sync, web service calls (GET / PUT / POST) and a test alert. */
public class SyncActivity extends ToolActivity {

    private ActivitySyncBinding binding;

    private final ActivityResultLauncher<String> notificationPermission =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                if (granted) {
                    sendTestAlert();
                } else {
                    show(getString(R.string.alert_permission_denied));
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        EdgeToEdge.enable(this);
        super.onCreate(savedInstanceState);
        binding = ActivitySyncBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setUpScreen(binding.getRoot(), binding.toolbarTool);

        binding.etCloudUrl.setText(SyncPrefs.getCloudUrl(this));
        binding.btnSync.setOnClickListener(v -> {
            saveUrl();
            show(getString(R.string.working));
            SyncManager.syncCourses(this, this::show);
        });
        binding.btnFetch.setOnClickListener(v -> {
            saveUrl();
            show(getString(R.string.working));
            SyncManager.fetchAnnouncements(this, this::show);
        });
        binding.btnSendFeedback.setOnClickListener(v -> {
            String text = binding.etFeedback.getText() == null
                    ? "" : binding.etFeedback.getText().toString().trim();
            if (text.isEmpty()) {
                binding.etFeedback.setError(getString(R.string.err_empty_feedback));
                return;
            }
            saveUrl();
            show(getString(R.string.working));
            SyncManager.sendFeedback(this, text, this::show);
        });
        binding.btnTestAlert.setOnClickListener(v -> {
            if (Build.VERSION.SDK_INT >= 33
                    && ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS);
            } else {
                sendTestAlert();
            }
        });
        refreshStatus();
    }

    private void saveUrl() {
        SyncPrefs.setCloudUrl(this, binding.etCloudUrl.getText() == null
                ? "" : binding.etCloudUrl.getText().toString());
    }

    private void sendTestAlert() {
        NotificationHelper.broadcast(this,
                getString(R.string.alert_test_title), getString(R.string.alert_test_message));
    }

    private void show(String message) {
        if (isDestroyed()) {
            return;
        }
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
        refreshStatus();
    }

    private void refreshStatus() {
        int count = 0;
        // Reads through the ContentProvider rather than the database helper.
        try (Cursor cursor = getContentResolver()
                .query(CampusProvider.COURSES_URI, new String[]{"id"}, null, null, null)) {
            if (cursor != null) {
                count = cursor.getCount();
            }
        }
        long last = SyncPrefs.getLastSync(this);
        String lastText = last == 0
                ? getString(R.string.sync_never)
                : DateFormat.getDateTimeInstance().format(new Date(last));
        String pending = getString(SyncPrefs.hasPendingChanges(this) ? R.string.yes : R.string.no);
        binding.tvSyncStatus.setText(getString(R.string.sync_status, count, pending, lastText));
    }
}
