package design.inherent.cooking_the_book.nativetest;

import static design.inherent.diegesisbook.NativeBookAccess.call;

import java.util.List;
import java.util.Map;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.component.SuspiciousStewEffects;

/** Excluded controlled component fixtures, inspected in an actual initialized client. */
public final class RecipeFactsChecks {
    private static int checks;
    public static ItemStack fixtureFood() {
        var food = new ItemStack(Items.APPLE);
        food.set(DataComponents.CUSTOM_NAME, net.minecraft.network.chat.Component.literal("Effect fixture apple"));
        food.set(DataComponents.FOOD, new FoodProperties.Builder().nutrition(8).saturationModifier(.75f)
                .effect(() -> new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 1800, 1), 1)
                .effect(() -> new MobEffectInstance(MobEffects.REGENERATION, 300), .5f)
                .effect(() -> new MobEffectInstance(MobEffects.POISON, 9000), 0).build());
        return food;
    }
    public static void check(Map<String,Object> report) {
        var apple = new ItemStack(Items.APPLE, 8); var plain = read(apple);
        require(plain.nutrition().hunger() == 4 && Math.abs(plain.nutrition().saturation() - 2.4) < .001, "Per-serving hunger and restored saturation, not stack totals/modifier");
        require(plain.effectsKnown() && plain.effects().isEmpty() && plain.duration() == 0, "Known plain food differs from unavailable facts");
        var stack = fixtureFood(); var before = stack.copy(); var f = read(stack);
        require(ItemStack.matches(before, stack), "Inspection does not mutate output components");
        require(f.effects().size() == 3 && f.duration() == 1800, "Zero chance is inspected but cannot win duration");
        require(f.representative().instance().getEffect().equals(MobEffects.MOVEMENT_SPEED), "Summary identity matches max-duration effect");
        require(f.effects().get(1).tooltip(20).stream().anyMatch(c -> c.getString().contains("50")), "Non-guaranteed chance exposed without changing duration");
        var copy = f.effects().getFirst().instance(); copy.update(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 9999, 5));
        require(f.effects().getFirst().instance().getDuration() == 1800, "Effect access returns a copy");
        var infinite = fixtureFood(); infinite.set(DataComponents.FOOD, new FoodProperties.Builder().nutrition(1).effect(() -> new MobEffectInstance(MobEffects.NIGHT_VISION, -1), 1).build());
        var forever = read(infinite); require(forever.duration() == Double.POSITIVE_INFINITY && !forever.representative().duration(20).getString().isEmpty(), "Native infinite formatting and duration ordering");
        var instant = fixtureFood(); instant.set(DataComponents.FOOD, new FoodProperties.Builder().nutrition(1).effect(() -> new MobEffectInstance(MobEffects.HEAL, 500), 1).build());
        require(read(instant).duration() == 0, "Instant effect is not a fake timed buff");
        require(Double.isNaN(read(new ItemStack(Items.STONE)).duration()), "Unsupported non-food semantics remain unknown");
        apple.set(DataComponents.POTION_CONTENTS, PotionContents.EMPTY.withEffectAdded(new MobEffectInstance(MobEffects.POISON, 600)));
        require(read(apple).effects().isEmpty(), "An arbitrary potion component on an apple is not evidence of potion consumption");
        var stew = new ItemStack(Items.SUSPICIOUS_STEW); stew.set(DataComponents.SUSPICIOUS_STEW_EFFECTS, new SuspiciousStewEffects(List.of(new SuspiciousStewEffects.Entry(MobEffects.BLINDNESS, 160))));
        require(read(stew).effects().stream().anyMatch(e -> e.instance().getEffect().equals(MobEffects.BLINDNESS)), "Actual suspicious-stew consumption source");
        var potion = new ItemStack(Items.POTION); potion.set(DataComponents.POTION_CONTENTS, PotionContents.EMPTY.withEffectAdded(new MobEffectInstance(MobEffects.NIGHT_VISION, 1200)));
        require(read(potion).duration() == 1200, "Actual potion item source, without broadening cookbook recipe eligibility");
        report.put("effectFactsChecks", checks); report.put("effectFactsFixture", "Actual Minecraft food/potion/stew components, no consumption or gameplay effects");
    }
    private record Nutrition(Object value) {
        int hunger() { return (int)call(value,"hunger"); }
        float saturation() { return (float)call(value,"saturation"); }
    }
    private record Effect(Object value) {
        MobEffectInstance instance() { return (MobEffectInstance)call(value,"instance"); }
        @SuppressWarnings("unchecked") List<net.minecraft.network.chat.Component> tooltip(float ticks) { return (List<net.minecraft.network.chat.Component>)call(value,"tooltip",ticks); }
        net.minecraft.network.chat.Component duration(float ticks) { return (net.minecraft.network.chat.Component)call(value,"duration",ticks); }
    }
    private record Facts(Object value) {
        Nutrition nutrition() { return new Nutrition(call(value,"nutrition")); }
        boolean effectsKnown() { return (boolean)call(value,"effectsKnown"); }
        double duration() { return (double)call(value,"duration"); }
        Effect representative() { return new Effect(call(value,"representative")); }
        List<Effect> effects() { return ((List<?>)call(value,"effects")).stream().map(Effect::new).toList(); }
    }
    private static Facts read(ItemStack output) {
        try {var c=Class.forName("design.inherent.cooking_the_book.client.RecipeFacts");var m=c.getDeclaredMethod("read",ItemStack.class);m.setAccessible(true);return new Facts(m.invoke(null,output));}
        catch(ReflectiveOperationException e){throw new IllegalStateException(e);}
    }
    private static void require(boolean value, String label) { if (!value) throw new IllegalStateException(label); checks++; }
    private RecipeFactsChecks() {}
}
