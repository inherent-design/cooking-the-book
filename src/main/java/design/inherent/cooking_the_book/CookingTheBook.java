package design.inherent.cooking_the_book;

import com.mojang.logging.LogUtils;
import java.util.HashMap;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLLoader;

/** Entry point for the Cooking: The Book baseline. Gameplay registration follows the book design. */
@Mod(CookingTheBook.MOD_ID)
public final class CookingTheBook {
    public static final String MOD_ID = "cooking_the_book";

    public CookingTheBook(net.neoforged.bus.api.IEventBus modBus, net.neoforged.fml.ModContainer container) {
        var installed = new HashMap<String, String>();
        ModList.get().getMods().forEach(mod -> installed.put(mod.getModId(), mod.getVersion().toString()));
        installed.put("fml", FMLLoader.versionInfo().fmlVersion());
        var decisions = RuntimeAdmission.inspect(RuntimeAdmission.contracts(), installed);
        if (decisions.stream().anyMatch(d -> !d.admitted())) {
            throw new IllegalStateException(RuntimeAdmission.refusal(decisions, FMLLoader.getDist().name()));
        }
        decisions.forEach(d -> LogUtils.getLogger().info("Cooking: The Book dependency {} {}: {}. {}",
                d.contract().provider(), d.installed(), d.state(), d.reason()));
        Cookbook.register(modBus);
        if (net.neoforged.fml.loading.FMLEnvironment.dist == net.neoforged.api.distmarker.Dist.CLIENT) {
            design.inherent.cooking_the_book.client.CookbookClient.register(modBus, container);
        }
        LogUtils.getLogger().info("Cooking: The Book loaded; cookbook registration admitted.");
    }
}
