# Cooking: The Book

Find Cookery recipes from the ingredients you have. Open a held cookbook to review suggestions, put real items in its nine-slot tray to narrow the search, and save recipes as favorites on the book.

Cooking: The Book supports normal and flexible **wok and stockpot** recipes. It helps you choose a dish; browsing does not consume ingredients or start cooking.

<a id="target-and-dependencies"></a>
<a id="install-and-open-the-cookbook"></a>

## Install

This source is the 0.2 alpha development line, using the reviewed private re:form 0.7 candidate; it is not a public 0.2 release. Its renamed mod, item, resource, and configuration identifiers have no aliases for earlier alphas. [Alpha compatibility](docs/integration.md#alpha-clean-break) explains the boundary; use a disposable test profile when evaluating development builds.

Use **Minecraft 1.21.1**, **Java 21**, and **NeoForge 21.1.265 or a compatible later 21.1 build**. Install matching NeoForge JARs on **both the client and server**:

| Mod                                                                                    | Version choice                                                                                                                                         |
| -------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------ |
| [Cooking: The Book](https://github.com/inherent-design/cooking-the-book/releases)      | The installable JAR, not `-sources.jar`.                                                                                                               |
| [Kaleidoscope Cookery](https://modrinth.com/mod/kaleidoscope-cookery/version/COtTVhOl) | 1.7 family; built and checked with 1.7.0.                                                                                                              |
| [Diegesis API](https://modrinth.com/mod/diegesis-api/version/BmVVo8me)                 | Built and checked with beta.21. Later numeric 1.0.0 betas are admitted attempts, not verified replacements. Use the same selected build on both sides. |
| [re:form](https://github.com/inherent-design/reform/releases)                          | The exact reviewed `0.7.0-dev.41` candidate for this development build; public 0.6 does not supply its APIs.                                           |

[Compatibility and recovery](docs/integration.md) has the exact version rules and startup diagnostics. After installing the required JARs, open the cookbook directly; Settings are optional.

<a id="cookbook-workflow"></a>

## Open the book and find a dish

1. Craft **Cooking: The Book** with one ordinary book and one bowl in any arrangement. Alternatively, heat and oil a Cookery wok, add one book, and stir it three times over ten seconds. Sneak-use a kitchen shovel to take out the cookbook. This is an exact wok recipe; extra ingredients do not make more cookbooks. With cheats or operator permission, `/give @s cooking_the_book:cookbook` also works.

2. Hold it and use it, normally with right-click. A new book selects **Auto**: with an empty tray, suggestions use your player inventory too. Adding items to the tray narrows Auto to those tray items; clearing the tray includes inventory again.
3. Choose a recipe from the left page to inspect its result and ingredients on the right. **Filters** opens a paper beside the adapted book, where you can select **Tray only**, **Tray + inventory**, or Auto, and allow 0–3 missing ingredient types. The default is 1; 0 shows ready stock only. Manual source choices stay selected through tray changes. Escape closes the paper without closing the book.
4. Use **Search** to narrow the list by text. It expands into a field and filters while you type. The trailing × clears and collapses it. A nonempty query stays visible when editing stops.
5. Toggle the selected recipe's star to save it as a favorite. Use the left bookmark to **Show favorites**, then **Show suggestions** to return. Favorites and tray contents stay on the book when it closes.

Bright red bars under ingredient cells mark missing input units. The left list keeps its **Ready** or missing-type summary. Ready means the selected stock meets the ingredient and vessel check; the separately shown soup base and the cooking station's contents remain your responsibility. A recipe needing two more of one ingredient is short one ingredient type, not two.

For a specific ingredient search, expand the inventory drawer, pick up an inventory stack, and select a tray slot. These are real items. **Return all to inventory** moves them back only if the complete return fits; otherwise the tray stays intact. Closing the book is not a return or clear action.

## Read details and change presentation

Ingredient cells show actual requirements; hover for names and alternatives. A small `+` on a list entry opens its batch choices. Selecting one keeps the choices open and shows that real recipe's amounts on the right; use the back arrow below the grid or click blank space below it to return to the list. The two nutrition icons show **+hunger** and **+saturation** per result item. **Read recipe** asks Minecraft's narrator to read the complete requirements and missing amounts. It appears only when Minecraft's narrator allows system/UI speech and its speech engine is available.

Open **Settings** to change text size, nutrition display, starting tilt, drawer behavior, or selection memory. Edit the draft, then choose **Save and apply** and read its result. Text and nutrition update in the book; tilt, drawer opening, and selection-memory choices take effect after closing and reopening it. You do not need to change a setting to start browsing.

You can drag empty paper to move the open book, drag its upper-right cover corner to resize it, and right-click empty paper to reset its size and position. [The player guide](docs/usage.md) covers the deeper controls, settings, and data behavior.

## If the result differs

| What you see                                               | What to check or do                                                                                                                                                                     |
| ---------------------------------------------------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| No suggestions                                             | Check the selected source, available ingredients, Search text, and missing-ingredient limit. An empty manual Tray only source stays empty.                                              |
| A recipe is missing only its vessel                        | Add the serving vessel to the selected stock. The missing-ingredient limit counts ingredient types, not vessels or soup bases.                                                          |
| A saved favorite is unavailable                            | The recipe may have changed or disappeared after reload. Its reference is retained; you can remove that favorite explicitly.                                                            |
| Settings saved, but tilt or drawer behavior did not change | Close and reopen the book. Editing alone does not save, and saving does not replace an already open scene.                                                                              |
| Return all fails                                           | Make room in ordinary inventory storage. The whole return must fit; no partial transfer is made.                                                                                        |
| Preferences fail to load, or an action result is uncertain | Keep the book and files. Open Settings for diagnostics; repair the reported file problem and use Retry. Inspect the tray/inventory before repeating a transfer that may have succeeded. |

[Player recovery](docs/usage.md#recover-from-a-problem) covers file repair and uncertain outcomes. [Startup recovery](docs/integration.md#recover-from-startup-refusal) covers missing or incompatible providers.

<a id="documentation"></a>

## Go deeper or contribute

| Task                                                            | Guide                                                                                                                           |
| --------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------- |
| Use advanced controls, understand nutrition, or change settings | [Player guide](docs/usage.md)                                                                                                   |
| Select dependencies or diagnose loading                         | [Integration](docs/integration.md)                                                                                              |
| Build, run a development game, or export project artwork        | [Development](docs/development.md)                                                                                              |
| Change behavior or understand state and API boundaries          | [Architecture](docs/architecture.md), [developer reference](docs/developer-api.md), and [interface guidance](docs/interface.md) |
| Run specialized checks or inspect tested scope                  | [Testing](docs/testing.md) and [verification](docs/verification.md)                                                             |
| Review design choices or future recipe modules                  | [Design](docs/design.md) and [module plan](docs/recipe-modules.md)                                                              |
| Contribute or prepare delivery                                  | [Contributing](CONTRIBUTING.md) and [publishing](docs/publishing.md)                                                            |

Report reproducible bugs through [GitHub issues](https://github.com/inherent-design/cooking-the-book/issues). Include the version, selected source, expected and observed behavior, and relevant logs. Report vulnerabilities privately using [Security](SECURITY.md).

Own code is [Apache-2.0](LICENSE). Dependencies and their assets keep their upstream terms; their implementations are not bundled. Artwork credits and applicable licenses are recorded in [NOTICE](NOTICE) and the accompanying license files.
