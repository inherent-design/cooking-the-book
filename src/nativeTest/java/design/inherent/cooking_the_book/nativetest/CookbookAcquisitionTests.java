package design.inherent.cooking_the_book.nativetest;

import com.github.ysbbbbbb.kaleidoscopecookery.block.kitchen.PotBlock;
import com.github.ysbbbbbb.kaleidoscopecookery.blockentity.kitchen.PotBlockEntity;
import com.github.ysbbbbbb.kaleidoscopecookery.crafting.container.SimpleInput;
import com.github.ysbbbbbb.kaleidoscopecookery.crafting.recipe.PotRecipe;
import com.mojang.authlib.GameProfile;
import design.inherent.cooking_the_book.Cookbook;
import design.inherent.cooking_the_book.RecipeCatalog;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Exercises the loaded acquisition data through vanilla crafting and Cookery's original wok. */
@GameTestHolder("cooking_the_book")
@PrefixGameTestTemplate(false)
public final class CookbookAcquisitionTests {
    private static ResourceLocation id(String path) { return ResourceLocation.fromNamespaceAndPath("cooking_the_book", path); }
    private static ItemStack cookery(String name) { return new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse("kaleidoscope_cookery:" + name))); }

    @GameTest(template = "empty") public static void shapelessAcquisition(GameTestHelper h) {
        var level = h.getLevel();
        var recipe = (ShapelessRecipe) level.getRecipeManager().byKey(id("cookbook")).orElseThrow().value();
        for (var pair : List.of(List.of(new ItemStack(Items.BOOK), new ItemStack(Items.BOWL)), List.of(new ItemStack(Items.BOWL), new ItemStack(Items.BOOK)))) {
            h.assertTrue(recipe.matches(CraftingInput.of(2, 1, pair), level), "Book and bowl match in either order");
        }
        h.assertTrue(!recipe.matches(CraftingInput.of(1, 1, List.of(new ItemStack(Items.BOOK))), level), "Book alone does not craft");
        h.assertTrue(!recipe.matches(CraftingInput.of(2, 1, List.of(new ItemStack(Items.BOOK), new ItemStack(Items.STICK))), level), "Wrong second item does not craft");
        h.assertTrue(!recipe.matches(CraftingInput.of(3, 1, List.of(new ItemStack(Items.BOOK), new ItemStack(Items.BOWL), new ItemStack(Items.STICK))), level), "Extra ingredient does not craft");
        var player = FakePlayerFactory.get(level, new GameProfile(UUID.randomUUID(), "CtbCraft"));
        player.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        player.getInventory().clearContent();
        BlockPos at = h.absolutePos(new BlockPos(1, 1, 1));
        level.setBlockAndUpdate(at, Blocks.CRAFTING_TABLE.defaultBlockState());
        var menu = new CraftingMenu(1, player.getInventory(), ContainerLevelAccess.create(level, at));
        player.containerMenu = menu;
        menu.getSlot(1).set(new ItemStack(Items.BOOK));
        menu.getSlot(5).set(new ItemStack(Items.BOWL));
        menu.slotsChanged(menu.getSlot(1).container);
        h.assertTrue(menu.getSlot(0).getItem().is(Cookbook.ITEM), "Actual vanilla crafting result is the cookbook");
        menu.clicked(0, 0, ClickType.PICKUP, player);
        h.assertTrue(menu.getCarried().is(Cookbook.ITEM) && menu.getCarried().getCount() == 1, "Taking output gives exactly one cookbook");
        h.assertTrue(menu.getSlot(1).getItem().isEmpty() && menu.getSlot(5).getItem().isEmpty(), "Taking output consumes the book and bowl exactly once");
        var advancement = level.getServer().getAdvancements().get(id("recipes/misc/cookbook"));
        h.assertTrue(advancement != null && advancement.value().rewards().recipes().contains(id("cookbook")), "Recipe-book advancement rewards the actual craft");
        player.containerMenu = player.inventoryMenu;
        h.succeed();
    }

    @GameTest(template = "empty") public static void exactWokRecipeAndMealIndex(GameTestHelper h) {
        var level = h.getLevel();
        var recipe = (PotRecipe) level.getRecipeManager().byKey(id("cookbook_from_wok")).orElseThrow().value();
        var input = NonNullList.withSize(9, ItemStack.EMPTY); input.set(4, new ItemStack(Items.BOOK));
        h.assertTrue(recipe.matches(new SimpleInput(input), level), "Exact wok recipe accepts one ordinary book in any input position");
        input.set(0, new ItemStack(Items.BOOK));
        h.assertTrue(!recipe.matches(new SimpleInput(input), level), "A second book is not an exact match");
        input.set(0, new ItemStack(Items.EGG));
        h.assertTrue(!recipe.matches(new SimpleInput(input), level), "Extra food does not match cookbook acquisition");
        h.assertTrue(recipe.time() == 200 && recipe.stirFryCount() == 3 && recipe.carrier().isEmpty(), "Normal upstream ten-second, three-stir, no-serving-vessel defaults");
        h.assertTrue(!RecipeCatalog.isCookery(recipe), "Acquisition cannot be admitted as a meal favorite");
        h.assertTrue(RecipeCatalog.read(level.getRecipeManager(), level.registryAccess()).stream().noneMatch(e -> e.id().equals(id("cookbook_from_wok"))), "Acquisition remains loaded but is omitted from meal suggestions");
        h.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 260) public static void originalOiledWokAcquisition(GameTestHelper h) {
        var level = h.getLevel();
        var player = FakePlayerFactory.get(level, new GameProfile(UUID.randomUUID(), "CtbWok"));
        player.setGameMode(net.minecraft.world.level.GameType.SURVIVAL); player.getInventory().clearContent();
        BlockPos at = h.absolutePos(new BlockPos(2, 1, 2));
        level.setBlockAndUpdate(at.below(), Blocks.CAMPFIRE.defaultBlockState());
        var block = BuiltInRegistries.BLOCK.get(ResourceLocation.parse("kaleidoscope_cookery:pot"));
        level.setBlockAndUpdate(at, block.defaultBlockState());
        var pot = (PotBlockEntity) level.getBlockEntity(at);
        var hit = new BlockHitResult(Vec3.atCenterOf(at), Direction.UP, at, false);
        ItemStack book = new ItemStack(Items.BOOK); player.setItemInHand(InteractionHand.MAIN_HAND, book);
        level.getBlockState(at).useItemOn(book, level, player, InteractionHand.MAIN_HAND, hit);
        h.assertTrue(book.getCount() == 1 && pot.isEmpty(), "Dry wok refuses the book without consuming it");
        ItemStack oil = cookery("oil"); player.setItemInHand(InteractionHand.MAIN_HAND, oil);
        level.getBlockState(at).useItemOn(oil, level, player, InteractionHand.MAIN_HAND, hit);
        h.assertTrue(oil.isEmpty() && level.getBlockState(at).getValue(PotBlock.HAS_OIL), "Original interaction consumes one oil and oils the wok");
        player.setItemInHand(InteractionHand.MAIN_HAND, book);
        level.getBlockState(at).useItemOn(book, level, player, InteractionHand.MAIN_HAND, hit);
        h.assertTrue(book.isEmpty() && pot.getInputs().stream().filter(s -> s.is(Items.BOOK)).count() == 1, "Original interaction inserts and consumes exactly one book");
        ItemStack shovel = cookery("kitchen_shovel"); player.setItemInHand(InteractionHand.MAIN_HAND, shovel);
        for (int i = 0; i < 3; i++) pot.onShovelHit(level, player, shovel);
        h.assertTrue(pot.getResult().is(Cookbook.ITEM), "Original exact recipe selected before cooking");
        h.runAfterDelay(205, () -> {
            player.setShiftKeyDown(true);
            h.assertTrue(pot.takeOutProduct(level, player, shovel), "Original cooked output can be collected with a sneaking shovel");
            int count = 0;
            for (var stack : player.getInventory().items) if (stack.is(Cookbook.ITEM)) {
                count += stack.getCount();
                h.assertTrue(ItemStack.isSameItemSameComponents(stack, new ItemStack(Cookbook.ITEM.get())), "Exact recipe adds no flex quality or custom components");
            }
            h.assertTrue(count == 1 && pot.isEmpty(), "One cookbook collected and original wok reset");
            h.succeed();
        });
    }
    private CookbookAcquisitionTests() {}
}
