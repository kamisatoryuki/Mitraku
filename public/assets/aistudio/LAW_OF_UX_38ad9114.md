# LAW_OF_UX.md

> **Purpose:** A practical UX psychology and interface-design reference for AI coding/design agents redesigning **MITRAKU**, a mobile platform that connects UMKM/business owners with partners who can provide business services, resources, and collaboration opportunities.
>
> **Platform context:** Android native application, Kotlin, Jetpack Compose, Material 3. The intended visual direction is clean, trustworthy, contemporary, and based on light blue + white. Treat this direction as a starting point, not permission to redesign every screen into the same generic template.
>
> **How to use this document:** Understand the user's task first, select only the relevant principles, explain the design decision, then verify it in the actual interface. These are design heuristics informed by psychology—not laws of physics, guaranteed conversion formulas, or substitutes for user research.

---

## 0. Instructions for the AI agent

When designing, redesigning, or implementing a MITRAKU screen, follow these rules:

1. **Understand before changing.** Inspect the existing project, navigation, screen states, data models, permissions, and user roles before proposing or changing UI. Do not invent a feature, status, metric, offer, user, or workflow that the product does not support.
2. **Preserve product behavior.** A visual redesign must not silently remove, bypass, or alter authentication, authorization, validation, database operations, business rules, or existing working flows. Separate visual changes from functional changes.
3. **Design for the actual task.** Identify the primary user, their current goal, the information they need, the next action, and the consequences of mistakes. Do not apply every principle to every screen.
4. **Prioritize clarity over decoration.** Visual polish is useful only when the screen remains understandable, accessible, and efficient. Avoid gratuitous gradients, glass effects, oversized hero sections, excessive rounded cards, decorative charts, and unnecessary animation.
5. **Use platform conventions.** Prefer familiar Android interactions and Material 3 patterns where appropriate. Do not imitate another app so closely that MITRAKU loses its own information hierarchy or identity.
6. **Make states explicit.** Design loading, success, empty, error, offline, disabled, permission-denied, and destructive-confirmation states wherever relevant—not just the ideal populated screen.
7. **Respect user control.** Make costs, commitments, visibility, and consequences clear. Never use deceptive urgency, fake scarcity, hidden fees, forced consent, confusing cancellation, or manipulative notification patterns.
8. **Use realistic content.** Use concise Indonesian UI copy and plausible data. Avoid placeholder text such as “Lorem ipsum” and avoid fabricated trust signals, ratings, testimonials, partner counts, or business claims.
9. **Make the interface accessible.** Check contrast, text scaling, touch target size, semantics, focus order, icon meaning, and color-independent status communication.
10. **Explain important trade-offs.** For significant design decisions, state the user problem, relevant principle, chosen solution, and how it can be checked.
11. **Do not optimize a metric at the expense of users.** More clicks, longer sessions, more notifications, or higher conversion are not automatically better outcomes.
12. **Verify the implementation.** Inspect the rendered screen on a device/emulator and check different content lengths, screen sizes, and UI states. Do not claim a design is tested when it has only compiled.

### Required design reasoning format

For each important screen or interaction, use this compact structure in planning or review:

- **User and goal:** Who is using this screen, and what are they trying to do?
- **Main decision/action:** What is the most important next step?
- **Relevant UX principles:** Name only the principles that genuinely influence the design.
- **Design response:** Explain the hierarchy, grouping, controls, feedback, and copy.
- **Failure states:** What happens when data is missing, the network fails, validation fails, or the user changes their mind?
- **Validation:** How will clarity, accessibility, and task completion be checked?

---

## 1. Core UX principles

The items below summarize the concepts listed in the **Laws of UX** reference by Jon Yablonski. Descriptions and examples in this file are rewritten as practical guidance; they are not copied explanations from the source.

### 1.1 Aesthetic–Usability Effect

**Idea:** People may interpret an attractive interface as easier to use, even before they have tested it.

**Apply it:**
- Create a consistent visual system: typography, spacing, color roles, icon style, and component behavior.
- Use the MITRAKU light-blue and white direction to communicate freshness and clarity, while using neutral surfaces and readable text for long information.
- Give important content a clear visual hierarchy instead of making every component equally prominent.
- Make polished details support comprehension: alignment, legible typography, clear labels, and meaningful state indicators.

**Avoid:**
- Assuming a beautiful screen is automatically usable.
- Hiding key information to achieve a minimalist appearance.
- Using low-contrast pastel text, tiny labels, or icon-only actions for visual neatness.

**MITRAKU example:** Offer cards can look refined, but the service category, provider, location/availability if applicable, and main action must remain easy to identify.

### 1.2 Choice Overload / Paradox of Choice

**Idea:** Too many equally prominent options can make choosing slower and more stressful.

