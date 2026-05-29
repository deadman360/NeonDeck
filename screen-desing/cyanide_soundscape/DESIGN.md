---
name: Cyanide Soundscape
colors:
  surface: '#190c2d'
  surface-dim: '#190c2d'
  surface-bright: '#403355'
  surface-container-lowest: '#140727'
  surface-container-low: '#211536'
  surface-container: '#26193a'
  surface-container-high: '#302445'
  surface-container-highest: '#3c2e50'
  on-surface: '#ecdcff'
  on-surface-variant: '#b9cac9'
  inverse-surface: '#ecdcff'
  inverse-on-surface: '#372a4c'
  outline: '#839493'
  outline-variant: '#3a4a49'
  surface-tint: '#00dddd'
  primary: '#ffffff'
  on-primary: '#003737'
  primary-container: '#00fbfb'
  on-primary-container: '#007070'
  inverse-primary: '#006a6a'
  secondary: '#d0bcff'
  on-secondary: '#36265e'
  secondary-container: '#503f79'
  on-secondary-container: '#c2aef0'
  tertiary: '#ffffff'
  on-tertiary: '#36216d'
  tertiary-container: '#e8ddff'
  on-tertiary-container: '#6b58a5'
  error: '#ffb4ab'
  on-error: '#690005'
  error-container: '#93000a'
  on-error-container: '#ffdad6'
  primary-fixed: '#00fbfb'
  primary-fixed-dim: '#00dddd'
  on-primary-fixed: '#002020'
  on-primary-fixed-variant: '#004f4f'
  secondary-fixed: '#e9ddff'
  secondary-fixed-dim: '#d0bcff'
  on-secondary-fixed: '#210f48'
  on-secondary-fixed-variant: '#4d3d76'
  tertiary-fixed: '#e8ddff'
  tertiary-fixed-dim: '#cebdff'
  on-tertiary-fixed: '#200558'
  on-tertiary-fixed-variant: '#4d3a85'
  background: '#190c2d'
  on-background: '#ecdcff'
  surface-variant: '#3c2e50'
typography:
  headline-lg:
    fontFamily: Inter
    fontSize: 28px
    fontWeight: '700'
    lineHeight: 34px
    letterSpacing: -0.02em
  headline-md:
    fontFamily: Inter
    fontSize: 20px
    fontWeight: '600'
    lineHeight: 26px
    letterSpacing: -0.01em
  body-lg:
    fontFamily: Inter
    fontSize: 16px
    fontWeight: '400'
    lineHeight: 24px
  body-sm:
    fontFamily: Inter
    fontSize: 14px
    fontWeight: '400'
    lineHeight: 20px
  label-caps:
    fontFamily: Inter
    fontSize: 12px
    fontWeight: '700'
    lineHeight: 16px
    letterSpacing: 0.05em
  pad-label:
    fontFamily: Inter
    fontSize: 13px
    fontWeight: '600'
    lineHeight: 16px
    letterSpacing: 0.01em
rounded:
  sm: 0.125rem
  DEFAULT: 0.25rem
  md: 0.375rem
  lg: 0.5rem
  xl: 0.75rem
  full: 9999px
spacing:
  container-padding: 1.25rem
  grid-gutter: 0.75rem
  stack-sm: 0.5rem
  stack-md: 1rem
  stack-lg: 2rem
---

## Brand & Style

This design system is built on a "Neon-Noir Minimalism" aesthetic. It targets creators, streamers, and enthusiasts who require a high-performance, distraction-free interface that feels technologically advanced yet effortless to navigate. 

The emotional response is one of **focused energy**. By stripping away heavy gradients and skueomorphic shadows in favor of flat surfaces and precision-engineered light, the UI recedes to allow the user's content (the sounds) to take center stage. The style leverages high-contrast visuals where light is treated as a functional signal rather than just decoration.

