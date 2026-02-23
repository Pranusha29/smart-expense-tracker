package com.expensetracker.util;

import java.util.HashMap;
import java.util.Map;

/**
 * Maps category names to Bootstrap Icons. Used when a category has no icon set.
 */
public final class CategoryIconUtil {

    private static final Map<String, String> ICON_MAP = new HashMap<>();
    private static final String DEFAULT_ICON = "bi-tag";

    static {
        ICON_MAP.put("food", "bi-cup-hot");
        ICON_MAP.put("groceries", "bi-basket");
        ICON_MAP.put("transport", "bi-car-front");
        ICON_MAP.put("travel", "bi-airplane");
        ICON_MAP.put("utilities", "bi-lightning");
        ICON_MAP.put("electricity", "bi-lightning");
        ICON_MAP.put("water", "bi-droplet");
        ICON_MAP.put("internet", "bi-wifi");
        ICON_MAP.put("internet bill", "bi-wifi");
        ICON_MAP.put("mobile", "bi-phone");
        ICON_MAP.put("mobile charges", "bi-phone");
        ICON_MAP.put("rent", "bi-house");
        ICON_MAP.put("housing", "bi-house");
        ICON_MAP.put("entertainment", "bi-tv");
        ICON_MAP.put("shopping", "bi-cart");
        ICON_MAP.put("health", "bi-heart-pulse");
        ICON_MAP.put("medical", "bi-hospital");
        ICON_MAP.put("education", "bi-book");
        ICON_MAP.put("donation", "bi-heart");
        ICON_MAP.put("consumption", "bi-cart-check");
        ICON_MAP.put("construction", "bi-hammer");
        ICON_MAP.put("furniture", "bi-couch");
        ICON_MAP.put("advertisement", "bi-megaphone");
        ICON_MAP.put("plantation", "bi-flower2");
        ICON_MAP.put("bills", "bi-receipt");
        ICON_MAP.put("water bill", "bi-droplet");
        ICON_MAP.put("subscription", "bi-credit-card");
        ICON_MAP.put("insurance", "bi-shield-check");
        ICON_MAP.put("savings", "bi-bank");
        ICON_MAP.put("other", "bi-three-dots");
    }

    private CategoryIconUtil() {}

    public static String getIcon(String categoryName) {
        return getIcon(categoryName, null);
    }

    public static String getIcon(String categoryName, String categoryIcon) {
        if (categoryIcon != null && !categoryIcon.isBlank()) {
            return categoryIcon.startsWith("bi-") ? categoryIcon : "bi-" + categoryIcon;
        }
        if (categoryName == null || categoryName.isBlank()) {
            return DEFAULT_ICON;
        }
        return ICON_MAP.getOrDefault(categoryName.toLowerCase().trim(), DEFAULT_ICON);
    }
}
