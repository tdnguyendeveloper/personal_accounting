# Design System Document: The Sovereign Financial Experience

## 1. Overview & Creative North Star

### Creative North Star: "The Editorial Ledger"
This design system moves away from the cluttered, "gadget-heavy" feel of traditional fintech. Instead, it adopts the persona of a high-end financial journal. It is built on the principle of **The Editorial Ledger**: an experience that prioritizes legibility, spatial intent, and quiet authority. 

We break the "standard template" by utilizing intentional white space (negative space as a functional element), sophisticated tonal layering instead of harsh borders, and a high-contrast typographic scale. The goal is to make the user feel like they are viewing a curated report rather than managing a database. Sophistication is achieved through what we *omit*—removing unnecessary lines to let the data breathe.

---

## 2. Colors

The palette is anchored by a professional Emerald Green, supported by a sophisticated range of "warm" neutrals that prevent the UI from feeling sterile.

### Tonal Palette Roles
- **Primary (`#006b47`):** Use for high-intent actions and critical financial "growth" indicators.
- **Surface & Background (`#f9f9f8`):** A slightly off-white base that reduces eye strain and feels more premium than pure hex white.
- **Tertiary/Alert (`#9b403e`):** Reserved strictly for debt, overspending, or critical warnings.

### The "No-Line" Rule
Sectioning must **never** be defined by 1px solid borders. To separate a header from a list or a card from a background, use background color shifts.
*   *Example:* Place a `surface-container-low` section on top of a `surface` background. The change in tone is the boundary.

### Surface Hierarchy & Nesting
Treat the UI as physical layers of fine paper. 
- **Base Layer:** `surface`
- **Section Containers:** `surface-container-low`
- **Elevated Content/Cards:** `surface-container-lowest` (pure white `#ffffff`) to create a natural "pop" against the off-white background.

### The "Glass & Gradient" Rule
For floating elements (like the Bottom Navigation or FAB), use **Glassmorphism**. Apply a semi-transparent `surface` color with a 20px backdrop-blur. For primary CTAs, apply a subtle linear gradient from `primary` (`#006b47`) to `primary-container` (`#00875a`) at a 135-degree angle to provide "soul" and depth.

---

## 3. Typography

The system utilizes a dual-font strategy to balance authority with modern readability.

*   **Display & Headlines (Manrope):** A modern sans-serif with geometric foundations. Used for large balances and section titles to convey a "tech-forward" yet professional tone.
*   **Body & Labels (Inter):** The workhorse for data. Chosen for its exceptional legibility in small numeric strings and table layouts.

### Hierarchy Patterns
- **Display-LG (3.5rem):** Use for the "Net Worth" or primary account balance.
- **Headline-SM (1.5rem):** Use for card titles (e.g., "Current Assets").
- **Label-MD (0.75rem):** Use for secondary metadata like "vs. last month" or "account number."

---

## 4. Elevation & Depth

### The Layering Principle
Depth is achieved through **Tonal Layering**. Instead of applying shadows to every card, we stack surface tiers. A `surface-container-highest` element feels closer to the user than a `surface-container-low` element.

### Ambient Shadows
When an element must float (e.g., an active FAB or a modal), use "Ambient Shadows":
- **Blur:** 24px - 32px
- **Opacity:** 4% - 6%
- **Color:** Use a tinted shadow—mix `on-surface` (`#191c1c`) with a hint of the background color to avoid "dirty" grey shadows.

### The "Ghost Border" Fallback
If contrast is insufficient for accessibility, use a **Ghost Border**: `outline-variant` (`#bdcac0`) at **15% opacity**. It should be felt, not seen.

---

## 5. Components

### Buttons
- **Primary:** Gradient fill (`primary` to `primary-container`), `full` roundedness, white text.
- **Secondary:** `secondary-container` fill with `on-secondary-container` text. No border.
- **Tertiary:** Purely typographic, using `primary` text with an icon.

### Cards & Lists
Forbid the use of divider lines between list items. Instead, use a **12px (space-3)** vertical gap. If a list is dense, use a subtle alternating background shift (`surface` to `surface-container-low`) for every second item. 

### Input Fields
- **Resting:** `surface-container-highest` background, no border, `md` roundedness.
- **Focused:** 1px `primary` border with a 4px soft outer glow (using primary-fixed-dim at 20% opacity).

### Financial Chips
- **Positive Trend:** `primary-fixed` background with `on-primary-fixed-variant` text.
- **Negative Trend:** `tertiary-fixed` background with `on-tertiary-fixed-variant` text.

---

## 6. Do's and Don'ts

### Do
- **Do** use `display-lg` for single, high-impact numbers.
- **Do** use `full` roundedness (9999px) for status badges and primary action buttons to soften the financial data.
- **Do** leverage `surface-container-lowest` for the main content area to make the data feel "illuminated."
- **Do** ensure 4.5:1 contrast ratios on all financial labels, especially when using the Emerald Green.

### Don't
- **Don't** use 1px solid black or grey borders to separate content sections.
- **Don't** use "Drop Shadows" with high opacity or small blur radii; they feel "cheap" and dated.
- **Don't** use pure black `#000000` for text. Always use `on-surface` (`#191c1c`) to maintain a sophisticated, soft-ink feel.
- **Don't** crowd the edges. Use the `spacing-6` (1.5rem) as the minimum padding for any major container.