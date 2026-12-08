# Security

## Report a vulnerability

Use [GitHub's private security reporting](https://github.com/inherent-design/cooking-the-book/security/advisories/new). Do not post credentials, player data, or a working exploit publicly. If private reporting is unavailable, open a minimal issue requesting private contact without the exploit details.

Include the exact release or commit, dependency versions, affected client/server side, reproduction, and likely consequence. Maintainers need that identity to review the affected code; a version range alone does not reproduce an installation. If an action may already have moved items or saved a file, inspect its state before retrying.

## Understand the trust boundary

Cooking: The Book adds server command logic over Diegesis's transport and state lifecycle; client suggestions and preferences do not authorize item mutation. Report failures involving ownership, stale requests, item conservation, source validation, or dependency admission. [Architecture](docs/architecture.md) describes these boundaries, and [integration](docs/integration.md) describes startup refusal and recovery.

## Review dependency findings

CI scans resolved runtime/API-contract inventories and source secrets with Trivy. [Scanner settings](trivy.yaml) own the HIGH/CRITICAL threshold for both local and shared-workflow scans. Empty/incomplete inventories, unreviewed findings, changed affected versions, expired reviews, and source secrets fail the configured gates. Build-plugin supply-chain review is separate from that runtime inventory.

The exact [provided-runtime policy](security-policy.json) classifies specific unresolved findings by ID, package, version, owner, and expiry. The shared scanner reads that original policy and verifies required packages against [the integration pins](gradle/integrations.json); there is no second allowlist. Findings remain visible; classification is neither a suppression nor proof of safety. Cooking: The Book does not bundle or substitute Minecraft/NeoForge's platform libraries. Review exposure and upstream remediation before changing those libraries rather than treating an untested replacement as a fix.

[Verification](docs/verification.md#current-development) records the checked snapshot, scan outcome, and limits. A passing policy check is not a zero-vulnerability claim or a promise that every future dependency build has been reviewed.