**Apply it:**
- Group related choices into categories and progressive steps.
- Use filters, search, defaults, and sensible sorting to reduce irrelevant options.
- Present a small set of useful starting filters, with advanced filters available when needed.
- Explain meaningful differences between options.

**Avoid:**
- Arbitrarily limiting useful choices to an exact number.
- Hiding important choices only to make a screen look simple.
- Preselecting a commercially beneficial option without telling the user.

**MITRAKU example:** Organize partner services into understandable categories (for example, packaging, distribution, promotion, or equipment) rather than showing a long undifferentiated list. Use only categories that exist in the product's actual data.

### 1.3 Chunking

**Idea:** People understand and remember information more easily when related pieces are grouped into meaningful units.

**Apply it:**
- Divide long forms into logical sections.
- Format phone numbers, dates, addresses, and amounts in familiar readable patterns.
- Group offer details into sections such as provider, service, requirements, price/terms, and next action when those fields exist.
- Use headings that describe the content, not vague labels such as “Other”.

**Avoid:**
- Splitting a short task into many unnecessary steps.
- Breaking a natural unit across unrelated cards.
- Treating the “7±2” phrase as a universal limit for every menu or list.

### 1.4 Cognitive Bias

**Idea:** People use mental shortcuts and can be influenced by framing, defaults, presentation, and prior beliefs.

**Apply it ethically:**
- Make important facts and trade-offs visible before the user commits.
- Explain why a recommendation or ranking appears.
- Distinguish verified information from user-provided or system-generated information.
- Offer neutral comparisons where users need to evaluate alternatives.

**Avoid:**
- Dark patterns, misleading badges, fake social proof, fake countdowns, or deceptive preselected choices.
- Using color or wording to pressure users into a decision.
- Presenting a sponsored or promoted listing as an objective recommendation without disclosure.

### 1.5 Cognitive Load

**Idea:** Every element that a person must interpret or remember consumes mental effort.

**Apply it:**
- Keep the current task and next step obvious.
- Prefer familiar labels over internal technical terminology.
- Show only contextually relevant information, while keeping important details accessible.
- Reuse established component patterns so users do not have to relearn interactions.
- Provide examples and inline guidance for unfamiliar or high-effort fields.

**Avoid:**
- Dense screens with many competing calls to action.
- Requiring users to remember information shown on a previous screen.
- Using multiple visual styles for the same kind of information.

**MITRAKU example:** A partnership request form should explain what information is required and show the selected offer/provider context, rather than forcing users to navigate back to remember what they are requesting.

### 1.6 Doherty Threshold

**Idea:** Interactions feel more fluid when the system responds quickly enough that the user does not feel abandoned while waiting. The commonly referenced 400 ms figure is a heuristic from the principle, not a promise that every operation must finish within that time.

**Apply it:**
- Respond immediately to taps with pressed, selected, or progress feedback.
- Use skeletons or placeholders when content is loading and the layout is known.
- Keep navigation transitions responsive.
- For longer work, show progress or a clear ongoing state and allow safe cancellation where possible.
- Cache or prefetch data when technically appropriate and privacy-safe.

**Avoid:**
- Showing a spinner without context for a long operation.
- Blocking the whole screen when only one section is refreshing.
- Pretending a remote action succeeded before the server confirms it.

### 1.7 Fitts’s Law

**Idea:** A target is easier and faster to select when it is larger and closer to the user's current interaction point.

**Apply it:**
- Make primary actions easy to reach and tap.
- Use sufficiently large touch areas, with spacing between adjacent actions.
- Place frequent actions in predictable locations.
- Keep destructive actions visually distinct and avoid placing them too close to common actions.
- Consider one-handed use and the screen's lower reach area.

**Avoid:**
- Tiny close, edit, or overflow icons with no larger touch area.
- Crowded icon rows where accidental taps are likely.
- Moving important actions between screens without a clear reason.

**Android note:** Follow current Android/Material accessibility guidance for minimum touch target dimensions; use 48 dp as the standard baseline for interactive touch targets unless a documented platform exception applies. The visible icon can be smaller than its tappable container.

### 1.8 Flow

**Idea:** A user can become engaged when the task has a clear goal, manageable challenge, understandable progress, and useful feedback.

**Apply it:**
- Make complex tasks feel like a coherent journey.
- Preserve context between steps.
- Show progress for multi-step processes.
- Provide immediate, relevant feedback after actions.
- Avoid unnecessary interruptions during focused work.

**Avoid:**
- Adding gamification or streaks where they do not help the user's goal.
- Creating endless engagement loops.
- Hiding the exit or making a process hard to pause.

### 1.9 Goal-Gradient Effect

**Idea:** Motivation to continue can rise as a person sees that they are getting closer to a meaningful goal.

**Apply it:**
- Show real progress for multi-step onboarding or profile completion.
- Mark completed steps accurately.
- Explain what remains and why it matters.
- Make progress recoverable when the user leaves and returns, when appropriate.

