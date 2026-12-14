package com.example.hashlogohomepage;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.card.MaterialCardView;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;

public class MainActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private String userEmail;
    private String userName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        mAuth = FirebaseAuth.getInstance();
        AdminManager adminManager = AdminManager.getInstance(this);

        userEmail = adminManager.getCurrentEmail();
        userName = adminManager.getCurrentName();

        // 1. Welcome Subtext Logic using String resources
        TextView tvWelcomeSub = findViewById(R.id.main_welcome_sub);
        if (tvWelcomeSub != null) {
            if (adminManager.isNewUserSession()) {
                tvWelcomeSub.setText(R.string.welcome_new_user);
            } else {
                tvWelcomeSub.setText(getString(R.string.welcome_back_user, userName));
            }
        }

        // 2. Check Admin Aesthetic Theme (Gradients Pink & Obsidian Black for ashleyshane.dialde@hcdc.edu.ph ONLY)
        boolean isAdmin = adminManager.isAdmin(userEmail);
        if (isAdmin) {
            applyAdminAestheticTheme(tvWelcomeSub);
        }

        setupLogoutButton();
        setupButtonFunctions(isAdmin);
    }

    private void applyAdminAestheticTheme(TextView tvWelcomeSub) {
        View rootMain = findViewById(R.id.main);
        if (rootMain != null) {
            rootMain.setBackgroundResource(R.drawable.bg_admin_gradient);
        }

        if (tvWelcomeSub != null) {
            tvWelcomeSub.setTextColor(Color.parseColor("#F472B6")); // Bright Neon Pink
        }

        // Search box background & text
        View searchContainer = findViewById(R.id.searchContainer);
        if (searchContainer != null) {
            searchContainer.setBackgroundResource(R.drawable.bg_admin_card);
        }

        EditText etSearch = findViewById(R.id.etSearch);
        if (etSearch != null) {
            etSearch.setTextColor(Color.WHITE);
            etSearch.setHintTextColor(Color.parseColor("#F3E8FF"));
        }

        int onyxColor = Color.parseColor("#13111C");
        int pinkStroke = Color.parseColor("#EC4899");
        int brightWhite = Color.WHITE;
        int lightPink = Color.parseColor("#F3E8FF");

        // Style Cards & make all internal texts pure white / light pink
        styleAdminCard(findViewById(R.id.cardStorage), onyxColor, pinkStroke, brightWhite, lightPink);
        styleAdminCard(findViewById(R.id.cardVault), onyxColor, pinkStroke, brightWhite, lightPink);
        styleAdminCard(findViewById(R.id.cardCloud), onyxColor, pinkStroke, brightWhite, lightPink);
        styleAdminCard(findViewById(R.id.cardAnalytics), onyxColor, pinkStroke, brightWhite, lightPink);
        styleAdminCard(findViewById(R.id.cardSecurity), onyxColor, pinkStroke, brightWhite, lightPink);

        // Section Headers
        setHighContrastHeader(R.id.tvQuickActionsHeader, brightWhite);
        setHighContrastHeader(R.id.tvRecentActivityHeader, brightWhite);
        setHighContrastHeader(R.id.tvSeeAll, Color.parseColor("#F472B6"));

        // Buttons styling
        Button superButton = findViewById(R.id.superButton);
        if (superButton != null) {
            superButton.setBackgroundColor(pinkStroke);
            superButton.setTextColor(Color.WHITE);
        }

        Button secondButton = findViewById(R.id.secondButton);
        if (secondButton != null) {
            secondButton.setTextColor(Color.parseColor("#F472B6"));
        }

        ExtendedFloatingActionButton fab = findViewById(R.id.fabUpload);
        if (fab != null) {
            fab.setBackgroundColor(pinkStroke);
            fab.setTextColor(Color.WHITE);
        }
    }

    private void styleAdminCard(View view, int bgColor, int strokeColor, int titleColor, int subColor) {
        if (view instanceof MaterialCardView) {
            MaterialCardView card = (MaterialCardView) view;
            card.setCardBackgroundColor(bgColor);
            card.setStrokeColor(strokeColor);
            card.setStrokeWidth(2);

            // Change all internal child TextViews to high contrast white & pink
            changeChildTextColors(card, titleColor, subColor);
        }
    }

    private void setHighContrastHeader(int resId, int color) {
        TextView tv = findViewById(resId);
        if (tv != null) {
            tv.setTextColor(color);
        }
    }

    private void changeChildTextColors(View view, int titleColor, int subColor) {
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            int count = group.getChildCount();
            for (int i = 0; i < count; i++) {
                changeChildTextColors(group.getChildAt(i), titleColor, subColor);
            }
        } else if (view instanceof TextView && !(view instanceof Button)) {
            TextView tv = (TextView) view;
            if (tv.getTypeface() != null && tv.getTypeface().isBold()) {
                tv.setTextColor(titleColor);
            } else {
                tv.setTextColor(subColor);
            }
        }
    }

    private void setupLogoutButton() {
        Button btnLogout = findViewById(R.id.btnLogout);
        if (btnLogout != null) {
            btnLogout.setOnClickListener(v -> {
                mAuth.signOut();
                Toast.makeText(MainActivity.this, "Logged out successfully", Toast.LENGTH_SHORT).show();
                navigateToLogin();
            });
        }
    }

    private void setupButtonFunctions(boolean isAdmin) {
        // Notification / Profile Button
        View btnNotification = findViewById(R.id.btnNotification);
        if (btnNotification != null) {
            btnNotification.setOnClickListener(v -> {
                if (isAdmin) {
                    showAdminProfileModal();
                } else {
                    showAccountDialog();
                }
            });
        }

        // Function 1: superButton with OnClickListener and Intent
        Button superButton = findViewById(R.id.superButton);
        if (superButton != null) {
            superButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(MainActivity.this, SecondActivity.class);
                    startActivity(intent);
                }
            });
        }

        // Function 2: secondButton with OnClickListener and Intent
        Button secondButton = findViewById(R.id.secondButton);
        if (secondButton != null) {
            secondButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(MainActivity.this, SecondActivity.class);
                    startActivity(intent);
                }
            });
        }

        // Additional homepage click handlers
        bindClick(R.id.cardVault, "My Vault (124 Items)");
        bindClick(R.id.cardCloud, "Cloud Sync Status: Active");
        bindClick(R.id.cardAnalytics, "Storage Analytics: 24% used");
        bindClick(R.id.cardSecurity, "Security Status: Protected");
        bindClick(R.id.tvSeeAll, "Viewing All Recent Activity...");
        bindClick(R.id.btnOpen1, "Opening project_backup_2026.hash...");
        bindClick(R.id.btnOpen2, "Opening notes_and_ideas.txt...");
        bindClick(R.id.btnOpen3, "Opening design_assets.zip...");
        bindClick(R.id.fabUpload, "Quick Upload initiated!");
    }

    private void showAdminProfileModal() {
        new AlertDialog.Builder(this)
                .setTitle("Admin Account 👑")
                .setMessage("Email: ashleyshane.dialde@hcdc.edu.ph\nName: Ashley Shane Dialde\nRole: System Administrator\nTheme: Aesthetic Neon Pink & Obsidian Black")
                .setPositiveButton("Go Admin", (dialog, which) -> {
                    Intent intent = new Intent(MainActivity.this, AdminPanelActivity.class);
                    startActivity(intent);
                })
                .setNegativeButton("Close", (dialog, which) -> dialog.dismiss())
                .show();
    }

    private void showAccountDialog() {
        new AlertDialog.Builder(this)
                .setTitle("User Profile 👤")
                .setMessage("Email: " + userEmail + "\nName: " + userName + "\nRole: Standard User\nStatus: Online Now 🟢")
                .setPositiveButton("OK", (dialog, which) -> dialog.dismiss())
                .show();
    }

    private void navigateToLogin() {
        Intent intent = new Intent(MainActivity.this, LoginActivity.class);
        startActivity(intent);
        finish();
    }

    private void bindClick(int viewId, String message) {
        View view = findViewById(viewId);
        if (view != null) {
            view.setOnClickListener(v -> Toast.makeText(this, message, Toast.LENGTH_SHORT).show());
        }
    }
}