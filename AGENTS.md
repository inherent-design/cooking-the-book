# Cooking: The Book

Own focused changes end to end and preserve unrelated work. Canonical names are Cooking: The Book (display), `cooking-the-book` (repository/artifact), `cooking_the_book` (mod/resource ID), `design.inherent` (Maven group), and `design.inherent.cooking_the_book` (Java package). Own code is Apache-2.0.

## Read the owner before changing a contract

At a checkpoint, [follow a change through the cookbook](docs/development.md#follow-a-change-through-the-cookbook). Check what a player with a fresh book will see and what a returning player has already saved. Keep internal recipe and allocation terms out of player instructions unless the reader needs them.

The README must complete the first-player install/open/find/inspect/favorite/recovery journey without requiring another guide. For contributor work, start with [development](docs/development.md). [Usage](docs/usage.md) owns player controls/settings; [design](docs/design.md) owns accepted rationale and future choices; [architecture](docs/architecture.md) and [developer reference](docs/developer-api.md) own authority, lifecycle, and data/API contracts. [Integration](docs/integration.md) owns exact inputs and runtime admission. Keep deeper guides as optional task branches and each contract in one owner. Do not duplicate these specifications here. Artwork export and NeoForge logo/header usage belong in development, with promotion checks in publishing; do not add another manual under assets.

For a project rewrite, follow the supplied documentation/journey prompts with a bounded coverage map and source-backed reader tasks. A source-informed walkthrough is reconstructed, not an independent first-time-user test. Keep the current status before historical evidence, use versions only for actual contracts or evidence, and resolve each finding into its owning guide. Do not replace historical results with a claim about untested current bytes.

The target is Minecraft 1.21.1 on NeoForge. Preserve the held-only real-item workflow and server authority. This alpha adopts clean-break APIs and identifiers: legacy config/data compatibility is not required, and no migration shim should be added solely for older alphas. Source changes do not authorize deleting worlds or changing live instances. Do not add another inventory writer, configuration serializer/draft, transport, or cooking override. Upstream mixins remain prohibited except for the user-selected client-only Diegesis book extension described in [the control and module proposal](docs/recipe-modules.md). Keep that bridge generic, scoped to explicitly attached books, and separate from recipe/provider code; do not expand the exception to other integration gaps. Module extraction is planned, not authorization to start a rewrite. No recipe-manager scan or side effect belongs in drawing. Keep applicable rights and attribution when using upstream code or artwork.

## Work and verify safely

For UI changes, follow [control choice and task grouping](docs/interface.md#choose-controls-and-group-by-task). Map the player's task, value semantics, original owner, and application timing before choosing a layout. Keep independent settings independent; use compound controls only for a real relationship. Prefer supported public composition over a parallel editor or private routing workaround, and verify the affected editing, recovery, and return journey.

Use host → feature for native settings. Use mod → feature for a specific cross-mod integration, adding a host level only for meaningful differences across enough controls. Omit redundant navigation; this mod's existing client document keeps independent settings with one owner. Aim for five or six words per routine help sentence without cutting necessary conditions, units, timing, or recovery. Preserve selected user copy and leave shared-library strings with their owner.

Inspect source behind consequential claims. Use meaningful affected checks, preserve negatives, and distinguish source/compile/package/native/visual/installed results. Documentation-only changes need source/example/link/format review, not an unrelated game matrix. Use [testing](docs/testing.md) for specialized observers and never point them at personal saves.

CI and release automation use the shared tooling pinned in `mod-workflows.json`; follow [the development procedure](docs/development.md#use-the-shared-workflows). Keep real project differences in supported configuration and owned product checks. Regenerate wrappers instead of preserving copied orchestrators or compatibility shims. Coordinate reusable gaps with the tooling owner; do not weaken security policy, release authority, or native gates to fit an unsupported contract.

Coordinate shared graphical access through re:desktop when available; act only under the matching grant and release promptly. Keep exact source/artifact/dependency identities in handoffs, preserve worlds and current inputs, and distinguish source integration, installation, and playtest. Do not create extra user-facing review instances unless requested.

Use [interface writing](docs/interface.md), Conventional Commits, and unwrapped Markdown. Describe implemented behavior and actual captions, distinguish development from published releases, and keep future APIs/features in their plan. Another project's selected dependency floor does not automatically change ours. Keep actionable errors/drafts and stable machine fields. Dependency updates must preserve mandatory providers, raw qualifier rules, tested-versus-attempted distinctions, and coherent activation/refusal. A provider update or optional icon does not authorize a pin, publication, or instance cutover.

Keep ordinary labels and help stable when availability changes; use the original disabled state and Information for its reason. Let shared numeric controls negotiate readable widths before stacking, and preserve the same widgets, draft, and focus through reflow. Do not force one line by shrinking text or adding a competing editor.

Keep icon tooltips short and effect-named. Explain tasks and recovery in help or the player guide; do not add routine diagnostic paragraphs or restore the intentionally silent stale-action notification. Preserve its refusal check and code. Settings copy must use the actual Save and apply action and distinguish immediate from reopen timing without duplicating that timing in every label.

Commit, push, publish, clean retained data, or change live environments only within the user's selected authority. Follow [publishing](docs/publishing.md) for delivery; its existence grants no release permission. Keep generated outputs and evidence ignored without treating them as automatically disposable.

## Keep worktrees together

The primary checkout lives at `~/production/mc/cooking-the-book/main`. Before creating a branch or worktree, inspect `git worktree list` and reuse a suitable existing checkout. Place every new worktree in the primary checkout's parent, `~/production/mc/cooking-the-book`, adjacent to `main`, with a short purpose-based directory name. Do not scatter worktrees elsewhere under production or create another clone for parallel work. From the primary checkout, use `git worktree add -b <branch> ../<purpose> <base>` after checking the intended base.

Before pruning a worktree or branch, check its work, consumers, and merge state. Preserve unmerged work and retained evidence; a finished task alone does not make its branch disposable. [Development](docs/development.md#work-alongside-another-change) shows the layout and commands.

## Keep art file-driven

Artists can edit or replace image files directly. Do not add per-pixel expectations, artwork hashes, approval manifests, or JSON registries to accept those edits. Build rules package the current files; optional `assets/logo.png` is copied and declared automatically. Keep legally required licenses/credits in NOTICE, and keep release-integrity or dependency checks distinct from art authoring. Use a new identity for a shared candidate or release, not for every local drawing iteration.

Recommend 1024×1024 for logo artwork, 2048×512 for the header, and 16×16 for the cookbook item. Optional blank OpenPencil/Figma masters live at `assets/logo.fig` and `assets/header.fig`; artists may use another editor or source format. Keep the finished PNG destinations `assets/logo.png` and `assets/header.png` stable for direct project-page links. These are authoring defaults, not build acceptance gates. [Development](docs/development.md#export-and-wire-artwork) owns export sizes and the Pixel Parallel workflow. Its saved document copies and exports do not automatically replace repository art or installed assets.
