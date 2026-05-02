package com.tdn.personalaccounting.model;

import java.util.List;

/**
 * Combined structure of entries and summary for a ledger view.
 */
public class LedgerTransactionData {
    public List<LedgerEntry> entries;
    public LedgerPeriodSummary summary;
}
