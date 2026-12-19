package design.inherent.cooking_the_book.client;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.item.SuspiciousStewItem;
import net.minecraft.world.item.alchemy.PotionContents;

/** Copied declarations from a concrete output, never sampled by consuming food or rolling chances. */
final class RecipeFacts {
    record Effect(MobEffectInstance instance, float probability, String origin) {
        Effect { if (!Float.isFinite(probability) || probability < 0 || probability > 1) throw new IllegalArgumentException("Unsupported effect chance"); instance = new MobEffectInstance(instance); }
        @Override public MobEffectInstance instance() { return new MobEffectInstance(instance); }
        String id() { return instance.getEffect().unwrapKey().map(k -> k.location().toString()).orElse(instance.getDescriptionId()); }
        double ticks() { return instance.getEffect().value().isInstantenous() ? 0 : instance.isInfiniteDuration() ? Double.POSITIVE_INFINITY : Math.max(0, instance.getDuration()); }
        MutableComponent name() {
            MutableComponent name = Component.translatable(instance.getDescriptionId());
            return instance.getAmplifier() > 0 ? Component.translatable("potion.withAmplifier", name, Component.translatable("potion.potency." + instance.getAmplifier())) : name;
        }
        Component duration(float tickRate) { return instance.getEffect().value().isInstantenous() ? Component.translatable("book.cooking_the_book.effect.instant") : MobEffectUtil.formatDuration(instance, 1, tickRate); }
        List<Component> tooltip(float tickRate) {
            var result = new ArrayList<Component>();
            // Native translated names, amplifier, duration, category colors and attribute lines.
            PotionContents.addPotionTooltip(List.of(instance), result::add, 1, tickRate);
            if (probability < 1) result.add(Component.translatable("book.cooking_the_book.effect.chance", NutritionDisplay.decimal(probability * 100)).withStyle(ChatFormatting.GRAY));
            return List.copyOf(result);
        }
    }
    private final NutritionDisplay.Values nutrition;
    private final List<Effect> effects;
    private final boolean effectsKnown;
    private RecipeFacts(NutritionDisplay.Values nutrition, List<Effect> effects, boolean effectsKnown) {
        this.nutrition = nutrition; this.effects = List.copyOf(effects); this.effectsKnown = effectsKnown;
    }
    static RecipeFacts read(ItemStack output) {
        var result = new ArrayList<Effect>(); NutritionDisplay.Values nutrition = null;
        boolean known = false;
        try {
            var food = output.getFoodProperties(Minecraft.getInstance().player);
            if (food != null) {
                nutrition = new NutritionDisplay.Values(food.nutrition(), food.saturation()); known = true;
                for (var effect : food.effects()) result.add(new Effect(effect.effect(), effect.probability(), "food"));
            }
            if (output.getItem() instanceof SuspiciousStewItem) {
                known = true; var stew = output.get(DataComponents.SUSPICIOUS_STEW_EFFECTS);
                if (stew != null) for (var effect : stew.effects()) result.add(new Effect(effect.createEffectInstance(), 1, "stew"));
            }
            if (output.getItem() instanceof PotionItem) {
                known = true; var potion = output.get(DataComponents.POTION_CONTENTS);
                if (potion != null) potion.forEachEffect(effect -> result.add(new Effect(effect, 1, "potion")));
            }
        } catch (RuntimeException failure) {
            // Retain inspected partial declarations; an unsupported dynamic provider is not “no effects”.
            known = false;
        }
        return new RecipeFacts(nutrition, result, known);
    }
    NutritionDisplay.Values nutrition() { return nutrition; }
    List<Effect> effects() { return effects; }
    boolean effectsKnown() { return effectsKnown; }
    double duration() { return effectsKnown ? effects.stream().filter(e -> e.probability() > 0).mapToDouble(Effect::ticks).max().orElse(0) : Double.NaN; }
    Effect representative() {
        return effects.stream().filter(e -> e.probability() > 0)
                .sorted(Comparator.comparingDouble(Effect::ticks).reversed().thenComparing(Effect::id).thenComparingInt(e -> e.instance.getAmplifier()))
                .findFirst().orElse(null);
    }
    RecipeQuery.Key key(boolean ready, int missing, String name, String id) {
        return new RecipeQuery.Key(ready, missing, name, id,
                nutrition == null || !nutrition.available() ? Double.NaN : nutrition.hunger(),
                nutrition == null || !nutrition.available() ? Double.NaN : nutrition.saturation(), duration());
    }
    List<Component> allTooltips(float tickRate) {
        var lines = new ArrayList<Component>();
        for (var effect : effects) lines.addAll(effect.tooltip(tickRate));
        if (!effectsKnown) lines.add(Component.translatable("book.cooking_the_book.effect.unavailable"));
        return List.copyOf(lines);
    }
    static float tickRate() {
        var level = Minecraft.getInstance().level;
        return level == null ? 20 : level.tickRateManager().tickrate();
    }
}
