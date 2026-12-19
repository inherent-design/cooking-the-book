package design.inherent.cooking_the_book.client;

import java.util.List;

public final class RecipeQueryChecks {
    private static int checks;
    private static void require(boolean value, String label) { if (!value) throw new AssertionError(label); checks++; }
    public static void main(String[] args) {
        var low = new RecipeQuery.Key(false, 2, "A", "a", 2, 1, 20);
        var high = new RecipeQuery.Key(true, 0, "Z", "z", 12, 8, 200);
        var unknown = new RecipeQuery.Key(true, 0, "First", "unknown", Double.NaN, Double.NaN, Double.NaN);
        for (var sort : RecipeQuery.Sort.values()) for (var direction : RecipeQuery.Direction.values()) {
            var state = new RecipeQuery.State(false, sort, direction);
            int expected = sort == RecipeQuery.Sort.SUGGESTED || direction == RecipeQuery.Direction.DESCENDING ? 1 : -1;
            require(Integer.signum(RecipeQuery.compare(low, high, state)) == expected, "Metric ordering is global; Suggested is readiness-first");
            if (sort != RecipeQuery.Sort.SUGGESTED) {
                require(RecipeQuery.compare(unknown, high, state) > 0 && RecipeQuery.compare(high, unknown, state) < 0, "Unknown stays last in either direction");
                var tie = new RecipeQuery.Key(high.ready(), high.missing(), "Z", "aa", high.hunger(), high.saturation(), high.duration());
                require(RecipeQuery.compare(tie, high, state) < 0, "Stable IDs break ties without direction reversal");
            }
        }
        var forever = new RecipeQuery.Key(false, 1, "Forever", "f", 1, 1, Double.POSITIVE_INFINITY);
        for (var direction : RecipeQuery.Direction.values()) {
            var state = new RecipeQuery.State(false, RecipeQuery.Sort.DURATION, direction);
            require((RecipeQuery.compare(forever, high, state) > 0) == (direction == RecipeQuery.Direction.ASCENDING), "Infinity orders beyond finite duration");
            require(RecipeQuery.compare(forever, unknown, state) < 0, "Infinity is known, not unavailable");
        }
        var fewer = new RecipeQuery.Key(false, 1, "Later name", "b", 0, 0, 0);
        require(RecipeQuery.compare(fewer, low, RecipeQuery.State.DEFAULT) < 0, "Suggested compares missing types before names");
        require(!RecipeQuery.State.DEFAULT.hideFlex() && RecipeQuery.State.DEFAULT.sort() == RecipeQuery.Sort.SUGGESTED, "Session defaults");
        System.out.println(checks + " actual query-order assertions passed");
    }
}
