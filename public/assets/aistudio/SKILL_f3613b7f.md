---
name: frontend-design
description: Build polished, production-minded web interfaces with deliberate visual hierarchy, strong composition, reusable components, and careful interaction states. Use when creating or substantially changing frontend UI.
---

# Frontend Design

## Mission
Create interfaces that feel intentionally designed for the product, audience, and task—not generic dashboard templates. Treat visual quality and functional correctness as equally important.

## Before implementation
1. Inspect the existing app, framework, routes, components, styles, and design conventions.
2. Identify the user, primary task, key screen states, and device priorities.
3. Reuse the existing stack and established patterns unless there is a concrete reason to change them.
4. If requirements are unclear and materially affect the design, ask one focused question. Otherwise state a reasonable assumption and proceed.

## Visual direction
- Establish a coherent visual concept before writing components: atmosphere, density, contrast, typography, color roles, shape language, and motion.
- Use a restrained palette: neutral foundation, one primary accent, and semantic status colors only where needed.
- Choose typography for the product's character. Use a clear display/body hierarchy; avoid defaulting automatically to Inter.
- Use spacing, alignment, and typography to create hierarchy before adding cards, shadows, or decoration.
- Prefer purposeful asymmetry or varied composition where it improves scanning. Do not force asymmetry into dense utility screens.
- Use icons consistently. Prefer the project's icon library; do not use emoji as interface icons.
- Use real product-relevant content. Avoid placeholder brands, fake metrics, and meaningless filler copy.

## Components
- Build reusable components around actual repeated patterns, not speculative abstraction.
- Define default, hover, focus, active, disabled, loading, success, and error states where applicable.
- Buttons must communicate hierarchy: one clear primary action per meaningful region; secondary actions should be visually quieter.
- Forms need persistent labels, clear validation, helpful error placement, and keyboard support.
- Empty states should explain what is missing and offer a relevant next action.
- Loading states should preserve layout using skeletons when appropriate.
- Destructive actions need clear labels and confirmation when consequences are significant.

## Layout and responsive behavior
- Design mobile and desktop intentionally; do not merely shrink desktop.
- Use a consistent spacing scale and layout constraints.
- Prevent horizontal overflow and clipped controls.
- Keep touch targets comfortably usable (aim for at least 44px).
- Respect safe areas on mobile and avoid fixed-height assumptions that break on small screens.
- Test long text, empty data, large data, and narrow viewports.

## Implementation quality
- Use semantic HTML and accessible names.
- Keep components readable and maintainable.
- Avoid unnecessary dependencies, excessive animation, giant components, and arbitrary one-off values.
- Prefer CSS Grid for page-level composition and Flexbox for one-dimensional alignment.
- Animate only when motion explains state or adds useful feedback. Prefer transform and opacity.
- Respect reduced-motion preferences.
- Do not rewrite unrelated parts of the application.

## Completion checklist
- The screen matches the product's purpose and established design language.
- Main user tasks are obvious without explanation.
- Responsive layouts work at narrow and wide widths.
- Interactive states are implemented, not merely styled.
- No fake controls, dead buttons, placeholder data presented as real, or obvious console errors.
- Summarize files changed and any remaining limitations.
