package design.inherent.cooking_the_book.nativetest;

import com.pockyl.diegesis.api.client.StationView;
import com.pockyl.diegesis.api.client.book.BookStyle;
import com.pockyl.diegesis.impl.client.focus.FocusScreen;
import design.inherent.cooking_the_book.CookbookLogic;
import design.inherent.diegesisbook.BookBinding;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;
import static design.inherent.diegesisbook.NativeBookAccess.*;

/** Actual root-screen clicks on the page-plane paper; no replacement input or source writer. */
final class NativePaperFiltersJourney {
    private static int phase, wait, originalScale;
    private static StationView original;
    private static UUID bookId;
    private static boolean drawer, highScaleProjected;
    private static byte[] preferences;
    private static List<ItemStack> inventory;
    private static Object picked;
    private static long revision;
    private static final List<Object> observations = new ArrayList<>();
    static boolean tick(StationView view, Map<String,Object> report) throws Exception {
        var mc = Minecraft.getInstance(); report.put("paperFiltersPhase", phase); report.put("observations", observations);
        if (++wait < 12) return false;
        require(wait < 300, "Paper phase timed out: " + phase);
        Object book = book(view); BookBinding binding = binding(); Object source = get(binding, "source");
        if (phase == 0) {
            original = view; bookId = view.state().data().getUUID("book_id"); drawer = view.isInventoryOpen(); originalScale = mc.options.guiScale().get();
            preferences = Files.readAllBytes(mc.gameDirectory.toPath().resolve("config/cooking_the_book/preferences.json"));
            inventory = new ArrayList<>(); for (int i = 0; i < mc.player.getInventory().getContainerSize(); i++) inventory.add(mc.player.getInventory().getItem(i).copy());
            move(view, book, binding, "filters"); next("projected_filter_bookmark");
        } else if (phase == 1) { click(); next("native_filter_click");
        } else if (phase == 2) {
            require(view == original && mc.screen instanceof FocusScreen, "Paper stays in the original book screen");
            var paper = binding.paper().orElseThrow(); require(!view.isInventoryOpen(), "Drawer yields only while paper is open");
            for (var a : binding.actions()) if (a.edge() == BookBinding.Edge.PAPER)
                require(paper.contains(a.x() - a.width()/2, a.y() - a.height()/2) && paper.contains(a.x() + a.width()/2 - .01f, a.y() + a.height()/2 - .01f), "Paper fully contains painted and hit control " + a.id());
            report.put("paperBounds", List.of(paper.x(), paper.y(), paper.width(), paper.height())); capture("paper-default.png");
            move(view, book, binding, "filter_source_tray"); next("same_book_paper_geometry");
        } else if (phase == 3) { click(); next("source_tray_native_click");
        } else if (phase == 4) {
            if (!CookbookLogic.sourceMode(view.state().data()).equals("tray")) return false;
            require(action(binding, "filter_source_tray").selected(), "Selection follows actual server tray echo");
            move(view, book, binding, "filter_source_all"); next("actual_tray_echo");
        } else if (phase == 5) { click(); next("source_all_native_click");
        } else if (phase == 6) {
            if (!CookbookLogic.sourceMode(view.state().data()).equals("all")) return false;
            require(action(binding, "filter_source_all").selected(), "Selection follows actual all echo");
            move(view, book, binding, "filter_source_auto"); next("actual_all_echo");
        } else if (phase == 7) { click(); next("source_auto_native_click");
        } else if (phase == 8) {
            if (!CookbookLogic.sourceMode(view.state().data()).equals("auto")) return false;
            move(view, book, binding, "filter_missing_3"); next("auto_echo_then_missing_pointer");
        } else if (phase == 9) { click(); next("missing_three_native_click");
        } else if (phase == 10) {
            require((int)get(source, "limit") == 3, "Actual paper segment sets original limit");
            press(GLFW.GLFW_KEY_HOME); require((int)get(source, "limit") == 0, "Home selects ready-only");
            press(GLFW.GLFW_KEY_LEFT); require((int)get(source, "limit") == 0, "Lower end clamps");
            press(GLFW.GLFW_KEY_END); press(GLFW.GLFW_KEY_RIGHT); require((int)get(source, "limit") == 3, "Upper end clamps");
            capture("paper-selected.png"); press(GLFW.GLFW_KEY_ESCAPE); next("root_keyboard_segments_and_escape");
        } else if (phase == 11) {
            require(binding.paper().isEmpty() && mc.screen instanceof FocusScreen && view == original, "Escape dismisses only paper");
            require(view.isInventoryOpen() == drawer, "Original drawer state restored");
            move(view, book, binding, "filters"); next("reopen_paper_pointer");
        } else if (phase == 12) { click(); next("reopen_paper_click");
        } else if (phase == 13) {
            require(binding.paper().isPresent(), "Paper reopened");
            mc.options.guiScale().set(4); mc.resizeDisplay();
            report.put("highScaleGui", List.of(mc.getWindow().getGuiScaledWidth(), mc.getWindow().getGuiScaledHeight()));
            move(view, book, binding, "filter_missing_1"); next("high_scale_projected_pointer");
        } else if (phase == 14) {
            if (!highScaleProjected) { move(view, book, binding, "filter_missing_1"); highScaleProjected=true; wait=0; return false; }
            click(); next("high_scale_native_click");
        } else if (phase == 15) {
            require((int)get(source, "limit") == 1, "High-scale pointer uses same page-plane geometry"); capture("paper-high-scale.png");
            picked = get(book, "picked"); NativeExtensionJourney.move(view, book, 20, 40); next("outside_pointer_over_recipe_page");
        } else if (phase == 16) { click(); next("outside_native_dismiss");
        } else if (phase == 17) {
            require(binding.paper().isEmpty() && get(book, "picked") == picked, "Dismiss click does not select underlying recipe");
            require(view.isInventoryOpen() == drawer, "Outside dismissal restores drawer");
            revision = view.state().data().getLong(CookbookLogic.REVISION);
            binding.activate("filter_source_tray"); binding.activate("filter_missing_3");
            next("retired_paper_callbacks_refused");
        } else if (phase == 18) {
            require(view.state().data().getLong(CookbookLogic.REVISION) == revision && CookbookLogic.sourceMode(view.state().data()).equals("auto"), "Closed source callback cannot dispatch");
            require((int)get(source, "limit") == 1, "Closed segment callback cannot change accepted value");
            require(java.util.Arrays.equals(preferences, Files.readAllBytes(mc.gameDirectory.toPath().resolve("config/cooking_the_book/preferences.json"))), "Paper never saves preferences");
            require(view.state().data().getUUID("book_id").equals(bookId), "Same original book identity");
            // The original source commands intentionally persist this book's source/revision NBT.
            require(mc.player.getInventory().getItem(0).is(inventory.getFirst().getItem())
                    && mc.player.getInventory().getItem(0).getCount() == inventory.getFirst().getCount(), "Held book item/count unchanged");
            for (int i = 1; i < inventory.size(); i++) require(ItemStack.matches(inventory.get(i), mc.player.getInventory().getItem(i)), "Items unchanged " + i);
            for (var stack : view.state().getItems(design.inherent.cooking_the_book.Cookbook.TRAY)) require(stack.isEmpty(), "Filter never moves an item into tray");
            require(mc.player.inventoryMenu.getCarried().isEmpty(), "Cursor empty");
            mc.options.guiScale().set(originalScale); mc.resizeDisplay(); report.put("paperFiltersPassed", true); return true;
        }
        return false;
    }
    private static BookBinding binding() throws Exception { var f=FocusScreen.class.getDeclaredField("overlay");f.setAccessible(true);return (BookBinding)f.get(null); }
    private static Object book(StationView v) throws Exception { var n=v.node(BookStyle.DEFAULT.node()).orElseThrow();var m=n.getClass().getDeclaredMethod("painter");m.setAccessible(true);return m.invoke(n); }
    private static BookBinding.Action action(BookBinding b, String id) { return b.actions().stream().filter(a -> a.id().equals(id)).findFirst().orElseThrow(); }
    private static void move(StationView v, Object book, BookBinding b, String id) { var a=action(b,id); NativeExtensionJourney.move(v,book,a.x(),a.y()); }
    private static void click() { NativeExtensionJourney.click(0); }
    private static void press(int key) { Minecraft.getInstance().screen.keyPressed(key,0,0); }
    private static void capture(String name) { var mc=Minecraft.getInstance();net.minecraft.client.Screenshot.grab(Path.of(System.getProperty("cookingthebook.reportRoot")).toFile(),name,mc.getMainRenderTarget(),ignored -> {}); }
    private static void next(String name) { observations.add(Map.of("phase",phase,"name",name));phase++;wait=0; }
    private static void require(boolean value, String message) { if (!value) throw new IllegalStateException(message); }
}
