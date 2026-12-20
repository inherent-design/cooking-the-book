package design.inherent.cooking_the_book;

import design.inherent.reform.definition.Schema;
import design.inherent.reform.definition.SchemaHistory;
import design.inherent.reform.definition.DocumentId;
import design.inherent.reform.presentation.NumericDisplay;
import design.inherent.reform.serialization.DecimalText;
import design.inherent.reform.value.ValueType;
import design.inherent.reform.value.ValueTypes;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/** Pure alpha preferences schema; registration, editing and application belong to client owners. */
public final class CookbookSettings {
    public enum Nutrition { NUMBERS, ICONS }
    public record Values(int missingIngredients, boolean openInventory, boolean rememberSelection,
                         int textScale, int tilt, Nutrition nutrition, int bookScale, int trayScale, int trayGap) {}
    public static final Schema<Values> SCHEMA = Schema.record("cooking_the_book:preferences", Values.class)
            .schemaVersion(2).defaults(new Values(1, false, true, 100, 42, Nutrition.NUMBERS, 100, 100, 12))
            .field("missingIngredients", ValueTypes.integer(0, 3))
            .field("textScale", slider(90, 120, "percent", "%"))
            .field("tilt", slider(0, 90, "degree", "°"))
            .field("bookScale", slider(70, 130, "percent", "%"))
            .field("trayScale", slider(50, 200, "percent", "%"))
            .field("trayGap", slider(0,16,"spacing","units"))
            .build();
    /** Exact prior document, retained only for this additive preferences upgrade. */
    public record PreviousValues(int missingIngredients,boolean openInventory,boolean rememberSelection,
                                 int textScale,int tilt,Nutrition nutrition) {}
    private static final Schema<PreviousValues> PREVIOUS=Schema.record("cooking_the_book:preferences",PreviousValues.class)
            .schemaVersion(1).defaults(new PreviousValues(1,true,true,100,42,Nutrition.NUMBERS))
            .field("missingIngredients",ValueTypes.integer(0,3))
            .field("textScale",slider(90,120,"percent","%"))
            .field("tilt",slider(0,90,"degree","°")).build();
    public static final SchemaHistory<Values> HISTORY=SchemaHistory.current(SCHEMA,
            DocumentId.parse("cooking_the_book:preferences_history"),1)
            .stepValues(PREVIOUS,SCHEMA,DocumentId.parse("cooking_the_book:add_view_controls"),1,
                    old->new Values(old.missingIngredients(),old.openInventory(),old.rememberSelection(),
                            old.textScale(),old.tilt(),old.nutrition(),100,100,12)).build();
    private static ValueType<Integer> slider(int minimum, int maximum, String unit, String label) {
        var mapping = new NumericDisplay(unit, List.of(new NumericDisplay.Unit(unit, label, BigDecimal.ONE)), BigDecimal.ONE, Optional.empty(), DecimalText.Limits.CONFIGURATION).withSlider();
        return ValueTypes.numericDisplay(ValueTypes.integer(minimum, maximum), mapping);
    }
    private CookbookSettings() {}
}
