# Recipe modules and book presentation

The book adaptation is implemented; module extraction remains a design direction, not a released API or implemented extraction. Cookery, Diegesis, and re:form remain required under the [integration contract](integration.md). This plan does not change saved identifiers or make those dependencies optional.

## Keep discovery independent of a recipe provider

The future standalone cookbook should own the held book, real-item tray, Auto/manual source selection, matching and near matches, favorites, and common presentation. Cookery becomes a provider module. A Minecraft module adds ordinary crafting, furnace, smoker, and campfire recipes whose results are food.

A module should publish immutable views of the loaded native recipes, retaining the module, original recipe ID, recipe method, input layout and alternatives, required quantities, result stack and components, vessels or remainders, contextual requirements, and any processing parameters. Shaped crafting must retain its pattern and holes; a compact shapeless display must not imply a shaped recipe. Drawing must consume an existing publication rather than scan the recipe manager.

Modules own provider-specific interpretation and readiness. The core must not import optional providers or load their classes when absent. The absence of an optional future module is different from an incompatible installed provider. The current required-provider policy does not change until extraction is selected and qualified.

Native processors remain the cooking and crafting authority. The cookbook does not execute recipes, simulate quality as a promise, replace native recipe registration, or add another inventory writer or transport. Inventory/tray behavior and saved favorites must survive this change.

## Future food-output admission

This section defines the future module design. The current adapter selects the four supported Cookery recipe classes and excludes cookbook acquisition; it does not apply a general food-only output filter. A result without food properties can still appear with nutrition unavailable. Do not describe a future Minecraft module or placed-food classification as implemented support.

The food test applies to the output. Inedible ingredients such as sugar or a bucket of milk can still belong to a food recipe. Direct food components cover ordinary edible items; explicit, verified module rules cover placed edible foods such as cake, which an item-only food-component test would miss. Show serving versus whole-item nutrition explicitly for those foods. A block, drink action, food-related tag, or kitchen ingredient is not sufficient evidence by itself that the result is edible.

Do not exclude a real food solely because it has a harmful effect or unusual nutrition. Do exclude nonfood processing results, even when Cookery registers them at a cooking station. Fuel and containers remain distinct contextual roles rather than silently becoming edible ingredients. Other processor integrations need an actual module contract, not a broad list of everything shown by a recipe viewer.

## Current Cookery presentation and its research basis

