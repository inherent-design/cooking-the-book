package design.inherent.cooking_the_book.client;

import com.pockyl.diegesis.api.client.ScreenOverlay;
import design.inherent.cooking_the_book.CookbookLogic;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.lwjgl.glfw.GLFW;

/** Native controls over the existing book and server commands; the filter owns no separate draft. */
final class CookbookControls implements ScreenOverlay, design.inherent.diegesisbook.BookBinding {
    @Override public boolean keepVariantsOpen() { return true; }
    private boolean extended;
    private Runnable search;
    private final CookbookSearchInput queryInput = new CookbookSearchInput();
    void search(Runnable action) { search = action; }
    @Override public java.util.Optional<design.inherent.diegesisbook.BookTextInput> queryInput() { return java.util.Optional.of(queryInput); }
    void extended(boolean value) { if (extended != value) { extended = value; captions = ""; } }
    @Override public boolean acceptsInput() { return !closed && menu == Menu.NONE && source.view.isFocused(); }
    @Override public String keyboardFocus() { return keyboardFocus ? focus : ""; }
    @Override public List<design.inherent.diegesisbook.BookBinding.Action> actions() {
        update(); List<design.inherent.diegesisbook.BookBinding.Action> result = new ArrayList<>();
        for (int i = 0; i < Math.min(8, buttons.size()); i++) {
            String id = ids.get(i); boolean bookmark = id.equals("favorites") || id.equals("favorite");
            float x = id.equals("favorites") ? 12.706f : id.equals("favorite") ? 136.050f : 149.5f;
            float y = switch (id) { case "favorites" -> -5.5f; case "favorite" -> 2.086f; case "close" -> 6.5f; case "search" -> 20.5f; case "filters" -> 34.5f; case "return" -> 48.5f; case "settings" -> 62.5f; default -> 85.410f; };
            float width = id.equals("favorites") ? 13 : id.equals("favorite") ? 10 : 11;
            float height = id.equals("favorites") ? 11 : id.equals("favorite") ? 16.2f : 13;
            String icon = icon(id);
            result.add(new design.inherent.diegesisbook.BookBinding.Action(id,x,y,width,height,icon == null ? null : ResourceLocation.fromNamespaceAndPath("cooking_the_book","textures/gui/icons/" + icon + ".png"),description(buttons.get(i)),buttons.get(i).active,id.equals("favorite") ? source.isFavorite() : id.equals("favorites") && source.favoritesOnly,bookmark,
                    bookmark ? design.inherent.diegesisbook.BookBinding.Edge.TOP : design.inherent.diegesisbook.BookBinding.Edge.OUTER_RIGHT,
                    id.equals("search") ? design.inherent.diegesisbook.BookBinding.Role.QUERY : design.inherent.diegesisbook.BookBinding.Role.ACTION));
        }
        return List.copyOf(result);
    }
    @Override public void activate(String id) {
        update(); int i = ids.indexOf(id);
        if (i >= 0 && buttons.get(i).active && !closed && source.view.isFocused()) { setFocus(id, false); buttons.get(i).onPress(); }
    }
    private enum Menu { NONE, FILTERS }
    private final CookbookSource source;
    private final List<Button> buttons = new ArrayList<>();
    private final List<String> ids = new ArrayList<>();
    private int width = -1, height = -1, bottom, summaryY, panelX, panelY, panelWidth, panelBottom;
    private String focus = "", captions = "";
    private Menu menu = Menu.NONE;
    private boolean closed, keyboardFocus;
    private net.minecraft.client.gui.screens.Screen settingsParent;
    CookbookControls(CookbookSource source) { this.source = source; }
    void open() { closed = false; }
    boolean menuOpen() { return !closed && menu != Menu.NONE; }
    void resumeIfReturned() {
        var mc = Minecraft.getInstance();
        if (settingsParent != null && mc.screen == settingsParent && source.view.isFocused()) {
            settingsParent = null; open(); source.view.showOverlay(this);
        }
    }
    @Override public boolean beside() { return true; }
    @Override public boolean contains(double x, double y) {
        return !closed && (menu != Menu.NONE || !extended && x >= 4 && x < width - 4 && y >= 4 && y <= bottom);
    }
    @Override public void onClosed() { closed = true; menu = Menu.NONE; captions = ""; }
    @Override public void render(GuiGraphics graphics, int mouseX, int mouseY, float tick) {
        if (closed) return;
        update(); var mc = Minecraft.getInstance(); var font = mc.font;
        if (!keyboardFocus && buttons.stream().noneMatch(b -> b.isMouseOver(mouseX, mouseY))) setFocus("", false);
        if (!extended) graphics.fill(4, 4, width - 4, bottom, 0xEE202020);
        if (!extended) for (int i = 0; i < Math.min(8, buttons.size()); i++) buttons.get(i).render(graphics, mouseX, mouseY, tick);
        if (!extended || menu == Menu.FILTERS) graphics.drawWordWrap(font, Component.literal(summary()), 13, summaryY, width - 22, 0xFFE8E8E8);
        String message = feedback();
        if (!message.isEmpty()) graphics.drawWordWrap(font, Component.literal(message), 9, summaryY + summaryHeight() + 3, width - 18, 0xFFE8E8E8);
        if (menu == Menu.FILTERS) {
            graphics.fill(panelX - 3, panelY - 3, panelX + panelWidth + 3, panelBottom + 3, 0xFFAAAAAA);
            graphics.fill(panelX - 2, panelY - 2, panelX + panelWidth + 2, panelBottom + 2, 0xFF303030);
            graphics.drawString(font, "Ingredient source", panelX + 5, panelY + 4, 0xFFE8E8E8, false);
            graphics.drawString(font, "Missing ingredients upto", panelX + 5, panelY + 92, 0xFFE8E8E8, false);
            for (int i = 8; i < buttons.size(); i++) buttons.get(i).render(graphics, mouseX, mouseY, tick);
        }
        // Draw only this layer's tooltip, after all its content. Never queue a toolbar tooltip
        // through the enclosing screen while a filter panel covers the book.
        Button tooltipButton = tooltipButton(mouseX, mouseY);
        Component tip = tooltipButton == null ? null : description(tooltipButton);
        if (tip != null) {
            graphics.pose().pushPose();
            graphics.pose().translate(0, 0, 500);
            graphics.renderTooltip(font, font.split(tip, Math.max(40, Math.min(260, width - 24))),
                    keyboardFocus ? tooltipButton.getX() + tooltipButton.getWidth() / 2 : mouseX,
                    keyboardFocus ? tooltipButton.getY() + tooltipButton.getHeight() : mouseY);
            graphics.pose().popPose();
        }
    }
    @Override public boolean mouseClicked(double x, double y, int button) {
        if (closed || !source.view.isFocused()) return true;
        update();
        for (int i = 0; i < buttons.size(); i++) {
            Button b = buttons.get(i);
            if (extended && i < 8) continue;
            if (b.active && b.isMouseOver(x, y)) { setFocus(ids.get(i), false); b.mouseClicked(x, y, button); return true; }
        }
        setFocus("", false);
        if (menu != Menu.NONE && !(x >= panelX && x <= panelX + panelWidth && y >= panelY && y <= panelBottom)) dismiss();
        return true;
    }
    boolean key(int key, int modifiers) {
        if (closed || !source.view.isFocused()) return false;
        update();
        if (key == GLFW.GLFW_KEY_ESCAPE && menu != Menu.NONE) { dismiss(); update(); return true; }
        if (key == GLFW.GLFW_KEY_TAB) {
            var available = new ArrayList<String>();
            for (int i = 0; i < buttons.size(); i++) if (buttons.get(i).active && (menu == Menu.NONE || i >= 8)) available.add(ids.get(i));
            if (available.isEmpty()) return menu != Menu.NONE;
            boolean reverse = (modifiers & GLFW.GLFW_MOD_SHIFT) != 0;
            int current = available.indexOf(focus);
            setFocus(available.get(current < 0 ? (reverse ? available.size() - 1 : 0)
                    : Math.floorMod(current + (reverse ? -1 : 1), available.size())), true);
            return true;
        }
        if (menu == Menu.FILTERS && focus.startsWith("missing_") && source.settingsReady()) {
            int selected = Integer.parseInt(focus.substring("missing_".length()));
            int next = switch (key) {
                case GLFW.GLFW_KEY_LEFT -> Math.max(0, selected - 1);
                case GLFW.GLFW_KEY_RIGHT -> Math.min(3, selected + 1);
                case GLFW.GLFW_KEY_HOME -> 0;
                case GLFW.GLFW_KEY_END -> 3;
                default -> -1;
            };
            if (next >= 0) { chooseMissing(next); setFocus("missing_" + next, true); return true; }
        }
        int current = ids.indexOf(focus);
        if (current >= 0 && (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER || key == GLFW.GLFW_KEY_SPACE)) {
            Button button = buttons.get(current); if (button.active) button.onPress(); return true;
        }
        return menu != Menu.NONE;
    }
    private void setFocus(String id, boolean narrate) {
        focus = id; keyboardFocus = narrate;
        for (int i = 0; i < buttons.size(); i++) buttons.get(i).setFocused(ids.get(i).equals(id));
        int index = ids.indexOf(id);
        if (narrate && index >= 0) Minecraft.getInstance().getNarrator().sayNow(description(buttons.get(index)));
    }
    private void toggleFilters() {
        if (menu == Menu.FILTERS) { dismiss(); return; }
        menu = Menu.FILTERS; captions = ""; update(); setFocus("auto", keyboardFocus);
    }
    private void dismiss() { focus = "filters"; menu = Menu.NONE; captions = ""; }
    private String sourceLabel() {
        String mode = CookbookLogic.sourceMode(source.view.state().data());
        return mode.equals("auto") ? "Auto: " + (CookbookLogic.usesTrayOnly(source.view.state()) ? "tray only" : "tray + inventory")
                : mode.equals("all") ? "Tray + inventory" : "Tray only";
    }
    private String summary() { return sourceLabel() + " · " + missingLabel(source.limit); }
    private static String missingLabel(int limit) { return limit == 0 ? "Ready only" : "Up to " + limit + " missing ingredient" + (limit == 1 ? "" : "s"); }
    private void update() {
        var mc = Minecraft.getInstance(); int w = mc.getWindow().getGuiScaledWidth(), h = mc.getWindow().getGuiScaledHeight();
        String mode = CookbookLogic.sourceMode(source.view.state().data());
        String signature = menu + "|" + summary() + "|" + source.favoritesOnly + "|" + source.isFavorite() + "|" + source.displayed + "|" + source.detailPage + "|" + source.detailPages + "|" + feedback();
        if (width != w || height != h || !captions.equals(signature)) {
            width = w; height = h; captions = signature; buttons.clear(); ids.clear();
            List<String> labels = List.of(source.favoritesOnly ? "Show suggestions" : "Show favorites",source.isFavorite() ? "Remove favorite" : "Favorite recipe","Close cookbook","Search recipes","Filters","Return all to inventory","Settings","Read recipe");
            int x = 9, y = 9;
            for (int i = 0; i < labels.size(); i++) {
                String label = labels.get(i); boolean iconOnly = i >= 2 && i != 4;
                int measured = iconOnly ? 24 : Math.min(Math.max(60,mc.font.width(label) + 32),width - 18);
                if (x + measured > width - 9) { x = 9; y += 24; }
                switch (i) {
                    case 0 -> add("favorites",label,x,y,measured,() -> { source.favoritesOnly = !source.favoritesOnly; source.refresh(); },false);
                    case 1 -> add("favorite",label,x,y,measured,() -> source.action("favorite",source.displayed),false);
                    case 2 -> add("close",label,x,y,measured,() -> { if (mc.screen != null) mc.screen.onClose(); },true);
                    case 3 -> add("search",label,x,y,measured,() -> { if (search != null) search.run(); },true);
                    case 4 -> add("filters",label,x,y,measured,this::toggleFilters,false);
                    case 5 -> add("return",label,x,y,measured,() -> source.action("return_all",null),true);
                    case 6 -> add("settings",label,x,y,measured,() -> { menu = Menu.NONE; focus = "settings"; settingsParent = mc.screen; mc.setScreen(CookbookPreferences.screen(settingsParent)); },true);
                    case 7 -> add("read",label,x,y,measured,() -> mc.getNarrator().sayNow(source.spokenRecipe()),true);
                }
                x += measured + 5;
            }
            summaryY = y + 27;
            bottom = summaryY + summaryHeight() + (feedback().isEmpty() ? 0 : textHeight(feedback()) + 3) + 5;
            panelWidth = Math.min(270, width - 24); panelX = width - panelWidth - 12; panelY = bottom + 5;
            if (menu == Menu.FILTERS) {
                int py = panelY + 17;
                for (String choice : List.of("auto", "tray", "all")) {
                    String label = choice.equals("auto") ? "Auto" : choice.equals("tray") ? "Tray only" : "Tray + inventory";
                    add(choice, label + (mode.equals(choice) ? " (selected)" : ""), panelX + 5, py, panelWidth - 10, () -> source.action("source_" + choice, null), false); py += 24;
                }
                int contentWidth = panelWidth - 10, distributed = contentWidth - 12;
                for (int value = 0; value <= 3; value++) {
                    int chosen = value, left = panelX + 5 + value * distributed / 4 + value * 4;
                    int right = panelX + 5 + (value + 1) * distributed / 4 + value * 4;
                    var builder = Button.builder(Component.literal(Integer.toString(value)), ignored -> {
                        if (!closed && source.view.isFocused()) chooseMissing(chosen);
                    }).bounds(left, panelY + 105, right - left, 20);
                    buttons.add(builder.build(b -> new MissingButton(b, chosen))); ids.add("missing_" + value);
                }
                panelBottom = panelY + 130;
            }
        }
        for (int i = 0; i < buttons.size(); i++) {
            Button b = buttons.get(i); String id = ids.get(i); b.setFocused(id.equals(focus));
            b.active = List.of("filters", "return", "settings", "close").contains(id) || source.settingsReady();
            if (List.of("favorite", "read").contains(id) && source.displayed.isEmpty()) b.active = false;
            if (id.equals("search") && search == null) b.active = false;
        }
    }
    private void add(String id, String label, int x, int y, int w, Runnable action, boolean iconOnly) {
        String icon = icon(id);
        var builder = Button.builder(Component.literal(label), ignored -> { if (!closed && source.view.isFocused()) action.run(); }).bounds(x, y, w, 20);
        Button b = icon == null ? builder.build() : builder.build(value -> new IconButton(value, icon, iconOnly));
        buttons.add(b); ids.add(id);
    }
    private String icon(String id) {
        return switch (id) {
            case "filters" -> "filters";
            case "search" -> "search-recipes";
            case "favorites" -> source.favoritesOnly ? "recipe-details" : "favorites";
            case "favorite" -> source.isFavorite() ? "favorite-on" : "favorite-off";
            case "tray" -> "tray";
            case "all" -> "inventory";
            case "details" -> "recipe-details";
            case "read" -> "read-recipe";
            case "return" -> "return-all-to-inventory";
            case "settings" -> "settings";
            case "close" -> "close-cookbook";
            default -> null;
        };
    }
    private void chooseMissing(int value) {
        if (source.limit != value) { source.limit = value; source.refresh(); }
    }
    private Button tooltipButton(int x, int y) {
        Button focused = null;
        for (int i = menu == Menu.NONE ? 0 : 8; i < buttons.size(); i++) {
            if (extended && i < 8) continue;
            Button b = buttons.get(i);
            if (b.isMouseOver(x, y)) return b;
            if (keyboardFocus && b.isFocused()) focused = b;
        }
        return focused;
    }
    private Component description(Button button) {
        int at = buttons.indexOf(button); String id = ids.get(at);
        if (id.equals("search")) return Component.literal(search == null ? "Use the native book Search tab on this Diegesis version." : "Search recipes while typing. Enter stops editing; the clear button removes the query.");
        if (id.equals("filters")) return Component.literal("Choose Auto or a manual source and a missing-ingredient limit. Tab moves between controls; Escape dismisses the menu.");
        if (id.startsWith("missing_")) {
            int value = Integer.parseInt(id.substring("missing_".length()));
            return Component.literal(missingLabel(value) + (source.limit == value ? " (selected)" : ""));
        }
        return button.getMessage();
    }
    private final class MissingButton extends Button {
        private final int limit;
        MissingButton(Button.Builder builder, int limit) { super(builder); this.limit = limit; }
        @Override protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float tick) {
            super.renderWidget(graphics, mouseX, mouseY, tick);
            if (source.limit == limit) graphics.renderOutline(getX(), getY(), getWidth(), getHeight(), 0xFFFFD37F);
        }
    }
    /** Native input and full narration; action-only buttons draw their reviewed glyph at the center. */
    private static final class IconButton extends Button {
        private final ResourceLocation icon;
        private final boolean iconOnly;
        IconButton(Button.Builder builder, String name, boolean iconOnly) {
            super(builder); this.iconOnly = iconOnly;
            icon = ResourceLocation.fromNamespaceAndPath("cooking_the_book", "textures/gui/icons/" + name + ".png");
        }
        @Override public void renderString(GuiGraphics graphics, Font font, int color) {
            graphics.setColor((color >> 16 & 255) / 255f, (color >> 8 & 255) / 255f, (color & 255) / 255f, (color >>> 24) / 255f);
            try { graphics.blit(icon, getX() + (iconOnly ? (getWidth() - 12) / 2 : 5), getY() + (getHeight() - 12) / 2, 0, 0, 12, 12, 12, 12); }
            finally { graphics.setColor(1, 1, 1, 1); }
            if (!iconOnly) renderScrollingString(graphics, font, getMessage(), getX() + 21, getY(), getX() + getWidth() - 5, getY() + getHeight(), color);
        }
    }
    private String feedback() {
        String outcome = source.view.state().data().getString("message");
        if (!source.settingsReady()) return (outcome.isEmpty() ? "" : outcome + " ")
                + "Recipe preferences are unavailable. Open Settings for details. You can still return tray items.";
        return outcome;
    }
    private int summaryHeight() { return Minecraft.getInstance().font.split(Component.literal(summary()), Math.max(1, width - 22)).size() * Minecraft.getInstance().font.lineHeight; }
    private int textHeight(String message) { return Minecraft.getInstance().font.split(Component.literal(message), Math.max(1, width - 18)).size() * Minecraft.getInstance().font.lineHeight; }
}
