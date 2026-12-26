package com.pulsefit.gym;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import com.google.android.material.textfield.TextInputLayout;

public class LoginActivity extends BaseActivity {

    private TextInputLayout tilEmail, tilPassword;
    private Button btnLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        tilEmail = findViewById(R.id.tilEmail);
        tilPassword = findViewById(R.id.tilPassword);
        btnLogin = findViewById(R.id.btnLogin);

        btnLogin.setOnClickListener(v -> login());
        findViewById(R.id.btnReset).setOnClickListener(v -> reset());
        findViewById(R.id.btnClose).setOnClickListener(v -> closeApp());
        findViewById(R.id.btnGoRegister).setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (auth().getCurrentUser() != null) {
            openDashboard();
        }
    }

    private void login() {
        String email = text(tilEmail);
        String password = tilPassword.getEditText().getText().toString();

        boolean valid = check(tilEmail, Validator.email(email));
        valid &= check(tilPassword, password.isEmpty() ? "Enter a password" : null);
        if (!valid) return;

        btnLogin.setEnabled(false);
        auth().signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(result -> openDashboard())
                .addOnFailureListener(e -> {
                    btnLogin.setEnabled(true);
                    showError(e);
                });
    }

    private void openDashboard() {
        startActivity(new Intent(this, DashboardActivity.class));
        finish();
    }

    private void reset() {
        setText(tilEmail, "");
        setText(tilPassword, "");
        tilEmail.requestFocus();
    }
}
