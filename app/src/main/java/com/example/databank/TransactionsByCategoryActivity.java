package com.example.databank;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toolbar;

import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.databank.databinding.ActivityTransactionsByCategoryBinding;

import java.util.ArrayList;
import java.util.List;

public class TransactionsByCategoryActivity extends AppCompatActivity {
    private DatabaseHelper db;
    private List<Transaction> transactions;
    private TransactionAdapter transactionAdapter;
    private String category;
    private String fromDate;
    private String toDate;

    private final ActivityResultLauncher<Intent> transactionChangeResultLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            activityResult -> {
                if (activityResult.getResultCode() == RESULT_OK) {
                    loadTransactions();
                    setResult(RESULT_OK);
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ActivityTransactionsByCategoryBinding binding = ActivityTransactionsByCategoryBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        category = getIntent().getStringExtra("category");
        fromDate = getIntent().getStringExtra("fromDate");
        toDate = getIntent().getStringExtra("toDate");

        Toolbar toolbar = binding.transactionsByCategoryAppbar;
        toolbar.setTitle(category != null ? category : "Transactions");

        db = new DatabaseHelper(this);
        transactions = new ArrayList<>();

        transactionAdapter = new TransactionAdapter(this,
                transactions,
                transactionChangeResultLauncher);

        RecyclerView recyclerView = binding.transactionsByCategoryList;
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(transactionAdapter);

        loadTransactions();

        Button backButton = binding.backButton;
        backButton.setOnClickListener(v -> {
            setResult(RESULT_OK);
            finish();
        });

        OnBackPressedCallback callback = new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                setResult(RESULT_OK);
                finish();
            }
        };
        getOnBackPressedDispatcher().addCallback(this, callback);
    }

    @SuppressLint("NotifyDataSetChanged")
    private void loadTransactions() {
        transactions.clear();
        transactions.addAll(db.getTransactionsByCategoryAndDate(category, fromDate, toDate));
        transactionAdapter.notifyDataSetChanged();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (db != null) db.close();
    }
}
