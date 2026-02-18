package com.tdn.personalaccounting.util;

import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.repository.entity.AccountIcon;

import java.util.ArrayList;
import java.util.List;

public class AccountIconLibrary {

    public static class IconInfo {
        public final String name;
        public final int resId;
        public final String svgPath;

        public IconInfo(String name, int resId, String svgPath) {
            this.name = name;
            this.resId = resId;
            this.svgPath = svgPath;
        }

        public AccountIcon toEntity() {
            return new AccountIcon(name, resId, svgPath);
        }
    }

    private static final List<IconInfo> ICONS = new ArrayList<>();

    static {
        ICONS.add(new IconInfo("ic_account_circle", R.drawable.ic_account_circle, null));
        ICONS.add(new IconInfo("ic_account_balance", R.drawable.ic_account_balance, "M11.5 1L2 6v2h19V6l-9.5-5zM11.5 10v7h3v-7h-3zm-6 0v7h3v-7h-3zm12 0v7h3v-7h-3zM2 22h19v-3H2v3z"));
        ICONS.add(new IconInfo("ic_account_balance_wallet", R.drawable.ic_account_circle, "M21 18c0 1.1-.9 2-2 2H5c-1.11 0-2-.9-2-2V6c0-1.1.89-2 2-2h14c1.1 0 2 .9 2 2v1h-9c-1.11 0-2 .9-2 2v8c0 1.1.89 2 2 2h9v1zm-9-10v8h10V8H12zm4 5.5c-.83 0-1.5-.67-1.5-1.5s.67-1.5 1.5-1.5 1.5.67 1.5 1.5-.67 1.5-1.5 1.5z"));
        ICONS.add(new IconInfo("ic_savings", R.drawable.ic_savings, "M21 12c0 4.97-4.03 9-9 9s-9-4.03-9-9 4.03-9 9-9 9 4.03 9 9zM12 16c2.21 0 4-1.79 4-4s-1.79-4-4-4-4 1.79-4 4 1.79 4 4 4zM13 11h-2v2h2v-2zM12 7c-2.76 0-5 2.24-5 5s2.24 5 5 5 5-2.24 5-5-2.24-5-5-5z"));
        ICONS.add(new IconInfo("ic_credit_card", R.drawable.ic_credit_card, "M20 4H4c-1.11 0-1.99.89-1.99 2L2 18c0 1.11.89 2 2 2h16c1.11 0 2-.89 2-2V6c0-1.11-.89-2-2-2zm0 14H4v-6h16v6zm0-10H4V6h16v2z"));
        ICONS.add(new IconInfo("ic_salary", R.drawable.ic_salary, "M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm1 14h-2v-2h2v2zm0-4h-2V7h2v5z"));
        ICONS.add(new IconInfo("ic_assessment", R.drawable.ic_assessment_black_24dp, "M3.5 18.49l6-6.01 4 4L22 6.92l-1.41-1.41-7.09 7.09-4-4L3 15.09l.5 3.4z"));
        ICONS.add(new IconInfo("ic_shopping_cart", R.drawable.ic_account_circle, "M7 18c-1.1 0-1.99.9-1.99 2S5.9 22 7 22s2-.9 2-2-.9-2-2-2zM1 2v2h2l3.6 7.59-1.35 2.45c-.16.28-.25.61-.25.96 0 1.1.9 2 2 2h12v-2H7.42c-.14 0-.25-.11-.25-.25l.03-.12.9-1.63h7.45c.75 0 1.41-.41 1.75-1.03l3.58-6.49c.08-.14.12-.31.12-.48 0-.55-.45-1-1-1H5.21l-.94-2H1zM17 18c-1.1 0-1.99.9-1.99 2s.89 2 1.99 2 2-.9 2-2-.9-2-2-2z"));
        ICONS.add(new IconInfo("ic_home", R.drawable.ic_account_balance, "M10 20v-6h4v6h5v-8h3L12 3 2 12h3v8z"));
        ICONS.add(new IconInfo("ic_flash_on", R.drawable.ic_account_circle, "M7 2v11h3v9l7-12h-4l4-8z"));
        ICONS.add(new IconInfo("ic_directions_car", R.drawable.ic_account_circle, "M18.92 6.01C18.72 5.42 18.16 5 17.5 5h-11c-.66 0-1.21.42-1.42 1.01L3 12v8c0 .55.45 1 1 1h1c.55 0 1-.45 1-1v-1h12v1c0 .55.45 1 1 1h1c.55 0 1-.45 1-1v-8L18.92 6.01zM6.5 16c-.83 0-1.5-.67-1.5-1.5S5.67 13 6.5 13s1.5.67 1.5 1.5S7.33 16 6.5 16zm11 0c-.83 0-1.5-.67-1.5-1.5s.67-1.5 1.5-1.5 1.5.67 1.5 1.5-.67 1.5-1.5 1.5zM5 11l1.5-4.5h11L19 11H5z"));
        ICONS.add(new IconInfo("ic_videogame_asset", R.drawable.ic_assessment_black_24dp, "M21 6H3c-1.1 0-2 .9-2 2v8c0 1.1.9 2 2 2h18c1.1 0 2-.9 2-2V8c0-1.1-.9-2-2-2zm-10 7H8v3H6v-3H3v-2h3V8h2v3h3v2zm4.5 2c-.83 0-1.5-.67-1.5-1.5s.67-1.5 1.5-1.5 1.5.67 1.5 1.5-.67 1.5-1.5 1.5zm4-3c-.83 0-1.5-.67-1.5-1.5S18.67 9 19.5 9s1.5.67 1.5 1.5-.67 1.5-1.5 1.5z"));
        ICONS.add(new IconInfo("ic_security", R.drawable.ic_account_circle, "M12 1L3 5v6c0 5.55 3.84 10.74 8.8 12 4.96-1.26 8.8-6.45 8.8-12V5l-8.6-4z"));
        ICONS.add(new IconInfo("ic_restaurant", R.drawable.ic_account_circle, "M11 9H9V2H7v7H5V2H3v7c0 2.12 1.66 3.84 3.75 3.97V22h2.5v-9.03C11.34 12.84 13 11.12 13 9V2h-2v7z M16 6v8h2.5v8h2V2c-2.81 0-5 2.19-5 4z"));
        ICONS.add(new IconInfo("ic_shopping_bag", R.drawable.ic_account_circle, "M20 6h-4V4c0-1.11-.89-2-2-2h-4c-1.11 0-2 .89-2 2v2H4c-1.11 0-1.99.89-1.99 2L2 19c0 1.11.89 2 2 2h16c1.11 0 2-.89 2-2V8c0-1.11-.89-2-2-2zm-8-2h4v2h-4V4zm8 15H4V8h16v11z"));
        ICONS.add(new IconInfo("ic_work", R.drawable.ic_salary, "M20 6h-4V4c0-1.11-.89-2-2-2h-4c-1.11 0-2 .89-2 2v2H4c-1.11 0-1.99.89-1.99 2L2 19c0 1.11.89 2 2 2h16c1.11 0 2-.89 2-2V8c0-1.11-.89-2-2-2zm-8-2h4v2h-4V4zm8 15H4V8h16v11z"));
        ICONS.add(new IconInfo("ic_school", R.drawable.ic_account_circle, "M5 13.18v4L12 21l7-3.82v-4L12 17l-7-3.82zM12 3L1 9l11 6 9-4.91V17h2V9L12 3z"));
        ICONS.add(new IconInfo("ic_fitness_center", R.drawable.ic_account_circle, "M20.57 14.86L22 13.43 20.57 12 17 15.57 8.43 7 12 3.43 10.57 2 9.14 3.43 7.71 2 5.57 4.14 4.14 2.71 2.71 4.14 4.14 5.57 2 7.71 3.43 9.14 2 10.57 3.43 12 7 8.43 15.57 17 12 20.57 13.43 22 14.86 20.57 16.29 22 18.43 19.86 19.86 21.29 21.29 19.86 19.86 18.43 22 16.29 20.57 14.86z"));
        ICONS.add(new IconInfo("ic_pets", R.drawable.ic_account_circle, "M4.5 9.5c0 1.38 1.12 2.5 2.5 2.5s2.5-1.12 2.5-2.5S8.38 7 7 7s-2.5 1.12-2.5 2.5zm15 0c0 1.38 1.12 2.5 2.5 2.5s2.5-1.12 2.5-2.5S20.88 7 19.5 7s-2.5 1.12-2.5 2.5zm-5 4c0 1.38 1.12 2.5 2.5 2.5s2.5-1.12 2.5-2.5S15.88 11 14.5 11s-2.5 1.12-2.5 2.5zm-5 0c0 1.38 1.12 2.5 2.5 2.5s2.5-1.12 2.5-2.5S10.88 11 9.5 11s-2.5 1.12-2.5 2.5zM12 22c4.42 0 8-3.58 8-8 0-4.42-3.58-8-8-8s-8 3.58-8 8c0 4.42 3.58 8 8 8z"));
        ICONS.add(new IconInfo("ic_local_hospital", R.drawable.ic_account_circle, "M19 3H5c-1.1 0-1.99.9-1.99 2L3 19c0 1.1.9 2 2 2h14c1.1 0 2-.9 2-2V5c0-1.1-.9-2-2-2zm-1 11h-4v4h-4v-4H6v-4h4V6h4v4h4v4z"));
        ICONS.add(new IconInfo("ic_local_gas_station", R.drawable.ic_account_circle, "M19.77 7.23l.01-.01-3.72-3.72L15 4.56l2.11 2.11c-.94.36-1.61 1.26-1.61 2.33 0 1.38 1.12 2.5 2.5 2.5.36 0 .69-.08 1-.21v7.21c0 .55-.45 1-1 1s-1-.45-1-1V14c0-1.1-.9-2-2-2h-1V5c0-1.1-.9-2-2-2H4c-1.1 0-2 .9-2 2v16h10v-7.5h1.5v7.5c0 1.38 1.12 2.5 2.5 2.5s2.5-1.12 2.5-2.5V9c0-.69-.28-1.32-.73-1.77zM10 10H5V6h5v4z"));
        ICONS.add(new IconInfo("ic_flight", R.drawable.ic_account_circle, "M10.18 9L5 7.14V4.09c0-.49.4-.89.89-.89s.89.4.89.89V6.1l4.4 1.57V3.5c0-.83.67-1.5 1.5-1.5s1.5.67 1.5 1.5v4.17l4.4-1.57V4.09c0-.49.4-.89.89-.89s.89.4.89.89v3.05L13.82 9H21v2h-7.18l6.36 2.27v3.05c0 .49-.4.89-.89.89s-.89-.4-.89-.89V13.9l-4.4-1.57v4.17c0 .83-.67 1.5-1.5 1.5s-1.5-.67-1.5-1.5v-4.17l-4.4 1.57v2.27c0 .49-.4.89-.89.89s-.89-.4-.89-.89v-3.05L10.18 11H3V9h7.18z"));
        ICONS.add(new IconInfo("ic_gift", R.drawable.ic_account_circle, "M20 6h-2.18c.11-.31.18-.65.18-1 0-1.66-1.34-3-3-3-1.05 0-1.96.54-2.5 1.35l-.5.65-.5-.65C10.96 2.54 10.05 2 9 2 7.34 2 6 3.34 6 5c0 .35.07.69.18 1H4c-1.11 0-1.99.89-1.99 2L2 19c0 1.11.89 2 2 2h16c1.11 0 2-.89 2-2V8c0-1.11-.89-2-2-2zm-5-2c.55 0 1 .45 1 1s-.45 1-1 1-1-.45-1-1 .45-1 1-1zM9 4c.55 0 1 .45 1 1s-.45 1-1 1-1-.45-1-1 .45-1 1-1zm11 15H4v-2h16v2zm0-5H4V8h16v6z"));
    }

    public static List<IconInfo> getAllIcons() {
        return ICONS;
    }

    public static List<AccountIcon> getAllIconsAsEntities() {
        List<AccountIcon> entities = new ArrayList<>();
        for (IconInfo info : ICONS) {
            entities.add(info.toEntity());
        }
        return entities;
    }

    public static IconInfo getIconByName(String name) {
        for (IconInfo info : ICONS) {
            if (info.name.equals(name)) return info;
        }
        return ICONS.get(0); // Default
    }
}
