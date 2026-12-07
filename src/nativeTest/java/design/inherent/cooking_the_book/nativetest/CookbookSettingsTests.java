package design.inherent.cooking_the_book.nativetest;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import design.inherent.cooking_the_book.CookbookSettings;
import java.util.Set;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Real pure 0.7 schema/codec checks on the native provider classpath; no client writer is substituted. */
@GameTestHolder("cooking_the_book")
@PrefixGameTestTemplate(false)
public final class CookbookSettingsTests {
    @GameTest(template = "empty") public static void currentAlphaSchema(GameTestHelper h) {
        var schema = CookbookSettings.SCHEMA;
        h.assertTrue(schema.id().toString().equals("cooking_the_book:preferences") && schema.schemaVersion() == 1, "New alpha schema has its explicit source identity");
        var defaults = schema.defaults();
        h.assertTrue(defaults.equals(new CookbookSettings.Values(1,true,true,100,42,CookbookSettings.Nutrition.NUMBERS)), "All six explicit alpha defaults");
        var json = schema.type().codec().encodeStart(JsonOps.INSTANCE, defaults).result().orElseThrow().getAsJsonObject();
        h.assertTrue(json.keySet().equals(Set.of("missingIngredients","openInventory","rememberSelection","textScale","tilt","nutrition")), "Only the clean record keys are emitted");
        h.assertTrue(json.get("nutrition").getAsString().equals("NUMBERS"), "Nutrition uses an explicit typed choice");
        var exact = new CookbookSettings.Values(3,false,false,101,37,CookbookSettings.Nutrition.ICONS);
        var encoded = schema.type().codec().encodeStart(JsonOps.INSTANCE, exact).result().orElseThrow();
        h.assertTrue(schema.type().codec().parse(JsonOps.INSTANCE, encoded).result().orElseThrow().equals(exact), "Non-preset values, false and enum choice round-trip exactly");
        h.assertTrue(!schema.validate(new CookbookSettings.Values(4,true,true,100,42,CookbookSettings.Nutrition.NUMBERS)).report().valid(), "Missing limit out of range refuses");
        h.assertTrue(!schema.validate(new CookbookSettings.Values(1,true,true,121,42,CookbookSettings.Nutrition.NUMBERS)).report().valid(), "Text size out of range refuses");
        h.assertTrue(!schema.validate(new CookbookSettings.Values(1,true,true,100,91,CookbookSettings.Nutrition.NUMBERS)).report().valid(), "Tilt out of range refuses");
        for (String bad : new String[]{"{}", "{\"nutrition\":\"UNKNOWN\"}", "{\"missingIngredients\":\"one\"}"})
            h.assertTrue(schema.type().codec().parse(JsonOps.INSTANCE, JsonParser.parseString(bad)).error().isPresent(), "Invalid current alpha input is not silently replaced by defaults");
        h.succeed();
    }
    private CookbookSettingsTests() {}
}
