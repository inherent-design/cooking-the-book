package design.inherent.cooking_the_book.client;

import com.pockyl.diegesis.api.client.StationView;
import com.pockyl.diegesis.api.client.book.BookPage;
import com.pockyl.diegesis.api.client.book.BookPageDrawer;
import com.pockyl.diegesis.api.client.book.BookSource;
import com.pockyl.diegesis.api.client.book.PageCanvas;
import design.inherent.cooking_the_book.Cookbook;
import design.inherent.cooking_the_book.CookbookLogic;
import design.inherent.cooking_the_book.RecipeCatalog;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeManager;

/** Immutable published recipe/stock snapshots refreshed by tick, never by drawing. */
final class CookbookSource implements BookSource {
    static long recipeEpoch;
    private static final String EMPTY = "cooking_the_book:no_matches";
    private static final ResourceLocation LIST_FONT = ResourceLocation.fromNamespaceAndPath("cooking_the_book", "book_small");
    final StationView view;
    int limit = 1;
    RecipeQuery.State query = RecipeQuery.State.DEFAULT;
    private RecipeQuery.State previousQuery;
    private Map<String, RecipeFacts> facts = Map.of();
    private Object previousLanguage;
    private float previousTickRate;
    static long presentationEpoch;
    private long observedPresentationEpoch = -1;
    long publicationRevision;
    private List<design.inherent.diegesisbook.BookBinding.Action> detailInformation = List.of();
    List<design.inherent.diegesisbook.BookBinding.Action> detailInformation() { return detailInformation; }
    void query(RecipeQuery.State value) { if (!query.equals(value)) { query = value; refresh(); } }
    void retired() { detailInformation = List.of(); }

    boolean favoritesOnly;
    int detailPage, detailPages = 1;
    String displayed = "";
    private String emptyReason = "";
    private final String session = UUID.randomUUID().toString();
    private List<RecipeCatalog.Entry> index = List.of();
    private List<BookPage> pages = List.of();
    private Map<String, RecipeCatalog.Match> matches = Map.of();
    private Map<String, List<Requirement>> requirements = Map.of();
    private Map<String, NutritionDisplay.Values> nutrition = Map.of();
    private Map<String, String> batchFamilies = Map.of();
    private Map<ResourceLocation, ItemStack> baseDisplays = Map.of();
    private List<ItemStack> previousStock = List.of();
    private RecipeManager manager;
    private long observedEpoch = -1;
    private CompoundTag previousData;
    private int previousLimit = -1;
    private boolean previousFavorites;
    private design.inherent.cooking_the_book.CookbookSettings.Values previousPreferences;
    private Boolean rememberAtOpen;
    private boolean restoringSelection = true;
    private record Requirement(Ingredient ingredient, int required, int missing) {}

    CookbookSource(StationView view) { this.view = view; }
    void begin() { query = RecipeQuery.State.DEFAULT; previousQuery = null; rememberAtOpen = null; restoringSelection = true; refresh(); }
    boolean readyForBook() { return settingsReady() && view.state().data().hasUUID("book_id") && !pages.isEmpty(); }
    void restoringSelection(boolean restoring) { restoringSelection = restoring; }

