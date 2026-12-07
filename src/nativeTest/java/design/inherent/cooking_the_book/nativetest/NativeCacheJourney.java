package design.inherent.cooking_the_book.nativetest;

import com.pockyl.diegesis.api.client.StationView;
import com.pockyl.diegesis.api.client.book.BookSource;
import com.pockyl.diegesis.api.client.book.BookStyle;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/** Observe the shipped cache in a loaded client; timings are measurements, not universal budgets. */
final class NativeCacheJourney {
    static boolean tick(StationView view, Map<String, Object> report) throws Exception {
        var node = view.node(BookStyle.DEFAULT.node()).orElseThrow();
        var painter = node.getClass().getDeclaredMethod("painter"); painter.setAccessible(true);
        var book = painter.invoke(node);
        var source = (BookSource) field(book, "source");
        var refresh = source.getClass().getDeclaredMethod("refresh"); refresh.setAccessible(true);
        Field limit = declared(source, "limit");
        int originalLimit = limit.getInt(source);
        var originalData = view.state().save(view.level().registryAccess());
        var originalIndex = field(source, "index");
        var rows = new ArrayList<Map<String, Object>>();
        try {
            // Exercise every live filter limit without touching preferences, inventory, or book data.
            for (int value = 0; value <= 3; value++) {
                // Force a genuine changed-limit refresh, even if the requested value was current.
                limit.setInt(source, (value + 1) % 4); refresh.invoke(source);
                limit.setInt(source, value);
                long start = System.nanoTime(); refresh.invoke(source);
                long changedNanos = System.nanoTime() - start;
                var pages = source.pages(view); var matches = field(source, "matches");
                long[] unchanged = new long[64];
                for (int i = 0; i < unchanged.length; i++) {
                    start = System.nanoTime(); refresh.invoke(source); unchanged[i] = System.nanoTime() - start;
                    require(source.pages(view) == pages && field(source, "matches") == matches,
                            "Unchanged refresh retains the same immutable publication");
                    require(field(source, "index") == originalIndex, "Filter changes do not rebuild the loaded index");
                }
                start = System.nanoTime();
                for (int i = 0; i < 1024; i++) require(source.pages(view) == pages, "Page reads retain publication identity");
                long readNanos = System.nanoTime() - start;
                Arrays.sort(unchanged);
                rows.add(Map.of("missingLimit", value, "changedRefreshNanos", changedNanos,
                        "unchangedSamples", unchanged.length, "unchangedMedianNanos", unchanged[32],
                        "unchangedMaxNanos", unchanged[63], "pageReads", 1024, "pageReadBatchNanos", readNanos,
                        "publishedPages", pages.size(), "matchedRecipes", ((Map<?, ?>) matches).size()));
            }
        } finally {
            limit.setInt(source, originalLimit); refresh.invoke(source);
        }
        require(view.state().save(view.level().registryAccess()).equals(originalData), "Cache observation leaves book and tray data unchanged");
        require(limit.getInt(source) == originalLimit, "Original live filter restored");
        report.put("cacheProfile", Map.of("loadedRecipes", ((List<?>) originalIndex).size(), "rows", rows,
                "unchangedRefreshes", 256, "pageReads", 4096, "bookUnchanged", true,
                "scope", "One loaded client and current stock; reflective calls measure original refresh, not wall-clock frame rate"));
        return true;
    }
    private static Field declared(Object value, String name) throws Exception {
        Field f = value.getClass().getDeclaredField(name); f.setAccessible(true); return f;
    }
    private static Object field(Object value, String name) throws Exception { return declared(value, name).get(value); }
    private static void require(boolean okay, String message) { if (!okay) throw new IllegalStateException(message); }
    private NativeCacheJourney() {}
}
