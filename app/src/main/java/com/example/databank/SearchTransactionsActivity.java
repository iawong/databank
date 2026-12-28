package com.example.databank;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.databank.databinding.ActivitySearchTransactionsBinding;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

public class SearchTransactionsActivity extends AppCompatActivity {
    private DatabaseHelper db;
    private List<Transaction> transactions;
    private SearchTransactionAdapter adapter;
    private String currentQuery = "";

    private final ActivityResultLauncher<Intent> transactionChangeResultLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            activityResult -> {
                if (activityResult.getResultCode() == RESULT_OK) {
                    performSearch(currentQuery);
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ActivitySearchTransactionsBinding binding = ActivitySearchTransactionsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        db = new DatabaseHelper(this);
        transactions = new ArrayList<>();

        RecyclerView recyclerView = binding.searchResultsRecyclerView;
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new SearchTransactionAdapter(this,
                transactions,
                transactionChangeResultLauncher);
        recyclerView.setAdapter(adapter);

        TextInputEditText queryInput = binding.searchQueryInput;
        Button searchButton = binding.searchButton;

        searchButton.setOnClickListener(v -> {
            if (queryInput.getText() != null) {
                currentQuery = queryInput.getText().toString().trim();
                performSearch(currentQuery);
            }
        });

        performSearch("");
    }

    @SuppressLint("NotifyDataSetChanged")
    private void performSearch(String keyword) {
        transactions.clear();
        transactions.addAll(db.searchTransactionsByDescription(keyword));

        adapter.notifyDataSetChanged();

        if (transactions.isEmpty() && !keyword.isEmpty()) {
            Toast.makeText(this, R.string.no_matching_transactions, Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (db != null) db.close();
    }
}
