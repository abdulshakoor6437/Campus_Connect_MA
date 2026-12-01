package com.example.campusconnect;

import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.PopupMenu;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.campusconnect.databinding.FragmentNotificationsBinding;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.List;

/**
 * NotificationsFragment: Displays SQLite-backed campus alerts in a RecyclerView
 * with empty-state handling, tap-to-mark-read, and a three-dot PopupMenu.
 *
 * <p>Assignment 3: Demonstrates SQLite persistence, custom {@link NotificationsAdapter},
 * PopupMenu actions (Mark as Read, Delete), and click handling.
 */
public class NotificationsFragment extends Fragment implements NotificationsAdapter.OnNotificationActionListener {

    private FragmentNotificationsBinding binding;
    private CampusDbHelper dbHelper;
    private NotificationsAdapter adapter;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        dbHelper = CampusDbHelper.getInstance(requireContext());
    }

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        binding = FragmentNotificationsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        setupRecyclerView();
        reloadFromDatabase();
    }

    @Override
    public void onResume() {
        super.onResume();
        reloadFromDatabase();
    }

    private void setupRecyclerView() {
        adapter = new NotificationsAdapter(new ArrayList<>(), this);
        binding.rvNotifications.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvNotifications.setAdapter(adapter);
    }

    /**
     * Loads notifications from SQLite and updates the RecyclerView or empty-state view.
     */
    public void reloadFromDatabase() {
        if (dbHelper == null) {
            dbHelper = CampusDbHelper.getInstance(requireContext());
        }
        List<NotificationItem> items = dbHelper.getAllNotifications();
        if (binding == null) {
            return;
        }
        adapter.submitList(items);
        boolean isEmpty = items.isEmpty();
        binding.tvEmptyNotifications.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        binding.rvNotifications.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
    }

    @Override
    public void onNotificationClick(NotificationItem item, int position) {
        if (!item.isRead()) {
            markAsRead(item);
        } else if (isAdded()) {
            new MaterialAlertDialogBuilder(requireContext())
                    .setTitle(item.getTitle())
                    .setMessage(item.getMessage() + "\n\n" + item.getTime())
                    .setPositiveButton(R.string.btn_close, (d, which) -> d.dismiss())
                    .show();
        }
    }

    @Override
    public void onNotificationLongPress(NotificationItem item, int position) {
        if (!item.isRead()) {
            markAsRead(item);
        } else {
            showFeedback(getString(R.string.msg_notif_already_read));
        }
    }

    @Override
    public void onNotificationMoreClick(NotificationItem item, int position, View anchorView) {
        PopupMenu popup = new PopupMenu(requireContext(), anchorView);
        popup.getMenuInflater().inflate(R.menu.popup_notification, popup.getMenu());
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            popup.setForceShowIcon(true);
        }
        MenuItem markReadItem = popup.getMenu().findItem(R.id.popup_notif_mark_read);
        if (markReadItem != null && item.isRead()) {
            markReadItem.setEnabled(false);
        }

        popup.setOnMenuItemClickListener(menuItem -> handlePopupMenuItem(menuItem, item));
        popup.show();
    }

    private boolean handlePopupMenuItem(MenuItem menuItem, NotificationItem item) {
        int id = menuItem.getItemId();
        if (id == R.id.popup_notif_mark_read) {
            markAsRead(item);
            return true;
        } else if (id == R.id.popup_notif_delete) {
            dbHelper.deleteNotification(item.getId());
            reloadFromDatabase();
            showFeedback(getString(R.string.msg_notif_deleted));
            return true;
        }
        return false;
    }

    private void markAsRead(NotificationItem item) {
        if (item.isRead()) {
            showFeedback(getString(R.string.msg_notif_already_read));
            return;
        }
        dbHelper.markNotificationRead(item.getId(), true);
        reloadFromDatabase();
        showFeedback(getString(R.string.msg_notif_marked_read));
    }

    private void showFeedback(String message) {
        if (binding != null) {
            Snackbar.make(binding.getRoot(), message, Snackbar.LENGTH_SHORT).show();
        } else if (isAdded()) {
            Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}