**Avoid:**
- Fake progress, arbitrary completion percentages, or pressure-inducing streaks.
- Making optional profile fields appear mandatory.
- Misrepresenting a task as almost complete when substantial work remains.

### 1.10 Hick’s Law

**Idea:** Decision time tends to increase as the number and complexity of choices grow.

**Apply it:**
- Prioritize the most common paths.
- Use meaningful categories and progressive disclosure.
- Provide search when users know what they are looking for.
- Compare choices using a small set of relevant attributes.

**Avoid:**
- Treating the law as a reason to remove valuable options.
- Using vague categories that make choices harder to distinguish.
- Forcing a wizard when an experienced user needs direct access.

### 1.11 Jakob’s Law

**Idea:** People bring expectations from other products they already know.

**Apply it:**
- Use familiar Android navigation, forms, search, filter, back behavior, dialogs, and permission patterns.
- Keep standard controls predictable.
- Introduce a novel interaction only when it solves a real problem and provide a clear way to learn it.

**Avoid:**
- Replacing familiar controls with custom gestures without a strong reason.
- Copying another product's branding or complete interface.
- Assuming all users know the same conventions; label important actions clearly.

### 1.12 Law of Common Region

**Idea:** Items inside the same clearly bounded visual area are likely to be interpreted as a group.

**Apply it:**
- Use cards, panels, or subtle surface changes to group information that belongs together.
- Keep a section's heading, content, and related action within the same visual region.
- Use containers only when they clarify a relationship.

**Avoid:**
- Putting every text line inside its own card.
- Using borders around unrelated content just for decoration.
- Nesting cards repeatedly until the screen becomes visually noisy.

### 1.13 Law of Proximity

**Idea:** Elements placed near each other are usually understood as related.

**Apply it:**
- Keep labels close to their fields.
- Keep an offer's metadata near that offer, not floating elsewhere.
- Use larger spacing between sections than between items within a section.
- Align supporting text with the object it explains.

**Avoid:**
- Placing a button closer to the wrong card or field.
- Using equal spacing for every relationship when some items belong together more strongly.

### 1.14 Law of Prägnanz (Simplicity)

**Idea:** When a visual pattern is ambiguous or complex, people tend to interpret it in a simpler, more organized way.

**Apply it:**
- Prefer clear shapes, consistent alignment, and simple visual structures.
- Remove decoration that does not communicate information or affordance.
- Use familiar icons and pair unfamiliar icons with labels.

**Avoid:**
- Oversimplifying complex business terms until meaning is lost.
- Removing labels from important actions solely to reduce visual clutter.
- Using abstract visuals where a direct label would be clearer.

### 1.15 Law of Similarity

**Idea:** Elements that look alike are likely to be perceived as belonging to the same category.

**Apply it:**
- Use consistent appearance for actions with the same level and function.
- Keep status badges consistent across the app.
- Reuse the same component for the same data concept.

**Avoid:**
- Styling two actions identically when their consequences are very different.
- Giving different meanings to the same color, shape, or icon in different screens.

### 1.16 Law of Uniform Connectedness

**Idea:** Visually connected elements are usually interpreted as more closely related than separate elements.

**Apply it:**
- Use a shared background, connector line, or grouped layout to show a genuine relationship.
- Use timelines for sequential states only when the sequence is meaningful.
- Visually connect a selected filter to the results it controls where helpful.

**Avoid:**
- Drawing connector lines that imply a workflow or dependency that does not exist.
- Using decorative lines that compete with content.

### 1.17 Mental Model

**Idea:** Users approach a product with an existing expectation of how it works, built from experience and familiar concepts.

**Apply it:**
- Use the user's language for concepts and actions.
- Make the relationship between UMKM owners, partners, offers, and partnership requests understandable.
- Keep navigation labels aligned with the actual destination.
- Explain unfamiliar states and terms in context.

**Avoid:**
- Exposing database table names, internal role names, or developer terminology to users.
- Reusing a familiar label for a fundamentally different action.
- Assuming the system's internal architecture matches how users think about their work.

### 1.18 Miller’s Law

**Idea:** Working memory is limited, so people benefit when information is structured and related items are grouped. The popular “7±2” formulation should not be treated as a precise universal capacity limit.

**Apply it:**
- Chunk information into meaningful groups.
- Keep short-term instructions visible near the action that needs them.
- Use summaries for long detail pages, while preserving access to the complete information.
- Avoid asking users to retain multiple codes, prices, or requirements across screens.

**Avoid:**
- Limiting every menu to seven items by default.
- Replacing useful information with excessive abbreviations.

### 1.19 Occam’s Razor

**Idea:** When several solutions meet the same need, prefer the one that relies on fewer unnecessary assumptions and moving parts.

