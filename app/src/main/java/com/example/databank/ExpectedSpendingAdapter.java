package com.example.databank;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class ExpectedSpendingAdapter extends RecyclerView.Adapter<ExpectedSpendingAdapter.ViewHolder> {
    private final Context context;
    private final List<ExpectedSpending> spendings;
    private final OnSpendingDeleteListener deleteListener;

    public interface OnSpendingDeleteListener {
        void onSpendingDelete(int position, int spendingId);
    }

    public ExpectedSpendingAdapter(Context context,
                                   List<ExpectedSpending> spendings,
                                   OnSpendingDeleteListener deleteListener) {
        this.context = context;
        this.spendings = spendings;
        this.deleteListener = deleteListener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(context);
        View view = inflater.inflate(R.layout.expected_spending_row, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ExpectedSpending spending = spendings.get(position);
        holder.spendingName.setText(spending.getName());
        String spendingDate = "Day " + spending.getDay();
        holder.spendingDate.setText(spendingDate);

        int amountInCents = spending.getAmount();
        BigDecimal amount = BigDecimal.valueOf(Math.abs(amountInCents)).movePointLeft(2);
        String formattedAmount = NumberFormat.getCurrencyInstance(Locale.US).format(amount);
        holder.spendingAmount.setText(formattedAmount);

        holder.deleteButton.setOnClickListener(v -> {
            int pos = holder.getAdapterPosition();
            if (pos == RecyclerView.NO_POSITION || pos >= spendings.size()) return;
            deleteListener.onSpendingDelete(pos, spendings.get(pos).getId());
        });
    }

    @Override
    public int getItemCount() {
        return spendings.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        CardView cardView;
        TextView spendingName, spendingDate, spendingAmount;
        ImageButton deleteButton;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.spendingCardView);
            spendingName = itemView.findViewById(R.id.spendingName);
            spendingDate = itemView.findViewById(R.id.spendingDate);
            spendingAmount = itemView.findViewById(R.id.spendingAmount);
            deleteButton = itemView.findViewById(R.id.removeSpending);
        }
    }
}
