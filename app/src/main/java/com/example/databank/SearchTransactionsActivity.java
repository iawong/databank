package com.example.databank;

import android.content.Intent;
import android.database.Cursor;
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

public class SearchTransactionsActivity extends AppCompatActivity {
    private DatabaseHelper db;
    private ArrayList<Integer> transactionIds;
    private ArrayList<Integer> accountIds;
    private ArrayList<String> accountNames;
    private ArrayList<Integer> transactionAmounts;
    private ArrayList<String> transactionDescriptions;
    private ArrayList<String> transactionDates;
    private ArrayList<String> transactionCategories;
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
        transactionIds = new ArrayList<>();
        accountIds = new ArrayList<>();
        accountNames = new ArrayList<>();
        transactionAmounts = new ArrayList<>();
        transactionDescriptions = new ArrayList<>();
        transactionDates = new ArrayList<>();
        transactionCategories = new ArrayList<>();

        RecyclerView recyclerView = binding.searchResultsRecyclerView;
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new SearchTransactionAdapter(this,
                transactionIds,
                accountIds,
                accountNames,
                transactionAmounts,
                transactionDescriptions,
                transactionDates,
                transactionCategories,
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

    private void performSearch(String keyword) {
        transactionIds.clear();
        accountIds.clear();
        accountNames.clear();
        transactionAmounts.clear();
        transactionDescriptions.clear();
        transactionDates.clear();
        transactionCategories.clear();

        Cursor cursor = db.searchTransactionsByDescription(keyword);
        if (cursor != null) {
            while (cursor.moveToNext()) {
                transactionIds.add(cursor.getInt(0));
                accountIds.add(cursor.getInt(1));
                transactionAmounts.add(cursor.getInt(2));
                transactionDescriptions.add(cursor.getString(3));
                transactionDates.add(cursor.getString(4));
                transactionCategories.add(cursor.getString(5));
                accountNames.add(cursor.getString(6));
            }
            cursor.close();
        }

        adapter.notifyDataSetChanged();

        if (transactionIds.isEmpty() && !keyword.isEmpty()) {
            Toast.makeText(this, "No matching transactions found", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (db != null) db.close();
    }
}
