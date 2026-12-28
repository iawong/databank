package com.example.databank;

public class TransactionSummary {
    private final String category;
    private int amount;

    public TransactionSummary(String category, int amount) {
        this.category = category;
        this.amount = amount;
    }

    public String getCategory() {
        return category;
    }

    public int getAmount() {
        return amount;
    }

    public void setAmount(int amount) {
        this.amount = amount;
    }
}
