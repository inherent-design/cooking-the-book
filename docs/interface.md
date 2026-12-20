# Interface writing and interaction

Name actions for their observable effects and use sentence case. The [player guide](usage.md) owns control names, settings, and operation instructions; this guide owns the rules for changing them.

Aim for five or six words per routine help sentence. Use simple words and additional short sentences where useful. Keep necessary conditions, units, permissions, application timing, and recovery detail; the target is not a hard limit. Preserve deliberately chosen player copy, translation keys, arguments, stored values, and diagnostic codes. Shared re:form captions remain upstream-owned.

## Distinguish actions and state

Inspecting a recipe, favoriting it, moving items, editing preferences, saving, applying, and cooking are different operations. A suggestion is not a cooked dish. The favorites collection is distinct from adding or removing the selected favorite. Return all to inventory moves real items and must not resemble Undo or deletion.

Keep Auto, Tray only, and Tray + inventory consistent across controls, summaries, help, and diagnostics. Show the selected source and missing-type limit in text. Distinguish an empty source from unavailable preferences and an unavailable recipe. Stale-action refusals remain silent; preserve their diagnostic code and do not automatically retry them. Preserve serialized IDs and diagnostic codes when changing prose.

Client settings use the original re:form draft and results. Defaults, Revert, Save, Apply, and Retry must describe their actual starting values or effects. Do not imply that editing a field saves it, that saved presentation has already appeared, or that client preferences grant server authority.

## Choose controls and group by task

Start with what the player wants to change, each value's domain and units, and when it takes effect. Group entries by that task; keep application timing visible per entry. A provider's storage tree need not become the navigation tree. A sole settings document should usually open directly; multiple documents need useful destinations without merging their owners or save boundaries.

Organize native settings as host → feature. For a specific cross-mod integration, use mod → feature; add a host level only when enough controls have meaningful Client, Server, or World differences. The host describes the concern, not a new permission or storage owner. Omit redundant levels and preserve the existing navigation, search, forms, Information, and document actions instead of adding another browser or single-page navigation mode.

Cooking has one client-preferences document. Its existing tree is Client → Suggestions, Reading, and Opening the book, with the same six independent fields. Cookery, Diegesis, and re:form are required integrations, not three additional settings categories. New mod-specific controls would need an actual player task before gaining another destination.

- Use independent toggles for independent Boolean choices, even within one group.
- Use named choices for a small finite domain. Captions explain meaning; stored values and IDs remain stable.
- Use a slider with exact input when a bounded number benefits from both visual adjustment and precise entry. Preserve units, step size, validation, and any sentinel meaning; zero is not automatically an Auto value.
- Use compound controls for a real relationship, such as a constrained minimum and maximum. Adjacency or available width alone does not justify combining fields or packing them into columns.

Compose through supported public APIs and declared destinations. Keep the original owner, draft, history, Save, application facts, and diagnostic/Retry path. Preserve the actual parent, screen lifetime, action identity, and focus across navigation and reflow. The Diegesis scene and re:form settings remain separate hosts; a presentation gap does not justify a second editor or private routing workaround.

Check the changed journey at normal and narrow sizes: reach the controls, retain invalid raw input, edit and undo, save, observe the correct application timing, and return to the original parent. Exercise failed-source recovery and a fresh saved read when the change affects those paths. [Testing](testing.md) owns procedures; [verification](verification.md) records what was actually observed.

## Keep recovery available

Lead feedback with the outcome and affected target, then give the useful cause and an available next step. Keep actionable errors near their controls after a notification disappears. Preserve invalid input, drafts, selection, and focus. If a transfer or write may have succeeded, ask the reader to inspect its state before retrying; cancellation alone does not establish rollback.

Use structured owner/action results instead of parsing translated captions. Opening Details must not repeat an operation. Do not replace missing, empty, invalid, unavailable, stale, or uncertain state with a generic success or a phrase such as “no qualified value details.”

## Support input and reflow

Keep ordinary labels and help stable when availability changes. Use the original disabled styling and Information for the reason instead of appending a changing inactivity sentence that shifts the row. Keep actionable errors and validation feedback available.

