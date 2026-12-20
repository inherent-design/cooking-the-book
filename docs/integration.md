# Dependencies and compatibility

Install Cooking: The Book and all three required providers, Kaleidoscope Cookery, Diegesis, and re:form, on both the client and server. FML comes with NeoForge; do not install or replace it as a separate mod. Use the same selected Diegesis build on both sides.

## Choose compatible versions

| Component            | Exact build baseline                    | Loader envelope         | Additional loaded-version policy                                                                                |
| -------------------- | --------------------------------------- | ----------------------- | --------------------------------------------------------------------------------------------------------------- |
| Minecraft            | 1.21.1                                  | `[1.21.1]`              | Exact game patch.                                                                                               |
| NeoForge             | 21.1.268                                | `[21.1.265,21.2)`       | Stable three-part versions in the same family.                                                                  |
| FML                  | 4.0.45                                  | `[4.0.45,5)`            | Stable three-part versions from the declared floor.                                                             |
| Kaleidoscope Cookery | `COtTVhOl`, 1.7.0-neoforge+mc1.21.1     | `[1.7.0,1.8)`           | Stable 1.7 versions, plain or with the exact `-neoforge+mc1.21.1` suffix.                                       |
| Diegesis             | `rU1INjqu`, beta.28 for NeoForge 1.21.1 | `[1.0.0-beta.23,1.0.0)` | Canonical numeric `1.0.0-beta.N`, N at least 23, including numeric patch identifiers such as `1.0.0-beta.23.1`. |
| re:form              | `0.9.1`, public GitHub release          | `[0.9.1,0.10.0)`        | Later stable 0.9 patches are compatible attempts. Private candidates and prereleases refuse.                    |

Intervals use NeoForge/Maven notation: the lower bound is included, and a closing parenthesis excludes the upper bound. They are not caret ranges. Maven can admit an unknown qualifier after a stable floor or a later family's prerelease below its final ceiling; Cooking: The Book's early guard applies the stricter policy in the last column.

A baseline-version match checks the advertised version, not installed file bytes or behavior. Another admitted version is a compatibility attempt, not a tested replacement. [Verification](verification.md) records the actual checked inputs and coverage. Builds continue using exact hashes regardless of the runtime window.