Review of the selected Cookery 1.7 NeoForge JAR and its recipe JSONs, together with the [1.21.1 source](https://github.com/KaleidoscopeMods/KaleidoscopeCookery/tree/a5ad58a214e753143cc597cc59a41fbe61ea981d), establishes these presentation rules. This is source and artifact inspection, not a new JEI/EMI game capture.

| Category          | Existing JEI/EMI presentation                                                              | Implemented cookbook presentation                                          |
| ----------------- | ------------------------------------------------------------------------------------------ | -------------------------------------------------------------------------- |
| Wok               | Nine-position, three-column input region, separate carrier and output, and stir-fry count. | Compact square cells, up to three columns; preserve repeated requirements. |
| Flexible wok      | The same padded region, with `*` on nonempty requirements.                                 | Compact square cells, up to three columns; omit empty padding.             |
| Stockpot          | Nine-position, three-column input region, separate soup base, carrier, and output.         | Compact square cells; base and vessel stay outside the ingredient quota.   |
| Flexible stockpot | The same padded region and separate requirements, with `*` on nonempty inputs.             | Compact square cells plus the separate base and vessel.                    |

Recipe-viewer integrations are design references, not mandatory cookbook dependencies or a registry to scrape. The stockpot adapters can also synthesize Farmer’s Delight compatibility displays; those are distinct from the recipe-manager entries currently indexed here and are not a new provider selected by this proposal.

The native recipe lists are padded to nine positions. In the reviewed packaged defaults, all 27 flexible wok recipes and 28 flexible stockpot recipes have one to three authored requirements. Flex matching deduplicates input item identity before matching; it is not a recipe that accepts arbitrary extra ingredient types. Its native cooking path also evaluates quality from the actual inputs, recipe ID, and server seed, so showing one cell per required type must not imply that all quantities yield identical quality. Tooltips and narration must explain the requirement rather than equating the asterisk with an ordinary exact stack count.

Ingredient tooltips contain names and alternatives, without repeating per-cell quantities or readiness prose. Each current input position represents one required unit; a bright red bar marks a missing position without an overlaid number. Read provides complete quantities and missing amounts. Ordinary wrapped recipe titles have no duplicate tooltip; truncated titles and footer values retain a full-text fallback. These compact ingredient views should fit the current recipes without ingredient pagination. Severe scale changes and long localized titles still require actual geometry checks; do not assume every future module fits a 3×3 region.

## Group quantity variants without changing recipes

The reviewed defaults contain 23 candidate single-input batch families: 19 wok families and four stockpot families, totaling 207 concrete recipes. For example, the nine porkchop recipes consume one through nine raw porkchops and return the corresponding number of cooked porkchops. These counts come from the inspected defaults, before any future food-only filtering or data-pack changes; they are not the number of eligible families in a running pack.

Present a compatible family as one entry with an explicit batch selection. Changing the selection must resolve to an actual member recipe and show its precise inputs and output count. Preserve original recipe IDs and favorites; grouping is a presentation projection, not a new recipe or a migration that replaces existing IDs. Match each real member against the selected stock before choosing a ready or near-match representative. Do not sum shortages across family members or hide an available small batch behind an unavailable large one.

The reviewed strict batch path assembles the concrete recipe output; the separate flex path performs native quality evaluation. The porkchop quantity selector must not be described as a quality selector.

Group only when the module can establish equivalent ingredient predicates, station/method, base and vessel requirements, result identity and components, yield relationship, and processing/quality conditions. A shared output name, recipe path suffix, or similar icon is insufficient. Keep differences visible or leave recipes separate. The packaged JSONs establish proportional quantities for the identified candidates, not a universal quality guarantee. Cookery's own EMI adapter registers recipes individually; cookbook grouping is an additional presentation feature.

## Keep the Diegesis bridge extractable

Cooking: The Book implements a client-only Diegesis book extension without a fork or copied book renderer. [Architecture](architecture.md#optional-native-book-adaptation) describes the package boundary and hooks. Extraction into another mod or an upstream contribution remains a separate decision.

Keep generic book-action descriptors, page placements, appearance policy, callback dispatch, and compatibility checks separate from Cookery, recipe matching, preferences, and saved state. Mixins should contain only the necessary injection/access glue. A Cooking: The Book adapter supplies Favorite, Show favorites, Read, and the original command callbacks. A later separate extensions mod or upstream contribution should not need Cooking: The Book's recipe types or data format.

Use the existing animated page and native input coordinates. Actions must be dispatched outside drawing and validate the live page, current publication, enabled state, and retirement. Prevent stale hit regions, double dispatch, accidental book dragging, and item-cursor transfers through controls. Keep keyboard access, tooltip names, narration, and explicit close behavior.

Diegesis's default red ribbon closes the book. The adapted book replaces its drawing and hit behavior with a conditional favorite bookmark, while keeping a separate Close control and Escape available. Unattached books retain their defaults. Arrow appearance and hit targets should share one geometry policy; a smaller visible arrow need not become a difficult click target.

Reviewed book implementations may enable the bridge. An unrecognized future Diegesis implementation should retain the current toolbar/native behavior with a useful compatibility explanation rather than receive unchecked private injections. This separates broad provider admission from qualification of an internal UI bridge.

## Fix local layout before adding hooks

Compact native-page grids show ingredient requirements without text-row pagination. Numeric nutrition rounds to at most one decimal, keeps each icon and amount together, and fits both pairs on one line without altering the cached food data. The optional proportional row and exact-value narration remain.

Use one measured layout for text wrapping, row positions, footer bounds, pagination where still needed, and hit regions. Cache it by recipe/publication, actual page dimensions, font/language/resources, text scale, and relevant preferences. Do not count invented blank space as available. Earlier recording-canvas checks used 112×150 while Diegesis’s native page is 72×96. Current layout checks use the real dimensions and font rules; graphics and input require separate native evidence.

Compat's Questlog adapter is a useful ownership pattern: it measures wrapped lines at the current width, caches them with the row, and uses the resulting geometry for rendering and interaction. It is a separate 2D GUI integration, not a Diegesis dependency or a reusable 3D page renderer. Reuse the measurement principle rather than its Questlog-specific implementation.

## Next decision

The implemented book bridge and presentation precede any separately selected module extraction. See [architecture](architecture.md#optional-native-book-adaptation) for the actual package boundary, [usage](usage.md) for controls, and [verification](verification.md) for observed scope. This document does not select a save migration, provider update, public release, or pack rollout.
