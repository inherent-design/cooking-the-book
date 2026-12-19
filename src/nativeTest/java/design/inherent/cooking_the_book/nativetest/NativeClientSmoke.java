package design.inherent.cooking_the_book.nativetest;

import com.google.gson.GsonBuilder;
import com.pockyl.diegesis.api.client.DiegesisClient;
import design.inherent.cooking_the_book.Cookbook;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.network.protocol.game.ClientboundSetCarriedItemPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/** Bounded test-only real-client smoke in the already owned GameTest world. No personal world or external server. */
@EventBusSubscriber(modid = "cooking_the_book_tests", value = Dist.CLIENT)
public final class NativeClientSmoke {
    private static final long STARTED = System.nanoTime();
    private static final Map<String, Object> REPORT = new LinkedHashMap<>();
    private static boolean prepared, usePressed, stopping, screenshot, journeyComplete;
    private static int ticks, focusedAt = -1, completedAt = -1;
    private static Path root;
    private static volatile String legacySeedState, legacySeedFailure;

    @SubscribeEvent public static void tick(ClientTickEvent.Post event) {
        if (!Boolean.getBoolean("cookingthebook.nativeObserver") || stopping) return;
        var mc = Minecraft.getInstance(); ticks++;
        try {
            if (root == null) {
                Path expected = Path.of(System.getProperty("cookingthebook.fixtureRoot")).toRealPath();
                if (!mc.gameDirectory.toPath().toRealPath().equals(expected)) throw new IllegalStateException("Native fixture is not in its exact owned root");
                Path candidate = Path.of(System.getProperty("cookingthebook.reportRoot"));
                if (Files.exists(candidate.resolve("report.json"))) throw new IllegalStateException("Refuse to overwrite a retained native report; select a fresh cookingTheBookNativeReport directory");
                Files.createDirectories(candidate); root = candidate;
                REPORT.put("runtimeOrigin", Cookbook.class.getProtectionDomain().getCodeSource().getLocation().toString());
                String runtime = System.getProperty("cookingthebook.expectedRuntimeClasses");
                REPORT.put("runtimeArchive", System.getProperty("cookingthebook.expectedRuntimeJar"));
                REPORT.put("diegesisVersion", net.neoforged.fml.ModList.get().getModContainerById("diegesis").orElseThrow().getModInfo().getVersion().toString());
                REPORT.put("nativePid", ProcessHandle.current().pid());
                var origin = Cookbook.class.getProtectionDomain().getCodeSource().getLocation().toURI();
                String originPath = origin.getScheme().equals("union") ? origin.getPath().replaceFirst("#\\d+!/$", "") : origin.getPath();
                if (runtime != null && !Path.of(originPath).toRealPath().equals(Path.of(runtime).toRealPath())) throw new IllegalStateException("Expected exact expanded product root");
                REPORT.put("nativePid", ProcessHandle.current().pid()); REPORT.put("fixtureRoot", expected.toString()); REPORT.put("phase", "waiting_for_owned_world"); write();
            }
            if (Files.exists(root.resolve("stop-request"))) throw new IllegalStateException("Desktop/resource admission was withdrawn");
            if ((System.nanoTime() - STARTED) / 1_000_000_000L > 100) throw new IllegalStateException("Native smoke deadline reached; current screen=" + (mc.screen == null ? "none" : mc.screen.getClass().getName()));
            var server = mc.getSingleplayerServer();
            boolean remote = Boolean.getBoolean("cookingthebook.remoteObserver");
            if ((!remote && server == null) || mc.player == null || mc.level == null) return;
            if (remote && !prepared) {
                if (!mc.player.getMainHandItem().is(Cookbook.ITEM)) return;
                if (server != null || mc.getCurrentServer() == null || !mc.getCurrentServer().ip.startsWith("127.0.0.1:")) throw new IllegalStateException("Remote fixture requires the explicit loopback dedicated server");
                prepared = true; REPORT.put("dedicatedRemote", true); REPORT.put("endpoint", mc.getCurrentServer().ip); write();
            }
            String scenario=System.getProperty("cookingthebook.nativeScenario","book");
            if (scenario.equals("legacySeed")) {
                if (!prepared) {
                    prepared = true; var id = mc.player.getUUID();
                    server.execute(() -> {
                        try {
                        var player = server.getPlayerList().getPlayer(id);
                        player.getInventory().selected = 0;
                        if (!player.getMainHandItem().is(Cookbook.ITEM)) throw new IllegalStateException("Legacy seed requires the already saved old book");
                        var state = com.pockyl.diegesis.api.state.HeldStations.state(player.getMainHandItem(), Cookbook.station(), server.registryAccess());
                        state.setItem(Cookbook.slot(0), new ItemStack(Items.EGG,5));
                        var data = state.data(); var favorites = new net.minecraft.nbt.ListTag();
                        favorites.add(net.minecraft.nbt.StringTag.valueOf("kaleidoscope_cookery:flex_pot/egg_fried_rice"));
                        data.putString("source", "auto"); data.put("favorites", favorites); state.setData(data);
                        com.pockyl.diegesis.api.state.HeldStations.save(player.getMainHandItem(),state,server.registryAccess());
                        player.getInventory().setItem(1, ItemStack.EMPTY); player.inventoryMenu.broadcastChanges();
                        legacySeedState = state.data().toString();
                        } catch (Throwable error) { legacySeedFailure = error.toString(); }
                    });
                    return;
                }
                if (legacySeedFailure != null) throw new IllegalStateException(legacySeedFailure);
                if (ticks < 100 || legacySeedState == null) return;
                REPORT.put("legacySeedState",legacySeedState);
                REPORT.put("legacySeedPassed",true); REPORT.put("passed",true); REPORT.put("phase","complete");
                REPORT.put("scope","Actual selected old product JAR and upstream held-state setter seed only, no book UI/cooking claim");write();stopping=true;mc.stop();return;
            }

            if(!prepared && (scenario.equals("settingsReader") || scenario.equals("adoptionReader") || scenario.equals("settingsUxReader"))) {if(!mc.player.getMainHandItem().is(Cookbook.ITEM))return;prepared=true;}
            if (!prepared && Boolean.getBoolean("cookingthebook.nativeReader")) {
                if (!mc.player.getMainHandItem().is(Cookbook.ITEM)) return;
                prepared = true;
                var saved = com.pockyl.diegesis.api.state.HeldStations.state(mc.player.getMainHandItem(), Cookbook.station(), mc.level.registryAccess());
                if (saved.getItem(Cookbook.slot(0)).getCount() != 5 || !saved.getItem(Cookbook.slot(0)).is(Items.EGG)) throw new IllegalStateException("Fresh JVM did not load the five saved tray eggs");
                REPORT.put("freshSavedBookState", saved.data().toString()); REPORT.put("freshSavedTray", saved.getItem(Cookbook.slot(0)).toString()); write();
            }
            if (!prepared) {
                prepared = true; var id = mc.player.getUUID();
                server.execute(() -> {
                    var player = server.getPlayerList().getPlayer(id); if (player == null) return;
                    player.getInventory().clearContent(); player.getInventory().selected = 0;
                    player.getInventory().setItem(0, new ItemStack(Cookbook.ITEM.get()));
                    player.getInventory().setItem(1, new ItemStack(Items.EGG, 5));
                    var rice = net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.parse("kaleidoscope_cookery:cooked_rice"));
                    player.getInventory().setItem(2, new ItemStack(rice, 3)); player.getInventory().setItem(3, new ItemStack(Items.BOWL, 2));
                    if (scenario.startsWith("unavailable")) {
                        var state=com.pockyl.diegesis.api.state.HeldStations.state(player.getMainHandItem(),Cookbook.station(),server.registryAccess());
                        state.setItem(Cookbook.slot(0),new ItemStack(Items.EGG,5));
                        com.pockyl.diegesis.api.state.HeldStations.save(player.getMainHandItem(),state,server.registryAccess());
                        player.getInventory().setItem(1,ItemStack.EMPTY);
                    }
                    if (scenario.equals("menus")) {
                        var state = com.pockyl.diegesis.api.state.HeldStations.state(player.getMainHandItem(), Cookbook.station(), server.registryAccess());
                        var data = state.data(); var favorites = new net.minecraft.nbt.ListTag();
                        favorites.add(net.minecraft.nbt.StringTag.valueOf("kaleidoscope_cookery:stockpot/beef_meatball_soup"));
                        data.put("favorites", favorites); state.setData(data);
                        com.pockyl.diegesis.api.state.HeldStations.save(player.getMainHandItem(), state, server.registryAccess());
                    }
                    player.getAbilities().invulnerable = true; player.onUpdateAbilities();
                    player.connection.send(new ClientboundSetCarriedItemPacket(0)); player.inventoryMenu.broadcastChanges();
                });
                REPORT.put("phase", "inventory_requested"); write(); return;
            }
            if (usePressed) { mc.options.keyUse.setDown(false); usePressed = false; }
            var station = DiegesisClient.focusedStation();
            if (focusedAt < 0 && station.isEmpty() && mc.screen == null && mc.player.getMainHandItem().is(Cookbook.ITEM)) {
                if (!REPORT.containsKey("nativeUseRequested")) {
                    KeyMapping.click(mc.options.keyUse.getKey()); mc.options.keyUse.setDown(true); usePressed = true;
                    REPORT.put("nativeUseRequested", true); REPORT.put("phase", "native_use_requested"); write();
                }
                return;
            }
            if (station.isEmpty()) { if (focusedAt >= 0) { if(scenario.startsWith("query"))NativeQueryJourney.closed();else if(scenario.startsWith("adoption")||scenario.startsWith("settingsUx"))NativeAdoptionJourney.closed();else if(scenario.equals("inlineSearch"))NativeInlineSearchJourney.closed();else if(scenario.equals("batches"))NativeBatchJourney.closed();else if(scenario.equals("extension"))NativeExtensionJourney.closed();else if(scenario.equals("retention"))NativeRetentionJourney.closed();else if(scenario.equals("search"))NativeSearchJourney.closed();else if((scenario.equals("toolbar")||scenario.equals("menus")))NativeToolbarJourney.closed();else if(scenario.startsWith("nutrition"))NativeNutritionJourney.closed();else if(scenario.equals("keyboard"))NativeKeyboardJourney.closed();else if(scenario.startsWith("settings"))NativeSettingsJourney.closed(REPORT);else if(scenario.startsWith("memory"))NativeMemoryJourney.closed();else NativeCookbookJourney.closed(REPORT); write(); } return; }
            if (!station.get().type().id().equals(Cookbook.ID)) return;
            if (focusedAt < 0) {
                focusedAt = ticks; REPORT.put("phase", "book_focused"); REPORT.put("nativeScreen", mc.screen == null ? "none" : mc.screen.getClass().getName());
                REPORT.put("stationData", station.get().state().data().toString()); REPORT.put("guiWidth", mc.getWindow().getGuiScaledWidth()); REPORT.put("guiHeight", mc.getWindow().getGuiScaledHeight()); write();
            }
            if (ticks - focusedAt > 100 && !journeyComplete) { journeyComplete = scenario.startsWith("query") ? NativeQueryJourney.tick(station.get(),REPORT) : scenario.equals("narration") ? NativeNarrationJourney.tick(station.get(),REPORT) : scenario.equals("paperHitTest") ? NativePaperHitJourney.tick(station.get(),REPORT) : scenario.equals("paperFilters") ? NativePaperFiltersJourney.tick(station.get(),REPORT) : (scenario.startsWith("adoption")||scenario.startsWith("settingsUx")) ? NativeAdoptionJourney.tick(station.get(),REPORT,scenario.equals("adoptionReader")||scenario.equals("settingsUxReader")) : scenario.equals("inlineSearch") ? NativeInlineSearchJourney.tick(station.get(),REPORT) : scenario.equals("batches") ? NativeBatchJourney.tick(station.get(),REPORT) : scenario.equals("extension") ? NativeExtensionJourney.tick(station.get(),REPORT) : scenario.equals("layout") ? NativeBookLayoutJourney.tick(station.get(),REPORT) : scenario.startsWith("nutrition") ? NativeNutritionJourney.tick(station.get(),REPORT,scenario.equals("nutritionReader")) : scenario.equals("retention") ? NativeRetentionJourney.tick(station.get(), REPORT) : scenario.equals("search") ? NativeSearchJourney.tick(station.get(), REPORT) : scenario.equals("cache") ? NativeCacheJourney.tick(station.get(), REPORT) : scenario.equals("toolbar") ? NativeToolbarJourney.tick(station.get(),REPORT) : scenario.equals("menus") ? NativeMenusJourney.tick(station.get(),REPORT) : scenario.equals("keyboard") ? NativeKeyboardJourney.tick(station.get(),REPORT) : scenario.startsWith("unavailable") ? NativeUnavailableJourney.tick(station.get(),REPORT) : scenario.equals("reload") ? NativeReloadJourney.tick(station.get(),REPORT) : scenario.equals("order") ? NativeOrderJourney.tick(station.get(),REPORT) : scenario.startsWith("memory") ? NativeMemoryJourney.tick(station.get(),REPORT) : scenario.startsWith("settings") ? NativeSettingsJourney.tick(station.get(),REPORT,scenario.equals("settingsReader")) : Boolean.getBoolean("cookingthebook.nativeReader") ? NativeCookbookJourney.readerTick(station.get(), REPORT) : NativeCookbookJourney.tick(station.get(), REPORT); if (journeyComplete) completedAt = ticks; write(); }
            if (journeyComplete && ticks - completedAt > 20 && !screenshot) {
                screenshot = true; REPORT.put("phase", "capturing_book"); write();
                Screenshot.grab(root.toFile(), "book.png", mc.getMainRenderTarget(), ignored -> {});
            }
            if (screenshot && Files.isRegularFile(root.resolve("screenshots/book.png"))) {
                REPORT.put("passed", true); REPORT.put("scope", scenario.equals("queryArtReference") ? "Actual native open and closed-cover renderer captures through public Book.toggle; no art replacement or full journey claim" : scenario.equals("queryFraming") ? "Actual 1080p/1440p requestedGUI5 (effective scale recorded) book/tray/paper framing and projected checkbox checks at FOV70/90; no complete query/persistence claim" : scenario.equals("queryPointer") ? "Read-only native pointer/mode diagnostic on controlled output; not complete query acceptance" : scenario.equals("query") ? "Native page-plane query controls, actual initialized food/potion/stew facts, controlled client-output effect rendering/tooltip/focus; no consumption, server recipe insertion, OS input, audio or full-pack acceptance" : scenario.equals("paperHitTest") ? "Actual visible Filters source-button surfaces through root mouse input at two GUI scales; one original revision per accepted click; no physical/fullpack claim" : scenario.equals("narration") ? "Actual native narrator modes/Read visibility/unchanged utility geometry/manual root keyboard discovery/book-item conservation; no spoken-audio or complete accessibility certification" : scenario.equals("paperFilters") ? "Actual Diegesis page-plane paper: original screen/source echo/projected pointer and keyboard/GUI scale/dismiss/retired callbacks/item and file conservation; no physical-device/full-pack claim" : scenario.startsWith("settingsUx") ? "Actual direct single-document settings, original six controls/owner/history/Save/timing, Icon row serialized as ICONS, reflow and fresh saved read; no physical-input/full-pack claim" : scenario.startsWith("adoption") ? "Actual0.7 schema/preferences/FormSpec/managedFilters/nativeinput/save/reopen assertions as recorded; callbacks are not physical input or full-pack acceptance" : scenario.equals("inlineSearch") ? "Attached original-book inline query: root pointer/character/key input, dirty blur, re-edit, no-match, clear, exact original ranking, native corner availability, passive hover suppression, and close/reopen inventory preservation; no OS-device or full-pack claim" : scenario.equals("batches") ? "Original native grouped recipe card, actual member selection, concrete favorite and same-book close/reopen memory; no cooking or full-pack acceptance" : scenario.equals("extension") ? "Actual adapted original book: projected page controls, conditional favorite, filter modal, narrator action, settings return, measured row/paging, close/reopen and inventory preservation. No full-pack or audio certification" : scenario.equals("layout") ? "Actual held-book display and loaded-recipe recording-canvas checks: right detail readiness banner absent; nutrition, ingredient shortages and vessel rows retained; book data unchanged. No book-action placement or full-pack acceptance" : scenario.startsWith("nutrition") ? "Actual numeric-default/optional-row settings, draft-save-application and close/reopen; fresh reader consumes preceding saved file. Recording canvas checks separate from inspected screenshots; no full-pack/audio claim" : scenario.equals("retention") ? "Eight actual same-book reopens, bounded publication/native memory cardinality, unchanged items and observational weak-reference collection; not universal heap/GC guarantees" : scenario.equals("search") ? "Original native search pointer, character editing, no-match, clear, keyboard paging and close/reopen with unchanged items/book; no full accessibility or audio certification" : scenario.equals("cache") ? "Original loaded client cache refresh/publication identity and observed cost; no frame-rate or full-pack benchmark" : scenario.equals("toolbar") ? "Actual justified filter choices, pointer/keyboard focus tooltips, loaded dish nutrition/detail projection, config-only tilt save/close/reopen and unchanged tray/book state; no OS-device, audio or full-pack claim" : scenario.equals("menus") ? "Actual compact-menu defaults, source/limit changes, Escape and outside dismissal, keyboard focus/settings return/reflow; original drawer base/vessel item submissions and native screenshot, no audio certification" : scenario.equals("keyboard") ? "Actual initial reverse Tab, Enter settings/return, forward/reverse wrap, resized focus/bounds, Escape/native reopen without item changes; no full keyboard or audio certification" : scenario.equals("unavailableOutcome") ? "Focused actual keyboard Return all/Settings entry with malformed preferences; feedback image reviewed separately; full Retry case remains RED and was not run here" : scenario.startsWith("unavailable") ? "Unavailable owner/native keyboard return/settings/persistent failedRetry/controlled file repair and nativeRetry; no shared Save or full failure-accessibility claim" : scenario.equals("reload") ? "Actual original server reload, synchronized unavailable favorite, native removal, original recipe/pack restoration; no whole reload/network claim" : scenario.equals("order") ? "Actual native recipe row order versus published ranking across original tray transfer; no broader book acceptance" : scenario.startsWith("memory") ? "Actual native recipe selection and close/reopen memory checks as listed; no broader book claim" : scenario.equals("settingsReader") ? "Fresh JVM reads the actual saved preferences and observes missing-limit/drawer opening; no save action in this reader" : scenario.equals("settingsWriter") ? "Actual original client preferences via native controls, invalid/unsaved/save/file/application/reopen checks as listed in observations; no broader configuration claim" : Boolean.getBoolean("cookingthebook.nativeReader") ? "Fresh JVM reading the same saved book UUID, five tray eggs/source/favorite, then actual root return-all and original screenshot; no whole lifecycle/release claim" : "Actual QuickPlay/use-key, native root-screen inventory pickup/tray drop, source switch, favorite, settings return, close/reopen, return-all, then five tray eggs for normal disk save and original screenshot; no whole lifecycle/release claim"); REPORT.put("phase", "complete"); write(); stopping = true; mc.stop();
            }
        } catch (Throwable failure) {
            if (root != null) Screenshot.grab(root.toFile(), "failure.png", mc.getMainRenderTarget(), ignored -> {});
            REPORT.put("passed", false); REPORT.put("phase", "failed"); REPORT.put("failure", failure.toString());
            try { if (root != null) { var text = new java.io.StringWriter(); failure.printStackTrace(new java.io.PrintWriter(text)); Files.writeString(root.resolve("failure.txt"), text.toString()); write(); } } catch (Exception ignored) {}
            stopping = true; mc.options.keyUse.setDown(false); mc.stop();
        }
    }
    static void requestUse() { var mc = Minecraft.getInstance(); KeyMapping.click(mc.options.keyUse.getKey()); mc.options.keyUse.setDown(true); usePressed = true; }
    private static void write() throws java.io.IOException { Files.writeString(root.resolve("report.json"), new GsonBuilder().setPrettyPrinting().create().toJson(REPORT)); }
}
