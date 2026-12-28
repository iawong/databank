package com.example.databank;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class SearchTransactionAdapter extends RecyclerView.Adapter<SearchTransactionAdapter.ViewHolder> {
    private final Context context;
    private final List<Transaction> transactions;
    private final ActivityResultLauncher<Intent> transactionChangeResultLauncher;

    public SearchTransactionAdapter(Context context,
                                    List<Transaction> transactions,
                                    ActivityResultLauncher<Intent> transactionChangeResultLauncher) {
        this.context = context;
        this.transactions = transactions;
        this.transactionChangeResultLauncher = transactionChangeResultLauncher;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(context);
        View view = inflater.inflate(R.layout.search_transaction_row, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Transaction transaction = transactions.get(position);
        int amountInCents = transaction.getAmount();
        BigDecimal amount = BigDecimal.valueOf(Math.abs(amountInCents)).movePointLeft(2);
        String baseCurrency = NumberFormat.getCurrencyInstance(Locale.US).format(amount);
        String currencyFormatted = (amountInCents < 0 ? "-" : "") + baseCurrency;

        if (amountInCents < 0) {
            holder.transactionAmount.setTextColor(Color.parseColor("#F44336"));
        } else {
            holder.transactionAmount.setTextColor(Color.parseColor("#4CAF50"));
        }

        holder.transactionAmount.setText(currencyFormatted);
        holder.transactionAccount.setText(context.getString(R.string.account_format, transaction.getAccountName()));

        String description = transaction.getDescription();
        String descriptionPreview = description != null && description.length() >= 25 ? description.substring(0, 25) + "..." : description;
        holder.transactionDescription.setText(descriptionPreview);

        holder.transactionDate.setText(transaction.getDate());
        holder.transactionCategory.setText(transaction.getCategory());

        holder.cardView.setOnClickListener(v -> {
            int pos = holder.getAdapterPosition();
            if (pos == RecyclerView.NO_POSITION || pos >= transactions.size()) return;

            Transaction t = transactions.get(pos);
            Intent intent = new Intent(context, EditTransactionActivity.class);
            intent.putExtra("accountId", t.getAccountId());
            intent.putExtra("transactionId", t.getId());
            intent.putExtra("transactionAmount", t.getAmount());
            intent.putExtra("transactionDescription", t.getDescription());
            intent.putExtra("transactionDate", t.getDate());
            intent.putExtra("transactionCategory", t.getCategory());
            intent.putExtra("accountPosition", -1);
            intent.putExtra("transactionPosition", pos);
            transactionChangeResultLauncher.launch(intent);
        });
    }

    @Override
    public int getItemCount() {
        return transactions.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        CardView cardView;
        TextView transactionAmount, transactionAccount, transactionDescription, transactionDate, transactionCategory;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.searchTransactionCardView);
            transactionAmount = itemView.findViewById(R.id.searchTransactionAmount);
            transactionAccount = itemView.findViewById(R.id.searchTransactionAccount);
            transactionDescription = itemView.findViewById(R.id.searchTransactionDescription);
            transactionDate = itemView.findViewById(R.id.searchTransactionDate);
            transactionCategory = itemView.findViewById(R.id.searchTransactionCategory);
        }
    }
}
