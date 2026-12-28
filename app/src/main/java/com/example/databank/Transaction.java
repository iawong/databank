package com.example.databank;

public class Transaction {
    private final int id;
    private final int accountId;
    private final String accountName;
    private final int amount;
    private final String description;
    private final String date;
    private final String category;

    public Transaction(int id, int accountId, String accountName, int amount, String description, String date, String category) {
        this.id = id;
        this.accountId = accountId;
        this.accountName = accountName;
        this.amount = amount;
        this.description = description;
        this.date = date;
        this.category = category;
    }

    public int getId() {
        return id;
    }

    public int getAccountId() {
        return accountId;
    }

    public String getAccountName() {
        return accountName;
    }

    public int getAmount() {
        return amount;
    }

    public String getDescription() {
        return description;
    }

    public String getDate() {
        return date;
    }

    public String getCategory() {
        return category;
    }
}
