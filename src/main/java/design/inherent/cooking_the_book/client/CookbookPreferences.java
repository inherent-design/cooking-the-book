package design.inherent.cooking_the_book.client;

import design.inherent.cooking_the_book.CookbookSettings;
import design.inherent.cooking_the_book.CookbookSettings.Values;
import design.inherent.cooking_the_book.CookbookSettings.Nutrition;
import static design.inherent.cooking_the_book.CookbookSettings.SCHEMA;
import design.inherent.reform.definition.FieldPath;
import design.inherent.reform.presentation.DestinationId;
import design.inherent.reform.minecraft.client.*;
import design.inherent.reform.minecraft.client.ui.*;
import java.util.*;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** One modern preferences owner, schema and authored form; scene consumption stays with the book. */
public final class CookbookPreferences {
    private static final FormSpec<Values> FORM = formSpec();
    private static ClientReform client;
    private static ClientPreferences<Values> preferences;
    private static ClientEditingWorkflow workflow;
    static void register(ClientRegistration registration) {
        client = ClientReform.using(registration);
        preferences = client.preferences(CookbookSettings.HISTORY, design.inherent.reform.migration.MigrationOptions.automatic());
        registration.registerMenu(CookbookPreferences::screen);
        preferences.registerCommands("cookingthebook");
    }
    public static Optional<Values> current() { return preferences == null ? Optional.empty() : preferences.active().value(); }
    public static Screen screen(Screen parent) {
        var form = preferences.form(FORM).withEntryFacts(entryFacts());
        var presentation = ClientWorkspacePresentation.standard(new WorkspaceIdentity(SCHEMA.id(), text("title")))
                .withoutHome().withInitialDestination(new DestinationId(form.route()));
        workflow = ClientEditingWorkflow.open(parent, List.of(form), presentation);
        return workflow.screen();
    }
    static ClientReform client() { return Objects.requireNonNull(client, "Client registration has not completed"); }
    static boolean isChildScreen(Screen screen) { return (workflow != null && workflow.isOpen() && screen == workflow.screen()) || CookbookFilters.isChildScreen(screen); }
    private static FormSpec<Values> formSpec() {
        var missing = SCHEMA.field("missingIngredients", Integer.class);
        var size = SCHEMA.field("textScale", Integer.class);
        var tilt = SCHEMA.field("tilt", Integer.class);
        var bookScale=SCHEMA.field("bookScale",Integer.class);
        var trayScale=SCHEMA.field("trayScale",Integer.class);
        var trayGap=SCHEMA.field("trayGap",Integer.class);
        var nutrition = SCHEMA.field("nutrition", Nutrition.class);
        var inventory = SCHEMA.field("openInventory", Boolean.class);
        var remember = SCHEMA.field("rememberSelection", Boolean.class);
        return FormSpec.forSchema(SCHEMA).title(text("client"))
                .section("suggestions", text("suggestions"), FieldViews.choice(missing, List.of(
                        choice("ready", "ready", 0), choice("one", "missing1", 1),
                        choice("two", "missing2", 2), choice("three", "missing3", 3)))
                        .label(text("missingIngredients")).help(text("missingIngredients.help")))
                .section("reading", text("reading"),
                        FieldViews.number(size).presentation(NumberControlMode.SLIDER_WITH_INPUT).step(1)
                                .label(text("textScale")).help(text("textScale.help")),
                        FieldViews.choice(nutrition, List.of(choice("numbers", "numbers", Nutrition.NUMBERS), choice("icons", "icons", Nutrition.ICONS)))
                                .label(text("nutrition")).help(text("nutrition.help")))
                .section("view",text("view"),
                        FieldViews.number(bookScale).presentation(NumberControlMode.SLIDER_WITH_INPUT).step(1).label(text("bookScale")).help(text("bookScale.help")),
                        FieldViews.number(trayScale).presentation(NumberControlMode.SLIDER_WITH_INPUT).step(1).label(text("trayScale")).help(text("trayScale.help")),
                        FieldViews.number(trayGap).presentation(NumberControlMode.SLIDER_WITH_INPUT).step(1).label(text("trayGap")).help(text("trayGap.help")),
                        FieldViews.number(tilt).presentation(NumberControlMode.SLIDER_WITH_INPUT).step(1)
                                .label(text("tilt")).help(text("tilt.help")))
                .section("opening",text("opening"),
                        FieldViews.toggle(inventory).label(text("openInventory")).help(text("openInventory.help")),
                        FieldViews.toggle(remember).label(text("rememberSelection")).help(text("rememberSelection.help")))
                .build();
    }
    private static Map<FieldPath, ClientEntryFacts> entryFacts() {
        var immediate = facts(ClientEntryFacts.Application.IMMEDIATE, "immediate");
        var reopen = facts(ClientEntryFacts.Application.VIEW_REOPEN, "reopen");
        return Map.of(FieldPath.ROOT.field("missingIngredients"), immediate,
                FieldPath.ROOT.field("textScale"), immediate, FieldPath.ROOT.field("nutrition"), immediate,
                FieldPath.ROOT.field("openInventory"), reopen, FieldPath.ROOT.field("rememberSelection"), reopen,
                FieldPath.ROOT.field("tilt"), reopen, FieldPath.ROOT.field("bookScale"),reopen, FieldPath.ROOT.field("trayScale"),reopen, FieldPath.ROOT.field("trayGap"),reopen);
    }
    private static <T> ControlChoice<T> choice(String id, String key, T value) { return new ControlChoice<>(id, UiText.of(text(key)), value); }
    private static ClientEntryFacts facts(ClientEntryFacts.Application timing, String help) {
        return new ClientEntryFacts(List.of(ClientEntryFacts.applicability(ClientEntryFacts.Applicability.CLIENT, text("clientOnly")), ClientEntryFacts.application(timing, text(help))));
    }
    private static Component text(String key) { return Component.translatable("config.cooking_the_book." + key); }
    private CookbookPreferences() {}
}
