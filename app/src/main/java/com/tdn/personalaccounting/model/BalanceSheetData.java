package com.tdn.personalaccounting.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Data structure for Balance Sheet snapshots.
 */
public class BalanceSheetData {
    public BigDecimal totalAssets = BigDecimal.ZERO;
    public BigDecimal totalLiabilities = BigDecimal.ZERO;
    public BigDecimal totalEquity = BigDecimal.ZERO;
    public BigDecimal currentAssetsSubtotal = BigDecimal.ZERO;
    public BigDecimal fixedAssetsSubtotal = BigDecimal.ZERO;
    public BigDecimal currentLiabilitiesSubtotal = BigDecimal.ZERO;
    public BigDecimal longTermLiabilitiesSubtotal = BigDecimal.ZERO;
    public BigDecimal equitySubtotal = BigDecimal.ZERO;

    public List<LedgerWithBalance> currentAssetLedgers = new ArrayList<>();
    public List<LedgerWithBalance> fixedAssetLedgers = new ArrayList<>();
    public List<LedgerWithBalance> currentLiabilityLedgers = new ArrayList<>();
    public List<LedgerWithBalance> longTermLiabilityLedgers = new ArrayList<>();
    public List<LedgerWithBalance> equityLedgers = new ArrayList<>();

    public List<LedgerWithBalance> assetLedgersForChart = new ArrayList<>();
    public List<LedgerWithBalance> liabilityLedgersForChart = new ArrayList<>();
}
