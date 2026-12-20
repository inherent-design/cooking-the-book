# Verification

Use this guide to distinguish observed behavior, source inspection, and admitted compatibility attempts. [Testing](testing.md) owns fixture commands, [integration](integration.md) owns exact inputs and admission, and [publishing](publishing.md) owns delivery gates. A passing build does not update an installed pack.

## Current source and environment

The 0.3.1 source uses Minecraft 1.21.1, NeoForge 21.1.268, Java 21, Cookery 1.7.0, Diegesis beta.28, and public re:form 0.9.1. [The integration manifest](../gradle/integrations.json) binds exact artifacts and public provenance. Runtime admission requires stable re:form `[0.9.1,0.10.0)` and refuses private candidates, prereleases, 0.9.0, and earlier families. Other admitted binaries are attempts, not additional tested builds.

The local required build passes 897 headless assertions: 424 geometry/guard, 305 allocation, 32 query-order, 110 raw-version admission, and 26 loader-range checks. It also compiles the native observers and packages runtime/source JARs. Eighteen tooling tests pass. The first run retained an obsolete loader-test expectation for 0.9.0; correcting that expectation did not change provider bytes or weaken the selected floor. Hosted checks, configured security, clean reconstruction, and public delivery are separate promotion gates under the publishing contract. Their exact source and artifact receipts belong to the release handoff.

## Book, Filters, and settings

Filters replaces the right recipe page. Book size, Tray size, and Tray gap are independent mod settings; all three and Starting tilt apply when the book is reopened. Text size and nutrition retain their immediate timing. The standard book scale is 1.08 at 100%, and the default tray gap is 12. Schema 2 upgrades valid six-field schema-1 preferences through the original re:form owner, preserving all six values and adding only Book size 100%, Tray size 100%, and Tray gap 12. Invalid input is not silently defaulted. Existing 0.2/0.3 book identities, tray items, and favorites are retained; the old 0.1 Stock-Aid identity is not migrated.

The preceding private review exercises the same public re:form shipping classes: all 1,804 class entries match the downloaded public 0.9.1 runtime exactly. The original public-0.9.0 case reproduces the numeric slider wrapping below its input at 1920×1080, requested GUI scale 5 (effective 4). With the correction, all five original numeric controls share one row for Book size, Tray size, and Tray gap, with usable widths and no intersections. The original owner rejects invalid input without writing, saves valid values, leaves the open scene unchanged, and consumes them on reopening with conserved book/inventory state. Captures of the fitted size and gap rows were inspected. This is affected NeoForge 1.21.1 evidence; the provider's other targets are not a Cooking native matrix.

Earlier geometry checks cover 1080p/1440p, gameplay FOV 70/90, and requested GUI scale 5 (effective 4/5). All nine tray targets are hit; five eggs transfer and Return all conserves the stack. The drawer can overlap the book and starts closed. A loaded-font recording check reproduces the effect-row alignment failure before the fix and passes afterward for single-line and wrapped names. Pointer and keyboard effect tooltips, overflow, and same-book reopening are exercised. Corrected test-controller timing and diagnostic changes are retained separately from product repairs.

The public-tuple book journey passes 334 UI/state assertions and 13 effect-data assertions across the reviewed viewports. The final compact-settings journey passes the original row bounds, invalid/no-write, Save and apply, unchanged active scene, and reopen assertions on public 0.9.1. Its three five-part numeric rows share one Y coordinate at 1080p/effective scale 4. Original Filters, effect-row, compact-size, and reopened-book captures were inspected. After the full query run, one historical-default correction changes only CookbookSettings.class; the final compact journey and all 17 GameTests cover that corrected product. All owned processes and desktop access retire normally. An earlier native launch stopped before the game because the isolated scanner lock still named the private provider; a targeted lock update corrected the fixture without changing product bytes. These automated screen-method checks do not establish physical-device input, spoken output, or installed-modpack acceptance.

## Recipes, data, and artwork

The schema-bearing review passes all 17 server GameTests. They cover book acquisition, matching, item conservation, lifecycle, request refusals, preference bounds, and the declared upgrade. The final public-tuple rerun also passes all 17 required tests, including the retained prior-schema default and explicit six-value upgrade. Browsing neither cooks nor consumes ingredients; quality, heating, stirring, and output remain Cookery's responsibility.

