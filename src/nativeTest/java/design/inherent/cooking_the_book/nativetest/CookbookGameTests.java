package design.inherent.cooking_the_book.nativetest;

import design.inherent.cooking_the_book.*;

import com.mojang.authlib.GameProfile;
import com.pockyl.diegesis.api.Diegesis;
import com.pockyl.diegesis.api.scene.CameraRig;
import com.pockyl.diegesis.api.state.HeldStations;
import com.pockyl.diegesis.api.station.StationContext;
import com.pockyl.diegesis.impl.HeldFrame;
import com.pockyl.diegesis.impl.action.StationAction;
import com.pockyl.diegesis.impl.action.StationAction.Target;
import com.pockyl.diegesis.impl.network.Packets;
import com.pockyl.diegesis.impl.server.StationManager;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import org.joml.Vector3f;

/** Actual native manager checks with a fake connection, not a claim of real network/client input coverage. */
@GameTestHolder("cooking_the_book")
@PrefixGameTestTemplate(false)
public final class CookbookGameTests {
    private record Open(ServerPlayer player, ItemStack book, StationManager manager, BlockPos key, StationContext station) implements AutoCloseable {
        @Override public void close() { Diegesis.close(player); }
        void click(Target target) { manager.handle(player, new Packets.Action(key, new StationAction.Click(target, 0, StationAction.ClickKind.PICKUP))); }
        void action(String action, String recipe, long revision) { CompoundTag d = new CompoundTag(); d.putLong(CookbookLogic.REVISION, revision); if (recipe != null) d.putString("recipe", recipe); manager.handle(player, new Packets.Action(key, new StationAction.Custom(action, d))); }
        long revision() { return station.state().data().getLong(CookbookLogic.REVISION); }
    }

    private static Open open(GameTestHelper h) {
        var player = FakePlayerFactory.get(h.getLevel(), new GameProfile(UUID.randomUUID(), "CtbTest"));
        return open(h, player);
    }

    private static Open open(GameTestHelper h, ServerPlayer player) {
        player.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        BlockPos position = h.absolutePos(new BlockPos(2, 1, 2)); player.setPos(position.getX() + .5, position.getY(), position.getZ() + .5); player.setYRot(0);
        player.getInventory().clearContent(); player.getInventory().selected = 0; ItemStack book = new ItemStack(Cookbook.ITEM.get()); player.setItemInHand(InteractionHand.MAIN_HAND, book);
        HeldFrame frame = HeldFrame.placing(player.getId(), InteractionHand.MAIN_HAND, player.getEyePosition(), player.getYRot(), new Vector3f(CameraRig.HELD.position()), BlockPos.ZERO);
        BlockPos key = BlockPos.containing(frame.toWorld(BlockPos.ZERO, new Vector3f(CameraRig.HELD.target()))); frame = frame.rekeyed(BlockPos.ZERO, key);
        var manager = StationManager.get(h.getLevel().getServer());
        h.assertTrue(manager.openHeldWithoutChannelCheck(player, InteractionHand.MAIN_HAND, key, frame), "Native held station opens");
        return new Open(player, book, manager, key, Diegesis.activeStation(h.getLevel(), key).orElseThrow());
    }

    /** Real ServerPlayer behavior with an embedded test transport; FakePlayer deliberately overrides die(). */
    private static Open openLifecyclePlayer(GameTestHelper h) {
        var profile = new GameProfile(UUID.randomUUID(), "CtbLife");
        var player = new ServerPlayer(h.getLevel().getServer(), h.getLevel(), profile, net.minecraft.server.level.ClientInformation.createDefault());
        var connection = new net.minecraft.network.Connection(net.minecraft.network.protocol.PacketFlow.SERVERBOUND);
        // Dimension hooks inspect channel attributes; a bare Connection has no channel at all.
        new io.netty.channel.embedded.EmbeddedChannel(connection);
        new net.minecraft.server.network.ServerGamePacketListenerImpl(h.getLevel().getServer(), connection, player,
                net.minecraft.server.network.CommonListenerCookie.createInitial(profile, false));
        h.getLevel().addNewPlayer(player);
        return open(h, player);
    }

    private static void closeLifecyclePlayer(ServerPlayer player) {
        player.discard();
        ((io.netty.channel.embedded.EmbeddedChannel) player.connection.getConnection().channel()).finishAndReleaseAll();
    }

