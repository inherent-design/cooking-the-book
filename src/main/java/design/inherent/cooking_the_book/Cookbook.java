package design.inherent.cooking_the_book;

import com.pockyl.diegesis.api.Diegesis;
import com.pockyl.diegesis.api.state.SlotRef;
import com.pockyl.diegesis.api.state.SlotRules;
import com.pockyl.diegesis.api.state.StationSchema;
import com.pockyl.diegesis.api.station.StationType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/** One unstackable held station; Diegesis owns its transport and stack persistence. */
public final class Cookbook {
    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(CookingTheBook.MOD_ID, "cookbook");
    public static final String TRAY = "tray";
    public static final int SLOTS = 9;
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(CookingTheBook.MOD_ID);
    public static final DeferredItem<Item> ITEM = ITEMS.registerSimpleItem("cookbook", new Item.Properties().stacksTo(1));
    private static StationType station;

    static void register(IEventBus bus) {
        ITEMS.register(bus);
        bus.addListener((FMLCommonSetupEvent event) -> event.enqueueWork(() -> {
            station = Diegesis.station(ID).heldItem(ITEM)
                    .schema(StationSchema.builder().slots(TRAY, SLOTS, SlotRules.DEFAULT.kept().accepts(stack -> !stack.is(ITEM))).build())
                    .scene(ID).logic(context -> new CookbookLogic()).register();
        }));
    }

    public static StationType station() {
        if (station == null) throw new IllegalStateException("Cookbook station is not registered yet");
        return station;
    }

    public static SlotRef slot(int index) { return SlotRef.of(TRAY, index); }
    private Cookbook() {}
}
