package com.tdn.personalaccounting.util;

import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.repository.entity.LedgerIcon;

import java.util.ArrayList;
import java.util.List;

/**
 * Central library for all selectable icons in the app.
 * Icons are categorized and include sharp SVG path data for professional rendering.
 */
public class LedgerIconLibrary {

    public static class IconInfo {
        public final String name;
        public final int resId;
        public final String svgPath;
        public final String category;

        public IconInfo(String name, int resId, String svgPath, String category) {
            this.name = name;
            this.resId = resId;
            this.svgPath = svgPath;
            this.category = category;
        }

        public LedgerIcon toEntity() {
            return new LedgerIcon(name, resId, svgPath);
        }
    }

    private static final List<IconInfo> ICONS = new ArrayList<>();

    static {
        // --- Household ---
        addIcon("ic_home", R.drawable.ic_home, "M10 20v-6h4v6h5v-8h3L12 3 2 12h3v8z", "Household");
        addIcon("ic_lightbulb", R.drawable.ic_account_circle, "M12 2C8.14 2 5 5.14 5 9c0 2.38 1.19 4.47 3 5.74V17c0 .55.45 1 1 1h6c.55 0 1-.45 1-1v-2.26c1.81-1.27 3-3.36 3-5.74 0-3.86-3.14-7-7-7zm2.85 11.1l-.85.6V16h-4v-2.3l-.85-.6C8.25 12.4 7 10.8 7 9c0-2.76 2.24-5 5-5s5 2.24 5 5c0 1.8-1.25 3.4-3.15 4.1zM9 21c0 .55.45 1 1 1h4c.55 0 1-.45 1-1v-1H9v1z", "Household");
        addIcon("ic_kitchen", R.drawable.ic_account_circle, "M18 2.01L6 2c-1.1 0-2 .89-2 2v16c0 1.1.9 2 2 2h12c1.1 0 2-.9 2-2V4c0-1.11-.9-1.99-2-1.99zM18 20H6v-9.02h12V20zm0-11H6V4h12v5zM8 5h2v3H8V5zm0 7h2v5H8v-5z", "Household");
        addIcon("ic_bed", R.drawable.ic_account_circle, "M21 10.78V8c0-1.1-.9-2-2-2h-7V4H4v15H2v2h20v-2h-2v-8.22zM12 8h7v2.78c-1.18.35-2 1.44-2 2.72V17h-5V8zM6 6h4v5H6V6zm0 11v-4c0-1.66 1.34-3 3-3h1v7H6z", "Household");
        addIcon("ic_bathtub", R.drawable.ic_account_circle, "M7 14c1.1 0 2 .9 2 2s-.9 2-2 2-2-.9-2-2 .9-2 2-2zM20 13V3h-2v10H6V3H4v10c-1.1 0-2 .9-2 2v2c0 2.21 1.79 4 4 4h12c2.21 0 4-1.79 4-4v-2c0-1.1-.9-2-2-2z", "Household");
        addIcon("ic_cleaning_services", R.drawable.ic_account_circle, "M15 11V1H9v10H3v9c0 1.1.9 2 2 2h18c1.1 0 2-.9 2-2v-9h-10zm-2 0h-2V3h2v8zM5 13h14v7H5v-7z", "Household");
        addIcon("ic_chair", R.drawable.ic_account_circle, "M20 8h-3V4H7v4H4c-1.1 0-2 .9-2 2v6h2v6h2v-6h12v6h2v-6h2v-6c0-1.1-.9-2-2-2zM9 6h6v2H9V6zm11 10H4v-4h16v4z", "Household");
        addIcon("ic_coffee", R.drawable.ic_account_circle, "M18.5 3H6c-1.1 0-2 .9-2 2v10c0 2.21.79 4.21 2.12 5.76.13.13.29.24.46.33L7.5 22h9l.92-.91c.17-.09.33-.2.46-.33C19.21 19.21 20 17.21 20 15V5c0-1.1-.9-2-2-2h-.5zm-1.5 2v10c0 1.65-.67 3.15-1.76 4.24L15 19.5l-.24-.26C13.67 18.15 13 16.65 13 15V5h4z", "Household");
        addIcon("ic_microwave", R.drawable.ic_account_circle, "M20 4H4c-1.1 0-2 .9-2 2v12c0 1.1.9 2 2 2h16c1.1 0 2-.9 2-2V6c0-1.1-.9-2-2-2zM9 16H4V8h5v8zm2 0V8h7v8h-7zM20 16h-1V8h1v8zM4 18h16v-2h-16v2z", "Household");
        addIcon("ic_local_laundry_service", R.drawable.ic_account_circle, "M18 2.01L6 2c-1.11 0-2 .89-2 2v16c0 1.1.89 2 2 2h12c1.1 0 2-.9 2-2V4c0-1.11-.9-1.99-2-1.99zM12 20c-3.31 0-6-2.69-6-6s2.69-6 6-6 6 2.69 6 6-2.69 6-6 6zM7 11h2v2H7v-2zm4 0h2v2h-2v-2zm4 0h2v2h-2v-2z", "Household");
        addIcon("ic_yard", R.drawable.ic_account_circle, "M12 2L4 5v6.09c0 5.05 3.41 9.76 8 10.91 4.59-1.15 8-5.86 8-10.91V5l-8-3zm6 9.09c0 4-2.55 7.7-6 8.83-3.45-1.13-6-4.82-6-8.83V6.31l6-2.25 6 2.25v4.78z", "Household");
        addIcon("ic_window", R.drawable.ic_account_circle, "M19 3H5c-1.1 0-2 .9-2 2v14c0 1.1.9 2 2 2h14c1.1 0 2-.9 2-2V5c0-1.1-.9-2-2-2zm-1 16H6v-6h12v6zm0-8H6V5h12v6z", "Household");
        addIcon("ic_desk", R.drawable.ic_account_circle, "M2 6v12h2V8h10v10h2v-2h4v2h2V6H2zm18 8h-4v-2h4v2zm0-4h-4V8h4v2z", "Household");
        addIcon("ic_router", R.drawable.ic_account_circle, "M19 13h-2V9h-2v4H5c-1.1 0-2 .9-2 2v4c0 1.1.9 2 2 2h14c1.1 0 2-.9 2-2v-4c0-1.1-.9-2-2-2zM19 19H5v-4h14v4zM15 17c0 .55-.45 1-1 1s-1-.45-1-1 .45-1 1-1 1 .45 1 1zm3 0c0 .55-.45 1-1 1s-1-.45-1-1 .45-1 1-1 1 .45 1 1z", "Household");
        addIcon("ic_dishwasher", R.drawable.ic_account_circle, "M18 2H6c-1.1 0-2 .9-2 2v16c0 1.1.9 2 2 2h12c1.1 0 2-.9 2-2V4c0-1.1-.9-2-2-2zm0 18H6V4h12v16zM12 5.5c-1.38 0-2.5 1.12-2.5 2.5s1.12 2.5 2.5 2.5 2.5-1.12 2.5-2.5-1.12-2.5-2.5-2.5zm0 9c-1.38 0-2.5 1.12-2.5 2.5s1.12 2.5 2.5 2.5 2.5-1.12 2.5-2.5-1.12-2.5-2.5-2.5z", "Household");
        addIcon("ic_water_drop", R.drawable.ic_account_circle, "M12 2c-5.33 4.55-8 8.48-8 11.8 0 4.98 3.8 8.2 8 8.2s8-3.22 8-8.2c0-3.32-2.67-7.25-8-11.8zM12 20c-3.35 0-6-2.57-6-6.2 0-2.34 1.95-5.44 6-9.14 4.05 3.7 6 6.79 6 9.14 0 3.63-2.65 6.2-6 6.2z", "Household");

        // --- Business ---
        addIcon("ic_work", R.drawable.ic_salary, "M20 6h-4V4c0-1.11-.89-2-2-2h-4c-1.11 0-2 .89-2 2v2H4c-1.11 0-1.99.89-1.99 2L2 19c0 1.11.89 2 2 2h16c1.11 0 2-.89 2-2V8c0-1.11-.89-2-2-2zm-8-2h4v2h-4V4zm8 15H4V8h16v11z", "Business");
        addIcon("ic_account_balance", R.drawable.ic_ledger_balance, "M4 10v7h3v-7H4zm6 0v7h3v-7h-3zM2 22h19v-3H2v3zm14-12v7h3v-7h-3zm-4.5-9L2 6v2h19V6l-9.5-5z", "Business");
        addIcon("ic_payments", R.drawable.ic_payments, "M19 14V6c0-1.1-.9-2-2-2H3c-1.1 0-2 .9-2 2v8c0 1.1.9 2 2 2h14c1.1 0 2-.9 2-2zm-2 0H3V6h14v8zm-7-7c-1.66 0-3 1.34-3 3s1.34 3 3 3 3-1.34 3-3-1.34-3-3-3zm13 0v11c0 1.1-.9 2-2 2H4v-2h17V7h2z", "Business");
        addIcon("ic_receipt", R.drawable.ic_account_circle, "M18 17H6v-2h12v2zm0-4H6v-2h12v2zm0-4H6V7h12v2zM3 22l1.5-1.5L6 22l1.5-1.5L9 22l1.5-1.5L12 22l1.5-1.5L15 22l1.5-1.5L18 22l1.5-1.5L21 22V2l-1.5 1.5L18 2l-1.5 1.5L15 2l-1.5 1.5L12 2l-1.5 1.5L9 2l-1.5 1.5L6 2l-1.5 1.5L3 2v20z", "Business");
        addIcon("ic_assessment", R.drawable.ic_assessment_black_24dp, "M19 3H5c-1.1 0-2 .9-2 2v14c0 1.1.9 2 2 2h14c1.1 0 2-.9 2-2V5c0-1.1-.9-2-2-2zM9 17H7v-7h2v7zm4 0h-2V7h2v7zm4 0h-2v-4h2v4z", "Business");
        addIcon("ic_store", R.drawable.ic_account_circle, "M20 4H4v2h16V4zm1 10v-2l-1-5H4l-1 5v2h1v6h10v-6h4v6h2v-6h1zm-9 4H6v-4h6v4z", "Business");
        addIcon("ic_construction", R.drawable.ic_account_circle, "M13.78 12.3l2.97 2.97L21 10.98l-2.97-2.97 2.97-2.97L18.03 2.07l-2.97 2.97-2.97-2.97-2.97 2.97 2.97 2.97-6.04 6.04c-.11-.01-.21-.02-.32-.02-1.66 0-3 1.34-3 3s1.34 3 3 3 3-1.34 3-3c0-.11-.01-.21-.02-.32l6.04-6.04z", "Business");
        addIcon("ic_business", R.drawable.ic_account_circle, "M12 7V3H2v18h20V7H12zM6 19H4v-2h2v2zm0-4H4v-2h2v2zm0-4H4V9h2v2zm0-4H4V5h2v2zm4 12H8v-2h2v2zm0-4H8v-2h2v2zm0-4H8V9h2v2zm0-4H8V5h2v2zm10 12h-8v-2h2v-2h-2v-2h2v-2h-2V9h8v10zm-2-8h-2v2h2v-2zm0 4h-2v2h2v-2z", "Business");
        addIcon("ic_factory", R.drawable.ic_account_circle, "M22 22H2V10l10-6v6l10-6v18zM7 15h2v2H7v-2zm4 0h2v2h-2v-2zm4 0h2v2h-2v-2z", "Business");
        addIcon("ic_calculate", R.drawable.ic_account_circle, "M19 3H5c-1.1 0-2 .9-2 2v14c0 1.1.9 2 2 2h14c1.1 0 2-.9 2-2V5c0-1.1-.9-2-2-2zm-6 13h-2v-2h2v2zm0-4h-2v-2h2v2zm0-4h-2V6h2v2zm4 8h-2v-2h2v2zm0-4h-2v-2h2v2zm0-4h-2V6h2v2zM7 16H6v-2h2v2H7zm0-4H6v-2h2v2H7zm0-4H6V6h2v2H7z", "Business");
        addIcon("ic_analytics", R.drawable.ic_account_circle, "M19 3H5c-1.1 0-2 .9-2 2v14c0 1.1.9 2 2 2h14c1.1 0 2-.9 2-2V5c0-1.1-.9-2-2-2zM9 17H7v-5h2v5zm4 0h-2V7h2v10zm4 0h-2v-8h2v8z", "Business");
        addIcon("ic_pie_chart", R.drawable.ic_account_circle, "M11 2v20c-5.07-.5-9-4.79-9-10s3.93-9.5 9-10zm2.03 0v8.99H22c-.47-4.74-4.24-8.52-8.97-8.99zm0 11.01V22c4.74-.47 8.5-4.25 8.97-8.99h-8.97z", "Business");
        addIcon("ic_currency_exchange", R.drawable.ic_account_circle, "M12.89 11.1c-1.78-.59-2.64-.96-2.64-1.9 0-1.02 1.11-1.73 2.8-1.73 1.69 0 2.82.71 2.82 1.73h1.9c0-1.86-1.52-3.35-3.82-3.63V4h-1.8v1.57c-2.3.28-3.82 1.77-3.82 3.63 0 2.25 1.83 3.38 4.7 4.16 1.78.59 2.64.96 2.64 1.9 0 1.02-1.11 1.73-2.8 1.73-1.69 0-2.82-.71-2.82-1.73H8.17c0 1.86 1.52 3.35 3.82 3.63V20h1.8v-1.57c2.3-.28 3.82-1.77 3.82-3.63 0-2.25-1.83-3.38-4.7-4.16z", "Business");
        addIcon("ic_wallet", R.drawable.ic_account_circle, "M21 18c0 1.1-.9 2-2 2H5c-1.11 0-2-.9-2-2V6c0-1.1.89-2 2-2h14c1.1 0 2 .9 2 2v1h-9c-1.11 0-2 .9-2 2v8c0 1.1.89 2 2 2h9v1zm-9-10v8h10V8H12zm4 5.5c-.83 0-1.5-.67-1.5-1.5s.67-1.5 1.5-1.5 1.5.67 1.5 1.5-.67 1.5-1.5 1.5z", "Business");
        addIcon("ic_sell", R.drawable.ic_account_circle, "M21.41 11.58l-9-9C12.05 2.22 11.55 2 11 2H4c-1.1 0-2 .9-2 2v7c0 .55.22 1.05.59 1.42l9 9c.36.36.86.58 1.41.58.55 0 1.05-.22 1.41-.59l7-7c.37-.36.59-.86.59-1.41 0-.55-.23-1.06-.59-1.42zM5.5 7c-.83 0-1.5-.67-1.5-1.5S4.67 4 5.5 4 7 4.67 7 5.5 6.33 7 5.5 7z", "Business");

        // --- Travel ---
        addIcon("ic_flight", R.drawable.ic_account_circle, "M21 16v-2l-8-5V3.5c0-.83-.67-1.5-1.5-1.5S10 2.67 10 3.5V9l-8 5v2l8-2.5V19l-2 1.5V22l3.5-1 3.5 1v-1.5L13 19v-5.5l8 2.5z", "Travel");
        addIcon("ic_hotel", R.drawable.ic_account_circle, "M7 13c1.66 0 3-1.34 3-3S8.66 7 7 7s-3 1.34-3 3 1.34 3 3 3zm12-6h-8v7H3V5H1v15h2v-3h18v3h2v-9c0-2.21-1.79-4-4-4z", "Travel");
        addIcon("ic_directions_car", R.drawable.ic_account_circle, "M18.92 6.01C18.72 5.42 18.16 5 17.5 5h-11c-.66 0-1.21.42-1.42 1.01L3 12v8c0 .55.45 1 1 1h1c.55 0 1-.45 1-1v-1h12v1c0 .55.45 1 1 1h1c.55 0 1-.45 1-1v-8L18.92 6.01zM6.5 16c-.83 0-1.5-.67-1.5-1.5S5.67 13 6.5 13s1.5.67 1.5 1.5S7.33 16 6.5 16zm11 0c-.83 0-1.5-.67-1.5-1.5s.67-1.5 1.5-1.5 1.5.67 1.5 1.5-.67 1.5-1.5 1.5zM5 11l1.5-4.5h11L19 11H5z", "Travel");
        addIcon("ic_directions_bus", R.drawable.ic_account_circle, "M4 16c0 .88.39 1.67 1 2.22V20c0 .55.45 1 1 1h1c.55 0 1-.45 1-1v-1h10v1c0 .55.45 1 1 1h1c.55 0 1-.45 1-1v-1.78c.61-.55 1-1.34 1-2.22V6c0-3.5-3.58-4-8-4s-8 .5-8 4v10zm3.5 1c-.83 0-1.5-.67-1.5-1.5S6.67 14 7.5 14s1.5.67 1.5 1.5S8.33 17 7.5 17zm9 0c-.83 0-1.5-.67-1.5-1.5s.67-1.5 1.5-1.5 1.5.67 1.5 1.5-.67 1.5-1.5 1.5zM18 11H6V6h12v5z", "Travel");
        addIcon("ic_train", R.drawable.ic_account_circle, "M12 2c-4 0-8 .5-8 4v9.5C4 17.43 5.57 19 7.5 19L6 20.5v.5h12v-.5L16.5 19c1.93 0 3.5-1.57 3.5-3.5V6c0-3.5-4-4-8-4zM7.5 17c-.83 0-1.5-.67-1.5-1.5S6.67 14 7.5 14s1.5.67 1.5 1.5S8.33 17 7.5 17zm3.5-6H6V6h5v5zm5 0h-5V6h5v5zm.5 6c-.83 0-1.5-.67-1.5-1.5s.67-1.5 1.5-1.5 1.5.67 1.5 1.5-.67 1.5-1.5 1.5z", "Travel");
        addIcon("ic_map", R.drawable.ic_account_circle, "M20.5 3l-.16.03L15 5.1 9 3 3.36 4.9c-.21.07-.36.25-.36.48V20.5c0 .28.22.5.5.5l.16-.03L9 18.9l6 2.1 5.64-1.9c.21-.07.36-.25.36-.48V3.5c0-.28-.22-.5-.5-.5zM15 19l-6-2.11V5l6 2.11V19z", "Travel");
        addIcon("ic_local_gas_station", R.drawable.ic_account_circle, "M19.77 7.23l.01-.01-3.72-3.72L15 4.56l2.11 2.11c-.94.36-1.61 1.26-1.61 2.33 0 1.38 1.12 2.5 2.5 2.5.36 0 .69-.08 1-.21v7.21c0 .55-.45 1-1 1s-1-.45-1-1V14c0-1.1-.9-2-2-2h-1V5c0-1.1-.9-2-2-2H4c-1.1 0-2 .9-2 2v16h10v-7.5h1.5v7.5c0 1.38 1.12 2.5 2.5 2.5s2.5-1.12 2.5-2.5V9c0-.69-.28-1.32-.73-1.77zM10 10H5V6h5v4z", "Travel");
        addIcon("ic_directions_boat", R.drawable.ic_account_circle, "M20 21c-1.39 0-2.78-.47-4-1.32-2.44 1.71-5.56 1.71-8 0-1.22.85-2.61 1.32-4 1.32V19c1.1 0 2.12-.31 3-.91 1.76 1.2 4.24 1.2 6 0 .88.6 1.9 0.91 3 .91V21zM1 16l3.5-3v-4c0-4.14 3.36-7.5 7.5-7.5s7.5 3.36 7.5 7.5v4l3.5 3v1H1v-1zm16-7c0-2.76-2.24-5-5-5s-5 2.24-5 5v3h10V9z", "Travel");
        addIcon("ic_car_rental", R.drawable.ic_account_circle, "M18.92 6.01C18.72 5.42 18.16 5 17.5 5H15V3H9v2H6.5c-.66 0-1.21.42-1.42 1.01L3 12v8c0 .55.45 1 1 1h1c.55 0 1-.45 1-1v-1h12v1c0 .55.45 1 1 1h1c.55 0 1-.45 1-1v-8L18.92 6.01zM7 12l1.41-4.24c.06-.18.22-.3.41-.3h6.36c.19 0 .35.12.41.3L17 12H7zm0 4c-.55 0-1-.45-1-1s.45-1 1-1 1 .45 1 1-.45 1-1 1zm10 0c-.55 0-1-.45-1-1s.45-1 1-1 1 .45 1 1-.45 1-1 1z", "Travel");
        addIcon("ic_explore", R.drawable.ic_account_circle, "M12 2c5.52 0 10 4.48 10 10s-4.48 10-10 10S2 17.52 2 12 6.48 2 12 2zm0 18c4.41 0 8-3.59 8-8s-3.59-8-8-8-8 3.59-8 8 3.59 8 8 8zm2.12-10.12l-4.24 1.41 1.41-4.24 4.24-1.41-1.41 4.24z", "Travel");
        addIcon("ic_beach_access", R.drawable.ic_account_circle, "M13.13 14.56l1.43 1.43 6.44-6.44-1.43-1.43-6.44 6.44zm4.29-11.03l-1.41-1.41-1.41 1.41 1.41 1.41 1.41-1.41zm-3.57 3.57l-1.41-1.41-1.41 1.41 1.41 1.41 1.41-1.41zm-3.57 3.57l-1.41-1.41-1.41 1.41 1.41 1.41 1.41-1.41zm-3.57 3.57l-1.41-1.41-1.41 1.41 1.41 1.41 1.41-1.41z", "Travel");
        addIcon("ic_mountain", R.drawable.ic_account_circle, "M14 6l-3.75 5 2.85 3.8L11.5 16l-2-2.66L6.5 18h11l-3.5-12z", "Travel");
        addIcon("ic_park", R.drawable.ic_account_circle, "M17 12h2L12 2 5.05 12H7l-3.9 6h6.92v4h3.95v-4H21l-4-6zM6.79 16l3.9-6H8.88L12 4.8l3.11 5.2h-1.81l3.91 6H6.79z", "Travel");
        addIcon("ic_restaurant", R.drawable.ic_account_circle, "M11 9H9V2H7v7H5V2H3v7c0 2.12 1.66 3.84 3.75 3.97V22h2.5v-9.03C11.34 12.84 13 11.12 13 9V2h-2v7z M16 6v8h2.5v8h2V2c-2.81 0-5 2.19-5 4z", "Travel");
        addIcon("ic_sailing", R.drawable.ic_account_circle, "M4 20c-1.1 0-2 .9-2 2h20c0-1.1-.9-2-2-2H4zm1.88-5.32c.51.52 1.34.52 1.85 0l4.27-4.27 4.27 4.27c.51.52 1.34.52 1.85 0s.51-1.34 0-1.85l-5.19-5.19c-.51-.51-1.34-.51-1.85 0l-5.19 5.19c-.52.51-.52 1.34-.01 1.85z", "Travel");
        addIcon("ic_moped", R.drawable.ic_account_circle, "M19 7c1.66 0 3 1.34 3 3s-1.34 3-3 3-3-1.34-3-3 1.34-3 3-3zm-14 0c1.66 0 3 1.34 3 3s-1.34 3-3 3-3-1.34-3-3 1.34-3 3-3zm14 8c-2.76 0-5 2.24-5 5h10c0-2.76-2.24-5-5-5zm-14 0c-2.76 0-5 2.24-5 5h10c0-2.76-2.24-5-5-5z", "Travel");

        // --- Activities ---
        addIcon("ic_fitness_center", R.drawable.ic_account_circle, "M20.57 14.86L22 13.43 20.57 12 17 15.57 8.43 7 12 3.43 10.57 2 9.14 3.43 7.71 2 5.57 4.14 4.14 2.71 2.71 4.14 4.14 5.57 2 7.71 3.43 9.14 2 10.57 3.43 12 7 8.43 15.57 17 12 20.57 13.43 22 14.86 20.57 16.29 22 18.43 19.86 19.86 21.29 21.29 19.86 19.86 18.43 22 16.29 20.57 14.86z", "Activities");
        addIcon("ic_movie", R.drawable.ic_account_circle, "M18 4l2 4h-3l-2-4h-2l2 4h-3l-2-4H8l2 4H7L5 4H4c-1.1 0-1.99.9-1.99 2L2 18c0 1.1.9 2 2 2h16c1.1 0 2-.9 2-2V4h-4z", "Activities");
        addIcon("ic_music_note", R.drawable.ic_account_circle, "M12 3v10.55c-.59-.34-1.27-.55-2-.55-2.21 0-4 1.79-4 4s1.79 4 4 4 4-1.79 4-4V7h4V3h-6z", "Activities");
        addIcon("ic_palette", R.drawable.ic_account_circle, "M12 3c-4.97 0-8 3.14-8 7 0 .73.27 1.39.73 1.9.35.39.51.9.44 1.41l-.34 3.39c-.11 1.1.72 2.1 1.81 2.27 1.37.21 2.77-.38 3.37-1.63l.1-.21c.21-.43.6-.74 1.07-.86.32-.08.64-.13.97-.13h1c3.86 0 7-3.14 7-7s-3.14-7-7-7zm-4.5 9c-.83 0-1.5-.67-1.5-1.5S6.67 9 7.5 9s1.5.67 1.5 1.5S8.33 12 7.5 12zm3-4C9.67 8 9 7.33 9 6.5S9.67 5 10.5 5s1.5.67 1.5 1.5S11.33 8 10.5 8zm4 0c-.83 0-1.5-.67-1.5-1.5S13.67 5 14.5 5s1.5.67 1.5 1.5S15.33 8 14.5 8zm3 4c-.83 0-1.5-.67-1.5-1.5S16.67 9 17.5 9s1.5.67 1.5 1.5S18.33 12 17.5 12z", "Activities");
        addIcon("ic_celebration", R.drawable.ic_account_circle, "M2 22l1.5-1.5L5 22l1.5-1.5L8 22l1.5-1.5L11 22V2l-1.5 1.5L8 2l-1.5 1.5L5 2l-1.5 1.5L2 2v20z", "Activities");
        addIcon("ic_sports_basketball", R.drawable.ic_account_circle, "M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm0 18c-4.41 0-8-3.59-8-8s3.59-8 8-8 8 3.59 8 8-3.59 8-8 8zm-5.5-2.5c.7-.7 1.2-1.5 1.5-2.5h8c.3 1 .8 1.8 1.5 2.5C15.8 19.3 14 20 12 20s-3.8-.7-5.5-2.5zm0-11c1.7-1.8 3.5-2.5 5.5-2.5s3.8.7 5.5 2.5c-.7.7-1.2 1.5-1.5 2.5h-8c-.3-1-.8-1.8-1.5-2.5z", "Activities");
        addIcon("ic_sports_soccer", R.drawable.ic_account_circle, "M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm0 18c-4.41 0-8-3.59-8-8s3.59-8 8-8 8 3.59 8 8-3.59 8-8 8zM7 11.5c0-.83.67-1.5 1.5-1.5s1.5.67 1.5 1.5-.67 1.5-1.5 1.5-1.5-.67-1.5-1.5zm6 0c0-.83.67-1.5 1.5-1.5s1.5.67 1.5 1.5-.67 1.5-1.5 1.5-1.5-.67-1.5-1.5z", "Activities");
        addIcon("ic_hiking", R.drawable.ic_account_circle, "M12.5 4c1.1 0 2-.9 2-2s-.9-2-2-2-2 .9-2 2 .9 2 2 2zM15 23l-1.5-6.5-1.5 6.5h-2l1.5-7.5L8.5 10c-.39-.55-.5-1.24-.31-1.89L9.5 3H7c-.55 0-1-.45-1-1s.45-1 1-1h4c.55 0 1 .45 1 1v.79l-1.32 4.41L13 10.5V17h2v6h-2z", "Activities");
        addIcon("ic_surfing", R.drawable.ic_account_circle, "M12 5.5c1.1 0 2-.9 2-2s-.9-2-2-2-2 .9-2 2 .9 2 2 2zM15 15l-1.5-5.5-1.5 5.5h-2l1.5-6.5L8.5 4c-.39-.55-.5-1.24-.31-1.89L9.5 0H7c-.55 0-1-.45-1-1s.45-1 1-1h4c.55 0 1 .45 1 1v.79l-1.32 4.41L13 5.5V10h2v5h-2z", "Activities");
        addIcon("ic_pets", R.drawable.ic_account_circle, "M4.5 9.5c0 1.38 1.12 2.5 2.5 2.5s2.5-1.12 2.5-2.5S8.38 7 7 7s-2.5 1.12-2.5 2.5zm15 0c0 1.38 1.12 2.5 2.5 2.5s2.5-1.12 2.5-2.5S20.88 7 19.5 7s-2.5 1.12-2.5 2.5zm-5 4c0 1.38 1.12 2.5 2.5 2.5s2.5-1.12 2.5-2.5S15.88 11 14.5 11s-2.5 1.12-2.5 2.5zm-5 0c0 1.38 1.12 2.5 2.5 2.5s2.5-1.12 2.5-2.5S10.88 11 9.5 11s-2.5 1.12-2.5 2.5zM12 22c4.42 0 8-3.58 8-8 0-4.42-3.58-8-8-8s-8 3.58-8 8c0 4.42 3.58 8 8 8z", "Activities");
        addIcon("ic_videogame_asset", R.drawable.ic_account_circle, "M21 6H3c-1.1 0-2 .9-2 2v8c0 1.1.9 2 2 2h18c1.1 0 2-.9 2-2V8c0-1.1-.9-2-2-2zm-10 7H8v3H6v-3H3v-2h3V8h2v3h3v2zm4.5 2c-.83 0-1.5-.67-1.5-1.5s.67-1.5 1.5-1.5 1.5.67 1.5 1.5-.67 1.5-1.5 1.5zm4-3c-.83 0-1.5-.67-1.5-1.5S18.67 9 19.5 9s1.5.67 1.5 1.5-.67 1.5-1.5 1.5z", "Activities");
        addIcon("ic_brush", R.drawable.ic_account_circle, "M7 14c-1.66 0-3 1.34-3 3 0 1.31-1.16 2-2 2 .92 1.22 2.49 2 4 2 2.21 0 4-1.79 4-4 0-1.66-1.34-3-3-3zm13.71-9.37l-1.34-1.34c-.39-.39-1.02-.39-1.41 0L9 12.25 11.75 15l8.96-8.96c.39-.39.39-1.02 0-1.41z", "Activities");
        addIcon("ic_camera_alt", R.drawable.ic_account_circle, "M20 4h-3.17L15 2H9L7.17 4H4c-1.1 0-2 .9-2 2v12c0 1.1.9 2 2 2h16c1.1 0 2-.9 2-2V6c0-1.1-.9-2-2-2zm0 14H4V6h4.05l1.83-2h4.24l1.83 2H20v12zM12 7c-2.76 0-5 2.24-5 5s2.24 5 5 5 5-2.24 5-5-2.24-5-5-5zm0 8c-1.65 0-3-1.35-3-3s1.35-3 3-3 3 1.35 3 3-1.35 3-3 3z", "Activities");
    }

