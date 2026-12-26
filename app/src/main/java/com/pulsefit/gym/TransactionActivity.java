package com.pulsefit.gym;

import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.Spinner;
import android.widget.TextView;

import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.firestore.FieldValue;

import java.util.HashMap;
import java.util.Map;

public class TransactionActivity extends BaseActivity {

    private TextInputLayout tilMemberId, tilMonths;
    private Spinner spPlan;
    private CheckBox cbTrainer, cbLocker;
    private TextView tvTotal;
    private Button btnSave;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_transaction);

        tilMemberId = findViewById(R.id.tilMemberId);
        tilMonths = findViewById(R.id.tilMonths);
        spPlan = findViewById(R.id.spPlan);
        cbTrainer = findViewById(R.id.cbTrainer);
        cbLocker = findViewById(R.id.cbLocker);
        tvTotal = findViewById(R.id.tvTotal);
        btnSave = findViewById(R.id.btnSave);

        findViewById(R.id.btnCalculate).setOnClickListener(v -> calculate());
        btnSave.setOnClickListener(v -> save());
        findViewById(R.id.btnReset).setOnClickListener(v -> reset());
        findViewById(R.id.btnClose).setOnClickListener(v -> closeApp());
    }

    private boolean formIsValid() {
        boolean idOk = check(tilMemberId, Validator.memberId(text(tilMemberId)));
        boolean monthsOk = check(tilMonths, Validator.months(text(tilMonths)));
        return idOk && monthsOk;
    }

    private long calculate() {
        if (!formIsValid()) {
            tvTotal.setText(R.string.total_hint);
            return -1;
        }

        String plan = spPlan.getSelectedItem().toString();
        int months = Integer.parseInt(text(tilMonths));
        boolean trainer = cbTrainer.isChecked();
        boolean locker = cbLocker.isChecked();

        long subtotal = FeeCalculator.subtotal(plan, months, trainer, locker);
        long total = FeeCalculator.total(plan, months, trainer, locker);
        int percent = FeeCalculator.discountPercent(months);

        tvTotal.setText("Subtotal: " + FeeCalculator.format(subtotal)
                + "\nDiscount (" + percent + "%): " + FeeCalculator.format(subtotal - total)
                + "\nTotal: " + FeeCalculator.format(total));
        return total;
    }

    private void save() {
        long total = calculate();
        if (total < 0) return;

        Map<String, Object> payment = new HashMap<>();
        payment.put("uid", auth().getCurrentUser().getUid());
        payment.put("memberId", text(tilMemberId));
        payment.put("plan", spPlan.getSelectedItem().toString());
        payment.put("months", Integer.parseInt(text(tilMonths)));
        payment.put("trainer", cbTrainer.isChecked());
        payment.put("locker", cbLocker.isChecked());
        payment.put("totalBaisa", total);
        payment.put("createdAt", FieldValue.serverTimestamp());

        btnSave.setEnabled(false);
        db().collection("transactions").add(payment)
                .addOnSuccessListener(ref -> {
                    btnSave.setEnabled(true);
                    toast("Payment saved");
                    reset();
                })
                .addOnFailureListener(e -> {
                    btnSave.setEnabled(true);
                    showError(e);
                });
    }

    private void reset() {
        setText(tilMemberId, "");
        setText(tilMonths, "");
        spPlan.setSelection(0);
        cbTrainer.setChecked(false);
        cbLocker.setChecked(false);
        tvTotal.setText(R.string.total_hint);
    }
}
