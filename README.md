# Cooking: The Book

Find Cookery recipes from the ingredients you have. Open a held cookbook, add real items to its nine-slot tray to narrow the suggestions, and save favorites on the book. It supports normal and flexible **wok and stockpot** recipes. Browsing does not cook or consume ingredients.

<a id="target-and-dependencies"></a>
<a id="install-and-open-the-cookbook"></a>

## Install

This is an **alpha**. Since 0.2, the item and settings IDs differ from 0.1; those older books and settings are not migrated automatically. Back up your world before changing versions. [Verification](docs/verification.md#current-development) records the tested builds and remaining limits.

This guide follows the current source. For an earlier published build, use the dependency versions in its release notes.

Use **Minecraft 1.21.1**, **Java 21**, and **NeoForge 21.1.265 or a compatible later 21.1 build**. Install Cooking: The Book and all three dependencies on **both the client and server**:

| Mod                                                                                    | Version to choose                                                                                                                                                         |
| -------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| [Cooking: The Book](https://github.com/inherent-design/cooking-the-book/releases)      | Download the runtime JAR from GitHub Releases, or [build from source](docs/development.md#build-from-source). Do not install `-sources.jar`.                              |
| [Kaleidoscope Cookery](https://modrinth.com/mod/kaleidoscope-cookery/version/COtTVhOl) | The 1.7 family; built and tested with 1.7.0.                                                                                                                              |
| [Diegesis API](https://modrinth.com/mod/diegesis-api/version/rU1INjqu)                 | Requires beta.23 or later numeric 1.0.0 beta. The exact build baseline and tested scope are in the integration and verification guides. Use the same build on both sides. |
| [re:form](https://github.com/inherent-design/reform/releases/tag/v0.9.1)               | Stable **0.9.1 or later 0.9**. Choose the **Minecraft 1.21.1 NeoForge runtime JAR**.                                                                                      |

Do not install the earlier Stock-Aid mod alongside this alpha. [Compatibility](docs/integration.md) explains the exact version rules and startup recovery. Settings are optional; you can start browsing immediately.

<a id="cookbook-workflow"></a>

## Open the book and find a dish

1. Craft **Cooking: The Book** with one ordinary book and one bowl in any arrangement. You can also heat and oil a Cookery wok, add **one book and no other ingredients**, and stir it three times over ten seconds. Sneak-use a kitchen shovel to take out the cookbook. With cheats or operator permission, use `/give @s cooking_the_book:cookbook`.
2. Hold the cookbook and use it, normally with right-click. A new book selects **Auto**: an empty tray includes your inventory; adding items switches suggestions to the tray; clearing it includes inventory again.
3. Move **real items** between the nine-slot tray and your inventory. **Return all to inventory** recovers them only when the entire return fits. The inventory drawer starts closed by default; click its tab to open it over the book.
4. Select a recipe on the left to inspect its result and requirements on the right. Open **Filters** for Auto, **Tray only**, or **Tray + inventory**, and a missing-ingredient limit from 0 to 3. The default is 1. Manual sources stay selected when the tray changes. Hide flex recipes or sort by food values or effect duration on the right page. Its × or Escape returns to recipe details.
5. Use **Search recipes** to filter while typing. Its trailing × clears the query and closes the field. Toggle **Favorite recipe** to save a recipe on this book. The left bookmark switches between **Show favorites** and **Show suggestions**.

A limit of 0 shows recipes whose ingredients and serving vessel are available. With a positive limit, suggestions can use some of your stock and lack up to that many ingredient types. Two missing units of rice count as one missing type. Bright red bars beneath ingredient cells show the missing units.

**Ready** describes the selected stock, not the cooking station. Check the separately shown soup base and prepare the station yourself. The book does not support ordinary crafting or furnace recipes as dish suggestions.

Upgrading from 0.3.1 keeps your books, items, favorites, and saved settings. Book and tray percentages now use a smaller book and larger tray as their 100% standards. [Adjust the view](docs/usage.md#move-or-enlarge-the-book) if you prefer the earlier sizes.

## Inspect batches, nutrition, and settings

A small `+` beside a suggestion opens its batch choices. Select one to inspect that recipe's amounts while keeping the choices open. The arrow below the grid returns to the list. Hover ingredient cells for names and alternatives; flexible requirements carry `*`.

**Sort by** defaults to Suggested: ready stock, fewer missing ingredient types, then dish name. Choose Hunger, Saturation, Hunger + saturation, or Effect duration and select Asc or Desc. These query choices reset when the book session closes. Favorites and batch choices use the same filters without deleting saved favorites.

Food effects appear below the recipe's ingredients. Hover the blue effect name, duration icon, or time for native-style details; Tab also reaches these information rows. With Effect duration sorting, each suggestion shows its representative effect icon and time. Values describe the displayed recipe item, not a simulation of eating it.

The two nutrition icons show **+hunger** and **+saturation** per result item. **Read recipe** asks Minecraft's narrator to read the requirements and missing amounts. It appears only when system/UI narration and a working speech engine are enabled. Tab and Shift-Tab move between actions; Enter or Space activates one.

Open **Settings**, edit the draft, then choose **Save and apply** and inspect its result. Text, nutrition, and a changed default missing limit update the open book. Book size, tray size, gap, tilt, drawer opening, and selection memory take effect after closing and reopening it. Favorites and tray contents stay on the book; selection memory lasts only for the game session.

Drag empty paper to move the book, drag its upper-right cover corner to resize it, and right-click empty paper to reset size and position. Collapse the inventory drawer for more reading space. [The player guide](docs/usage.md#move-or-enlarge-the-book) covers the view controls.

## If the result differs

| What you see                                  | What to check or do                                                                                                                             |
| --------------------------------------------- | ----------------------------------------------------------------------------------------------------------------------------------------------- |
| No suggestions                                | Check the source, Search text, ingredients, and missing limit. An empty manual Tray only source stays empty.                                    |
| A recipe needs only a vessel                  | Add the serving vessel to the selected stock. The missing limit counts ingredient types, not vessels or soup bases.                             |
| A favorite is unavailable                     | A recipe may have changed or disappeared after reload. You can remove that favorite.                                                            |
| Saved view or drawer behavior has not changed | Close and reopen the book. Saving does not replace an already open scene.                                                                       |
| Inventory full                                | Make room for the complete return, then try again. The tray stays intact when the return cannot fit.                                            |
| Settings unavailable, check config/menu       | Open Settings for diagnostics. Preserve and repair the file, then use Retry. The book does not replace invalid settings with defaults.          |
| An item action appears to do nothing          | Let the display settle, then inspect the tray and inventory before trying again. A rapid action can be refused silently while the book updates. |

For more help, see [player recovery](docs/usage.md#recover-from-a-problem) or [startup recovery](docs/integration.md#recover-from-startup-refusal). Report bugs through [GitHub issues](https://github.com/inherent-design/cooking-the-book/issues), including the build, dependencies, selected source, expected result, and what happened. Report vulnerabilities privately using [Security](SECURITY.md).

<a id="documentation"></a>

## Develop or go deeper

| Task                                  | Guide                                                                                                                           |
| ------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------- |
| Use the book and change settings      | [Player guide](docs/usage.md)                                                                                                   |
| Choose dependencies                   | [Integration](docs/integration.md)                                                                                              |
| Build, change artwork, or contribute  | [Development](docs/development.md) and [contributing](CONTRIBUTING.md)                                                          |
| Change code or controls               | [Architecture](docs/architecture.md), [developer reference](docs/developer-api.md), and [interface guidance](docs/interface.md) |
| Run checks or inspect tested coverage | [Testing](docs/testing.md) and [verification](docs/verification.md)                                                             |
| Understand design or proposed modules | [Design](docs/design.md) and [module plan](docs/recipe-modules.md)                                                              |
| Prepare a delivery                    | [Publishing](docs/publishing.md)                                                                                                |

Own code is [Apache-2.0](LICENSE). Dependencies and their assets keep their upstream terms and are not bundled. [NOTICE](NOTICE) and the accompanying license files retain artwork credits and applicable terms.