Keep labels, help, and status with their controls as content wraps or stacks. Preserve action identity and focus across resizing or caption changes. Provide keyboard alternatives where the host API supports them and useful narration text alongside icons or color. Distinguish an intended accessibility rule from what has actually been checked in [verification](verification.md#limits-of-the-evidence).

Generated numeric groups use re:form’s measured control sizing: reduce flexible widths to readable minima before stacking, keep exact input and the full accepted domain, and retain ordinary wrapping when a complete row cannot fit. Do not shrink text or replace the original widgets to force a one-line layout. Preserve the draft and focus through reflow; resizing must not submit an edit.

In-page Filters uses the original book input path. A dismissing book click cannot activate the content beneath; Escape leaves the page before closing the book. Native inventory stays above it in paint and input. Paper controls share fixed text baselines, padded icon canvases, hover/press fills, and visibly disabled text. Missing-count and direction choices retain borders and active fills. Source values align right, with a left-aligned > marker for the selection. Hide flex has no active row fill; its dotted square contains an inset X. The sort selector keeps its short face and full current value in its tooltip/narration; menu entries show full names without that prefix.

Nutrition defaults to two unit icons with rounded numeric gains kept visible. The optional proportional row has different semantics: each position represents up to two points, and its tooltip retains uncapped values. Keep the two modes explicit; do not make the default numeric amounts depend on hover, icon count, or color alone. Both modes and narration use the same typed food values.

## Icons and fallback

Reuse a suitable symbol only when its meaning matches. Otherwise omit the optional glyph or retain an empty reserved area without losing the control's name, focus, tooltip, or narration. An absent icon must not disable an otherwise working action. Do not introduce a blank unlabeled control or a private icon system to bridge an asset wait.

Book actions use their short, full action names in tooltips and narration, including page-edge glyphs. Put operating instructions in the player guide or relevant help, rather than repeating them in every hover. The fallback toolbar keeps its visible labels. Keep selected and disabled states understandable. Source icons supplement source text rather than replacing it. Pointer hover and keyboard focus are distinct: a mouse click must not leave a tooltip visible after the pointer leaves, while keyboard focus keeps narration and tooltip access. Book glyphs use the foreground tint; 12×12 is a useful drawing size, not a pixel-approval contract. Edit the image directly and inspect its legibility, contrast, and scaling. [Development](development.md#export-and-wire-artwork) owns image paths and [NOTICE](../NOTICE) retains credits.

Vessel and soup-base icons show actual item displays. Place the vessel name below its label. Adapted ingredient cells mark missing units with a bright red bar; Read retains the exact missing amounts. Retain a base's registered ID when no usable display exists. An icon describes a requirement, not verified station contents. Preserve the existing presentation system instead of importing another project's footer or sidebar pattern.

Search has one stable icon origin in its collapsed bookmark and expanded field. Keep a nonempty query visible after blur, preserve its caret when editing resumes, and provide an explicit clear control. Do not cover the active field with its own action tooltip. Use the existing matcher; drawing must not trigger another recipe scan.

## Teach a complete task

The README must let a supported player install, open, find, inspect, save a favorite, and handle common failures without leaving the page. Deeper guides are optional branches, not missing instructions. Put a brief explanation next to an action when it prevents a likely mistake: tray items are real, Return all needs room for the whole transfer, and saved tilt needs a reopen. Do not force a reader through internal owner terminology to use the book.

Keep the book and settings journeys distinct. Browsing does not require manually opening the configuration menu. Editing a client preference is not moving an item, favoriting a recipe, cooking, or applying a new scene. Do not copy another consumer's Save-and-reload wording when this mod has no corresponding resource-reload action. Describe the controls actually shipped for the chosen version; planned upstream controls are not available customization hooks.

## Narration in the book

The page actions currently use an explicit keyboard route: Tab/Shift-Tab selects an action, its full label is sent to Minecraft's narrator, and Enter/Space activates it. Read recipe appears only when native system/UI narration is enabled and the speech engine is active. Do not bypass the player's narrator setting or present a silent speech action as usable.

These world-space actions are not registered as ordinary native narrated widgets. The alpha uses Tab/Shift-Tab and explicit focus announcements; this does not certify an end-to-end narration-only recipe-browsing journey. If an opening announcement is added, name the book without reciting a keyboard tutorial. A further native narration bridge or spoken keyboard guidance is not required by the selected scope. Accessibility work remains separate from visual rendering and an optional dialog/popover presentation.
