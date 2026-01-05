package com.tdn.personalaccounting.persistance;

import java.util.List;

public class Journal {
    private List<Transaction> transactions;

    public Journal(List<Transaction> transactions) {
        this.transactions = transactions;
    }

    public List<Transaction> getTransactions() {
        return transactions;
    }

    public void setTransactions(List<Transaction> transactions) {
        this.transactions = transactions;
    }
}
