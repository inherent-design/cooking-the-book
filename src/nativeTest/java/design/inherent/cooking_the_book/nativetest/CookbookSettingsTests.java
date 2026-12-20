package design.inherent.cooking_the_book.nativetest;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import design.inherent.cooking_the_book.CookbookSettings;
import java.util.Set;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Pure record schema/codec checks on the native provider classpath; no client writer is substituted. */
@GameTestHolder("cooking_the_book")
@PrefixGameTestTemplate(false)
public final class CookbookSettingsTests {
    @GameTest(template = "empty") public static void currentAlphaSchema(GameTestHelper h) throws Exception {
        var schema = CookbookSettings.SCHEMA;
        h.assertTrue(schema.id().toString().equals("cooking_the_book:preferences") && schema.schemaVersion() == 2, "New alpha schema has its explicit source identity");
        var defaults = schema.defaults();
        h.assertTrue(defaults.equals(new CookbookSettings.Values(1,false,true,100,42,CookbookSettings.Nutrition.NUMBERS,100,100,12)), "All nine explicit alpha defaults");
        var json = schema.type().codec().encodeStart(JsonOps.INSTANCE, defaults).result().orElseThrow().getAsJsonObject();
        h.assertTrue(json.keySet().equals(Set.of("missingIngredients","openInventory","rememberSelection","textScale","tilt","nutrition","bookScale","trayScale","trayGap")), "Only the clean record keys are emitted");
        h.assertTrue(json.get("nutrition").getAsString().equals("NUMBERS"), "Nutrition uses an explicit typed choice");
        var exact = new CookbookSettings.Values(3,false,false,101,37,CookbookSettings.Nutrition.ICONS,100,100,6);
        var encoded = schema.type().codec().encodeStart(JsonOps.INSTANCE, exact).result().orElseThrow();
        h.assertTrue(schema.type().codec().parse(JsonOps.INSTANCE, encoded).result().orElseThrow().equals(exact), "Non-preset values, false and enum choice round-trip exactly");
        h.assertTrue(!schema.validate(new CookbookSettings.Values(4,true,true,100,42,CookbookSettings.Nutrition.NUMBERS,100,100,6)).report().valid(), "Missing limit out of range refuses");
        h.assertTrue(!schema.validate(new CookbookSettings.Values(1,true,true,121,42,CookbookSettings.Nutrition.NUMBERS,100,100,6)).report().valid(), "Text size out of range refuses");
        h.assertTrue(!schema.validate(new CookbookSettings.Values(1,true,true,100,91,CookbookSettings.Nutrition.NUMBERS,100,100,6)).report().valid(), "Tilt out of range refuses");
        for (String bad : new String[]{"{}", "{\"nutrition\":\"UNKNOWN\"}", "{\"missingIngredients\":\"one\"}"})
            h.assertTrue(schema.type().codec().parse(JsonOps.INSTANCE, JsonParser.parseString(bad)).error().isPresent(), "Invalid current alpha input is not silently replaced by defaults");
        h.assertTrue(!schema.validate(new CookbookSettings.Values(1,false,true,100,42,CookbookSettings.Nutrition.NUMBERS,69,100,6)).report().valid(),"Book size below range refuses");
        h.assertTrue(!schema.validate(new CookbookSettings.Values(1,false,true,100,42,CookbookSettings.Nutrition.NUMBERS,100,201,6)).report().valid(),"Tray size above range refuses");
        h.assertTrue(!schema.validate(new CookbookSettings.Values(1,false,true,100,42,CookbookSettings.Nutrition.NUMBERS,100,100,17)).report().valid(),"Tray gap above range refuses");
        var history=CookbookSettings.HISTORY;
        var previous=history.schemaAt(1).orElseThrow();
        h.assertTrue(previous.defaults().equals(new CookbookSettings.PreviousValues(1,true,true,100,42,CookbookSettings.Nutrition.NUMBERS)),"Historical schema retains the released drawer default");
        var limits=new design.inherent.reform.serialization.JsonLimits(16384,64,4096,4096,128,4096);
        var raw="{\"missingIngredients\":3,\"openInventory\":true,\"rememberSelection\":false,\"textScale\":101,\"tilt\":37,\"nutrition\":\"ICONS\"}";
        var draft=design.inherent.reform.edit.DraftTree.fromParsed(previous.type(),design.inherent.reform.serialization.JsonInput.read(raw,limits),design.inherent.reform.edit.DraftLimits.CONFIGURATION);
        var upgraded=history.upgrade(1,draft,limits,design.inherent.reform.edit.DraftLimits.CONFIGURATION,()->{}).value();
        h.assertTrue(upgraded.equals(new CookbookSettings.Values(3,true,false,101,37,CookbookSettings.Nutrition.ICONS,100,100,12)),"Declared upgrade preserves every prior setting and adds only three defaults");
        h.assertTrue(previous.type().codec().parse(JsonOps.INSTANCE,JsonParser.parseString("{}")).error().isPresent(),"Malformed historical data is not silently repaired");
        h.succeed();
    }
    private CookbookSettingsTests() {}
}
