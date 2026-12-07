package design.inherent.cooking_the_book.nativetest;

import com.pockyl.diegesis.api.client.StationView;
import com.pockyl.diegesis.api.client.book.Book;
import com.pockyl.diegesis.api.client.book.BookSource;
import com.pockyl.diegesis.api.client.book.BookStyle;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;

/** One-book retention control. Weak-reference collection is observed, never promised by a GC deadline. */
final class NativeRetentionJourney {
    private static int phase, wait, reopened, pageKeys = -1, pickKeys = -1;
    private static String memory;
    private static CompoundTag data;
    private static List<ItemStack> inventory;
    private static final List<WeakReference<Object>> sources = new ArrayList<>();
    private static final List<Map<String, Object>> observations = new ArrayList<>();

    static boolean tick(StationView view, Map<String, Object> report) throws Exception {
        var mc = Minecraft.getInstance(); report.put("retentionPhase", phase); report.put("observations", observations);
        if (++wait < 12) return false;
        Object book = book(view); BookSource source = (BookSource) field(book, "source");
        if (phase == 0) {
            data = view.state().save(mc.level.registryAccess()); memory = source.memory();
            inventory = new ArrayList<>();
            for (int i = 0; i < mc.player.getInventory().getContainerSize(); i++) inventory.add(mc.player.getInventory().getItem(i).copy());
            sources.add(new WeakReference<>(source)); bounded(source); press(GLFW.GLFW_KEY_END); next("native_last_page_requested");
        } else if (phase == 1) {
            require((Integer) field(book, "page") > 0, "Native paging has multiple loaded result pages");
            if (pageKeys < 0) { pageKeys = nativeMap("PAGES").size(); pickKeys = nativeMap("PICKS").size(); }
            stableMemory(source); press(GLFW.GLFW_KEY_HOME); next("native_first_page_requested");
        } else if (phase == 2) {
            require((Integer) field(book, "page") == 0, "Native Home returns first page"); unchanged(view);
            mc.screen.onClose(); next("native_close_requested");
        } else if (phase == 4) {
            report.put("reopenAnimationOpen", field(book, "open"));
            if ((Float) field(book, "open") < 1.0f) return false;
            Object prior = sources.getLast().get();
            require(prior == null || field(prior, "view") != view, "Reopening creates a new view/source");
            if (prior != null) require(!((StationView) field(prior, "view")).isFocused(), "Prior view loses focus");
            stableMemory(source); bounded(source); unchanged(view); sources.add(new WeakReference<>(source)); reopened++;
            observations.add(Map.of("reopened", reopened, "sourceIdentity", System.identityHashCode(source), "pageKeys", nativeMap("PAGES").size(), "pickKeys", nativeMap("PICKS").size()));
            if (reopened < 8) { press(GLFW.GLFW_KEY_END); phase = 1; wait = 0; }
            else { System.gc(); phase = 5; wait = 0; }
        } else if (phase == 5) {
            // A separate native tick after the explicit GC request avoids holding prior sources in this stack.
            stableMemory(source); bounded(source); unchanged(view);
            long collected = sources.stream().limit(sources.size() - 1L).filter(ref -> ref.get() == null).count();
            report.put("retention", Map.of("nativeReopens", reopened, "observedSources", sources.size(),
                    "oldSourcesCollectedAfterGcRequest", collected, "oldSourcesObserved", sources.size() - 1,
                    "nativePageKeys", pageKeys, "nativePickKeys", pickKeys, "memoryNamespace", memory,
                    "bookAndInventoryUnchanged", true, "gcCollectionIsObservation", true));
            report.put("retentionPassed", true); return true;
        }
        return false;
    }
    static void closed() {
        if (phase == 3 && Minecraft.getInstance().screen == null && ++wait > 12) { NativeClientSmoke.requestUse(); next("native_reopen_use_requested"); }
    }
    private static void bounded(BookSource source) throws Exception {
        int index = ((List<?>) field(source, "index")).size();
        require(index > 0 && source.pages((StationView) field(source, "view")).size() <= index + 512, "Publication bounded by loaded recipes plus bounded unavailable favorites");
        require(((Map<?, ?>) field(source, "matches")).size() <= index, "One match per indexed recipe at most");
        require(((Map<?, ?>) field(source, "requirements")).size() <= index, "One requirement group list per indexed recipe at most");
    }
    private static void stableMemory(BookSource source) throws Exception {
        require(source.memory().equals(memory), "All reopens share the original book's memory namespace");
        require(nativeMap("PAGES").size() == pageKeys && nativeMap("PICKS").size() == pickKeys, "Reopens do not accumulate native memory entries");
    }
    private static void unchanged(StationView view) {
        var mc = Minecraft.getInstance(); require(data.equals(view.state().save(mc.level.registryAccess())), "Reopens preserve book/tray/favorite data");
        for (int i = 0; i < inventory.size(); i++) require(ItemStack.matches(inventory.get(i), mc.player.getInventory().getItem(i)), "Inventory count/components unchanged at " + i);
        require(mc.player.inventoryMenu.getCarried().isEmpty(), "No carried stack after reopen");
    }
    private static Map<?, ?> nativeMap(String name) throws Exception { Field f = Book.class.getDeclaredField(name); f.setAccessible(true); return (Map<?, ?>) f.get(null); }
    private static Object book(StationView view) throws Exception { var n = view.node(BookStyle.DEFAULT.node()).orElseThrow(); var m = n.getClass().getDeclaredMethod("painter"); m.setAccessible(true); return m.invoke(n); }
    private static Object field(Object value, String name) throws Exception { Field f = value.getClass().getDeclaredField(name); f.setAccessible(true); return f.get(value); }
    private static void press(int key) { require(Minecraft.getInstance().screen.keyPressed(key,0,0), "Original native screen accepts the paging key"); }
    private static void next(String name) { observations.add(Map.of("phase",phase,"name",name)); phase++; wait=0; }
    private static void require(boolean okay, String message) { if (!okay) throw new IllegalStateException(message); }
    private NativeRetentionJourney() {}
}
