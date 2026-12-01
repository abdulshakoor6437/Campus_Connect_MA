package com.example.campusconnect;

import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.example.campusconnect.databinding.ActivityCoursesBinding;

/**
 * CoursesActivity: Thin host Activity embedding {@link CoursesFragment}
 * so existing explicit Intents to CoursesActivity continue to work seamlessly.
 *
 * <p>Assignment 3 (Tab & Fragment Reuse): Delegates list, SQLite, ContextMenu,
 * PopupMenu, and Add/Edit dialog handling to {@link CoursesFragment}.
 */
public class CoursesActivity extends AppCompatActivity {

    private ActivityCoursesBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        EdgeToEdge.enable(this);
        super.onCreate(savedInstanceState);
        binding = ActivityCoursesBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.layoutCoursesRoot, (v, windowInsets) -> {
            Insets insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());
            binding.toolbarCourses.setPadding(
                    binding.toolbarCourses.getPaddingLeft(),
                    insets.top,
                    binding.toolbarCourses.getPaddingRight(),
                    binding.toolbarCourses.getPaddingBottom()
            );
            v.setPadding(insets.left, 0, insets.right, insets.bottom);
            return windowInsets;
        });

        setupToolbar();

        if (savedInstanceState == null) {
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragmentContainerCourses, new CoursesFragment())
                    .commit();
        }
    }

    private void setupToolbar() {
        setSupportActionBar(binding.toolbarCourses);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        binding.toolbarCourses.setNavigationOnClickListener(v -> finish());
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_courses_standalone, menu);
        MenuItem searchItem = menu.findItem(R.id.action_search_courses);
        if (searchItem != null) {
            View actionView = searchItem.getActionView();
            if (actionView instanceof SearchView) {
                SearchView searchView = (SearchView) actionView;
                searchView.setQueryHint(getString(R.string.search_courses_hint));
                searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
                    @Override
                    public boolean onQueryTextSubmit(String query) {
                        CoursesFragment fragment = getHostedFragment();
                        if (fragment != null) {
                            fragment.setSearchQuery(query);
                        }
                        return true;
                    }

                    @Override
                    public boolean onQueryTextChange(String newText) {
                        CoursesFragment fragment = getHostedFragment();
                        if (fragment != null) {
                            fragment.setSearchQuery(newText);
                        }
                        return true;
                    }
                });
            }
        }
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == android.R.id.home) {
            finish();
            return true;
        } else if (id == R.id.action_add_course) {
            CoursesFragment fragment = getHostedFragment();
            if (fragment != null) {
                fragment.showAddCourseDialog();
            }
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Nullable
    private CoursesFragment getHostedFragment() {
        Fragment fragment = getSupportFragmentManager().findFragmentById(R.id.fragmentContainerCourses);
        return fragment instanceof CoursesFragment ? (CoursesFragment) fragment : null;
    }
}
