package com.example.databank;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.databank.databinding.ActivityTransactionSummary2Binding;
import com.google.android.material.textfield.TextInputEditText;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class TransactionSummary2 extends AppCompatActivity {

    private ActivityTransactionSummary2Binding binding;
    private DatabaseHelper db;
    private List<TransactionSummary> summaries;
    private TransactionSummaryAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityTransactionSummary2Binding.inflate(getLayoutInflater());
        View rootView = binding.getRoot();
        setContentView(rootView);

        InputMethodManager imm = (InputMethodManager) getSystemService(NewTransactionActivity.INPUT_METHOD_SERVICE);

        TextInputEditText fromDate = Helper.getTextInputEditTextDate(this, binding.transFromDate, imm);
        TextInputEditText toDate = Helper.getTextInputEditTextDate(this, binding.transToDate, imm);

        db = new DatabaseHelper(this);
        summaries = new ArrayList<>();

        setupRecyclerView();
        createSearchButton(fromDate, toDate);

        String fromDateText = fromDate.getText() == null ? "" : fromDate.getText().toString().trim();
        String toDateText = toDate.getText() == null ? "" : toDate.getText().toString().trim();

        loadSummary(fromDateText, toDateText);
    }

    private final ActivityResultLauncher<Intent> categoryTransactionsLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            activityResult -> {
                if (activityResult.getResultCode() == RESULT_OK) {
                    String fromDateText = binding.transFromDate.getText() == null ? "" : binding.transFromDate.getText().toString().trim();
                    String toDateText = binding.transToDate.getText() == null ? "" : binding.transToDate.getText().toString().trim();
                    loadSummary(fromDateText, toDateText);
                }
            }
    );

    private void setupRecyclerView() {
        RecyclerView recyclerView = binding.transSumList;
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new TransactionSummaryAdapter(this, summaries, category -> {
            String fromDateText = binding.transFromDate.getText() == null ? "" : binding.transFromDate.getText().toString().trim();
            String toDateText = binding.transToDate.getText() == null ? "" : binding.transToDate.getText().toString().trim();
            Intent intent = new Intent(TransactionSummary2.this, TransactionsByCategoryActivity.class);
            intent.putExtra("category", category);
            intent.putExtra("fromDate", fromDateText);
            intent.putExtra("toDate", toDateText);
            categoryTransactionsLauncher.launch(intent);
        });
        recyclerView.setAdapter(adapter);
    }

    private void createSearchButton(TextInputEditText textInputFromDate, TextInputEditText textInputToDate) {
        Button search = binding.saveDateRange;
        search.setOnClickListener(v -> {
            String fromDate = "";
            String toDate = "";

            if (textInputFromDate.getText() != null) {
                fromDate = textInputFromDate.getText().toString().trim();
            }

            if (textInputToDate.getText() != null) {
                toDate = textInputToDate.getText().toString().trim();
            }

            loadSummary(fromDate, toDate);
        });
    }

    @SuppressLint("NotifyDataSetChanged")
    private void loadSummary(String fromDate, String toDate) {
        summaries.clear();
        if (!fromDate.isEmpty() && !toDate.isEmpty()) {
            summaries.addAll(db.summarizeTransactionsByCategoryAndDate(fromDate, toDate));
        } else {
            summaries.addAll(db.summarizeAllTransactionsByCategory());
        }

        removeExcludedCategories();
        sortCategoriesByAmount();
        updateTotalSum();

        if (summaries.isEmpty()) {
            Toast.makeText(this, R.string.no_transactions_date_range, Toast.LENGTH_SHORT).show();
        }

        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
    }

    private boolean isExcludedCategory(String category) {
        String[] excludedCategories = {"Account Transfer", "Cash Deposit", "Cash Withdraw", "Credit Card Payment", "Paycheck", ""};
        return Arrays.asList(excludedCategories).contains(category);
    }

    private void removeExcludedCategories() {
        for (int i = summaries.size() - 1; i >= 0; i--) {
            if (isExcludedCategory(summaries.get(i).getCategory())) {
                summaries.remove(i);
            }
        }
    }

    private void sortCategoriesByAmount() {
        summaries.sort((a, b) -> Integer.compare(Math.abs(b.getAmount()), Math.abs(a.getAmount())));
    }

    private void updateTotalSum() {
        int total = 0;
        for (TransactionSummary s : summaries) {
            total += Math.abs(s.getAmount());
        }
        BigDecimal totalDecimal = BigDecimal.valueOf(total).movePointLeft(2);
        String formattedTotal = NumberFormat.getCurrencyInstance(Locale.US).format(totalDecimal);
        String displayText = getString(R.string.total_summary) + " " + formattedTotal;
        binding.totalSummaryText.setText(displayText);
    }
}
