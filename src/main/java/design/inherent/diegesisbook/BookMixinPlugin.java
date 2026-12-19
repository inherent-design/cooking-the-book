package design.inherent.diegesisbook;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.security.MessageDigest;
import java.util.HexFormat;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

/** A private-implementation adaptation, never a blanket promise about later upstream betas. */
public final class BookMixinPlugin implements IMixinConfigPlugin {
    private boolean reviewed;
    @Override public void onLoad(String pkg) {
        // Complete reviewed implementation tuples, not a beta-number wildcard.
        // beta.28 changes only Book's keepPointed hover-clearing logic; Sheet/Entry/Leaf
        // instructions and all bridge method descriptors are unchanged after CP normalization.
        var implementations = List.of(Map.of(
            "Book", "cacc888a20bcca1b6ecaecef2e80475cf0dd62e4241ce97d20d6f326cb00e7f8",
            "Book$Sheet", "37823efbacbd6bb3422658aab004e8a05e6097e1661cefa76c81714a32f805ab",
            "Book$Entry", "6b36a7f1b3492d11236f0f5aedbace103351cc9546e6e593a37ec8d5ba6fad69",
            "Book$Leaf", "72ccbdefc8980e1b44a1ae0c4aa4641b66e5e20ce2f95fbce4de39b25b155231"), Map.of(
            "Book", "5172083f0057a7a100f44ddecdb0077901666a719f99c14e0be2f5d15316e665",
            "Book$Sheet", "961b50121ed382c2a1f328e9f953848f3231cad81ec6202c817bfc5a33d0cba8",
            "Book$Entry", "00edc32097fdfc3fe369581b5aee1b644e38d63094d6379b6a133d51165d1670",
            "Book$Leaf", "ef5e9882d805d0aae2c3d8f4796f5c935095559ff2a14d4a0bcd6a6586373181"));
        var actual = new java.util.HashMap<String, String>();
        for (String name : implementations.getFirst().keySet()) {
            try (var stream = getClass().getClassLoader().getResourceAsStream("com/pockyl/diegesis/api/client/book/" + name + ".class")) {
                if (stream != null) actual.put(name, HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(stream.readAllBytes())));
            } catch (Exception error) { /* Missing or unreadable is an unreviewed implementation. */ }
        }
        reviewed = implementations.stream().anyMatch(actual::equals);
        if (!reviewed) org.slf4j.LoggerFactory.getLogger(getClass()).warn("Diegesis book implementation is unreviewed. Cooking: The Book will use native book layout and toolbar controls; recipe storage and browsing remain available.");
    }
    @Override public boolean shouldApplyMixin(String target, String mixin) { return reviewed; }
    @Override public String getRefMapperConfig() { return null; }
    @Override public void acceptTargets(Set<String> own, Set<String> other) {}
    @Override public List<String> getMixins() { return null; }
    @Override public void preApply(String target, ClassNode node, String mixin, IMixinInfo info) {}
    @Override public void postApply(String target, ClassNode node, String mixin, IMixinInfo info) {}
}
