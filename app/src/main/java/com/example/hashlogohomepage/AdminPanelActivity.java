package com.example.hashlogohomepage;

import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;

import java.util.List;

public class AdminPanelActivity extends AppCompatActivity {

    private AdminManager adminManager;
    private LinearLayout containerUsersList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_admin_panel);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.admin_panel_main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        adminManager = AdminManager.getInstance(this);

        MaterialButton btnAdminBack = findViewById(R.id.btnAdminBack);
        if (btnAdminBack != null) {
            btnAdminBack.setOnClickListener(v -> finish());
        }

        containerUsersList = findViewById(R.id.containerUsersList);
        loadUsersList();
    }

    private void loadUsersList() {
        if (containerUsersList == null) return;
        containerUsersList.removeAllViews();

        List<AdminManager.UserProfile> users = adminManager.getCreatedAccounts();
        for (AdminManager.UserProfile user : users) {
            containerUsersList.addView(createUserCardRow(user));
        }
    }

    private View createUserCardRow(AdminManager.UserProfile user) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setPadding(12, 16, 12, 16);

        LinearLayout topRow = new LinearLayout(this);
        topRow.setOrientation(LinearLayout.HORIZONTAL);
        topRow.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout info = new LinearLayout(this);
        info.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams infoParams = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        info.setLayoutParams(infoParams);

        TextView name = new TextView(this);
        name.setText(user.name);
        name.setTextSize(15);
        name.setTypeface(null, Typeface.BOLD);
        name.setTextColor(getResources().getColor(R.color.text_dark, getTheme()));

        TextView email = new TextView(this);
        email.setText(user.email);
        email.setTextSize(12);
        email.setTextColor(getResources().getColor(R.color.text_muted, getTheme()));

        info.addView(name);
        info.addView(email);

        TextView statusBadge = new TextView(this);
        if (user.isOnline) {
            statusBadge.setText("● ONLINE");
            statusBadge.setTextColor(0xFF059669); // Green
        } else {
            statusBadge.setText("○ OFFLINE");
            statusBadge.setTextColor(0xFF64748B); // Grey
        }
        statusBadge.setTextSize(11);
        statusBadge.setTypeface(null, Typeface.BOLD);
        statusBadge.setPadding(12, 4, 12, 4);

        topRow.addView(info);
        topRow.addView(statusBadge);

        // Action Button
        MaterialButton btnInfo = new MaterialButton(this);
        btnInfo.setText("View Profile");
        btnInfo.setTextSize(12);
        btnInfo.setCornerRadius(24);
        btnInfo.setBackgroundColor(getResources().getColor(R.color.primary_purple, getTheme()));
        btnInfo.setTextColor(getResources().getColor(R.color.white, getTheme()));
        btnInfo.setOnClickListener(v -> showUserProfileDialog(user));

        LinearLayout.LayoutParams btnParams = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        btnParams.setMargins(0, 12, 0, 0);
        btnInfo.setLayoutParams(btnParams);

        row.addView(topRow);
        row.addView(btnInfo);

        // Divider
        View divider = new View(this);
        divider.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 2));
        divider.setBackgroundColor(getResources().getColor(R.color.card_stroke, getTheme()));

        LinearLayout wrapper = new LinearLayout(this);
        wrapper.setOrientation(LinearLayout.VERTICAL);
        wrapper.addView(row);
        wrapper.addView(divider);

        return wrapper;
    }

    private void showUserProfileDialog(AdminManager.UserProfile user) {
        String details = "Full Name: " + user.name +
                "\nEmail Address: " + user.email +
                "\nAccount Role: " + user.role +
                "\nStatus: " + (user.isOnline ? "Online Now 🟢" : "Offline 🔴") +
                "\nSystem UID: " + user.uid +
                "\nCreated Account: " + user.regDate;

        new AlertDialog.Builder(this)
                .setTitle("Account Profile: " + user.name)
                .setMessage(details)
                .setPositiveButton("OK", (dialog, which) -> dialog.dismiss())
                .show();
    }
}