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

/** A presentation-only paper beside this held book. The original source owns every accepted value. */
final class CookbookPaperFilters {
    private final CookbookSource source;
    private UUID bookId;
    private Screen parent;
    private boolean open, restoreInventory, keyboardFocus;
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
        restoreInventory = source.view.isInventoryOpen(); open = true; keyboardFocus = false; focus = "filter_source_auto";
        source.view.setInventoryOpen(false);
        narrate();
    }
    void close() {
        boolean restore = current(); open = false; parent = null;
        if (restore) source.view.setInventoryOpen(restoreInventory);
    }
    void retire() { open = false; parent = null; }
    Optional<BookBinding.Paper> paper() {
        if (!isOpen()) return Optional.empty();
        String using = CookbookLogic.usesTrayOnly(source.view.state()) ? "Tray only" : "Tray + inventory";
        return Optional.of(new BookBinding.Paper(159, 2, 78, 94, List.of(
                new BookBinding.Caption(165, 8, 58, .6f, text("title")),
                new BookBinding.Caption(165, 20, 66, .5f, text("source")),
                new BookBinding.Caption(165, 64, 66, .45f, Component.literal("Using: " + using)),
                new BookBinding.Caption(165, 73, 66, .5f, text("missing")))));
    }
    List<BookBinding.Action> actions() {
        if (!isOpen()) return List.of();
        var result = new ArrayList<BookBinding.Action>();
        result.add(action("filter_close", 228, 11, 8, 8, Component.literal("Close filters"), true, false,
                ResourceLocation.fromNamespaceAndPath("cooking_the_book", "textures/gui/icons/close-cookbook.png")));
        String mode = CookbookLogic.sourceMode(source.view.state().data());
        var modes = List.of("auto", "tray", "all");
        for (int i = 0; i < modes.size(); i++) {
            String choice = modes.get(i);
            result.add(action("filter_source_" + choice, 198, 32 + i * 12, 66, 10, text(choice), true, mode.equals(choice), null));
        }
        for (int value = 0; value <= 3; value++) result.add(action("filter_missing_" + value,
                172.5f + value * 17, 87, 15, 10, Component.literal(Integer.toString(value)), source.settingsReady(), source.limit == value, null));
        return List.copyOf(result);
    }
    private static BookBinding.Action action(String id, float x, float y, float w, float h, Component label, boolean enabled, boolean selected, ResourceLocation icon) {
        return new BookBinding.Action(id, x, y, w, h, icon, label, enabled, selected, false, BookBinding.Edge.PAPER, BookBinding.Role.ACTION);
    }
    void activate(String id) {
        if (!current()) return;
        var offered = actions().stream().filter(a -> a.id().equals(id) && a.enabled()).findFirst();
        if (offered.isEmpty()) return;
        focus = id; keyboardFocus = false;
        if (id.equals("filter_close")) { close(); return; }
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
        if (key == GLFW.GLFW_KEY_ESCAPE) { close(); return true; }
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
    private static Component text(String key) { return Component.translatable("book.cooking_the_book.filters." + key); }
}
