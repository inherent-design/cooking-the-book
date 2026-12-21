# Use the cookbook

The [README](../README.md#install-and-open-the-cookbook) completes the first install, open, and recipe-selection journey. This guide covers the deeper controls, settings, and recovery.

## Choose which stock to search

Open **Filters** to replace the right recipe page with the stock, missing-limit, sort, and hide-flex controls. The page uses the book’s own paper, tilt, and input path. Click its ×, press Filters again, or press Escape to return to recipe details. The inventory drawer can overlap the book and retains input priority; its tab opens it explicitly.

| Source           | Ingredients considered                                                                                                            |
| ---------------- | --------------------------------------------------------------------------------------------------------------------------------- |
| Auto             | Tray plus player inventory when the tray is empty; tray only while it contains items. Clearing the tray includes inventory again. |
| Tray only        | Tray items, including an empty tray.                                                                                              |
| Tray + inventory | Tray items plus player inventory, equipment, and offhand. Cookbooks themselves are excluded.                                      |

New books select Auto. Existing books retain their saved choice, and manual choices do not change when the tray changes. Select Auto explicitly if you want its empty/populated behavior.

The nine-slot tray has independent size and cover-gap settings. Its nine slots retain their stored items and left-to-right order. Closing does not clear their contents. Close Filters before moving tray items.

**Return all to inventory** plans the complete return first. It uses ordinary storage, preserves the held slot, and does not use equipment or offhand as destinations. If the return cannot fit, nothing is partially moved and the tray remains intact.

## Find ready recipes and near matches

The **Missing ingredients upto** row has four choices, 0 through 3. Zero requires the ingredients and serving vessel to be available in the selected stock. A positive limit also includes recipes using some selected ingredients but short up to that many ingredient types. Needing two more rice is one short type; details retain the unit deficit. A vessel alone does not produce unrelated suggestions.

Vessels and soup bases do not count toward this limit. Ready requires a serving vessel when the recipe uses one, but the book does not check a station's soup base or contents. Suggested order puts ready stock first, then recipes with fewer missing types. Normal recipes use quantities; flexible recipes consider each item type once, so extra copies do not substitute for another required type.

This limit changes the current browsing session. Saving a changed **Default missing ingredient limit** in Settings updates it too; changing Filters does not save a new default. The source choice is stored on the book.

### Hide flex recipes or change the order

Enable **Hide flex recipes** to omit flexible wok and stockpot recipes. It starts off. This changes the list, not the recipe definitions or items in your tray.

Choose **Sort by** to open its choices. **Suggested** uses ready stock first, fewer missing ingredient types next, then dish name and recipe ID. It has no ascending/descending option. The other choices are **Hunger**, **Saturation**, **Hunger + saturation**, and **Effect duration**; choose **Asc** (low to high) or **Desc** (high to low) below them.

An explicit metric sorts all matching entries together. A nearly ready recipe can appear before a ready one if its selected value sorts earlier. Nutrition values are per serving, not multiplied by a batch or output stack. Saturation uses restored points; Combined adds hunger and saturation points. Unavailable values stay last in either direction.

Effect duration uses the longest declared possible effect, not the sum of effects. Infinite effects sort beyond finite durations; instant-only or known effect-free food has no timed duration. A non-guaranteed effect retains its declared time, with its chance in the tooltip. A zero-chance effect can be inspected but does not determine the sort.

These choices apply to suggestions and favorites, including concrete recipes inside a batch. A filtered favorite stays saved. The selected recipe stays open while it remains eligible; otherwise the book chooses a remaining match. Opening Settings or switching Favorites does not reset the query. Closing the book session resets hide-flex, metric, and direction to their defaults; the saved ingredient-source choice remains separate.

### Search and page navigation

Click **Search recipes** to expand its bookmark into a field. Results update while typing, using Diegesis's existing matcher. The icon stays in place and the field stays the same height.

- Enter or Escape stops editing without clearing a nonempty query. The field stays visible; click it to edit again.
- The trailing × clears the query and collapses the field.
- Caret movement, selection, and editing use Minecraft's text engine. A no-match query clears the left list; the right page can retain the prior selection.
- Outside text editing, Home and End navigate the recipe pages when the book handles those keys. The list arrows have a broad footer click area despite their smaller drawings.

## Inspect and save recipes

| Control                           | Effect                                                               |
| --------------------------------- | -------------------------------------------------------------------- |
| Show favorites / Show suggestions | Switch the list without changing saved favorites.                    |
| Favorite recipe / Remove favorite | Add or remove the selected recipe ID on this book.                   |
| Close cookbook                    | Leave the held book; do not clear or return its items.               |
| Read recipe                       | Ask Minecraft's narrator to read the selected recipe's requirements. |
| Return all to inventory           | Return the tray's real items if the entire transfer fits.            |
| Settings                          | Edit client presentation preferences.                                |

Read recipe uses Minecraft's own speech engine. It appears when the narrator is set to All or System and that engine is available; Off and Chat only hide it. Changing narration mode while the book is open updates the action without moving the other page controls. This action reads the selected recipe, not just its button label.

The left bookmark switches the favorites collection; the right bookmark toggles the selected favorite. A selected bookmark is red with a pale glyph. Close, Search, Filters, Return all, Settings, and Read attach to the right page edge. Hover for each action's full name.

Tab moves between actions, Shift-Tab moves backward, and Enter or Space activates the focused action. The missing-limit row takes one Tab stop: Left/Right selects an adjacent value, Home/End selects 0 or 3, and the ends do not wrap. Escape dismisses the paper before closing the book. In the separate-screen fallback, Back or Escape returns to the book. A pinned inventory drawer can consume another Escape before the book closes. Pointer hover and keyboard focus are separate.

Favorites are saved on the book, up to 512 references. The favorites list uses the current stock, missing limit, search, and query filters; a hidden favorite stays saved. If a recipe disappears after reload, its unavailable reference remains visible and can be removed. **Remember selected recipe** is different: it restores the current session's selection, not a favorite or a promise of selection across game restarts.

### Understand ingredient cells and batches

All four supported recipe categories use square cells for their actual ingredients, with at most three columns and no empty padding. Hover for names and alternatives. A bright red bar under a cell marks a missing input unit; there is no overlaid shortage number. Repeated normal requirements retain separate cells, so their missing amounts remain spatially visible. The layout does not imply a shaped crafting recipe.

Flexible cells carry `*`. Vessel and Base have separate labels and values below the cells, with space reserved for their icons. Base appears only for recipes with a soup base. A full-text tooltip is provided if a title or footer value exceeds its available lines. Use Read for the complete requirements and missing amounts.

Equivalent repeated-input batches can share one list entry. Its `+` opens the batch grid. Choosing a concrete batch keeps the grid open and shows that recipe's input/output amounts on the right. Hover a variant for its name and output amount. The left arrow is centered below the grid; it returns to the recipe list without losing the selection. Clicking blank space below the grid still returns too. Favorites and remembered selection refer to the concrete recipe. Flexible recipes, ambiguous duplicates, and different processing conditions stay separate.

### Read hunger and saturation

The default summary has two fixed icons: a plain drumstick with **+hunger**, then a gold-outlined drumstick with **+saturation**. Each pair occupies half the row, so changing recipes does not move the icons. Values describe one result item, round to at most one decimal, and display a tiny positive saturation as `<0.1` rather than zero. Read retains the original values. Actual cooking quality and player limits can change restoration; unavailable food data is labeled instead of shown as zero.

Choose **Icon row** under **Nutrition display** for a proportional row. A full symbol represents two points, odd hunger uses a half symbol, and fractional saturation uses a partial gold silhouette. Empty hunger backgrounds are omitted. The row has at most ten positions; `+` indicates a larger gain, and its tooltip retains the uncapped values. Black contours follow the active resource pack's sprites rather than drawing square frames.

### Inspect food effects

The recipe page shows each supported effect as a blue name and strength, a duration icon, and a time. Hover anywhere on the row for its native-formatted name, strength, duration, attributes, and any non-guaranteed chance. Harmful effects retain their native warning color in the tooltip. Tab and Shift-Tab reach the same information; it is read-only.

When **Effect duration** is selected, the list shows the actual icon and time of the effect supplying that recipe's duration key. A `+N` marker discloses additional effects in the tooltip. The icon and time describe the same effect. Missing resources keep the value readable; unavailable facts are not shown as zero.

An unusually long list uses **+N effects** for details that do not fit. Names wrap while requirements and page controls keep their space. Effect names, duration icons, and times share each row’s vertical center, including wrapped names. Declared durations do not count down while browsing, and the cookbook never consumes food to discover its effects. **Read recipe** includes the inspected effect details.

## Move or enlarge the book

The book uses a dedicated view, so gameplay FOV does not determine its zoom. Change Book size in Settings for a saved preference; Tray size and Tray gap adjust the tray independently. These settings take effect when the book reopens. At 100%, the book is 15% smaller and the tray is 40% larger than in 0.3.1. Existing percentages stay saved and use these new standards. For approximately the previous 100% book and item sizes, use Book size 118% and Tray size 71%, then reopen. Small gaps separate the tray pads; Tray gap changes the space below the cover, not the space between slots.

Drag empty paper to move the book. Drag the exposed part of the upper-right cover corner to resize it; the favorite bookmark owns its own clicks. Right-click empty paper to reset the remembered size and position. These native controls do not save another preference.

The inventory drawer starts closed by default and opens from its tab instead of hover. An explicitly saved Open inventory drawer preference is retained. The drawer may overlap the book at high GUI scales; close it for reading or reach book actions with Tab. Starting tilt still applies on reopening. [Verification](verification.md#limits-of-the-evidence) separates measured display/input coverage from physical-device and installed-pack testing.

## Change client settings

Open Settings from the book, or Cooking: The Book's registered configuration entry. The Client document opens directly. Edit the draft, then choose **Save and apply** and inspect its result. Editing does not write the file or change effective preferences. The form groups Suggestions, Reading, Book and tray, and Opening the book. Missing-limit and nutrition choices are explicit; size, spacing, and tilt offer sliders plus exact numeric input. Slider movement is a local draft proposal, and Escape cancels an uncommitted proposal. The fields describe when each saved choice becomes visible:

| Setting                          | Domain and default                   | When the saved preference is used                                                         |
| -------------------------------- | ------------------------------------ | ----------------------------------------------------------------------------------------- |
| Default missing ingredient limit | Integer 0–3; default 1               | On the next update when this saved default changes. Filters does not write the default.   |
| Open inventory drawer            | Boolean; default Off                 | On reopening.                                                                             |
| Remember selected recipe         | Boolean; default On                  | On reopening; memory is local to the game session.                                        |
| Recipe text size                 | Integer 90–120 percent; default 100  | On the next book update.                                                                  |
| Book size                        | Integer 70–130 percent; default 100  | On reopening. Scales the book and its controls; 100% uses the standard view.              |
| Tray size                        | Integer 50–200 percent; default 100  | On reopening. Scales pads, items, and hitboxes independently of book size.                |
| Tray gap                         | Integer 0–16; default 12             | On reopening. Adjusts separation below the cover; projected spacing varies with the view. |
| Book tilt                        | Integer 0–90 degrees; default 42     | On reopening, as negative-X starting pitch. Animation and tray placement remain separate. |
| Nutrition display                | Numbers or Icon row; default Numbers | On the next book update. Icon row uses the proportional row.                              |

These preferences are saved on your client; they do not alter recipes or grant item-transfer permissions. They need no resource-pack reload. Saving view settings does not replace the scene already open. Choose Save and apply, close the cookbook, and open it again; no game restart is needed. If a custom layout leaves the screen, use the mod’s configuration entry to lower the sizes or reset its defaults.

### Inspect or repair the preference file

The path is `config/cooking_the_book/preferences.json` relative to that client's game directory. Prefer the settings screen for ordinary changes. This is a complete valid repair example with the defaults:

```json
{
  "schemaVersion": 2,
  "values": {
    "missingIngredients": 1,
    "openInventory": false,
    "rememberSelection": true,
    "textScale": 100,
    "tilt": 42,
    "nutrition": "NUMBERS",
    "bookScale": 100,
    "trayScale": 100,
    "trayGap": 12
  }
}
```

These nine fields belong to schema 2. The declared six-field schema-1 upgrade preserves those six choices and adds only the three view defaults. re:form performs that upgrade through the original owner at initialization and retains its recovery copy. This does not migrate older item IDs, namespaces, or unrelated formats. Repair invalid current input explicitly and use Retry. The [developer reference](developer-api.md#client-publication-and-preferences) covers the schema and role APIs.

## Recover from a problem

| Feedback or symptom                     | What happened and what to do                                                                                                                            |
| --------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Inventory full                          | The complete return did not fit. Nothing was moved; make room and try Return all again.                                                                 |
| Items return from tray                  | The return completed. The tray is empty and the items are in ordinary inventory storage.                                                                |
| Favorites full                          | The book already has 512 favorites. Remove one before adding another.                                                                                   |
| Invalid recipe, failed to favorite      | The recipe reference is malformed. Try selecting the recipe again; report persistent failures with your mod versions.                                   |
| Recipe not present on server            | The server could not accept that recipe for a favorite. Let recipe updates finish and select it again. An existing unavailable favorite can be removed. |
| Invalid action, client/server mismatch? | The server received an unknown action. Check that client and server use the intended matching mod versions.                                             |
| Settings unavailable, check config/menu | Open Settings for file diagnostics. Preserve the existing file, repair the reported problem, and use Retry.                                             |

Invalid preferences are not replaced with defaults. Return all and Settings remain accessible, and a failed Retry preserves the file. Restarting after explicit repair is another initialization route; external edits are not automatically applied to an already active preferences owner.

Rapid clicks before a server update arrives can be refused silently if they refer to an older book revision. If an action appears to do nothing, let the tray/source display settle, then try it again. The revision check protects item transfers and favorites; it does not close or discard the book.

If a transfer is stale or its outcome is uncertain, inspect the tray and inventory before repeating it. Keep the book and saved data during diagnosis. Startup dependency failures follow [integration recovery](integration.md#recover-from-startup-refusal).

[Verification](verification.md) distinguishes tested screen input, persistence, and recovery from untested clipboard/IME, audio, physical-device, and full-pack combinations.

### If the book uses a toolbar instead

The page-edge controls and paper depend on a reviewed Diegesis book implementation. If that implementation changes, the optional adaptation disables itself and retains the original book and toolbar. Filters then opens a separate screen; Back or Escape returns to the book. If the native Search tab is shown, click it again to clear its query. Keep the startup compatibility warning when reporting a changed appearance; [integration](integration.md) explains version admission separately from the book adaptation.
