package design.inherent.cooking_the_book.client;

import com.pockyl.diegesis.api.client.DiegesisClient;
import com.pockyl.diegesis.api.client.book.BookStyle;
import com.pockyl.diegesis.api.scene.Box;
import com.pockyl.diegesis.api.scene.CameraRig;
import com.pockyl.diegesis.api.scene.InventoryDrawer;
import com.pockyl.diegesis.api.scene.NodeDefinition;
import com.pockyl.diegesis.api.scene.SceneDefinition;
import com.pockyl.diegesis.api.scene.Transform;
import com.pockyl.diegesis.api.scene.SlotBinding;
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
    private static final float STANDARD_BOOK_SCALE = .918f;
    private static final float STANDARD_TRAY_SCALE = .40106304f;
    // Scene calibration origin, separate from the authored default gap in CookbookSettings.
    private static final int TRAY_GAP_REFERENCE = 6;
    private static final float TRAY_DEPTH_REFERENCE = .2864736f;
    private record ViewShape(int tilt,int bookScale,int trayScale,int trayGap) {}
    private static ViewShape registeredShape;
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
        var values=CookbookPreferences.current().orElse(design.inherent.cooking_the_book.CookbookSettings.SCHEMA.defaults());
        var shape=new ViewShape(values.tilt(),values.bookScale(),values.trayScale(),values.trayGap());
        if(shape.equals(registeredShape))return;
        int tilt=shape.tilt();
        float bookScale=STANDARD_BOOK_SCALE*shape.bookScale()/100f;
        float trayWorldScale=STANDARD_TRAY_SCALE*shape.trayScale()/100f;
        var scene = SceneDefinition.builder().camera(bookCamera()).workPlane(4).inventoryDrawer(clickDrawer());
        var bookNode=NodeDefinition.builder(BookStyle.DEFAULT.node())
                .transform(Transform.at(8,7,8).withRotation(-tilt,0,0).withScale(bookScale))
                .collider(new Box(new Vector3f(-10,0,-6),new Vector3f(8,1,6)));
        // Anchor at the cover's front edge, then keep the tray's world size independent of book size.
        float trayScale=trayWorldScale/bookScale;
        var coverFront=new Vector3f(0,0,-3.6f*bookScale).rotateX((float)Math.toRadians(-tilt));
        float gapShift=(shape.trayGap()-TRAY_GAP_REFERENCE)*.03f;
        float trayDepthChange=trayWorldScale-TRAY_DEPTH_REFERENCE;
        var trayOffset=coverFront.add(0,.671088f-gapShift*.848f+.08f*trayDepthChange,
                -1.165848f-gapShift*.53f-1.12f*trayDepthChange)
                .rotateX((float)Math.toRadians(tilt)).div(bookScale);
        // Native block visuals are 16 units wide; leave one page unit between pad edges.
        float trayPitch=16*.14f*trayScale+.06f;
        for(int i=0;i<Cookbook.SLOTS;i++) {
            var position=new Vector3f(trayOffset).add((4-i)*trayPitch,0,0);
            // Keep each pad and its original native item binding together.
            var padPosition=new Vector3f(0,-.4f*trayScale,0).rotateX((float)Math.toRadians(tilt)).add(position);
            bookNode.child(NodeDefinition.builder("tray_"+i+"_pad")
                    .transform(new Transform(padPosition,new Vector3f(tilt,0,0),new Vector3f(.14f*trayScale,.02f*trayScale,.14f*trayScale)))
                    .visual(Visual.ofBlock(Blocks.SMOOTH_STONE.defaultBlockState())).notPickable().build());
            bookNode.child(NodeDefinition.builder("tray_"+i).transform(new Transform(position,new Vector3f(tilt,0,0),new Vector3f(1)))
                    .slot(new SlotBinding(Cookbook.slot(i),SlotBinding.ItemDisplay.FLAT,1.8f*trayScale,java.util.Optional.empty(),SlotBinding.Counts.ALWAYS,true))
                    .collider(new Box(new Vector3f(-1.1f*trayScale,-.4f*trayScale,-1.1f*trayScale),new Vector3f(1.1f*trayScale,trayScale,1.1f*trayScale)))
                    .tooltip("Tray slot "+(i+1)).build());
        }
        scene.node(bookNode.build());
        DiegesisClient.registerScene(Cookbook.ID, scene.build());
        registeredShape = shape;
    }
    private static InventoryDrawer clickDrawer() {
        var d = InventoryDrawer.DEFAULT;
        // Disable hover dwell; the original explicit tab/pin still opens the drawer.
        return new InventoryDrawer(d.side(),d.align(),d.icon(),d.iconTexture(),0,Float.POSITIVE_INFINITY,d.closeDelay(),
                d.slideTime(),d.margin(),d.style(),d.background(),d.slotColor(),d.alwaysOpen(),d.compact(),
                d.carrySize(),d.layout(),d.emptySlot(),d.extraRows());
    }
    private static CameraRig bookCamera() {
        var rig = CameraRig.HELD;
        return new CameraRig(rig.position(), new Vector3f(rig.target()).add(0,.5f,0), 42, rig.transition(), rig.inventory(), rig.glances(),
                rig.seats(), rig.neighbors(), rig.keepWidth(), rig.interactiveAt(), rig.heldFrom(), rig.orbit(), rig.backdrop());
    }
    private CookbookClient() {}
}
