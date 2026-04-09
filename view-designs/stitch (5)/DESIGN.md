# Design System Specification: Editorial Serenity

## 1. Overview & Creative North Star: "The Organic Atelier"
This design system moves away from the bubbly, "app-like" aesthetic of the past toward a sophisticated, editorial-inspired experience. Our Creative North Star is **The Organic Atelier**. 

We are moving from a "Pill/Round" aesthetic to a more architectural **Structured Softness**. By transitioning from `ROUND_FULL` to `ROUND_LG` (16px), we introduce intentionality and strength. The layout should feel like a high-end wellness journal: spacious, breathable, and quietly confident. We reject the "standard" digital grid in favor of layered surfaces, using light font weights and a sophisticated sage-and-coral palette to guide the user through a journey rather than a series of tasks.

## 2. Color & Surface Architecture
The palette is rooted in nature, using Sage (`#84A98C`) as a grounding force and warm Coral (`#8F4C35`) as a focused, emotive accent.

### The "No-Line" Rule
**Borders are prohibited for sectioning.** To define boundaries, designers must use background color shifts. A section should be distinguished by moving from `surface` (#FAF9F5) to `surface-container-low` (#F4F4F0). This creates a "quiet" UI that reduces cognitive load.

### Surface Hierarchy & Nesting
Treat the UI as a series of physical layers—like fine weighted paper stacked upon a stone plinth.
- **Base Layer:** `surface` (#FAF9F5)
- **Content Blocks:** `surface-container` (#EEEEEA)
- **Elevated Cards:** `surface-container-highest` (#E2E3DF)

### The "Glass & Gradient" Rule
To add soul to the UI, main CTAs and Hero sections should utilize subtle linear gradients rather than flat fills. Transition from `primary` (#43664D) to `primary-container` (#84A98C) at a 135-degree angle. For floating navigation or overlays, use **Glassmorphism**: 
- **Fill:** `surface` at 70% opacity.
- **Effect:** Backdrop blur (20px to 40px).

## 3. Typography: The Lightness of Form
We are stripping away the "bold" weight to achieve a premium, airy feel. All headings now utilize **Manrope** in **Light (300)** or **Regular (400)** weights.

| Level | Token | Font | Size | Weight | Letter Spacing |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **Display** | `display-lg` | Manrope | 3.5rem | 300 | -0.02em |
| **Headline** | `headline-lg`| Manrope | 2.0rem | 300 | -0.01em |
| **Title** | `title-lg` | Manrope | 1.375rem| 400 | 0 |
| **Body** | `body-lg` | Manrope | 1.0rem | 400 | 0.01em |
| **Label** | `label-md` | Manrope | 0.75rem | 500 | 0.05em (Caps) |

*Director's Note: Use `display-lg` sparingly for high-impact editorial moments. Ensure all UI labels use `label-md` in medium weight to maintain legibility against the lighter headings.*

## 4. Elevation & Depth: Tonal Layering
Traditional drop shadows are too "digital." We utilize **Ambient Light Physics**.

*   **Layering Principle:** Achieve depth by "stacking." Place a `surface-container-lowest` (#FFFFFF) card on a `surface-container` (#EEEEEA) background. The 4% difference in luminosity creates a natural lift.
*   **Ambient Shadows:** If an element must float (e.g., a modal), use a shadow color tinted with the brand: `rgba(67, 102, 77, 0.08)` (a Sage-tinted shadow) with a 40px blur and 0px offset.
*   **The Ghost Border:** If a divider is required for accessibility, use the `outline-variant` token at **15% opacity**. Never use a 100% opaque border.

## 5. Components: The Refined Primitive

### Buttons & SOS Integration
All buttons must now adhere to the `ROUND_LG` (1rem / 16px) standard. The "Pill" shape is retired.
*   **Primary (e.g., "Get Started"):** `primary` fill, `on-primary` text. Weight: Regular. Corner Radius: `1rem`.
*   **SOS Button:** This is no longer a floating pill. It is a **Rounded Rectangle** (`ROUND_LG`). To ensure it feels integrated but urgent, use the `tertiary` (#8F4C35) coral tone with a subtle inner glow rather than a heavy shadow.
*   **Tertiary Buttons:** No background or border. Use `primary` text weight 500 with an icon.

### Cards & Lists
*   **Cards:** Use `surface-container-low` with a corner radius of `1.5rem` (`xl`). 
*   **No-Divider Rule:** Forbid the use of 1px lines between list items. Use 16px of vertical whitespace or alternating tonal shifts (e.g., `surface` to `surface-container-lowest`).

### Input Fields
*   **Style:** Minimalist. No bottom line. Use a `surface-container-highest` background with `ROUND_LG` corners.
*   **Focus State:** A 2px "Ghost Border" using the `primary` color at 40% opacity.

## 6. Do's and Don'ts

### Do
*   **DO** use asymmetric layouts. Align a headline to the left but offset the body text to the center-right to create editorial tension.
*   **DO** use "White Space" as a functional element. Treat empty space as a luxury.
*   **DO** use the `tertiary_container` (#DD8C71) for subtle highlights in wellness-tracking UI.

### Don't
*   **DON'T** use `ROUND_FULL` (Pills). It contradicts the new architectural direction.
*   **DON'T** use Bold (700+) weights. If you need emphasis, use color (`primary`) or size, not weight.
*   **DON'T** use pure black (#000000). Always use `on-surface` (#1A1C1A) for text to maintain the soft, organic feel.
*   **DON'T** use 1px dividers. If you feel you need one, try adding 24px of padding instead.