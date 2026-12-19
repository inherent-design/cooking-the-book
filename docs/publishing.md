# Prepare and publish a release

This guide describes the delivery contract; following it requires separate publication authority. A local handoff, source integration, installation, playtest, upload, and public release are distinct outcomes. Do not change running instances as part of promotion.

## Prepare the source

Choose a unique version in `gradle.properties` before sharing a changed candidate or release. Local development builds can be regenerated while editing; there is no version or artwork-manifest ceremony for each drawing change. Use a compatible maintenance version for compatible changes; do not disguise an API, format, or authority break as a patch. Preserve preceding artifacts and their source identities.

Reconcile [usage](usage.md), compatibility metadata/guard, [verification](verification.md), and the actual changed-consumer checks. Record the tested dependency set, admitted families/qualifiers, known exclusions, and failure recovery. An admission range is not evidence that all its versions work.

Build from the declared public provider set using the [public input resolver](development.md#resolve-public-provider-inputs). Local qualification does not replace successful hosted checks from the exact intended source. Preserve the tested versus admitted distinction in release notes and dependency metadata.

## Review artwork and metadata

Keep the display name, mod ID, description, target, dependencies, support links, and license consistent with the source and README. Describe the features actually included. A shared candidate or public artifact keeps its delivered identity; later art edits belong to the next delivery, not an overwritten download.

The [artwork procedure](development.md#export-and-wire-artwork) owns image paths and NeoForge 1.21.1 behavior. The build automatically packages and declares `assets/logo.png` when present; a header is documentation/release artwork for this target. Ordinary packaging checks make sure a build contains the current files, while release checks verify the artifact being delivered.

Inspect the result where it is used and retain applicable licenses/credits for external sources. Logos, headers, inventory textures, and the open-book scene are separate surfaces. Screenshots should show the delivered build honestly; an export alone does not establish an in-game result.

## Obtain checked artifacts

The [Check workflow](../.github/workflows/build.yml) runs build/package and tooling checks on Linux, Windows, and macOS, plus documentation and configured security gates. Each runner retains a product and source JAR. Push only when authorized, then wait for a successful **main push** run for the exact intended commit; a pull-request or manual success is not the promotion source.

Set an annotated stable `vX.Y.Z` tag that matches `mod_version` and that exact commit. The tag syntax here is a placeholder: replace X, Y, and Z with the selected numeric version. Creating or pushing a tag is a separate authorized action, not a check to run during editing.

## Promote to a draft

The [tag workflow](../.github/workflows/release.yml) calls the pinned shared release workflow. [`mod-workflows.json`](../mod-workflows.json) owns its draft-only mode; [development](development.md#use-the-shared-workflows) explains the tooling checkout and pin. Inspect command help without release effects:

```sh
python -m mc_mod_workflows --root . release --help
```

The shared implementation requires a stable tag matching the version and exact clean source, a successful origin/main push run, every configured runner result, and matching configuration, artifact roles, and bytes. It downloads the checked outputs and does not build. PR, dispatch, local, dirty, failed, and maintenance results do not qualify a release.

For a separately authorized existing stable tag, `release vX.Y.Z --stage-only` validates and stages the checked bytes without creating a GitHub release. The staged binary and sources use `cooking-the-book-<version>-mc1.21.1-neoforge.jar` and `cooking-the-book-<version>-mc1.21.1-neoforge-sources.jar`. Staging also adds the exact source archive, release manifest, SHA256SUMS, SHA512SUMS, and generated/selected notes. The build's original `build/libs` files remain unchanged. These names apply to future deliveries; existing public assets are immutable.

The workflow rescans the retained inventories and source against the original exact-advisory policy before entering release effects. It then creates or reconciles one draft through durable receipts on `provider-publications`. Keep that receipt branch. Modrinth and CurseForge delivery are disabled in this project's configuration. Earlier public tags retain their original assets and delivery contract.

Development versions cannot be promoted through this route. Each attempt retains new scratch instead of clearing a previous attempt, while durable receipts identify existing release effects. If an upload result is uncertain, inspect the receipt and actual draft/assets before retrying; do not delete them to make a rerun pass. Never overwrite a public coordinate with different bytes.

## Inspect and publish

Before publishing, inspect the draft's exact source, game/loader, required dependencies, asset membership, hashes, notes, and status. Confirm gameplay acceptance separately from packaging, and keep partial or uncertain outcomes visible. Use the release's actual identity when reconciling an uncertain operation; do not create a competing draft.

Publish only with authority and then verify anonymous metadata/downloads against the retained checked bytes. Upload success does not prove public availability. Keep the public handoff's URLs, digests, tested scope, and rollback/stop boundaries; installation and any later rollout remain separate decisions.

Checks use read-only permissions. Only the promotion job receives contents-write; pull-request builds cannot publish through it. Renovate changes remain reviewed rather than automatically merged. Security reports retain unresolved findings under the [security policy](../SECURITY.md), not blanket suppressions.

## Prepare project artwork

Use the dimensions and export paths in [development](development.md#export-and-wire-artwork). Recommend 1024×1024 for the logo and 2048×512 for the header, with smaller delivery images exported from your chosen editor and source format. No repository logo/header source file is required. Inspect transparency, contrast, and small-size legibility rather than approving particular pixels. Pixel Parallel review status does not install or publish artwork.

Use these recommended exports when preparing artwork. The master sizes are authoring defaults, not platform limits.

| Use                            | Recommended export | Requirement or limit                                                                                                                                                            |
| ------------------------------ | ------------------ | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Cookbook inventory item        | 16×16 PNG          | Current item-texture canvas; separate from the open 3D book.                                                                                                                    |
| NeoForge 1.21.1 mod-menu logo  | 256×256 PNG        | Uses [`logoFile`](https://docs.neoforged.net/docs/1.21.1/gettingstarted/modfiles/), without a separate banner field.                                                            |
| README or release header       | 512×128 PNG        | Keep the 4:1 composition; no in-game banner is added.                                                                                                                           |
| Future Modrinth project icon   | 512×512 PNG        | Keep within the [documented 256 KiB API limit](https://docs.modrinth.com/api/operations/changeprojecticon/); the pixel size is a recommendation.                                |
| Future CurseForge project logo | 400×400 PNG        | The [submission guide](https://support.curseforge.com/support/solutions/articles/9000199552-overview-of-the-project-submission-page) requires a square PNG of at least 400×400. |

These preparation recommendations do not enable another target or platform delivery. Recheck the selected platform’s actual limits when publication is requested.
