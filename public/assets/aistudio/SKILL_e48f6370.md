---
name: responsive-design
description: Design, implement, and verify responsive interfaces across mobile, tablet, laptop, and wide desktop. Use whenever a screen or component must adapt to different viewports.
---

# Responsive Design

## Mission
Create a layout that adapts to available space while preserving task priority, readability, and interaction quality. Responsive design is not simply scaling everything down.

## Start mobile-aware
- Identify the smallest realistic viewport and the primary mobile task.
- Decide which content is essential, secondary, collapsible, or hidden at each breakpoint.
- Prefer content-driven breakpoints over device-brand assumptions.
- Use the project's existing breakpoint system unless it is demonstrably inadequate.

## Layout adaptation
- Reflow multi-column content when columns become too narrow.
- Convert desktop sidebars into a drawer, compact navigation, or bottom navigation only when appropriate to the product.
- Keep important actions reachable without covering content.
- Use horizontal scrolling only for genuinely horizontal data (e.g. a wide table), and provide a usable alternative where possible.
- Avoid fixed widths that cause overflow.
- Use min/max constraints and fluid sizing where they improve adaptation.

## Typography and spacing
- Use fluid type carefully; preserve readable minimum sizes.
- Adjust spacing proportionally without making mobile layouts cramped.
- Prevent headings, labels, and buttons from wrapping awkwardly.
- Keep body text readable and line lengths comfortable.
- Ensure controls have adequate touch targets (aim for 44px).

## Mobile-specific checks
- Test safe-area insets where edge-to-edge layouts are used.
- Avoid hover-only interactions.
- Ensure dialogs fit within the viewport and can scroll internally.
- Keep forms usable with the on-screen keyboard.
- Avoid fixed-height sections that clip content.
- Check portrait and landscape where relevant.

## Verification
Test at minimum:
- Narrow mobile: 320–360px.
- Typical mobile: 375–430px.
- Tablet: around 768px.
- Laptop: around 1280px.
- Wide desktop: 1440px and above.

At each width, inspect:
- Horizontal overflow.
- Clipped or overlapping content.
- Navigation behavior.
- Text wrapping.
- Modal and dropdown placement.
- Touch target size.
- Dense tables, boards, and charts.
- Sticky and fixed elements.

Fix the underlying layout rule rather than adding viewport-specific hacks. Do not claim responsive support without checking the important screen widths.
