# Test Cooking: The Book

Use [development](development.md#build-from-source) for ordinary build checks and [verification](verification.md) for observed coverage. This guide owns the specialized procedures. Test sources and the `cooking_the_book_tests` mod are excluded from distributed JARs.

## Choose a check

| Task                                              | Purpose                                                | Boundary                                                                  |
| ------------------------------------------------- | ------------------------------------------------------ | ------------------------------------------------------------------------- |
| `verifyDependencyRanges`                          | Coarse metadata behavior through Maven's parser.       | Synthetic versions, not new binary compatibility.                         |
| `verifyRuntimeAdmission`                          | Provider-specific acceptance and refusal.              | Metadata decisions, not installed-byte or gameplay proof.                 |
| `compileIntegrationContractJava`                  | Compile the provider API seam.                         | Does not open a screen or exercise an effect.                             |
| `runAdmissionData`                                | Load the selected tuple through the data entry point.  | Startup only; generated data goes to `build/admission-data`.              |
| `runGameTestServer`                               | Exercise acquisition, matching, and server book logic. | Not graphical input or real networking.                                   |
| `runNativeClient`                                 | Exercise an owned singleplayer book/settings fixture.  | Can replace inventory and preferences; requires a graphical desktop.      |
| `runNativeRemoteServer` / `runNativeRemoteClient` | Exercise the book over actual loopback transport.      | Owned offline profile, not public-server authentication or pack playtest. |

Compile the observers with `./gradlew compileNativeTestJava`. Do not infer a passing assertion from a normal process exit: read the final report and, for server tests, the actual required-test count. Record source, exact dependencies, commands, outcomes, and omissions.

## Run server checks

These include actual crafting output pickup and book/bowl consumption, exact wok matching and oil/heat/stir/collection behavior, recipe-book unlock data, and exclusion of acquisition from meal suggestions. The remaining checks exercise item conservation, book lifecycle, sources, and request refusals using fake or embedded connections.

From the repository root:

```sh
./gradlew --no-daemon --max-workers=2 runGameTestServer
```

The task uses `runs/book-tests` and an owned generated world. It exercises original station operations, quantities/matching, item components, refusal/capacity, and server lifecycle. The catalog-cost case records an observation without imposing a universal timing threshold. Preserve a failing source/report before changing an observer or expectation.

## Prepare a graphical fixture

Use only the owned `runs/book-tests` directory for `runNativeClient`. Its QuickPlay target is `world` under `runs/book-tests/saves/world`. If preparing that from the server-test world, wait for every writer to stop, inspect the directories, and move only the owned world without overwriting a destination. Preserve previous accepted data before selecting a fresh fixture.

Configure that fixture's first-run options deliberately. Recorded journeys use `onboardAccessibility:false`, `pauseOnLostFocus:false`, and GUI scale 2; some observers also use exact-beta private fields and recorded pointer coordinates. Inspect the selected scenario source and match its window/layout prerequisites before launch. A changed observation API or coordinate is not automatically a product failure.

Select an unused report directory, then run:

```sh
./gradlew --no-daemon --max-workers=2   -PcookingTheBookNativeReport="$PWD/.cache/native-review/writer" runNativeClient
```

The default writer clears and prepares the test inventory. Its final report must show success. After normal world save and full process retirement, a separate invocation with `-PcookingTheBookNativeReader=true` and a different report directory reads that saved book instead of recreating it.

The observer refuses an existing `report.json`. A `stop-request` file in its report directory requests a stop; the observer also has an elapsed-time guard after it loads. Use an external deadline/resource guard for the whole command, including startup. Coordinate shared desktop access, stop on withdrawal, and release access promptly after the process retires. Keep wrapper outcome, native PID, and assertion result distinct; do not invent an unexported child exit code.

## Select a client scenario

Pass `-PcookingTheBookNativeScenario=<name>` to `runNativeClient`, with the private repository configured as described in development. All scenarios use the same owned-world/report rules unless noted.

Use `paperFilters` for the current Diegesis paper and its original source/limit commands. `adoptionWriter` / `adoptionReader` retain the earlier managed-child assumptions; they are not current default-filter observers. The older `settings*`, `toolbar`, `menus`, `nutrition*`, `keyboard`, and `extension` observers retain historical control assumptions; compilation does not qualify them for the current settings UI. The unchanged book-specific scenarios remain separate affected checks.

| Name                                | What it exercises                                                                                                                                                                                                      | Required preparation or limit                                                                                                                                 |
| ----------------------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| `adoptionWriter`                    | Earlier dev.1 managed Filters, four pointer choices and directional endpoints, original source dispatch/retirement, slider cancellation, invalid input, Undo/Redo, six preferences, explicit Save, reflow, and reopen. | Begin with the current six-field defaults. Retain its actual saved file and book for the reader.                                                              |
| `adoptionReader`                    | Fresh JVM consumes the writer's saved preferences and original held book, then returns from focused Filters with Escape.                                                                                               | Do not reseed or rewrite its preferences or player data.                                                                                                      |
| `narration`                         | Native Off/Chat/System/All visibility, same-book status changes, existing Shift-Tab discovery, stale focus removal, stable other controls, and exact book/item conservation.                                           | Restores the original narrator setting. Actual speech backend availability is recorded; spoken audio and a complete narration-only journey are not certified. |
| `paperFilters`                      | Page-plane paper, projected source/limit clicks, original server echo, keyboard endpoints, GUI scale 4, dismissal, drawer restoration, stale actions, and item/file conservation.                                      | Uses the owned test world and six-field defaults; source commands intentionally change held-book source/revision NBT.                                         |
| `inlineSearch`                      | Attached bookmark/field input, live matching, retained query, clear, corner hover, and close/reopen.                                                                                                                   | Uses original screen pointer/key/character methods; not OS input.                                                                                             |
| `extension`                         | Projected page actions, conditional favorite, original filter modal/keyboard, narrator action, Settings return, measured row/paging, explicit Close, and same-book reopen.                                             | Uses the reviewed bridge and actual root-screen methods, not OS-device automation.                                                                            |
| `batches`                           | Native grouped variant card, exact nine-unit member, concrete favorite, and selection after same-book reopen.                                                                                                          | Uses the actual loaded recipe manager and original native selection.                                                                                          |
| `book` (default)                    | Inventory/tray transfer, Auto/manual sources, favorite, Settings return, close/reopen, Return all, and stock for saved reopen.                                                                                         | Fresh fixture inventory is prepared by the observer.                                                                                                          |
| `settingsWriter` / `settingsReader` | Invalid/staged/saved preferences and a fresh-process read.                                                                                                                                                             | Run writer before reader and retain its saved file.                                                                                                           |
| `memory` / `memoryOff`              | Pointer selection and session-local reopening with remembered selection on/off.                                                                                                                                        | Prepare the matching preference; this is not cross-JVM selection persistence.                                                                                 |
| `keyboard`                          | Reverse/forward Tab, Settings return, focus/reflow, drawer Escape and book reopen.                                                                                                                                     | Does not certify all keyboard paths or audio.                                                                                                                 |
| `order`                             | Recipe-row order before and after original tray transfer.                                                                                                                                                              | Uses loaded stock and native projection.                                                                                                                      |
| `search`                            | Pointer entry, query edits/no-match/clear, paging and reopen.                                                                                                                                                          | Does not certify OS typing, clipboard, IME, or all Unicode edits.                                                                                             |
| `toolbar`                           | Direct icons, justified filter choices, pointer/keyboard tooltips, detail/nutrition projection, narrow bounds, and tilt save/reopen at 0, 90, and 42.                                                                  | Starts from a four-field preferences file; input uses native screen methods, not OS-device input.                                                             |
| `nutrition` / `nutritionReader`     | Numeric-default and optional-row controls, staged/save/application, close/reopen, and fresh-JVM mode loading.                                                                                                          | Writer starts from a legacy preferences file, saves row mode; reader consumes that actual file, then restores the numeric default through the settings UI.    |
| `menus`                             | Alias to `toolbar`.                                                                                                                                                                                                    | Does not rerun the older menu/base/vessel observer.                                                                                                           |
| `layout`                            | Original loaded detail drawer, removal of the right-page overall readiness line, nutrition contour layers/values, retained ingredient shortages and vessel layout, and unchanged book data.                            | Recording-canvas assertions plus one native screenshot; not every recipe or a pack playtest.                                                                  |
| `cache`                             | Changed/unchanged refresh cost and publication identity at all four limits.                                                                                                                                            | Restores its live limit and leaves book data unchanged; timings include observer overhead.                                                                    |
| `retention`                         | Eight same-book reopens, native memory-entry counts, current publication bounds, and weak references.                                                                                                                  | Waits for the open animation before paging; GC collection is an observation, not a deadline guarantee.                                                        |
| `reload`                            | Temporary removal of one recipe, unavailable favorite/removal, then original pack restoration.                                                                                                                         | Refuses another world path; preserve failures before investigating incomplete restoration.                                                                    |
| `unavailable`                       | Item recovery, failed Retry, explicit fixture-file repair, and Retry on the same owner.                                                                                                                                | Deliberately malformed preferences plus a valid `repair-input.json` in the report directory.                                                                  |
| `unavailableOutcome`                | Item recovery and Settings entry only.                                                                                                                                                                                 | Same malformed setup; stops before full Retry and cannot qualify recovery.                                                                                    |

For `unavailable`, retain both malformed and valid bytes. The scenario expects the repaired default values shown in the [settings example](usage.md#change-client-settings). Its file write is deliberate test repair, not a shared Save operation. Restore only the owned fixture after all native processes stop.

The older `toolbar`/`menus` observer describes the historical flat-toolbar layout and is not the current bridge acceptance scenario. Use `extension` for the adapted controls. Historical reports keep their original source and claims; a changed observer is not a product repair. `layout` records the original drawer at the actual 72×96 page dimensions.

## Run a loopback writer and reader

Use the dedicated `runs/remote-server` and `runs/remote-client` directories. The server observer accepts only `CookingTheBookNet`, prepares its first inventory once, and retains player data for the second client. A first writer needs fresh owned player data, not a preceding run's modified inventory.

Prepare the server's EULA deliberately, a flat test world, `server-ip=127.0.0.1`, an unused `server-port`, and an offline test profile. Never expose this offline fixture on a public interface. Preserve earlier reports and accepted world data rather than resetting them to make a test pass.

Start the server with a unique `-PcookingTheBookRemoteReport=<server-report>` and its own `--project-cache-dir`; a long-running Gradle server must not hold the client's project cache. Start the client with a unique `-PcookingTheBookNativeReport=<writer-report>`. The client defaults to port 25687; `-PcookingTheBookRemotePort=<port>` changes the client's destination only. Set the same port separately in server properties.

After the writer normally disconnects, use a fresh client report with `-PcookingTheBookNativeReader=true`. It must reconnect without reseeding. Each client needs fresh graphical access. A `stop-request` file in the server report requests normal shutdown; the observer also has a four-minute deadline. Confirm both wrappers/native PIDs have retired and the test port is closed. This does not establish installed-JAR gameplay, internet authentication, abrupt loss, or dedicated-server restart durability.
