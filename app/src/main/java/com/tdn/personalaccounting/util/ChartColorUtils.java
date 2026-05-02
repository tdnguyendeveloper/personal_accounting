package com.tdn.personalaccounting.util;

import androidx.core.graphics.ColorUtils;

public class ChartColorUtils {

    /**
     * Generates a monochromatic palette based on a single color.
     * Follows the "Editorial Auditor" design principle of tonal depth.
     *
     * @param baseColor  The base brand color (e.g., color_assets)
     * @param count      Number of distinct segments needed
     * @param isDarkMode Whether to optimize for dark mode (Obsidian Editorial)
     * @return Array of colors with varying luminosity and saturation
     */
    public static int[] generateMonochromaticPalette(int baseColor, int count, boolean isDarkMode) {
        if (count <= 0) return new int[0];
        int[] palette = new int[count];

        float[] hsl = new float[3];
        ColorUtils.colorToHSL(baseColor, hsl);

        float h = hsl[0];
        float s = hsl[1];

        // Lightness range should stay within breathable editorial boundaries.
        float minL = isDarkMode ? 0.25f : 0.35f;
        float maxL = isDarkMode ? 0.65f : 0.85f;

        if (count == 1) {
            palette[0] = baseColor;
            return palette;
        }

        for (int i = 0; i < count; i++) {
            float ratio = (float) i / (count - 1);
            float currentL = minL + (ratio * (maxL - minL));

            float currentS;
            if (isDarkMode) {
                currentS = Math.min(1.0f, s + (ratio * 0.1f));
            } else {
                currentS = Math.max(0.2f, s - (ratio * 0.15f));
            }

            palette[i] = ColorUtils.HSLToColor(new float[]{h, currentS, currentL});
        }

        return palette;
    }

    /**
     * Applies an alpha transparency to a color.
     */
    public static int getAlphaColor(int color, float alpha) {
        return ColorUtils.setAlphaComponent(color, Math.round(alpha * 255));
    }
}
