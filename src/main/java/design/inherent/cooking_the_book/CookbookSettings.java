package design.inherent.cooking_the_book;

import design.inherent.reform.definition.Schema;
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
                         int textScale, int tilt, Nutrition nutrition) {}
    public static final Schema<Values> SCHEMA = Schema.record("cooking_the_book:preferences", Values.class)
            .schemaVersion(1).defaults(new Values(1, true, true, 100, 42, Nutrition.NUMBERS))
            .field("missingIngredients", ValueTypes.integer(0, 3))
            .field("textScale", slider(90, 120, "percent", "%"))
            .field("tilt", slider(0, 90, "degree", "°"))
            .build();
    private static ValueType<Integer> slider(int minimum, int maximum, String unit, String label) {
        var mapping = new NumericDisplay(unit, List.of(new NumericDisplay.Unit(unit, label, BigDecimal.ONE)), BigDecimal.ONE, Optional.empty(), DecimalText.Limits.CONFIGURATION).withSlider();
        return ValueTypes.numericDisplay(ValueTypes.integer(minimum, maximum), mapping);
    }
    private CookbookSettings() {}
}