    private static CompoundTag fillLifecycleBook(GameTestHelper h, Open o) {
        ItemStack eggs = new ItemStack(Items.EGG, 5);
        eggs.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME, net.minecraft.network.chat.Component.literal("Lifecycle eggs"));
        o.player.getInventory().setItem(1, eggs); o.click(new Target.Inventory(1)); o.click(new Target.Station(Cookbook.slot(0)));
        o.action("favorite", "kaleidoscope_cookery:pot/egg_fried_rice", o.revision()); o.action("source_all", null, o.revision());
        o.manager.tick();
        h.assertTrue(Diegesis.activeStation(h.getLevel(), o.key).isPresent(), "Live original player retains the open session before lifecycle entry");
        h.assertTrue(o.station.state().getItem(Cookbook.slot(0)).getCount() == 5, "Five actual transferred tray eggs before lifecycle entry");
        return o.station.state().data();
    }

    private static void checkLifecycleContents(GameTestHelper h, ItemStack book, CompoundTag before) {
        var state = HeldStations.state(book, Cookbook.station(), h.getLevel().registryAccess());
        h.assertTrue(state.data().equals(before), "Lifecycle preserves exact book UUID, favorite, explicit source, and revision");
        var eggs = state.getItem(Cookbook.slot(0));
        h.assertTrue(eggs.is(Items.EGG) && eggs.getCount() == 5 && eggs.getHoverName().getString().equals("Lifecycle eggs"), "Lifecycle preserves all five tray eggs and their components");
    }

    @GameTest(template = "empty") public static void deathDropsOneBookWithContents(GameTestHelper h) {
        Open o = openLifecyclePlayer(h);
        var keepInventory = h.getLevel().getGameRules().getRule(net.minecraft.world.level.GameRules.RULE_KEEPINVENTORY);
        boolean previous = keepInventory.get();
        List<net.minecraft.world.entity.item.ItemEntity> drops = List.of();
        try (o) {
            keepInventory.set(false, h.getLevel().getServer());
            CompoundTag before = fillLifecycleBook(h, o);
            o.player.hurt(o.player.damageSources().genericKill(), Float.MAX_VALUE);
            h.assertTrue(!o.player.isAlive(), "Original ServerPlayer hurt/death path ran; not FakePlayer.die no-op");
            o.manager.tick();
            h.assertTrue(Diegesis.activeStation(h.getLevel(), o.key).isEmpty() && o.manager.lockedSlot(o.player) == -1, "Death retires original held session and slot lock");
            UUID id = before.getUUID("book_id");
            drops = h.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, o.player.getBoundingBox().inflate(8), item -> {
                if (!item.getItem().is(Cookbook.ITEM)) return false;
                var data = HeldStations.state(item.getItem(), Cookbook.station(), h.getLevel().registryAccess()).data();
                return data.hasUUID("book_id") && data.getUUID("book_id").equals(id);
            });
            h.assertTrue(drops.size() == 1 && drops.getFirst().getItem().getCount() == 1, "Exactly one original cookbook drops");
            checkLifecycleContents(h, drops.getFirst().getItem(), before);
            h.assertTrue(o.player.getInventory().isEmpty() && o.player.inventoryMenu.getCarried().isEmpty(), "Death leaves no second inventory/cursor copy");
        } finally {
            drops.forEach(net.minecraft.world.entity.Entity::discard); closeLifecyclePlayer(o.player);
            keepInventory.set(previous, h.getLevel().getServer());
        }
        h.succeed();
    }

    @GameTest(template = "empty") public static void dimensionTravelRetiresAndKeepsContents(GameTestHelper h) {
        Open o = openLifecyclePlayer(h);
        try (o) {
            CompoundTag before = fillLifecycleBook(h, o);
            var destination = h.getLevel().getServer().getLevel(net.minecraft.world.level.Level.NETHER);
            h.assertTrue(destination != null && destination != h.getLevel(), "Owned test server supplies a distinct dimension");
            var moved = o.player.changeDimension(new net.minecraft.world.level.portal.DimensionTransition(destination,
                    new net.minecraft.world.phys.Vec3(0.5, 100, 0.5), net.minecraft.world.phys.Vec3.ZERO, 0, 0,
                    net.minecraft.world.level.portal.DimensionTransition.DO_NOTHING));
            h.assertTrue(moved == o.player && o.player.serverLevel() == destination, "Original dimension transition moves the same server player");
            o.manager.tick();
            h.assertTrue(Diegesis.activeStation(h.getLevel(), o.key).isEmpty() && o.manager.lockedSlot(o.player) == -1, "Dimension travel retires old session and slot lock");
            h.assertTrue(o.player.getItemInHand(InteractionHand.MAIN_HAND) == o.book && o.player.inventoryMenu.getCarried().isEmpty(), "Travel retains original held stack without a cursor copy");
            checkLifecycleContents(h, o.book, before);
        } finally { closeLifecyclePlayer(o.player); }
        h.succeed();
    }

    @GameTest(template = "empty") public static void transferCloseReopen(GameTestHelper h) {
        try (Open o = open(h)) {
            ItemStack eggs = new ItemStack(Items.EGG, 5); eggs.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME, net.minecraft.network.chat.Component.literal("Counted eggs"));
            o.player.getInventory().setItem(1, eggs);
            o.click(new Target.Inventory(1)); o.click(new Target.Station(Cookbook.slot(0)));
            h.assertTrue(o.station.state().getItem(Cookbook.slot(0)).getCount() == 5, "Native transfer puts all five eggs in tray");
            h.assertTrue(o.player.getInventory().getItem(1).isEmpty() && o.player.inventoryMenu.getCarried().isEmpty(), "No duplicate inventory/cursor eggs");
            h.assertTrue(o.station.state().data().getString("source").equals("auto") && CookbookLogic.usesTrayOnly(o.station.state()), "Auto uses the populated tray without replacing its selected mode");
            o.action("source_all", null, o.revision());
            h.assertTrue(o.station.state().data().getString("source").equals("all"), "Explicit source changes through native dispatch");
            Diegesis.close(o.player);
            var saved = HeldStations.state(o.book, Cookbook.station(), h.getLevel().registryAccess());
            h.assertTrue(saved.getItem(Cookbook.slot(0)).getCount() == 5 && saved.data().getString("source").equals("all"), "Close persists tray and explicit source on actual stack");
            var encoded = o.book.save(h.getLevel().registryAccess());
            var decoded = ItemStack.parse(h.getLevel().registryAccess(), encoded).orElseThrow();
            var restored = HeldStations.state(decoded, Cookbook.station(), h.getLevel().registryAccess());
            h.assertTrue(restored.getItem(Cookbook.slot(0)).getCount() == 5 && restored.data().hasUUID("book_id"), "Native item codec retains contents and book identity");
            h.assertTrue(restored.getItem(Cookbook.slot(0)).getHoverName().getString().equals("Counted eggs"), "Native contents retain their data components");
            o.player.setItemInHand(InteractionHand.MAIN_HAND, decoded);
            var frame = HeldFrame.placing(o.player.getId(), InteractionHand.MAIN_HAND, o.player.getEyePosition(), o.player.getYRot(), new Vector3f(CameraRig.HELD.position()), BlockPos.ZERO).rekeyed(BlockPos.ZERO, o.key);
            h.assertTrue(o.manager.openHeldWithoutChannelCheck(o.player, InteractionHand.MAIN_HAND, o.key, frame), "Serialized book reopens through native held manager");
            var reopened = Diegesis.activeStation(h.getLevel(), o.key).orElseThrow();
            h.assertTrue(reopened != o.station && reopened.heldStack() == decoded && reopened.state().getItem(Cookbook.slot(0)).getCount() == 5 && reopened.state().data().getString("source").equals("all"), "New native session reads the same serialized tray and source");
        }
        h.succeed();
    }

    @GameTest(template = "empty") public static void autoSourceRespectsManualChoices(GameTestHelper h) {
        try (Open o = open(h)) {
            h.assertTrue(CookbookLogic.sourceMode(o.station.state().data()).equals("auto") && !CookbookLogic.usesTrayOnly(o.station.state()), "A new empty book defaults to Auto with inventory");
            o.player.getInventory().setItem(1, new ItemStack(Items.EGG, 5));
            o.click(new Target.Inventory(1)); o.click(new Target.Station(Cookbook.slot(0)));
            h.assertTrue(CookbookLogic.sourceMode(o.station.state().data()).equals("auto") && CookbookLogic.usesTrayOnly(o.station.state()), "Adding items makes Auto tray-only");
            o.click(new Target.Station(Cookbook.slot(0))); o.click(new Target.Inventory(1));
            h.assertTrue(CookbookLogic.sourceMode(o.station.state().data()).equals("auto") && !CookbookLogic.usesTrayOnly(o.station.state()), "Removing the last tray stack returns Auto to inventory");
            o.click(new Target.Inventory(1)); o.click(new Target.Station(Cookbook.slot(0)));
            h.assertTrue(CookbookLogic.usesTrayOnly(o.station.state()), "Refilling an Auto tray selects tray-only again");
            o.action("source_all", null, o.revision());
            o.click(new Target.Station(Cookbook.slot(0))); o.click(new Target.Inventory(1));
            o.click(new Target.Inventory(1)); o.click(new Target.Station(Cookbook.slot(0)));
            h.assertTrue(CookbookLogic.sourceMode(o.station.state().data()).equals("all") && !CookbookLogic.usesTrayOnly(o.station.state()), "Manual inventory survives tray removal and addition");
            o.action("source_tray", null, o.revision()); o.action("return_all", null, o.revision());
            h.assertTrue(CookbookLogic.sourceMode(o.station.state().data()).equals("tray") && CookbookLogic.usesTrayOnly(o.station.state()), "Clearing does not replace manual Tray only");
            o.action("source_auto", null, o.revision());
            h.assertTrue(!CookbookLogic.usesTrayOnly(o.station.state()), "Selecting Auto on an empty tray includes inventory again");
            o.click(new Target.Inventory(1)); o.click(new Target.Station(Cookbook.slot(0)));
            h.assertTrue(CookbookLogic.usesTrayOnly(o.station.state()), "Auto becomes tray-only again after an addition");
            o.action("return_all", null, o.revision());
            h.assertTrue(CookbookLogic.sourceMode(o.station.state().data()).equals("auto") && !CookbookLogic.usesTrayOnly(o.station.state()), "Clearing a previously populated Auto tray returns to inventory");
            h.assertTrue(o.player.getInventory().getItem(1).getCount() == 5 && o.player.inventoryMenu.getCarried().isEmpty(), "All source changes conserve the five eggs");
        }
        h.succeed();
    }

    @GameTest(template = "empty") public static void favoritesPersistAndRejectReplay(GameTestHelper h) {
        try (Open o = open(h)) {
            String id = "kaleidoscope_cookery:pot/egg_fried_rice"; long revision = o.revision();
            o.action("favorite", id, revision); o.action("favorite", id, revision);
            h.assertTrue(CookbookLogic.favorites(o.station.state().data()).equals(List.of(id)), "Replayed favorite command does not undo the first action");
            o.action("favorite", "cooking_the_book:missing", o.revision());
            h.assertTrue(CookbookLogic.favorites(o.station.state().data()).equals(List.of(id)) && o.station.state().data().getString("result").equals("missing_recipe"), "Unknown recipe refuses without replacing favorites");
            Diegesis.close(o.player);
            h.assertTrue(CookbookLogic.favorites(HeldStations.state(o.book, Cookbook.station(), h.getLevel().registryAccess()).data()).equals(List.of(id)), "Favorites persist through actual held-state writer");
        }
        h.succeed();
    }

    @GameTest(template = "empty") public static void booksCannotNestAndHeldSlotIsLocked(GameTestHelper h) {
        try (Open o = open(h)) {
            o.click(new Target.Inventory(0));
            h.assertTrue(o.player.inventoryMenu.getCarried().isEmpty() && o.player.getItemInHand(InteractionHand.MAIN_HAND) == o.book, "Native held slot cannot be picked up while open");
            o.player.getInventory().setItem(1, new ItemStack(Cookbook.ITEM.get())); o.click(new Target.Inventory(1)); o.click(new Target.Station(Cookbook.slot(0)));
            h.assertTrue(o.station.state().getItem(Cookbook.slot(0)).isEmpty() && o.player.inventoryMenu.getCarried().is(Cookbook.ITEM), "Another cookbook cannot be nested in the tray");
            Diegesis.close(o.player);
            int books = 0; for (int i = 0; i < o.player.getInventory().getContainerSize(); i++) if (o.player.getInventory().getItem(i).is(Cookbook.ITEM)) books += o.player.getInventory().getItem(i).getCount();
            h.assertTrue(books == 2 && o.player.inventoryMenu.getCarried().isEmpty(), "Close returns cursor book without duplication");
        }
        h.succeed();
    }

    @GameTest(template = "empty") public static void favoriteCapacityAndReferenceBounds(GameTestHelper h) {
        try (Open o = open(h)) {
            var full = new net.minecraft.nbt.ListTag();
            for (int i = 0; i < 512; i++) full.add(net.minecraft.nbt.StringTag.valueOf("cooking_the_book:former_recipe_" + i));
            var data = o.station.state().data(); data.put(CookbookLogic.FAVORITES, full); o.station.state().setData(data);
            String loaded = RecipeCatalog.read(h.getLevel().getRecipeManager(), h.getLevel().registryAccess()).getFirst().id().toString();
            long initialRevision = o.revision(); o.action("favorite", loaded, initialRevision);
            h.assertTrue(CookbookLogic.favorites(o.station.state().data()).size() == 512
                    && !CookbookLogic.favorites(o.station.state().data()).contains(loaded)
                    && o.station.state().data().getString("result").equals("favorites_full"), "At capacity, actual command refuses the extra favorite without evicting an existing entry");
            o.action("favorite", "cooking_the_book:former_recipe_0", o.revision());
            h.assertTrue(CookbookLogic.favorites(o.station.state().data()).size() == 511, "An unavailable favorite can be removed to free capacity");
            o.action("favorite", loaded, o.revision());
            var accepted = CookbookLogic.favorites(o.station.state().data());
            h.assertTrue(accepted.size() == 512 && accepted.contains(loaded) && !accepted.contains("cooking_the_book:former_recipe_0"), "Freed capacity admits exactly one original loaded Cookery reference");
            o.action("favorite", loaded, initialRevision);
            h.assertTrue(CookbookLogic.favorites(o.station.state().data()).equals(accepted) && o.station.state().data().getString("result").equals("stale")
                    && o.station.state().data().getString("message").isEmpty(), "Replayed old revision silently refuses without toggling the accepted favorite");
            o.action("favorite", "cooking_the_book:" + "a".repeat(257), o.revision());
            h.assertTrue(CookbookLogic.favorites(o.station.state().data()).equals(accepted) && o.station.state().data().getString("result").equals("invalid_recipe"), "Oversized reference is refused without altering retained favorites");
        }
        h.succeed();
    }

    @GameTest(template = "empty") public static void replacementAndLogoutKeepOldContents(GameTestHelper h) {
        try (Open o = open(h)) {
            o.player.getInventory().setItem(1, new ItemStack(Items.EGG, 3)); o.click(new Target.Inventory(1)); o.click(new Target.Station(Cookbook.slot(0)));
            o.player.getInventory().setItem(2, o.book); ItemStack replacement = new ItemStack(Cookbook.ITEM.get()); o.player.setItemInHand(InteractionHand.MAIN_HAND, replacement);
            o.manager.tick();
            h.assertTrue(Diegesis.activeStation(h.getLevel(), o.key).isEmpty(), "Replacing held stack retires the native station");
            h.assertTrue(HeldStations.state(o.book, Cookbook.station(), h.getLevel().registryAccess()).getItem(Cookbook.slot(0)).getCount() == 3 && !HeldStations.hasState(replacement), "Original contents stay on original book, not replacement");
        }
        try (Open o = open(h)) {
            o.player.getInventory().setItem(1, new ItemStack(Items.EGG, 2)); o.click(new Target.Inventory(1)); o.click(new Target.Station(Cookbook.slot(0)));
            o.manager.onLogout(o.player);
            h.assertTrue(Diegesis.activeStation(h.getLevel(), o.key).isEmpty() && HeldStations.state(o.book, Cookbook.station(), h.getLevel().registryAccess()).getItem(Cookbook.slot(0)).getCount() == 2, "Native logout retires and preserves the held tray");
        }
        h.succeed();
    }

    @GameTest(template = "empty") public static void staleAndCapacityRefuse(GameTestHelper h) {
        try (Open o = open(h)) {
            o.player.getInventory().setItem(1, new ItemStack(Items.EGG, 3)); o.click(new Target.Inventory(1)); o.click(new Target.Station(Cookbook.slot(0)));
            long before = o.revision(); o.action("source_all", null, before); o.action("return_all", null, before);
            h.assertTrue(o.station.state().getItem(Cookbook.slot(0)).getCount() == 3 && o.station.state().data().getString("result").equals("stale")
                    && o.station.state().data().getString("message").isEmpty(), "Stale return silently refuses without an item effect");
            for (int i = 1; i < 36; i++) o.player.getInventory().setItem(i, new ItemStack(Items.COBBLESTONE, 64));
            o.action("return_all", null, o.revision());
            h.assertTrue(o.station.state().getItem(Cookbook.slot(0)).getCount() == 3 && o.station.state().data().getString("result").equals("inventory_full"), "Capacity refusal retains all tray contents");
            o.player.getInventory().setItem(1, ItemStack.EMPTY); o.action("return_all", null, o.revision());
            h.assertTrue(o.station.state().getItem(Cookbook.slot(0)).isEmpty() && o.player.getInventory().getItem(1).getCount() == 3 && o.player.getItemInHand(InteractionHand.MAIN_HAND) == o.book, "Return succeeds once without replacing held book");
        }
        h.succeed();
    }

    @GameTest(template = "empty") public static void loadedNormalAndFlexRecipes(GameTestHelper h) {
        var entries = RecipeCatalog.read(h.getLevel().getRecipeManager(), h.getLevel().registryAccess());
        h.assertTrue(!entries.isEmpty(), "Actual loaded Cookery recipes indexed");
        var normal = entries.stream().filter(e -> e.id().toString().equals("kaleidoscope_cookery:pot/egg_fried_rice")).findFirst().orElseThrow();
        var flex = entries.stream().filter(e -> e.id().toString().equals("kaleidoscope_cookery:flex_pot/egg_fried_rice")).findFirst().orElseThrow();
        var rice = net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.parse("kaleidoscope_cookery:cooked_rice"));
        List<ItemStack> stock = List.of(new ItemStack(Items.EGG), new ItemStack(rice), new ItemStack(Items.BOWL));
        h.assertTrue(RecipeCatalog.match(normal, stock).missingTypes() == 1 && RecipeCatalog.match(flex, stock).stockReady(), "Normal needs second egg; actual flex recipe does not");
        var nativeInputs = net.minecraft.core.NonNullList.withSize(9, ItemStack.EMPTY); nativeInputs.set(0, stock.get(0)); nativeInputs.set(1, stock.get(1));
        var input = new com.github.ysbbbbbb.kaleidoscopecookery.crafting.container.SimpleInput(nativeInputs);
        var recipes = h.getLevel().getRecipeManager();
        var actualNormal = (com.github.ysbbbbbb.kaleidoscopecookery.crafting.recipe.PotRecipe) recipes.byKey(normal.id()).orElseThrow().value();
        var actualFlex = (com.github.ysbbbbbb.kaleidoscopecookery.crafting.recipe.FlexPotRecipe) recipes.byKey(flex.id()).orElseThrow().value();
        h.assertTrue(!actualNormal.matches(input, h.getLevel()) && actualFlex.matches(input, h.getLevel()), "Discovery agrees with original Cookery normal/flex matchers on this control");
        h.assertTrue(RecipeCatalog.suggestions(entries, List.of(), 3).stream().noneMatch(m -> m.matchedUnits() > 0), "Empty stock never creates unrelated near matches");
        h.succeed();
    }

    @GameTest(template = "empty") public static void vesselCannotSpendIngredientUnitAgain(GameTestHelper h) {
        var bowl = net.minecraft.world.item.crafting.Ingredient.of(Items.BOWL);
        var entry = new RecipeCatalog.Entry(net.minecraft.resources.ResourceLocation.parse("cooking_the_book:vessel_control"), "Wok", false, List.of(bowl), bowl, null, new ItemStack(Items.EGG), new int[]{0});
        h.assertTrue(!RecipeCatalog.match(entry, List.of(new ItemStack(Items.BOWL))).stockReady(), "One bowl cannot be ingredient and serving vessel");
        h.assertTrue(RecipeCatalog.match(entry, List.of(new ItemStack(Items.BOWL, 2))).stockReady(), "Two bowls satisfy the distinct roles");
        var flex = new RecipeCatalog.Entry(net.minecraft.resources.ResourceLocation.parse("cooking_the_book:flex_control"), "Wok", true, List.of(bowl, bowl), net.minecraft.world.item.crafting.Ingredient.EMPTY, null, new ItemStack(Items.EGG), new int[]{0,0});
        var match = RecipeCatalog.match(flex, List.of(new ItemStack(Items.BOWL, 8)));
        h.assertTrue(match.missingTypes() == 1 && match.matchedUnits() == 1, "Flex deduplicates item identity, not recipe requirements");
        h.succeed();
    }

    @GameTest(template = "empty") public static void loadedStockpotNormalFlexAndNearMatches(GameTestHelper h) {
        var level = h.getLevel(); var manager = level.getRecipeManager();
        var entries = RecipeCatalog.read(manager, level.registryAccess());
        var normal = entries.stream().filter(e -> e.id().toString().equals("kaleidoscope_cookery:stockpot/beef_meatball_soup")).findFirst().orElseThrow();
        var flex = entries.stream().filter(e -> e.id().toString().equals("kaleidoscope_cookery:flex_stockpot/beef_meatball_soup")).findFirst().orElseThrow();
        var actualNormal = (com.github.ysbbbbbb.kaleidoscopecookery.crafting.recipe.StockpotRecipe) manager.byKey(normal.id()).orElseThrow().value();
        var actualFlex = (com.github.ysbbbbbb.kaleidoscopecookery.crafting.recipe.FlexStockpotRecipe) manager.byKey(flex.id()).orElseThrow().value();
        h.assertTrue(normal.ingredients().size() == 5 && flex.ingredients().size() == 2, "Loaded normal stockpot repeats two meatballs and three tagged lettuces; flex has two distinct requirements");
        var meatball = normal.ingredients().getFirst().getItems()[0].copyWithCount(1);
        var lettuce = normal.ingredients().get(2).getItems()[0].copyWithCount(1);
        h.assertTrue(normal.ingredients().get(2).test(lettuce) && flex.ingredients().get(1).test(lettuce), "Both original tag predicates accept the loaded lettuce sample");
        h.assertTrue(!normal.vessel().isEmpty() && !flex.vessel().isEmpty(), "Loaded soup pair declares serving vessels separately");
        var vessel = normal.vessel().getItems()[0].copyWithCount(1);
        var sparse = List.of(meatball, lettuce, vessel);
        var normalSparse = RecipeCatalog.match(normal, sparse);
        h.assertTrue(normalSparse.missingTypes() == 2 && normalSparse.matchedUnits() == 2
                && java.util.Arrays.stream(normalSparse.missingByPosition()).sum() == 3,
                "One meatball and one lettuce leave two short types and three missing units");
        h.assertTrue(RecipeCatalog.match(flex, sparse).stockReady(), "Same stock and separate vessel satisfy flex discovery");
        var one = RecipeCatalog.suggestions(List.of(normal, flex), sparse, 1);
        var two = RecipeCatalog.suggestions(List.of(normal, flex), sparse, 2);
        h.assertTrue(one.size() == 1 && one.getFirst().recipe().id().equals(flex.id()), "Missing-one filter excludes the two-short normal variant");
        h.assertTrue(two.size() == 2 && two.getFirst().recipe().id().equals(flex.id()) && two.getLast().recipe().id().equals(normal.id()), "Missing-two filter includes the normal variant after the stock-ready flex variant");
        var sparseInput = net.minecraft.core.NonNullList.withSize(9, ItemStack.EMPTY);
        sparseInput.set(0, meatball.copy()); sparseInput.set(1, lettuce.copy());
        var input = new com.github.ysbbbbbb.kaleidoscopecookery.crafting.container.StockpotInput(sparseInput, actualNormal.soupBase());
        h.assertTrue(!actualNormal.matches(input, level) && actualFlex.matches(input, level), "Discovery shortage agrees with the original normal/flex stockpot matchers");
        var fullStock = List.of(meatball.copyWithCount(2), lettuce.copyWithCount(3), vessel);
        h.assertTrue(RecipeCatalog.match(normal, fullStock).stockReady(), "Two meatballs, three tagged lettuces and a separate vessel satisfy normal stock discovery");
        var fullInputs = net.minecraft.core.NonNullList.withSize(9, ItemStack.EMPTY);
        fullInputs.set(0, meatball.copy()); fullInputs.set(1, meatball.copy());
        for (int i = 2; i < 5; i++) fullInputs.set(i, lettuce.copy());
        var correct = new com.github.ysbbbbbb.kaleidoscopecookery.crafting.container.StockpotInput(fullInputs, actualNormal.soupBase());
        h.assertTrue(actualNormal.matches(correct, level) && actualFlex.matches(correct, level), "Original native matchers accept the full ingredient stock with their declared base");
        h.assertTrue(normal.soupBase().equals(actualNormal.soupBase()) && flex.soupBase().equals(actualFlex.soupBase()), "Discovery retains each original soup-base identity");
        var wrongBase = net.minecraft.resources.ResourceLocation.parse(actualNormal.soupBase().toString().equals("minecraft:water") ? "minecraft:lava" : "minecraft:water");
        var wrong = new com.github.ysbbbbbb.kaleidoscopecookery.crafting.container.StockpotInput(fullInputs, wrongBase);
        h.assertTrue(!actualNormal.matches(wrong, level) && !actualFlex.matches(wrong, level), "Native cooking still refuses the wrong soup base even when discovery stock is ready");
        h.assertTrue(!RecipeCatalog.match(normal, List.of(meatball.copyWithCount(2), lettuce.copyWithCount(3))).stockReady(), "Ingredient readiness does not replace the separate serving vessel");
        h.assertTrue(RecipeCatalog.suggestions(List.of(normal, flex), List.of(vessel), 3).isEmpty(), "A vessel alone does not create unrelated soup suggestions");
        h.succeed();
    }

    /** Observational timing on real loaded predicates; this is not a universal performance threshold. */
    @GameTest(template = "empty") public static void loadedCatalogCostObservation(GameTestHelper h) {
        long start = System.nanoTime();
        var entries = RecipeCatalog.read(h.getLevel().getRecipeManager(), h.getLevel().registryAccess());
        double indexMillis = (System.nanoTime() - start) / 1_000_000.0;
        var recipe = entries.stream().max(java.util.Comparator.comparingLong(e -> java.util.Arrays.stream(e.groups()).distinct().count())).orElseThrow();
        var kinds = new java.util.ArrayList<ItemStack>();
        for (var ingredient : recipe.ingredients()) {
            var alternatives = ingredient.getItems();
            if (alternatives.length > 0) kinds.add(alternatives[0].copy());
        }
        if (!recipe.vessel().isEmpty() && recipe.vessel().getItems().length > 0) kinds.add(recipe.vessel().getItems()[0].copy());
        h.assertTrue(!kinds.isEmpty(), "Loaded maximum-kind recipe supplies real sample items");
        // Thirty-five ordinary slots plus offhand; the held cookbook occupies the other storage slot.
        var stock = new java.util.ArrayList<ItemStack>();
        for (int i = 0; i < 36; i++) {
            var item = kinds.get(i % kinds.size()); stock.add(item.copyWithCount(item.getMaxStackSize()));
        }
        var samples = new java.util.ArrayList<java.util.Map<String,Object>>();
        for (int limit = 0; limit <= 3; limit++) {
            start = System.nanoTime(); var suggestions = RecipeCatalog.suggestions(entries, stock, limit);
            samples.add(java.util.Map.of("missingLimit", limit, "elapsedMillis", (System.nanoTime() - start) / 1_000_000.0, "suggestions", suggestions.size()));
        }
        var observation = java.util.Map.of("indexedRecipes", entries.size(), "indexMillis", indexMillis,
                "sampleRecipe", recipe.id().toString(), "sampleKinds", kinds.size(), "stockSlots", stock.size(),
                "samples", samples, "scope", "One headless loaded-catalog sample; no client-cache/frame-rate or universal budget claim");
        com.mojang.logging.LogUtils.getLogger().info("Cooking: The Book catalog cost: {}", new com.google.gson.Gson().toJson(observation));
        h.succeed();
    }
}
