package com.example.moodtracker.ui.base;

import android.content.Intent;
import android.os.Bundle;
import androidx.activity.OnBackPressedCallback;
import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import com.example.moodtracker.R;

import com.example.moodtracker.ui.body.BodyActivity;
import com.example.moodtracker.ui.hints.HintsActivity;
import com.example.moodtracker.ui.main.MainActivity;
import com.example.moodtracker.ui.settings.SettingsActivity;
import com.example.moodtracker.ui.tracker.TrackerActivity;
import com.google.android.material.navigation.NavigationView;

public abstract class BaseDrawerActivity extends AppCompatActivity {

    protected DrawerLayout drawerLayout;
    protected NavigationView navigationView;

    protected abstract int getLayoutId();

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(getLayoutId());

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        drawerLayout = findViewById(R.id.drawerLayout);
        navigationView = findViewById(R.id.navigationView);

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar, R.string.app_name, R.string.app_name);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_survey) {
                if (!(this instanceof MainActivity)) {
                    startActivity(new Intent(this, MainActivity.class));
                }
            } else if (id == R.id.nav_tracker) {
                if (!(this instanceof TrackerActivity)) {
                    startActivity(new Intent(this, TrackerActivity.class));
                }
            } else if (id == R.id.nav_hints) {
                if (!(this instanceof HintsActivity)) {
                    startActivity(new Intent(this, HintsActivity.class));
                }
            } else if (id == R.id.nav_body) {
                if (!(this instanceof BodyActivity)) {
                    startActivity(new Intent(this, BodyActivity.class));
                }
            } else if (id == R.id.nav_settings) {
                if (!(this instanceof SettingsActivity)) {
                    startActivity(new Intent(this, SettingsActivity.class));
                }
            }

            drawerLayout.closeDrawer(GravityCompat.START);
            drawerLayout.post(() -> {
                navigationView.getMenu().findItem(id).setChecked(false);
            });
            return true;
        });

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawerLayout != null && drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    drawerLayout.closeDrawer(GravityCompat.START);
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });
    }
}