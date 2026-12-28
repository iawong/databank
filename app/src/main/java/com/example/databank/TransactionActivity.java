package com.example.databank;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.databank.databinding.ActivityTransactionBinding;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class TransactionActivity extends AppCompatActivity{
    private TransactionAdapter transactionAdapter;
    private DatabaseHelper db;
    private List<Transaction> transactions;
    private int accountId;
    private static final int PAGE_SIZE = 10;
    private boolean isLoading = false;
    private int currentOffset = 0;

    private final ActivityResultLauncher<Intent> addTransactionLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            activityResult -> {
                int resultCode = activityResult.getResultCode();

                if (resultCode == RESULT_OK) {
                    Intent data = activityResult.getData();

                    if (data == null) {
                        Toast.makeText(TransactionActivity.this, R.string.transaction_data_not_found, Toast.LENGTH_SHORT).show();
                        return;
                    }

                    reloadTransactionData();
                }
            }
    );

    private final ActivityResultLauncher<Intent> transactionChangeResultLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            new ActivityResultCallback<ActivityResult>() {
                @Override
                public void onActivityResult(ActivityResult activityResult) {
                    int resultCode = activityResult.getResultCode();

                    if (resultCode == RESULT_OK) {
                        Intent data = activityResult.getData();

                        if (data == null) {
                            Toast.makeText(TransactionActivity.this, R.string.transaction_data_not_found, Toast.LENGTH_SHORT).show();
                            return;
                        }

                        boolean deleteTrans = data.getBooleanExtra("deleteTransaction", false);

                        if (deleteTrans) {
                            int position = data.getIntExtra("transactionPosition", -1);

                            if (position != -1 && position < transactions.size()) {
                                transactions.remove(position);
                                transactionAdapter.notifyItemRemoved(position);
                            }
                        }

                        reloadTransactionData();
                    }
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ActivityTransactionBinding binding = ActivityTransactionBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        accountId = getIntent().getIntExtra("accountId", -1);

        if (accountId == -1) {
            Toast.makeText(TransactionActivity.this, "Account id not found", Toast.LENGTH_SHORT).show();
            finish();
        }

        int accountPosition = getIntent().getIntExtra("accountPosition", -1);

        if (accountPosition == -1) {
            Toast.makeText(TransactionActivity.this, "Account position not found", Toast.LENGTH_SHORT).show();
            finish();
        }

        FloatingActionButton addTransaction = binding.addTransactionButton;
        addTransaction.setOnClickListener(v -> {
            Intent intent = new Intent(TransactionActivity.this, NewTransactionActivity.class);
            intent.putExtra("accountId", accountId);
            addTransactionLauncher.launch(intent);
        });

        Button back = binding.backToAccountsButton;
        back.setOnClickListener(v -> goBackToAccounts(accountPosition));

        OnBackPressedCallback callback = new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                goBackToAccounts(accountPosition);
            }
        };

        this.getOnBackPressedDispatcher().addCallback(this, callback);

        db = new DatabaseHelper(TransactionActivity.this);
        transactions = new ArrayList<>();

        transactionAdapter = new TransactionAdapter(TransactionActivity.this,
                                                    accountId,
                                                    accountPosition,
                                                    transactions,
                                                    transactionChangeResultLauncher);

        // load the first 10 transactions
        loadTransactions();

        RecyclerView transactionRecyclerView = binding.transactionList;

        transactionRecyclerView.setAdapter(transactionAdapter);
        transactionRecyclerView.setLayoutManager(new LinearLayoutManager(TransactionActivity.this));
        transactionRecyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);

                LinearLayoutManager layoutManager = (LinearLayoutManager) recyclerView.getLayoutManager();

                if (!isLoading && layoutManager != null && layoutManager.findLastCompletelyVisibleItemPosition() == transactions.size() - 1) {
                    loadTransactions();
                }
            }
        });
    }

    /**
     * this will handle pagination for transactions
     * we show the first 10 transactions and then when we scroll
     * to the bottom, we show the next 10 and so on
     */
    private void loadTransactions() {
        // Prevent duplicate loads
        if (isLoading) return;
        isLoading = true;

        List<Transaction> newTransactions = db.getAccountTransactions(accountId, PAGE_SIZE, currentOffset);

        if (!newTransactions.isEmpty()) {
            int startPos = transactions.size();
            transactions.addAll(newTransactions);
            transactionAdapter.notifyItemRangeInserted(startPos, newTransactions.size());
            currentOffset += newTransactions.size();
        } else {
            Toast.makeText(TransactionActivity.this, R.string.no_more_transactions, Toast.LENGTH_SHORT).show();
        }

        isLoading = false;
    }

    /**
     * This will reload the transactions that have already been loaded
     * after adding a new transaction or updating a transaction
     * Updating a transaction may not necessarily change the date,
     * but nevertheless, it's easier to just reload all the transactions
     * just in case a date change was made.
     * I am suppressing the NotifyDataSetChanged because a transaction can be pushed
     * outside the 10 most recent transactions to anywhere else.
     */
    private void reloadTransactionData() {
        int size = transactions.size();
        transactions.clear();
        transactionAdapter.notifyItemRangeRemoved(0, size);

        currentOffset = 0;
        isLoading = false;

        // Load the first batch of transactions
        loadTransactions();
    }

    /**
     * When the activity is destroyed, close the database
     */
    @Override
    protected void onDestroy() {
        super.onDestroy();

        // close the database connection when the app is closed
        if (db != null) db.close();
    }

    private void goBackToAccounts(int accountPosition) {
        Intent returnToAccounts = new Intent();
        returnToAccounts.putExtra("position", accountPosition);
        returnToAccounts.putExtra("accountId", accountId);
        setResult(RESULT_OK, returnToAccounts);
        finish();
    }
}
