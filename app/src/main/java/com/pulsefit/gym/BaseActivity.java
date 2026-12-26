package com.pulsefit.gym;

import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public abstract class BaseActivity extends AppCompatActivity {

    protected FirebaseAuth auth() {
        return FirebaseAuth.getInstance();
    }

    protected FirebaseFirestore db() {
        return FirebaseFirestore.getInstance();
    }

    protected String text(TextInputLayout field) {
        return field.getEditText().getText().toString().trim();
    }

    protected void setText(TextInputLayout field, String value) {
        field.getEditText().setText(value);
        field.setError(null);
    }

    protected boolean check(TextInputLayout field, String error) {
        field.setError(error);
        return error == null;
    }

    protected void toast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }

    protected void showError(Exception e) {
        new AlertDialog.Builder(this)
                .setTitle("Something went wrong")
                .setMessage(e.getLocalizedMessage())
                .setPositiveButton("OK", null)
                .show();
    }

    protected void confirm(String message, Runnable onYes) {
        new AlertDialog.Builder(this)
                .setMessage(message)
                .setPositiveButton("Yes", (dialog, which) -> onYes.run())
                .setNegativeButton("No", null)
                .show();
    }

    protected void closeApp() {
        confirm("Close the application?", this::finishAffinity);
    }
}
