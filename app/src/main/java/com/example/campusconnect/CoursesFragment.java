package com.example.campusconnect;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.PopupMenu;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.campusconnect.databinding.DialogCourseEditBinding;
import com.example.campusconnect.databinding.FragmentCoursesBinding;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * CoursesFragment: Displays SQLite-backed courses with a default {@link ArrayAdapter}
 * filter/sort dropdown, custom {@link CoursesAdapter}, ContextMenu (long-press),
 * PopupMenu (three-dot button), and Add/Edit/Delete/Details dialogs.
 *
 * <p>Assignment 3: Demonstrates SQLite persistence, default ArrayAdapter + custom RecyclerView
 * adapter, ContextMenu, PopupMenu, Add/Edit dialog validation, and empty-state handling.
 */
public class CoursesFragment extends Fragment implements CoursesAdapter.OnCourseActionListener {

    private static final String STATE_FILTER_INDEX = "state_filter_index";
    private static final String STATE_SEARCH_QUERY = "state_search_query";

    private static final int FILTER_ALL = 0;
    private static final int FILTER_3_CREDITS = 1;
    private static final int FILTER_4_CREDITS = 2;
    private static final int FILTER_FAVORITES = 3;
    private static final int SORT_NAME_AZ = 4;
    private static final int SORT_CREDITS_DESC = 5;

    private FragmentCoursesBinding binding;
    private CampusDbHelper dbHelper;
    private CoursesAdapter adapter;
    private final List<Course> allCourses = new ArrayList<>();