**Key Principles:**
- **Luminance as Hierarchy:** Use the vibrant cyan strictly for interactive states and essential feedback.
- **Atmospheric Depth:** Depth is created through tonal shifts in purple rather than traditional drop shadows.
- **Technical Precision:** Every element is aligned to a rigid grid, evoking the feel of a professional studio deck.

## Colors

The palette is anchored by the core background color, **#0D0221**, a "void purple" that provides the maximum possible contrast for the accent colors. 

- **Primary (Electric Cyan):** Used for active states, primary buttons, and thin borders. It represents "active sound" or "engaged state."
- **Surface Levels:** Use `#190540` for secondary containers (like the soundboard grid background) and `#240B5B` for interactive elements in their resting state (like inactive sound pads).
- **Functional Accents:** White is reserved for primary labels to ensure AAA accessibility. Secondary text uses a desaturated purple-grey to maintain visual hierarchy.

## Typography

**Inter** is the sole typeface for the design system to ensure a systematic, utilitarian appearance. 

- **Headlines:** Use Bold weights with slight negative letter-spacing to feel "tight" and modern.
- **Labels:** Small, uppercase labels are used for category headers or technical metadata (e.g., "BPM", "DURATION").
- **Sound Pads:** Typography within soundboard buttons should be centered, utilizing the `pad-label` token for maximum legibility at small sizes during rapid interaction.

## Layout & Spacing

The layout follows a **fluid-to-fixed grid** model optimized for thumb-reachability on mobile devices.

- **The Soundboard Grid:** A standard 3 or 4-column grid depending on screen width. Gutters are kept tight (12px) to maximize the "hit area" of the sound pads.
- **Margins:** A consistent 20px (1.25rem) safe area is maintained on the left and right edges of the screen.
- **Vertical Rhythm:** Elements are stacked using an 8px base unit. Section headers should be separated from their respective grids by 16px.

## Elevation & Depth

This design system avoids traditional drop shadows. Depth is communicated through **luminance and borders**.

1.  **Base Layer:** The deepest purple (#0D0221) acts as the canvas.
2.  **Interactive Layer:** Inactive sound pads or cards use a slightly lighter purple fill (#190540).
3.  **The Glow (Active State):** When an element is active or pressed, it receives a **1px solid Cyan border** and a subtle **inner glow** (a 4px-8px blur of cyan with 30% opacity). This mimics the look of a backlit physical button.
4.  **Overlays:** Modals or menus use a solid background of `#190540` with a 1px border of `#240B5B` to separate them from the background without using blur.

## Shapes

The shape language is "Soft-Technical." Elements are not sharp (which feels aggressive) nor fully rounded (which feels too playful). 

- **Sound Pads:** Use `rounded-sm` (4px) to maintain a crisp, grid-like feel while remaining comfortable for the eye.
- **Action Buttons:** Primary floating action buttons (FABs) use `rounded-lg` (8px) to distinguish them from the sound pads.
- **Input Fields:** Use 4px corner radii to match the pads, maintaining a cohesive language of rectangular precision.

## Components

### Sound Pads
The core component. Rectangular tiles with a `secondary_color_hex` fill. On tap, the border flashes `primary_color_hex` (Cyan). When a sound is looping, the 1px Cyan border remains static. Labels are centered at the bottom of the pad or dead-center if no icon is present.

### Control Sliders
Used for volume or pitch. The track is `secondary_color_hex`, and the progress fill is `primary_color_hex`. The handle (thumb) is a white 16px circle to provide a high-contrast touch point.

### Category Chips
Small, pill-shaped outlines used to filter sounds. Resting state: `text_secondary` outline. Selected state: Solid `primary_color_hex` fill with `#0D0221` text.

### Input Fields
Minimalist style. No background fill—only a bottom border of `tertiary_color_hex`. When focused, the border transitions to `primary_color_hex` with a small Cyan icon.

### Neon Icons
Linear icons with a 1.5pt stroke weight. When active, icons should use the primary cyan color and may feature a very faint "bloom" effect (a 2px outer glow) to simulate a light-emitting diode.