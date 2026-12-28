package com.example.databank;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

/**
 * Custom adapter for displaying transaction summaries grouped by category.
 */
public class TransactionSummaryAdapter extends RecyclerView.Adapter<TransactionSummaryAdapter.ViewHolder> {
    private final Context context;
    private final List<TransactionSummary> summaries;
    private final OnCategoryClickListener listener;

    public interface OnCategoryClickListener {
        void onCategoryClick(String category);
    }

    public TransactionSummaryAdapter(Context context, List<TransactionSummary> summaries, OnCategoryClickListener listener) {
        this.context = context;
        this.summaries = summaries;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(context);
        View view = inflater.inflate(R.layout.summary_row, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        TransactionSummary summary = summaries.get(position);
        String category = summary.getCategory();
        holder.summaryCategory.setText(category);

        int amountInCents = summary.getAmount();
        int absAmountInCents = Math.abs(amountInCents);

        int totalSpend = 0;
        for (TransactionSummary s : summaries) {
            totalSpend += Math.abs(s.getAmount());
        }

        float percentage = (totalSpend == 0) ? 0f : ((float) absAmountInCents / totalSpend * 100f);

        BigDecimal amount = BigDecimal.valueOf(absAmountInCents).movePointLeft(2);
        String formattedAmount = NumberFormat.getCurrencyInstance(Locale.US).format(amount);
        if (amountInCents < 0) {
            formattedAmount = "-" + formattedAmount;
        }

        String amountAndPercentage = String.format(Locale.US, "%s (%.1f%%)", formattedAmount, percentage);
        holder.summaryAmount.setText(amountAndPercentage);
        holder.summaryAmount.setTextColor(Color.WHITE);

        holder.cardView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onCategoryClick(category);
            }
        });
    }

    @Override
    public int getItemCount() {
        return summaries.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        CardView cardView;
        TextView summaryCategory, summaryAmount;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.summaryCardView);
            summaryCategory = itemView.findViewById(R.id.summaryCategory);
            summaryAmount = itemView.findViewById(R.id.summaryAmount);
        }
    }
}
