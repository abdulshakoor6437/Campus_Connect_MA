package com.example.campusconnect;

import android.content.Intent;
import android.content.res.Configuration;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.GravityCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.widget.ViewPager2;

import com.example.campusconnect.databinding.ActivityDashboardBinding;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.tabs.TabLayoutMediator;

/**
 * DashboardActivity: Main host for CampusConnect featuring a Navigation Drawer,
 * 3-tab ViewPager2 + TabLayout (Home, Courses, Notifications), and dynamic Options Menu.
 *
 * <p>Assignment 3:
 * <ul>
 *     <li>Tab Navigation: {@code TabLayout} + {@code ViewPager2} with {@link DashboardPagerAdapter}.</li>
 *     <li>Navigation Drawer: {@code DrawerLayout} + {@code NavigationView} with {@code ActionBarDrawerToggle}
 *     and {@code OnBackPressedCallback}.</li>
 *     <li>Options Menu: Dynamic per-tab toolbar actions using {@code invalidateOptionsMenu()}.</li>
 * </ul>
 */
public class DashboardActivity extends AppCompatActivity implements HomeFragment.TabNavigationHost {

    private static final String STATE_SEARCH_QUERY = "state_dashboard_search_query";

    private ActivityDashboardBinding binding;
    private ActionBarDrawerToggle drawerToggle;
    private TabLayoutMediator tabLayoutMediator;
    private OnBackPressedCallback drawerBackCallback;

    private String userName;
    private String userEmail;
    private String currentSearchQuery = "";
    @Nullable
    private MenuItem searchMenuItem;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        EdgeToEdge.enable(this);
        super.onCreate(savedInstanceState);
        binding = ActivityDashboardBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        if (savedInstanceState != null) {
            currentSearchQuery = savedInstanceState.getString(STATE_SEARCH_QUERY, "");
        }