**Apply it:**
- Choose the simplest interaction that fully supports the task.
- Prefer standard platform components when they meet the need.
- Avoid adding a dashboard chart, filter, animation, or confirmation step without a clear user benefit.

**Avoid:**
- Confusing simplicity with removing essential safeguards or information.
- Choosing a simplistic solution that creates hidden complexity for users.

### 1.20 Paradox of the Active User

**Idea:** Many people begin using software immediately instead of reading instructions first.

**Apply it:**
- Make the first action understandable without a manual.
- Use inline hints, examples, and contextual onboarding.
- Make controls discoverable and labels action-oriented.
- Let users skip nonessential tutorials and find help later.

**Avoid:**
- Relying on a long onboarding carousel to explain basic navigation.
- Hiding essential information in a help page users may never open.

### 1.21 Pareto Principle

**Idea:** In many contexts, a minority of causes may account for a large share of outcomes. The familiar 80/20 ratio is an approximation, not a guaranteed distribution.

**Apply it:**
- Use analytics or research to identify the tasks that matter most.
- Prioritize frequent and high-value workflows while keeping less frequent essential tasks available.
- Optimize the most-used screens after confirming real usage patterns.

**Avoid:**
- Assuming which 20% of features matter without evidence.
- Neglecting low-frequency but critical tasks, such as account recovery or correcting a mistaken request.

### 1.22 Parkinson’s Law

**Idea:** Work can expand to fill the time available, especially when scope and completion criteria are vague.

**Apply it to product workflows:**
- Make task scope, required fields, and completion criteria explicit.
- Use clear progress and concise forms.
- Avoid unnecessary review steps or repeated data entry.

**Avoid:**
- Using artificial deadlines or countdowns to pressure users.
- Setting arbitrary time limits for business decisions that need deliberation.

### 1.23 Peak–End Rule

**Idea:** People often remember an experience strongly through its most emotionally intense moment and how it ends.

**Apply it:**
- Make important outcomes understandable: request submitted, partner response received, upload completed, or action failed.
- End important flows with a clear confirmation and useful next step.
- Handle errors respectfully and explain how to recover.
- Pay special attention to moments involving money, commitments, or personal/business data.

**Avoid:**
- Using celebratory animation to mask an incomplete or failed operation.
- Ending a flow without telling users whether their action was saved.

### 1.24 Postel’s Law

**Idea:** Interfaces should handle reasonable variations in user input while producing clear, consistent output.

**Apply it:**
- Accept reasonable phone-number and text formatting variations where safe.
- Normalize data carefully at the boundary, while preserving the intended meaning.
- Provide specific validation messages and examples.
- Use consistent formats for dates, currency, and statuses.

**Avoid:**
- Silently guessing ambiguous values.
- Accepting invalid or unsafe data just to appear flexible.
- Changing a user's submitted business terms without consent.

### 1.25 Selective Attention

**Idea:** People focus on a limited portion of the visual environment, usually what seems relevant to their current goal.

**Apply it:**
- Establish one clear primary action per screen or major section.
- Use hierarchy, spacing, and restrained emphasis to guide attention.
- Reduce competing badges, colors, banners, and alerts.
- Put critical information where it can be seen at the moment of decision.

**Avoid:**
- Multiple equally dominant buttons.
- Repeated promotional banners that distract from the user's task.
- Depending on color alone to communicate priority.

### 1.26 Serial Position Effect

**Idea:** People often recall items at the beginning and end of a sequence more readily than items in the middle.

**Apply it:**
- Put the most important information early in a long page.
- Keep primary navigation destinations easy to reach and consistently positioned.
- Put a useful summary or next step at the end of long content.

**Avoid:**
- Hiding essential requirements in the middle of a long description.
- Treating position as a substitute for good information architecture.

### 1.27 Tesler’s Law (Conservation of Complexity)

**Idea:** Some complexity is inherent to a task; it cannot always be removed, only moved or managed.

**Apply it:**
- Let the interface handle repetitive formatting, defaults, calculations, and organization when it can do so accurately.
- Keep unavoidable business decisions transparent and understandable.
- Use progressive disclosure for advanced configuration.
- Do not make users repeat information already known to the system, unless confirmation is necessary.

**Avoid:**
- Hiding complexity in opaque automation.
- Making assumptions about pricing, eligibility, delivery, or partnership terms.
- Removing a required decision without explaining the consequence.

### 1.28 Von Restorff Effect (Isolation Effect)

**Idea:** A distinctive item among similar items is more likely to be noticed and remembered.

**Apply it:**
- Reserve strong emphasis for the primary action, selected state, or genuinely important warning.
- Highlight a meaningful difference in a comparison, with an explanation.
- Keep repeated cards and controls consistent so the emphasized item stands out for a reason.

**Avoid:**
- Making every card, badge, button, or notification look special.
- Using bright colors to imply urgency when no urgency exists.

