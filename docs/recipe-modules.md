# Recipe modules and book presentation

This document records a future recipe-provider design. **Module extraction is not implemented.** The current mod supports Cookery's normal/flexible wok and stockpot recipes and requires Cookery, Diegesis, and re:form. [Usage](usage.md) describes the existing book; [architecture](architecture.md) and [developer reference](developer-api.md) own its implementation.

## Proposed standalone cookbook

Keep the held book, real-item tray, Auto/manual source selection, near matches, favorites, and common presentation in the core. Cookery would become a provider module. A Minecraft module would add crafting, furnace, smoker, and campfire recipes with food outputs, including explicit rules for placed foods such as cake.

A module would publish immutable views of the actual loaded recipes. Retain the provider and original recipe ID, method, alternatives, quantities, input layout, result components/count, vessels or remainders, contextual requirements, and processing parameters. A shaped recipe must keep its pattern and holes; a compact shapeless grid must not imply a shaped recipe. Drawing reads a publication rather than scanning the recipe manager.

Modules would interpret provider-specific requirements and readiness. An absent optional module differs from an incompatible installed provider, and optional provider classes must not load when that provider is absent. The current mandatory dependencies stay mandatory until an extraction is explicitly selected and tested. No optional-module API, loading policy, or distribution exists yet.

Cooking and crafting remain with the original processors. The cookbook must not execute a suggestion, promise a cooking quality, replace recipe registration, or create another inventory writer or transport. An extraction must explicitly address saved recipe IDs, tray contents, favorites, and any deliberate alpha format break.

## Food-output admission

The current adapter excludes cookbook acquisition but does not apply a general food-only filter. A supported Cookery recipe can appear without food properties, with nutrition shown as unavailable. Food-only admission below is a **future module rule**, not current coverage.

Judge the output rather than every ingredient. Inedible sugar or a milk bucket can belong to a food recipe. Use actual food components for ordinary edible items and explicit module rules for placed edible foods, which an item-only component test would miss. State whether nutrition is per serving or per whole item.

Do not reject edible food merely because it has harmful effects or unusual nutrition. Conversely, a kitchen tag, drink animation, or cooking-station recipe does not establish edibility. Keep fuel, vessels, and containers as separate requirements. Other processors need their own contract rather than inheriting everything a recipe viewer displays.

## Preserve recipe meaning in the display

The current four Cookery categories use compact square ingredient cells with at most three columns. Ordinary repeated requirements keep separate positions; flexible requirements carry `*`, reflecting Cookery's item-identity deduplication. Base and vessel requirements stay outside the ingredient quota. The original recipes and cooking behavior remain unchanged.

A future module must preserve the same distinction between appearance and matching. A compact grid must not imply shaped crafting. A flexible requirement must not imply that arbitrary extra types are accepted or that every quantity produces identical quality. Keep names and alternatives in hover text, precise quantities and shortages available to Read, and a full-text fallback for truncated content. Do not assume every future recipe fits the current 3×3 region.

The recipe-viewer research compared the selected Cookery 1.7 artifact and its JEI/EMI adapters with the cookbook proposal. Those integrations are references, not dependencies or registries to scrape. Detailed historical category layouts and packaged-default counts remain in Git at `4005a4b:docs/recipe-modules.md`; they do not describe every running data pack.

## Group equivalent quantity variants conservatively

The implemented `BatchFamilies` projection groups only equivalent repeated ordinary-input recipes with an unambiguous one-unit anchor and unique batch sizes. Every page, favorite, and selection retains a real recipe ID. [Architecture](architecture.md#optional-native-book-adaptation) owns that implementation; [usage](usage.md#understand-ingredient-cells-and-batches) explains the player controls.

Keep this rule in future modules: ingredient predicates, method, base/vessel, output components, yield relationship, and processing/quality conditions must actually match. Similar names or path suffixes are insufficient. Resolve each choice to a real member and match its own stock; do not hide a ready small batch behind an unavailable large one or sum shortages across members. A quantity selector is not a quality selector.

## Keep the presentation bridge separate

The client-only `design.inherent.diegesisbook` package isolates the book adaptation without copying Diegesis's renderer. Its generic binding, placement, callbacks, and compatibility checks stay separate from Cookery types, preferences, and saved state. [The developer reference](developer-api.md#adapt-the-client-book) owns the current ports; they are internal separation points, not a released extension SDK.

An upstream contribution or separate extensions mod would need its own selected contract and qualification. Preserve unattached-book behavior and implementation admission, original animated page transforms, matched draw/hit geometry, explicit input lifetime, keyboard actions, and retirement. Do not bypass a changed upstream implementation merely because its version is admitted.

Before adding another hook, check whether the current page dimensions, measured text, public scene transforms, or existing bindings already support the task. Measure wrapping and hit regions together and invalidate cached layouts on relevant font/language/resource changes. The native page is 72×96; historical larger recording canvases do not establish what fits there.

## Next decision

Select module boundaries, food rules, saved-data policy, and affected acceptance checks before implementing extraction. A user-selectable alternative Filters host, live tilt/zoom controls, additional access modes, or a configurable theme are also separate choices. This plan does not authorize dependency changes, publication, or a pack rollout.