    void refresh() {
        var mc = Minecraft.getInstance(); if (mc.player == null) { pages = List.of(); return; }
        var preferences = CookbookPreferences.current();
        if (preferences.isEmpty()) { pages = List.of(); previousPreferences = null; return; }
        if (rememberAtOpen == null) { rememberAtOpen = preferences.get().rememberSelection(); view.setInventoryOpen(preferences.get().openInventory()); }
        if (previousPreferences == null || previousPreferences.missingIngredients() != preferences.get().missingIngredients()) limit = preferences.get().missingIngredients();
        boolean preferenceChanged = !preferences.get().equals(previousPreferences); previousPreferences = preferences.get();
        var currentManager = view.level().getRecipeManager();
        boolean reloaded = manager != currentManager || observedEpoch != recipeEpoch;
        if (reloaded) {
            manager = currentManager; observedEpoch = recipeEpoch; index = RecipeCatalog.read(manager, view.level().registryAccess());
            batchFamilies = BatchFamilies.read(index, manager);
            Map<ResourceLocation, ItemStack> displays = new HashMap<>();
            for (var entry : index) if (entry.soupBase() != null && !displays.containsKey(entry.soupBase())) {
                var base = com.github.ysbbbbbb.kaleidoscopecookery.crafting.soupbase.SoupBaseManager.getSoupBase(entry.soupBase());
                displays.put(entry.soupBase(), base == null ? ItemStack.EMPTY : base.getDisplayStack().copy());
            }
            baseDisplays = Map.copyOf(displays);
        }
        CompoundTag data = view.state().data(); List<ItemStack> stock = new ArrayList<>();
        for (ItemStack stack : view.state().getItems(Cookbook.TRAY)) if (!stack.isEmpty()) stock.add(stack.copy());
        if (!CookbookLogic.usesTrayOnly(view.state())) {
            var inventory = mc.player.getInventory();
            for (int i = 0; i < inventory.getContainerSize(); i++) { ItemStack stack = inventory.getItem(i); if (!stack.isEmpty() && !stack.is(Cookbook.ITEM)) stock.add(stack.copy()); }
        }
        boolean factsChanged = reloaded || previousLanguage != net.minecraft.locale.Language.getInstance()
                || previousTickRate != RecipeFacts.tickRate() || observedPresentationEpoch != presentationEpoch;
        if (factsChanged) {
            var snapshot = new HashMap<String, RecipeFacts>();
            for (var entry : index) snapshot.put(entry.id().toString(), RecipeFacts.read(entry.result()));
            facts = Map.copyOf(snapshot); previousLanguage = net.minecraft.locale.Language.getInstance();
            previousTickRate = RecipeFacts.tickRate(); observedPresentationEpoch = presentationEpoch;
        }
        if (!factsChanged && query.equals(previousQuery) && !reloaded && !preferenceChanged && data.equals(previousData) && previousLimit == limit && previousFavorites == favoritesOnly && sameStock(stock, previousStock)) return;
        previousQuery = query; publicationRevision++; detailInformation = List.of();
        previousStock = List.copyOf(stock); previousData = data.copy(); previousLimit = limit; previousFavorites = favoritesOnly;
        var favorites = CookbookLogic.favorites(data); List<BookPage> result = new ArrayList<>(); Map<String, RecipeCatalog.Match> published = new HashMap<>();
        Map<String, List<Requirement>> publishedRequirements = new HashMap<>();
        Map<String, NutritionDisplay.Values> publishedNutrition = new HashMap<>();
        List<RecipeCatalog.Match> ranked = index.stream()
                .filter(e -> !query.hideFlex() || !e.flexible())
                .filter(e -> !favoritesOnly || favorites.contains(e.id().toString()))
                .map(e -> RecipeCatalog.match(e, stock)).filter(m -> m.eligible(limit))
                .sorted((a, b) -> RecipeQuery.compare(queryKey(a), queryKey(b), query)).toList();
        for (var match : ranked) {
            var entry = match.recipe(); String id = entry.id().toString(); published.put(id, match);
            var outputFacts = facts.get(id);
            if (outputFacts != null && outputFacts.nutrition() != null) publishedNutrition.put(id, outputFacts.nutrition());
            int[] groups = entry.groups(), shortages = match.missingByPosition();
            Map<Integer, Requirement> grouped = new java.util.LinkedHashMap<>();
            for (int p = 0; p < groups.length; p++) {
                Requirement before = grouped.get(groups[p]);
                grouped.put(groups[p], new Requirement(entry.ingredients().get(p), (before == null ? 0 : before.required()) + 1, (before == null ? 0 : before.missing()) + shortages[p]));
            }
            publishedRequirements.put(id, List.copyOf(grouped.values()));
            String note = match.stockReady() ? "Ready" : match.missingTypes() == 0 ? "Vessel" : "−" + match.missingTypes();
            // Our drawer and notes own readiness. Empty display ingredients prevent the native book from
            // silently re-matching against the full player inventory when the selected source is tray-only.
            ItemStack display = entry.result();
            display.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME, display.getHoverName().copy().withStyle(style -> style.withFont(LIST_FONT)));
            result.add(new BookPage(id, display, List.of(), List.of(), Component.literal(note).withStyle(style -> style.withFont(LIST_FONT)), entry.station(), batchFamilies.getOrDefault(id, id)));
        }
        if (favoritesOnly) for (String id : favorites) if (index.stream().noneMatch(e -> e.id().toString().equals(id))) {
            result.add(new BookPage(id, new ItemStack(net.minecraft.world.item.Items.BARRIER), List.of(), List.of(), Component.literal("Recipe unavailable · remove this favorite if no longer needed"), "Unavailable", id));
        }
        if (result.isEmpty()) {
            displayed = "";
            emptyReason = favoritesOnly ? favorites.isEmpty() ? "No favorites yet. Choose a suggestion and select Favorite." : "No favorites match these filters."
                    : stock.isEmpty() ? "This source has no ingredients. Add items to the tray or choose Tray + inventory."
                    : "No recipes match this stock and missing-ingredient limit. Add ingredients or increase the limit.";
            var placeholder = new ItemStack(net.minecraft.world.item.Items.PAPER);
            placeholder.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME, Component.literal(favoritesOnly ? "No favorites" : "No suggestions"));
            result.add(new BookPage(EMPTY, placeholder, List.of(), List.of(), Component.empty(), "Suggestions", EMPTY));
        }
        matches = Map.copyOf(published); requirements = Map.copyOf(publishedRequirements); nutrition = Map.copyOf(publishedNutrition); pages = List.copyOf(result);
    }

    private RecipeQuery.Key queryKey(RecipeCatalog.Match match) {
        var e = match.recipe();
        return facts.get(e.id().toString()).key(match.stockReady(), match.missingTypes(), e.result().getHoverName().getString(), e.id().toString());
    }
    design.inherent.diegesisbook.BookBinding.Summary summary(BookPage page) {
        if (query.sort() == RecipeQuery.Sort.SUGGESTED) return null;
        var f = facts.get(page.key().toString()); if (f == null) return null;
        var key = f.key(false, 0, "", "");
        double value = key.metric(query.sort());
        Component label = Component.literal(!Double.isFinite(value) ? "?" : NutritionDisplay.decimal((float)value));
        String icon = switch (query.sort()) { case HUNGER -> "hunger"; case SATURATION -> "saturation"; case COMBINED -> "combined"; default -> "effect-duration"; };
        var art = design.inherent.diegesisbook.BookBinding.Artwork.image(ResourceLocation.fromNamespaceAndPath("cooking_the_book", "textures/gui/icons/query-" + icon + ".png"));
        List<Component> tooltip = f.nutrition() == null ? List.of(Component.translatable("book.cooking_the_book.nutrition.unavailable")) : f.nutrition().tooltip();
        if (query.sort() == RecipeQuery.Sort.DURATION) {
            var representative = f.representative(); art = null;
            label = !f.effectsKnown() ? Component.literal("?") : representative == null ? Component.literal("0:00") : representative.duration(RecipeFacts.tickRate());
            if (representative != null) {
                var sprite = Minecraft.getInstance().getMobEffectTextures().get(representative.instance().getEffect());
                art = new design.inherent.diegesisbook.BookBinding.Artwork(sprite.atlasLocation(), sprite.getU0(), sprite.getU1(), sprite.getV0(), sprite.getV1());
                if (f.effects().size() > 1) label = label.copy().append(" +" + (f.effects().size() - 1));
            }
            tooltip = f.effects().isEmpty() && f.effectsKnown() ? List.of(Component.translatable("effect.none")) : f.allTooltips(RecipeFacts.tickRate());
        }
        return new design.inherent.diegesisbook.BookBinding.Summary(label, art, tooltip);
    }

    void action(String name, String recipe) {
        CompoundTag payload = new CompoundTag(); payload.putLong(CookbookLogic.REVISION, view.state().data().getLong(CookbookLogic.REVISION));
        if (recipe != null) payload.putString("recipe", recipe); view.sendAction(name, payload);
    }
    boolean isFavorite() { return CookbookLogic.favorites(view.state().data()).contains(displayed); }
    boolean settingsReady() { return previousPreferences != null; }
    void nextDetails() { detailPage = (detailPage + 1) % Math.max(1, detailPages); }
    Component spokenRecipe() {
        var match = matches.get(displayed); if (match == null) return Component.literal("That recipe is unavailable.");
        var e = match.recipe(); StringBuilder text = new StringBuilder(e.result().getHoverName().getString()).append(". ").append(e.station()).append(e.flexible() ? ", flexible. " : ", normal. ");
        for (var row : requirements.getOrDefault(displayed, List.of())) text.append(ingredientName(row.ingredient()).getString()).append(" times ").append(row.required()).append(row.missing() == 0 ? ": available. " : ": need " + row.missing() + " more. ");
        var food = nutrition.get(displayed);
        text.append(food == null ? "Nutrition unavailable" : food.spoken().getString()).append(". Values describe the displayed recipe item; cooking quality and player limits can change restoration. ");
        text.append("Serving vessel: ").append(e.vessel().isEmpty() ? "None" : ingredientName(e.vessel()).getString()).append(". ");
        text.append(match.vesselAvailable() ? "Vessel available or not required. " : "Serving vessel needed. ");
        if (e.soupBase() != null) text.append("Soup base: ").append(baseName(e.soupBase())).append(". ");
        var effects = facts.get(displayed);
        if (effects != null) for (var line : effects.allTooltips(RecipeFacts.tickRate())) text.append(line.getString()).append(". ");
        return Component.literal(text.toString());
    }
    @Override public List<BookPage> pages(StationView ignored) { return pages; }
    @Override public Object current(StationView ignored) {
        if (restoringSelection) return Boolean.TRUE.equals(rememberAtOpen) || pages.isEmpty() ? null : pages.getFirst().key();
        if (pages.stream().anyMatch(page -> page.key().toString().equals(displayed))) return displayed;
        return pages.isEmpty() ? null : pages.getFirst().key();
    }
    @Override public boolean followsCurrent() { return true; }
    @Override public boolean openByDefault() { return true; }
    @Override public boolean sorted() { return false; }
    @Override public boolean marksReady() { return false; }
    @Override public boolean listedAsLines() { return true; }
    @Override public String memory() {
        CompoundTag data = view.state().data();
        String book = data.hasUUID("book_id") ? data.getUUID("book_id").toString() : session;
        return "cooking_the_book:" + book;
    }
    @Override public BookPageDrawer drawer(BookPage page) { return (canvas, current) -> draw(canvas, current); }

    private void draw(PageCanvas c, BookPage page) {
        if (c.live()) {
            detailInformation = List.of();
            String id = page.key().toString();
            String current = id.equals(EMPTY) || (!matches.containsKey(id) && !CookbookLogic.favorites(view.state().data()).contains(id)) ? "" : id;
            if (!displayed.equals(current)) { displayed = current; detailPage = 0; }
        }
        float x = c.left() + 3, width = c.width() - x - 4;
        float scale = .48f * (previousPreferences == null ? 1 : previousPreferences.textScale() / 100f), y = 4;
        if (page.key().toString().equals(EMPTY)) {
            c.wrapped(Component.literal(favoritesOnly ? "No favorites" : "No suggestions"), x, y, width, scale, 2);
            c.wrapped(Component.literal(emptyReason), x, y + 17, width, scale, 10); return;
        }
        var match = matches.get(page.key().toString());
        if (match == null) { c.wrapped(Component.literal("Recipe unavailable. You can remove it from favorites."), x, y, width, scale, 10); return; }
        var entry = match.recipe();
        c.item(entry.result(), x, y, 10);
        Component title = entry.result().getHoverName().copy().append(entry.result().getCount() > 1 ? " ×" + entry.result().getCount() : "");
        // The taller right bookmark reserves this strip in both states, so favoriting never reflows the title.
        float titleWidth = Math.min(width - 13, 57 - (x + 13));
        float titleScale = scale;
        while (wrappedHeight(title, titleWidth, titleScale, 20) > 14 && titleScale > .34f) titleScale -= .02f;
        if (Minecraft.getInstance().font.split(title, Math.max(1, (int)(titleWidth / titleScale))).size() > 3) c.tooltip(x, y, width, 14, List.of(title));
        y += Math.max(10, c.wrapped(title, x + 13, y, titleWidth, titleScale, 3)) + 2;
        y += NutritionDisplay.draw(c, nutrition.get(page.key().toString()), x, y, width, scale, previousPreferences == null || previousPreferences.nutrition() == design.inherent.cooking_the_book.CookbookSettings.Nutrition.NUMBERS) + 2;
        y += c.wrapped(Component.literal(entry.station() + " · " + (entry.flexible() ? "Flexible" : "Normal")), x, y, width, scale * .9f, 1) + 2;
        // Mode C: every category shows only its real input stacks; repeated normal inputs remain distinct.
        int positions = entry.ingredients().size();
        int columns = Math.max(1, Math.min(3, positions)), rows = (positions + columns - 1) / columns;
        float cell = 10, gap = 2, pitch = cell + gap;
        float gridX = x + (width - (columns * cell + (columns - 1) * gap)) / 2;
        int[] missing = match.missingByPosition();
        for (int i = 0; i < positions; i++) {
            float sx = gridX + (i % columns) * pitch, sy = y + (i / columns) * pitch;
            c.rect(sx, sy, cell, cell, 0x282C241A, 0);
            if (i >= entry.ingredients().size()) continue;
            var ingredient = entry.ingredients().get(i); var choices = ingredient.getItems();
            if (choices.length > 0) c.item(choices[Math.floorMod((int)c.time(), choices.length)], sx + 1, sy + 1, 8);
            List<Component> tip = List.of(ingredientName(ingredient));
            if (missing[i] > 0) {
                c.rect(sx, sy + cell - 1, cell, 1, 0xFFFF5555, 2);
            }
            if (entry.flexible()) c.text(Component.literal("*"), sx + 1, sy, .4f);
            c.tooltip(sx, sy, cell, cell, tip);
        }
        y += rows * cell + Math.max(0, rows - 1) * gap + 2;
        // Footer height uses the same font and wrapping as drawing, at the native 72 × 96 page size.
        Component vesselName = entry.vessel().isEmpty() ? Component.literal("None") : ingredientName(entry.vessel());
        ItemStack[] vessels = entry.vessel().getItems(); boolean vesselIcon = vessels.length > 0;
        ItemStack base = entry.soupBase() == null ? ItemStack.EMPTY : baseDisplays.getOrDefault(entry.soupBase(), ItemStack.EMPTY);
        float footerScale = scale * .85f;
        Component baseName = Component.literal(entry.soupBase() == null ? "" : baseName(entry.soupBase()));
        var outputFacts = facts.get(page.key().toString());
        float minimumEffects = outputFacts != null && (!outputFacts.effectsKnown() || !outputFacts.effects().isEmpty())
                ? Minecraft.getInstance().font.lineHeight * scale * .9f + 2 : 0;
        while (y + minimumEffects + footerHeight(vesselName, baseName, width, footerScale, entry.soupBase() != null) > c.height() - 3 && footerScale > .28f) footerScale -= .01f;
        y += drawEffects(c, page.key().toString(), x, y, width, scale * .9f,
                c.height() - 3 - footerHeight(vesselName, baseName, width, footerScale, entry.soupBase() != null));
        while (y + footerHeight(vesselName, baseName, width, footerScale, entry.soupBase() != null) > c.height() - 2 && footerScale > .28f) footerScale -= .01f;
        y = Math.max(y, c.height() - 2 - footerHeight(vesselName, baseName, width, footerScale, entry.soupBase() != null));
        float vesselHeight = Minecraft.getInstance().font.lineHeight * footerScale + wrappedHeight(vesselName, width - 9, footerScale, 3) + 2;
        if (Minecraft.getInstance().font.split(vesselName, Math.max(1, (int)((width - 9) / footerScale))).size() > 3) c.tooltip(x, y, width, vesselHeight, List.of(vesselName));
        if (vesselIcon) c.item(vessels[0], x, y, 7);
        float textX = x + 9, textWidth = width - 9;
        c.text(Component.literal("Vessel:"), textX, y, footerScale);
        y += Minecraft.getInstance().font.lineHeight * footerScale;
        y += c.wrapped(vesselName, textX, y, textWidth, footerScale, 3) + 2;
        if (entry.soupBase() != null) {
            float baseHeight = Minecraft.getInstance().font.lineHeight * footerScale + wrappedHeight(baseName, width - 9, footerScale, 3);
            if (Minecraft.getInstance().font.split(baseName, Math.max(1, (int)((width - 9) / footerScale))).size() > 3) c.tooltip(x, y, width, baseHeight, List.of(baseName));
            if (!base.isEmpty()) c.item(base, x, y, 7);
            c.text(Component.literal("Base:"), textX, y, footerScale);
            y += Minecraft.getInstance().font.lineHeight * footerScale;
            c.wrapped(baseName, textX, y, textWidth, footerScale, 3);
        }
        detailPage = 0; detailPages = 1;
    }
    private float drawEffects(PageCanvas canvas, String recipe, float x, float top, float width, float scale, float bottom) {
        var f = facts.get(recipe); if (f == null || f.effects().isEmpty() && f.effectsKnown()) return 0;
        var targets = new ArrayList<design.inherent.diegesisbook.BookBinding.Action>();
        float y = top, unit = Minecraft.getInstance().font.lineHeight * scale + 2;
        if (!f.effectsKnown() && y + unit <= bottom) {
            var unavailable = Component.translatable("book.cooking_the_book.effect.unavailable");
            canvas.text(unavailable, x, y, scale); canvas.tooltip(x, y, width, unit, f.allTooltips(RecipeFacts.tickRate()));
            targets.add(information("unavailable", x, y, width, unit, f.allTooltips(RecipeFacts.tickRate()))); y += unit;
        }
        int shown = 0;
        for (var effect : f.effects()) {
            var duration = effect.duration(RecipeFacts.tickRate());
            float timeWidth = Math.min(24, canvas.measure(duration, scale)), nameWidth = Math.max(8, width - timeWidth - 8);
            float height = Math.max(6, wrappedHeight(effect.name(), nameWidth, scale, 2)) + 2;
            float reserve = shown + 1 < f.effects().size() ? unit : 0;
            if (y + height + reserve > bottom) break;
            canvas.wrapped(effect.name().withStyle(ChatFormatting.BLUE), x, y, nameWidth, scale, 2);
            canvas.image(ResourceLocation.fromNamespaceAndPath("cooking_the_book", "textures/gui/icons/query-effect-duration.png"), 12, 12, 0, 0, 12, 12, x + nameWidth + 1, y, 5, 5, canvas.ink(), 1);
            canvas.text(duration, x + nameWidth + 7, y, scale);
            var tooltip = effect.tooltip(RecipeFacts.tickRate()); canvas.tooltip(x, y, width, height, tooltip);
            targets.add(information(Integer.toString(shown), x, y, width, height, tooltip)); y += height; shown++;
        }
        if (shown < f.effects().size() && y + unit <= bottom) {
            var more = Component.translatable("book.cooking_the_book.effect.more", f.effects().size() - shown);
            canvas.text(more, x, y, scale); var tooltip = f.allTooltips(RecipeFacts.tickRate());
            canvas.tooltip(x, y, width, unit, tooltip); targets.add(information("more", x, y, width, unit, tooltip)); y += unit;
        }
        if (canvas.live()) detailInformation = List.copyOf(targets);
        return y - top;
    }
    private static design.inherent.diegesisbook.BookBinding.Action information(String id, float x, float y, float width, float height, List<Component> lines) {
        var label = Component.empty(); for (var line : lines) { if (!label.getString().isEmpty()) label.append("\n"); label.append(line); }
        return new design.inherent.diegesisbook.BookBinding.Action("recipe_effect_" + id, x + 72 + width / 2, y + height / 2, width, height, null, label, true, false, false, design.inherent.diegesisbook.BookBinding.Edge.OUTER_RIGHT, design.inherent.diegesisbook.BookBinding.Role.INFORMATION);
    }

    private static float footerHeight(Component vessel, Component base, float width, float scale, boolean hasBase) {
        return Minecraft.getInstance().font.lineHeight * scale + wrappedHeight(vessel, width - 9, scale, 3) + 2
            + (hasBase ? Minecraft.getInstance().font.lineHeight * scale + wrappedHeight(base, width - 9, scale, 3) : 0);
    }

    private String baseName(ResourceLocation id) {
        ItemStack display = baseDisplays.getOrDefault(id, ItemStack.EMPTY);
        return display.isEmpty() ? id.toString() : display.getHoverName().getString();
    }
    private static Component requirementLabel(Requirement row) { return ingredientName(row.ingredient()).copy().append(" ×" + row.required()); }
    private static Component shortageLabel(Requirement row) { return Component.literal(row.missing() + " missing").withStyle(ChatFormatting.RED); }
    private static float requirementHeight(Requirement row, float width, float scale) {
        float height = wrappedHeight(requirementLabel(row), width, scale, 3);
        if (row.missing() > 0) height += Minecraft.getInstance().font.lineHeight * scale;
        return Math.max(8, height) + 3;
    }
    private static float wrappedHeight(Component text, float width, float scale, int maximumLines) {
        int lines = Minecraft.getInstance().font.split(text, Math.max(1, (int) (width / scale))).size();
        return Math.min(maximumLines, lines) * Minecraft.getInstance().font.lineHeight * scale;
    }
    private static Component ingredientName(Ingredient ingredient) {
        ItemStack[] choices = ingredient.getItems(); return choices.length == 0 ? Component.literal("Unavailable ingredient") : choices.length == 1 ? choices[0].getHoverName() : choices[0].getHoverName().copy().append(" or alternatives");
    }
    private static boolean sameStock(List<ItemStack> a, List<ItemStack> b) {
        if (a.size() != b.size()) return false;
        for (int i = 0; i < a.size(); i++) if (!ItemStack.matches(a.get(i), b.get(i))) return false; return true;
    }
}