    private static void addIcon(String name, int resId, String path, String category) {
        ICONS.add(new IconInfo(name, resId, path, category));
    }

    public static List<IconInfo> getAllIcons() {
        return new ArrayList<>(ICONS);
    }

    public static List<String> getCategories() {
        List<String> categories = new ArrayList<>();
        for (IconInfo info : ICONS) {
            if (!categories.contains(info.category)) {
                categories.add(info.category);
            }
        }
        return categories;
    }

    public static List<IconInfo> getIconsByCategory(String category) {
        List<IconInfo> result = new ArrayList<>();
        for (IconInfo info : ICONS) {
            if (info.category.equals(category)) {
                result.add(info);
            }
        }
        return result;
    }

    public static List<String> getIconNamesByCategory(String category) {
        List<String> result = new ArrayList<>();
        for (IconInfo info : ICONS) {
            if (info.category.equals(category)) {
                result.add(info.name);
            }
        }
        return result;
    }

    public static List<String> getAllIconNames() {
        List<String> names = new ArrayList<>();
        for (IconInfo info : ICONS) {
            names.add(info.name);
        }
        return names;
    }

    public static List<LedgerIcon> getAllIconsAsEntities() {
        List<LedgerIcon> entities = new ArrayList<>();
        for (IconInfo info : ICONS) {
            entities.add(info.toEntity());
        }
        return entities;
    }
}
