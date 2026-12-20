package design.inherent.cooking_the_book.nativetest;

import com.pockyl.diegesis.api.client.DiegesisClient;
import design.inherent.cooking_the_book.Cookbook;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/** One-shot opening of the existing held book for a user review. No inventory setup, observer, or timer. */
@EventBusSubscriber(modid="cooking_the_book_tests", value=Dist.CLIENT)
public final class NativeBookReview {
    private static boolean opened;
    @SubscribeEvent public static void tick(ClientTickEvent.Post event) {
        if (opened || !Boolean.getBoolean("cookingthebook.reviewBook")) return;
        var mc=Minecraft.getInstance();
        if (mc.level==null || mc.player==null || mc.screen!=null || !mc.player.getMainHandItem().is(Cookbook.ITEM)) return;
        try {
            if (!mc.gameDirectory.toPath().toRealPath().equals(java.nio.file.Path.of(System.getProperty("cookingthebook.fixtureRoot")).toRealPath())) throw new IllegalStateException("Wrong review world path");
            opened=DiegesisClient.openHeld(InteractionHand.MAIN_HAND);
            if (opened) org.slf4j.LoggerFactory.getLogger(NativeBookReview.class).info("Hands-on book review opened; native PID {}; runtime {}", ProcessHandle.current().pid(), Cookbook.class.getProtectionDomain().getCodeSource().getLocation());
        } catch (java.io.IOException e) { throw new IllegalStateException("Review path unavailable",e); }
    }
}