### 1.29 Working Memory

**Idea:** Working memory temporarily holds information needed to complete the current task, but it is limited and easily disrupted.

**Apply it:**
- Keep key details visible throughout a multi-step flow.
- Preserve form data when the user navigates back, where safe.
- Show selected offer/provider context when composing a request.
- Provide review screens before consequential submission.

**Avoid:**
- Making users memorize details from a previous page.
- Clearing a long form unexpectedly after a recoverable error.

### 1.30 Zeigarnik Effect

**Idea:** Incomplete or interrupted tasks can remain more mentally prominent than finished tasks.

**Apply it carefully:**
- Show a truthful status for drafts and incomplete tasks.
- Allow users to resume a saved draft when the product supports it.
- Make unfinished requirements clear and actionable.

**Avoid:**
- Creating anxiety through persistent red badges or unresolved task counters.
- Using incomplete indicators to manipulate users into unnecessary engagement.
- Claiming a task is saved when it is not.

---

## 2. Additional concepts from the second edition and practical UX work

These concepts are useful complements. They should not all be labeled as individual “laws” from the website's list.

### 2.1 Accessibility and inclusive design

Design for a range of users, abilities, devices, environments, and levels of digital experience.

- Maintain sufficient text/background contrast.
- Support Android font scaling; do not clip text at larger sizes.
- Give meaningful accessibility labels to icon buttons and images that convey information.
- Use semantic roles and headings where appropriate in Jetpack Compose.
- Do not communicate status only by color; add text or an icon with a label.
- Ensure keyboard, switch, and screen-reader navigation is logical where applicable.
- Provide alternatives for tasks that depend on camera, location, or notifications.
- Ask for permissions in context, when the feature is about to be used, and explain why.

### 2.2 Human factors and context of use

A design that works in a quiet office may fail when a user is outdoors, in a hurry, using one hand, on a slow connection, or using a low-end device.

- Consider screen glare, interruptions, network latency, and limited data.
- Use readable typography and robust loading/error states.
- Avoid workflows that depend on uninterrupted attention for too long.
- Consider one-handed reach and Android system navigation.

### 2.3 Personalization

Personalization can make a product more relevant when it is transparent and under user control.

- Use known preferences only when relevant to the task.
- Explain or expose controls for important personalization settings.
- Provide a reasonable default and allow correction.
- Do not infer sensitive attributes or expose private information in shared/public contexts.

### 2.4 Paradox of Choice

More features or personalization options do not automatically create more value. Start with a coherent default experience and expose advanced controls when the user needs them.

### 2.5 Complexity Bias

People can mistakenly interpret a more complicated solution as more sophisticated or effective. Do not add screens, filters, charts, settings, or architecture merely to make a product seem advanced.

### 2.6 Ethical persuasion

Use behavioral insights to support informed user goals—not to exploit attention, uncertainty, or vulnerability. A successful UX helps people make a decision they understand and can stand behind.

---

## 3. Applying UX principles to MITRAKU

Use these as likely design contexts, then verify against the actual codebase and product requirements. If a screen or feature does not exist, do not create it merely because it appears here.

### 3.1 Explore / discover services or partner offers

**User goal:** Find a relevant partner/service without needing to understand the platform's internal taxonomy.

Apply:
- **Choice Overload + Hick’s Law:** Organize the service catalogue into clear, meaningful categories; provide search and filters for users who need them.
- **Selective Attention:** Make the search field and key result information easy to find without letting promotional banners dominate.
- **Proximity + Common Region:** Group provider identity, offer title, relevant terms, and action in a cohesive card.
- **Jakob’s Law:** Use familiar search/filter patterns.
- **Von Restorff:** Use a single restrained emphasis for a genuinely primary action or selected filter.

Check:
- Can a first-time user explain what the listing offers?
- Can users tell provider identity apart from the service title?
- Are filters visible, removable, and understandable?
- Is an empty result state helpful, with a way to revise the query or filters?

### 3.2 Offer detail

**User goal:** Understand whether an offer fits their business before taking action.

Apply:
- **Chunking + Common Region:** Organize description, requirements, location, price/terms, provider details, and availability into sections that match actual data.
- **Peak–End Rule:** Make the request result and next step clear.
- **Cognitive Load:** Surface decision-critical details before decorative or secondary details.
- **Mental Model:** Explain the meaning of terms such as “partner”, “offer”, or “request” in familiar language.

Check:
- Are cost and conditions visible before commitment?
- Are unknown values shown as unknown/not provided rather than invented?
- Does the main action say what will happen next?

### 3.3 Partnership request / application

**User goal:** Send a clear request with the right context and understand what happens next.

