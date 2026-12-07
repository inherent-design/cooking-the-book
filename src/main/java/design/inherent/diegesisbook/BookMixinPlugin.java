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
        Map<String, String> hashes = Map.of(
            "Book", "082fcbc1b32ad60ff5c4e33d471a13a2b95ca55542b7a9b360c439c8f7a34eca",
            "Book$Sheet", "0d5314f911c935519c2ab75ed53faa77cee25b7c79345159f008f26eedd4d0e0",
            "Book$Entry", "6b36a7f1b3492d11236f0f5aedbace103351cc9546e6e593a37ec8d5ba6fad69",
            "Book$Leaf", "72ccbdefc8980e1b44a1ae0c4aa4641b66e5e20ce2f95fbce4de39b25b155231");
        reviewed = true;
        for (var row : hashes.entrySet()) {
            try (var stream = getClass().getClassLoader().getResourceAsStream("com/pockyl/diegesis/api/client/book/" + row.getKey() + ".class")) {
                reviewed &= stream != null && HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(stream.readAllBytes())).equals(row.getValue());
            } catch (Exception error) { reviewed = false; }
        }
        if (!reviewed) org.slf4j.LoggerFactory.getLogger(getClass()).warn("Diegesis book implementation is unreviewed. Cooking: The Book will use native book layout and toolbar controls; recipe storage and browsing remain available.");
    }
    @Override public boolean shouldApplyMixin(String target, String mixin) { return reviewed; }
    @Override public String getRefMapperConfig() { return null; }
    @Override public void acceptTargets(Set<String> own, Set<String> other) {}
    @Override public List<String> getMixins() { return null; }
    @Override public void preApply(String target, ClassNode node, String mixin, IMixinInfo info) {}
    @Override public void postApply(String target, ClassNode node, String mixin, IMixinInfo info) {}
}
