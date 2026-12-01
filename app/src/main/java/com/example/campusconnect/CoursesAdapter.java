package com.example.campusconnect;

import android.content.Context;
import android.view.ContextMenu;
import android.view.LayoutInflater;
import android.view.MenuInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.RecyclerView;

import com.example.campusconnect.databinding.ItemCourseBinding;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * CoursesAdapter: Custom RecyclerView adapter presenting enrolled courses inside MaterialCardViews.
 *
 * <p>Assignment 3 (Custom Adapter, Context Menu & Popup Menu):
 * <ul>
 *     <li>Supports item click, long-press ContextMenu creation, and three-dot PopupMenu triggers via {@link OnCourseActionListener}.</li>
 *     <li>Uses {@link DiffUtil} in {@link #submitList(List)} for efficient animated updates.</li>
 * </ul>
 */
public class CoursesAdapter extends RecyclerView.Adapter<CoursesAdapter.CourseViewHolder> {

    /**
     * Listener interface for course card user interactions.
     */
    public interface OnCourseActionListener {
        void onCourseClick(Course course, int position);

        void onCourseLongPress(Course course, int position);

        void onCourseMoreClick(Course course, int position, View anchorView);
    }

    private final List<Course> courseList = new ArrayList<>();
    @Nullable
    private final OnCourseActionListener listener;
    @Nullable
    private Course contextMenuCourse;

    public CoursesAdapter(List<Course> initialCourses) {
        this(initialCourses, null);
    }

    public CoursesAdapter(List<Course> initialCourses, @Nullable OnCourseActionListener listener) {
        this.listener = listener;
        if (initialCourses != null) {
            this.courseList.addAll(initialCourses);
        }
    }

    /**
     * Replaces the displayed courses using {@link DiffUtil} to dispatch granular item animations.
     */
    public void submitList(List<Course> newCourses) {
        final List<Course> updated = newCourses != null ? new ArrayList<>(newCourses) : new ArrayList<>();
        DiffUtil.DiffResult diffResult = DiffUtil.calculateDiff(new DiffUtil.Callback() {
            @Override
            public int getOldListSize() {
                return courseList.size();
            }

            @Override
            public int getNewListSize() {
                return updated.size();
            }

            @Override
            public boolean areItemsTheSame(int oldItemPosition, int newItemPosition) {
                return courseList.get(oldItemPosition).getId() == updated.get(newItemPosition).getId();
            }

            @Override
            public boolean areContentsTheSame(int oldItemPosition, int newItemPosition) {
                Course oldCourse = courseList.get(oldItemPosition);
                Course newCourse = updated.get(newItemPosition);
                return oldCourse.getCreditHours() == newCourse.getCreditHours()
                        && oldCourse.isFavorite() == newCourse.isFavorite()
                        && Objects.equals(oldCourse.getName(), newCourse.getName())
                        && Objects.equals(oldCourse.getCode(), newCourse.getCode())
                        && Objects.equals(oldCourse.getInstructor(), newCourse.getInstructor());
            }
        });
        courseList.clear();
        courseList.addAll(updated);
        diffResult.dispatchUpdatesTo(this);
    }

    /**
     * Returns the course associated with the most recently opened ContextMenu, or null if none.
     */
    @Nullable
    public Course getContextMenuCourse() {
        return contextMenuCourse;
    }

    @NonNull
    @Override
    public CourseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemCourseBinding binding = ItemCourseBinding.inflate(
                LayoutInflater.from(parent.getContext()),
                parent,
                false
        );
        return new CourseViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull CourseViewHolder holder, int position) {
        Course course = courseList.get(position);
        holder.bind(course);
    }

    @Override
    public int getItemCount() {
        return courseList.size();
    }

    class CourseViewHolder extends RecyclerView.ViewHolder implements View.OnCreateContextMenuListener {
        private final ItemCourseBinding binding;

        CourseViewHolder(ItemCourseBinding binding) {
            super(binding.getRoot());
            this.binding = binding;

            binding.getRoot().setOnCreateContextMenuListener(this);

            binding.getRoot().setOnClickListener(v -> {
                int pos = getBindingAdapterPosition();
                if (pos != RecyclerView.NO_POSITION && listener != null) {
                    listener.onCourseClick(courseList.get(pos), pos);
                }
            });

            binding.btnCourseMore.setOnClickListener(v -> {
                int pos = getBindingAdapterPosition();
                if (pos != RecyclerView.NO_POSITION && listener != null) {
                    listener.onCourseMoreClick(courseList.get(pos), pos, v);
                }
            });
        }

        void bind(Course course) {
            Context context = itemView.getContext();
            binding.tvCourseName.setText(course.getName());
            binding.tvCourseCode.setText(context.getString(R.string.label_course_code, course.getCode()));
            binding.tvCourseInstructor.setText(context.getString(R.string.label_instructor, course.getInstructor()));
            binding.tvCourseCredits.setText(context.getString(R.string.label_credits, course.getCreditHours()));
            binding.imgCourseFavorite.setVisibility(course.isFavorite() ? View.VISIBLE : View.GONE);
        }

        @Override
        public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
            int pos = getBindingAdapterPosition();
            if (pos == RecyclerView.NO_POSITION) {
                return;
            }
            Course selected = courseList.get(pos);
            contextMenuCourse = selected;
            if (listener != null) {
                listener.onCourseLongPress(selected, pos);
            }
            menu.setHeaderTitle(selected.getName());
            new MenuInflater(v.getContext()).inflate(R.menu.context_course, menu);
        }
    }
}
