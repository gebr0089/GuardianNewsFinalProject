package com.example.guardiannewsfinalproject;

import android.content.Intent;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import com.google.android.material.navigation.NavigationView;

/**
 * Base Activity providing a shared Toolbar, NavigationDrawer, and Help AlertDialog
 * across all screens in the application.
 */
public abstract class BaseActivity extends AppCompatActivity
        implements NavigationView.OnNavigationItemSelectedListener {

    /** The root drawer layout containing the main content and slide-out menu. */
    protected DrawerLayout drawerLayout;

    /**
     * Inflates the base drawer layout and inserts the child activity's layout inside it.
     *
     * @param layoutResID The layout resource ID for the child activity.
     * @param title       The title displayed in the Toolbar and NavigationDrawer header.
     */
    protected void setupBaseLayout(int layoutResID, String title) {
        super.setContentView(R.layout.activity_base);

        Toolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setTitle(title);
        setSupportActionBar(toolbar);

        drawerLayout = findViewById(R.id.drawer_layout);
        NavigationView navigationView = findViewById(R.id.nav_view);
        navigationView.setNavigationItemSelectedListener(this);

        // Set Activity title and version number in the top navigation header
        View headerView = navigationView.getHeaderView(0);
        TextView tvTitle = headerView.findViewById(R.id.tvNavActivityTitle);
        tvTitle.setText(title);

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar,
                R.string.app_name, R.string.app_name);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        FrameLayout contentFrame = findViewById(R.id.content_frame);
        getLayoutInflater().inflate(layoutResID, contentFrame, true);
    }

    /**
     * Returns screen-specific instructions displayed when the Help menu item is clicked.
     *
     * @return The help message string for the current Activity.
     */
    protected abstract String getHelpMessage();

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.nav_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        return handleNavigation(item.getItemId()) || super.onOptionsItemSelected(item);
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        boolean handled = handleNavigation(item.getItemId());
        drawerLayout.closeDrawer(GravityCompat.START);
        return handled;
    }

    /**
     * Routes Toolbar and NavigationDrawer clicks to the appropriate Activity or Help dialog.
     *
     * @param id The selected menu item resource ID.
     * @return True if the action was handled.
     */
    private boolean handleNavigation(int id) {
        if (id == R.id.nav_search && !(this instanceof MainActivity)) {
            startActivity(new Intent(this, MainActivity.class));
            return true;
        } else if (id == R.id.nav_favourites && !(this instanceof FavouritesActivity)) {
            startActivity(new Intent(this, FavouritesActivity.class));
            return true;
        } else if (id == R.id.nav_about && !(this instanceof AboutActivity)) {
            startActivity(new Intent(this, AboutActivity.class));
            return true;
        } else if (id == R.id.nav_help) {
            new AlertDialog.Builder(this)
                    .setTitle(R.string.help_title)
                    .setMessage(getHelpMessage())
                    .setPositiveButton(R.string.ok, null)
                    .show();
            return true;
        }
        return false;
    }
}