package com.example.campusconnect;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.campusconnect.databinding.FragmentHomeBinding;

/**
 * HomeFragment: Hosts the personalized welcome card and the 6-module GridLayout
 * inside the Dashboard's Home tab (2 columns in portrait, 3 columns in landscape).
 *
 * <p>Assignment 3 (Tab Navigation): Extracted from DashboardActivity into a tab fragment.
 * Courses and Notifications cards switch to their respective Dashboard tabs, while Profile,
 * Settings, Reports, and Help launch their dedicated activities with user extras.
 */
public class HomeFragment extends Fragment {

    /**
     * Callback implemented by {@link DashboardActivity} to switch tabs from Home module cards.
     */
    public interface TabNavigationHost {
        void navigateToTab(int tabIndex);
    }

    private static final String ARG_USER_NAME = "arg_user_name";
    private static final String ARG_USER_EMAIL = "arg_user_email";

    private FragmentHomeBinding binding;
    private String userName;
    private String userEmail;

    public static HomeFragment newInstance(String userName, String userEmail) {
        HomeFragment fragment = new HomeFragment();
        Bundle args = new Bundle();
        args.putString(ARG_USER_NAME, userName);
        args.putString(ARG_USER_EMAIL, userEmail);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Bundle args = getArguments();
        if (args != null) {
            userName = args.getString(ARG_USER_NAME);
            userEmail = args.getString(ARG_USER_EMAIL);
        }
        if (userName == null || userName.isEmpty()) {
            userName = ValidationUtils.DEFAULT_USER_NAME;
        }
        if (userEmail == null || userEmail.isEmpty()) {
            userEmail = ValidationUtils.AUTH_EMAIL;
        }
    }

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        binding.tvDashboardWelcome.setText(getString(R.string.dashboard_welcome, userName));
        setupModuleCards();
    }

    private void setupModuleCards() {
        binding.cardModuleProfile.setOnClickListener(v -> {
            Toast.makeText(
                    requireContext(),
                    getString(R.string.msg_module_clicked, getString(R.string.module_profile)),
                    Toast.LENGTH_SHORT
            ).show();
            launchActivityWithUser(ProfileActivity.class);
        });

        binding.cardModuleCourses.setOnClickListener(v -> {
            if (getActivity() instanceof TabNavigationHost) {
                ((TabNavigationHost) getActivity()).navigateToTab(DashboardPagerAdapter.TAB_COURSES);
            } else {
                launchActivityWithUser(CoursesActivity.class);
            }
        });

        binding.cardModuleNotifications.setOnClickListener(v -> {
            if (getActivity() instanceof TabNavigationHost) {
                ((TabNavigationHost) getActivity()).navigateToTab(DashboardPagerAdapter.TAB_NOTIFICATIONS);
            } else {
                launchActivityWithUser(NotificationsActivity.class);
            }
        });

        binding.cardModuleSettings.setOnClickListener(v -> launchActivityWithUser(SettingsActivity.class));
        binding.cardModuleReports.setOnClickListener(v -> launchActivityWithUser(ReportsActivity.class));
        binding.cardModuleHelp.setOnClickListener(v -> launchActivityWithUser(HelpActivity.class));
    }

    private void launchActivityWithUser(Class<?> targetActivity) {
        Intent intent = new Intent(requireContext(), targetActivity);
        intent.putExtra(ValidationUtils.EXTRA_USER_NAME, userName);
        intent.putExtra(ValidationUtils.EXTRA_USER_EMAIL, userEmail);
        startActivity(intent);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}

