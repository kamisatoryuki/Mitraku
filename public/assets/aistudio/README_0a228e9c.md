# Antigravity Design Skills Pack

A small, reusable set of design skills for Google Antigravity.

## Included
- `frontend-design`: implementation quality and UI craftsmanship
- `design-taste`: visual direction and design-system consistency
- `ux-design`: information architecture and user flows
- `responsive-design`: multi-viewport behavior and verification
- `design-critic`: structured design review

## Install globally (Windows)
Copy the five skill folders into:

`%USERPROFILE%\.gemini\config\skills\`

Expected structure:

```text
%USERPROFILE%\.gemini\config\skills\
├── frontend-design\SKILL.md
├── design-taste\SKILL.md
├── ux-design\SKILL.md
├── responsive-design\SKILL.md
└── design-critic\SKILL.md
```

You can open the destination quickly with PowerShell:

```powershell
New-Item -ItemType Directory -Force "$env:USERPROFILE\.gemini\config\skills"
```

Then extract/copy the five folders there and restart Antigravity if the skills do not appear immediately.

## Install per project instead
For skills used only in one repository, put the folders under:

`<project-root>\.agents\skills\`

## How to use
Ask Antigravity naturally, for example:
- "Use design-taste and frontend-design to build this screen."
- "Use ux-design to review this flow before implementation."
- "Use responsive-design to verify the app at mobile, tablet, and desktop widths."
- "Use design-critic to audit the current UI and fix the highest-impact issues."

## Notes
- These are instruction files, not executable code or an extension installer.
- Keep the skills focused. Do not ask the agent to apply all five to every tiny change.
- Existing project requirements and its `DESIGN.md` take precedence when they are more specific.
