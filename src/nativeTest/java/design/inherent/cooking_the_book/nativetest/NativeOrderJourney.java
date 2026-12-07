package design.inherent.cooking_the_book.nativetest;

import com.pockyl.diegesis.api.client.StationView;
import com.pockyl.diegesis.api.client.book.Book;
import com.pockyl.diegesis.api.client.book.BookPage;
import com.pockyl.diegesis.api.client.book.BookSource;
import com.pockyl.diegesis.api.client.book.BookStyle;
import com.pockyl.diegesis.impl.client.focus.FocusScreen;
import design.inherent.cooking_the_book.Cookbook;
import design.inherent.cooking_the_book.CookbookLogic;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.Items;

/** Observe original native row order across an actual tray transfer; never replace the renderer or matcher. */
final class NativeOrderJourney {
    private static int phase, wait;
    private static double[] tray;
    private static List<String> initial;
    private static final List<Map<String,Object>> observations = new ArrayList<>();

    static boolean tick(StationView view, Map<String,Object> report) throws Exception {
        var mc = Minecraft.getInstance(); report.put("orderPhase", phase); report.put("observations", observations);
        if (++wait < 18) return false;
        if (phase == 0) {
            require(!CookbookLogic.usesTrayOnly(view.state()), "Original initial inventory source");
            initial = published(view); observe(view, "initial", report);
            require(initial.equals(nativeRows(view)), "Initial native rows follow published rank");
            var at = FocusScreen.slotCenter(1); require(at != null, "Actual inventory slot visible"); click(at[0],at[1]); next("native_egg_pickup_requested");
        } else if (phase == 1) {
            if (mc.player.inventoryMenu.getCarried().getCount() != 5) return false;
            require(mc.player.inventoryMenu.getCarried().is(Items.EGG), "Five real eggs carried");
            var at = com.pockyl.diegesis.impl.client.focus.Projector.toScreen(view.node("tray_0").orElseThrow().worldPosition());
            require(at != null, "Actual tray projection"); tray = new double[]{at.x,at.y}; FocusScreen.forcedMouse = tray; next("native_tray_pointer_requested");
        } else if (phase == 2) {
            require(view.node("tray_0").orElseThrow().isHovered(), "Original tray hit"); click(tray[0],tray[1]); next("native_tray_drop_requested");
        } else if (phase == 3) {
            if (view.state().getItem(Cookbook.slot(0)).getCount() != 5) return false;
            require(mc.player.inventoryMenu.getCarried().isEmpty() && mc.player.getInventory().getItem(1).isEmpty(), "Five eggs conserved");
            require(CookbookLogic.usesTrayOnly(view.state()), "Actual tray change selected tray-only");
            List<String> ranked = published(view); require(!ranked.equals(initial), "Changed stock has a distinct published ranking");
            observe(view, "trayOnly", report);
            require(ranked.equals(nativeRows(view)), "Native rows follow new published ready/shortage order after stock changes");
            next("native_changed_stock_order_matches_publication"); report.put("orderPassed", true); return true;
        }
        return false;
    }
    private static void observe(StationView view, String name, Map<String,Object> report) throws Exception {
        report.put(name, Map.of("published",published(view),"native",nativeRows(view),"cursorX",field(book(view),"cursorX"),"cursorY",field(book(view),"cursorY")));
    }
    private static List<String> published(StationView view) throws Exception { return ((BookSource)field(book(view),"source")).pages(view).stream().map(p -> p.key().toString()).toList(); }
    private static List<String> nativeRows(StationView view) throws Exception {
        List<String> rows = new ArrayList<>();
        for (Object entry : (List<?>)field(book(view),"entries")) { var m=entry.getClass().getDeclaredMethod("page"); m.setAccessible(true); rows.add(((BookPage)m.invoke(entry)).key().toString()); }
        return rows;
    }
    private static Object book(StationView view) throws Exception { var n=view.node(BookStyle.DEFAULT.node()).orElseThrow();var m=n.getClass().getDeclaredMethod("painter");m.setAccessible(true);Object b=m.invoke(n);require(b instanceof Book,"Original native painter");return b; }
    private static Object field(Object o,String name) throws Exception { Field f=o.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(o); }
    private static void click(double x,double y) { FocusScreen.forcedMouse=new double[]{x,y};var s=Minecraft.getInstance().screen;s.mouseMoved(x,y);s.mouseClicked(x,y,0);s.mouseReleased(x,y,0); }
    private static void next(String name) { observations.add(Map.of("name",name,"phase",phase));phase++;wait=0; }
    private static void require(boolean ok,String why) { if(!ok)throw new IllegalStateException(why); }
    private NativeOrderJourney() {}
}
