package com.pulsefit.gym;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.List;

public class ReportActivity extends BaseActivity {

    private final ReportAdapter adapter = new ReportAdapter();
    private TextView tvSummary;
    private boolean isAdmin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report);

        isAdmin = getIntent().getBooleanExtra(DashboardActivity.EXTRA_ADMIN, false);
        tvSummary = findViewById(R.id.tvSummary);
        RecyclerView rvReport = findViewById(R.id.rvReport);
        rvReport.setLayoutManager(new LinearLayoutManager(this));
        rvReport.setAdapter(adapter);

        findViewById(R.id.rowTabs).setVisibility(isAdmin ? View.VISIBLE : View.GONE);
        findViewById(R.id.btnMembers).setOnClickListener(v -> loadMembers());
        findViewById(R.id.btnPayments).setOnClickListener(v -> loadPayments());
        findViewById(R.id.btnClose).setOnClickListener(v -> closeApp());

        if (isAdmin) loadMembers();
        else loadPayments();
    }

    private void loadMembers() {
        db().collection("members").get()
                .addOnSuccessListener(result -> {
                    List<String[]> rows = new ArrayList<>();
                    for (DocumentSnapshot doc : result) {
                        String status = Boolean.TRUE.equals(doc.getBoolean("active"))
                                ? "Active" : "Inactive";
                        String title = doc.getId() + " · " + doc.getString("name");
                        String detail = doc.getString("plan") + " plan · from "
                                + doc.getString("startDate") + "\n"
                                + doc.getString("gender") + " · "
                                + doc.getString("phone") + " · " + status;
                        rows.add(new String[]{title, detail});
                    }
                    show(rows, "Members: " + rows.size());
                })
                .addOnFailureListener(this::showError);
    }

    private void loadPayments() {
        Query query = db().collection("transactions");
        if (!isAdmin) {
            query = query.whereEqualTo("uid", auth().getCurrentUser().getUid());
        }
        query.get()
                .addOnSuccessListener(result -> {
                    List<String[]> rows = new ArrayList<>();
                    long sum = 0;
                    for (DocumentSnapshot doc : result) {
                        long amount = doc.getLong("totalBaisa");
                        sum += amount;
                        String title = doc.getString("memberId") + " · "
                                + FeeCalculator.format(amount);
                        String detail = doc.getString("plan") + " plan · "
                                + doc.getLong("months") + " month(s)";
                        rows.add(new String[]{title, detail});
                    }
                    show(rows, "Payments: " + rows.size() + " · " + FeeCalculator.format(sum));
                })
                .addOnFailureListener(this::showError);
    }

    private void show(List<String[]> rows, String summary) {
        adapter.setRows(rows);
        tvSummary.setText(rows.isEmpty() ? getString(R.string.no_records) : summary);
    }
}