Apply:
- **Tesler’s Law:** Reduce repetitive typing, but do not hide important decisions.
- **Working Memory + Chunking:** Keep selected provider/offer context visible and group fields logically.
- **Postel’s Law:** Accept reasonable formatting variations; provide clear validation.
- **Goal-Gradient:** Show accurate progress only if the flow has multiple meaningful steps.
- **Peak–End:** Confirm submission only after the server accepts it.

Check:
- Does the user know which offer/provider they are contacting?
- Are required fields clearly marked and explained?
- Is the user warned before losing unsaved input?
- Is the request status truthful and understandable?

### 3.4 Partnership messages / conversation

**User goal:** Communicate with the correct partner and understand the conversation state.

Apply:
- **Jakob’s Law:** Use familiar messaging conventions.
- **Proximity + Similarity:** Clearly distinguish sender, timestamp, message, and delivery/read state only where supported.
- **Doherty Threshold:** Provide immediate sending feedback, then reconcile with server confirmation.
- **Working Memory:** Preserve conversation context and draft text when appropriate.

Check:
- Is the conversation clearly associated with the right request/offer?
- Are sending, sent, failed, and retry states distinguishable?
- Are duplicate sends prevented or handled safely?
- Are errors recoverable without losing the typed message?

### 3.5 Business profile / onboarding

**User goal:** Present a credible business profile without unnecessary effort.

Apply:
- **Paradox of the Active User:** Provide useful inline examples rather than expecting users to read a manual.
- **Goal-Gradient:** Show truthful profile completion progress only when it helps.
- **Chunking:** Group identity, contact, location, and business description fields.
- **Miller’s Law + Working Memory:** Keep guidance near the field that needs it.
- **Accessibility:** Support text scaling, clear errors, and non-color-only status.

Check:
- Are optional fields distinguishable from required fields?
- Can the user understand how profile information is displayed and who can see it?
- Can they save a draft or resume later if supported?

### 3.6 Favorites / saved offers

**User goal:** Return to something of interest.

Apply:
- **Jakob’s Law:** Use a familiar save/unsave interaction and clear selected state.
- **Similarity:** Keep saved items visually consistent with discovery results.
- **Empty State:** Explain how to save an item and provide a path back to discovery.

Check:
- Does save state persist after navigation/restart if persistence is part of the product?
- Is the state clear to screen-reader users?

### 3.7 Admin or moderation screens

**User goal:** Review and act on records accurately, without accidentally affecting the wrong user or request.

Apply:
- **Cognitive Load + Chunking:** Group records by meaningful status and show essential context.
- **Fitts’s Law:** Separate dangerous actions from routine controls.
- **Peak–End Rule:** Confirm outcomes and explain errors.
- **Cognitive Bias / Ethical design:** Do not present unverified flags as proven violations.

Check:
- Are permissions enforced by the backend, not only hidden in the UI?
- Are destructive or consequential actions confirmed with clear consequences?
- Is there an audit trail where the product requires one?

---

## 4. Mobile UI rules for Android / Jetpack Compose

### 4.1 Layout and hierarchy

- Design for narrow phone screens first; adapt to larger screens without stretching every component edge-to-edge.
- Use a consistent spacing scale and alignment system. Do not invent new spacing values for every component.
- Keep the primary action visually clear and place it consistently within a workflow.
- Respect system bars, display cutouts, gesture navigation, and keyboard insets.
- Avoid horizontal scrolling for essential content unless the pattern is obvious and accessible.
- Use responsive layouts for long text, small screens, and larger font scales.

### 4.2 Navigation

- Use a navigation structure that reflects users' tasks, not the database schema.
- Keep the back action predictable and preserve user input where possible.
- Do not place every feature in the bottom navigation. Reserve it for the app's core destinations.
- Clearly distinguish top-level destinations from local screen actions.
- Deep links and notifications should open the correct context and handle expired/missing content gracefully.

### 4.3 Components and touch interaction

- Prefer Material 3 components when they provide the expected behavior and accessibility.
- Maintain adequate touch targets and spacing; use 48 dp as a baseline for touch controls.
- Make enabled, disabled, pressed, selected, loading, and error states visually distinct.
- Pair unfamiliar icons with labels. Never use an icon whose meaning is ambiguous for a critical action.
- Do not rely only on swipe gestures for important actions; provide a visible alternative.

### 4.4 Typography and content

- Establish a small type scale with clear roles: screen title, section title, body, label, and supporting text.
- Prioritize legibility over fitting more text onto the screen.
- Use short, specific Indonesian copy. Prefer verbs that describe the result of the action.
- Avoid truncating business names, prices, important terms, or status labels where possible.
- Support long names and descriptions without breaking the layout.

### 4.5 Color and visual identity

- Use light blue as a brand/primary accent and white or neutral surfaces as the foundation, consistent with the current direction.
- Assign colors semantic roles: primary action, secondary action, background, surface, text, border, success, warning, and error.
- Do not use the same accent color for every element; preserve contrast and hierarchy.
- Ensure text remains readable on tinted backgrounds.
- Do not communicate status through color alone.
- Use semantic colors consistently across the entire app. Do not make a status green on one screen and orange on another without a defined reason.

