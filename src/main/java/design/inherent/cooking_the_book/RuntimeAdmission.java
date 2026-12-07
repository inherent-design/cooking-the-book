package design.inherent.cooking_the_book;

import java.io.IOException;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.regex.Pattern;

/** Metadata-only selection for this mod's mandatory components, before any owned registration. */
final class RuntimeAdmission {
    private static final Pattern STABLE = Pattern.compile("(0|[1-9][0-9]*)\\.(0|[1-9][0-9]*)\\.(0|[1-9][0-9]*)");
    private static final Pattern DIEGESIS_BETA = Pattern.compile("1\\.0\\.0-beta\\.((?:0|[1-9][0-9]*)(?:\\.(?:0|[1-9][0-9]*))*)");
    private static final String COOKERY_SUFFIX = "-neoforge+mc1.21.1";

    public record Contract(String provider, String kind, String baseline, String minimum, String ceiling, List<String> reviewedDevelopment) {
        public Contract { reviewedDevelopment = List.copyOf(reviewedDevelopment); }
        public String window() {
            if (kind.equals("diegesis-beta")) return minimum + " and later numeric 1.0.0 betas, before final " + ceiling;
            return (kind.equals("exact") ? "[" + minimum + "]" : "[" + minimum + "," + ceiling + ") stable")
                    + (reviewedDevelopment.isEmpty() ? "" : "; reviewed candidate " + String.join(", ", reviewedDevelopment));
        }
    }

    public enum State { BASELINE_VERSION, COMPATIBLE_ATTEMPT, REFUSED }

    public record Decision(Contract contract, String installed, State state, String reason) {
        public boolean admitted() { return state != State.REFUSED; }
    }

    public static List<Contract> contracts() {
        Properties values = new Properties();
        try (var input = RuntimeAdmission.class.getResourceAsStream("/META-INF/cooking-the-book-dependencies.properties")) {
            if (input == null) throw new IllegalStateException("Cooking: The Book dependency contracts are missing; reinstall its original JAR.");
            values.load(input);
        } catch (IOException failure) {
            throw new IllegalStateException("Cooking: The Book could not read its dependency contracts; reinstall its original JAR.", failure);
        }
        List<Contract> result = new ArrayList<>();
        for (String id : required(values, "providers").split(",")) {
            String reviewed = values.getProperty(id + ".reviewedDevelopment", "");
            result.add(new Contract(id, required(values, id + ".kind"), required(values, id + ".baseline"),
                    required(values, id + ".minimum"), values.getProperty(id + ".ceiling", ""), reviewed.isBlank() ? List.of() : List.of(reviewed.split(","))));
        }
        return List.copyOf(result);
    }

    private static String required(Properties p, String key) {
        String value = p.getProperty(key);
        if (value == null || value.isBlank()) throw new IllegalStateException("Incomplete Cooking: The Book dependency contract: " + key);
        return value;
    }

