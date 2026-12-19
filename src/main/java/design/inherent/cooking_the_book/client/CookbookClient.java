package design.inherent.cooking_the_book.client;

import com.pockyl.diegesis.api.client.DiegesisClient;
import com.pockyl.diegesis.api.client.book.BookStyle;
import com.pockyl.diegesis.api.scene.Box;
import com.pockyl.diegesis.api.scene.CameraRig;
import com.pockyl.diegesis.api.scene.InventoryDrawer;
import com.pockyl.diegesis.api.scene.NodeDefinition;
import com.pockyl.diegesis.api.scene.SceneDefinition;
import com.pockyl.diegesis.api.scene.SlotBinding;
import com.pockyl.diegesis.api.scene.Transform;
import com.pockyl.diegesis.api.scene.Visual;
import net.minecraft.world.level.block.Blocks;
import design.inherent.cooking_the_book.Cookbook;
import design.inherent.reform.neoforge.client.NeoForgeClientRegistration;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import org.joml.Vector3f;

/** Physical-client entry only. Rendering and input remain on Diegesis's public scene/book interfaces. */
public final class CookbookClient {
    private static int registeredTilt = -1;
    public static void register(IEventBus bus, ModContainer mod) {
        CookbookPreferences.register(NeoForgeClientRegistration.of(bus, mod));
        bus.addListener((net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent event) ->
                event.registerReloadListener((net.minecraft.server.packs.resources.ResourceManagerReloadListener) resources -> { NutritionDisplay.reload(resources); CookbookSource.presentationEpoch++; design.inherent.diegesisbook.BookExtension.resourcesChanged(); }));
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.client.event.RecipesUpdatedEvent event) -> CookbookSource.recipeEpoch++);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.client.event.ClientTickEvent.Post event) -> refreshScene());
        bus.addListener((FMLClientSetupEvent event) -> event.enqueueWork(() -> {
            refreshScene();
            DiegesisClient.addBehavior(Cookbook.ID, CookbookBehavior::new);
            DiegesisClient.registerChildScreen(CookbookPreferences::isChildScreen);
        }));
    }
    /** Publish new definitions for future held sessions; never mutate the active scene or its animation. */
    private static void refreshScene() {
        int tilt = CookbookPreferences.current().map(design.inherent.cooking_the_book.CookbookSettings.Values::tilt).orElse(42);
        if (registeredTilt == tilt) return;
        var scene = SceneDefinition.builder().camera(CameraRig.HELD).workPlane(4)
                .inventoryDrawer(InventoryDrawer.DEFAULT)
                .node(NodeDefinition.builder(BookStyle.DEFAULT.node()).transform(Transform.at(8, 7, 8).withRotation(-tilt, 0, 0).withScale(1.25f))
                        .collider(new Box(new Vector3f(-10, 0, -6), new Vector3f(8, 1, 6))).build());
        for (int i = 0; i < Cookbook.SLOTS; i++) {
            // Held camera projects decreasing scene X from left to right; keep persistent indices in reading order.
            scene.node(NodeDefinition.builder("tray_" + i).at(-.8f + (Cookbook.SLOTS - 1 - i) * 2.2f, 5, 2.2f)
                    .slot(new SlotBinding(Cookbook.slot(i), SlotBinding.ItemDisplay.FLAT, 1.8f, java.util.Optional.empty(), SlotBinding.Counts.ALWAYS, true)).collider(new Box(new Vector3f(-1.1f, -.4f, -1.1f), new Vector3f(1.1f, 1, 1.1f))).tooltip("Tray slot " + (i + 1))
                    .child(NodeDefinition.builder("tray_" + i + "_pad").transform(new Transform(new Vector3f(0, -.4f, 0), new Vector3f(), new Vector3f(.14f, .02f, .14f)))
                            .visual(Visual.ofBlock(Blocks.SMOOTH_STONE.defaultBlockState())).notPickable().build()).build());
        }
        DiegesisClient.registerScene(Cookbook.ID, scene.build());
        registeredTilt = tilt;
    }
    private CookbookClient() {}
}
