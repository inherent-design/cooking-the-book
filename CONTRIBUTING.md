# Contributing

Start with the [README](README.md) for the player journey, then [development](docs/development.md#build-from-source) to build the project. Read the contract relevant to your change; a small correction does not require studying every guide.

## Make a focused change

Describe the problem and resulting behavior, preserve unrelated work, and use Conventional Commits, such as `fix(book): preserve selection on reopen` or `docs: explain source modes`. [Development](docs/development.md#work-alongside-another-change) shows where to place an additional worktree.

Keep server item authority, client presentation, and the existing preferences owner separate. Preserve diagnostic codes, licenses, and useful failure evidence. Deliberate alpha changes can break identifiers or formats, but must document their data boundary; do not add a migration shim solely to support an earlier alpha. Changes to storage, recipe semantics, or access modes need an explicit design decision.

Artists can edit the current image files directly. There is no pixel-approval manifest or stored-hash update. [Artwork instructions](docs/development.md#export-and-wire-artwork) explain source/export paths, the optional logo, and what each surface changes. Keep applicable credits and licenses when importing work.

## Verify and describe the result

Run the [checks appropriate to the change](docs/development.md#check-the-affected-behavior). A behavior change needs representative success and refusal/failure cases through the actual owner. A build or screenshot alone does not establish item conservation or persistence. Keep original failures when correcting a test fixture, and describe that correction separately from a product fix.

For prose or metadata, check source claims, complete examples, names, defaults, links/anchors, formatting, navigation, and the final diff. Test changed interface strings where they affect parsing, layout, focus, or narration; do not run an unrelated game matrix for prose. Keep historical results attributed to their tested source.

A pull request should state what changed, why, the exact checks performed, and material limits. Do not commit credentials, dependency binaries, personal saves, or unauthorized upstream material. Report vulnerabilities through [Security](SECURITY.md).

## Keep documentation useful

The README must complete a first-player journey: install, craft, open, find, inspect, favorite, and recover. Keep brief reminders at action sites and link to deeper contracts instead of repeating another manual. Use sentence-case headings, unwrapped prose, actual control captions, and effect-named actions.

Usage owns player behavior and defaults; integration owns dependency policy; development/testing own procedures; architecture/API reference own authority and signatures; verification owns observed coverage; design/module plan own rationale and proposals; publishing owns delivery. Keep editing, saving, application, and verification distinct. Planned upstream APIs and another project's selected floor do not change this project's supported contract.

Dependency changes follow [integration](docs/integration.md#update-a-dependency). Sharing or releasing an artifact follows [publishing](docs/publishing.md). Passing checks grants neither publication authority nor permission to change a running installation. Contributions are under Apache-2.0; dependencies and upstream artwork retain their own terms.
