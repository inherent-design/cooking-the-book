package design.inherent.cooking_the_book.client;

import design.inherent.cooking_the_book.CookingTheBook;
import design.inherent.reform.definition.DocumentDefinition;
import design.inherent.reform.definition.DocumentId;
import design.inherent.reform.definition.FieldKey;
import design.inherent.reform.definition.FieldPath;
import design.inherent.reform.minecraft.client.ClientEditingWorkflow;
import design.inherent.reform.minecraft.client.ClientFileSettings;
import design.inherent.reform.minecraft.client.ClientRegistration;
import design.inherent.reform.minecraft.client.ClientEntryFacts;
import design.inherent.reform.presentation.FormPresentation;
import design.inherent.reform.definition.RecordType;
import design.inherent.reform.value.ValueTypes;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** One re:form file owner and its shared draft/save workflow; no parallel config serializer. */
public final class CookbookPreferences {
    public record Values(int missingTypes, boolean inventoryOpen, boolean rememberRecipe, int detailTextSize, int bookTilt, boolean nutritionNumbers) {}
    private static final FieldKey<Integer> MISSING = FieldKey.of("missing_types", ValueTypes.integer(0, 3));
    private static final FieldKey<Boolean> INVENTORY = FieldKey.of("inventory_open", ValueTypes.bool());
    private static final FieldKey<Boolean> REMEMBER = FieldKey.of("remember_recipe", ValueTypes.bool());
    private static final FieldKey<Integer> TEXT = FieldKey.of("detail_text_size", ValueTypes.integer(90, 120));
    private static final FieldKey<Integer> TILT = FieldKey.of("book_tilt", ValueTypes.defaultedField(ValueTypes.integer(0, 90), 42));
    private static final FieldKey<Boolean> NUTRITION = FieldKey.of("nutrition_numbers", ValueTypes.defaultedField(ValueTypes.bool(), true));
    private static final DocumentDefinition<Values> DEFINITION = new DocumentDefinition<>(
            new DocumentId(CookingTheBook.MOD_ID, "client"), 1,
            RecordType.<Values>builder(v -> new Values(v.get(MISSING), v.get(INVENTORY), v.get(REMEMBER), v.get(TEXT), v.get(TILT), v.get(NUTRITION)))
                    .field(MISSING, Values::missingTypes).field(INVENTORY, Values::inventoryOpen)
                    .field(REMEMBER, Values::rememberRecipe).field(TEXT, Values::detailTextSize).field(TILT, Values::bookTilt).field(NUTRITION, Values::nutritionNumbers).build(),
            () -> new Values(1, true, true, 100, 42, true));
    private static final FormPresentation PRESENTATION = FormPresentation.EMPTY.withFieldText(List.of(
            text("missing_types", "Default missing ingredient limit", "Zero shows ready stock only. Near matches use some selected stock and may be short this many ingredient types; quantities, vessels, and soup bases stay distinct."),
            text("inventory_open", "Open inventory drawer", "Expand the player inventory drawer when opening the cookbook."),
            text("remember_recipe", "Remember selected recipe", "Restore the selected recipe when reopening this book during the current game session. Favorites are saved on the book and survive restarts."),
            text("detail_text_size", "Recipe detail text size", "Scale the recipe details from 90% to 120%. The native book also supports its own placement and size controls."),
            text("nutrition_numbers", "Nutrition numbers", "Show two fixed hunger/saturation icons with exact numeric gains. On by default. Turn Off for the proportional icon row with exact values in its tooltip."),
            text("book_tilt", "Book tilt", "Starting forward tilt, from 0 to 90 degrees (negative X). Default: 42 degrees. After Save, close and reopen the held cookbook. Tray placement is unchanged.")));
    private static ClientFileSettings<Values> settings;
    private static ClientEditingWorkflow childWorkflow;

    static void register(ClientRegistration registration) {
        settings = ClientFileSettings.clientJson(registration, DEFINITION);
        registration.registerMenu(CookbookPreferences::screen);
        settings.registerCommands("cookingthebook");
    }
    public static Optional<Values> current() { return settings == null ? Optional.empty() : settings.status().effective().flatMap(v -> v.value()); }
    public static Screen screen(Screen parent) {
        var immediate = facts(ClientEntryFacts.Application.IMMEDIATE, "After Save, the book reads the published preference on its next update. This does not move items or change server recipes.");
        var reopen = facts(ClientEntryFacts.Application.VIEW_REOPEN, "After Save, close and reopen the held cookbook to use this presentation preference. Tray contents and favorites remain on the book.");
        var form = settings.form(Component.translatable("config.cooking_the_book.title"), PRESENTATION).withEntryFacts(java.util.Map.of(
                FieldPath.ROOT.field(MISSING.id()), immediate, FieldPath.ROOT.field(TEXT.id()), immediate, FieldPath.ROOT.field(NUTRITION.id()), immediate,
                FieldPath.ROOT.field(INVENTORY.id()), reopen, FieldPath.ROOT.field(REMEMBER.id()), reopen, FieldPath.ROOT.field(TILT.id()), reopen));
        childWorkflow = ClientEditingWorkflow.open(parent, Component.translatable("config.cooking_the_book.title"),
                List.of(form));
        return childWorkflow.screen();
    }
    static boolean isChildScreen(Screen screen) { return childWorkflow != null && childWorkflow.isOpen() && screen == childWorkflow.screen(); }
    private static ClientEntryFacts facts(ClientEntryFacts.Application timing, String help) {
        return new ClientEntryFacts(List.of(ClientEntryFacts.applicability(ClientEntryFacts.Applicability.CLIENT, Component.literal("These preferences affect this client only; inventory commands remain server-authoritative.")),
                ClientEntryFacts.application(timing, Component.literal(help))));
    }
    private static FormPresentation.FieldText text(String key, String label, String help) {
        return new FormPresentation.FieldText(FieldPath.ROOT.field(key), "config.cooking_the_book." + key, label,
                "config.cooking_the_book." + key + ".help", help);
    }
    private CookbookPreferences() {}
}
