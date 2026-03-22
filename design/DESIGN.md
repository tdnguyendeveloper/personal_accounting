# Design System Specification: The Architectural Ledger

## 1. Overview & Creative North Star
**Creative North Star: "The Editorial Auditor"**
This design system rejects the cluttered, spreadsheet-driven aesthetics of traditional fintech. Instead, it adopts the persona of a high-end financial journal. It balances the precision of accounting with the breathability of editorial design. 

We break the "template" look through **intentional white space** and **asymmetric information density**. Rather than a rigid grid of equal-sized boxes, the UI prioritizes data through massive typographic scale shifts and layered tonal depth. The goal is to make wealth management feel like a calm, curated experience rather than a stressful calculation.

---

## 2. Color & Tonal Strategy
The palette is rooted in a deep, authoritative Emerald, supported by functional ambers and slates that provide immediate semantic meaning without visual "noise."

### The "No-Line" Rule
**Strict Mandate:** Prohibit 1px solid borders for sectioning or containment. 
Boundaries must be defined solely through background color shifts. Use `surface-container-low` sections sitting on a `surface` background to define regions. This creates a "molded" look rather than a "boxed" look.

### Surface Hierarchy & Nesting
Treat the UI as a series of physical layers—stacked sheets of heavy vellum.
*   **Base:** `surface` (#f7f9fb)
*   **Secondary Regions:** `surface-container-low` (#f2f4f6)
*   **Primary Cards:** `surface-container-lowest` (#ffffff)
*   **Elevated Overlays:** `surface-container-high` (#e6e8ea)

### The Glass & Signature Texture
*   **Glassmorphism:** For floating modals or the bottom navigation bar, use `surface-container-lowest` at 80% opacity with a `20px` backdrop-blur. 
*   **Signature Gradients:** For primary CTAs and Net Worth summaries, transition from `primary` (#006b47) to `primary_container` (#00875a) at a 135-degree angle to provide a "jewel-toned" depth.

---

## 3. Typography: The Editorial Scale
We pair the geometric confidence of **Manrope** with the high-legibility utilitarianism of **Inter**.

*   **Display (Manrope):** Used for primary balances and "Net Worth" figures. The scale is aggressive (`display-lg`: 3.5rem) to evoke the feeling of a masthead.
*   **Headings (Manrope):** Used for section titles. Use `headline-sm` (1.5rem) for "Assets" or "Liabilities" headers to provide an authoritative anchor.
*   **Body (Inter):** All functional data, descriptions, and ledger entries. 
*   **Labels (Inter):** Used for micro-data (dates, timestamps). Always uppercase with `0.05rem` letter spacing to maintain an "archival" feel.

---

## 4. Elevation & Depth: Tonal Layering
Traditional shadows are a last resort. Depth is achieved through the **Layering Principle**.

*   **Tonal Stack:** Place a `surface-container-lowest` card on a `surface-container-low` background. The difference in hex value provides a soft, natural lift.
*   **Ambient Shadows:** If a floating element (like the 'Add' FAB) requires a shadow, use: `box-shadow: 0 12px 32px rgba(25, 28, 30, 0.06);`. The shadow color is a tint of `on-surface`, never pure black.
*   **The Ghost Border:** For high-density data tables where separation is critical, use `outline-variant` (#bdcac0) at **15% opacity**. It should be felt, not seen.

---

## 5. Component Guidelines

### Clean Cards (The "DEFAULT" Roundness)
*   **Styling:** No borders. Use `surface-container-lowest`. 
*   **Rounding:** Apply `DEFAULT` (0.5rem / 8px) to all container corners.
*   **Accounting Logic:** Assets cards should feature a subtle 4px left-accent bar in `Golden Amber` (#D97706). Liabilities use `Slate Blue` (#334155).

### The Floating Command Bar (Bottom Nav)
*   **Structure:** A glassmorphic bar (80% opacity) with a central circular 'Add' button.
*   **The 'Add' Button:** A perfect circle using `primary`. It should break the top boundary of the nav bar slightly (asymmetric overlap) to create visual interest.

### Input Fields & Lists
*   **Fields:** No "box" inputs. Use a bottom-weighted `surface-container-low` fill with a `2px` focus indicator in `primary`.
*   **Lists:** Forbid divider lines. Use `8` (2rem) vertical spacing between ledger items. Use background color shifts on hover/active states to indicate selection.

### Functional Accounting Components
*   **The Equation Bar:** A horizontal visualization component at the top of the dashboard.
    *   `Assets` (Amber) - `Liabilities` (Slate) = `Net Worth` (Emerald).
    *   Visually represent this as a continuous bar where the widths are proportional to the values.

---

## 6. Do’s and Don'ts

### Do
*   **Do** use extreme typographic contrast (e.g., a huge Display balance next to a tiny Label date).
*   **Do** embrace asymmetry. Align your "Net Worth" to the left and your "Total Assets" to the far right to create a sophisticated editorial layout.
*   **Do** use `tertiary` (#ba5855) sparingly for "Expenses" and "Alerts"—it should feel like a red pen correction on a professional ledger.

### Don’t
*   **Don't** use 100% opaque black for text. Always use `on-surface` (#191c1e) for a softer, premium feel.
*   **Don't** use card shadows on a white background. Use `surface-container-low` as the background to let the white cards pop via tone.
*   **Don't** use standard iconography. Use thin-stroke (1.5pt) custom icons to match the weight of Inter Body text.

---

## 7. Spacing & Rhythm
Rhythm is dictated by the **8pt grid**, but should be applied loosely to allow for "Editorial Breathing Room."
*   **Page Margins:** Always use `6` (1.5rem) or `8` (2rem) for outer gutters. 
*   **Internal Card Padding:** Use `5` (1.25rem) to ensure data doesn't feel cramped against the `0.5rem` rounded corners.```