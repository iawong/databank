package com.example.databank;

public class ExpectedSpending {
    private final int id;
    private final String name;
    private final int amount;
    private final int day;

    public ExpectedSpending(int id, String name, int amount, int day) {
        this.id = id;
        this.name = name;
        this.amount = amount;
        this.day = day;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getAmount() {
        return amount;
    }

    public int getDay() {
        return day;
    }
}