        applyWindowInsets();
        extractIntentExtras();
        setupToolbarAndDrawer();
        setupTabsAndViewPager();
        setupBackPressedHandling();
    }

    private void applyWindowInsets() {
        final View headerView = binding.navigationView.getHeaderView(0);
        final int baseHeaderTop = headerView != null ? headerView.getPaddingTop() : 0;
        final int baseNavBottom = binding.navigationView.getPaddingBottom();

        ViewCompat.setOnApplyWindowInsetsListener(binding.layoutDashboardRoot, (v, windowInsets) -> {
            Insets insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());
            binding.toolbarDashboard.setPadding(
                    binding.toolbarDashboard.getPaddingLeft(),
                    insets.top,
                    binding.toolbarDashboard.getPaddingRight(),
                    binding.toolbarDashboard.getPaddingBottom()
            );
            v.setPadding(insets.left, 0, insets.right, insets.bottom);
            return windowInsets;
        });

        ViewCompat.setOnApplyWindowInsetsListener(binding.navigationView, (v, windowInsets) -> {
            Insets insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());
            if (headerView != null) {
                headerView.setPadding(
                        headerView.getPaddingLeft(),
                        baseHeaderTop + insets.top,
                        headerView.getPaddingRight(),
                        headerView.getPaddingBottom()
                );
            }
            v.setPadding(v.getPaddingLeft(), 0, v.getPaddingRight(), baseNavBottom + insets.bottom);
            return windowInsets;
        });
    }

    /**
     * Extracts user data passed via Intent extras from LoginActivity with safe defaults.
     */
    private void extractIntentExtras() {
        Intent intent = getIntent();
        if (intent != null) {
            userName = intent.getStringExtra(ValidationUtils.EXTRA_USER_NAME);
            userEmail = intent.getStringExtra(ValidationUtils.EXTRA_USER_EMAIL);
        }

        if (userName == null || userName.isEmpty()) {
            userName = ValidationUtils.DEFAULT_USER_NAME;
        }
        if (userEmail == null || userEmail.isEmpty()) {
            userEmail = ValidationUtils.AUTH_EMAIL;
        }
    }

    /**
     * Configures MaterialToolbar, ActionBarDrawerToggle, drawer header, and navigation items.
     */
    private void setupToolbarAndDrawer() {
        setSupportActionBar(binding.toolbarDashboard);

        drawerToggle = new ActionBarDrawerToggle(
                this,
                binding.drawerLayout,
                binding.toolbarDashboard,
                R.string.nav_drawer_open,
                R.string.nav_drawer_close
        );
        drawerToggle.getDrawerArrowDrawable().setColor(ContextCompat.getColor(this, R.color.on_surface));
        binding.drawerLayout.addDrawerListener(drawerToggle);

        View headerView = binding.navigationView.getHeaderView(0);
        if (headerView != null) {
            TextView tvHeaderName = headerView.findViewById(R.id.tvNavHeaderName);
            TextView tvHeaderEmail = headerView.findViewById(R.id.tvNavHeaderEmail);
            if (tvHeaderName != null) {
                tvHeaderName.setText(userName);
            }
            if (tvHeaderEmail != null) {
                tvHeaderEmail.setText(userEmail);
            }
        }

        binding.navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                navigateToTab(DashboardPagerAdapter.TAB_HOME);
            } else if (id == R.id.nav_courses) {
                navigateToTab(DashboardPagerAdapter.TAB_COURSES);
            } else if (id == R.id.nav_notifications) {
                navigateToTab(DashboardPagerAdapter.TAB_NOTIFICATIONS);
            } else if (id == R.id.nav_profile) {
                launchActivityWithUser(ProfileActivity.class);
            } else if (id == R.id.nav_settings) {
                launchActivityWithUser(SettingsActivity.class);
            } else if (id == R.id.nav_reports) {
                launchActivityWithUser(ReportsActivity.class);
            } else if (id == R.id.nav_help) {
                launchActivityWithUser(HelpActivity.class);
            } else if (id == R.id.nav_sync) {
                launchActivityWithUser(SyncActivity.class);
            } else if (id == R.id.nav_browser) {
                launchActivityWithUser(BrowserActivity.class);
            } else if (id == R.id.nav_map) {
                launchActivityWithUser(MapActivity.class);
            } else if (id == R.id.nav_logout) {
                performLogout();
            }
            binding.drawerLayout.closeDrawer(GravityCompat.START);
            return true;
        });
    }

    /**
     * Configures ViewPager2, TabLayoutMediator, and tab-change synchronization with the drawer and options menu.
     */
    private void setupTabsAndViewPager() {
        DashboardPagerAdapter pagerAdapter = new DashboardPagerAdapter(this, userName, userEmail);
        binding.viewPagerDashboard.setAdapter(pagerAdapter);

        tabLayoutMediator = new TabLayoutMediator(
                binding.tabLayoutDashboard,
                binding.viewPagerDashboard,
                (tab, position) -> {
                    switch (position) {
                        case DashboardPagerAdapter.TAB_COURSES:
                            tab.setText(R.string.tab_courses);
                            tab.setIcon(R.drawable.ic_courses);
                            break;
                        case DashboardPagerAdapter.TAB_NOTIFICATIONS:
                            tab.setText(R.string.tab_notifications);
                            tab.setIcon(R.drawable.ic_notifications);
                            break;
                        case DashboardPagerAdapter.TAB_HOME:
                        default:
                            tab.setText(R.string.tab_home);
                            tab.setIcon(R.drawable.ic_home);
                            break;
                    }
                }
        );
        tabLayoutMediator.attach();

        binding.viewPagerDashboard.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                syncDrawerSelection(position);
                if (position != DashboardPagerAdapter.TAB_COURSES
                        && searchMenuItem != null
                        && searchMenuItem.isActionViewExpanded()) {
                    searchMenuItem.collapseActionView();
                }
                invalidateOptionsMenu();
            }
        });

        syncDrawerSelection(binding.viewPagerDashboard.getCurrentItem());
    }

    private void setupBackPressedHandling() {
        drawerBackCallback = new OnBackPressedCallback(false) {
            @Override
            public void handleOnBackPressed() {
                if (binding.drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    binding.drawerLayout.closeDrawer(GravityCompat.START);
                }
            }
        };
        getOnBackPressedDispatcher().addCallback(this, drawerBackCallback);

        binding.drawerLayout.addDrawerListener(new androidx.drawerlayout.widget.DrawerLayout.SimpleDrawerListener() {
            @Override
            public void onDrawerOpened(View drawerView) {
                drawerBackCallback.setEnabled(true);
            }

            @Override
            public void onDrawerClosed(View drawerView) {
                drawerBackCallback.setEnabled(false);
            }
        });
    }

    private void syncDrawerSelection(int tabPosition) {
        if (tabPosition == DashboardPagerAdapter.TAB_COURSES) {
            binding.navigationView.setCheckedItem(R.id.nav_courses);
        } else if (tabPosition == DashboardPagerAdapter.TAB_NOTIFICATIONS) {
            binding.navigationView.setCheckedItem(R.id.nav_notifications);
        } else {
            binding.navigationView.setCheckedItem(R.id.nav_home);
        }
    }

    @Override
    protected void onPostCreate(@Nullable Bundle savedInstanceState) {
        super.onPostCreate(savedInstanceState);
        if (drawerToggle != null) {
            drawerToggle.syncState();
        }
        if (drawerBackCallback != null) {
            drawerBackCallback.setEnabled(binding.drawerLayout.isDrawerOpen(GravityCompat.START));
        }
    }

    @Override
    public void onConfigurationChanged(@NonNull Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        if (drawerToggle != null) {
            drawerToggle.onConfigurationChanged(newConfig);
        }
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(STATE_SEARCH_QUERY, currentSearchQuery);
    }

    @Override
    public void navigateToTab(int tabIndex) {
        if (tabIndex >= 0 && tabIndex < DashboardPagerAdapter.TAB_COUNT) {
            binding.viewPagerDashboard.setCurrentItem(tabIndex, true);
        }
    }

    // ==================== Options Menu ====================

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_dashboard, menu);
        searchMenuItem = menu.findItem(R.id.action_search_courses);
        if (searchMenuItem != null) {
            View actionView = searchMenuItem.getActionView();
            if (actionView instanceof SearchView) {
                SearchView searchView = (SearchView) actionView;
                searchView.setQueryHint(getString(R.string.search_courses_hint));
                if (!currentSearchQuery.isEmpty()) {
                    searchView.setQuery(currentSearchQuery, false);
                }
                searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
                    @Override
                    public boolean onQueryTextSubmit(String query) {
                        forwardSearchQuery(query);
                        return true;
                    }

                    @Override
                    public boolean onQueryTextChange(String newText) {
                        forwardSearchQuery(newText);
                        return true;
                    }
                });
            }
        }
        return true;
    }

    @Override
    public boolean onPrepareOptionsMenu(Menu menu) {
        boolean isCoursesTab = binding.viewPagerDashboard.getCurrentItem() == DashboardPagerAdapter.TAB_COURSES;
        MenuItem searchItem = menu.findItem(R.id.action_search_courses);
        if (searchItem != null) {
            searchItem.setVisible(isCoursesTab);
        }
        MenuItem addCourseItem = menu.findItem(R.id.action_add_course);
        if (addCourseItem != null) {
            addCourseItem.setVisible(isCoursesTab);
        }
        return super.onPrepareOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (drawerToggle != null && drawerToggle.onOptionsItemSelected(item)) {
            return true;
        }
        int id = item.getItemId();
        if (id == R.id.action_add_course) {
            CoursesFragment coursesFragment = findFragmentByClass(CoursesFragment.class);
            if (coursesFragment != null) {
                coursesFragment.showAddCourseDialog();
            }
            return true;
        } else if (id == R.id.action_profile) {
            launchActivityWithUser(ProfileActivity.class);
            return true;
        } else if (id == R.id.action_reset_data) {
            confirmResetData();
            return true;
        } else if (id == R.id.action_settings) {
            launchActivityWithUser(SettingsActivity.class);
            return true;
        } else if (id == R.id.action_logout) {
            performLogout();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void forwardSearchQuery(@Nullable String query) {
        currentSearchQuery = query != null ? query : "";
        CoursesFragment coursesFragment = findFragmentByClass(CoursesFragment.class);
        if (coursesFragment != null) {
            coursesFragment.setSearchQuery(currentSearchQuery);
        }
    }

    private void confirmResetData() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.dialog_reset_data_title)
                .setMessage(R.string.dialog_reset_data_msg)
                .setPositiveButton(R.string.btn_reset, (d, which) -> {
                    CampusDbHelper.getInstance(this).resetDatabase();
                    currentSearchQuery = "";
                    if (searchMenuItem != null && searchMenuItem.isActionViewExpanded()) {
                        searchMenuItem.collapseActionView();
                    }
                    CoursesFragment coursesFragment = findFragmentByClass(CoursesFragment.class);
                    if (coursesFragment != null) {
                        coursesFragment.setSearchQuery("");
                        coursesFragment.reloadFromDatabase();
                    }
                    NotificationsFragment notificationsFragment = findFragmentByClass(NotificationsFragment.class);
                    if (notificationsFragment != null) {
                        notificationsFragment.reloadFromDatabase();
                    }
                    Snackbar.make(binding.layoutDashboardRoot, R.string.msg_data_reset, Snackbar.LENGTH_SHORT).show();
                })
                .setNegativeButton(R.string.btn_cancel, (d, which) -> d.dismiss())
                .show();
    }

    @Nullable
    private <T extends Fragment> T findFragmentByClass(Class<T> clazz) {
        for (Fragment fragment : getSupportFragmentManager().getFragments()) {
            if (clazz.isInstance(fragment)) {
                return clazz.cast(fragment);
            }
        }
        return null;
    }

    private void launchActivityWithUser(Class<?> targetActivity) {
        Intent intent = new Intent(DashboardActivity.this, targetActivity);
        intent.putExtra(ValidationUtils.EXTRA_USER_NAME, userName);
        intent.putExtra(ValidationUtils.EXTRA_USER_EMAIL, userEmail);
        startActivity(intent);
    }

    private void performLogout() {
        Toast.makeText(this, R.string.toast_logout_success, Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(DashboardActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        if (tabLayoutMediator != null) {
            tabLayoutMediator.detach();
        }
        super.onDestroy();
    }
}
