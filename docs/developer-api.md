# Developer reference

This is an implementation reference for contributors, not a stable external modding SDK. Cooking: The Book distributes a mod JAR and a source JAR; it does not publish a separately versioned API artifact. Names below refer to `design.inherent.cooking_the_book` unless a package is shown. [Architecture](architecture.md) defines who may read and write state.

## Read and match recipes

| Entry point                                                    | Inputs                                                     | Result, effects, and failure                                                                                                                                                                           |
| -------------------------------------------------------------- | ---------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| `RecipeCatalog.isCookery(Recipe<?>)`                           | A non-null recipe.                                         | True for the four supported Cookery recipe classes when their result is not the cookbook. The acquisition recipe stays loaded for cooking but is excluded from suggestions and favorite admission.     |
| `RecipeCatalog.read(RecipeManager, HolderLookup.Provider)`     | Loaded recipe manager and matching registry lookup.        | Recipe-ID-sorted list of supported entries. Throws `IllegalStateException` if a recipe exceeds nine nonempty positions. Reads recipes without cooking or moving items.                                 |
| `RecipeCatalog.match(Entry, List<ItemStack>)`                  | One entry and available stock.                             | A match with shortages and vessel availability. Does not mutate the supplied stacks.                                                                                                                   |
| `RecipeCatalog.suggestions(List<Entry>, List<ItemStack>, int)` | Entries, stock, and a missing-type limit from 0 through 9. | Eligible matches sorted by stock readiness, missing types, result name, and recipe ID. Throws `IllegalArgumentException` outside that range. The player control deliberately exposes only 0 through 3. |

Use these with initialized game registries and a consistent stock snapshot on the owning game thread. Do not read a changing live inventory concurrently, run recipe enumeration during drawing, or treat a match as permission to transfer items.

`Entry` contains `id`, `station`, `flexible`, `ingredients`, `vessel`, nullable `soupBase`, `result`, and position `groups`. Its constructor copies the ingredient list, result stack, and groups array; result/groups accessors return copies. Ingredient predicates come from the loaded recipe rather than a flattened list of item names.

`Match` contains `recipe` (the entry), `missingTypes`, `matchedUnits`, a copied `missingByPosition` array, and `vesselAvailable`. Each position shortage is 0 or 1; repeated positions are grouped when presenting type and quantity deficits. `stockReady()` requires zero missing types and an available or unnecessary vessel. `eligible(limit)` accepts ready stock, or a positive limit with some matched ingredient units and no more than that many short types. Soup-base/station readiness is not part of this boolean.

Flex allocation deduplicates stock by item identity, retaining component alternatives for predicate testing. Normal allocation uses actual counts. A vessel is available only if one matching unit can be reserved without increasing short types or reducing matched ingredient units.

### Minimal inspection example

This complete helper belongs inside an initialized Cooking: The Book development classpath. Call it on the server thread with a live `ServerLevel` and an inventory snapshot. It returns suggestions and has no inventory or cooking effect:

```java
import design.inherent.cooking_the_book.RecipeCatalog;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;

public final class InspectCookeryRecipes {
    public static List<RecipeCatalog.Match> fromStock(
            ServerLevel level, List<ItemStack> stockSnapshot) {
        List<RecipeCatalog.Entry> entries = RecipeCatalog.read(
                level.getRecipeManager(), level.registryAccess());
        return RecipeCatalog.suggestions(entries, stockSnapshot, 1);
    }
}
```

Save it as `InspectCookeryRecipes.java` when compiling it. This is an internal usage example, not an additional runtime feature or a promise that another installed mod can link against this API unchanged.

## Allocate ingredient units

`IngredientAllocation.allocate(int[] group, int[] counts, boolean[][] accepts)` works without Minecraft objects. `group[p]` identifies the requirement group for recipe position `p`; `counts[s]` is the nonnegative quantity in stock bucket `s`; `accepts[p][s]` says whether that bucket can satisfy that position.

There may be at most nine positions. Group IDs must be from zero through position-count minus one; the predicate matrix must have one row per position and one column per stock bucket. Invalid dimensions, groups, or negative counts throw `IllegalArgumentException`. Supply non-null arrays. The inputs are not modified.

`Result.stockForPosition()` maps each position to a stock-bucket index or `-1` when unmatched. `missingTypes` counts groups with any unmatched position; `matchedUnits` counts matched positions. The allocator prioritizes complete groups and then matched units, never reusing one stock unit. The result constructor and accessor copy the assignment array.

