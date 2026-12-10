package design.inherent.cooking_the_book.nativetest;

import com.google.gson.GsonBuilder;
import com.pockyl.diegesis.api.state.HeldStations;
import com.pockyl.diegesis.impl.server.StationManager;
import design.inherent.cooking_the_book.Cookbook;
import design.inherent.cooking_the_book.CookbookLogic;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** Test-only loopback server observer. Owns fixture preparation, never the product's transfer writer. */
@EventBusSubscriber(modid = "cooking_the_book_tests")
public final class NativeRemoteServer {
    private static final String SEEDED = "cookingthebook_network_fixture_seeded";
    private static final Map<String, Object> REPORT = new LinkedHashMap<>();
    private static final List<Map<String, Object>> EVENTS = new ArrayList<>();
    private static ServerPlayer departed;
    private static Path root;
    private static long started;
    private static int logins, logouts;

    private static boolean selected() { return Boolean.getBoolean("cookingthebook.remoteObserver"); }
    private static void prepare(MinecraftServer server) throws Exception {
        if (root != null) return;
        require(server.isDedicatedServer(), "Remote fixture must be an actual dedicated server");
        require(Path.of("").toRealPath().equals(Path.of(System.getProperty("cookingthebook.fixtureRoot")).toRealPath()), "Exact owned server directory");
        root = Path.of(System.getProperty("cookingthebook.reportRoot")); Files.createDirectories(root);
        require(!Files.exists(root.resolve("server-report.json")), "Refuse an existing remote report");
        var origin = Cookbook.class.getProtectionDomain().getCodeSource().getLocation().toURI();
        String originPath = origin.getScheme().equals("union") ? origin.getPath().replaceFirst("#\\d+!/$", "") : origin.getPath();
        var expected = System.getProperty("cookingthebook.expectedRuntimeClasses");
        if (expected != null) require(Path.of(originPath).toRealPath().equals(Path.of(expected).toRealPath()), "Exact selected expanded server product");
        REPORT.put("runtimeOrigin", origin.toString()); REPORT.put("runtimeArchive", System.getProperty("cookingthebook.expectedRuntimeJar"));
        REPORT.put("diegesisVersion", net.neoforged.fml.ModList.get().getModContainerById("diegesis").orElseThrow().getModInfo().getVersion().toString());
        started = System.nanoTime(); REPORT.put("nativePid", ProcessHandle.current().pid()); REPORT.put("dedicated", true); REPORT.put("events", EVENTS);
        write();
    }
    @SubscribeEvent public static void login(PlayerEvent.PlayerLoggedInEvent event) throws Exception {
        if (!selected() || !(event.getEntity() instanceof ServerPlayer player)) return;
        prepare(player.server);
        require(player.getGameProfile().getName().equals("CtbNet"), "Only the owned loopback test player may enter");
        boolean seeded = player.getPersistentData().getBoolean(SEEDED);
        if (!seeded) {
            player.getInventory().clearContent(); player.getInventory().selected = 0;
            player.getInventory().setItem(0, new ItemStack(Cookbook.ITEM.get()));
            ItemStack eggs = new ItemStack(Items.EGG, 5); eggs.set(DataComponents.CUSTOM_NAME, Component.literal("Network eggs"));
            player.getInventory().setItem(1, eggs);
            player.getInventory().setItem(2, new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse("kaleidoscope_cookery:cooked_rice")), 3));
            player.getInventory().setItem(3, new ItemStack(Items.BOWL, 2));
            player.getPersistentData().putBoolean(SEEDED, true);
        }
        player.getAbilities().invulnerable = true; player.onUpdateAbilities(); player.inventoryMenu.broadcastChanges();
        logins++; EVENTS.add(snapshot(player, seeded ? "reconnected_without_reseeding" : "first_login_prepared")); write();
    }
    @SubscribeEvent(priority = EventPriority.LOWEST) public static void logout(PlayerEvent.PlayerLoggedOutEvent event) throws Exception {
        if (!selected() || !(event.getEntity() instanceof ServerPlayer player)) return;
        prepare(player.server); departed = player; logouts++; EVENTS.add(snapshot(player, "logout")); write();
    }
    @SubscribeEvent public static void tick(ServerTickEvent.Post event) throws Exception {
        if (!selected()) return;
        var server = event.getServer(); prepare(server);
        if (departed != null && server.getPlayerList().getPlayer(departed.getUUID()) == null) {
            var manager = StationManager.get(server);
            require(manager.lockedSlot(departed) == -1 && manager.activeCount() == 0, "Disconnect retires the held station and slot lock");
            var row = new LinkedHashMap<>(snapshot(departed, "disconnect_retired")); row.put("activeStations", manager.activeCount()); row.put("lockedSlot", manager.lockedSlot(departed));
            EVENTS.add(row); departed = null; write();
        }
        if (Files.exists(root.resolve("stop-request")) || System.nanoTime() - started > 240_000_000_000L) {
            REPORT.put("stopRequested", true); write(); server.halt(false);
        }
    }
    @SubscribeEvent public static void stopped(ServerStoppedEvent event) throws Exception {
        if (!selected() || root == null) return;
        REPORT.put("logins", logins); REPORT.put("logouts", logouts); REPORT.put("stopped", true); write();
    }
    private static Map<String, Object> snapshot(ServerPlayer player, String phase) {
        var row = new LinkedHashMap<String, Object>(); row.put("phase", phase); row.put("uuid", player.getUUID().toString());
        int books = 0, eggs = 0; List<String> stacks = new ArrayList<>();
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i); if (stack.is(Cookbook.ITEM)) books += stack.getCount(); if (stack.is(Items.EGG)) eggs += stack.getCount();
            if (!stack.isEmpty()) stacks.add(i + ":" + stack.saveOptional(player.registryAccess()));
        }
        var book = player.getMainHandItem();
        if (book.is(Cookbook.ITEM)) {
            var state = HeldStations.state(book, Cookbook.station(), player.registryAccess()); var tray = state.getItem(Cookbook.slot(0));
            row.put("bookData", state.data().toString()); row.put("trayCount", tray.getCount()); row.put("trayStack", tray.saveOptional(player.registryAccess()).toString());
            row.put("favorites", CookbookLogic.favorites(state.data()));
            if (state.data().hasUUID("book_id")) row.put("bookId", state.data().getUUID("book_id").toString());
        }
        row.put("inventory", stacks); row.put("bookCount", books); row.put("inventoryEggs", eggs);
        row.put("cursor", player.inventoryMenu.getCarried().saveOptional(player.registryAccess()).toString()); return row;
    }
    private static void write() throws Exception { Files.writeString(root.resolve("server-report.json"), new GsonBuilder().setPrettyPrinting().create().toJson(REPORT)); }
    private static void require(boolean okay, String message) { if (!okay) throw new IllegalStateException(message); }
    private NativeRemoteServer() {}
}
