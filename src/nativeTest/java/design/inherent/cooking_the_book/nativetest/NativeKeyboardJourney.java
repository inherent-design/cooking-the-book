package design.inherent.cooking_the_book.nativetest;

import com.pockyl.diegesis.api.client.DiegesisClient;
import com.pockyl.diegesis.api.client.StationView;
import com.pockyl.diegesis.impl.client.focus.FocusScreen;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.nbt.CompoundTag;
import org.lwjgl.glfw.GLFW;

/** Original-screen keyboard traversal, child return, reflow, and Escape without item edits. */
final class NativeKeyboardJourney {
    private static int phase, wait, originalScale;
    private static StationView original;
    private static CompoundTag state;
    private static final List<Map<String, Object>> observations = new ArrayList<>();

    static boolean tick(StationView view, Map<String, Object> report) throws Exception {
        var mc = Minecraft.getInstance();
        report.put("keyboardPhase", phase); report.put("observations", observations);
        if (++wait < 12) return false;
        if (phase == 0) {
            original = view; state = view.state().save(mc.level.registryAccess());
            originalScale = mc.options.guiScale().get();
            require(buttons().stream().noneMatch(Button::isFocused), "New book starts without an overlay action focused");
            press(GLFW.GLFW_KEY_TAB, GLFW.GLFW_MOD_SHIFT);
            report.put("initialReverseFocus", focused());
            require(focused().equals("Settings"), "Initial Shift+Tab must focus the final Settings action, got " + focused());
            next("initial_reverse_tab_reaches_final_action");
        } else if (phase == 1) {

            require(focused().equals("Settings"), "Original Settings action is directly reachable");
            press(GLFW.GLFW_KEY_ENTER, 0); next("native_enter_settings");
        } else if (phase == 2) {
            require(mc.screen != null && mc.screen.getClass().getName().startsWith("design.inherent.reform."), "Enter opens the actual shared settings workflow");
            mc.screen.onClose(); next("original_settings_close_returns_to_book");
        } else if (phase == 3) {
            if (!DiegesisClient.isStationScreen(mc.screen)) return false;
            require(focused().equals("Settings"), "Child return retains the original Settings action focus");
            press(GLFW.GLFW_KEY_TAB, 0);
            require(focused().equals("Filters"), "Forward Tab wraps from final to first action");
            press(GLFW.GLFW_KEY_TAB, GLFW.GLFW_MOD_SHIFT);
            require(focused().equals("Settings"), "Reverse Tab wraps back to final action");
            mc.options.guiScale().set(originalScale == 3 ? 4 : 3); mc.resizeDisplay();
            next("forward_reverse_wrap_and_actual_gui_reflow");
        } else if (phase == 4) {
            require(focused().equals("Settings"), "Actual reflow retains the action focus");
            int width = mc.getWindow().getGuiScaledWidth(), height = mc.getWindow().getGuiScaledHeight();
            var controls = buttons();
            for (var b : controls) require(b.getX() >= 0 && b.getY() >= 0 && b.getX() + b.getWidth() <= width && b.getY() + b.getHeight() <= height, "Native action remains inside the resized viewport: " + b.getMessage().getString());
            for (int i = 0; i < controls.size(); i++) for (int j = i + 1; j < controls.size(); j++) {
                var a = controls.get(i); var b = controls.get(j);
                require(a.getX() + a.getWidth() <= b.getX() || b.getX() + b.getWidth() <= a.getX() || a.getY() + a.getHeight() <= b.getY() || b.getY() + b.getHeight() <= a.getY(), "Resized native action bounds do not overlap");
            }
            report.put("resizedViewport", List.of(width, height));
            capture("keyboard-reflow.png");
            mc.options.guiScale().set(originalScale); mc.resizeDisplay();
            next("resized_action_bounds_and_focus_retained");
        } else if (phase == 5) {
            require(state.equals(view.state().save(mc.level.registryAccess())), "Traversal and settings inspection leave original book data unchanged");
            require(view.isInventoryOpen(), "Original opening preference pins the inventory drawer");
            press(GLFW.GLFW_KEY_ESCAPE, 0); next("first_native_escape_unpins_inventory_drawer");
        } else if (phase == 6) {
            require(DiegesisClient.isStationScreen(mc.screen) && !view.isInventoryOpen(), "First Escape unpins the drawer while retaining the focused book");
            require(state.equals(view.state().save(mc.level.registryAccess())), "Unpinning the drawer leaves book data unchanged");
            press(GLFW.GLFW_KEY_ESCAPE, 0); next("second_native_escape_closes_book");
        } else if (phase == 8) {
            if (view == original) return false;
            require(state.equals(view.state().save(mc.level.registryAccess())), "Escape and native reopen preserve the original book state");
            require(mc.player.getInventory().getItem(1).getCount() == 5 && mc.player.inventoryMenu.getCarried().isEmpty(), "Keyboard-only journey preserves fixture items and empty cursor");
            report.put("keyboardPassed", true); next("native_reopen_after_escape_without_item_effects"); return true;
        }
        return false;
    }

    static void closed() {
        if (phase == 7 && Minecraft.getInstance().screen == null && ++wait > 12) {
            NativeClientSmoke.requestUse(); next("native_use_after_escape");
        }
    }
    @SuppressWarnings("unchecked")
    private static List<Button> buttons() throws Exception {
        Field overlay = FocusScreen.class.getDeclaredField("overlay"); overlay.setAccessible(true);
        Object actual = overlay.get(null); require(actual != null, "Original overlay exists");
        Field buttons = actual.getClass().getDeclaredField("buttons"); buttons.setAccessible(true);
        return (List<Button>) buttons.get(actual);
    }
    private static String focused() throws Exception { return buttons().stream().filter(Button::isFocused).map(b -> b.getMessage().getString()).findFirst().orElse(""); }
    private static void press(int key, int modifiers) { Minecraft.getInstance().screen.keyPressed(key, 0, modifiers); }
    private static void capture(String name) { var mc = Minecraft.getInstance(); net.minecraft.client.Screenshot.grab(java.nio.file.Path.of(System.getProperty("cookingthebook.reportRoot")).toFile(), name, mc.getMainRenderTarget(), ignored -> {}); }
    private static void next(String name) { observations.add(Map.of("phase", phase, "name", name)); phase++; wait = 0; }
    private static void require(boolean ok, String reason) { if (!ok) throw new IllegalStateException(reason); }
    private NativeKeyboardJourney() {}
}
