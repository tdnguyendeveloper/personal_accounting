package com.tdn.personalaccounting;

import java.util.HashMap;
import java.util.Map;

public class DefaultLedgerIds {
    public long cashWallet, checking, savings, investment;
    public long creditCard, studentLoan;
    public long salary, freelance, ownerFund, dividends;
    public long rent, groceries, utilities, transport, entertainment, insurance, dining, shopping;

    public Map<String, Long> categoryIds = new HashMap<>();
}
