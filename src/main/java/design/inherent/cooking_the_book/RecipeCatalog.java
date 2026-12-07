package design.inherent.cooking_the_book;

import com.github.ysbbbbbb.kaleidoscopecookery.crafting.recipe.FlexPotRecipe;
import com.github.ysbbbbbb.kaleidoscopecookery.crafting.recipe.FlexStockpotRecipe;
import com.github.ysbbbbbb.kaleidoscopecookery.crafting.recipe.PotRecipe;
import com.github.ysbbbbbb.kaleidoscopecookery.crafting.recipe.StockpotRecipe;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeManager;

/** Read-only index over the actual loaded recipes; it never invokes native cooking or mutates stock. */
public final class RecipeCatalog {
    public record Entry(ResourceLocation id, String station, boolean flexible, List<Ingredient> ingredients,
                        Ingredient vessel, ResourceLocation soupBase, ItemStack result, int[] groups) {
        public Entry { ingredients = List.copyOf(ingredients); result = result.copy(); groups = groups.clone(); }
        @Override public ItemStack result() { return result.copy(); }
        @Override public int[] groups() { return groups.clone(); }
    }
    public record Match(Entry recipe, int missingTypes, int matchedUnits, int[] missingByPosition, boolean vesselAvailable) {
        public Match { missingByPosition = missingByPosition.clone(); }
        @Override public int[] missingByPosition() { return missingByPosition.clone(); }
        public boolean stockReady() { return missingTypes == 0 && vesselAvailable; }
        public boolean eligible(int limit) { return stockReady() || (limit > 0 && matchedUnits > 0 && missingTypes <= limit); }
    }

    public static boolean isCookery(Recipe<?> recipe) {
        // Acquisition is available in the recipe manager, but the cookbook itself is not a dish suggestion.
        if (recipe instanceof PotRecipe p) return !p.result().is(Cookbook.ITEM);
        if (recipe instanceof FlexPotRecipe p) return !p.result().is(Cookbook.ITEM);
        if (recipe instanceof StockpotRecipe p) return !p.result().is(Cookbook.ITEM);
        if (recipe instanceof FlexStockpotRecipe p) return !p.result().is(Cookbook.ITEM);
        return false;
    }

    public static List<Entry> read(RecipeManager manager, HolderLookup.Provider registries) {
        List<Entry> entries = new ArrayList<>();
        for (var holder : manager.getRecipes()) {
            Recipe<?> recipe = holder.value(); if (!isCookery(recipe)) continue;
            Ingredient vessel; ResourceLocation base = null; String station; boolean flexible;
            if (recipe instanceof PotRecipe p) { vessel = p.carrier(); station = "Wok"; flexible = false; }
            else if (recipe instanceof FlexPotRecipe p) { vessel = p.carrier(); station = "Wok"; flexible = true; }
            else if (recipe instanceof StockpotRecipe p) { vessel = p.carrier(); base = p.soupBase(); station = "Stockpot"; flexible = false; }
            else { var p = (FlexStockpotRecipe) recipe; vessel = p.carrier(); base = p.soupBase(); station = "Stockpot"; flexible = true; }
            List<Ingredient> ingredients = recipe.getIngredients().stream().filter(i -> !i.isEmpty()).toList();
            if (ingredients.size() > 9) throw new IllegalStateException("Cookery recipe exceeds its nine-position contract: " + holder.id());
            List<Ingredient> kinds = new ArrayList<>(); int[] group = new int[ingredients.size()];
            for (int i = 0; i < group.length; i++) { Ingredient in = ingredients.get(i); int at = kinds.indexOf(in); if (at < 0) { at = kinds.size(); kinds.add(in); } group[i] = at; }
            entries.add(new Entry(holder.id(), station, flexible, ingredients, vessel, base, recipe.getResultItem(registries), group));
        }
        entries.sort(Comparator.comparing(e -> e.id().toString())); return List.copyOf(entries);
    }

    public static Match match(Entry recipe, List<ItemStack> stock) {
        var allocation = allocate(recipe, stock);
        boolean vessel = recipe.vessel().isEmpty();
        if (!vessel) {
            // A serving vessel is separate from the ingredient quota, but the same physical unit cannot serve both roles.
            for (int i = 0; i < stock.size(); i++) {
                if (stock.get(i).isEmpty() || !recipe.vessel().test(stock.get(i))) continue;
                List<ItemStack> reserved = new ArrayList<>(stock); ItemStack remainder = stock.get(i).copy(); remainder.shrink(1); reserved.set(i, remainder);
                var candidate = allocate(recipe, reserved);
                if (candidate.missingTypes() == allocation.missingTypes() && candidate.matchedUnits() == allocation.matchedUnits()) { vessel = true; break; }
            }
        }
        int[] missing = allocation.stockForPosition();
        for (int i = 0; i < missing.length; i++) missing[i] = missing[i] < 0 ? 1 : 0;
        return new Match(recipe, allocation.missingTypes(), allocation.matchedUnits(), missing, vessel);
    }

    private static IngredientAllocation.Result allocate(Entry recipe, List<ItemStack> stock) {
        List<List<ItemStack>> stacks = new ArrayList<>(); List<Integer> counts = new ArrayList<>();
        if (recipe.flexible()) {
            // Native flex input deduplicates item identity. Component alternatives remain candidates for that one unit.
            var byItem = new LinkedHashMap<Item, List<ItemStack>>();
            for (ItemStack stack : stock) if (!stack.isEmpty()) byItem.computeIfAbsent(stack.getItem(), item -> new ArrayList<>()).add(stack);
            stacks.addAll(byItem.values()); for (int i = 0; i < stacks.size(); i++) counts.add(1);
        } else {
            for (ItemStack stack : stock) if (!stack.isEmpty()) { stacks.add(List.of(stack)); counts.add(stack.getCount()); }
        }
        int[] quantities = counts.stream().mapToInt(Integer::intValue).toArray();
        boolean[][] accepts = new boolean[recipe.ingredients().size()][stacks.size()];
        for (int p = 0; p < accepts.length; p++) for (int s = 0; s < stacks.size(); s++) {
            Ingredient ingredient = recipe.ingredients().get(p); accepts[p][s] = stacks.get(s).stream().anyMatch(ingredient::test);
        }
        return IngredientAllocation.allocate(recipe.groups(), quantities, accepts);
    }

    public static List<Match> suggestions(List<Entry> entries, List<ItemStack> stock, int limit) {
        if (limit < 0 || limit > 9) throw new IllegalArgumentException("Missing-type limit must be 0–9");
        return entries.stream().map(entry -> match(entry, stock)).filter(match -> match.eligible(limit))
                .sorted(Comparator.comparing((Match m) -> !m.stockReady()).thenComparingInt(Match::missingTypes)
                        .thenComparing(m -> m.recipe().result().getHoverName().getString()).thenComparing(m -> m.recipe().id().toString())).toList();
    }

    private RecipeCatalog() {}
}
