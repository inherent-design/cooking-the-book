package design.inherent.cooking_the_book.client;

/** Local browsing choices and deterministic, per-serving ranking. No storage or game writes. */
public final class RecipeQuery {
    public enum Sort { SUGGESTED, HUNGER, SATURATION, COMBINED, DURATION;
        public String key() { return name().toLowerCase(java.util.Locale.ROOT); }
    }
    public enum Direction { ASCENDING, DESCENDING }
    public record State(boolean hideFlex, Sort sort, Direction direction) {
        public static final State DEFAULT = new State(false, Sort.SUGGESTED, Direction.ASCENDING);
        public State { java.util.Objects.requireNonNull(sort); java.util.Objects.requireNonNull(direction); }
    }
    public record Key(boolean ready, int missing, String name, String id, double hunger, double saturation, double duration) {
        double metric(Sort sort) { return switch (sort) {
            case HUNGER -> hunger;
            case SATURATION -> saturation;
            case COMBINED -> hunger + saturation;
            case DURATION -> duration;
            case SUGGESTED -> Double.NaN;
        }; }
    }
    public static int compare(Key a, Key b, State state) {
        int compared;
        if (state.sort() == Sort.SUGGESTED) {
            compared = Boolean.compare(!a.ready(), !b.ready());
            if (compared == 0) compared = Integer.compare(a.missing(), b.missing());
        } else {
            double av = a.metric(state.sort()), bv = b.metric(state.sort());
            boolean au = Double.isNaN(av), bu = Double.isNaN(bv);
            // Unknown values remain last in BOTH directions. Only the known metric reverses.
            compared = au || bu ? Boolean.compare(au, bu)
                    : state.direction() == Direction.ASCENDING ? Double.compare(av, bv) : Double.compare(bv, av);
        }
        if (compared == 0) compared = a.name().compareTo(b.name());
        return compared == 0 ? a.id().compareTo(b.id()) : compared;
    }
    private RecipeQuery() {}
}
