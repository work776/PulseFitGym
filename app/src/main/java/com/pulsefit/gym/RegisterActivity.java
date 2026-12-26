package com.pulsefit.gym;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import com.google.android.material.textfield.TextInputLayout;

import java.util.HashMap;
import java.util.Map;

public class RegisterActivity extends BaseActivity {

    private TextInputLayout tilName, tilPhone, tilEmail, tilPassword, tilConfirm;
    private Button btnRegister;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        tilName = findViewById(R.id.tilName);
        tilPhone = findViewById(R.id.tilPhone);
        tilEmail = findViewById(R.id.tilEmail);
        tilPassword = findViewById(R.id.tilPassword);
        tilConfirm = findViewById(R.id.tilConfirm);
        btnRegister = findViewById(R.id.btnRegister);

        btnRegister.setOnClickListener(v -> register());
        findViewById(R.id.btnReset).setOnClickListener(v -> reset());
        findViewById(R.id.btnClose).setOnClickListener(v -> closeApp());
    }

    private void register() {
        String name = text(tilName);
        String phone = text(tilPhone);
        String email = text(tilEmail);
        String password = tilPassword.getEditText().getText().toString();
        String confirm = tilConfirm.getEditText().getText().toString();

        boolean valid = check(tilName, Validator.name(name));
        valid &= check(tilPhone, Validator.phone(phone));
        valid &= check(tilEmail, Validator.email(email));
        valid &= check(tilPassword, Validator.password(password));
        valid &= check(tilConfirm, Validator.confirm(password, confirm));
        if (!valid) return;

        btnRegister.setEnabled(false);
        auth().createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(result ->
                        saveProfile(result.getUser().getUid(), name, phone, email))
                .addOnFailureListener(this::fail);
    }

    private void saveProfile(String uid, String name, String phone, String email) {
        Map<String, Object> user = new HashMap<>();
        user.put("name", name);
        user.put("phone", phone);
        user.put("email", email);
        user.put("role", "member");

        db().collection("users").document(uid).set(user)
                .addOnSuccessListener(unused -> {
                    toast("Account created");
                    Intent intent = new Intent(this, DashboardActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                })
                .addOnFailureListener(e -> {
                    if (auth().getCurrentUser() != null) auth().getCurrentUser().delete();
                    fail(e);
                });
    }

    private void fail(Exception e) {
        btnRegister.setEnabled(true);
        showError(e);
    }

    private void reset() {
        for (TextInputLayout field : new TextInputLayout[]{
                tilName, tilPhone, tilEmail, tilPassword, tilConfirm}) {
            setText(field, "");
        }
        tilName.requestFocus();
    }
}
