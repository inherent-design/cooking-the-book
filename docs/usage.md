# Use the cookbook

The [README](../README.md#install-and-open-the-cookbook) completes the first install, open, and recipe-selection journey. This guide covers the deeper controls, settings, and recovery.

## Choose which stock to search

Open **Filters** and choose a source:

On the adapted book, Filters opens a paper beside the right page. It tilts and moves with that page. The inventory drawer temporarily closes to make room; closing the paper restores its prior state. Click its ×, press Filters again, press Escape, or click outside to dismiss it. The outside click only dismisses the paper. An unreviewed Diegesis implementation retains the separate native-screen fallback.

| Source           | Ingredients considered                                                                                                            |
| ---------------- | --------------------------------------------------------------------------------------------------------------------------------- |
| Auto             | Tray plus player inventory when the tray is empty; tray only while it contains items. Clearing the tray includes inventory again. |
| Tray only        | Tray items, including an empty tray.                                                                                              |
| Tray + inventory | Tray items plus player inventory, equipment, and offhand. Cookbooks themselves are excluded.                                      |

New books select Auto. Existing books retain their saved choice, and manual choices do not change when the tray changes. Select Auto explicitly if you want its empty/populated behavior.

Expand the inventory drawer, pick up an inventory stack, and select a tray slot to put it in the book. The nine slots use ordinary stack limits and refuse nested cookbooks. Closing leaves their real contents on the book.

**Return all to inventory** plans the complete return first. It uses ordinary storage, preserves the held slot, and does not use equipment or offhand as destinations. If the return cannot fit, nothing is partially moved and the tray remains intact.

## Find ready recipes and near matches

The **Missing ingredients upto** row has four choices, 0 through 3. Zero requires the ingredients and serving vessel to be available in the selected stock. A positive limit also includes recipes using some selected ingredients but short up to that many ingredient types. Needing two more rice is one short type; details retain the unit deficit. A vessel alone does not produce unrelated suggestions.

Vessels and soup bases are separate requirements, not additions to this limit. The book does not establish the contents of a cooking station. Ready stock sorts first, then recipes with fewer short ingredient types. Normal and flexible recipes keep their own identities and semantics.

### Search and page navigation

Click **Search recipes** to expand its bookmark into a field. Results update while typing, using Diegesis's existing matcher. The icon stays in place and the field stays the same height.

- Enter or Escape stops editing without clearing a nonempty query. The field stays visible; click it to edit again.
- The trailing × clears the query and collapses the field.
- Caret movement, selection, and editing use Minecraft's text engine. A no-match query clears the left list; the right page can retain the prior selection.
- Outside text editing, Home and End navigate the recipe pages when the book handles those keys. The list arrows have a broad footer click area despite their smaller drawings.

Releases using the original Diegesis Search tab have a different clear action: click that native tab again. This is an earlier host interaction, not the behavior of the expanded field.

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

The left bookmark switches the favorites collection; the right bookmark toggles the selected favorite. A selected bookmark is red with a pale glyph, and the title keeps the same space in both states. Close, Search, Filters, Return all, Settings, and Read attach to the right page edge. Hover for each action's full name.

Tab moves between actions, Shift-Tab moves backward, and Enter or Space activates the focused action. The missing-limit row takes one Tab stop: Left/Right selects an adjacent value, Home/End selects 0 or 3, and the ends do not wrap. Escape dismisses the paper before closing the book. In the separate-screen fallback, Back or Escape returns to the book. A pinned inventory drawer can consume another Escape before the book closes. Pointer hover and keyboard focus are separate.

Favorites are saved on the book, up to 512 references, and are shown regardless of stock or missing limit. If a recipe disappears after reload, its unavailable reference remains visible and can be removed. **Remember selected recipe** is different: it restores the current session's selection, not a favorite or a promise of selection across game restarts.

### Understand ingredient cells and batches

All four supported recipe categories use square cells for their actual ingredients, with at most three columns and no empty padding. Hover for names and alternatives. A bright red bar under a cell marks a missing input unit; there is no overlaid shortage number. Repeated normal requirements retain separate cells, so their missing amounts remain spatially visible. The layout does not imply a shaped crafting recipe.

Flexible cells carry `*`. Vessel and Base have separate labels and values below the cells. Their text keeps the same icon gutter even when no icon is available or the value is None. A wrapped title or footer value gets a full-text tooltip only if it still exceeds the available lines. Use Read for the complete requirements and missing amounts.

Equivalent repeated-input batches can share one list entry. Its `+` opens the batch grid. Choosing a concrete batch keeps the grid open and shows that recipe's input/output amounts on the right. Hover a variant for its name and output amount. The left arrow is centered below the grid; it returns to the recipe list without losing the selection. Clicking blank space below the grid still returns too. Favorites and remembered selection refer to the concrete recipe. Flexible recipes, ambiguous duplicates, and different processing conditions stay separate.

### Read hunger and saturation

The default summary has two fixed icons: a plain drumstick with **+hunger**, then a gold-outlined drumstick with **+saturation**. Each pair occupies half the row, so changing recipes does not move the icons. Values describe one result item, round to at most one decimal, and display a tiny positive saturation as `<0.1` rather than zero. Read retains the original values. Actual cooking quality and player limits can change restoration; unavailable food data is labeled instead of shown as zero.

Choose **Icon row** under **Nutrition display** for a proportional row. A full symbol represents two points, odd hunger uses a half symbol, and fractional saturation uses a partial gold silhouette. Empty hunger backgrounds are omitted. The row has at most ten positions; `+` indicates a larger gain, and its tooltip retains the uncapped values. Black contours follow the active resource pack's sprites rather than drawing square frames.

## Move or enlarge the book

Drag empty paper or the cover to move it. Drag the upper-right cover corner to resize it, and right-click empty paper to reset size and position. Hover alone does not lift the corner. These are Diegesis's existing open-book controls.

Starting tilt is a separate setting that applies on reopening; it is not a live rotation control. Screen fitting can change the apparent size or placement in a smaller window. [Verification](verification.md#limits-of-the-evidence) records the tested scope rather than promising every resolution or input device.

## Change client settings

Open Settings from the book, or Cooking: The Book's registered configuration entry. The settings document opens directly. Edit the draft, then choose **Save and apply** and inspect its result. Editing does not write the file or change effective preferences. The form groups Suggestions, Reading, and Opening the book. Missing-limit and nutrition choices are explicit; text size and tilt offer sliders plus exact numeric input. Slider movement is a local draft proposal, and Escape cancels an uncommitted proposal. The fields describe when each saved choice becomes visible:

| Setting                          | Domain and default                   | When the saved preference is used                                                         |
| -------------------------------- | ------------------------------------ | ----------------------------------------------------------------------------------------- |
| Default missing ingredient limit | Integer 0–3; default 1               | On the next book update. Filters changes the live browsing limit separately.              |
| Open inventory drawer            | Boolean; default On                  | On reopening.                                                                             |
| Remember selected recipe         | Boolean; default On                  | On reopening; memory is local to the game session.                                        |
| Recipe text size                 | Integer 90–120 percent; default 100  | On the next book update.                                                                  |
| Book tilt                        | Integer 0–90 degrees; default 42     | On reopening, as negative-X starting pitch. Animation and tray placement remain separate. |
| Nutrition display                | Numbers or Icon row; default Numbers | On the next book update. Icon row uses the proportional row.                              |

These are client presentation choices, not server recipe or inventory permissions. There is no resource-pack reload step for these preferences. Saving tilt does not replace the scene already open.

### Inspect or repair the preference file

The path is `config/cooking_the_book/preferences.json` relative to that client's game directory. Prefer the settings screen for ordinary changes. This is a complete valid repair example with the defaults:

```json
{
  "schemaVersion": 1,
  "values": {
    "missingIngredients": 1,
    "openInventory": true,
    "rememberSelection": true,
    "textScale": 100,
    "tilt": 42,
    "nutrition": "NUMBERS"
  }
}
```

All six fields belong to the current alpha schema. Older namespaces and formats are not migrated automatically; preserve a file separately if needed before choosing a fresh configuration. Repair invalid current input explicitly and use Retry. The [developer reference](developer-api.md#client-publication-and-preferences) covers the schema and role APIs.

## Recover from a problem

If preferences cannot load, Cooking: The Book does not replace them with defaults. Return all and Settings remain accessible. Open the file diagnostics, preserve the existing file, repair the reported problem, and use **Retry** in the settings document. A failed retry preserves the source. Restarting after repair is another initialization route; arbitrary external edits are not automatically applied.

“The book changed. Review the current tray before trying again.” means the server refused an action based on an older book revision. Review the current tray/source display, then deliberately try the action again. Rapid clicks before a server update arrives can cause this refusal. The revision check protects item transfers and favorites; it is not a prompt to reopen or discard the book.

If a transfer is stale or its outcome is uncertain, inspect the tray and inventory before repeating it. Keep the book and saved data during diagnosis. Startup dependency failures follow [integration recovery](integration.md#recover-from-startup-refusal).

[Verification](verification.md) distinguishes tested screen input, persistence, and recovery from untested clipboard/IME, audio, physical-device, and full-pack combinations.
