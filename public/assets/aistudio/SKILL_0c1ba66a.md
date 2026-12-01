---
name: ux-design
description: Plan and improve user experience, information architecture, navigation, task flows, and interaction behavior. Use when designing product flows, screens, forms, onboarding, or complex interactions.
---

# UX Design

## Mission
Make the user's goal easy to understand and complete. Optimize for clarity, predictability, and error prevention—not novelty for its own sake.

## Understand the task
Identify:
1. Primary user and their context.
2. User goal and expected outcome.
3. Entry point and likely next action.
4. Required information and permissions.
5. Success, failure, empty, and recovery states.

Do not invent user needs. Mark assumptions when evidence is missing.

## Information architecture
- Group navigation by user goals and frequency.
- Use familiar labels; avoid internal technical terminology.
- Keep global navigation distinct from contextual navigation.
- Make current location and active selection obvious.
- Avoid duplicate destinations and unnecessary navigation levels.
- Provide breadcrumbs or back navigation when users can enter deep workflows.

## User flows
For each important flow, define:
- Trigger / entry point.
- Steps and decisions.
- Required fields and validation.
- Success feedback.
- Error and recovery paths.
- Permission or role constraints.

Minimize unnecessary steps, but do not remove confirmation from high-impact actions.

## Interaction rules
- Controls must behave according to their visual affordance.
- Use buttons for actions and links for navigation.
- Show clear feedback after save, submit, delete, or status changes.
- Preserve user input after recoverable errors.
- Prevent accidental destructive actions.
- Avoid surprising automatic navigation or data changes.
- Use progressive disclosure for advanced options.
- Explain disabled actions when the reason is not obvious.

## Forms and data entry
- Ask only for information needed at that moment.
- Use clear labels, examples, and constraints.
- Validate close to the field and summarize submission-level errors.
- Distinguish required and optional fields.
- Keep entered values when validation fails.
- Use appropriate input types and mobile keyboards.

## UX states
Design for:
- First-use / onboarding.
- Loading.
- Empty results.
- Partial data.
- Success.
- Validation error.
- Network/server error.
- Permission denied.
- Expired or unavailable content.

Never treat the ideal populated state as the only state.

## Usability review
Check:
- Can a first-time user identify the primary action?
- Are labels understandable without explanation?
- Is the current location clear?
- Can users recover from mistakes?
- Are important changes acknowledged?
- Are permissions and consequences clear?
- Does the flow work with keyboard and touch?

Report major usability risks before implementing a costly or structurally significant change.