## Book state and server actions

`Cookbook.ID` is `cooking_the_book:cookbook`; `Cookbook.SLOTS` is nine. `Cookbook.slot(index)` identifies a slot in the `tray` group; valid tray indices are 0 through 8. `Cookbook.station()` is available after registration and otherwise throws `IllegalStateException`. Diegesis owns the active station and persistence; do not bypass that writer by saving another held-stack copy.

| Station data key    | Meaning                                                                                                                     |
| ------------------- | --------------------------------------------------------------------------------------------------------------------------- |
| `book_id`           | Server-issued UUID, created on first open when absent.                                                                      |
| `source`            | `auto`, `tray`, or `all`. Missing or unrecognized values normalize to Auto on open; valid older manual values are retained. |
| `favorites`         | List of recipe-ID strings, with at most 512 read/retained through ordinary actions.                                         |
| `revision`          | Long revision incremented for tray changes and accepted source/favorite/return mutations.                                   |
| `result`, `message` | Latest action code and readable feedback; cleared by a later accepted mutation before any new result is stored.             |

Custom actions use the original Diegesis transport. Before handling one, `CookbookLogic` requires server-side execution, the same level, an active user, the expected held book, and the identical held stack. Failed context checks return without mutation. Every request must carry the current long `revision`; missing or stale revisions produce `stale` instead of executing the action.

| Action ID                                  | Additional input | Effect or refusal                                                                                                                                                                                |
| ------------------------------------------ | ---------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| `source_auto`, `source_tray`, `source_all` | None.            | Persist that mode and increment the revision.                                                                                                                                                    |
| `favorite`                                 | `recipe` string. | Toggle an existing favorite. Adding requires a valid loaded supported recipe; references longer than 256 characters or invalid IDs are refused. An unavailable existing favorite can be removed. |
| `return_all`                               | None.            | Plan a complete transfer into ordinary slots 0 through 35, preserving a main-hand held slot. If it cannot all fit, keep the tray intact. Accepted return clears all tray slots.                  |

Codes are `stale`, `invalid_recipe`, `missing_recipe`, `favorites_full`, `inventory_full`, `returned`, and `unknown_action`. Keep them stable when editing human copy. A `stale` refusal has an empty `message` and no visible notification; it neither executes nor automatically retries the action. Refusal feedback can update result/message without incrementing the mutation revision; clients must not mistake that for authorization to replay a successful operation.

## Client publication and preferences

`client.CookbookSource` is package-private. It caches the recipe index and current stock/data snapshot, uses the declared source mode, and publishes pages/matches on relevant changes. Book memory waits for synchronized identity; selection is client-session presentation, not persistent favorite state.