### 4.6 Motion and feedback

- Use motion to explain cause/effect, continuity, or state changes—not as decoration.
- Keep transitions brief and non-blocking.
- Respect system animation preferences where practical.
- Never animate a success state before the operation is confirmed.
- Provide tactile/visual feedback for taps without causing excessive movement.

### 4.7 Forms and validation

- Put labels above or clearly beside fields; do not rely on placeholder-only labels.
- Indicate required/optional status clearly.
- Validate at the appropriate time: immediate for simple format errors, or after submission for cross-field/server validation.
- Keep entered data after recoverable errors.
- Explain how to fix an error in plain language.
- Avoid asking for the same information twice unless there is a real security or accuracy reason.

### 4.8 States every screen may need

For each screen, assess whether the following states apply:

| State | Expected behavior |
|---|---|
| Initial/loading | Show appropriate progress or skeleton without implying data exists. |
| Success/populated | Show real data and relevant actions. |
| Empty | Explain why the area is empty and what the user can do next. |
| Search/filter no results | Explain that no matching result was found and offer a clear way to adjust criteria. |
| Error | State what failed, preserve user input where possible, and offer a recovery action. |
| Offline/poor connection | Distinguish unavailable network from empty data; avoid false success. |
| Permission denied | Explain the feature impact and offer a system-settings route only when appropriate. |
| Disabled | Make the reason understandable where it is not obvious. |
| Destructive confirmation | State the consequence clearly and offer a safe cancel path. |

---

## 5. Accessibility and usability review checklist

Use this checklist during design review and implementation QA. A checked item means it was actually inspected—not merely assumed.

### Comprehension
- [ ] The purpose of the screen is clear without external instructions.
- [ ] The main action is distinguishable from secondary actions.
- [ ] Labels use language familiar to the intended user.
- [ ] Important terms, costs, conditions, and consequences are visible before commitment.
- [ ] The user can tell what happened after an action.

### Visual design
- [ ] Text and interactive elements have sufficient contrast.
- [ ] Typography has a consistent hierarchy and remains readable at larger font sizes.
- [ ] Spacing communicates relationships consistently.
- [ ] Color is not the only way meaning or status is communicated.
- [ ] Emphasis is reserved for genuinely important content.

### Interaction
- [ ] Touch targets are adequately sized and spaced.
- [ ] Actions provide immediate and truthful feedback.
- [ ] Back navigation behaves predictably.
- [ ] Important actions have visible alternatives to gestures.
- [ ] Accidental destructive actions are prevented or recoverable.

### Content and states
- [ ] Loading, empty, no-results, error, and offline states are considered.
- [ ] Validation messages explain how to correct the issue.
- [ ] Long text and unusual but valid data do not break the layout.
- [ ] User input is not silently lost after a recoverable error.
- [ ] Success messages reflect confirmed outcomes.

### Privacy and trust
- [ ] Permission requests appear in context and explain their purpose.
- [ ] Sensitive information is not exposed unnecessarily.
- [ ] Recommendations, sponsored content, and generated content are labeled honestly.
- [ ] No fake urgency, fake scarcity, or fake social proof is used.
- [ ] The user can understand and control important choices.

### Implementation
- [ ] Compose semantics/content descriptions are present where needed.
- [ ] Navigation and UI state remain correct after configuration changes where applicable.
- [ ] Screens are checked on a small and a larger device/window.
- [ ] Larger font scale and system display settings are tested.
- [ ] Real network, slow network, and server-error scenarios are tested where relevant.

---

## 6. Anti-patterns the AI agent must avoid

Do not:

- Redesign a screen by simply placing every section into a rounded card.
- Add gradients, shadows, blur, glow, decorative shapes, or animation without a clear purpose.
- Make every button blue, every label a badge, or every number a dashboard metric.
- Use placeholder-only inputs.
- Use icon-only actions for unfamiliar or high-consequence operations.
- Shrink text to fit a layout rather than fixing the layout.
- Create fake statistics, partner counts, review scores, testimonials, or availability.
- Use fake countdowns, fake scarcity, coercive streaks, or notification spam.
- Hide pricing, conditions, eligibility, or cancellation information.
- Treat AI-generated content or recommendations as verified facts.
- Remove functional controls because they look visually inconvenient.
- Implement visual-only interactions that do not work.
- Change database behavior, roles, or security policies as part of a UI-only task.
- Mark a task complete without building and checking the relevant screen.

---

## 7. Recommended redesign workflow for the AI agent

### Phase 1 — Inspect

