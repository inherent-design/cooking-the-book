# Design decisions

Cooking: The Book helps players decide what to cook from selected ingredients. The implemented workflow is described in the [player guide](usage.md); [architecture](architecture.md) owns its authority and lifecycle contracts, and [verification](verification.md) owns observed coverage.

<a id="held-interaction-and-persistence"></a>

## Held book with real storage

The book is held-only. Players obtain it through the crafting or wok recipe described in the [README](../README.md#open-the-book-and-find-a-dish); a placed workstation adds an extra step without serving that workflow. The inventory item image is independent of the open-book model and textures.

The nine-slot tray stores real items on the book. It is persistent storage rather than a filter made of ghost copies, so closing cannot mean clearing. Return all names an actual transfer and must preserve contents if the full return does not fit.

## Explicit source choice

Auto supports two common tasks: opening an empty book to inspect player stock and adding chosen ingredients to focus suggestions on those items. Auto changes its effective source as the tray changes; it does not rewrite the saved choice. Manual Tray only and Tray + inventory choices remain manual, including when the tray is cleared.

Matching may use a subset of the selected stock. Requiring every tray ingredient in each suggestion is not part of the current design.

<a id="recipe-discovery"></a>

## Useful near matches

Discovery includes ready stock and recipes short a limited number of ingredient types. A quantity shortage counts as one type, while details retain exact units. There is no unrestricted show-all mode. Vessels and soup bases remain separate requirements, and inspection never starts cooking.

Normal and flexible wok/stockpot variants retain their own identities and semantics. The nine-position recipe capacity is not nine unique ingredients. Other processors and changes to Cookery's cooking system require a separate decision.

<a id="current-state-and-settings"></a>
<a id="compact-cookbook-controls"></a>

## Presentation and settings

Diegesis supplies the book, pages, scene, query matching, and interaction. The dedicated view is independent of gameplay FOV. Book size, tray size, and the gap are separate client preferences, so enlarging the book does not also enlarge the tray. The tray follows the cover edge and retains all nine stored slots. Its inventory drawer opens explicitly to leave the pages clear; dragging and resizing remain available for temporary adjustments. The scoped client extension remains separate from future module extraction.

The adapted book places favorites, selected favorite, and Read on page-edge controls, with a right-edge utility stack for Close, Search, Filters, Return all, and Settings. The right bookmark grows onto the page and has a pale selected glyph; its title exclusion is constant in both states. The native-toolbar fallback remains for unreviewed book implementations. Requirement icons come from actual item displays. The book does not add a station-not-checked notice.

Filters replaces right-page recipe content using the original page’s paper and ink. One layout supplies its control drawing and hit regions. Controls use filled hover states and bordered numeric/direction choices. Source text aligns right with the selected marker on the left. Hide flex uses a dotted box with an inset X, without a selected row fill. The sort selector retains its right-aligned value icon. Diegesis supplies the scene; the fallback remains a separate re:form screen. A user-selectable switch or an additional re:form dialog/popover presentation would be a separate feature.

Client preferences use one re:form file owner and editing workflow. Book tilt is a starting-pose preference applied on reopening, not a toolbar action or a replacement for the animation. Defaults and application timing are specified once in [usage](usage.md#change-client-settings).

<a id="remaining-review-decisions"></a>

## Future choices

The planned architecture makes Cookery a module of a standalone food cookbook, with a Minecraft food-recipe module next. [Cookbook modules and book controls](recipe-modules.md) owns the proposed food scope, fixed and compact grids, conservative batch grouping, and extractable Diegesis bridge. Module rewriting and extraction have not started.

Additional access modes and alternative tray materials remain separate choices.

The source, item, favorite, and persistence contracts must survive any expansion. Preference approval, a browser preview, a build, and a gameplay check establish different facts; keep those distinctions in review and [verification](verification.md).

<a id="remaining-qualification"></a>

## Qualification

Use [verification](verification.md) for measured behavior and remaining limits. A design decision or a browser preview does not qualify an implementation or installation.

## Local recipe-query controls

The paper keeps source selection, missing-ingredient limits, optional Hide flex, and explicit sort choices together. Suggested preserves the original readiness order; selecting a metric deliberately gives that value priority across eligible recipes. Unknown values remain last rather than becoming a false zero. Directions apply only to metrics.

Query choices belong to the current book view, not the saved preferences document or server item state. Favorites retain their identities when filtered, and normal batch families keep their original equivalence rules. The player guide owns [the visible behavior](usage.md#hide-flex-recipes-or-change-the-order).

Effect rows describe declared consumption data without applying effects or predicting cooking quality. The same copied declarations supply the metric, native effect badge, blue page title, hover/focus information, and narration. Long lists disclose their overflow instead of introducing another recipe-details pagination system.
