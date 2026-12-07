package design.inherent.cooking_the_book.client;

import design.inherent.cooking_the_book.RecipeCatalog;
import com.github.ysbbbbbb.kaleidoscopecookery.crafting.recipe.PotRecipe;
import com.github.ysbbbbbb.kaleidoscopecookery.crafting.recipe.StockpotRecipe;
import java.util.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeManager;

/** Conservative presentation families; every member remains a concrete recipe and favorite key. */
final class BatchFamilies {
    static Map<String, String> read(List<RecipeCatalog.Entry> entries, RecipeManager manager) {
        Map<String, List<RecipeCatalog.Entry>> groups = new LinkedHashMap<>();
        for (var e : entries) {
            if (e.flexible() || e.ingredients().isEmpty() || e.vessel().isCustom() || e.ingredients().stream().anyMatch(net.minecraft.world.item.crafting.Ingredient::isCustom)) continue;
            String ingredient = encoded(e.ingredients().getFirst());
            if (e.ingredients().stream().anyMatch(i -> !encoded(i).equals(ingredient))) continue;
            if (e.result().getCount() % e.ingredients().size() != 0) continue;
            var recipe = manager.byKey(e.id()).orElseThrow().value();
            String process;
            if (recipe instanceof PotRecipe p) process = "wok/" + p.time() + "/" + p.stirFryCount();
            else if (recipe instanceof StockpotRecipe p) process = "stockpot/" + p.time() + "/" + p.visuals() + "/" + p.syrup();
            else continue;
            ItemStack output = e.result(); output.setCount(1);
            String key = process + "/" + ingredient + "/" + encoded(e.vessel()) + "/" + e.soupBase() + "/" + output.save(net.minecraft.client.Minecraft.getInstance().level.registryAccess()) + "/" + e.result().getCount() / e.ingredients().size();
            groups.computeIfAbsent(key, ignored -> new ArrayList<>()).add(e);
        }
        Map<String, String> result = new HashMap<>();
        for (var family : groups.values()) {
            // One uniquely identified member per batch size and a one-unit anchor. Ambiguity stays separate.
            var sizes = family.stream().map(e -> e.ingredients().size()).toList();
            if (family.size() < 2 || !sizes.contains(1) || new HashSet<>(sizes).size() != sizes.size()) continue;
            String anchor = family.stream().filter(e -> e.ingredients().size() == 1).findFirst().orElseThrow().id().toString();
            for (var e : family) result.put(e.id().toString(), "cookingthebook:batch/" + anchor);
        }
        return Map.copyOf(result);
    }
    private static String encoded(net.minecraft.world.item.crafting.Ingredient ingredient) {
        return net.minecraft.world.item.crafting.Ingredient.CODEC.encodeStart(com.mojang.serialization.JsonOps.INSTANCE, ingredient).getOrThrow().toString();
    }
    private BatchFamilies() {}
}
