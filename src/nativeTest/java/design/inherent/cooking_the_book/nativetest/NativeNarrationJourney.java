package design.inherent.cooking_the_book.nativetest;

import com.pockyl.diegesis.api.client.StationView;
import com.pockyl.diegesis.impl.client.focus.FocusScreen;
import design.inherent.diegesisbook.BookBinding;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.NarratorStatus;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;

/** Native option changes and original root keyboard traversal; not an audible-speech certification. */
final class NativeNarrationJourney {
    private static int phase, wait;
    private static NarratorStatus original;
    private static CompoundTag state;
    private static List<ItemStack> inventory;
    private static List<String> utilities;
    private static final List<Object> observations = new ArrayList<>();
    static boolean tick(StationView view, Map<String,Object> report) throws Exception {
        var mc = Minecraft.getInstance(); report.put("narrationPhase", phase); report.put("observations", observations);
        if (++wait < 12) return false;
        var field = FocusScreen.class.getDeclaredField("overlay"); field.setAccessible(true);
        BookBinding binding = (BookBinding)field.get(null);
        boolean backend = mc.getNarrator().isActive(); report.put("speechBackendActive", backend);
        try {
            if (phase == 0) {
                original = mc.options.narrator().get(); state = view.state().save(mc.level.registryAccess());
                inventory = new ArrayList<>(); for (int i = 0; i < mc.player.getInventory().getContainerSize(); i++) inventory.add(mc.player.getInventory().getItem(i).copy());
                utilities = utilities(binding); mode(NarratorStatus.OFF); next("actual_narrator_off");
            } else if (phase == 1) {
                report.put("offHasRead", hasRead(binding)); capture("narrator-off.png");
                require(!hasRead(binding), "Narrator OFF hides Read"); mode(NarratorStatus.CHAT); next("off_hidden_then_chat_only");
            } else if (phase == 2) {
                require(!hasRead(binding), "Chat-only mode hides a UI speech action"); mode(NarratorStatus.SYSTEM); next("chat_hidden_then_system");
            } else if (phase == 3) {
                require(hasRead(binding) == backend, "System mode offers Read exactly when the native speech backend is active");
                if (backend) {
                    mc.screen.keyPressed(GLFW.GLFW_KEY_TAB, 0, GLFW.GLFW_MOD_SHIFT);
                    require(binding.keyboardFocus().equals("read"), "Original Shift-Tab reaches the Read action and requests its native focus narration");
                }
                capture("narrator-system.png"); mode(NarratorStatus.ALL); next("system_visibility_and_existing_keyboard_route");
            } else if (phase == 4) {
                require(hasRead(binding) == backend, "All mode keeps the same UI-speech admission");
                require(utilities(binding).equals(utilities), "Other page controls do not move or change identity");
                mode(NarratorStatus.OFF); next("all_visibility_then_disable_in_same_book");
            } else if (phase == 5) {
                require(!hasRead(binding) && !binding.keyboardFocus().equals("read"), "Disabling narration removes the action and its stale keyboard focus");
                binding.activate("read");
                require(state.equals(view.state().save(mc.level.registryAccess())), "Visibility/traversal preserve exact book state");
                for (int i = 0; i < inventory.size(); i++) require(ItemStack.matches(inventory.get(i), mc.player.getInventory().getItem(i)), "Inventory unchanged " + i);
                require(mc.screen instanceof FocusScreen && mc.player.inventoryMenu.getCarried().isEmpty(), "Same book screen and empty cursor");
                mode(original); report.put("narrationVisibilityPassed", true);
                report.put("spokenAudioVerified", false); return true;
            }
        } catch (Throwable failure) { if (original != null) mode(original); throw failure; }
        return false;
    }
    private static boolean hasRead(BookBinding binding) { return binding.actions().stream().anyMatch(a -> a.id().equals("read")); }
    private static List<String> utilities(BookBinding binding) { return binding.actions().stream().filter(a -> !a.id().equals("read")).map(a -> a.id() + ":" + a.x() + ":" + a.y() + ":" + a.width() + ":" + a.height()).toList(); }
    private static void mode(NarratorStatus mode) { Minecraft.getInstance().options.narrator().set(mode); }
    private static void capture(String name) { var mc=Minecraft.getInstance();net.minecraft.client.Screenshot.grab(Path.of(System.getProperty("cookingthebook.reportRoot")).toFile(),name,mc.getMainRenderTarget(),ignored -> {}); }
    private static void next(String name) { observations.add(Map.of("phase",phase,"name",name)); phase++;wait=0; }
    private static void require(boolean value, String message) { if (!value) throw new IllegalStateException(message); }
}
