package design.inherent.cooking_the_book.client;

import design.inherent.cooking_the_book.CookbookLogic;
import design.inherent.reform.definition.DocumentId;
import design.inherent.reform.minecraft.client.ManagedScreen;
import design.inherent.reform.minecraft.client.ui.*;
import design.inherent.reform.presentation.UiLayout;
import design.inherent.reform.presentation.ViewStateKey;
import design.inherent.reform.presentation.ui.*;
import design.inherent.reform.value.ValueType;
import design.inherent.reform.value.ValueTypes;
import java.util.*;
import java.util.function.Supplier;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** A document-free native child: cached book facts and original commands, never another source owner. */
final class CookbookFilters {
    private static CookbookFilters active;
    private final CookbookSource source;
    private ManagedScreen host;
    private final UUID bookId;
    private String dispatchFeedback = "";
    private boolean retired;
    private long revision = 1;
    private String signature = "";
    private CookbookFilters(CookbookSource source) { this.source = source; this.bookId = source.view.state().data().getUUID("book_id"); }
    static void open(CookbookSource source, Screen parent) {
        if (!source.view.state().data().hasUUID("book_id")) return;
        if (active != null) active.retire();
        var filters = new CookbookFilters(source); active = filters;
        filters.host = CookbookPreferences.client().screens().create(parent, text("title"), scope -> filters.body(scope));
        filters.host.open();
    }
    static boolean isChildScreen(Screen screen) { return active != null && active.host != null && active.host.isOpen() && active.host.screen() == screen; }
    static void retire(CookbookSource source) { if (active != null && active.source == source) active.retire(); }
    private void retire() { retired = true; if (host != null) host.close(); if (active == this) active = null; }
    private ViewSpec body(UiScope scope) {
        var mode = observe(scope, "mode", ValueTypes.text(16), () -> CookbookLogic.sourceMode(source.view.state().data()));
        var limit = observe(scope, "limit", ValueTypes.integer(0, 3), () -> source.limit);
        var feedback = observe(scope, "feedback", ValueTypes.text(2048), () -> dispatchFeedback + (source.view.state().data().getString("message").isBlank() ? "" : "\n" + source.view.state().data().getString("message")));
        var sourceActions = new ArrayList<ViewSpec>();
        for (var choice : List.of("auto", "tray", "all")) {
            var label = UiText.from(mode, current -> Component.translatable("book.cooking_the_book.filters." + choice + (current.equals(choice) ? ".selected" : "")));
            sourceActions.add(Views.action("source_" + choice, label, UiText.of(Component.empty()), command(List.of(mode), false, ignored -> { source.action("source_" + choice, null); dispatchFeedback = text("requested").getString(); return new UiActionResult.Applied(); })));
        }
        var changes = this.<Integer>command(List.of(limit), true, value -> {
            if (value == null || value < 0 || value > 3)
                return new UiActionResult.Refused(UiAvailability.blocked("cooking_the_book.filters.limit", "Choose a missing-ingredient limit from 0 through 3.").report(), Optional.empty());
            source.limit = value;
            source.refresh();
            return new UiActionResult.Applied();
        });
        var binding = new UiBinding<Integer>() {
            public UiRead<Integer> value() { return limit; }
            public UiCommand<Integer> changes() { return changes; }
        };
        var choices = List.of(
                new ControlChoice<>("zero", UiText.of(Component.literal("0")), 0),
                new ControlChoice<>("one", UiText.of(Component.literal("1")), 1),
                new ControlChoice<>("two", UiText.of(Component.literal("2")), 2),
                new ControlChoice<>("three", UiText.of(Component.literal("3")), 3));
        var segmented = new SegmentedChoiceParts<>(UiText.of(text("missing")), UiText.of(text("missing.help")), ValueTypes.integer(0, 3), binding, choices);
        return Views.frame("content", new UiLayout.Frame(new UiLayout.Offer(240, 360, 420, 1, 1), 8, UiLayout.Alignment.CENTER), Views.column("filters",
                Views.text("source_help", UiText.of(Component.empty()), UiText.of(text("source.help"))),
                Views.section("source", UiText.of(text("source")), sourceActions),
                Views.segmentedChoice("limits", segmented),
                Views.text("feedback", UiText.of(text("feedback")), UiText.from(feedback, Component::literal))));
    }
    private boolean sameBook() { var data = source.view.state().data(); return data.hasUUID("book_id") && bookId.equals(data.getUUID("book_id")); }
    private boolean current() { return !retired && host != null && host.isOpen() && Minecraft.getInstance().screen == host.screen(); }
    private <T> UiCommand<T> command(List<UiRead<?>> reads, boolean needsSettings, Function<T, UiActionResult> action) {
        return new UiCommand<>() {
            public List<UiRead<?>> dependencies() { return reads; }
            public UiAvailability availability() {
                if (!current()) return UiAvailability.blocked("cooking_the_book.filters.closed", "This cookbook filter screen is no longer active.");
                if (!sameBook()) return UiAvailability.blocked("cooking_the_book.book.changed", "This held book changed. Return and open Filters again.");
                if (needsSettings && !source.settingsReady()) return UiAvailability.blocked("cooking_the_book.preferences.unavailable", "Open Settings to inspect the unavailable preferences.");
                return UiAvailability.READY;
            }
            public UiActionResult invoke(T value) {
                var ready = availability();
                if (!ready.available()) return new UiActionResult.Refused(ready.report(), Optional.empty());
                // A source command reports local dispatch only; selection follows the original cached read.
                return action.apply(value);
            }
        };
    }
    private <T> UiRead<T> observe(UiScope scope, String id, ValueType<T> type, Supplier<T> cached) {
        var key = new ViewStateKey<>(DocumentId.parse("cooking_the_book:filters/" + id), type);
        return scope.observe(key, () -> {
            if (!sameBook()) return new UiObservation.Unavailable<>(UiAvailability.blocked("cooking_the_book.book.changed", "This held book changed.").report(), Optional.empty(), ++revision);
            String now = CookbookLogic.sourceMode(source.view.state().data()) + "|" + source.limit + "|" + source.view.state().data().getLong(CookbookLogic.REVISION) + "|" + source.view.state().data().getString("message") + "|" + dispatchFeedback + "|" + source.settingsReady();
            if (!now.equals(signature)) { signature = now; revision++; }
            return new UiObservation.Available<>(key.capture(cached.get()), revision);
        });
    }
    private static Component text(String key) { return Component.translatable("book.cooking_the_book.filters." + key); }
}
