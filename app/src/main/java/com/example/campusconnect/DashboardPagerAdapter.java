package com.example.campusconnect;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

/**
 * DashboardPagerAdapter: {@link FragmentStateAdapter} backing the 3-tab Dashboard
 * ViewPager2 (Home, Courses, Notifications).
 *
 * <p>Assignment 3 (Tab Navigation): Connects {@link HomeFragment}, {@link CoursesFragment},
 * and {@link NotificationsFragment} to {@code ViewPager2} and {@code TabLayoutMediator}.
 */
public class DashboardPagerAdapter extends FragmentStateAdapter {

    public static final int TAB_HOME = 0;
    public static final int TAB_COURSES = 1;
    public static final int TAB_NOTIFICATIONS = 2;
    public static final int TAB_COUNT = 3;

    private final String userName;
    private final String userEmail;

    public DashboardPagerAdapter(
            @NonNull FragmentActivity fragmentActivity,
            String userName,
            String userEmail
    ) {
        super(fragmentActivity);
        this.userName = userName;
        this.userEmail = userEmail;
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case TAB_COURSES:
                return new CoursesFragment();
            case TAB_NOTIFICATIONS:
                return new NotificationsFragment();
            case TAB_HOME:
            default:
                return HomeFragment.newInstance(userName, userEmail);
        }
    }

    @Override
    public int getItemCount() {
        return TAB_COUNT;
    }
}