The source uses re:form's stable 0.9 authoring/runtime family and requires 0.9.1 for its numeric-control sizing correction. Public 0.9.0, earlier families, and private/prerelease qualifiers refuse. The correction changes no public API or stored data. `Placement` uses `FormSelection`/`selection()`; this caller has no direct Placement construction to migrate. Cooking's own nine-field schema history is described in the [developer reference](developer-api.md#client-publication-and-preferences).

Beta.28 adds an inventory-click hook and a `keepPointed` style option. The existing station callbacks remain supported. The reviewed book implementation changes cursor-hover clearing; its Sheet, Entry, and Leaf instructions and bridge method descriptors match the prior baseline after constant-pool normalization. The optional extension admits complete reviewed implementation tuples for the old baseline and beta.28. A version admitted by metadata alone does not bypass this check. See [verification](verification.md) for actual caller coverage rather than inferring it from matching descriptors.

The beta.23 minimum supplies the public held-pointer and text-input lifecycle APIs used by the attached book. Beta.21 and beta.22 are below that floor. Diegesis final 1.0.0, RCs, older betas, other families, leading-zero or unknown qualifiers, and game/loader suffixes in loaded metadata are refused. A distribution filename can contain the game/loader suffix even though the mod's own metadata does not. Forward numeric-beta admission deliberately accepts update risk; it does not establish persistence or wire compatibility. For example, historical beta.14 changed pose serialization without changing its preceding protocol constant. A shared protocol number alone is insufficient reason to mix builds.

## Recover from startup refusal

All three providers are mandatory. Cooking: The Book checks their loaded metadata before registering its content; it has no optional-provider switch, quarantine service, or vanilla replacement. NeoForge may reject an absent or out-of-range dependency before Cooking: The Book runs and show its own loader report.

For failures reached by Cooking: The Book, the report identifies the provider, installed version, expected contract, build baseline, physical side, and reason. Install compatible providers for this game/loader target, or deliberately restore the previous complete compatible set before restarting. Preserve saved data and platform libraries. Admission does not download updates, edit a pack, restart a process, disable a provider, or prove downgrade/uninstall safety.

If loading succeeded but an operation failed, retain the actual result and any partial or uncertain effects. Inspect items or saved files before retrying a possibly completed action. A caught exception does not establish rollback or safe unloading. Preference-file recovery is described in [usage](usage.md#recover-from-a-problem).

## Find the source of a contract

| Owner                                                                     | Responsibility                                                                                              |
| ------------------------------------------------------------------------- | ----------------------------------------------------------------------------------------------------------- |
| [`gradle.properties`](../gradle.properties)                               | Game/loader compile pins, independent NeoForge/FML floors, and provider artifact versions.                  |
| [`gradle/integrations.json`](../gradle/integrations.json)                 | Exact provider URLs and SHA-256 values, mod IDs, runtime families, qualifier policy, and admission reasons. |
| [`build.gradle`](../build.gradle)                                         | Scoped resolution, digest verification, and generated contracts.                                            |
| [`neoforge.mods.toml`](../src/main/resources/META-INF/neoforge.mods.toml) | Required dependency declarations expanded from the manifest.                                                |
| `META-INF/cooking-the-book-dependencies.properties` in the built JAR      | Generated input to the metadata-only startup guard.                                                         |
| `RuntimeAdmission`                                                        | Provider-aware decisions before owned registration. This class is an internal implementation detail.        |

`verifyIntegrationArtifacts` verifies the resolved JARs before compilation. Cookery and Diegesis resolve from scoped public Modrinth repositories; re:form resolves exclusively from its public GitHub release. [Development](development.md#resolve-public-provider-inputs) gives the resolution procedure. No private Maven root or candidate exception is needed. Dependencies are not bundled. The compile pin and runtime floor are separate: raise a floor for a required behavior or API contract, not merely because the build pin advances.

## Understand the integration boundaries

Cookery supplies loaded recipes, matching, cooking, quality, and outputs. Cooking: The Book reads the normal/flex wok and stockpot recipe classes and publishes suggestions. Ingredient predicates, quantities, recipe IDs, soup bases, and vessels retain their original meaning. The book does not override matching or replace cooking.

Diegesis supplies held stations, item transport, synchronized state, and book presentation through `com.pockyl.diegesis.api`. The main path uses `Diegesis.station(id).heldItem(supplier)`, `Diegesis.openHeld(player, hand)`, `Book`, and `BookSource`. `StationView.isPointerHeld()` supplies held-pointer state; `DiegesisClient.textInput` receives focused search transitions. Those calls do not certify a VR device or keyboard. Its built-in readiness considers player inventory, so Cooking: The Book publishes its own readiness for tray-only mode. Public state reads return copies; persistent edits use the setter within the active station lifecycle. The optional client book presentation bridge is the one explicitly reviewed private-API exception, scoped to attached books and guarded by exact implementation hashes. It does not authorize patches to station transport, persistence, matching, or other missing APIs; see [architecture](architecture.md#optional-native-book-adaptation).

re:form supplies the client preferences file, forms, validation, retained draft, and editing workflow. Cooking: The Book uses its `Schema`, `ClientReform` preferences, `FormSpec`/`FieldViews`, and `ClientEditingWorkflow` over one preferences owner. The selected binary contract is the stable 0.9 family. The inline query combines re:form's `UiTextBuffer` with Minecraft's text engine; the 3D scene and recipe matching remain with the book. The published guides describe the [interface writing](https://github.com/inherent-design/reform/blob/v0.9.1/docs/development/interface-writing.md), [composition](https://github.com/inherent-design/reform/blob/v0.9.1/docs/development/composition.md), and [client workflow](https://github.com/inherent-design/reform/blob/v0.9.1/docs/development/client-workflows.md) contracts when changing that integration.

For source research, use the [pinned Cookery release](https://modrinth.com/mod/kaleidoscope-cookery/version/COtTVhOl), its [NeoForge branch](https://github.com/KaleidoscopeMods/KaleidoscopeCookery/tree/1.21.1-neoforge), and the [pinned Diegesis release](https://modrinth.com/mod/diegesis-api/version/rU1INjqu). Common upstream sources can differ from a target JAR. The [developer reference](developer-api.md) describes the methods actually consumed here; [architecture](architecture.md) owns authority and lifecycle.

## Update a dependency

1. Inspect the target release's game/loader, license, public APIs, persistence/wire formats, and known exclusions.
2. Review the exact build ID and digest independently of the runtime floor/window. Preserve the admitted raw version schemes and qualifier rules. Reconcile the manifest, generated metadata, guard, and guidance together.
3. Run the [admission and inventory checks](development.md#maintain-dependency-inputs), inspect packaged contracts, and review security findings. Include missing providers, minimum/baseline, admitted versions, older/upper bounds, wrong suffixes, and unknown/prerelease cases.
4. Use actual changed artifacts for the affected held-book, item, configuration, reload, or networking checks before calling that installed set tested. Synthetic versions prove policy decisions only; do not repeat unrelated matrices.
5. Follow [publishing](publishing.md) for a new immutable artifact. Installation is a separate decision with a stopped/coherent client/server set and appropriate backups. An available update is not permission to change a running instance.

Use the exact public provider files declared in the manifest. Installed runtime admission does not supply build files or qualify another binary. No Fabric port or other game target is implied by this policy.

## Interface artwork

The book-control images are ordinary files in Cooking: The Book's resource namespace. Some originated in re:form and some are Cooking: The Book artwork; their applicable credits and licenses remain in NOTICE and the adjacent license files. They are not another runtime dependency, and editing them does not require a provider update. [Development](development.md#export-and-wire-artwork) owns the file workflow; [interface guidance](interface.md#icons-and-fallback) owns contrast, names, and fallback behavior.

## Alpha clean break

The 0.2 development line uses `cooking_the_book` for the mod, resources, item, and client configuration namespace, with `design.inherent.cooking_the_book` as its Java package. Earlier alphas were published under the former project identity and used different identifiers. There are no old-ID aliases or automatic book/settings migrations. Old books, their tray items, and favorites do not become new books; preserve the earlier world if you need that data before replacing the mod. Do not install both projects together. An older settings file is not the new preferences source; keep it separately if needed when choosing a fresh test configuration. Editing or building this source does not change any existing world or running installation.
