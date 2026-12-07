# Verification

This guide distinguishes checked source, observed game behavior, and delivered artifacts. Use [testing](testing.md) for fixture commands and ownership, [integration](integration.md) for exact inputs and runtime admission, and [publishing](publishing.md) for delivery requirements.

## Current development

The development line uses the renamed `cooking_the_book` identifiers and the frozen private provider recorded in integration. The checked target is Minecraft 1.21.1, NeoForge 21.1.265, Java 21, Cookery 1.7.0, and Diegesis beta.21. This is a local development candidate, not a public release or an installed-pack playtest.

| Check                   | Observed result and scope                                                                                                                                                                                                                                                                                                                                           |
| ----------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Required build          | Check, build, integration compilation, observer compilation, exact dependency verification, 26 loader-range checks, 78 runtime-admission checks, 305 allocation checks, and 120 book-geometry assertions pass against dev.25.                                                                                                                                       |
| Server behavior         | All 17 required GameTests pass, including acquisition recipes, matching, item conservation, lifecycle/refusals, and the six-field record schema's defaults, domains, enum, and exact-value serialization.                                                                                                                                                           |
| Managed Filters         | The actual dev.25 child screen passes all four pointer choices, Left/Right and Home/End, endpoint clamping, synchronized source readback, Back to the same book, and refusal of retired source/segment callbacks. The four segments share one horizontal native target.                                                                                             |
| Preferences             | The dev.25 writer passes invalid raw input, slider preview/Escape cancellation, Undo/Redo, Revert, all six saved values, scaled reflow, explicit SAVED/APPLIED, and immediate versus reopen consumption. Wide, invalid-input, and narrow originals show the three translated section headings.                                                                      |
| Fresh read and recovery | The dev.25 fresh reader loads the same book UUID and exact saved file, verifies the frozen runtime, and returns from focused Filters with Escape without writes. Malformed-source recovery passed on dev.24; its affected dev.25 check remains pending.                                                                                                             |
| Retained book behavior  | Dev.24 checks cover inline query editing/clear/reopen, compact square ingredient grids, concrete batch selection/favorites, inventory conservation, and both nutrition modes. Icons mode is consumed by the actual drawer across 32 loaded recipes covering all four normal/flexible wok/stockpot categories. These earlier checks remain attributed to that tuple. |
| Final delivery gates    | Clean source reconstruction, configured security, final documentation review, and the development handoff are pending. No new hosted OS build, public-only resolution, publication, or instance operation is claimed.                                                                                                                                               |

The settings checks retain the exact file, active values, book UUID, inventory, and cursor observations. A saved starting tilt or drawer preference does not replace the current scene: reopening consumes it. Text, nutrition, and the default missing limit update the active book after Save. Changing the browsing limit in Filters does not write the preferences file or manufacture a server mutation.

The provider's scoped successor qualification separately covers native stale offers, refusal/Pending outcomes, rapid keys, reflow, withdrawal/retirement, and deferred section titles. It does not substitute for the consumer checks above. Original failures are retained, including corrected fixture targeting/lookup assumptions, the consumer row-help layout correction, and the shared early-title-resolution regression.

## Limits of the evidence

Game-input checks call the actual screen's pointer, key, and character methods. They are not physical-device, spoken-audio, exhaustive clipboard/IME/Unicode, or installed-modpack qualification. Native screenshots support the surfaces actually viewed; recording-canvas checks establish draw calls and geometry, not every rendered pixel or resource pack.

Loaded-recipe checks preserve normal and flexible recipe identities, real quantities, vessel/base requirements, and spatial shortage bars. They do not certify every data pack or change Cookery's cooking, quality, or station readiness rules. The client bridge remains scoped to the reviewed Diegesis implementation; broader beta admission is not proof that a changed private renderer is supported.

Synthetic version tests establish metadata decisions, not binary compatibility. Admitted future versions remain attempts. Wrapper exit, final assertion result, and process retirement are recorded separately; this consumer observer does not export a separate native child exit code.

Earlier cache/retention observations record host-specific costs and collection behavior, not universal frame-rate or GC guarantees. Persistent limits remain nine tray slots and 512 favorite references; drawing has no inventory-write authority. Broader lifecycle, accessibility, or networking claims require their own changed checks.

## Earlier public release

[Release 0.1.2](https://github.com/inherent-design/cooking-the-book/releases/tag/v0.1.2), from source `4892681a58c1409134f4112e834566edd3e2b184`, remains the historical public artifact under the former identity. Its [main checks](https://github.com/inherent-design/cooking-the-book/actions/runs/47671168934) passed on three operating systems, and [tag promotion](https://github.com/inherent-design/cooking-the-book/actions/runs/47671502238) delivered the retained matching artifacts. Clean reconstruction, checksums, anonymous downloads, and the original tested limits are recorded in [that source's verification guide](https://github.com/inherent-design/cooking-the-book/blob/4892681a58c1409134f4112e834566edd3e2b184/docs/verification.md).

Those published bytes, identifiers, and earlier provider baseline are historical facts. They do not qualify this clean-break development build, promise old-ID migration, or establish a new public release.
