# Develop Cooking: The Book

Use this guide to build the repository, run an ordinary development game, change its presentation, or export artwork. [Contributing](../CONTRIBUTING.md) covers review expectations; [architecture](architecture.md) and the [developer reference](developer-api.md) own implementation contracts.

## Build from source

Install **JDK 21**, **Python 3.11 or newer**, and Git, then build from this repository root:

```sh
./gradlew --no-daemon check build
python3 tools/check_project.py --artifacts
```

On Windows, use `gradlew.bat --no-daemon check build` in PowerShell. The checked-in Wrapper verifies the Gradle distribution; ModDevGradle prepares the game toolchain. The first build downloads dependencies, while later offline builds can reuse the existing dependency cache. Do not copy another checkout's outputs or a personal instance as a build environment.

The outputs are `build/libs/cooking-the-book-<version>.jar` and its `-sources.jar`, with the version from [gradle.properties](../gradle.properties). The runtime JAR is installable; the source JAR is for inspection. Cookery and Diegesis resolve from scoped Modrinth repositories, and re:form resolves from its public GitHub release. No provider checkout, local Maven repository, or private-input property is needed. Resolved runtime bytes are checked against the declared digest. [Integration](integration.md) owns the pins and runtime admission rules.

This completes the ordinary build. To change or verify CI/security tooling, set up the [pinned shared tooling](#use-the-shared-workflows) and run the tool tests shown there. Formatting tools and graphical scenarios are separate tasks below.

## Work alongside another change

The primary checkout is `~/production/mc/cooking-the-book/main`; `main` is its directory name and does not imply a particular checked-out branch. Place additional worktrees beside it under `~/production/mc/cooking-the-book`. Reuse a suitable existing worktree before adding another. From the primary checkout:

```sh
git worktree list
git worktree add -b fix/filter-focus ../filter-focus HEAD
```

This produces sibling `main/` and `filter-focus/` directories. Choose the intended base explicitly; the example starts at the current commit. Do not copy another worktree's build outputs or review world into a new working environment. Remove a finished worktree or branch only after checking that it is clean, unused, and merged or otherwise deliberately retained.

## Run a development game

Use `./gradlew runClient` or `./gradlew runServer`. They write to ignored `runs/client` and `runs/server`; a first server needs deliberate EULA acceptance. In a client world, follow the [README's craft/open journey](../README.md#open-the-book-and-find-a-dish). Keep development worlds separate from personal saves.

`./gradlew runBookReview` is a deliberately selected hands-on route: it opens the separately prepared `runs/book-review/saves/world` and the already held cookbook without preparing inventory, running an observer, or scheduling shutdown. Once a person uses it, preserve that world and process as user inputs.

Automated scenarios are different. They can replace inventory or preferences and have explicit stop conditions. Use [testing](testing.md) to select and prepare them; do not run them over a personal or hands-on review world.

## Find the owner of a change

| Change                                              | Starting point                                                                                                                                  |
| --------------------------------------------------- | ----------------------------------------------------------------------------------------------------------------------------------------------- |
| Cookbook acquisition recipes                        | [Data recipes](../src/main/resources/data/cooking_the_book/recipe); Minecraft and Cookery process them through their existing crafting systems. |
| Recipe matching, quantities, or server item actions | [Architecture](architecture.md) and [developer reference](developer-api.md)                                                                     |
| Book cells, controls, input, or nutrition           | `client.CookbookSource`, `CookbookControls`, and the [book bridge](architecture.md#optional-native-book-adaptation)                             |
| Client settings                                     | `client.CookbookPreferences`, its one re:form owner/workflow, and [application timing](usage.md#change-client-settings)                         |
| Wording, focus, results, or reflow                  | [Interface guidance](interface.md)                                                                                                              |
| Dependency inputs or admission                      | [Integration](integration.md#update-a-dependency)                                                                                               |
| Release preparation                                 | [Publishing](publishing.md)                                                                                                                     |

The Diegesis scene and the re:form settings screen are separate hosts. A book control does not need a dummy configuration document. Settings reuse the registered file, draft, and save owner; do not create another serializer or editor to work around presentation. Render an existing recipe publication rather than enumerating recipes during paint. New re:form proposals or another consumer's selected minimum do not change Cooking: The Book's declared API baseline.

Before authoring or reorganizing controls, follow [control choice and task grouping](interface.md#choose-controls-and-group-by-task). Record each entry's task, domain, default, owner, and application timing, then choose its control and navigation. Keep the resulting behavior in usage/API documentation and its observed coverage in verification.

## Follow a change through the cookbook

Take a player question such as “Why did that recipe disappear when I put an ingredient in the tray?” In [Auto](usage.md#choose-which-stock-to-search), the first item changes which stock the book searches. Compare the empty tray, a populated tray, and the tray after clearing it. Reopen a book with a manual choice as a counterexample. A new default can leave an existing choice untouched.

Trace the answer through recipe selection, the Filters page, and the player's instructions. If you change how a setting is stored, include the older book and any recovery instructions in the review. Keep the reason for a surprising result close to the action that caused it.

Before release, follow the first recipe from the README and check the update path separately. Reconcile [verification](verification.md) with the candidate and leave earlier results tied to the build they exercised.

## Check the affected behavior

`check` includes loader-range, runtime-admission, ingredient-allocation, and book-geometry/implementation-guard controls. Packaging checks inspect metadata, assets, licenses, CRCs, and exclusion of probes. A successful build does not establish graphical interaction, persistence, or item conservation; select affected [runtime checks](testing.md) for those claims.

Optional tools are pinned in [mise.toml](../mise.toml). Install them with `mise install`, or use the matching standalone versions:

```sh
mise run check:docs
mise run check:ci
```

Markdown uses unwrapped prose and sentence-case headings; format it with `dprint fmt`. `check:docs` checks formatting and project/local paths. Review anchors and examples as well. `check:ci` checks workflow syntax. Use the [shared security procedure](#review-security) to resolve the runtime/API inventory, review findings, and scan source secrets; a passing policy is not a zero-vulnerability result.

For documentation-only changes, inspect claims, commands, links/anchors, metadata, and the final diff. Do not rerun a game matrix or replace shared artifacts for prose changes. Hosted Linux/Windows/macOS results are separate from local checks.

## Use the shared workflows

[`mod-workflows.json`](../mod-workflows.json) owns the tooling commit, three check runners, commands, artifact roles, security inputs, and draft-release policy. The game and mod versions come from `gradle.properties`; Gradle and the workflow read that same game target. The selected tooling publication and hosted scope are recorded in [verification](verification.md). Product-specific contract and native checks stay in this repository. Shared build results do not certify book interaction, narration, or installed-pack behavior.

Obtain a separate clean checkout of [mc-mod-workflows](https://github.com/inherent-design/mc-mod-workflows) at the full `tooling.sha` in our configuration. Point Python at it, rather than copying its implementation into this repository:

```sh
export PYTHONPATH=/path/to/pinned/mc-mod-workflows
python -m mc_mod_workflows --root . validate
python -m mc_mod_workflows --root . wrappers --check
python -m unittest discover -s tools/tests -v
```

Use `$env:PYTHONPATH = "C:\path\to\pinned\mc-mod-workflows"` in PowerShell. A different or dirty tooling checkout is refused for execution. To change the pin, commands, or release capabilities, edit the configuration, run `wrappers`, and review the generated workflow diff. Keep providers disabled for this project. Renovate leaves the shared reference alone so a reviewed tooling pin and its generated wrappers change together. Scanner action/version updates belong to the shared repository. Do not hand-edit generated wrappers or add local release/scanner implementations to work around a shared gap; coordinate a reusable change upstream.

[`renovate.json`](../renovate.json) inherits the versioned shared maintenance preset. Local rules keep NeoForge updates in the selected game family and require manual review of provider IDs and digests. The schedule, PR limit, and no-automerge policy remain explicit here. Update the preset reference deliberately with the tooling review; repository access for the Renovate App is configured separately and is not granted by this file.

With JDK 21 and the configured tools available, run the appropriate declared check lane locally. For example:

```sh
python -m mc_mod_workflows --root . check --runner macos-15-intel --profile maintenance --output build/mod-workflows/local-review
```

Choose an unused output directory. A local result records the actual host and is ineligible for release; selecting a runner name does not establish that GitHub image's coverage. Windows uses the native `gradlew.bat` command, while Unix lanes use `bash ./gradlew`. Retained bundles copy existing build outputs into canonical game/loader filenames; they do not rebuild at promotion time.

The published baseline resolves public provider files. This unpublished numeric-sizing review instead requires the selected frozen Maven input described below; it is not a hosted or release-qualified public-input build. No repository secret is used for the local candidate. Keep PR credentials isolated, and do not substitute unverified files or a different API family to make CI pass.

## Review security

Use the weekly/manual Security scan workflow for hosted review. For a local check, configure the pinned tooling's Python path as above, install the tools through mise, and select an unused output directory. The example below uses a Unix Gradle lane; the result records the actual host and does not qualify hosted Linux.

```sh
python -m mc_mod_workflows --root . check --runner ubuntu-24.04 --profile security --output build/mod-workflows/security-local-1
mise exec -- trivy fs --config trivy.yaml --scanners vuln --exit-code 0 --format json --output build/mod-workflows/security-local-1/dependencies.json build/mod-workflows/security-local-1/inventories
mise exec -- trivy fs --config trivy.yaml --scanners secret --exit-code 0 --format json --output build/mod-workflows/security-local-1/secrets.json .
python -m mc_mod_workflows --root . security --report build/mod-workflows/security-local-1/dependencies.json --secrets build/mod-workflows/security-local-1/secrets.json --output build/mod-workflows/security-local-1/review.json
```

Use a different directory on the next invocation. The reviewer also retains `secrets-summary.json` beside its result and refuses to overwrite an existing receipt. Inspect a refusal instead of deleting accepted evidence or reusing a directory with a different report name. Keep raw secret reports private; use the sanitized summary for handoffs.

## Export and wire artwork

Edit the image file and rebuild. Artwork has no pixel manifest, approval JSON, or stored-hash update. Choose your editor and source format; Illustrator, Photoshop, Aseprite, or another tool can export the PNGs used by the project. Optional transparent starters are included as [the logo master](../assets/logo.fig) and [the header master](../assets/header.fig). Each has an Artwork page with one empty, transparent design frame; they are ready for editing in OpenPencil, not finished branding.

| Artwork       | Recommended authoring canvas | Image to save/export        | Use                                                                             |
| ------------- | ---------------------------- | --------------------------- | ------------------------------------------------------------------------------- |
| Logo          | 1024×1024                    | `assets/logo.png`           | NeoForge's selected-mod information image, automatically packaged when present. |
| Header        | 2048×512                     | `assets/header.png`         | README, documentation, and release presentation.                                |
| Cookbook item | 16×16                        | `assets/items/cookbook.png` | Inventory, held, and dropped cookbook texture; automatically packaged.          |

The square logo and 4:1 header dimensions are shared authoring recommendations, not build checks or platform limits. Recommended exports are 256×256 for this mod menu and 512×128 for documentation headers; 16×16 is recommended for the item. Keep transparency where needed and inspect how the image scales in its host.

Keep editable originals in `assets/` and the finished PNG destinations above stable, even if the authoring tool changes. Draw in the masters or use your preferred source, then export the chosen artwork. No blank logo/header PNG is supplied. Do not replace a useful export with an unfinished canvas.

Repository Markdown uses relative image paths. External project descriptions use the direct main-branch image URLs `https://raw.githubusercontent.com/inherent-design/cooking-the-book/main/assets/logo.png` and `https://raw.githubusercontent.com/inherent-design/cooking-the-book/main/assets/header.png`. These URLs become usable when finished exports are committed and pushed; the presence of a local master does not publish an image. Keep provider-specific resized uploads separate from these stable paths.

The optional [cookbook item source](../assets/items/cookbook.aseprite) remains available. To export it directly to the image used by the project:

```sh
aseprite --batch assets/items/cookbook.aseprite --save-as assets/items/cookbook.png
```

On macOS, `"/Applications/Aseprite.app/Contents/MacOS/aseprite"` can replace `aseprite`. Aseprite is optional, not a Gradle prerequisite. Do not export an unfinished drawing over artwork you want to keep.

### Logo and header on NeoForge 1.21.1

When `assets/logo.png` exists, `processResources` copies it to `assets/cooking_the_book/logo.png` and generates `logoFile` with `logoBlur=false` in the existing mod entry. No metadata edit or JSON registration is needed. Without that file, no logo is declared. The repository currently has no exported logo PNG.

This NeoForge target uses `logoFile` for the selected mod's information panel. It does not use the separate `iconFile`/`bannerFile` fields from newer NeoForge targets or Fabric's `icon` declaration. A header exported here is documentation/release artwork; it does not create another in-game banner. Reference `assets/header.png` from the page that uses it and retain its intended aspect ratio.

After an image change, build and inspect the relevant view. Packaging checks verify that the JAR contains the current source files; they do not compare the drawing to an older image or dictate its pixels.

### Review artwork in Pixel Parallel

Use the Cooking: The Book package in the shared Pixel Parallel workspace. It retains the book-action icons, editable query-icon studies, and the 16×16 cookbook item document with its palette. Earlier logo/header imports remain workshop references; they are not required source files or finished branding. The current texture reference comes from the actual runtime PNG. The item PNG beside its editable source is the build input; saving the Aseprite document alone does not replace that export. A workshop copy is not evidence of an installed update.

Open a saved document in Aseprite, edit, and save there. Pixel Parallel previews saved files; it does not edit pixels in the browser or publish accepted reviews. Its imported documents are copies, so export the chosen artwork and copy it to the owning repository path above before building. Repository files remain the build inputs. No approval manifest or pixel-hash update is needed.

The current sheet generator allows logical slots up to 512×512. Larger artwork needs an individual document rather than a smaller sheet slot. Keep agent navigation/editor opening subject to the workshop’s Allow/Pause control.

### Item and book-control images

Use the sheet's saved Background color for whole-sheet and review exports. Individual icon PNGs come only from their named icon layers and retain transparency; Background and Grid and labels are excluded. Preserve actual black icon details rather than removing pixels by background color. Keep the repo sheet as the editable source and synchronize its saved revision to the workshop copy before review or export; both routes use the same native exporter.

The [editable icon sheet](../assets/icons/cooking-icons.aseprite) collects twelve book-control icons and eight query-icon slots in 12×12 logical slots. Grid and labels, Background, and each icon have separate layers. The twelve control PNGs and eight `query-*.png` resources use the selected saved sheet exports. The Filters paper uses the query glyphs for sorting and direction. Hide flex uses a dotted checkbox and text, leaving its unused study available in the sheet. Edit the sheet in Aseprite, then export only the chosen slot artwork to the runtime PNG path below. Saving the sheet alone does not replace those PNGs or change the running mod. The three nutrition query images include Minecraft HUD artwork with separate rights noted in [NOTICE](../NOTICE).

The build copies the item PNG from `assets/items/cookbook.png` into the runtime texture path in both product and source JARs. Keep that export beside its editable source; no second runtime copy or pixel manifest is needed. The item texture uses the existing `minecraft:item/generated` model. Changing it affects inventory, dropped, and held views, not Diegesis's open-book model, pages, pose, or tray.

Book-control PNGs live in `src/main/resources/assets/cooking_the_book/textures/gui/icons/`. Open and save a PNG there, or export over it from your preferred tool. The optional workshop previews artwork and helps export it; its saved copies are not build inputs. The renderer adds a foreground tint, so white with transparency is useful for glyphs; preview colored artwork under that tint. `recipe-details.png` is a retained filename serving **Show suggestions**, not ingredient pagination. A new action still needs a code binding; changing an existing drawing does not.

The embedded palette in `assets/items/cookbook.aseprite` includes reference swatches from the current Diegesis cover and paper/ribbon textures, native ink/tab states, and Cooking: The Book's bookmark, selection, shortage, and modal colors. Existing artist colors are retained. Named translucent swatches preserve their alpha; “On paper” and “paper x tint” entries are reference composites before environmental lighting. Changing a palette entry does not change the running book's theme.

Diegesis's public `BookStyle.withTextures(cover, paper)` selects replacement cover and paper textures without another mixin. The current defaults use `diegesis:textures/entity/book.png` (64×32) and `diegesis:textures/entity/book_paper.png` (128×128); the latter also contains ribbon and tab artwork. Own texture paths keep a redesign local to this book, while a resource pack overriding Diegesis's paths affects other users of those textures too. Cooking: The Book's selected-bookmark fill and icon tints are currently constants in `BookExtension`; recipe-cell and shortage colors are in `CookbookSource`. Native ink and hover tints are upstream constants rather than public `BookStyle` color options. A complete configurable theme would require a separate scoped change; the palette is an authoring aid, not a new registry or acceptance gate.

Keep applicable licenses and credits when bringing in external artwork. Those terms live in NOTICE/license files, not a pixel catalog. [Publishing](publishing.md#review-artwork-and-metadata) distinguishes local iteration from handing off or releasing a built artifact.

## Maintain dependency inputs

`./gradlew verifyDependencyRanges verifyRuntimeAdmission` checks parser and guard decisions with synthetic versions. Changed binaries need their own affected integration checks; passing a version probe does not prove compatibility.

`./gradlew securityDependencies --write-locks` writes the scanner inventory under ignored `build/security/gradle.lockfile`. After a pin change, refresh it before interpreting an old lock refusal as an API problem. Use `--update-locks group:module` for a deliberate selected change or regenerate with `--write-locks`, preserving the preceding inventory and failure. This is scanner input, not an installed-pack lock.

Keep generated outputs ignored, but preserve current inputs and retained evidence. Ignored does not mean disposable. Local development builds can be regenerated during editing. Use a new identity when sharing a changed candidate or release, following [publishing](publishing.md).

<a id="resolve-public-provider-inputs"></a>

## Resolve provider inputs

The exact versions, input provenance, runtime policies, and hashes live in [integration](integration.md) and `gradle/integrations.json`. Gradle selects the re:form resolver from that manifest: the explicit frozen Maven repository for a reviewed candidate, or the public GitHub release resolver for a public pin. Cookery/Diegesis use their scoped Modrinth resolver. It checks the resolved runtime digests before compilation. The sources and POM URLs are retained for inspection and release provenance; the artifact-only resolver does not require unpublished Gradle module metadata.

Verify the selected inputs without substituting another version:

```sh
./gradlew --no-daemon --max-workers=2 verifyIntegrationArtifacts
```

Refreshing dependencies does not raise the runtime floor or qualify another binary. An available provider or glyph does not authorize a pin change, publication, or instance restart. Qualify the boundary actually affected by an update.
