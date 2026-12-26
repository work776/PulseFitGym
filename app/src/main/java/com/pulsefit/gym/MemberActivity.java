package com.pulsefit.gym;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.Button;
import android.widget.RadioGroup;
import android.widget.Spinner;

import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestoreException;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class MemberActivity extends BaseActivity {

    private enum Mode { NEW, VIEWING, EDITING }

    private Mode mode;
    private TextInputLayout tilMemberId, tilName, tilPhone, tilStartDate;
    private RadioGroup rgGender;
    private Spinner spPlan;
    private SwitchMaterial swActive;
    private Button btnInsert, btnFind, btnUpdate, btnDelete;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_member);

        tilMemberId = findViewById(R.id.tilMemberId);
        tilName = findViewById(R.id.tilName);
        tilPhone = findViewById(R.id.tilPhone);
        tilStartDate = findViewById(R.id.tilStartDate);
        rgGender = findViewById(R.id.rgGender);
        spPlan = findViewById(R.id.spPlan);
        swActive = findViewById(R.id.swActive);
        btnInsert = findViewById(R.id.btnInsert);
        btnFind = findViewById(R.id.btnFind);
        btnUpdate = findViewById(R.id.btnUpdate);
        btnDelete = findViewById(R.id.btnDelete);

        tilStartDate.getEditText().setOnClickListener(v -> pickDate());
        btnInsert.setOnClickListener(v -> insert());
        btnFind.setOnClickListener(v -> find());
        btnUpdate.setOnClickListener(v -> {
            if (mode == Mode.VIEWING) setMode(Mode.EDITING);
            else update();
        });
        btnDelete.setOnClickListener(v -> delete());
        findViewById(R.id.btnReset).setOnClickListener(v -> reset());
        findViewById(R.id.btnClose).setOnClickListener(v -> closeApp());

        setMode(Mode.NEW);
    }

    private void setMode(Mode newMode) {
        mode = newMode;
        boolean editable = mode != Mode.VIEWING;

        tilMemberId.setEnabled(mode == Mode.NEW);
        tilName.setEnabled(editable);
        tilPhone.setEnabled(editable);
        tilStartDate.setEnabled(editable);
        tilStartDate.getEditText().setEnabled(editable);
        for (int i = 0; i < rgGender.getChildCount(); i++) {
            rgGender.getChildAt(i).setEnabled(editable);
        }
        spPlan.setEnabled(editable);
        swActive.setEnabled(editable);

        btnInsert.setEnabled(mode == Mode.NEW);
        btnFind.setEnabled(mode == Mode.NEW);
        btnUpdate.setEnabled(mode != Mode.NEW);
        btnUpdate.setText(mode == Mode.EDITING ? R.string.update : R.string.edit);
        btnDelete.setEnabled(mode != Mode.NEW);
    }

    private void pickDate() {
        Calendar now = Calendar.getInstance();
        new DatePickerDialog(this, (view, year, month, day) ->
                setText(tilStartDate, String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, day)),
                now.get(Calendar.YEAR), now.get(Calendar.MONTH), now.get(Calendar.DAY_OF_MONTH))
                .show();
    }

    private DocumentReference memberDoc() {
        return db().collection("members").document(text(tilMemberId));
    }

    private boolean formIsValid() {
        boolean valid = check(tilMemberId, Validator.memberId(text(tilMemberId)));
        valid &= check(tilName, Validator.name(text(tilName)));
        valid &= check(tilPhone, Validator.phone(text(tilPhone)));
        valid &= check(tilStartDate, Validator.startDate(text(tilStartDate)));
        if (rgGender.getCheckedRadioButtonId() == -1) {
            toast("Choose a gender");
            valid = false;
        }
        return valid;
    }

    private Map<String, Object> formValues() {
        Map<String, Object> member = new HashMap<>();
        member.put("name", text(tilName));
        member.put("phone", text(tilPhone));
        member.put("gender", rgGender.getCheckedRadioButtonId() == R.id.rbMale ? "Male" : "Female");
        member.put("plan", spPlan.getSelectedItem().toString());
        member.put("startDate", text(tilStartDate));
        member.put("active", swActive.isChecked());
        return member;
    }

    private void insert() {
        if (!formIsValid()) return;
        DocumentReference ref = memberDoc();
        Map<String, Object> values = formValues();

        btnInsert.setEnabled(false);
        db().runTransaction(transaction -> {
            if (transaction.get(ref).exists()) {
                throw new FirebaseFirestoreException("This member ID already exists",
                        FirebaseFirestoreException.Code.ALREADY_EXISTS);
            }
            transaction.set(ref, values);
            return null;
        }).addOnSuccessListener(unused -> {
            toast("Member inserted");
            reset();
        }).addOnFailureListener(e -> {
            btnInsert.setEnabled(true);
            showError(e);
        });
    }

    private void find() {
        if (!check(tilMemberId, Validator.memberId(text(tilMemberId)))) return;
        memberDoc().get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) showMember(doc);
                    else tilMemberId.setError("No member has this ID");
                })
                .addOnFailureListener(this::showError);
    }

    private void showMember(DocumentSnapshot doc) {
        setText(tilName, doc.getString("name"));
        setText(tilPhone, doc.getString("phone"));
        setText(tilStartDate, doc.getString("startDate"));
        rgGender.check("Male".equals(doc.getString("gender")) ? R.id.rbMale : R.id.rbFemale);
        for (int i = 0; i < spPlan.getCount(); i++) {
            if (spPlan.getItemAtPosition(i).equals(doc.getString("plan"))) spPlan.setSelection(i);
        }
        swActive.setChecked(Boolean.TRUE.equals(doc.getBoolean("active")));
        setMode(Mode.VIEWING);
    }

    private void update() {
        if (!formIsValid()) return;
        memberDoc().update(formValues())
                .addOnSuccessListener(unused -> {
                    toast("Member updated");
                    setMode(Mode.VIEWING);
                })
                .addOnFailureListener(this::showError);
    }

    private void delete() {
        confirm("Delete member " + text(tilMemberId) + "?", () ->
                memberDoc().delete()
                        .addOnSuccessListener(unused -> {
                            toast("Member deleted");
                            reset();
                        })
                        .addOnFailureListener(this::showError));
    }

    private void reset() {
        setText(tilMemberId, "");
        setText(tilName, "");
        setText(tilPhone, "");
        setText(tilStartDate, "");
        rgGender.clearCheck();
        spPlan.setSelection(0);
        swActive.setChecked(true);
        setMode(Mode.NEW);
    }
}
