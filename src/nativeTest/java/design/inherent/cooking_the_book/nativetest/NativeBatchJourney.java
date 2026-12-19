package design.inherent.cooking_the_book.nativetest;

import com.pockyl.diegesis.api.client.StationView;
import com.pockyl.diegesis.api.client.book.*;
import com.pockyl.diegesis.impl.client.focus.FocusScreen;
import design.inherent.diegesisbook.*;
import design.inherent.cooking_the_book.CookbookLogic;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import static design.inherent.diegesisbook.NativeBookAccess.*;

/** Native real-member card selection and same-book memory, not synthetic recipe replacement. */
final class NativeBatchJourney {
    private static int phase,wait;
    private static boolean querySet, favoriteQuerySet;
    private static Object family, chosen;
    private static String id;
    private static StationView original;
    private static List<ItemStack> before;
    private static final List<Object> observations=new ArrayList<>();
    static boolean tick(StationView v,Map<String,Object> report)throws Exception{
        var mc=Minecraft.getInstance();report.put("batchPhase",phase);report.put("observations",observations);if(++wait<12)return false;require(wait<300,"Batch phase "+phase);
        if (!(mc.screen instanceof FocusScreen)) return false;
        BookBinding binding=binding();if(binding==null)return false;Object b=book(v);
        if(phase==0){
            if(!querySet){call(get(binding,"source"),"query",new design.inherent.cooking_the_book.client.RecipeQuery.State(false,design.inherent.cooking_the_book.client.RecipeQuery.Sort.HUNGER,design.inherent.cooking_the_book.client.RecipeQuery.Direction.DESCENDING));querySet=true;wait=0;return false;}
            v.setInventoryOpen(false);
            require(design.inherent.cooking_the_book.client.CookbookPreferences.current().orElseThrow().rememberSelection(),"Batch reopen fixture requires Remember selection enabled");
            original=v;before=new ArrayList<>();for(int i=0;i<mc.player.getInventory().getContainerSize();i++)before.add(mc.player.getInventory().getItem(i).copy());
            family=((List<?>)get(b,"entries")).stream().filter(e->((List<?>)call(e,"variants")).size()==9).findFirst().orElseThrow();
            var variants=(List<?>)call(family,"variants");chosen=variants.stream().filter(e->((BookPage)call(e,"page")).result().getCount()==9).findFirst().orElseThrow();
            id=((BookPage)call(chosen,"page")).key().toString();
            require(mc.level.getRecipeManager().byKey(net.minecraft.resources.ResourceLocation.parse(id)).isPresent(),"Exact member exists in original recipe manager");
            call(b,"goTo",v,call(variants.getFirst(),"page"));next("native_family_setup_to_first_member");
        }else if(phase==1){
            var ext=(BookExtension)get(b,"cookingTheBook$extension");boolean found=false;
            ext.pages();var layout=(MeasuredList)get(ext,"layout");
            for(var row:layout.page((int)get(b,"page")))if(ext.entryAt(20,row.y()+6)==family){
                float y=row.y()+6;report.put("intendedRow",Map.of("y",row.y(),"height",row.height(),"centerY",y));
                NativeExtensionJourney.move(v,b,20,y);found=true;break;
            }
            require(found,"Grouped row has measured native bounds");next("group_row_pointer");
        }else if(phase==2){
            Object hover=get(b,"hovered");report.put("groupPointer",Map.of("nodeHovered",v.node(BookStyle.DEFAULT.node()).orElseThrow().isHovered(),"x",FocusScreen.forcedMouse[0],"y",FocusScreen.forcedMouse[1],"cursorX",get(b,"cursorX"),"cursorY",get(b,"cursorY"),"nativeHover",hover==null?"none":((BookPage)call(hover,"page")).key().toString(),"onNothing",call(b,"onNothing")));
            require(hover!=null&&((List<?>)call(hover,"variants")).size()==9,"Native hover is a real nine-member family");
            require(get(b,"tip")==null,"Wrapped left recipe title has no redundant status or batch tooltip");
            click(0);next("native_variant_card_opened");
        }else if(phase==3){
            require(get(b,"openPlace")!=null,"Original variants card opens");var variants=(List<?>)call(family,"variants");int i=variants.indexOf(chosen);
            NativeExtensionJourney.move(v,b,7+(i%3)*18+8,5+(i/3)*18+8);next("exact_member_card_pointer");
        }else if(phase==4){require(get(b,"hovered")==chosen,"Original card hovers exact concrete member");require(get(b,"tip") instanceof net.minecraft.network.chat.Component tip&&tip.getString().equals(((BookPage)call(chosen,"page")).result().getHoverName().getString()+" ×9"),"Variant tooltip names the actual output without readiness paragraphs");click(0);FocusScreen.forcedMouse=new double[]{0,0};mc.screen.mouseMoved(0,0);next("native_member_click");
        }else if(phase==5){
            Object picked=get(b,"picked");
            report.put("afterPick",Map.of("key",picked==null?"none":((BookPage)call(picked,"page")).key().toString(),"cardOpen",get(b,"openPlace")!=null));
            require(picked!=null&&((BookPage)call(picked,"page")).key().equals(id)&&get(b,"openPlace")!=null,"Batch selection keeps the exact recipe selected and the variant grid open");
            require(((BookPage)call(chosen,"page")).result().getCount()==9,"Selected output count nine");
            Object currentFamily=((List<?>)get(b,"entries")).stream().filter(e->((List<?>)call(e,"variants")).contains(picked)).findFirst().orElseThrow();
            require(call(b,"shownAt",currentFamily)==picked,"Grouped row retains current concrete member instead of cycling");
            require(call(b,"rightShown")==picked,"Selected concrete variant remains open in right details");
            report.put("selectedRecipe",id);report.put("outputCount",9);capture("batch-nine.png");
            var back=((BookExtension)get(b,"cookingTheBook$extension")).batchBackButton();require(back!=null,"Open grid has explicit back-arrow geometry");
            report.put("backArrow",Map.of("x",back.x(),"y",back.y(),"width",back.width(),"height",back.height()));
            NativeExtensionJourney.move(v,b,back.x()+back.width()/2,back.centerY());next("nine_unit_recipe_rendered_and_back_hovered");
        }else if(phase==6){require(get(b,"tip") instanceof net.minecraft.network.chat.Component tip&&tip.getString().equals("Back to recipes"),"Back arrow has a concise action tooltip");click(0);next("explicit_back_arrow_click");
        }else if(phase==7){
            require(get(b,"openPlace")==null&&((BookPage)call(get(b,"picked"),"page")).key().equals(id),"Back returns to list without losing selected variant");capture("batch-back-to-list.png");
            call(b,"openPlace",family);next("reopen_grid_for_reselection");
        }else if(phase==8){NativeExtensionJourney.move(v,b,15,13);next("first_variant_pointer");
        }else if(phase==9){click(0);next("first_variant_click");
        }else if(phase==10){
            require(get(b,"openPlace")!=null&&((BookPage)call(get(b,"picked"),"page")).result().getCount()==1,"Selecting another variant keeps grid open and changes details");
            int i=((List<?>)call(family,"variants")).indexOf(chosen);NativeExtensionJourney.move(v,b,7+(i%3)*18+8,5+(i/3)*18+8);next("nine_variant_reselection_pointer");
        }else if(phase==11){click(0);next("nine_variant_reselection_click");
        }else if(phase==12){
            require(get(b,"openPlace")!=null&&((BookPage)call(get(b,"picked"),"page")).key().equals(id),"Repeated selection keeps exact concrete ID and grid");
            NativeExtensionJourney.move(v,b,10,70);next("blank_space_below_grid");
        }else if(phase==13){click(0);next("blank_space_return");
        }else if(phase==14){
            require(get(b,"openPlace")==null&&((BookPage)call(get(b,"picked"),"page")).key().equals(id),"Existing blank-space return preserves concrete selection");
            NativeExtensionJourney.move(v,b,action(binding,"favorite").x(),action(binding,"favorite").y());next("favorite_exact_member_pointer");
        }else if(phase==15){click(0);next("favorite_exact_member");
        }else if(phase==16){
            require(CookbookLogic.favorites(v.state().data()).equals(List.of(id)),"Favorite stores original concrete recipe ID");
            if(!favoriteQuerySet){call(get(binding,"source"),"query",new design.inherent.cooking_the_book.client.RecipeQuery.State(true,design.inherent.cooking_the_book.client.RecipeQuery.Sort.SATURATION,design.inherent.cooking_the_book.client.RecipeQuery.Direction.DESCENDING));favoriteQuerySet=true;wait=0;return false;}
            require(((BookPage)call(get(b,"picked"),"page")).key().equals(id),"Changing sort and flex filter retains eligible exact batch member and favorite");
            unchanged();mc.screen.onClose();next("same_book_close");
        }else if(phase==18){
            if(v==original)return false;
            require(get(get(binding,"source"),"query").equals(design.inherent.cooking_the_book.client.RecipeQuery.State.DEFAULT),"Reopen resets only local query choices");
            require(((BookPage)call(get(b,"picked"),"page")).key().equals(id),"Native memory restores concrete batch selection");
            require(CookbookLogic.favorites(v.state().data()).equals(List.of(id)),"Concrete favorite survives reopen");unchanged();
            capture("batch-reopened.png");report.put("batchPassed",true);next("concrete_batch_favorite_memory_and_items");return true;
        }return false;
    }
    static void closed(){if(phase==17&&Minecraft.getInstance().screen==null&&++wait>12){NativeClientSmoke.requestUse();next("native_reopen");}}
    private static BookBinding binding()throws Exception{var f=FocusScreen.class.getDeclaredField("overlay");f.setAccessible(true);return (BookBinding)f.get(null);}
    private static BookBinding.Action action(BookBinding b,String id){return b.actions().stream().filter(a->a.id().equals(id)).findFirst().orElseThrow();}
    private static Object book(StationView v)throws Exception{var n=v.node(BookStyle.DEFAULT.node()).orElseThrow();var m=n.getClass().getDeclaredMethod("painter");m.setAccessible(true);return m.invoke(n);}
    private static void click(int btn){var p=FocusScreen.forcedMouse;var s=Minecraft.getInstance().screen;s.mouseClicked(p[0],p[1],btn);s.mouseReleased(p[0],p[1],btn);}
    private static void unchanged(){var inv=Minecraft.getInstance().player.getInventory();for(int i=1;i<before.size();i++)require(ItemStack.matches(before.get(i),inv.getItem(i)),"Batch browsing preserves inventory "+i);}
    private static void capture(String n){var mc=Minecraft.getInstance();net.minecraft.client.Screenshot.grab(java.nio.file.Path.of(System.getProperty("cookingthebook.reportRoot")).toFile(),n,mc.getMainRenderTarget(),ignored->{});}
    private static void next(String n){observations.add(Map.of("phase",phase,"name",n));phase++;wait=0;}
    private static void require(boolean b,String s){if(!b)throw new IllegalStateException(s);}
}
