package com.example.campusconnect;

import android.content.Context;
import android.graphics.Typeface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.RecyclerView;

import com.example.campusconnect.databinding.ItemNotificationBinding;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * NotificationsAdapter: Custom RecyclerView adapter presenting campus alerts and notices.
 *
 * <p>Assignment 3 (Custom Adapter & Popup Menu):
 * <ul>
 *     <li>Supports item click, long-press, and three-dot PopupMenu triggers via {@link OnNotificationActionListener}.</li>
 *     <li>Visually distinguishes unread vs. read notifications and updates via {@link DiffUtil}.</li>
 * </ul>
 */
public class NotificationsAdapter extends RecyclerView.Adapter<NotificationsAdapter.NotificationViewHolder> {

    /**
     * Listener interface for notification card interactions.
     */
    public interface OnNotificationActionListener {
        void onNotificationClick(NotificationItem item, int position);

        void onNotificationLongPress(NotificationItem item, int position);

        void onNotificationMoreClick(NotificationItem item, int position, View anchorView);
    }

    private final List<NotificationItem> notificationList = new ArrayList<>();
    @Nullable
    private final OnNotificationActionListener listener;

    public NotificationsAdapter(List<NotificationItem> initialItems) {
        this(initialItems, null);
    }

    public NotificationsAdapter(
            List<NotificationItem> initialItems,
            @Nullable OnNotificationActionListener listener
    ) {
        this.listener = listener;
        if (initialItems != null) {
            this.notificationList.addAll(initialItems);
        }
    }

    /**
     * Replaces the displayed notifications using {@link DiffUtil}.
     */
    public void submitList(List<NotificationItem> newItems) {
        final List<NotificationItem> updated = newItems != null ? new ArrayList<>(newItems) : new ArrayList<>();
        DiffUtil.DiffResult diffResult = DiffUtil.calculateDiff(new DiffUtil.Callback() {
            @Override
            public int getOldListSize() {
                return notificationList.size();
            }

            @Override
            public int getNewListSize() {
                return updated.size();
            }

            @Override
            public boolean areItemsTheSame(int oldItemPosition, int newItemPosition) {
                return notificationList.get(oldItemPosition).getId() == updated.get(newItemPosition).getId();
            }

            @Override
            public boolean areContentsTheSame(int oldItemPosition, int newItemPosition) {
                NotificationItem oldItem = notificationList.get(oldItemPosition);
                NotificationItem newItem = updated.get(newItemPosition);
                return oldItem.getIconResId() == newItem.getIconResId()
                        && oldItem.isRead() == newItem.isRead()
                        && Objects.equals(oldItem.getTitle(), newItem.getTitle())
                        && Objects.equals(oldItem.getMessage(), newItem.getMessage())
                        && Objects.equals(oldItem.getTime(), newItem.getTime());
            }
        });
        notificationList.clear();
        notificationList.addAll(updated);
        diffResult.dispatchUpdatesTo(this);
    }

    @NonNull
    @Override
    public NotificationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemNotificationBinding binding = ItemNotificationBinding.inflate(
                LayoutInflater.from(parent.getContext()),
                parent,
                false
        );
        return new NotificationViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull NotificationViewHolder holder, int position) {
        NotificationItem item = notificationList.get(position);
        holder.bind(item);
    }

    @Override
    public int getItemCount() {
        return notificationList.size();
    }

    class NotificationViewHolder extends RecyclerView.ViewHolder {
        private final ItemNotificationBinding binding;

        NotificationViewHolder(ItemNotificationBinding binding) {
            super(binding.getRoot());
            this.binding = binding;

            binding.getRoot().setOnClickListener(v -> {
                int pos = getBindingAdapterPosition();
                if (pos != RecyclerView.NO_POSITION && listener != null) {
                    listener.onNotificationClick(notificationList.get(pos), pos);
                }
            });

            binding.getRoot().setOnLongClickListener(v -> {
                int pos = getBindingAdapterPosition();
                if (pos != RecyclerView.NO_POSITION && listener != null) {
                    listener.onNotificationLongPress(notificationList.get(pos), pos);
                    return true;
                }
                return false;
            });

            binding.btnNotifMore.setOnClickListener(v -> {
                int pos = getBindingAdapterPosition();
                if (pos != RecyclerView.NO_POSITION && listener != null) {
                    listener.onNotificationMoreClick(notificationList.get(pos), pos, v);
                }
            });
        }

        void bind(NotificationItem item) {
            Context context = itemView.getContext();
            binding.imgNotifIcon.setImageDrawable(ContextCompat.getDrawable(context, item.getIconResId()));
            binding.tvNotifTitle.setText(item.getTitle());
            binding.tvNotifMessage.setText(item.getMessage());
            binding.tvNotifTime.setText(item.getTime());

            boolean isRead = item.isRead();
            binding.viewNotifUnreadDot.setVisibility(isRead ? View.GONE : View.VISIBLE);
            binding.tvNotifTitle.setTypeface(null, isRead ? Typeface.NORMAL : Typeface.BOLD);
            binding.tvNotifTitle.setTextColor(ContextCompat.getColor(
                    context,
                    isRead ? R.color.on_surface_variant : R.color.on_surface
            ));
            binding.cardNotificationItem.setAlpha(isRead ? 0.85f : 1.0f);
        }
    }
}
