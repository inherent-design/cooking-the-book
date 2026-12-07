package design.inherent.cooking_the_book.nativetest;

import com.github.ysbbbbbb.kaleidoscopecookery.crafting.recipe.PotRecipe;
import com.pockyl.diegesis.api.client.StationView;
import design.inherent.cooking_the_book.RecipeCatalog;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;

/** Independent recipe-manager controls; never replaces the live level's recipes or calls a cooker. */
final class NativeBatchFamilyChecks {
    static void check(StationView view, Map<String,Object> report) throws Exception {
        List<Map<String,Object>> checks = new ArrayList<>();
        check(view, checks, "equivalent_one_and_two", 2, pot(1,1,200,3,Ingredient.EMPTY,false), pot(2,2,200,3,Ingredient.EMPTY,false));
        check(view, checks, "no_one_unit_anchor", 0, pot(2,2,200,3,Ingredient.EMPTY,false), pot(3,3,200,3,Ingredient.EMPTY,false));
        check(view, checks, "ambiguous_duplicate_size", 0, pot(1,1,200,3,Ingredient.EMPTY,false), pot(1,1,200,3,Ingredient.EMPTY,false), pot(2,2,200,3,Ingredient.EMPTY,false));
        check(view, checks, "different_time", 0, pot(1,1,200,3,Ingredient.EMPTY,false), pot(2,2,201,3,Ingredient.EMPTY,false));
        check(view, checks, "different_stir_count", 0, pot(1,1,200,3,Ingredient.EMPTY,false), pot(2,2,200,4,Ingredient.EMPTY,false));
        check(view, checks, "different_vessel", 0, pot(1,1,200,3,Ingredient.EMPTY,false), pot(2,2,200,3,Ingredient.of(Items.BOWL),false));
        check(view, checks, "nonproportional_output", 0, pot(1,1,200,3,Ingredient.EMPTY,false), pot(2,3,200,3,Ingredient.EMPTY,false));
        check(view, checks, "different_output_components", 0, pot(1,1,200,3,Ingredient.EMPTY,false), pot(2,2,200,3,Ingredient.EMPTY,true));
        var mixed = new PotRecipe(200,3,Ingredient.EMPTY,List.of(Ingredient.of(Items.PORKCHOP),Ingredient.of(Items.EGG)),new ItemStack(Items.COOKED_PORKCHOP,2));
        check(view, checks, "different_required_types", 0, pot(1,1,200,3,Ingredient.EMPTY,false), mixed);
        report.put("batchFamilyContracts", Map.of("scope","Synthetic native Cookery recipes in independent RecipeManagers; no live recipe replacement or cooking", "cases",checks));
    }
    private static PotRecipe pot(int inputs,int outputs,int time,int stir,Ingredient carrier,boolean named) {
        List<Ingredient> ingredients = new ArrayList<>();
        for (int i=0;i<inputs;i++) ingredients.add(Ingredient.of(Items.PORKCHOP));
        ItemStack output = new ItemStack(Items.COOKED_PORKCHOP,outputs);
        if (named) output.set(DataComponents.CUSTOM_NAME, Component.literal("Different recipe output"));
        return new PotRecipe(time,stir,carrier,ingredients,output);
    }
    private static void check(StationView view,List<Map<String,Object>> checks,String name,int expected,Recipe<?>... recipes) throws Exception {
        var manager = new RecipeManager(view.level().registryAccess()); List<RecipeHolder<?>> holders = new ArrayList<>();
        for (int i=0;i<recipes.length;i++) holders.add(new RecipeHolder<>(ResourceLocation.fromNamespaceAndPath("cooking_the_book_tests",name+"/"+i),recipes[i]));
        manager.replaceRecipes(holders);
        var entries = RecipeCatalog.read(manager,view.level().registryAccess());
        var owner = Class.forName("design.inherent.cooking_the_book.client.BatchFamilies");
        var read = owner.getDeclaredMethod("read",List.class,RecipeManager.class);read.setAccessible(true);
        var groups = (Map<?,?>)read.invoke(null,entries,manager);
        if (groups.size()!=expected) throw new IllegalStateException("Batch family control "+name+": expected "+expected+" members, got "+groups);
        checks.add(Map.of("name",name,"expectedMembers",expected,"actualMembers",groups.size()));
    }
    private NativeBatchFamilyChecks() {}
}
