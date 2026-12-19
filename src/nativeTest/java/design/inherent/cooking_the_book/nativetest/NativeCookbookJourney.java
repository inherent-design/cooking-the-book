package design.inherent.cooking_the_book.nativetest;

import design.inherent.cooking_the_book.client.CookbookPreferences;

import com.pockyl.diegesis.api.client.StationView;
import com.pockyl.diegesis.impl.client.focus.FocusScreen;
import design.inherent.cooking_the_book.Cookbook;
import design.inherent.cooking_the_book.CookbookLogic;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.item.Items;
import org.lwjgl.glfw.GLFW;

/** Excluded exact-beta observer. Coordinates come from native layout; input enters the actual root screen. */
final class NativeCookbookJourney {
    private static int phase, wait;
    private static double[] tray;
    private static String favorite;
    private static boolean checkedAuto;
    private static StationView original;
    private static final List<Map<String, Object>> observations = new ArrayList<>();

    static boolean tick(StationView view, Map<String, Object> report) throws Exception {
        var mc = Minecraft.getInstance();
        if (++wait < 7) return false;
        report.put("journeyPhase", phase); report.put("observations", observations);
        if (phase == 0) {
            require(mc.screen instanceof FocusScreen, "Original native FocusScreen");
            original = view;
            require(mc.player.getInventory().getItem(1).is(Items.EGG) && mc.player.getInventory().getItem(1).getCount() == 5, "Five starting eggs");
            require(CookbookLogic.sourceMode(view.state().data()).equals("auto") && !CookbookLogic.usesTrayOnly(view.state()), "First-open empty Auto uses inventory");
            var small = net.minecraft.network.chat.Component.literal("Braised Beef with Potatoes").withStyle(style -> style.withFont(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("cooking_the_book", "book_small")));
            int regularWidth = mc.font.width("Braised Beef with Potatoes"), smallWidth = mc.font.width(small);
            report.put("listFontWidths", List.of(regularWidth, smallWidth)); require(smallWidth < regularWidth, "Actual loaded book font uses less horizontal space");
            var bookNode = view.node(com.pockyl.diegesis.api.client.book.BookStyle.DEFAULT.node()).orElseThrow();
            report.put("bookRotation", bookNode.definition().transform().rotation().toString());
            require(bookNode.definition().transform().rotation().x() == -CookbookPreferences.current().orElseThrow().tilt(), "Reviewed scene pitches the book toward the camera");
            var bookScale = bookNode.definition().transform().scale();
            require(bookScale.x() == 1.25f && bookScale.y() == 1.25f && bookScale.z() == 1.25f, "Entire book node scales uniformly to125%; no font-only change");
            report.put("bookScale", List.of(bookScale.x(), bookScale.y(), bookScale.z()));
            var points = new ArrayList<List<Float>>();
            for (int i = 0; i < Cookbook.SLOTS; i++) {
                var point = com.pockyl.diegesis.impl.client.focus.Projector.toScreen(view.node("tray_" + i).orElseThrow().worldPosition());
                require(point != null && point.x > 4 && point.x < mc.getWindow().getGuiScaledWidth() - 4 && point.y > 60 && point.y < mc.getWindow().getGuiScaledHeight() - 4, "Adjusted tray slot is inside the usable scene: " + i);
                for (float dx : new float[]{-1.1f, 1.1f}) for (float dy : new float[]{-.5f, 1}) for (float dz : new float[]{-1.1f, 1.1f}) {
                    var scene = view.node("tray_" + i).orElseThrow().toScene(dx, dy, dz);
                    var corner = com.pockyl.diegesis.impl.client.focus.Projector.toScreen(view.toWorld(scene.x, scene.y, scene.z));
                    require(corner != null && corner.x > 12 && corner.x < mc.getWindow().getGuiScaledWidth() - 12 && corner.y > 60 && corner.y < mc.getWindow().getGuiScaledHeight() - 24, "Full tray slot bounds keep a viewport margin: " + i);
                }
                points.add(List.of(point.x, point.y));
            }
            for (int i = 1; i < points.size(); i++) require(points.get(i - 1).getFirst() < points.get(i).getFirst(), "Persistent tray indices project left to right: " + i + " before " + (i + 1));
            report.put("trayProjection", points);
            for (int i = 0; i < Cookbook.SLOTS; i++) {
                var trayScale = view.node("tray_" + i).orElseThrow().definition().transform().scale();
                require(trayScale.x() == 1 && trayScale.y() == 1 && trayScale.z() == 1, "Tray node retains its original scale: " + i);
            }
            net.minecraft.client.Screenshot.grab(java.nio.file.Path.of(System.getProperty("cookingthebook.reportRoot")).toFile(), "scene-before-transfer.png", mc.getMainRenderTarget(), ignored -> {});
            var p = FocusScreen.slotCenter(1); require(p != null, "Native inventory slot visible");
            click(mc.screen, p[0], p[1]); next("native_inventory_pickup_requested");
        } else if (phase == 1) {
            if (mc.player.inventoryMenu.getCarried().getCount() != 5) return false;
            require(mc.player.inventoryMenu.getCarried().is(Items.EGG), "Actual carried eggs");
            var node = view.node("tray_0").orElseThrow();
            var point = com.pockyl.diegesis.impl.client.focus.Projector.toScreen(node.worldPosition());
            observations.add(Map.of("name","native_projection_diagnostic","world",node.worldPosition().toString(),"projected",String.valueOf(point),"camera",com.pockyl.diegesis.impl.client.focus.Projector.camera().toString()));
            require(point != null && point.x > 4 && point.x < mc.getWindow().getGuiScaledWidth()-4 && point.y > 60 && point.y < mc.getWindow().getGuiScaledHeight()-4, "Native projected tray is inside the usable scene");
            tray = new double[]{point.x,point.y};
            FocusScreen.forcedMouse = tray; next("five_eggs_carried");
        } else if (phase == 2) {
            mc.screen.mouseMoved(tray[0], tray[1]);
            report.put("hoveredAtTrayDrop", java.util.stream.IntStream.range(0, Cookbook.SLOTS).filter(i -> view.node("tray_" + i).orElseThrow().isHovered()).boxed().toList());
            require(view.node("tray_0").orElseThrow().isHovered(), "Actual native hit is the first tray slot"); click(mc.screen, tray[0], tray[1]); next("native_tray_drop_requested");
        } else if (phase == 3) {
            if (view.state().getItem(Cookbook.slot(0)).getCount() != 5) return false;
            require(mc.player.inventoryMenu.getCarried().isEmpty() && mc.player.getInventory().getItem(1).isEmpty(), "Five eggs conserved after native transfer");
            if (!checkedAuto) {
                require(CookbookLogic.sourceMode(view.state().data()).equals("auto") && CookbookLogic.usesTrayOnly(view.state()), "Auto uses tray after actual drop without changing selected mode");
                checkedAuto = true;
            }
            String mode = CookbookLogic.sourceMode(view.state().data());
            if (!mode.equals("all")) { button("Tray + inventory"); wait = 0; return false; }
            dismissMenu();
            next("five_eggs_in_tray_auto_then_explicit_inventory");
        } else if (phase == 4) {
            if (!view.state().data().getString(CookbookLogic.SOURCE).equals("all")) return false;
            button("Favorite recipe"); next("explicit_inventory_source_restored");
        } else if (phase == 5) {
            var favorites = CookbookLogic.favorites(view.state().data()); if (favorites.isEmpty()) return false;
            require(favorites.size() == 1, "One favorite created"); favorite = favorites.getFirst();
            button("Settings"); next("favorite_saved_on_original_book");
        } else if (phase == 6) {
            if (mc.screen instanceof FocusScreen) return false;
            require(mc.screen != null && mc.screen.getClass().getName().startsWith("design.inherent.reform."), "Actual re:form settings screen");
            require(view == original && view.isFocused(), "Opening settings retains the original held station");
            observations.add(Map.of("name", "settings_screen", "class", mc.screen.getClass().getName(), "title", mc.screen.getTitle().getString()));
            net.minecraft.client.Screenshot.grab(java.nio.file.Path.of(System.getProperty("cookingthebook.reportRoot")).toFile(), "settings.png", mc.getMainRenderTarget(), ignored -> {});
            mc.screen.onClose(); next("actual_settings_return_requested");
        } else if (phase == 7) {
            if (!(mc.screen instanceof FocusScreen)) return false;
            require(view == original && view.state().getItem(Cookbook.slot(0)).getCount() == 5, "Settings return retains tray and session");
            require(CookbookLogic.favorites(view.state().data()).equals(List.of(favorite)), "Favorite retained across settings child");
            net.minecraft.client.Screenshot.grab(java.nio.file.Path.of(System.getProperty("cookingthebook.reportRoot")).toFile(), "tray.png", mc.getMainRenderTarget(), ignored -> {});
            mc.screen.onClose(); next("settings_round_trip_same_session_and_close_requested");
        } else if (phase == 9) {
            var node = view.node(com.pockyl.diegesis.api.client.book.BookStyle.DEFAULT.node()).orElseThrow();
            var painter = node.getClass().getDeclaredMethod("painter"); painter.setAccessible(true);
            var extension = (design.inherent.diegesisbook.BookExtension)design.inherent.diegesisbook.NativeBookAccess.get(painter.invoke(node), "cookingTheBook$extension");
            report.put("reopenedInteractive", extension.interactive());
            if (!extension.interactive()) return false;
            require(view != original && view.isFocused(), "Reopened original book has a fresh native session");
            if (view.state().getItem(Cookbook.slot(0)).getCount() != 5) return false;
            require(view.state().data().getString(CookbookLogic.SOURCE).equals("all"), "Explicit source persists through actual native close/reopen");
            require(CookbookLogic.favorites(view.state().data()).equals(List.of(favorite)), "Favorite survives actual native close/reopen");
            require(mc.player.getInventory().getItem(1).isEmpty() && mc.player.inventoryMenu.getCarried().isEmpty(), "Native reopening did not duplicate eggs");
            button("Return all to inventory"); next("actual_book_close_reopen_preserves_five_eggs_and_favorite");
        } else if (phase == 10) {
            if (!view.state().getItem(Cookbook.slot(0)).isEmpty()) return false;
            require(mc.player.getInventory().getItem(1).is(Items.EGG) && mc.player.getInventory().getItem(1).getCount() == 5, "Return-all restores five eggs once");
            require(mc.player.inventoryMenu.getCarried().isEmpty(), "No leftover cursor stack");
            require(view.state().data().getString("result").equals("returned"), "Persistent return result");
            require(CookbookLogic.favorites(view.state().data()).equals(List.of(favorite)), "Return-all preserves favorite");
            next("native_return_all_conservation");
            require(CookbookLogic.sourceMode(view.state().data()).equals("all"), "Clearing preserves the manual inventory choice");
            button("Auto"); dismissMenu();
            report.put("favorite", favorite);
            var at = FocusScreen.slotCenter(1); click(mc.screen, at[0], at[1]);
        } else if (phase == 11) {
            if (mc.player.inventoryMenu.getCarried().getCount() != 5) return false;
            require(CookbookLogic.sourceMode(view.state().data()).equals("auto") && !CookbookLogic.usesTrayOnly(view.state()), "Explicit Auto on empty tray uses inventory");
            var at = com.pockyl.diegesis.impl.client.focus.Projector.toScreen(view.node("tray_0").orElseThrow().worldPosition());
            require(at != null, "Native tray projection for saved-book control"); tray = new double[]{at.x,at.y}; FocusScreen.forcedMouse=tray; next("native_five_eggs_picked_again_for_disk_save");
        } else if (phase == 12) {
            require(view.node("tray_0").orElseThrow().isHovered(), "Original tray hit before disk-save placement");
            click(mc.screen,tray[0],tray[1]);next("native_disk_save_tray_drop_requested");
        } else if (phase == 13) {
            if (view.state().getItem(Cookbook.slot(0)).getCount() != 5) return false;
            require(mc.player.getInventory().getItem(1).isEmpty() && mc.player.inventoryMenu.getCarried().isEmpty(), "Five eggs conserved before actual world save");
            require(CookbookLogic.favorites(view.state().data()).equals(List.of(favorite)), "Favorite retained before actual world save");
            require(CookbookLogic.sourceMode(view.state().data()).equals("auto") && CookbookLogic.usesTrayOnly(view.state()), "Auto switches back to tray after native addition");
            report.put("savedBookId",view.state().data().getUUID("book_id").toString()); report.put("journeyPassed", true);next("five_tray_eggs_and_favorite_ready_for_normal_world_save"); return true;
        }
        if (wait > 300) throw new IllegalStateException("Journey phase " + phase + " timed out; " + view.state().data());
        return false;
    }

