# Architecture and ownership

Cooking: The Book reads Cookery recipes, presents them through Diegesis, and keeps item mutation on the server. Use the [developer reference](developer-api.md) for signatures, state keys, and action outcomes; use [usage](usage.md) for player instructions.

## Runtime

`CookingTheBook` checks required versions before registering `Cookbook`, its unstackable item, and its Diegesis station. Physical-client setup registers the scene, book behavior, recipe-update listener, and client preferences. Cooking: The Book registers neither a cooking override nor its own network channel.

The `src/integrationContract` probes and `src/nativeTest` mod are excluded from distributed runtime and source JARs. Public Java visibility inside the mod does not make it a separately supported extension SDK.

## Ownership

| Owner                                    | State and effects                                                                                                        |
| ---------------------------------------- | ------------------------------------------------------------------------------------------------------------------------ |
| Cookery                                  | Loaded recipes, native station matching, cooking, quality, and outputs.                                                  |
| Diegesis                                 | Held-station open/close, slot transport, synchronized state, and session-local book selection memory.                    |
| Cooking: The Book server logic           | Tray rules, source/favorite commands, revision checks, and complete return-capacity planning within that active station. |
| Cooking: The Book client source/controls | Read-only discovery snapshots, browsing limit, display, and requests to the server owner.                                |
| re:form file owner/workflow              | Client serialization, effective preferences, conditional saves, retained draft, review, and operation results.           |

