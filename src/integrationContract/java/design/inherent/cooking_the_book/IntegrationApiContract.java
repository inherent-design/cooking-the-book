package design.inherent.cooking_the_book;

import com.github.ysbbbbbb.kaleidoscopecookery.crafting.recipe.BaseRecipe;
import com.github.ysbbbbbb.kaleidoscopecookery.crafting.recipe.FlexPotRecipe;
import com.github.ysbbbbbb.kaleidoscopecookery.crafting.recipe.FlexStockpotRecipe;
import com.github.ysbbbbbb.kaleidoscopecookery.crafting.recipe.PotRecipe;
import com.github.ysbbbbbb.kaleidoscopecookery.crafting.recipe.StockpotRecipe;
import com.github.ysbbbbbb.kaleidoscopecookery.init.ModRecipes;
import com.pockyl.diegesis.api.Diegesis;
import com.pockyl.diegesis.api.client.book.BookSource;
import com.pockyl.diegesis.api.station.StationType;
import java.util.function.Supplier;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.RecipeType;

/** Compile-only checks for the public upstream seams selected by the design. */
final class IntegrationApiContract {
    static StationType.Builder heldBook(ResourceLocation id, Supplier<Item> item) {
        return Diegesis.station(id).heldItem(item);
    }

    static boolean open(ServerPlayer player, InteractionHand hand) {
        return Diegesis.openHeld(player, hand);
    }

    static int maximumRecipeInputs() {
        return BaseRecipe.RECIPES_SIZE;
    }

    static RecipeType<PotRecipe> pot() { return ModRecipes.POT_RECIPE; }
    static RecipeType<FlexPotRecipe> flexPot() { return ModRecipes.FLEX_POT_RECIPE; }
    static RecipeType<StockpotRecipe> stockpot() { return ModRecipes.STOCKPOT_RECIPE; }
    static RecipeType<FlexStockpotRecipe> flexStockpot() { return ModRecipes.FLEX_STOCKPOT_RECIPE; }
    static BookSource bookSource(BookSource source) { return source; }

    static boolean pointerHeld(com.pockyl.diegesis.api.client.StationView view) { return view.isPointerHeld(); }
    static void textFocus(boolean wanted) { com.pockyl.diegesis.api.client.DiegesisClient.textInput(wanted); }
}
