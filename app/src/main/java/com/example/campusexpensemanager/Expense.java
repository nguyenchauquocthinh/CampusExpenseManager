package com.example.campusexpensemanager;

public class Expense {

    public int id;
    public String email;
    public String name;
    public String category;
    public int amount;
    public String note;
    public String date;
    public String type; // ⭐ NEW: thu / chi

    public Expense(int id,
                   String email,
                   String name,
                   String category,
                   int amount,
                   String note,
                   String date,
                   String type) {

        this.id = id;
        this.email = email;
        this.name = name;
        this.category = category;
        this.amount = amount;
        this.note = note;
        this.date = date;
        this.type = type; // ⭐ save type
    }
}