    private int selectedFilterIndex = FILTER_ALL;
    private String searchQuery = "";

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (savedInstanceState != null) {
            selectedFilterIndex = savedInstanceState.getInt(STATE_FILTER_INDEX, FILTER_ALL);
            searchQuery = savedInstanceState.getString(STATE_SEARCH_QUERY, "");
        }
        dbHelper = CampusDbHelper.getInstance(requireContext());
    }

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        binding = FragmentCoursesBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        setupFilterDropdown();
        setupRecyclerView();
        reloadFromDatabase();
    }

    @Override
    public void onResume() {
        super.onResume();
        reloadFromDatabase();
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(STATE_FILTER_INDEX, selectedFilterIndex);
        outState.putString(STATE_SEARCH_QUERY, searchQuery);
    }

    /**
     * Configures the default {@link ArrayAdapter} dropdown for filtering and sorting courses.
     */
    private void setupFilterDropdown() {
        String[] filterOptions = new String[]{
                getString(R.string.filter_all_courses),
                getString(R.string.filter_3_credits),
                getString(R.string.filter_4_credits),
                getString(R.string.filter_favorites),
                getString(R.string.sort_name_az),
                getString(R.string.sort_credits_desc)
        };

        ArrayAdapter<String> filterAdapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_dropdown_item_1line,
                filterOptions
        );
        binding.dropdownCourseFilter.setAdapter(filterAdapter);

        if (selectedFilterIndex < 0 || selectedFilterIndex >= filterOptions.length) {
            selectedFilterIndex = FILTER_ALL;
        }
        binding.dropdownCourseFilter.setText(filterOptions[selectedFilterIndex], false);

        binding.dropdownCourseFilter.setOnItemClickListener((parent, view, position, id) -> {
            selectedFilterIndex = position;
            applyFilterAndSearch();
        });
    }

    private void setupRecyclerView() {
        adapter = new CoursesAdapter(new ArrayList<>(), this);
        binding.rvCourses.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvCourses.setAdapter(adapter);
        registerForContextMenu(binding.rvCourses);
    }

    /**
     * Reloads all courses from SQLite and reapplies current filter and search criteria.
     */
    public void reloadFromDatabase() {
        if (dbHelper == null) {
            dbHelper = CampusDbHelper.getInstance(requireContext());
        }
        allCourses.clear();
        allCourses.addAll(dbHelper.getAllCourses());
        if (binding != null) {
            applyFilterAndSearch();
        }
    }

    /**
     * Updates the active search query from the toolbar SearchView and refreshes the list.
     */
    public void setSearchQuery(@Nullable String query) {
        searchQuery = query != null ? query.trim() : "";
        if (binding != null) {
            applyFilterAndSearch();
        }
    }

    private void applyFilterAndSearch() {
        List<Course> filtered = new ArrayList<>();
        String normalizedQuery = searchQuery.toLowerCase(Locale.getDefault());

        for (Course course : allCourses) {
            if (!matchesFilter(course)) {
                continue;
            }
            if (!normalizedQuery.isEmpty() && !matchesSearch(course, normalizedQuery)) {
                continue;
            }
            filtered.add(course);
        }

        if (selectedFilterIndex == SORT_NAME_AZ) {
            Collections.sort(filtered, Comparator.comparing(
                    c -> c.getName().toLowerCase(Locale.getDefault())
            ));
        } else if (selectedFilterIndex == SORT_CREDITS_DESC) {
            Collections.sort(filtered, (a, b) -> Integer.compare(b.getCreditHours(), a.getCreditHours()));
        }

        adapter.submitList(filtered);
        boolean isEmpty = filtered.isEmpty();
        binding.tvEmptyCourses.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        binding.rvCourses.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
    }

    private boolean matchesFilter(Course course) {
        switch (selectedFilterIndex) {
            case FILTER_3_CREDITS:
                return course.getCreditHours() == 3;
            case FILTER_4_CREDITS:
                return course.getCreditHours() == 4;
            case FILTER_FAVORITES:
                return course.isFavorite();
            default:
                return true;
        }
    }

    private boolean matchesSearch(Course course, String query) {
        return course.getName().toLowerCase(Locale.getDefault()).contains(query)
                || course.getCode().toLowerCase(Locale.getDefault()).contains(query)
                || course.getInstructor().toLowerCase(Locale.getDefault()).contains(query);
    }

    // ==================== Course Clicks, ContextMenu & PopupMenu ====================

    @Override
    public void onCourseClick(Course course, int position) {
        showCourseDetailsDialog(course);
    }

    @Override
    public void onCourseLongPress(Course course, int position) {
        // Real ContextMenu is inflated by CourseViewHolder.onCreateContextMenu
    }

    @Override
    public void onCourseMoreClick(Course course, int position, View anchorView) {
        PopupMenu popup = new PopupMenu(requireContext(), anchorView);
        popup.getMenuInflater().inflate(R.menu.popup_course, popup.getMenu());
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            popup.setForceShowIcon(true);
        }

        MenuItem favItem = popup.getMenu().findItem(R.id.popup_course_favorite);
        if (favItem != null) {
            favItem.setTitle(course.isFavorite()
                    ? R.string.menu_unmark_favorite
                    : R.string.menu_mark_favorite);
        }

        popup.setOnMenuItemClickListener(item -> handleCoursePopupMenuItem(item, course));
        popup.show();
    }

    private boolean handleCoursePopupMenuItem(MenuItem item, Course course) {
        int id = item.getItemId();
        if (id == R.id.popup_course_details) {
            showCourseDetailsDialog(course);
            return true;
        } else if (id == R.id.popup_course_share) {
            shareCourse(course);
            return true;
        } else if (id == R.id.popup_course_favorite) {
            toggleCourseFavorite(course);
            return true;
        }
        return false;
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id != R.id.context_course_details
                && id != R.id.context_course_edit
                && id != R.id.context_course_delete) {
            return super.onContextItemSelected(item);
        }

        Course selected = adapter != null ? adapter.getContextMenuCourse() : null;
        if (selected == null) {
            return super.onContextItemSelected(item);
        }

        if (id == R.id.context_course_details) {
            showCourseDetailsDialog(selected);
            return true;
        } else if (id == R.id.context_course_edit) {
            showCourseEditDialog(selected);
            return true;
        } else {
            confirmDeleteCourse(selected);
            return true;
        }
    }

    // ==================== Course Actions & Dialogs ====================

    public void showAddCourseDialog() {
        showCourseEditDialog(null);
    }

    private void showCourseEditDialog(@Nullable Course existingCourse) {
        if (!isAdded()) {
            return;
        }
        DialogCourseEditBinding dialogBinding = DialogCourseEditBinding.inflate(getLayoutInflater());
        boolean isEdit = existingCourse != null;

        if (isEdit) {
            dialogBinding.etCourseName.setText(existingCourse.getName());
            dialogBinding.etCourseCode.setText(existingCourse.getCode());
            dialogBinding.etCourseInstructor.setText(existingCourse.getInstructor());
            dialogBinding.etCourseCredits.setText(String.valueOf(existingCourse.getCreditHours()));
        }

        AlertDialog dialog = new MaterialAlertDialogBuilder(requireContext())
                .setTitle(isEdit ? R.string.dialog_edit_course_title : R.string.dialog_add_course_title)
                .setView(dialogBinding.getRoot())
                .setPositiveButton(R.string.btn_save, null)
                .setNegativeButton(R.string.btn_cancel, (d, which) -> d.dismiss())
                .create();

        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            dialogBinding.tilCourseName.setError(null);
            dialogBinding.tilCourseCode.setError(null);
            dialogBinding.tilCourseInstructor.setError(null);
            dialogBinding.tilCourseCredits.setError(null);

            String name = dialogBinding.etCourseName.getText() != null
                    ? dialogBinding.etCourseName.getText().toString().trim() : "";
            String code = dialogBinding.etCourseCode.getText() != null
                    ? dialogBinding.etCourseCode.getText().toString().trim() : "";
            String instructor = dialogBinding.etCourseInstructor.getText() != null
                    ? dialogBinding.etCourseInstructor.getText().toString().trim() : "";
            String creditsText = dialogBinding.etCourseCredits.getText() != null
                    ? dialogBinding.etCourseCredits.getText().toString().trim() : "";

            if (!ValidationUtils.isNotEmpty(name)) {
                dialogBinding.tilCourseName.setError(getString(R.string.err_empty_course_name));
                dialogBinding.etCourseName.requestFocus();
                return;
            }
            if (!ValidationUtils.isNotEmpty(code)) {
                dialogBinding.tilCourseCode.setError(getString(R.string.err_empty_course_code));
                dialogBinding.etCourseCode.requestFocus();
                return;
            }
            if (!ValidationUtils.isNotEmpty(instructor)) {
                dialogBinding.tilCourseInstructor.setError(getString(R.string.err_empty_instructor));
                dialogBinding.etCourseInstructor.requestFocus();
                return;
            }
            int creditHours = ValidationUtils.parseCreditHours(creditsText);
            if (creditHours < 0) {
                dialogBinding.tilCourseCredits.setError(getString(R.string.err_invalid_credit_hours));
                dialogBinding.etCourseCredits.requestFocus();
                return;
            }

            if (isEdit) {
                Course updated = new Course(
                        existingCourse.getId(),
                        name,
                        code,
                        instructor,
                        creditHours,
                        existingCourse.isFavorite()
                );
                dbHelper.updateCourse(updated);
                showFeedback(getString(R.string.msg_course_updated));
            } else {
                Course created = new Course(name, code, instructor, creditHours);
                dbHelper.insertCourse(created);
                showFeedback(getString(R.string.msg_course_added));
            }

            reloadFromDatabase();
            dialog.dismiss();
        }));

        dialog.show();
    }

    private void showCourseDetailsDialog(Course course) {
        if (!isAdded()) {
            return;
        }
        String status = getString(course.isFavorite() ? R.string.status_favorite : R.string.status_standard);
        String message = getString(
                R.string.course_details_message,
                course.getCode(),
                course.getInstructor(),
                course.getCreditHours(),
                status
        );

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(course.getName())
                .setMessage(message)
                .setPositiveButton(R.string.btn_close, (d, which) -> d.dismiss())
                .setNeutralButton(R.string.menu_edit, (d, which) -> showCourseEditDialog(course))
                .show();
    }

    private void confirmDeleteCourse(Course course) {
        if (!isAdded()) {
            return;
        }
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.dialog_delete_course_title)
                .setMessage(getString(R.string.dialog_delete_course_msg, course.getName()))
                .setPositiveButton(R.string.menu_delete, (d, which) -> {
                    dbHelper.deleteCourse(course.getId());
                    reloadFromDatabase();
                    showFeedback(getString(R.string.msg_course_deleted));
                })
                .setNegativeButton(R.string.btn_cancel, (d, which) -> d.dismiss())
                .show();
    }

    private void toggleCourseFavorite(Course course) {
        boolean newFavorite = !course.isFavorite();
        dbHelper.updateCourseFavorite(course.getId(), newFavorite);
        reloadFromDatabase();
        showFeedback(getString(
                newFavorite ? R.string.msg_course_favorite_added : R.string.msg_course_favorite_removed
        ));
    }

    private void shareCourse(Course course) {
        String shareSubject = getString(R.string.share_course_subject, course.getName(), course.getCode());
        String shareText = getString(
                R.string.share_course_text,
                course.getName(),
                course.getCode(),
                course.getInstructor(),
                course.getCreditHours()
        );

        Intent sendIntent = new Intent(Intent.ACTION_SEND);
        sendIntent.setType("text/plain");
        sendIntent.putExtra(Intent.EXTRA_SUBJECT, shareSubject);
        sendIntent.putExtra(Intent.EXTRA_TEXT, shareText);

        try {
            startActivity(Intent.createChooser(sendIntent, getString(R.string.share_course_chooser)));
        } catch (ActivityNotFoundException e) {
            Toast.makeText(requireContext(), R.string.err_no_share_app, Toast.LENGTH_SHORT).show();
        }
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

