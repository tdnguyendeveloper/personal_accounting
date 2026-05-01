package com.tdn.personalaccounting.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Currency;
import java.util.Locale;

public class CurrencyUtils {

    public static String formatAmount(BigDecimal amount, String currencyCode) {
        if (amount == null) return getSymbol(currencyCode) + "0";
        
        String symbol = getSymbol(currencyCode);
        boolean isVietnamese = "VND".equalsIgnoreCase(currencyCode);
        String sign = amount.signum() < 0 ? "-" : "";
        
        if (isVietnamese) {
            return String.format(Locale.getDefault(), "%s%,.0f %s", sign, amount.abs(), symbol);
        } else {
            return sign + symbol + String.format(Locale.getDefault(), "%,.2f", amount.abs());
        }
    }

    public static String formatLargeAmount(BigDecimal amount, String currencyCode) {
        return formatAmount(amount, currencyCode);
    }

    public static String formatCompactAmount(BigDecimal amount, String currencyCode) {
        if (amount == null) return getSymbol(currencyCode) + "0";
        
        String symbol = getSymbol(currencyCode);
        String sign = amount.signum() < 0 ? "-" : "";
        BigDecimal absAmount = amount.abs();
        
        if (absAmount.compareTo(new BigDecimal(1000000)) >= 0) {
            return String.format(Locale.getDefault(), "%s%s%.1fM", sign, symbol, absAmount.divide(new BigDecimal(1000000), 1, RoundingMode.HALF_UP));
        } else if (absAmount.compareTo(new BigDecimal(1000)) >= 0) {
            return String.format(Locale.getDefault(), "%s%s%.0fK", sign, symbol, absAmount.divide(new BigDecimal(1000), 0, RoundingMode.HALF_UP));
        }
        return formatAmount(amount, currencyCode);
    }

    public static String getSymbol(String currencyCode) {
        if (currencyCode == null || currencyCode.isEmpty()) return "$";
        try {
            return Currency.getInstance(currencyCode).getSymbol();
        } catch (Exception e) {
            if ("VND".equalsIgnoreCase(currencyCode)) return "₫";
            return "$";
        }
    }
}