`CookbookSettings.SCHEMA` owns the alpha `Values` record: `missingIngredients`, `openInventory`, `rememberSelection`, `textScale`, `tilt`, enum `nutrition` (`NUMBERS`/`ICONS`), `bookScale`, `trayScale`, and `trayGap`. Schema 2 uses the declared `CookbookSettings.HISTORY` route from the exact six-field schema 1. Its pure transform copies those six values and adds 100/100/12. Invalid historical input remains invalid. Defaults and application timing belong in [usage](usage.md#change-client-settings).

`ClientReform.preferences(history, MigrationOptions.automatic())` retains the same document-derived file, original owner, conditional writer, and recovery path. The stored-shape upgrade preserves settings without an old runtime/API shim. `client.CookbookPreferences.current()` reads `ClientPreferences.active().value()` and remains empty when no active publication exists. Icon row stores the value `ICONS`.

The form uses exact schema-bound references and one immutable `FormSpec`, with typed entry facts attached to the same factory. `screen(parent)` creates `ClientWorkspacePresentation` without Home and selects `new DestinationId(form.route())` as its initial destination. The workflow retains its owner/editor, diagnostics, Retry, and exact parent return; do not navigate before its screen is current. Registration and opening use the admitted client thread. Neither a form declaration nor opening an invalid source authorizes a replacement write.

`client.CookbookPaperFilters` declares the current page-aligned paper through the internal `BookBinding.Paper`/`Caption`/`Action` ports. The bridge owns projection and paint; the consumer owns the original readback, commands, and lifetime. The separate `CookbookFilters` fallback uses a document-free `ManagedScreen` and `SegmentedChoiceParts<Integer>` over the same browsing limit. [Architecture](architecture.md#recipe-filter-presentation) owns their authority and retirement contracts; [usage](usage.md#choose-which-stock-to-search) owns the controls. Neither port constitutes a re:form 3D backend.

`RuntimeAdmission` is package-private even though some nested types/methods are public. Its internal decisions are `BASELINE_VERSION`, `COMPATIBLE_ATTEMPT`, or `REFUSED`; an admitted version does not establish binary or gameplay compatibility. [Integration](integration.md) owns its generated input and provider contract. Do not infer a public dependency-selection API from the probe source set.

### Recipe-query and effect facts

`RecipeQuery.State` is session-local. `RecipeQuery.compare` keeps unknown values last, reverses only a known metric, and uses names/IDs as stable ties. Suggested retains ready/missing/name/ID order. `CookbookSource` filters concrete entries first, retains saved favorites separately, and publishes the ordered pages without changing batch equivalence.

`RecipeFacts` is an internal copied-output snapshot. Supported consumption sources are food effects, actual potion items, and suspicious stew. Chance, raw duration, infinite/instant status, effect identity, and source remain distinct. Attribute/name/duration tooltips use supported native helpers; do not cast a Diegesis screen to an inventory effect screen or add an inventory-screen mixin. The game’s effect atlas supplies the representative sprite. These queries do not broaden the catalog to vanilla food recipes or create a module framework.

The bridge’s `BookBinding.Summary`, information actions, publication revision, and pointer-mode callback keep presentation generic. No Cookery lookup belongs there. Information targets are read-only and use the current page transform for hover/focus, with the original tooltip owner and no click-side effect.

## Adapt the client book

`design.inherent.diegesisbook` isolates the optional client presentation bridge. Its public Java visibility supports internal separation and possible later extraction; it is not a separately supported extension SDK. Calls belong to the owning client lifecycle, not concurrent workers or a server handler.

| Type                                   | Contract                                                                                                                                                                                                                                                                                                                                                                              |
| -------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| `BookBinding`                          | Supplies actions, callbacks, optional query/paper, keyboard focus, and `acceptsInput()`. Action centers use coordinates relative to the 144×96 spread and may extend outside it. The semantic role chooses themed presentation; an optional face can differ from the complete tooltip/narration label. `Edge` is explicitly TOP, OUTER_RIGHT, or PAPER.                               |
| `BookBinding.Paper` / `Caption`        | `paper()` defaults to empty. Paper declares its origin, extent, and copied caption list in the right page's plane. Captions supply position, wrap width, scale, and text. `replacesPage` suppresses original right-page content; its convenience constructor keeps the separate-paper default. Its rectangle and an Action's center-based bounds use distinct coordinate conventions. |
| `ExtendedBook`                         | Attaches a binding only to an explicitly owned book. It forwards query input and explicit screen-pointer/click coordinates through the reviewed mixin. Unattached books retain their behavior.                                                                                                                                                                                        |
| `BookTextInput`                        | Supplies UI-local text/caret/selection facts. `open` starts or resumes input; `blur` keeps nonempty input expanded; `clear` removes the query and collapses it; `close` retires the input. Update measured display facts outside paint.                                                                                                                                               |
| `BookExtension` / `MeasuredList`       | Reuse the original animated sheet, selection, and variant memory. One measured list layout drives drawing, hit tests, page count, and restoration; language/resource changes invalidate cached measurements.                                                                                                                                                                          |
| `NativeBookAccess` / `BookMixinPlugin` | Contain version-bound private access and exact implementation admission. Changed unreviewed classes keep the native/toolbar fallback; broad beta admission is not permission to bypass this guard.                                                                                                                                                                                    |

`client.CookbookSearchInput` uses Minecraft's `EditBox` and re:form's public `UiTextBuffer`; it updates the original Diegesis query. It is not a second matcher or a configuration document. The book host owns its callback/input lifetime, and close detaches the listener. The bridge reads `StationView.isPointerHeld()` and forwards actual typing-focus transitions through `DiegesisClient.textInput(boolean)`. It releases the request on blur/clear/close while guarding the active request identity; retained nonempty text does not keep typing active. These calls require Diegesis beta.23 and do not establish headset support.

`client.BatchFamilies` is an internal read-only projection over actual Cookery recipes. It groups only equivalent repeated ordinary inputs with a one-unit anchor, unique batch sizes, matching output components/yield, and equal station/base/vessel/processing conditions. It retains every real recipe ID and favorite. A shared result name or path suffix is not a grouping contract. [The module plan](recipe-modules.md) records future extraction separately from this implementation.
