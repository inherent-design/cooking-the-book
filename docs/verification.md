# Verification

Use this guide to distinguish observed behavior, source inspection, and admitted compatibility attempts. [Testing](testing.md) owns fixture commands, [integration](integration.md) owns exact inputs and admission, and [publishing](publishing.md) owns delivery gates. A passing build does not update an installed pack.

<a id="current-development"></a>

## Current source and environment

The 0.3.2 source uses Minecraft 1.21.1, NeoForge 21.1.268, Java 21, Cookery 1.7.0, Diegesis beta.28, and public re:form 0.9.1. [The integration manifest](../gradle/integrations.json) binds exact artifacts and public provenance. Runtime admission remains `[0.9.1,0.10.0)` for re:form; private candidates and prereleases refuse. Other admitted binaries are attempts, not additional tested builds.

The standard book scale is 0.918, 85% of the preceding 1.08. The standard tray scale is 0.40106304, 140% of the preceding 0.2864736. Both settings still default to 100%. The prior fixed depth reference is retained so changing the tray standard does not reset its cover-relative placement. Adjacent pad edges have one book-page unit of clearance, using the actual sixteen-unit block visual extent. Numeric segments are vertically centered for the default font.

All nine preference fields, their stored values, schema 2, item identity, and server operations remain unchanged. Existing percentages use the recalibrated standards. The [player guide](usage.md#move-or-enlarge-the-book) explains the update and approximate earlier default sizes. View settings continue to apply when the book reopens.

## Affected native checks

| Checked snapshot              | Observed result                                                                                                                                                                                                                                           | Scope                                                                                                    |
| ----------------------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | -------------------------------------------------------------------------------------------------------- |
| 0.3.2-dev.1 geometry          | 289 assertions across 1920×1080 and 2560×1440, gameplay FOV 70/90, requested GUI scale 5. Page, Filters, and all nine tray targets stay visible. Adjacent pad edges have the declared clearance. Five actual eggs transfer and Return all conserves them. | Packaged userdev bytes; effective GUI scale is 4/5. Default view, not every custom percentage or pack.   |
| 0.3.2-dev.2 numeric alignment | 174 affected 1080p assertions pass. The original Filters capture was inspected with the 0–3 numerals centered vertically.                                                                                                                                 | Its only production-class difference from dev.1 is BookExtension.class; geometry is unchanged.           |
| Stable 0.3.2                  | All 68 production classes match qualified dev.2. Metadata changes to the stable version, and one help sentence clarifies that Tray size resizes items and pads.                                                                                           | This is class/resource comparison; the final original settings Save/reopen check is recorded separately. |

The original framing attempt stopped at an obsolete 1.08/0.2864736 observer expectation. Updating those expected standards did not repair or change the frozen product. All owned automated clients and desktop grants retired before readback. The hands-on review used the same dev.2 bytes without an observer or shutdown timer and later closed normally; its world and preferences were preserved. Launching it is not a claim of user acceptance.

The stable 0.3.2 compact settings journey passes at 1920×1080/effective GUI scale 4. It rejects invalid size input without writing, saves Book size 90%, Tray size 110%, and Tray gap 8 through the original owner, preserves the active scene, and consumes those values on reopening. The measured reopened book scale is 0.8262 and tray item size 0.79410475. Book/inventory state is conserved; the size and reopened-book originals were inspected. This is same-process Save/reopen, not a new crash, fresh-process, or remote-server matrix.

## Common behavior and build checks

The current required build passes 897 headless assertions: 424 geometry/guard, 305 allocation, 32 query-order, 110 raw-version admission, and 26 loader-range checks. Packaging and observer compilation pass. All 17 server GameTests pass, covering book/bowl crafting, exact wok acquisition, matching, conservation, lifecycle, refusal/capacity, schema bounds, and the declared six-field upgrade. Browsing does not cook or consume ingredients.

The three declared provider runtimes download anonymously and match their pin digests and ZIP CRCs. This checks the ordinary public input route without a private repository; it is not an installed-modpack run or a cold dependency-cache claim. Build and runtime ranges remain distinct. Dependencies are not bundled.

Inventory authority, recipe/query rules, favorites, search, nutrition, effect facts, settings serialization/history, artwork, and implementation admission retain their prior contracts. The changed production classes since 0.3.1 are the scene calibration class and its ViewShape record, plus numeric-segment drawing. The item texture and all artist sources remain unchanged. The build packages the current files without a pixel-approval registry.

## Documentation and operational consistency

This pass inventories maintained guides, source families, metadata, examples, resources, generators, and delivery inputs. It follows the current project prompts and applicable Cooking, Styled, Compat, and Skyweave consistency guidance. Sibling resource-reload workflows and multi-mod navigation are not imported into this cookbook.

Three source-informed reconstructed journeys cover a new player installing/crafting/browsing, a returning player updating saved percentages, and a contributor/operator building and delivering exact bytes. Public provider downloads, actual book input, and server crafting tests support specific milestones; this is not an independent first-time-user study. The README keeps its first-success journey complete, and deeper guides own their detailed contracts.

Supported corrections clarify the changed size standards, separate cover gap from slot clearance, retain the settings tree's nine fields, remove obsolete private-Maven instructions, and restore linked verification anchors. Routine player help stays short, with selected action feedback and machine identities preserved. The documentation example, tooling, formatting, links/anchors, and generated-wrapper checks are checked before the source commit.

Shared automation remains mc-mod-workflows 0.2.3 with exact-advisory and required-provider inventory policy. Exact-source Main checks, configured security, clean reconstruction, checked runner bytes, draft inspection, and anonymous publication readback are separate release gates under [publishing](publishing.md). Their final identities and results belong to the public release handoff. Providers remain disabled here; delivery is GitHub-only.

## Earlier evidence

- [0.3.1 verification](https://github.com/inherent-design/cooking-the-book/blob/v0.3.1/docs/verification.md) retains right-page Filters, view settings/history, effect alignment, public re:form 0.9.1, original save/reopen, and earlier runtime checks.
- [0.3.0 verification](https://github.com/inherent-design/cooking-the-book/blob/v0.3.0/docs/verification.md) retains query/effect, search, batch, artwork, and public re:form 0.9.0 results.
- [0.2.1 verification](https://github.com/inherent-design/cooking-the-book/blob/v0.2.1/docs/verification.md) retains beta.23 preserved-state readers and loopback transport checks.
- [0.2.0 verification](https://github.com/inherent-design/cooking-the-book/blob/v0.2.0/docs/verification.md) retains the renamed identity and initial public-provider qualification.

Original negatives and captures remain retained with their corrections. Earlier 0.1 Stock-Aid books/settings are not migrated. A prior successful check does not certify changed source or every admitted dependency.

<a id="limits-of-the-evidence"></a>

## Limits

- Native checks invoke actual screen pointer, key, and character methods. Physical devices, spoken narration, exhaustive clipboard/IME/Unicode, VR, and every language, resource pack, or font are untested. The numeral adjustment is checked with the supplied default font.
- Default views and selected saved values are exercised. Extreme custom sizes can leave the screen; use the mod's configuration entry to reduce them. There is no claim that every combination fits every resolution.
- Very long effect tooltips can extend beyond the screen. Full components remain available to keyboard narration; spoken output and tooltip scrolling are not verified.
- The optional Diegesis bridge requires exact reviewed implementations and attached-book opt-in. Later admitted betas are attempts; unreviewed implementations fall back to native layout.
- The previously inspected Diegesis EMF timer issue is a bytecode/arithmetic finding, not a reproduced player-animation failure. No Cooking-side animation fix or EMF compatibility claim is included.
- Short feedback retains its existing toolbar coordinates. Stale-action feedback remains silent while refusal codes and authority checks stay intact.
- No personal instance, modpack, or world rollout is part of this release. Source integration, local interaction, hosted builds, security, downloads, installation, and gameplay establish different things.
