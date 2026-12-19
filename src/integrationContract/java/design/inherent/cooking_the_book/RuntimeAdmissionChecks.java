package design.inherent.cooking_the_book;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Metadata policy checks, including Maven's upper-family prerelease hole. */
public final class RuntimeAdmissionChecks {
    private static int checks;

    public static void main(String[] arguments) {
        var contracts = RuntimeAdmission.contracts();
        if (contracts.size() != 6) throw new AssertionError("Expected six mandatory contracts");
        for (var c : contracts) expect(c, c.baseline(), RuntimeAdmission.State.BASELINE_VERSION);
        var reform = find(contracts, "reform");
        try {
            var metadata = org.apache.maven.artifact.versioning.VersionRange.createFromVersionSpec("[0.9.0,0.10.0)");
            if (!metadata.containsVersion(new org.apache.maven.artifact.versioning.DefaultArtifactVersion("0.10.0-beta.1"))) {
                throw new AssertionError("Reassess the recorded Maven qualifier counterexample");
            }
            checks++;
        } catch (org.apache.maven.artifact.versioning.InvalidVersionSpecificationException failure) {
            throw new AssertionError(failure);
        }
        expect(reform, "0.9.0", RuntimeAdmission.State.BASELINE_VERSION);
        for (String value : List.of("0.9.1", "0.9.99")) expect(reform, value, RuntimeAdmission.State.COMPATIBLE_ATTEMPT);
        for (String value : List.of("0.4.2", "0.5.0", "0.6.0", "0.6.2", "0.7.0", "0.7.1", "0.8.0", "0.8.2", "0.10.0", "0.10.0-beta.1", "0.9.0-beta.1", "0.9.0-dev.1", "0.9.0-rc.1", "0.8.0-beta.1", "0.8.0-dev.3", "0.8.0-dev.4", "0.8.0-dev.5", "0.8.0-dev.6", "0.8.0-rc.1", "0.8.0-dev.7", "0.8.0-rc.2", "0.8.1-rc.1", "0.8.0-dev.04", "0.8.1-dev.4", "0.7.0-dev.23", "0.7.0-dev.24", "0.7.0-dev.26", "0.7.0-dev.25", "0.7.0-dev.34", "0.7.0-dev.40", "0.7.0-dev.41", "0.7.0-dev.42", "0.7.0-beta.1", "0.7.1-dev.1", "0.7.1-rc.1", "0.7.1+unknown", "0.7", "99.0.0", "0.07.0", " 0.7.0")) expect(reform, value, RuntimeAdmission.State.REFUSED);
        var cookery = find(contracts, "kaleidoscope_cookery");
        for (String value : List.of("1.7.1", "1.7.1-neoforge+mc1.21.1", "1.7.99-neoforge+mc1.21.1")) {
            expect(cookery, value, RuntimeAdmission.State.COMPATIBLE_ATTEMPT);
        }
        for (String value : List.of("1.6.9-neoforge+mc1.21.1", "1.8.0-neoforge+mc1.21.1", "1.8.0-beta.1", "1.7.1-beta.1-neoforge+mc1.21.1", "1.7.1-fabric+mc1.21.1", "1.7.1-neoforge+mc1.21.2", "1.7.1-other")) {
            expect(cookery, value, RuntimeAdmission.State.REFUSED);
        }
        var diegesis = find(contracts, "diegesis");
        for (String value : List.of("1.0.0-beta.20", "1.0.0-beta.20.99", "1.0.0-beta.21", "1.0.0-beta.22", "1.0.0-beta.22.99", "1.0.0", "1.0.0-rc.1", "1.0.1-beta.21", "1.1.0-beta.21", "2.0.0-beta.21", "1.0.0-beta.021", "1.0.0-beta.21.01", "1.0.0-beta.21-rc.1", "1.0.0-beta.21.preview", "1.0.0-beta.21+1.21.1-neoforge", " 1.0.0-beta.21", "1.0.0-beta.21.", "1.0.0-beta.-21")) {
            expect(diegesis, value, RuntimeAdmission.State.REFUSED);
        }
        for (String value : List.of("1.0.0-beta.23", "1.0.0-beta.23.0", "1.0.0-beta.23.1", "1.0.0-beta.24", "1.0.0-beta.25", "1.0.0-beta.26", "1.0.0-beta.100", "1.0.0-beta.99.2")) expect(diegesis, value, RuntimeAdmission.State.COMPATIBLE_ATTEMPT);
        var neo = find(contracts, "neoforge");
        expect(neo, "21.1.265", RuntimeAdmission.State.COMPATIBLE_ATTEMPT);
        expect(neo, "21.1.266", RuntimeAdmission.State.COMPATIBLE_ATTEMPT);
        for (String value : List.of("21.1.264", "21.2.0", "21.2.0-beta.1", "21.1.266-beta.1")) expect(neo, value, RuntimeAdmission.State.REFUSED);
        var fml = find(contracts, "fml");
        expect(fml, "4.0.46", RuntimeAdmission.State.COMPATIBLE_ATTEMPT);
        for (String value : List.of("3.0.0", "4.0.44", "5.0.0", "5.0.0-beta.1")) expect(fml, value, RuntimeAdmission.State.REFUSED);
        expect(find(contracts, "minecraft"), "1.21.2", RuntimeAdmission.State.REFUSED);
        expect(find(contracts, "minecraft"), "1.21.1-pre1", RuntimeAdmission.State.REFUSED);
        for (var c : contracts) expect(c, null, RuntimeAdmission.State.REFUSED);

        Map<String, String> installed = new HashMap<>();
        contracts.forEach(c -> installed.put(c.provider(), c.baseline()));
        installed.put("reform", "0.7.0-beta.1");
        installed.remove("diegesis");
        var decisions = RuntimeAdmission.inspect(contracts, installed);
        if (decisions.stream().filter(d -> !d.admitted()).count() != 2) throw new AssertionError("Mismatches were not aggregated");
        String report = RuntimeAdmission.refusal(decisions, "DEDICATED_SERVER");
        for (String part : List.of("reform", "0.7.0-beta.1", "diegesis", "<missing>", reform.baseline(), "DEDICATED_SERVER", "No Cooking: The Book book component", "restore the previous")) {
            if (!report.contains(part)) throw new AssertionError("Missing failure guidance: " + part);
        }
        checks += 2;
        System.out.println(checks + " runtime admission/refusal checks passed; synthetic versions do not qualify newer binaries.");
    }

    private static RuntimeAdmission.Contract find(List<RuntimeAdmission.Contract> contracts, String id) {
        return contracts.stream().filter(c -> c.provider().equals(id)).findFirst().orElseThrow();
    }

    private static void expect(RuntimeAdmission.Contract c, String version, RuntimeAdmission.State expected) {
        var actual = RuntimeAdmission.evaluate(c, version);
        if (actual.state() != expected) throw new AssertionError(c.provider() + " " + version + ": " + actual);
        checks++;
    }
}
