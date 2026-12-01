---
name: design-critic
description: Audit an existing interface for visual quality, consistency, usability, accessibility, and responsive defects. Use after implementation or when asked to critique or improve a design.
---

# Design Critic

## Mission
Evaluate the interface honestly and specifically. Do not praise by default or recommend a redesign without evidence. Identify the highest-impact problems and propose practical fixes.

## Review dimensions
Score each from 1–5 and justify briefly:
1. Visual hierarchy — can users see what matters first?
2. Composition — are alignment, spacing, and density intentional?
3. Typography — is text readable and hierarchy consistent?
4. Color — are contrast and semantic roles clear?
5. Components — are patterns consistent and states complete?
6. UX — are navigation and primary flows understandable?
7. Responsive behavior — does the layout adapt without breakage?
8. Accessibility — keyboard, focus, labels, and contrast.

A score is diagnostic, not a substitute for evidence.

## Inspect before judging
- Review the actual rendered screen when browser or preview tools are available.
- Inspect relevant source files and existing design tokens.
- Check representative states: populated, empty, loading, error, and disabled.
- Check at least one narrow and one wide viewport.
- Do not infer visual defects from source code alone if a rendered preview is available.

## Findings format
For each issue, report:
- Severity: Critical / High / Medium / Low.
- Location: exact screen or component.
- Evidence: what is visibly or functionally wrong.
- Impact: why it matters to users.
- Fix: the smallest practical correction.

Prioritize issues that block tasks, cause confusion, break layouts, or reduce readability. Separate objective defects from subjective preferences.

## Fix strategy
1. Fix critical usability and functional defects.
2. Fix responsive and accessibility failures.
3. Fix hierarchy, spacing, and typography inconsistencies.
4. Refine color, surfaces, and decorative details last.
5. Re-check affected screens after changes.

Do not:
- Change the entire visual identity for a minor issue.
- Add animations or decorative elements as a substitute for hierarchy.
- introduce new dependencies without need.
- alter unrelated business logic.
- claim a fix is complete without verifying it.

## Final report
Provide:
- Overall assessment.
- Top three to five prioritized findings.
- Changes made (if asked to fix).
- Remaining issues and unverified areas.
