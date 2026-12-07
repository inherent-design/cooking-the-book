package design.inherent.cooking_the_book.nativetest;

import com.pockyl.diegesis.api.client.StationView;
import com.pockyl.diegesis.api.client.book.Book;
import com.pockyl.diegesis.api.client.book.BookPage;
import com.pockyl.diegesis.api.client.book.BookSource;
import com.pockyl.diegesis.api.client.book.BookStyle;
import design.inherent.cooking_the_book.CookbookLogic;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.LevelResource;

/** Actual reload/synchronization, with one exact resource filtered only in the owned fixture. */
final class NativeReloadJourney {
    private static final String RECIPE = "kaleidoscope_cookery:flex_pot/egg_fried_rice";
    private static int phase, wait;
    private static CompoundTag before;
    private static Set<String> recipesBefore;
    private static List<String> packsBefore;
    private static Path pack;
    private static CompletableFuture<Void> operation;
    private static final List<Map<String,Object>> observations = new ArrayList<>();

    static boolean tick(StationView view, Map<String,Object> report) throws Exception {
        var mc = Minecraft.getInstance(); report.put("reloadPhase",phase); report.put("observations",observations);
        if (++wait < 15) return false;
        if (phase == 0) {
            require(!CookbookLogic.usesTrayOnly(view.state()),"Original inventory source");
            require(selected(view).equals(RECIPE),"Actual first selected recipe is the reviewed flex control");
            before=view.state().data(); recipesBefore=recipeIds(); report.put("originalRecipeCount",recipesBefore.size());
            NativeCookbookJourney.button("Favorite"); next("native_favorite_requested");
        } else if (phase == 1) {
            if (!CookbookLogic.favorites(view.state().data()).equals(List.of(RECIPE))) return false;
            NativeCookbookJourney.button("Show favorites"); next("native_favorites_view_requested");
        } else if (phase == 2) {
            require(pages(view).size()==1 && pages(view).getFirst().key().equals(RECIPE),"Original exact favorite is displayed");
            operation=new CompletableFuture<>();
            mc.getSingleplayerServer().execute(() -> installFilter(mc.getSingleplayerServer(),operation));
            next("original_server_reload_requested");
        } else if (phase == 3) {
            if (!operation.isDone()) return false; operation.join();
            if (recipeIds().contains(RECIPE)) return false;
            var expected=new HashSet<>(recipesBefore); expected.remove(RECIPE);
            require(recipeIds().equals(expected),"Actual synchronized recipes lost only the exact filtered recipe");
            var page=pages(view); if(page.size()!=1 || !page.getFirst().result().is(Items.BARRIER)) return false;
            require(page.getFirst().key().equals(RECIPE) && selected(view).equals(RECIPE),"Unavailable favorite retains exact original identity");
            require(CookbookLogic.favorites(view.state().data()).equals(List.of(RECIPE)),"Reload does not silently delete the favorite");
            screenshot("unavailable.png"); report.put("filteredRecipeCount",recipeIds().size()); report.put("temporaryPack",pack.toString());report.put("originalPacks",packsBefore);
            NativeCookbookJourney.button("Remove favorite"); next("native_unavailable_favorite_removal_requested");
        } else if (phase == 4) {
            if (!CookbookLogic.favorites(view.state().data()).isEmpty()) return false;
            if (!pages(view).getFirst().key().equals("cooking_the_book:no_matches")) return false;
            require(pages(view).getFirst().result().getHoverName().getString().equals("No favorites"),"Native empty favorites guidance replaces stale recipe");
            screenshot("removed.png"); operation=new CompletableFuture<>();
            mc.getSingleplayerServer().execute(() -> mc.getSingleplayerServer().reloadResources(packsBefore)
                    .whenComplete((ignored,error) -> finish(operation,error)));
            next("original_pack_selection_restore_requested");
        } else if (phase == 5) {
            if (!operation.isDone()) return false; operation.join();
            if (!recipeIds().equals(recipesBefore)) return false;
            NativeCookbookJourney.button("Show suggestions"); next("native_suggestions_restore_requested");
        } else if (phase == 6) {
            if (pages(view).stream().noneMatch(p -> p.key().equals(RECIPE))) return false;
            require(selected(view).equals(RECIPE),"Original suggestion returns after real reload and native view switch");
            require(view.state().data().getUUID("book_id").equals(before.getUUID("book_id"))
                    && view.state().data().getString(CookbookLogic.SOURCE).equals(before.getString(CookbookLogic.SOURCE)),"Reload/removal preserves original book and explicit source");
            var inv=mc.player.getInventory();require(inv.getItem(1).is(Items.EGG)&&inv.getItem(1).getCount()==5
                    && inv.getItem(2).getCount()==3 && inv.getItem(3).is(Items.BOWL)&&inv.getItem(3).getCount()==2
                    && mc.player.inventoryMenu.getCarried().isEmpty(),"Recipe reload and favorite actions do not move or consume fixture stock");
            operation=new CompletableFuture<>();mc.getSingleplayerServer().execute(() -> removeFilter(mc.getSingleplayerServer(),operation));
            next("disabled_temporary_pack_removal_requested");
        } else if (phase == 7) {
            if (!operation.isDone()) return false; operation.join();
            require(!Files.exists(pack),"Exact temporary pack removed after original selection restored");
            report.put("restoredRecipeCount",recipeIds().size()); report.put("temporaryPackRemoved",true);report.put("reloadPassed",true);
            next("native_reload_and_favorite_reconciliation_complete");return true;
        }
        return false;
    }
    private static void installFilter(MinecraftServer server, CompletableFuture<Void> completion) {
        try {
            Path world=server.getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize();
            Path expected=Path.of(System.getProperty("cookingthebook.fixtureRoot"),"saves","world").toAbsolutePath().normalize();
            require(world.equals(expected),"Exact owned fixture world required for reload control");
            packsBefore=server.getPackRepository().getSelectedPacks().stream().map(Pack::getId).toList();
            pack=server.getWorldPath(LevelResource.DATAPACK_DIR).resolve("cooking_the_book_reload_"+UUID.randomUUID());
            Files.createDirectories(pack.getParent()); Files.createDirectory(pack);
            String metadata="{\"pack\":{\"pack_format\":48,\"description\":\"Cooking: The Book owned reload control\"},\"filter\":{\"block\":[{\"namespace\":\"kaleidoscope_cookery\",\"path\":\"recipe/flex_pot/egg_fried_rice\\\\.json\"}]}}";
            Files.writeString(pack.resolve("pack.mcmeta"),metadata);server.getPackRepository().reload();
            String id="file/"+pack.getFileName();require(server.getPackRepository().getAvailableIds().contains(id),"Actual server discovered exact filter pack");
            List<String> selected=new ArrayList<>(packsBefore);selected.add(id);
            server.reloadResources(selected).whenComplete((ignored,error) -> finish(completion,error));
        } catch(Throwable error) { completion.completeExceptionally(error); }
    }
    private static void removeFilter(MinecraftServer server, CompletableFuture<Void> completion) {
        try {
            require(server.getPackRepository().getSelectedPacks().stream().map(Pack::getId).toList().equals(packsBefore),"Exact original pack selection restored before removing test file");
            try(var files=Files.list(pack)){require(files.map(p -> p.getFileName().toString()).toList().equals(List.of("pack.mcmeta")),"No unknown files may be removed");}
            Files.delete(pack.resolve("pack.mcmeta"));Files.delete(pack);server.getPackRepository().reload();completion.complete(null);
        } catch(Throwable error) { completion.completeExceptionally(error); }
    }
    private static void finish(CompletableFuture<Void> completion, Throwable error){if(error==null)completion.complete(null);else completion.completeExceptionally(error);}
    private static Set<String> recipeIds(){Set<String> ids=new HashSet<>();for(var r:Minecraft.getInstance().level.getRecipeManager().getRecipes())ids.add(r.id().toString());return Set.copyOf(ids);}
    private static List<BookPage> pages(StationView view)throws Exception{return ((BookSource)field(book(view),"source")).pages(view);}
    private static String selected(StationView view)throws Exception {Object picked=field(book(view),"picked");if(picked==null)return "";var m=picked.getClass().getDeclaredMethod("page");m.setAccessible(true);return ((BookPage)m.invoke(picked)).key().toString();}
    private static Object book(StationView view)throws Exception{var n=view.node(BookStyle.DEFAULT.node()).orElseThrow();var m=n.getClass().getDeclaredMethod("painter");m.setAccessible(true);Object b=m.invoke(n);require(b instanceof Book,"Original book painter");return b;}
    private static Object field(Object o,String name)throws Exception{Field f=o.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(o);}
    private static void screenshot(String name){var mc=Minecraft.getInstance();net.minecraft.client.Screenshot.grab(Path.of(System.getProperty("cookingthebook.reportRoot")).toFile(),name,mc.getMainRenderTarget(),ignored -> {});}
    private static void next(String name){observations.add(Map.of("name",name,"phase",phase));phase++;wait=0;}
    private static void require(boolean ok,String why){if(!ok)throw new IllegalStateException(why);}
    private NativeReloadJourney(){}
}
