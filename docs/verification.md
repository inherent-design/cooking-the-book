# Verification

This guide records observed coverage and its limits. Use [testing](testing.md) for commands and fixture ownership, [integration](integration.md) for exact dependencies and runtime admission, and [publishing](publishing.md) for delivery requirements. Building, viewing a screenshot, and playtesting an installed pack establish different facts.

## Current alpha development

The development source passes the required build and 17 server GameTests, including the new record schema, six defaults and keys, enum nutrition, exact non-preset round-trip, and invalid-domain refusals. Loader-envelope, early-guard, allocation, and book-geometry checks pass. The scanner inventory was deliberately refreshed for the exact private provider input.

An actual writer and fresh JVM reader pass the managed Filters row, synchronized source change, Back to the same book, retired callback refusal, slider preview and Escape cancellation, invalid raw input, Undo/Redo, all six saved values, and scaled reflow. Save reports SAVED/APPLIED. Immediate values update the book; captured tilt and drawer values change on reopening. Revert discards an unsaved edit without writing or applying. The independent reader's book UUID matches the writer, and its saved file stays byte-identical. Book identity, inventory, and cursor checks pass. These are development screen-input methods, not physical-device or installed-pack acceptance.

Two shared composition findings remain open: a horizontal choice row has no declared Left/Right/Home/End selection binding, and an early-authored section title captures an untranslated fallback. The provider owner is preparing a narrow successor; no fix or successor qualification is claimed yet. Malformed-source recovery also passes through the same owner: failed Retry retains bytes, explicit repair recovers without defaults or a second editor, and tray recovery conserves items. Inline search passes live edits, retained query, clear, original matching, and reopen. Layout checks pass in both nutrition modes. The saved Icons mode is consumed by the actual book across 32 loaded recipes in all four categories; icon quantities, exact nutrition tooltips, square cells, footer clearance, and unchanged book state are checked. Concrete batch selection remains open, its favorite stores the correct recipe ID, and selection survives reopening. Final clean reconstruction and security remain pending for this development delivery.

Original failed attempts remain retained. The first test added half a button size to coordinates already defined as centers. Later controls exposed per-action help shifting button baselines, then test assumptions about a detached overlay and value-only slider captions. The consumer row layout was corrected; test lookup corrections do not establish provider repairs. No public development release, modpack installation, or personal-instance change is claimed.

## Checked build and delivery

The 0.2 alpha identity migration is complete, and the development branch adopts the reviewed private re:form0.7 candidate. Results below describe the immutable legacy 0.1.2 release, whose artifact names and mod IDs remain historical facts. They do not qualify the renamed development product or its planned re:form 0.7 adoption.