Do not save a second held-stack copy over an active station, create a second inventory writer, or treat a client suggestion as transfer authorization. An item action first checks the active player/context/book and revision, then its own requirements. Favoriting resolves the recipe on the server; Return all plans capacity before writes. The detailed contract is in [developer reference](developer-api.md#book-state-and-server-actions).

## Lifecycle and failure

Closing a book or losing a held station retires the session without clearing its items or favorites. Disconnect, death, dimension change, and held-stack replacement must preserve the original book's contents and release its held-slot lock. [Verification](verification.md#limits-of-the-evidence) states the limits of lifecycle and network coverage.

The client waits for synchronized book identity and usable preferences before opening the book presentation. It lets Diegesis restore selection when enabled; otherwise, opening selects the first suggestion. Fallback after a recipe disappears occurs after that restoration. Selection memory is not favorite or tray persistence.

Refusal before mutation differs from uncertainty after mutation. Retain the original outcome, and inspect current state before retrying a possibly completed transfer. Packets carry effect-specific requests and recipe IDs, not executable classes, remote recipe downloads, or unrestricted NBT edits.

## Recipe publication

`CookbookSource` rebuilds its index when the recipe manager or recipe-update epoch changes. It republishes suggestions when stock, source data, preferences, browsing limit, query choices, language, tick rate, resources, or favorite filtering changes, retaining the publication when those inputs are unchanged. Nutrition is read through the result stack’s food-properties API during refresh and retained as typed hunger/saturation values with that publication. The same values drive the symbols, exact-value tooltip, and narration; rendering does not parse display text. Rendering reads the publication instead of enumerating the recipe manager or recomputing food properties.

The book-and-bowl craft and one-book wok acquisition are data recipes processed by Minecraft and Cookery. `RecipeCatalog` excludes cookbook outputs from suggestions and favorite admission while keeping acquisition available to the original recipe manager. It adapts the four supported cooking recipe classes. `IngredientAllocation` minimizes short ingredient groups without spending an input unit twice. Flex input deduplicates item identity as Cookery does; vessel checks reserve a separate physical unit without reducing ingredient coverage. [Developer reference](developer-api.md#read-and-match-recipes) owns exact result shapes and limits.

`RecipeQuery.State` holds only the local hide-flex/sort/direction choices. `RecipeFacts` copies supported food, potion-item, and suspicious-stew declarations from concrete outputs. Positive-probability maximum duration, raw per-serving nutrition, deterministic ties, and unavailable values drive ordering before native batch grouping. A component attached to an item is not alone proof of consumption semantics. Rendering uses the retained facts and never consumes an item or rolls its effect chances.

The generic book bridge accepts consumer summaries and measured read-only information targets. Drawing, pointer projection, Tab navigation, and tooltips share those targets and the current publication revision. Keyboard information focus owns its tooltip until real pointer motion resumes; animation alone does not change input mode. Retired publications and inactive animation phases cannot expose old information targets.

## Configuration

`CookbookSettings.SCHEMA` is the pure record schema. `CookbookPreferences` registers one `ClientPreferences` through `ClientReform`, authors its controls with `FormSpec`/`FieldViews`, and composes that form through `ClientEditingWorkflow`. The sole document is the declared initial destination, with no intermediate Home card. The declared schema history upgrades the same preferences source at owner initialization. The original file owner handles serialization, publication, and conditional saves; the workflow retains its editor and recovery path. `active()` observations are distinct from the point at which the book consumes an opening preference. Do not add a parallel serializer or draft to work around presentation.

The [client settings](usage.md#change-client-settings) declare client applicability and immediate or view-reopen timing. Changed book size, tray size, gap, or tilt publishes a scene definition for future held sessions; it does not mutate the active scene or replace the animation. Preferences never grant item or server-policy authority.

When preferences are unavailable, keep item recovery independent of recipe presentation. Return all and Settings remain accessible, and item results remain visible beside the preference warning. The original settings workflow exposes diagnostics and Retry without substituting defaults. After explicit source repair, Retry can recover the same owner; current diagnostics replace the obsolete error notice.

## Assets

Image files are the artwork source of truth. The build packages the current resources; an optional `assets/logo.png` is copied and declared for NeoForge automatically. The item texture and open-book scene are separate surfaces. [Development](development.md#export-and-wire-artwork) owns editable sources, export paths, and their target behavior. [NOTICE](../NOTICE) and the accompanying license files retain authorship and upstream terms without prescribing pixels.

Vessel displays use actual ingredient alternatives. Soup-base displays use Cookery's `SoupBaseManager.getSoupBase(id)` and `ISoupBase.getDisplayStack()`; a missing display retains the registered ID as text. These displays do not inspect station contents. The smaller list font references Minecraft's supplied glyph texture without bundling that texture.

The nutrition row references Minecraft's supplied HUD food textures by resource location; it does not copy them into the JAR. On resource reload, Cooking: The Book reads the active full/half hunger sprites' alpha masks and retains contour coordinates. It draws a black exterior for contrast and a gold saturation silhouette through Diegesis's page canvas, without a square frame or empty hunger background. This adds no saturation-overlay mod dependency.

## Optional native book adaptation

`design.inherent.diegesisbook` is the extractable client bridge. `BookBinding` supplies action descriptors and callbacks; `ExtendedBook` attaches one binding to an explicitly owned book. The mixin glue delegates to `BookExtension`, and `NativeBookAccess` contains all access to private native fields, methods, and sheet construction. No Cookery, Cooking: The Book server logic, packet, inventory writer, or settings owner belongs in that package.

The bridge reuses Diegesis’s animated sheet renderer, native recipe selection, variant card, query matching, and memory. One measured list geometry supplies line wrapping, hit testing, visible-page notifications, page count, and selection restoration. At most the current and preceding list layouts are retained for page animation; language or resource reload invalidates their measurements. Small arrows keep the native broad footer hit areas. Registered actions are projected onto the same animated page planes and consume their own clicks before native move/selection; a consumer modal suppresses them.

`BookMixinPlugin` checks exact untransformed Book, Sheet, Entry, and Leaf class digests. Complete reviewed tuples for beta.23–27 and beta.28 are checked independently; a mixture of classes from those sets is refused. A different implementation disables these injections and leaves the original toolbar/native behavior available. This guard is distinct from the numeric beta.23+ provider admission policy. Unattached books retain native behavior even when the mixin is present.

`BookBinding.keepVariantsOpen()` opts an inspection-only book into retaining its variants grid after native selection. The native selection, memory, and callback still run; only its automatic card closure is suppressed. `BatchBackButton` shares one measured hit/draw geometry below the grid, leaving native blank-space return intact. Cooking: The Book opts in; the default preserves native behavior for other attached books. Shortage bars need no custom text pass or Page mixin.

`BatchFamilies` is client presentation only. It compares repeated ordinary ingredients, output components and per-input count, station, vessel, base, and every supported processor parameter. It requires an unambiguous one-unit anchor and unique batch sizes. Every published page keeps its real recipe key; only Diegesis’s existing place/group field is shared. Stock matching happens for each real member before publication. No synthetic recipe, quality evaluator, favorite migration, or server protocol is introduced.

The inline query is a consumer-owned `BookTextInput` port. `CookbookSearchInput` uses Minecraft's `EditBox` and re:form's public `UiTextBuffer` value contract; it does not embed a second settings workflow or claim a re:form world-space renderer. Input updates Diegesis's original query outside paint. The bridge renders cached text/caret/selection facts, retires the input on close, and leaves matching and recipe selection with the original book. `BookBinding.Action` declares its attachment edge explicitly; painting and hit testing use the same geometry.

## Recipe filter presentation

`CookbookPaperFilters` owns a presentation-only right-page mode. Its `BookBinding.Paper` declares `replacesPage`; the guarded bridge suppresses both the original custom drawer and the native dish fallback while leaving the native page itself. Controls, captions, and hit regions use that same current page plane. The main form and five-choice sort view fit within 72×96 without scrolling or shrinking recipe text.

The original book collider/event path dispatches page clicks. The overlay does not capture the screen, so the native inventory drawer remains above the book for both paint and input. In-page hover ignores a book node obscured by inventory. Clicking another part of the book dismisses Filters without executing that click beneath it. Caption drawing, logical icon canvases, and text baselines share one paper theme; numeric and direction choices have persistent borders and active fills. Source choices use right-aligned text and a left selection marker; checkbox selection affects only its inset X.

The page reads synchronized source mode, the original browsing limit, and source-owned local query choices. Source choices use the existing revision-checked commands and follow the server echo. Missing-limit choices change the same local value without saving preferences. Every invocation rechecks the original screen/book identity; retired actions cannot write. There is no second accepted mode, writer, or transport.

Tray nodes attach beneath the held book so they share its movement. Child dimensions compensate for the book’s base scale so tray pads, items, and colliders remain independently sized, retaining the original slot identities, server data, and item recovery. Adjacent pad edges have one book-page unit of clearance; that clearance follows book scale, while the pads themselves follow tray scale. Book size and tray size have independent mod-level factors; the gap is anchored from the cover edge so resizing the book retains the separation. The tray sits below the cover, leaving the original native slot rendering, counts, picking, and transfers in charge. No separate item painter or accepted inventory value is added. Its camera uses a dedicated FOV and target; the saved tilt and text scale retain their original owners. Drawer hover dwell is disabled on the programmatic scene definition; the native tab/pin and the saved opening preference remain authoritative. New documents default to a closed drawer.

`CookbookFilters` retains the separate re:form managed screen as the fallback for an unreviewed book implementation. This page mode is not a re:form 3D backend; dialog/popover alternatives remain separate choices.

## Forward search focus at its owner boundary

The attached book uses Diegesis's public held-pointer read and text-input request. The existing EditBox/UiTextBuffer owns query text and focus; the bridge forwards only active typing transitions, not whether a dirty field remains visible. Enter, Escape, Tab, clear, action navigation, and book retirement release the request. A private request-owner identity prevents a retired attached book from withdrawing a newer attached book's request; a different focused station is also protected. Drawing does not open keyboards or mutate the query. The public hook is inert outside a supported VR environment; forwarding it is not VR qualification.
