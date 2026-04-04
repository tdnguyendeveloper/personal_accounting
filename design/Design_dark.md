# Design System Specification: Obsidian Editorial



## 1. Overview & Creative North Star: "The Digital Vault"

This design system is not a mere collection of components; it is an architectural philosophy. Our North Star is **"The Digital Vault"**—a high-end, editorial experience that conveys absolute security through weight, depth, and intentionality.



We move beyond the "flat web" by rejecting generic borders and standard grids. Instead, we utilize **Asymmetric Layering** and **Tonal Depth**. By using the `ROUND_EIGHT` standard (0.5rem base) across all components, we introduce a subtle softness that contrasts against the "sharp" obsidian palette, creating a user interface that feels like bespoke leather-bound ledger software rather than a common utility.



---



## 2. Color Mastery & The Obsidian Palette

The palette is rooted in `#0b1326` (Surface), providing a deep, ink-like foundation. We use Emerald, Amber, and Slate not as "pops of color," but as structural beacons.



### The "No-Line" Rule

**Prohibit 1px solid borders for sectioning.** Physical boundaries are a vestige of legacy UI. In this system, sections are defined solely through background color shifts:

* Use `surface_container_low` for secondary background areas.

* Use `surface_container_highest` for elevated interactive elements.

* Separation is achieved via the `surface` tokens—never a line.



### Surface Hierarchy & Nesting

Treat the UI as a series of physical layers.

* **Base:** `surface` (#0b1326)

* **Sub-Section:** `surface_container_low` (#131b2e)

* **Content Card:** `surface_container` (#171f33)

* **Floating/Active:** `surface_container_high` (#222a3d)



### The "Glass & Gradient" Rule

To elevate CTAs, use subtle linear gradients. For the Emerald Green (Primary), transition from `primary` (#71dba6) to `primary_container` (#00875a) at a 135-degree angle. This adds "soul" and prevents the UI from looking static. For floating overlays, apply a `backdrop-blur` of 12px-20px using a semi-transparent `surface_variant`.



---



## 3. Typography: Editorial Authority

We pair the geometric precision of **Manrope** for headers with the high-readability of **Inter** for data.



* **Display (Manrope):** Use `display-lg` (3.5rem) for hero moments. The tight letter-spacing and massive scale create an authoritative, editorial feel.

* **Headlines (Manrope):** `headline-md` (1.75rem) should be used for section starts to anchor the user’s eye.

* **Body (Inter):** All financial data and body text use `body-md` (0.875rem). This smaller, crisp size maintains the "Ledger" aesthetic.

* **Labels (Inter):** Use `label-md` (0.75rem) in `on_surface_variant` (#bdcac0) for metadata to ensure it recedes behind primary data.



---



## 4. Elevation & Depth: Tonal Layering

Traditional drop shadows are forbidden unless an object is truly "floating" (e.g., a Modal or Tooltip).



* **The Layering Principle:** Stacking is our primary tool. Place a `surface_container_highest` element inside a `surface_container_low` parent. This creates a natural "lift" based on color luminosity rather than artificial shadows.

* **Ambient Shadows:** For floating elements, use a diffuse shadow: `box-shadow: 0 20px 40px rgba(0, 0, 0, 0.4)`. The shadow must feel like ambient occlusion, not a "glow."

* **The "Ghost Border" Fallback:** If a container sits on an identical color and requires definition, use the `outline_variant` (#3e4142) at **15% opacity**. It should be felt, not seen.



---



## 5. Components: The Signature Suite



### Buttons: The Tactile Command

* **Primary:** Background gradient (`primary` to `primary_container`). Border-radius: `DEFAULT` (0.5rem). Text: `on_primary_container`.

* **Secondary (Golden Amber):** Use `secondary_container` (#d97707) with `on_secondary_container` text. This is reserved for "Warning" or "High-Value" secondary actions.

* **Tertiary:** No background. Use `primary` text. Interaction state: `surface_container_high` background on hover.



### Cards & Lists: The Borderless Ledger

* **Cards:** Use `surface_container`. Never use dividers. Separate internal content groups using **Spacing 6** (1.5rem) or a subtle shift to `surface_container_low`.

* **Lists:** List items should have a hover state of `surface_container_high`. Use **Spacing 4** (1rem) for vertical padding to allow the data to "breathe."



### Input Fields: The Recessed Well

* Inputs should feel "carved" into the surface.

* **Background:** `surface_container_lowest`.

* **State:** On focus, transition the "Ghost Border" from 15% opacity to 100% `primary` (#71dba6).



### Progress & Status

* Use **Emerald Green** (`primary`) for success/growth.

* Use **Golden Amber** (`secondary`) for pending/caution.

* Use **Tertiary** (#ba5855) for critical errors or capital outflows.



---



## 6. Do’s and Don’ts



### Do

* **Do** use white space as a structural element. If you think you need a line, use 16px of extra padding instead.

* **Do** use `ROUND_EIGHT` (0.5rem) for every corner. Consistency is the key to a premium feel.

* **Do** lean into the "Obsidian" depth. High-contrast text on dark backgrounds requires generous line-height (1.5x or higher).



### Don’t

* **Don't** use 100% white (#FFFFFF) for text. Always use `on_surface` (#dae2fd) to reduce eye strain and maintain the dark-mode atmosphere.

* **Don't** use standard "Material" shadows. Our depth is achieved through color-tiering.

* **Don't** use sharp 90-degree corners. Even the smallest component must adhere to the 0.5rem rounding to maintain the system's "tactile leather" DNA.