[Release 0.1.2](https://github.com/inherent-design/cooking-the-book/releases/tag/v0.1.2) is public, from source `4892681a58c1409134f4112e834566edd3e2b184`. Its [main checks](https://github.com/inherent-design/cooking-the-book/actions/runs/47671168934) passed on Linux, Windows, and macOS, including documentation and configured security. The [tag promotion](https://github.com/inherent-design/cooking-the-book/actions/runs/47671502238) used those retained artifacts without rebuilding. Both JARs reproduced from a fresh Git archive; all six hosted JARs matched that runtime/source pair. Anonymous release metadata, both downloads, and SHA256SUMS were verified after publication. The public handoff was sent for modpack integration; that is not an installed-pack gameplay result.

The tested baseline is Minecraft 1.21.1, NeoForge 21.1.265, Cookery 1.7.0, Diegesis beta.21, and re:form 0.6.0. Admitted later versions are compatibility attempts, not additional tested binaries.

| Check                         | Observed scope                                                                                                                                                                                                                                                                                                                                                          |
| ----------------------------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Acquisition and server logic  | Sixteen required GameTests pass. Vanilla output pickup consumes one book and bowl; wrong, missing, and extra ingredients are refused. Recipe-book unlock data loads. The original oiled, heated, stirred wok produces one unmodified cookbook. Acquisition stays loaded but is excluded from suggestions and favorite admission. Existing server book checks also pass. |
| Final client layout           | The translated item name is **Cooking: The Book**. The actual drawer is checked for 32 recipes across all four categories, 64 shortage positions, and eight bases using the real 72×96 page and initialized font. Ingredient cells are square; Vessel/Base gutters remain reserved without an icon.                                                                     |
| Actual hovers                 | A wrapped recipe title has no redundant tooltip. Ingredient hover contains its name and alternatives. The original tooltip screenshot was inspected; bright missing-position bars have no number overlay.                                                                                                                                                               |
| Batch selection               | A retained 19-step check on `0.1.2-dev.18`, whose batch UI source carries into the release, selects one- and nine-unit recipes, keeps the choices open, uses the back arrow and blank-space return, and preserves the concrete favorite and same-book reopen selection. This was not a second batch run on the final release.                                           |
| Contract checks               | 26 loader-range, 78 runtime-admission, 305 ingredient-allocation, and 120 book-geometry/implementation-guard checks pass. Synthetic versions and a mutated-class refusal do not establish compatibility with arbitrary newer binaries or other mods' transformations.                                                                                                   |
| Tooling and artwork packaging | Eleven Python tests, documentation/link checks, and workflow syntax checks pass. Optional-logo absence, addition, replacement, and removal are checked against current files. These checks do not freeze an artist's pixels or certify a new in-game theme.                                                                                                             |
| Security                      | The fresh local review resolves 90 packages, retains twelve disclosed provided-runtime findings, and reports zero blocking findings and source secrets under the configured policy. Hosted security also passes. This is not a zero-vulnerability result or an evergreen review; each delivery needs its actual scan.                                                   |

The final numeric-layout fixture explicitly enables nutrition numbers. Its first attempt retained icon-row mode from a human review and failed the numeric-display assertion; correcting that fixture setting was not a product repair. Both native processes retired, and all 45 saved review world/config/options files were restored exactly.

The cookbook Aseprite palette has 66 named reference swatches, preserves the artist's existing colors and drawing/layer chunks, and reopens in Aseprite. It is an authoring aid, not a live book retexture or theme API. Artwork paths and export behavior belong in [development](development.md#export-and-wire-artwork).

## Native book sessions and persistence

Earlier integrated writer/fresh-JVM journeys transfer five eggs into the tray and back once, preserve the book UUID and item components, and retain source/favorite data across ordinary saves. A recipe/tag reload removes one recipe, preserves its unavailable favorite with an explanation, and allows explicit removal before restoring the original pack.

A loopback dedicated-server writer and fresh client reconnect exercise the actual network path without reseeding. Book identity/data, five named tray eggs, source, and favorite match the logout snapshot; Return all restores the eggs once. Disconnects leave no active held station or locked slot. The server saves/stops normally, both client wrappers pass, and the test port and owned processes retire. This does not cover authenticated internet connections, abrupt loss, dedicated-server restart durability, or an installed-pack session. These earlier network journeys were not repeated for the acquisition-only server change.

Server book checks use original Diegesis operations with embedded test connections. They cover normal/flex matching, quantities and overlapping requirements, vessel/base allocation, Auto/manual sources, revision refusal, favorite limits/removal, capacity refusal, component-preserving transfers, held-slot locking, logout/replacement, death drops, and dimension transition. Browsing never consumes stock or starts cooking. Fake/embedded connections are not graphical or internet tests.

## Settings, errors, and recovery

Earlier checks use the single re:form preferences owner. Invalid raw input does not write or publish; staging does not apply early. Explicit Save produces the reported saved/application outcome, effective values agree with JSON, and a fresh JVM reads them. Older preference files receive absent-field defaults without resetting their other values.

Tilt save/close/reopen controls cover 0, 90, and 42 degrees. A live session retains its original base; reopening uses the saved negative-X tilt with the original animation and unchanged tray. Live tilt is not added by the book extension. Diegesis's existing move/resize/reset remains the size-control path.

Malformed JSON publishes no replacement preferences. Return all remains available; failed Retry preserves the malformed bytes. Explicit repair of the owned fixture followed by Retry recovers the same workflow, clears its obsolete error notice, and returns to the original book. Controlled repair is not an automatic repair or Save. Fixture preferences are restored after process retirement.

## Interface and input

Earlier maintenance checks cover justified missing-ingredient buttons, keyboard endpoints, pointer/focus tooltip separation, narrow filter reflow, settings return, and stable item state. Later page-control journeys cover Search entry/caret editing, no-match results, retained query, re-editing, clear/collapse, Close/reopen, and restored ranking. Passive corner hover leaves the resize lift at zero; a separate 570×320 scaled-viewport check enters and releases the original resize hold. These are development-client input-method checks, not physical OS-device or installed-pack tests.

Numeric gains round to one decimal; tiny positive saturation remains nonzero. The optional proportional row retains full/half and fractional silhouettes, uncapped tooltip values, and unavailable-data handling. Recording-canvas assertions check calls and geometry, not every rendered pixel.

The same measured left-list layout supplies wrapping, painted positions, hit testing, paging, and selection restoration. Pathological names/notes are bounded with ellipsis and full hover text. Geometry controls and actual loaded names cover the chosen layout; arbitrary translated text, every scale/resource pack, and every future data pack are not certified.

Narration content is inspected, not audio output. Search uses Minecraft's text engine and re:form's public text-buffer contract; it is not a re:form 3D renderer. Exhaustive clipboard, IME, Unicode, assistive-device, and physical mouse/keyboard combinations remain untested.

## Cost and retention

Earlier loaded-index checks cover 375 recipes, independent allocation, cached unchanged publications, 256 refreshes, and 4,096 page reads. They record host-specific costs, not frame-rate or universal timing promises. One eight-reopen control retains bounded memory keys and observes retired source collection after an explicit GC request; collection timing is not guaranteed.

Persistent book data remains bounded by nine ordinary tray slots and 512 favorite references. Drawing does not scan the recipe manager or change inventory. The client-only bridge has no server action, serializer, cooking, or transfer authority. Existing persistence evidence must not be extended to a changed protocol or schema without new checks.

## Historical evidence

[Initial release 0.1.0](https://github.com/inherent-design/cooking-the-book/releases/tag/v0.1.0) and [maintenance release 0.1.1](https://github.com/inherent-design/cooking-the-book/releases/tag/v0.1.1) retain their own source and delivery evidence. Detailed [pre-publication notes at the 0.1.2 tag](https://github.com/inherent-design/cooking-the-book/blob/v0.1.2/docs/verification.md) preserve candidate counts, original negatives, controller corrections, screenshots, and the distinction between tested and carried source. Their candidate/pending labels describe that earlier stage, not the release's current availability.

Original failures remain attributable, including unwanted batch closure, incorrect grouped hover text, a tooltip obscuring Search, and observer input/frame-timing mistakes. The trial shortage-number overlay was replaced by spatial bars; it is not part of the released presentation. Exact source/artifact identities and raw reports remain with their historical handoffs. This documentation follow-up adds no new runtime test, artifact, installation, or gameplay claim.