1. Read the project instructions and design documentation (for example `AGENTS.md`, `PRD.md`, and `DESIGN.md`, if present).
2. Inspect the app structure, navigation graph, Compose screens, theme, reusable components, and current assets.
3. Identify supported roles, user tasks, feature boundaries, data fields, and existing states.
4. Capture or inspect the current UI before changing it.
5. List uncertainties rather than inventing answers.

### Phase 2 — Diagnose

For each screen:
1. Define the user and task.
2. Identify the biggest usability issue (not merely the most visually obvious issue).
3. Map the relevant principles from this document.
4. Identify accessibility, privacy, and error-state risks.
5. Prioritize changes by user impact and implementation risk.

### Phase 3 — Propose

1. Define information hierarchy and content grouping before fine styling.
2. Specify navigation and primary/secondary actions.
3. Define component states and responsive behavior.
4. Reuse existing components or propose a reusable component only where it reduces inconsistency.
5. Explain notable trade-offs and avoid unnecessary scope expansion.

### Phase 4 — Implement

1. Use the existing Kotlin/Jetpack Compose architecture and Material 3 setup unless the project has a documented reason not to.
2. Keep business logic and data access separate from presentational UI where the architecture allows.
3. Use theme tokens instead of scattering raw color and spacing values.
4. Keep reusable components consistent and configurable.
5. Preserve existing route names, state contracts, and backend integration unless a change is explicitly required.

### Phase 5 — Verify

1. Build the app and resolve errors introduced by the redesign.
2. Inspect actual rendered screens, not only source code.
3. Test realistic, empty, long-content, loading, and error states.
4. Check touch targets, contrast, typography scaling, and navigation.
5. Compare the result against the user's original task and the acceptance criteria.
6. Report what changed, what was tested, and what remains unverified.

---

## 8. How to choose principles without over-applying them

Use this as a quick selection guide:

| UX problem | Principles to consider |
|---|---|
| Too many choices | Choice Overload, Hick’s Law, Chunking |
| Screen feels crowded | Cognitive Load, Selective Attention, Prägnanz, Proximity |
| Related information feels disconnected | Common Region, Proximity, Similarity, Uniform Connectedness |
| Main action is hard to tap | Fitts’s Law, Jakob’s Law |
| Users do not understand how the app works | Mental Model, Jakob’s Law, Paradox of the Active User |
| Form feels difficult | Chunking, Working Memory, Postel’s Law, Tesler’s Law |
| Users lose context in a flow | Working Memory, Flow, Goal-Gradient Effect |
| Slow or uncertain feedback | Doherty Threshold, Peak–End Rule |
| Important item does not stand out | Selective Attention, Von Restorff Effect, Serial Position Effect |
| Too much complexity in implementation or UI | Occam’s Razor, Tesler’s Law, Complexity Bias |
| Users feel pressured or manipulated | Cognitive Bias, Ethical Persuasion, Peak–End Rule |
| Experience is attractive but confusing | Aesthetic–Usability Effect (remember: aesthetics do not guarantee usability) |

**Rule:** If a principle does not explain a real user problem or lead to a testable design decision, do not force it into the design rationale.

---

## 9. Definition of a good MITRAKU redesign

A redesign is successful when it:

1. Makes the user's main task easier to understand and complete.
2. Preserves accurate product behavior and data integrity.
3. Has a clear visual hierarchy and a coherent component system.
4. Works across relevant Android screen sizes and font scales.
5. Provides useful feedback and recoverable error states.
6. Communicates business terms, costs, statuses, and consequences honestly.
7. Is accessible and usable without depending only on color, tiny icons, or gestures.
8. Feels like one coherent product rather than a collection of unrelated templates.
9. Has been checked in the actual running app, with limitations reported honestly.

---

## 10. Sources and further reading

This document is an original, practical adaptation for MITRAKU. For complete explanations, examples, origins, and updated material, consult the original sources:

- **Laws of UX — Laws index:** https://lawsofux.com/laws/
- **Laws of UX — Book / 2nd edition overview:** https://lawsofux.com/book/
- **Jon Yablonski — Laws of UX, 2nd edition announcement:** https://jonyablonski.com/articles/2024/laws-of-ux-the-2nd-edition/
- **O’Reilly — Laws of UX, 2nd edition contents:** https://www.oreilly.com/library/view/laws-of-ux/9781098146955/

**Attribution:** The named concepts and their high-level ideas are associated with the Laws of UX collection and related UX/psychology literature. This file is not a reproduction of the book or website; it provides concise original summaries and project-specific application guidance. Refer to the original sources for deeper theory and context.

---

## 11. Final instruction to AI agents

Treat this file as a decision-support reference, not a rigid checklist. The correct sequence is:

**Understand the user → identify the task → find the usability problem → select relevant principle(s) → design the simplest adequate solution → implement accessible states → test the result.**

Never redesign only to make the interface look more modern. Redesign to make the product clearer, more trustworthy, more accessible, and more effective for the people using it.