    static boolean readerTick(StationView view, Map<String,Object> report) throws Exception {
        var mc=Minecraft.getInstance();if(++wait<10)return false;
        if(phase==0) {
            require(view.state().getItem(Cookbook.slot(0)).is(Items.EGG) && view.state().getItem(Cookbook.slot(0)).getCount()==5,"Fresh JVM station restores five actual saved eggs");
            require(mc.player.getInventory().getItem(1).isEmpty() && mc.player.inventoryMenu.getCarried().isEmpty(),"Fresh JVM does not duplicate stock");
            require(CookbookLogic.sourceMode(view.state().data()).equals("auto") && CookbookLogic.usesTrayOnly(view.state()),"Fresh JVM retains Auto and resolves the saved populated tray");
            var f=CookbookLogic.favorites(view.state().data());require(f.equals(List.of("kaleidoscope_cookery:flex_pot/egg_fried_rice")),"Fresh JVM retains exact saved favorite");
            report.put("savedBookId",view.state().data().getUUID("book_id").toString());report.put("favorite",f.getFirst());
            button("Return all to inventory");next("fresh_jvm_saved_tray_source_favorite_qualified");
        }else if(phase==1) {
            if(!view.state().getItem(Cookbook.slot(0)).isEmpty())return false;
            require(mc.player.getInventory().getItem(1).is(Items.EGG) && mc.player.getInventory().getItem(1).getCount()==5 && mc.player.inventoryMenu.getCarried().isEmpty(),"Fresh JVM actual root return conserves all five eggs");
            require(CookbookLogic.sourceMode(view.state().data()).equals("auto") && !CookbookLogic.usesTrayOnly(view.state()),"Cleared Auto tray returns to tray plus inventory");
            next("fresh_jvm_native_return_all_conserves_five_eggs");report.put("observations",observations);report.put("freshReaderPassed",true);return true;
        }
        report.put("observations",observations);report.put("journeyPhase",phase);return false;
    }
    private static void next(String name) { observations.add(Map.of("name", name, "phase", phase)); phase++; wait = 0; }
    private static void require(boolean condition, String message) { if (!condition) throw new IllegalStateException(message); }
    private static void click(Screen screen, double x, double y) {
        FocusScreen.forcedMouse = new double[]{x,y}; screen.mouseMoved(x,y); screen.mouseClicked(x,y,0); screen.mouseReleased(x,y,0);
    }
    static void button(String label) throws Exception {
        for (int attempt = 0; attempt < 2; attempt++) {
            if (clickButton(label)) return;
            require(List.of("Auto", "Tray only", "Tray + inventory").contains(label), "Actual direct toolbar control: " + label);
            String menu = "Filters";
            require(clickButton(menu), "Actual menu trigger: " + menu);
        }
        throw new IllegalStateException("No actual control " + label);
    }
    static void dismissMenu() throws Exception {
        Field f = FocusScreen.class.getDeclaredField("overlay"); f.setAccessible(true); Object overlay = f.get(null);
        if (overlay instanceof design.inherent.diegesisbook.BookBinding binding && binding.paper().isPresent())
            Minecraft.getInstance().screen.keyPressed(GLFW.GLFW_KEY_ESCAPE, 0, 0);
    }
    private static boolean clickButton(String label) throws Exception {
        Field f = FocusScreen.class.getDeclaredField("overlay"); f.setAccessible(true); Object overlay = f.get(null);
        require(overlay != null && overlay.getClass().getName().equals("design.inherent.cooking_the_book.client.CookbookControls"), "Own actual overlay");
        if (overlay instanceof design.inherent.diegesisbook.BookBinding binding &&
                (boolean)design.inherent.diegesisbook.NativeBookAccess.get(overlay,"extended")) {
            for (var action : binding.actions()) if (action.label().getString().equals(label) || action.label().getString().equals(label + " (selected)")) {
                require(action.enabled(), "Enabled actual page action " + label);
                var view=com.pockyl.diegesis.api.client.DiegesisClient.focusedStation().orElseThrow();
                var node=view.node(com.pockyl.diegesis.api.client.book.BookStyle.DEFAULT.node()).orElseThrow();
                var painter=node.getClass().getDeclaredMethod("painter");painter.setAccessible(true);
                NativeExtensionJourney.move(view,painter.invoke(node),action.x(),action.y());
                var at=FocusScreen.forcedMouse;click(Minecraft.getInstance().screen,at[0],at[1]);return true;
            }
            return false;
        }
        Field b = overlay.getClass().getDeclaredField("buttons"); b.setAccessible(true);
        for (Object value : (List<?>)b.get(overlay)) {
            Button button = (Button)value;
            if (button.getMessage().getString().equals(label) || button.getMessage().getString().equals(label + " (selected)")) {
                require(button.active && button.visible, "Enabled actual " + label);
                click(Minecraft.getInstance().screen, button.getX()+button.getWidth()/2.0, button.getY()+button.getHeight()/2.0); return true;
            }
        }
        return false;
    }
    static void closed(Map<String,Object> report) {
        if (phase == 8 && Minecraft.getInstance().screen == null && ++wait > 12) {
            NativeClientSmoke.requestUse(); next("native_close_acknowledged_and_reopen_use_requested");
            report.put("journeyPhase", phase); report.put("observations", observations);
        }
    }
    private NativeCookbookJourney() {}
}
