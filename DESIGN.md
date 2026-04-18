# Design System Documentation

## 1. Overview & Creative North Star: "The Mindful Architect"
This design system is engineered to transform task management from a chaotic chore into a curated experience. Moving away from the "utility-first" aesthetic of traditional SaaS, we embrace **The Mindful Architect**—a creative north star that prioritizes breathing room, tectonic layering, and editorial authority. 

We break the "template" look by eschewing rigid grids in favor of intentional asymmetry and "The No-Line Rule." By utilizing sophisticated tonal shifts and over-sized typography scales, we create a workspace that feels like a premium physical atelier rather than a digital spreadsheet.

## 2. Color Strategy & Tonal Layering
The palette is rooted in Earth-tonal sophistication, designed to lower the user's cognitive load while highlighting critical actions with precision.

### The Palette
*   **Primary (Deep Mineral Teal - #1A5B69):** Used for authoritative moments—active navigation, primary progress indicators, and high-level focus states.
*   **Secondary (Burnished Amber - #DA983E):** Our "Action Catalyst." Reserved strictly for the "Add" functions and high-priority triggers. It provides a warm, organic contrast to the cool teal.
*   **Surface Foundation:** The background is a Polished Off-White (`surface`: #F8FAFB). Cards utilize a bespoke Pale Green Tea (`surface-variant`: #ECF1ED) to create a soft, natural distinction.

### The "No-Line" Rule
Standard 1px borders are strictly prohibited for sectioning. Boundaries must be defined through:
1.  **Background Shifts:** Transitioning from `surface` to `surface-container-low`.
2.  **Tonal Nesting:** A `surface-container-lowest` card sitting atop a `surface-container` section.
3.  **Negative Space:** Using the spacing scale to imply grouping without physical barriers.

### Glassmorphism & Signature Textures
To achieve a "High-End" feel, floating elements (modals, dropdowns) should utilize a **Glassmorphism** effect:
*   **Background:** `surface-container` at 80% opacity.
*   **Effect:** 20px backdrop-blur.
*   **CTA Soul:** Primary buttons should not be flat; use a subtle linear gradient from `primary` (#00434f) to `primary-container` (#1a5b69) at a 135-degree angle to add three-dimensional depth.

## 3. Typography: The Editorial Voice
We utilize a dual-typeface system to balance character with readability.

*   **Headers (Manrope):** Chosen for its geometric modernism and wide apertures. High-contrast sizing (e.g., `display-lg` at 3.5rem) should be used to create clear entry points in the layout, evoking the feel of a premium magazine.
*   **Body (Inter):** A hyper-legible sans-serif for functional data. 
*   **Hierarchy as Identity:** 
    *   **Headlines:** Graphite Grey (#333333) for maximum authority.
    *   **Body:** Slate Grey (#666666) to soften the reading experience and reduce eye strain during long-form task reviews.

## 4. Elevation & Depth: Tonal Stacking
Rather than using shadows to create "lift," we use **Tonal Layering**.

### The Layering Principle
Think of the UI as stacked sheets of fine paper.
*   **Base Layer:** `surface` (#F8FAFB).
*   **Mid-Level (Sections):** `surface-container-low` (#F2F4F5).
*   **Top-Level (Interactive Cards):** Pale Green Tea (#ECF1ED).

### Ambient Shadows
When an element must float (e.g., a dragging task card), use **Ambient Shadows**:
*   **Blur:** 40px - 60px.
*   **Spread:** -5px.
*   **Color:** Use the `on-surface` color at 5% opacity. Never use pure black or dark grey; the shadow must feel like a soft glow of light blocked by the card.

### The Ghost Border
If accessibility requires a container edge, use a **Ghost Border**: The `outline-variant` token set to 15% opacity. It should be felt, not seen.

## 5. Components

### Buttons & Interaction
*   **Primary (Add/Global Action):** Burnished Amber (#DA983E), pill-shaped (`rounded-full`), with a soft shadow.
*   **Secondary (Contextual Action):** Deep Mineral Teal (#1A5B69), ghost-style with a semi-transparent fill.
*   **Pill Chips:** All chips must use `rounded-full`. 
    *   *Work:* De-saturated Teal.
    *   *Shopping:* Sage Green.
    *   *Invoices:* Ochre.
    *   *Interaction:* On hover, chips should shift 2px upward with a subtle ambient shadow.

### Cards & Lists
*   **Forbid Dividers:** Do not use lines to separate list items. Use 12px or 16px of vertical white space.
*   **Card Styling:** Use `rounded-lg` (2rem) for a friendly, ultra-soft corner radius. The background must be the Pale Green Tea (#ECF1ED).

### Input Fields
*   **Surface:** `surface-container-lowest` (Pure White).
*   **Interaction:** On focus, the field should not gain a heavy border. Instead, use a subtle 2px glow of the `primary-fixed` teal and a slight scale increase (1.01%).

### Unique Component: The Focus Nest
A dedicated container for the "current task" using Glassmorphism. It sits "above" the grid with a `surface-bright` tint and a 40px backdrop-blur to isolate the user's primary focus from the background noise.

## 6. Do’s and Don'ts

### Do:
*   **Embrace Asymmetry:** Align headers to the left while keeping action buttons slightly offset to create a "custom-built" feel.
*   **Use High-Contrast Scales:** Make your `display-lg` headers significantly larger than your body text to establish a clear visual narrative.
*   **Prioritize Breathing Room:** If in doubt, double the padding. Premium design is defined by what you leave out.

### Don’t:
*   **Don't Use Pure Black:** Use Graphite Grey or the `on-surface` token for text to maintain the "calming" brand personality.
*   **Don't Use 1px Dividers:** They clutter the interface and feel "default." Trust the color shifts to define space.
*   **Don't Use Sharp Corners:** The minimum radius is `sm` (0.5rem); however, `lg` (2rem) is the preferred standard for this system to maintain the "Soft Minimalism" vibe.