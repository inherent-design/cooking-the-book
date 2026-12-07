# Contributing

Start with the [README](README.md) to understand the player workflow, then [development](docs/development.md) to build and run the repository. Read the contract relevant to the change; a small correction does not require studying every guide.

## Make a focused change

Explain the problem, resulting behavior, actual checks, and remaining limits in the pull request. Use Conventional Commits such as `fix(book): preserve selection on reopen` or `docs: explain source modes`.

Preserve unrelated work, diagnostic codes, licenses, and useful evidence. Alpha clean breaks can change serialized IDs and configuration formats deliberately; document that boundary rather than maintaining unneeded compatibility shims. Keep server item authority, client presentation, and the existing preferences owner separate. [Architecture](docs/architecture.md), [developer reference](docs/developer-api.md), and [interface guidance](docs/interface.md) own those boundaries. Discuss changes to recipe semantics, item ownership, storage, or access modes before implementing another design.

Do not commit credentials, dependency binaries, personal saves/instances, or upstream material without permission and attribution. [Development](docs/development.md#export-and-wire-artwork) owns artwork source/export/wiring; [publishing](docs/publishing.md#review-artwork-and-metadata) owns its delivery checks.

## Verify what changed

Run the relevant [local checks](docs/development.md#check-the-affected-behavior). Behavior changes need representative positive and refusal/failure cases through the actual owner. A build or screenshot alone does not establish conservation or persistence. Preserve a failed observation when correcting a fixture, and distinguish that correction from a product repair.

For documentation-only work, review source claims, complete examples, formatting, paths/anchors, navigation, descriptive metadata, and the final diff. Do not replace an already shared candidate or release for prose. Dependency changes follow [integration](docs/integration.md#update-a-dependency); release work follows [publishing](docs/publishing.md). Passing a check does not authorize publication or a running-instance change.

## Write for the reader's task

The README completes a useful first-player journey: install, open, find, inspect, favorite, and recover. It must not require a trip through architecture or publishing to finish that slice. Longer guides branch from that journey rather than repeat it.

Give each contract one home. Usage owns deeper player tasks and preference behavior; integration owns dependency policy; development/testing own procedures; architecture/API reference own authority and signatures; verification owns observed results; design and the module plan own rationale and future work; publishing owns delivery. Keep short reminders beside actions where a reader needs them, but link to the full contract instead of writing another manual. Keep prose unwrapped and headings in sentence case.

Distinguish implemented source, published release behavior, proposals, and observed tests. Do not teach an upstream planned API as available or change a dependency floor because another consumer selected it. Use the actual captions and effects; keep editing, saving, application, and verification distinct.

Contributions are under Apache-2.0. The code license does not grant rights to upstream artwork or dependencies. Preserve applicable licenses and credits, and report vulnerabilities through [Security](SECURITY.md).

Artwork follows the same ordinary file workflow: change the image and rebuild. See the [artwork procedure](docs/development.md#export-and-wire-artwork) for paths and display behavior; packaging checks compare against your current files, not a previously accepted drawing.