    public static Decision evaluate(Contract c, String raw) {
        if (raw == null || raw.isBlank()) return new Decision(c, raw, State.REFUSED, "Required provider is missing.");
        if (c.reviewedDevelopment().contains(raw)) return accepted(c, raw);
        if (c.kind().equals("exact")) {
            return raw.equals(c.minimum())
                    ? accepted(c, raw)
                    : new Decision(c, raw, State.REFUSED, "This game/beta contract admits only the exact declared version.");
        }
        if (c.kind().equals("diegesis-beta")) {
            var floor = beta(c.minimum());
            if (floor == null || !c.ceiling().equals("1.0.0")) throw new IllegalStateException("Malformed Diegesis beta contract");
            var value = beta(raw);
            if (value == null) return new Decision(c, raw, State.REFUSED,
                    "Use a numeric 1.0.0-beta version; final releases, RCs, unknown qualifiers and game/loader suffixes are outside this policy.");
            for (int i = 0; i < Math.max(value.size(), floor.size()); i++) {
                int order = (i < value.size() ? value.get(i) : BigInteger.ZERO).compareTo(i < floor.size() ? floor.get(i) : BigInteger.ZERO);
                if (order < 0) return new Decision(c, raw, State.REFUSED, "Installed beta precedes the held-book API floor.");
                if (order > 0) return accepted(c, raw);
            }
            return accepted(c, raw);
        }
        String version = raw;
        if (c.kind().equals("cookery-neoforge") && raw.endsWith(COOKERY_SUFFIX)) {
            version = raw.substring(0, raw.length() - COOKERY_SUFFIX.length());
        } else if (!c.kind().equals("stable") && !c.kind().equals("cookery-neoforge")) {
            return new Decision(c, raw, State.REFUSED, "Unknown admission contract; no component was selected.");
        }
        int[] value = stable(version), floor = stable(c.minimum()), ceiling = stable(c.ceiling());
        if (floor == null || ceiling == null) throw new IllegalStateException("Malformed Cooking: The Book runtime bounds for " + c.provider());
        if (value == null) return new Decision(c, raw, State.REFUSED,
                "A stable three-part version is required; unknown, prerelease, and wrong game/loader suffixes are not admitted.");
        if (compare(value, floor) < 0 || compare(value, ceiling) >= 0) {
            return new Decision(c, raw, State.REFUSED, "Installed version is outside the bounded API family.");
        }
        return accepted(c, raw);
    }

    private static Decision accepted(Contract c, String raw) {
        return new Decision(c, raw, raw.equals(c.baseline()) ? State.BASELINE_VERSION : State.COMPATIBLE_ATTEMPT,
                raw.equals(c.baseline())
                        ? "Version matches the build baseline; installed bytes and native behavior are not thereby verified."
                        : "Admitted compatibility attempt; this installed version has not been qualified by the build pin.");
    }

    private static List<BigInteger> beta(String value) {
        if (value == null || value.length() > 128) return null;
        var match = DIEGESIS_BETA.matcher(value);
        if (!match.matches()) return null;
        return java.util.Arrays.stream(match.group(1).split("\\.")).map(BigInteger::new).toList();
    }

    private static int[] stable(String value) {
        if (value == null || value.length() > 48) return null;
        var match = STABLE.matcher(value);
        if (!match.matches()) return null;
        try {
            return new int[] {Integer.parseInt(match.group(1)), Integer.parseInt(match.group(2)), Integer.parseInt(match.group(3))};
        } catch (NumberFormatException unsupported) {
            return null;
        }
    }

    private static int compare(int[] a, int[] b) {
        for (int i = 0; i < 3; i++) {
            int result = Integer.compare(a[i], b[i]);
            if (result != 0) return result;
        }
        return 0;
    }

    public static List<Decision> inspect(List<Contract> contracts, Map<String, String> installed) {
        return contracts.stream().map(c -> evaluate(c, installed.get(c.provider()))).toList();
    }

    public static String refusal(List<Decision> decisions, String side) {
        StringBuilder text = new StringBuilder("Cooking: The Book cannot start on " + side + ": required dependency contracts failed.");
        for (Decision d : decisions) {
            if (!d.admitted()) {
                text.append("\n- ").append(d.contract().provider()).append(" installed ")
                        .append(d.installed() == null ? "<missing>" : d.installed())
                        .append("; expected ").append(d.contract().window()).append("; build baseline ")
                        .append(d.contract().baseline()).append(". ").append(d.reason());
            }
        }
        return text.append("\nNo Cooking: The Book book component was activated. Install the matching NeoForge 1.21.1 providers within the declared contracts (Diegesis numeric 1.0.0 beta.21 or later; match the selected client/server build), or restore the previous complete compatible tuple before the next launch. Keep game/loader libraries and saved data intact. Nothing was updated, disabled, or retried automatically.").toString();
    }

    private RuntimeAdmission() {}
}
