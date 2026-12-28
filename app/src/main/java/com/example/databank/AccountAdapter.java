package com.example.databank;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

/**
 * custom adapter for an account object
 */
public class AccountAdapter extends RecyclerView.Adapter<AccountAdapter.ViewHolder> {
    private final Context context;
    private final List<Account> accounts;
    private final ActivityResultLauncher<Intent> transactionResultLauncher;
    private final ActivityResultLauncher<Intent> accountChangeResultLauncher;
    private final OnDeleteListener deleteListener;

    public AccountAdapter (Context context,
                           List<Account> accounts,
                           ActivityResultLauncher<Intent> transactionResultLauncher,
                           ActivityResultLauncher<Intent> accountChangeResultLauncher,
                           OnDeleteListener deleteListener) {
        this.context = context;
        this.accounts = accounts;
        this.transactionResultLauncher = transactionResultLauncher;
        this.accountChangeResultLauncher = accountChangeResultLauncher;
        this.deleteListener = deleteListener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(context);
        View view = inflater.inflate(R.layout.account_row, parent, false);

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Account account = accounts.get(position);
        holder.accountName.setText(String.valueOf(account.getName()));

        int balanceInCents = account.getBalance();
        BigDecimal balanceDisplay = BigDecimal.valueOf(balanceInCents).movePointLeft(2);
        String formattedBalance = NumberFormat.getCurrencyInstance(Locale.US).format(balanceDisplay);

        // set balance colors
        if (balanceInCents < 0) {
            holder.accountBalance.setTextColor(Color.parseColor("#F44336"));
        } else {
            holder.accountBalance.setTextColor(Color.parseColor("#4CAF50"));
        }

        holder.accountBalance.setText(R.string.hidden);

        holder.accountBalance.setOnClickListener(new View.OnClickListener() {
            Boolean hidden = true;

            @Override
            public void onClick(View v) {
                if (hidden) {
                    holder.accountBalance.setText(formattedBalance);
                    hidden = false;
                } else {
                    holder.accountBalance.setText(R.string.hidden);
                    hidden = true;
                }
            }
        });

        holder.editButton.setOnClickListener(v -> {
            int pos = holder.getAdapterPosition();
            if (pos == RecyclerView.NO_POSITION || pos >= accounts.size()) return;
            Account acc = accounts.get(pos);
            Intent changeAccountDetails = new Intent(context, EditAccountActivity.class);
            changeAccountDetails.putExtra("accountId", acc.getId());
            changeAccountDetails.putExtra("accountName", acc.getName());
            changeAccountDetails.putExtra("position", pos);
            accountChangeResultLauncher.launch(changeAccountDetails);
        });

        holder.deleteButton.setOnClickListener(v -> {
            int pos = holder.getAdapterPosition();
            if (pos == RecyclerView.NO_POSITION || pos >= accounts.size()) return;
            Account acc = accounts.get(pos);
            deleteListener.onAccountDelete(pos, acc.getId());
        });

        holder.cardView.setOnClickListener(v -> {
            int pos = holder.getAdapterPosition();
            if (pos == RecyclerView.NO_POSITION || pos >= accounts.size()) return;
            Account acc = accounts.get(pos);
            Intent viewTransactions = new Intent(context, TransactionActivity.class);
            viewTransactions.putExtra("accountPosition", pos);
            viewTransactions.putExtra("accountId", acc.getId());
            transactionResultLauncher.launch(viewTransactions);
        });
    }

    @Override
    public int getItemCount() {
        return accounts.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        CardView cardView;
        TextView accountName, accountBalance;
        ImageButton editButton, deleteButton;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            cardView = itemView.findViewById(R.id.accountCardView);
            accountName = itemView.findViewById(R.id.accountName);
            accountBalance = itemView.findViewById(R.id.accountBalance);
            editButton = itemView.findViewById(R.id.editAccount);
            deleteButton = itemView.findViewById(R.id.removeAccount);
        }
    }
}