The previous query release tests ready and near matches, four cooking categories, sorting/ties/unknown values, flex filtering, concrete batch selection/favorites, and session-only query choices. Effect facts use the actual output stack and native effect components. An exact nine-member batch selection and favorite survive filter changes and close/reopen. Search retains typed text through sort/filter changes, caret edits, resize, and retirement; clearing restores the initial ranking. These results do not certify arbitrary data packs or eating/consumption effects.

The current artist-selected 16×16 `assets/items/cookbook.png` is packaged unchanged into runtime and source JARs. Its editable source stays adjacent. Twenty book-control/query exports use transparent artist-owned layers; the sheet background is review-only. Packaging checks accept ordinary file edits without artwork registries or pixel-approval manifests. Optional blank logo/header masters are 1024×1024 and 2048×512 OpenPencil/Figma documents; no finished logo/header PNG is present. Saved-file parsing is not an independent Figma application round trip.

## Documentation and operational review

The consistency review compares maintained guides, metadata, source, and original UI terms against player, contributor, and release tasks. The README completes install → craft/open → find → inspect → favorite → recover without a mandatory documentation detour. Deeper guides own controls, architecture, exact dependencies, commands, testing, and delivery. These are source-informed reconstructed journeys, not independent first-time-user studies.

Compat's relevant practices are adapted to this single-mod document: Client → feature, independent settings, stable routine labels/help, readable native numeric controls, and one draft/history/save owner. Its multi-mod catalog and rejected parallel single-page browser are not copied. The review also corrects the default-gap repair example, removes unused private text-layout/icon helpers, distinguishes fixed scene calibration from authored defaults, and preserves selected feedback strings and refusal codes. The Java inspection example compiles from the maintained guide against the selected development classpath. Formatting, local links, project checks, workflow syntax, and generated-wrapper comparison pass.

Shared automation remains mc-mod-workflows 0.2.3 with strict exact-advisory and required-provider inventory checks. It includes the scheduled-security schema correction and Windows bootstrap fix. A manual/push success is not evidence that a later weekly timer event ran. Providers remain disabled for this repository; GitHub-only delivery is selected.

## Earlier release evidence

- [0.3.0 verification](https://github.com/inherent-design/cooking-the-book/blob/v0.3.0/docs/verification.md) retains query/effect, search, batch, artwork, public re:form 0.9.0, three-OS, and configured-security results at their original snapshot.
- [0.2.1 verification](https://github.com/inherent-design/cooking-the-book/blob/v0.2.1/docs/verification.md) retains the beta.23 book, preserved-state reader, settings, and loopback transport checks.
- [0.2.0 verification](https://github.com/inherent-design/cooking-the-book/blob/v0.2.0/docs/verification.md) retains the initial renamed identity and public-provider qualification.

Original negatives, raw reports, and selected captures remain retained with their corrections. Their existence does not certify changed source. Release notes and GitHub assets establish delivery only after exact-source promotion and anonymous readback.

## Limits

- Native checks invoke actual screen pointer, key, and character methods. Physical devices, spoken narration, exhaustive clipboard/IME/Unicode, VR, every theme, language, and resource pack are not qualified.
- A very long native tooltip can extend beyond the screen. Full components remain available to keyboard narration, but tooltip scrolling and spoken output are not verified.
- The optional Diegesis bridge requires exact reviewed implementation tuples and attached-book opt-in. Unreviewed implementations fall back to native layout; later admitted betas are not implicitly tested.
- The previously inspected Diegesis beta.25/beta.27 EMF timer overflow is a bytecode/arithmetic finding, not a reproduced player-animation failure. No Cooking-side animation repair or EMF compatibility claim is included.
- Feedback retains its existing toolbar coordinates, which can place short messages at the top-left. Stale-action feedback stays silent while its refusal code and authority checks remain.
- Loopback networking, local geometry, resource-manager loading, clean reconstruction, hosted builds, security, public downloads, installation, and gameplay establish different things. No personal instance or world is changed by release preparation.
