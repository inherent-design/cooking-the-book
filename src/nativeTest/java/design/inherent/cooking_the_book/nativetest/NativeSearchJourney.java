package design.inherent.cooking_the_book.nativetest;

import com.pockyl.diegesis.api.client.StationView;
import com.pockyl.diegesis.api.client.book.Book;
import com.pockyl.diegesis.api.client.book.BookPage;
import com.pockyl.diegesis.api.client.book.BookSource;
import com.pockyl.diegesis.api.client.book.BookStyle;
import com.pockyl.diegesis.impl.client.focus.FocusScreen;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;

/** Native pointer/character/key input, with read-only observation of the pinned book's state. */
final class NativeSearchJourney {
    private static int phase, wait, point;
    private static StationView original;
    private static CompoundTag state;
    private static List<ItemStack> inventory;
    private static List<String> initial;
    private static double x, y;
    private static final List<Map<String, Object>> observations = new ArrayList<>();
    private static final double[][] SEARCH = {{.555,.26},{.55,.25},{.56,.25},{.55,.27},{.56,.27},{.54,.25},{.57,.25},{.54,.27},{.57,.27}};

    static boolean tick(StationView view, Map<String, Object> report) throws Exception {
        var mc = Minecraft.getInstance(); report.put("searchPhase", phase); report.put("observations", observations);
        if (++wait < 12) return false;
        require(wait < 500, "Search phase timed out: " + phase);
        Object book = book(view);
        if (phase == 0) {
            original = view; state = view.state().save(mc.level.registryAccess());
            inventory = new ArrayList<>();
            for (int i = 0; i < mc.player.getInventory().getContainerSize(); i++) inventory.add(mc.player.getInventory().getItem(i).copy());
            initial = keys(book); require(initial.size() > 8, "Loaded stock provides multiple native pages");
            report.put("initialRows", initial); point(); next("native_search_pointer_requested");
        } else if (phase == 1) {
            if (!(Boolean) field(book, "overSearch")) {
                require(++point < SEARCH.length, "No original search tab under bounded pointer sample"); point(); wait = 0; return false;
            }
            require(view.node(BookStyle.DEFAULT.node()).orElseThrow().isHovered(), "Original native book node hit");
            click(); next("original_search_tab_clicked");
        } else if (phase == 2) {
            require(Book.typing() && (Boolean) field(book, "typing"), "Original search owns character input");
            type("egg"); next("native_characters_egg_entered");
        } else if (phase == 3) {
            require(query(book).equals("egg"), "Characters reach original query exactly");
            var rows = entries(book); require(!rows.isEmpty() && rows.size() < initial.size(), "Search narrows loaded results");
            for (BookPage row : rows) require((row.result().getHoverName().getString() + " " + row.key()).toLowerCase(Locale.ROOT).contains("egg"), "Every original row matches the query");
            report.put("eggRows", keys(book)); capture("search-egg.png");
            press(GLFW.GLFW_KEY_BACKSPACE, 0); require(query(book).equals("eg"), "Backspace removes one character");
            press(GLFW.GLFW_KEY_BACKSPACE, GLFW.GLFW_MOD_CONTROL); require(query(book).isEmpty(), "Control-Backspace clears query");
            type("cookingthebook_nomatch_928461"); next("native_edit_clear_and_no_match_requested");
        } else if (phase == 4) {
            require(entries(book).isEmpty(), "No-match query shows no unrelated native recipes"); capture("search-empty.png");
            require(Book.typing(), "Empty results retain search entry");
            press(GLFW.GLFW_KEY_BACKSPACE, GLFW.GLFW_MOD_CONTROL);
            type("egg"); press(GLFW.GLFW_KEY_ENTER, 0); next("native_enter_finishes_search_entry");
        } else if (phase == 5) {
            require(!Book.typing() && query(book).equals("egg") && mc.screen != null, "Enter ends typing and retains query/book");
            point = 0; point(); next("native_search_clear_pointer_requested");
        } else if (phase == 6) {
            if (!(Boolean) field(book, "overSearch")) {
                require(++point < SEARCH.length, "No original search clear tab under bounded pointer sample"); point(); wait = 0; return false;
            }
            click(); next("original_search_tab_cleared");
        } else if (phase == 7) {
            require(!Book.typing() && query(book).isEmpty() && keys(book).equals(initial), "Clearing restores the original ranked rows");
            press(GLFW.GLFW_KEY_END, 0); next("native_end_page_requested");
        } else if (phase == 8) {
            int page = (Integer) field(book, "page"); require(page > 0, "End reaches a later native page"); report.put("lastPage", page);
            press(GLFW.GLFW_KEY_HOME, 0); next("native_home_page_requested");
        } else if (phase == 9) {
            require((Integer) field(book, "page") == 0, "Home restores first native page"); unchanged(view);
            mc.screen.onClose(); next("native_close_requested");
        } else if (phase == 11) {
            if (view == original) return false;
            require(query(book).isEmpty() && !Book.typing(), "Reopened native book has no stale search capture");
            require(keys(book).equals(initial), "Reopened book retains original ranked suggestions"); unchanged(view);
            report.put("searchPassed", true); next("search_clear_paging_and_reopen_without_item_or_favorite_effects"); return true;
        }
        return false;
    }
    static void closed() {
        if (phase == 10 && Minecraft.getInstance().screen == null && ++wait > 12) { NativeClientSmoke.requestUse(); next("native_reopen_use_requested"); }
    }
    private static void unchanged(StationView view) {
        var mc = Minecraft.getInstance(); require(state.equals(view.state().save(mc.level.registryAccess())), "Search and paging preserve serialized book, tray, source, and favorites");
        for (int i = 0; i < inventory.size(); i++) require(ItemStack.matches(inventory.get(i), mc.player.getInventory().getItem(i)), "Search preserves inventory slot " + i);
        require(mc.player.inventoryMenu.getCarried().isEmpty(), "Search leaves cursor empty");
    }
    private static Object book(StationView view) throws Exception {
        var n = view.node(BookStyle.DEFAULT.node()).orElseThrow(); var m = n.getClass().getDeclaredMethod("painter"); m.setAccessible(true); return m.invoke(n);
    }
    private static Object field(Object value, String name) throws Exception { Field f = value.getClass().getDeclaredField(name); f.setAccessible(true); return f.get(value); }
    private static String query(Object book) throws Exception { return (String) field(book, "query"); }
    private static List<BookPage> entries(Object book) throws Exception {
        List<BookPage> rows = new ArrayList<>();
        for (Object entry : (List<?>) field(book, "entries")) { var m = entry.getClass().getDeclaredMethod("page"); m.setAccessible(true); rows.add((BookPage) m.invoke(entry)); }
        return rows;
    }
    private static List<String> keys(Object book) throws Exception { return entries(book).stream().map(p -> p.key().toString()).toList(); }
    private static void point() {
        var mc = Minecraft.getInstance(); x = mc.getWindow().getGuiScaledWidth() * SEARCH[point][0]; y = mc.getWindow().getGuiScaledHeight() * SEARCH[point][1];
        FocusScreen.forcedMouse = new double[]{x,y}; mc.screen.mouseMoved(x,y);
    }
    private static void click() { var screen = Minecraft.getInstance().screen; screen.mouseClicked(x,y,0); screen.mouseReleased(x,y,0); }
    private static void type(String text) { for (char c : text.toCharArray()) Minecraft.getInstance().screen.charTyped(c,0); }
    private static void press(int key, int modifiers) { Minecraft.getInstance().screen.keyPressed(key,0,modifiers); }
    private static void capture(String name) { var mc = Minecraft.getInstance(); net.minecraft.client.Screenshot.grab(java.nio.file.Path.of(System.getProperty("cookingthebook.reportRoot")).toFile(), name, mc.getMainRenderTarget(), ignored -> {}); }
    private static void next(String name) { observations.add(Map.of("phase",phase,"name",name)); phase++; wait=0; }
    private static void require(boolean okay, String message) { if (!okay) throw new IllegalStateException(message); }
    private NativeSearchJourney() {}
}
