package design.inherent.cooking_the_book.client;

import design.inherent.cooking_the_book.CookbookLogic;
import design.inherent.diegesisbook.BookBinding;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.lwjgl.glfw.GLFW;

/** A presentation-only filter page inside this held book. The original source owns every accepted value. */
final class CookbookPaperFilters {
    private final CookbookSource source;
    private UUID bookId;
    private Screen parent;
    private boolean open, keyboardFocus, sortOpen;
    private String focus = "filter_source_auto";
    CookbookPaperFilters(CookbookSource source) { this.source = source; }
    boolean isOpen() {
        if (open && !current()) { open = false; parent = null; }
        return open;
    }
    private boolean current() {
        var data = source.view.state().data();
        return open && source.view.isFocused() && Minecraft.getInstance().screen == parent
                && data.hasUUID("book_id") && data.getUUID("book_id").equals(bookId);
    }
    void toggle() {
        if (isOpen()) { close(); return; }
        if (!source.view.isFocused() || !source.view.state().data().hasUUID("book_id")) return;
        parent = Minecraft.getInstance().screen; bookId = source.view.state().data().getUUID("book_id");
        open = true; keyboardFocus = false; focus = "filter_source_auto";
        narrate();
    }
    void close() {
        open = false; sortOpen = false; parent = null;
    }
    void pointerMoved() { keyboardFocus = false; }
    void retire() { open = false; parent = null; }
    Optional<BookBinding.Paper> paper() {
        if (!isOpen()) return Optional.empty();
        var captions = new ArrayList<BookBinding.Caption>();
        captions.add(new BookBinding.Caption(78, 5.5f, 50, .5f, text(sortOpen ? "sort" : "title")));
        if (!sortOpen) {
            captions.add(new BookBinding.Caption(78, 16, 62, .42f, text("source")));
            captions.add(new BookBinding.Caption(78, 49, 62, .42f, text("missing")));
        }
        return Optional.of(new BookBinding.Paper(72, 0, 72, 96, captions, true));
    }
    List<BookBinding.Action> actions() {
        if (!isOpen()) return List.of();
        var result = new ArrayList<BookBinding.Action>();
        result.add(action("filter_close", 137, 8.5f, 8, 8, Component.literal(sortOpen ? "Back to filters" : "Close filters"), true, false,
                ResourceLocation.fromNamespaceAndPath("cooking_the_book", "textures/gui/icons/close-cookbook.png"), BookBinding.Role.ICON));
        if (sortOpen) {
            for (var sort : RecipeQuery.Sort.values()) result.add(action("filter_sort_" + sort.key(), 109, 26 + sort.ordinal() * 14,
                    62, 13, sortText(sort), true, source.query.sort() == sort, sortIcon(sort), BookBinding.Role.MENU_ITEM));
            return List.copyOf(result);
        }
        String mode = CookbookLogic.sourceMode(source.view.state().data());
        var modes = List.of("auto", "tray", "all");
        for (int i = 0; i < modes.size(); i++) {
            String choice = modes.get(i);
            result.add(action("filter_source_" + choice, 109, 25 + i * 8, 62, 7, text(choice), true, mode.equals(choice), null, BookBinding.Role.SOURCE_CHOICE));
        }
        for (int value = 0; value <= 3; value++) result.add(action("filter_missing_" + value,
                85 + value * 16, 60, 14, 8, Component.literal(Integer.toString(value)), source.settingsReady(), source.limit == value, null, BookBinding.Role.SEGMENTED));
        var sortLabel = text("sort").copy().append(": ").append(sortText(source.query.sort()));
        result.add(new BookBinding.Action("filter_sort_open", 109, 71, 62, 10, sortIcon(source.query.sort()), sortLabel, true, false, false,
                BookBinding.Edge.PAPER, BookBinding.Role.SELECTOR, text("sort").copy().append(":")));
        result.add(action("filter_direction_ascending", 93, 81, 30, 8, text("ascending"), source.query.sort() != RecipeQuery.Sort.SUGGESTED,
                source.query.sort() != RecipeQuery.Sort.SUGGESTED && source.query.direction() == RecipeQuery.Direction.ASCENDING, icon("ascending"), BookBinding.Role.SEGMENTED));
        result.add(action("filter_direction_descending", 125, 81, 30, 8, text("descending"), source.query.sort() != RecipeQuery.Sort.SUGGESTED,
                source.query.sort() != RecipeQuery.Sort.SUGGESTED && source.query.direction() == RecipeQuery.Direction.DESCENDING, icon("descending"), BookBinding.Role.SEGMENTED));
        result.add(action("filter_hide_flex", 109, 89.5f, 62, 7, text("hideFlex"), true, source.query.hideFlex(),
                ResourceLocation.fromNamespaceAndPath("cooking_the_book", "textures/gui/icons/close-cookbook.png"), BookBinding.Role.CHECKBOX));
        return List.copyOf(result);
    }
    private static BookBinding.Action action(String id, float x, float y, float w, float h, Component label, boolean enabled, boolean selected, ResourceLocation icon, BookBinding.Role role) {
        return new BookBinding.Action(id, x, y, w, h, icon, label, enabled, selected, false, BookBinding.Edge.PAPER, role);
    }
    void activate(String id) {
        if (!current()) return;
        var offered = actions().stream().filter(a -> a.id().equals(id) && a.enabled()).findFirst();
        if (offered.isEmpty()) return;
        focus = id; keyboardFocus = false;
        if (id.equals("filter_close")) { if (sortOpen) { sortOpen = false; focus = "filter_sort_open"; } else close(); return; }
        if (id.equals("filter_sort_open")) { sortOpen = true; focus = "filter_sort_" + source.query.sort().key(); return; }
        if (id.equals("filter_hide_flex")) { source.query(new RecipeQuery.State(!source.query.hideFlex(), source.query.sort(), source.query.direction())); return; }
        if (id.startsWith("filter_sort_")) {
            source.query(new RecipeQuery.State(source.query.hideFlex(), RecipeQuery.Sort.valueOf(id.substring("filter_sort_".length()).toUpperCase(java.util.Locale.ROOT)), source.query.direction()));
            sortOpen = false; focus = "filter_sort_open"; return;
        }
        if (id.startsWith("filter_direction_")) {
            source.query(new RecipeQuery.State(source.query.hideFlex(), source.query.sort(), RecipeQuery.Direction.valueOf(id.substring("filter_direction_".length()).toUpperCase(java.util.Locale.ROOT)))); return;
        }
        if (id.startsWith("filter_source_")) source.action("source_" + id.substring("filter_source_".length()), null);
        else if (id.startsWith("filter_missing_")) {
            // The offered domain is rechecked here; no Save and no second accepted value.
            int value = Integer.parseInt(id.substring("filter_missing_".length()));
            if (source.settingsReady() && value >= 0 && value <= 3) { source.limit = value; source.refresh(); }
        }
    }
    String focus() { return isOpen() && keyboardFocus ? focus : ""; }
    boolean key(int key, int modifiers) {
        if (!isOpen()) return false;
        if (key == GLFW.GLFW_KEY_ESCAPE) { if (sortOpen) { sortOpen = false; focus = "filter_sort_open"; } else close(); return true; }
        var available = actions().stream().filter(BookBinding.Action::enabled)
                .filter(a -> !a.id().startsWith("filter_missing_") || a.id().equals("filter_missing_" + source.limit)).toList();
        if (key == GLFW.GLFW_KEY_TAB) {
            int at = -1; for (int i = 0; i < available.size(); i++) if (available.get(i).id().equals(focus)) at = i;
            int step = (modifiers & GLFW.GLFW_MOD_SHIFT) != 0 ? -1 : 1;
            focus = available.get(Math.floorMod(at + step, available.size())).id(); narrate();
        } else if (focus.startsWith("filter_missing_") && source.settingsReady()
                && (key == GLFW.GLFW_KEY_LEFT || key == GLFW.GLFW_KEY_RIGHT || key == GLFW.GLFW_KEY_HOME || key == GLFW.GLFW_KEY_END)) {
            int value = key == GLFW.GLFW_KEY_HOME ? 0 : key == GLFW.GLFW_KEY_END ? 3
                    : Math.clamp(source.limit + (key == GLFW.GLFW_KEY_LEFT ? -1 : 1), 0, 3);
            activate("filter_missing_" + value); narrate();
        } else if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER || key == GLFW.GLFW_KEY_SPACE) { activate(focus); narrate(); }
        keyboardFocus = true; return true;
    }
    private void narrate() {
        var selected = actions().stream().filter(a -> a.id().equals(focus)).findFirst();
        selected.ifPresent(a -> Minecraft.getInstance().getNarrator().sayNow(a.label().copy().append(a.selected() ? ": selected" : "")));
    }
    private static ResourceLocation icon(String name) { return ResourceLocation.fromNamespaceAndPath("cooking_the_book", "textures/gui/icons/query-" + name + ".png"); }
    private static ResourceLocation sortIcon(RecipeQuery.Sort sort) { return icon(switch (sort) { case SUGGESTED -> "suggested-order"; case DURATION -> "effect-duration"; default -> sort.key(); }); }
    private static Component sortText(RecipeQuery.Sort sort) { return text("sort." + sort.key()); }
    private static Component text(String key) { return Component.translatable("book.cooking_the_book.filters." + key); }
}
