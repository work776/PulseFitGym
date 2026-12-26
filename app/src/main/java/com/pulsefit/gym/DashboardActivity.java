package com.pulsefit.gym;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

public class DashboardActivity extends BaseActivity {

    static final String EXTRA_ADMIN = "admin";
    private boolean isAdmin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        findViewById(R.id.btnMembers).setOnClickListener(v -> open(MemberActivity.class));
        findViewById(R.id.btnPayment).setOnClickListener(v -> open(TransactionActivity.class));
        findViewById(R.id.btnReport).setOnClickListener(v -> open(ReportActivity.class));
        findViewById(R.id.btnClose).setOnClickListener(v -> closeApp());
        findViewById(R.id.btnLogout).setOnClickListener(v -> logout());

        if (auth().getCurrentUser() == null) {
            logout();
            return;
        }
        loadProfile();
    }

    private void loadProfile() {
        TextView tvWelcome = findViewById(R.id.tvWelcome);
        TextView tvRole = findViewById(R.id.tvRole);

        db().collection("users").document(auth().getCurrentUser().getUid()).get()
                .addOnSuccessListener(doc -> {
                    isAdmin = "admin".equals(doc.getString("role"));
                    String name = doc.getString("name");
                    tvWelcome.setText("Welcome, " + (name == null ? "guest" : name));
                    tvRole.setText(isAdmin ? "Signed in as admin" : "Signed in as member");
                    findViewById(R.id.btnMembers)
                            .setVisibility(isAdmin ? View.VISIBLE : View.GONE);
                })
                .addOnFailureListener(this::showError);
    }

    private void open(Class<?> screen) {
        startActivity(new Intent(this, screen).putExtra(EXTRA_ADMIN, isAdmin));
    }

    private void logout() {
        auth().signOut();
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }
}
