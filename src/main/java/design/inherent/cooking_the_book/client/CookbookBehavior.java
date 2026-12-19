package design.inherent.cooking_the_book.client;

import com.pockyl.diegesis.api.client.StationBehavior;
import com.pockyl.diegesis.api.client.StationView;
import com.pockyl.diegesis.api.client.book.Book;
import com.pockyl.diegesis.api.event.SceneEvent;
import net.minecraft.world.item.ItemStack;

/** Delegate the actual book to Diegesis, adding only Cooking: The Book's controls and cached recipe publication. */
final class CookbookBehavior implements StationBehavior {
    private final CookbookSource source;
    private final Book nativeBook;
    private final StationBehavior book;
    private boolean opening, opened;
    private final CookbookControls controls;
    private int ticks;
    CookbookBehavior(StationView view) {
        source = new CookbookSource(view); nativeBook = new Book(source,com.pockyl.diegesis.api.client.book.BookStyle.DEFAULT.withSearch(!design.inherent.diegesisbook.ExtendedBook.class.isAssignableFrom(Book.class))); book = nativeBook.behavior(); controls = new CookbookControls(source);
        if ((Object)nativeBook instanceof design.inherent.diegesisbook.ExtendedBook extension) { extension.cookingTheBook$attach(controls); controls.bridge(extension); controls.search(extension::cookingTheBook$openSearch); }
    }
    @Override public void onSceneReady(StationView view) { book.onSceneReady(view); }
    @Override public void onOpen(StationView view) {
        source.begin(); opening = true; opened = false; openWhenReady(view); controls.open(); view.showOverlay(controls);
    }
    @Override public void onClose(StationView view) { CookbookFilters.retire(source); source.retired(); opening = false; if (opened) book.onClose(view); opened = false; controls.onClosed(); }
    @Override public void tick(StationView view) { if (++ticks % 5 == 0) source.refresh(); openWhenReady(view); }
    @Override public void onStateChanged(StationView view, com.pockyl.diegesis.api.state.StationState.Changes changes) { source.refresh(); book.onStateChanged(view, changes); }
    @Override public void frame(StationView view, float delta) { openWhenReady(view); book.frame(view, delta); controls.extended((Object)nativeBook instanceof design.inherent.diegesisbook.ExtendedBook && opened && nativeBook.isOpen()); controls.resumeIfReturned(); }
    @Override public void onEvent(StationView view, SceneEvent event) {
        source.restoringSelection(!nativeBook.isOpen());
        try { book.onEvent(view, event); } finally { source.restoringSelection(false); }
    }
    @Override public boolean onItemClick(StationView view, String node, ItemStack stack, int button, boolean shift) {
        if (controls.dismissFiltersForItemClick()) return true;
        source.restoringSelection(!nativeBook.isOpen());
        try { return book.onItemClick(view, node, stack, button, shift); } finally { source.restoringSelection(false); }
    }
    @Override public boolean onScroll(StationView view, String node, double amount) { return controls.filtersOpen() || book.onScroll(view, node, amount); }
    @Override public boolean onKey(StationView view, int key, int scan, int modifiers) { return ((Object)nativeBook instanceof design.inherent.diegesisbook.ExtendedBook extension && extension.cookingTheBook$key(key,scan,modifiers)) || (!Book.typing() && controls.key(key, modifiers)) || book.onKey(view, key, scan, modifiers); }
    private void openWhenReady(StationView view) {
        if (!opening || !source.readyForBook()) return;
        // The original native restore must see the server-issued book identity and its own pick memory.
        // Automatic fallback applies only after restoration, when a previously listed recipe disappears.
        source.restoringSelection(true);
        try { book.onOpen(view); opening = false; opened = true; }
        finally { source.restoringSelection(false); }
    }
    @Override public boolean onChar(StationView view, char c, int modifiers) { return ((Object)nativeBook instanceof design.inherent.diegesisbook.ExtendedBook extension && extension.cookingTheBook$character(c,modifiers)) || book.onChar(view,c,modifiers); }
}
