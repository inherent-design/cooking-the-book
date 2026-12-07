package design.inherent.cooking_the_book;

import com.pockyl.diegesis.api.state.SlotRef;
import com.pockyl.diegesis.api.station.StationContext;
import com.pockyl.diegesis.api.station.StationLogic;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Server commands use only the active station; no direct held-stack persistence writer. */
public final class CookbookLogic implements StationLogic {
    public static final String SOURCE = "source";
    public static final String REVISION = "revision";
    public static final String FAVORITES = "favorites";

    @Override public void onOpen(StationContext context, Player player) {
        CompoundTag data = context.state().data();
        if (!data.contains(SOURCE, Tag.TAG_STRING) || !List.of("auto", "all", "tray").contains(data.getString(SOURCE))) data.putString(SOURCE, "auto");
        if (!data.hasUUID("book_id")) data.putUUID("book_id", java.util.UUID.randomUUID());
        context.state().setData(data);
    }

    @Override public void onSlotChanged(StationContext context, SlotRef slot) {
        if (!slot.group().equals(Cookbook.TRAY)) return;
        changed(context, context.state().data());
    }

    @Override public void onCustomAction(StationContext context, Player player, String action, CompoundTag request) {
        if (context.isClientSide() || context.heldHand().isEmpty() || context.level() != player.level()
                || !context.users().contains(player) || !context.heldStack().is(Cookbook.ITEM)
                || player.getItemInHand(context.heldHand().get()) != context.heldStack()) return;
        CompoundTag data = context.state().data();
        if (!request.contains(REVISION, Tag.TAG_LONG) || request.getLong(REVISION) != data.getLong(REVISION)) {
            result(context, "stale", "The book changed. Review the current tray before trying again."); return;
        }
        switch (action) {
            case "source_auto", "source_all", "source_tray" -> { data.putString(SOURCE, action.substring("source_".length())); changed(context, data); }
            case "favorite" -> {
                String id = request.getString("recipe"); ResourceLocation key = ResourceLocation.tryParse(id);
                if (id.length() > 256 || key == null) { result(context, "invalid_recipe", "That recipe reference is invalid."); return; }
                List<String> favorites = new ArrayList<>(favorites(data));
                if (favorites.contains(id)) favorites.remove(id);
                else {
                    var recipe = context.level().getRecipeManager().byKey(key);
                    if (recipe.isEmpty() || !RecipeCatalog.isCookery(recipe.get().value())) { result(context, "missing_recipe", "That Cookery recipe is no longer available."); return; }
                    if (favorites.size() >= 512) { result(context, "favorites_full", "Remove a favorite before adding another."); return; }
                    favorites.add(id);
                }
                ListTag list = new ListTag(); favorites.forEach(value -> list.add(StringTag.valueOf(value))); data.put(FAVORITES, list); changed(context, data);
            }
            case "return_all" -> returnAll(context, player);
            default -> result(context, "unknown_action", "That book action is not available.");
        }
    }

    public static List<String> favorites(CompoundTag data) {
        return data.getList(FAVORITES, Tag.TAG_STRING).stream().limit(512).map(Tag::getAsString).toList();
    }

    public static String sourceMode(CompoundTag data) {
        String mode = data.getString(SOURCE);
        return List.of("all", "tray").contains(mode) ? mode : "auto";
    }

    public static boolean usesTrayOnly(com.pockyl.diegesis.api.state.StationState state) {
        String mode = sourceMode(state.data());
        return mode.equals("tray") || mode.equals("auto") && java.util.Arrays.stream(state.getItems(Cookbook.TRAY)).anyMatch(stack -> !stack.isEmpty());
    }

    private static void returnAll(StationContext context, Player player) {
        var inventory = player.getInventory(); List<ItemStack> planned = new ArrayList<>();
        for (int i = 0; i < 36; i++) planned.add(inventory.getItem(i).copy());
        int held = context.heldHand().get() == net.minecraft.world.InteractionHand.MAIN_HAND ? inventory.selected : -1;
        for (int slot = 0; slot < Cookbook.SLOTS; slot++) {
            ItemStack remaining = context.state().getItem(Cookbook.slot(slot)).copy();
            for (int i = 0; i < 36 && !remaining.isEmpty(); i++) {
                ItemStack target = planned.get(i); if (i == held || target.isEmpty() || !ItemStack.isSameItemSameComponents(target, remaining)) continue;
                int count = Math.min(remaining.getCount(), Math.max(0, Math.min(target.getMaxStackSize(), inventory.getMaxStackSize()) - target.getCount())); target.grow(count); remaining.shrink(count);
            }
            for (int i = 0; i < 36 && !remaining.isEmpty(); i++) if (i != held && planned.get(i).isEmpty()) {
                int count = Math.min(remaining.getCount(), Math.min(remaining.getMaxStackSize(), inventory.getMaxStackSize())); planned.set(i, remaining.copyWithCount(count)); remaining.shrink(count);
            }
            if (!remaining.isEmpty()) { result(context, "inventory_full", "Not enough inventory space. Free space or return fewer items; the tray was kept."); return; }
        }
        // Admission and the complete capacity plan precede all writes on the server thread.
        for (int i = 0; i < 36; i++) if (i != held && !ItemStack.matches(inventory.getItem(i), planned.get(i))) inventory.setItem(i, planned.get(i));
        for (int i = 0; i < Cookbook.SLOTS; i++) context.state().setItem(Cookbook.slot(i), ItemStack.EMPTY);
        inventory.setChanged(); changed(context, context.state().data()); result(context, "returned", "Tray items returned to inventory.");
    }

    private static void changed(StationContext context, CompoundTag data) { data.putLong(REVISION, data.getLong(REVISION) + 1); data.remove("result"); data.remove("message"); context.state().setData(data); }
    private static void result(StationContext context, String code, String message) { CompoundTag data = context.state().data(); data.putString("result", code); data.putString("message", message); context.state().setData(data); }
}
