# Verification

Use this guide to distinguish observed behavior, source inspection, and permitted compatibility attempts. [Testing](testing.md) owns fixture commands; [integration](integration.md) owns exact inputs and admission; [publishing](publishing.md) owns delivery gates. A source change or passing check does not update an installed pack.

<a id="current-development"></a>

## Current source and environment

The current line uses Minecraft 1.21.1, NeoForge 21.1.265, JDK 21, Cookery 1.7.0, Diegesis beta.23, and public re:form 0.8.0. Exact artifact identities live in [the integration manifest](../gradle/integrations.json). Stable re:form versions in `[0.8.0,0.9.0)` are admitted attempts; private candidates, other prereleases, and earlier families are refused. Later admitted binaries are not additional tested builds.

The 0.2 identity is `cooking_the_book`. No migration from 0.1 item IDs or settings is provided. Within the reviewed 0.2 candidates, the item, six preference keys/defaults, tray/favorites, and saved formats are unchanged. Public release availability must be checked on [GitHub Releases](https://github.com/inherent-design/cooking-the-book/releases); local qualification alone is not delivery.

## Current beta.23 qualification

The development candidate has passed 424 geometry/implementation-guard assertions, 305 ingredient-allocation checks, 98 runtime-admission checks, and 30 loader-range checks, plus packaging and observer compilation. The actual beta.23 JAR matches its declared digest; modified guarded class bytes refuse. Native bridge, input, and preserved-book qualification is still in progress. No beta.23 gameplay or release acceptance follows from these headless results.

## Retained 0.2.0 qualification

The following results retain their original beta.21/provider snapshots; they are not fresh beta.23 observations.

| Area                      | Observed result                                                                                                                                                                                                                                                                                                                        | Scope                                                                                            |
| ------------------------- | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------ |
| Public dependency input   | Anonymous runtime, sources, POM, and both checksum manifests match the re:form public handoff. Gradle builds without a private repository property.                                                                                                                                                                                    | Public 0.8.0 bytes, not every admitted patch or provider backend.                                |
| Contracts and packaging   | 421 geometry assertions, 305 ingredient-allocation checks, 95 runtime-admission checks, and 28 loader-range checks pass. Build and observer compilation pass; 17 tooling tests cover release/security/configuration and file-driven art.                                                                                               | Synthetic version decisions and executable contracts, not gameplay or universal compatibility.   |
| Public settings readback  | A fresh JVM loads the actual dev.6 writer's saved file and book UUID, opens Settings cleanly, presents Icon row, and returns to the same book without writes. Actual public JAR version/path/hash match; wrapper exits zero in 22.35s. The original image was viewed, all three owned PIDs are absent, and desktop access is released. | Fresh saved read through public 0.8.0; the writer remains attributed to the earlier dev.6 tuple. |
| Implementation continuity | All 53 Cooking runtime classes equal the qualified dev.12 candidate. Only three unused preview-controller classes differ between its provider and public 0.8.0.                                                                                                                                                                        | Source/class comparison; no new preview is embedded in the book.                                 |
| Security                  | The configured inventory and source scans use the original exact-advisory policy and mandatory integration pins. Final release checks must record zero blocking findings and zero source secrets, with retained platform advisories visible.                                                                                           | HIGH/CRITICAL scan scope; a passing review is not a zero-vulnerability claim.                    |

Saved preferences and fixture options are restored after the checks. Wrapper outcome, assertion result, and process retirement are recorded separately; the book observer does not export a separate game-child exit code.

## Retained behavior coverage

These observations keep their original source and provider versions. They are not repeated public-provider runs. Detailed candidate history remains in [the earlier verification snapshot](https://github.com/inherent-design/cooking-the-book/blob/fcdfa1e0d4a95617fee092139c66fa527ea68de7/docs/verification.md) and retained qualification reports.

| Area                           | Recorded coverage                                                                                                                                                                                                                                                | Limit                                                                                               |
| ------------------------------ | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | --------------------------------------------------------------------------------------------------- |
| Settings editing               | The dev.6 writer passes six draft edits, invalid input, slider preview/Escape, Undo/Redo/Revert, narrow reflow, explicit SAVED/APPLIED, immediate/reopen timing, and same-book return. Its wrapper exits zero in 38.26s.                                         | Original writer tuple; fresh public readback is listed above.                                       |
| Explicit focus correction      | The rc.1 nutrition click fails after explicit focus. The provider corrects the missed reveal call; the dev.6 control is revealed at y386 and accepts Numbers → Icon row.                                                                                         | This original caller path, not every focus destination.                                             |
| Acquisition and server actions | All 17 required GameTests pass on their recorded snapshots, covering crafting pickup, exact oil/wok acquisition, item conservation/capacity, lifecycle, schema, and stale action refusal.                                                                        | Fake or embedded connections; not a new public-provider dedicated-server or installed-pack journey. |
| Paper Filters                  | The original collider failure is reproduced, then all 54 sampled corners/edges/centers pass at GUI scales 2 and 4 with one accepted revision per click. Other checks cover source echoes, limit controls, outside dismissal, drawer restoration, and retirement. | Actual beta.21 screen methods; not physical devices or every resolution.                            |
| Book display and input         | Recorded cases cover wrapped lists, inline query editing/clear/reopen, square ingredient cells, concrete batch selection/favorites, both nutrition modes, and 32 loaded recipes across four cooking categories.                                                  | Selected game/canvas captures, not every recipe, language, or resource pack.                        |
| Recovery                       | Earlier malformed-source checks retain diagnostics, preserve an unchanged failed Retry, repair into the same owner/editor, and avoid a duplicate item return.                                                                                                    | Earlier tested tuple; repair fixtures and product fixes remain distinct.                            |
| Narration                      | Earlier Off/Chat/System/All checks cover Read visibility, speech-engine gating, Shift-Tab discovery, label narration requests, and stale-focus removal.                                                                                                          | No spoken-audio or complete narration-only browsing qualification.                                  |

The first dev.6 writer stopped at slider preview before reaching nutrition. The subsequent run passes unchanged assertions with passive diagnostics: active game window, current focused widget, handled press/drag, and a 109% proposal before cancellation. The first run lacked those facts, so its cause remains unassigned. It is retained alongside the rc.1 failure; neither an invented cause nor relaxed assertion is used to close it.

## Documentation and interface review

The final review reconstructs three tasks: first-player discovery, saved-preference/recovery use, and contributor build/art/test/delivery. Prior source knowledge makes these source-backed reconstructions, not independent novice studies. README completes the first success; usage, integration, development/testing, architecture/reference, and publishing own deeper task branches.

Public build commands, metadata/guard, action captions, defaults, and save/reopen timing are reconciled with source. The complete six-field repair document and the recipe-inspection helper are backed by executable probes. Formatter, local links/anchors, project metadata/resources, tooling tests, and workflow syntax are checked separately from graphical behavior. Deliberate short feedback, silent stale refusals, and file-driven artwork remain intact; no new renderer, storage owner, or localization system accompanies the editorial review.

## Shared workflow adoption

[`mod-workflows.json`](../mod-workflows.json) pins [mc-mod-workflows 0.2.1](https://github.com/inherent-design/mc-mod-workflows/releases/tag/v0.2.1). All three wrappers are generated from that source. Renovate inherits the matching preset while retaining the local schedule, no-automerge rule, NeoForge family policy, and integration ID/digest review. Provider uploads remain disabled.

The committed local maintenance check passes its Unix build, artifact validation, 17 caller tooling tests, and wrapper comparison. Docs and actionlint pass separately. The initial dirty-source run correctly refuses release eligibility. These executions use Darwin arm64, Java 21, and Python 3.15.2; a selected runner label does not establish hosted Intel macOS or Windows coverage. Renovate configuration was inspected, but live App/bot behavior was not tested. Exact-source hosted checks remain a separate release gate.

## Limits of the evidence

- Screen checks invoke pointer, key, and character methods. Physical devices, spoken audio, exhaustive clipboard/IME/Unicode, and installed-modpack behavior need separate checks.
- Beta.22's relevant book/node/ray/overlay implementation matches beta.21 by source/byte comparison. This is not a beta.22 gameplay, persistence, or networking run. The optional bridge disables unchecked private injections for other implementations.
- Suggestions retain original recipe IDs, quantities, and base/vessel requirements. They do not certify station contents or alter Cookery quality. Arbitrary data packs and future admitted versions are not implicitly tested.
- Collection/cache observations are host-specific, not universal frame-rate, memory, or GC guarantees.
- The feedback renderer retains the former toolbar coordinates, so short action feedback can appear at the top-left. No repositioning was selected. Stale-action feedback is silent; its refusal code and authority checks remain.
- Clean reconstruction, hosted builds, security, public downloads, installation, and gameplay prove different things. A historical gate does not certify changed bytes.
