package design.inherent.cooking_the_book;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Pattern;
import org.apache.maven.artifact.versioning.DefaultArtifactVersion;
import org.apache.maven.artifact.versioning.VersionRange;

/** Exercise loader-style Maven ranges against real advertised versions and family boundaries. */
public final class DependencyAdmission {
    private static int checks;
    public static void main(String[] arguments) throws Exception {
        String metadata = Files.readString(Path.of(arguments[0]));
        check(metadata, "minecraft", "1.21.1", true);
        check(metadata, "minecraft", "1.21", false);
        check(metadata, "minecraft", "1.21.2", false);
        check(metadata, "neoforge", "21.1.265", true);
        check(metadata, "neoforge", "21.1.266", true);
        check(metadata, "neoforge", "21.1.264", false);
        check(metadata, "neoforge", "21.2.0", false);
        check(metadata, "kaleidoscope_cookery", "1.7.0-neoforge+mc1.21.1", true);
        check(metadata, "kaleidoscope_cookery", "1.7.1", true);
        check(metadata, "kaleidoscope_cookery", "1.6.0-neoforge+mc1.21.1", false);
        check(metadata, "kaleidoscope_cookery", "1.8.0", false);
        check(metadata, "diegesis", "1.0.0-beta.23", true);
        check(metadata, "diegesis", "1.0.0-beta.21", false);
        check(metadata, "diegesis", "1.0.0-beta.22", false);
        check(metadata, "diegesis", "1.0.0-beta.20", false);
        check(metadata, "diegesis", "1.0.0-beta.24", true);
        check(metadata, "diegesis", "1.0.0-beta.23.1", true);
        check(metadata, "diegesis", "1.0.0", false);
        // Coarse Maven admission is deliberately narrower at the lower family and remains broader than our qualifier guard.
        check(metadata, "reform", "0.8.0-rc.1", false);
        check(metadata, "reform", "0.8.0-rc.2", false);
        check(metadata, "reform", "0.8.0-dev.4", true);
        check(metadata, "reform", "0.8.0-dev.6", true);
        check(metadata, "reform", "0.9.0-beta.1", true);
        check(metadata, "reform", "0.7.0", false);
        check(metadata, "reform", "0.8.1", true);
        check(metadata, "reform", "0.6.2", false);
        check(metadata, "reform", "0.6.0", false);
        check(metadata, "reform", "0.8.0-beta.1", false);
        check(metadata, "reform", "0.8.0", true);
        check(metadata, "reform", "0.9.0", false);
        System.out.println(checks + " dependency admission checks passed; this is not native compatibility proof.");
    }

    private static void check(String metadata, String mod, String version, boolean expected) throws Exception {
        var matcher = Pattern.compile("modId=\"" + Pattern.quote(mod)
                + "\"\\s+type=\"required\"\\s+versionRange=\"([^\"]+)\"").matcher(metadata);
        if (!matcher.find()) throw new AssertionError("Missing required dependency range: " + mod);
        boolean admitted = VersionRange.createFromVersionSpec(matcher.group(1))
                .containsVersion(new DefaultArtifactVersion(version));
        if (admitted != expected) throw new AssertionError(mod + " " + version + ": unexpected admission " + admitted);
        checks++;
    }
}
