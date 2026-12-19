package design.inherent.cooking_the_book.nativetest;

import com.pockyl.diegesis.api.client.StationView;
import com.pockyl.diegesis.api.client.book.BookStyle;
import com.pockyl.diegesis.impl.client.focus.FocusScreen;
import design.inherent.diegesisbook.*;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;
import static design.inherent.diegesisbook.NativeBookAccess.*;

/** Root-screen character/key/pointer exercise of the attached query; no second search implementation. */
final class NativeInlineSearchJourney {
    private static int phase, wait, originalScale;
    private static StationView original;
    private static boolean cornerMoved, queryChanged;
    private static List<ItemStack> inventory;
    private static List<String> initial;
    private static BookTextInput retired;
    private static BookExtension retiredExtension;
    private static final List<Object> observations = new ArrayList<>();
    static boolean tick(StationView view, Map<String,Object> report) throws Exception {
        var mc=Minecraft.getInstance();report.put("inlineSearchPhase",phase);report.put("observations",observations);
        if(++wait<12)return false;require(wait<400,"Inline search deadline "+phase);
        if (!(mc.screen instanceof FocusScreen)) return false;
        BookBinding binding=binding();if(binding==null)return false;Object book=book(view);BookTextInput input=binding.queryInput().orElseThrow();
        var search=action(binding,"search");
        if(phase==0){
            view.setInventoryOpen(false);original=view;originalScale=mc.options.guiScale().get();inventory=new ArrayList<>();for(int i=0;i<mc.player.getInventory().getContainerSize();i++)inventory.add(mc.player.getInventory().getItem(i).copy());
            initial=keys(book);require(initial.size()>8,"Loaded native publication has multiple pages");
            require(!((BookStyle)get(book,"style")).search(),"Original native Search tab disabled for attached book");
            require(search.icon().getPath().equals("textures/gui/icons/search-recipes.png"),"User-selected Search artwork is bound");
            require(action(binding,"close").icon().getPath().equals("textures/gui/icons/close-cookbook.png"),"User-selected Close artwork is bound");
            var utilities = new ArrayList<>(List.of("close","search","filters","return","settings"));
            if(binding.actions().stream().anyMatch(a->a.id().equals("read")))utilities.add("read");
            for(String id:utilities){
                var a=action(binding,id);require(a.edge()==BookBinding.Edge.OUTER_RIGHT && a.x()-a.width()/2==144,"All utilities share the right page edge: "+id);
            }
            require(!input.expanded(),"Query starts collapsed");move(view,book,search.x(),search.y());next("same_edge_geometry_and_search_asset");
        }else if(phase==1){click();next("actual_search_bookmark_click");
        }else if(phase==2){
            require(input.expanded()&&input.focused(),"Bookmark becomes focused field");
            require((boolean)get(get(book,"cookingTheBook$extension"),"typingRequested"),"Focused custom query requests upstream text input");
            type("egg");next("root_character_input_to_original_matcher");
        }else if(phase==3){
            if(!queryChanged){call(get(binding,"source"),"query",new design.inherent.cooking_the_book.client.RecipeQuery.State(false,design.inherent.cooking_the_book.client.RecipeQuery.Sort.COMBINED,design.inherent.cooking_the_book.client.RecipeQuery.Direction.DESCENDING));queryChanged=true;wait=0;return false;}
            require(get(book,"query").equals("egg")&&input.value().equals("egg"),"Exact native query and cached input agree");
            require(!keys(book).isEmpty()&&keys(book).size()<initial.size(),"Original matcher narrows results");
            require(get(book,"tip")==null,"Search action tooltip does not cover the expanded input");capture("inline-search-egg.png");press(GLFW.GLFW_KEY_ENTER);next("enter_blurs_without_discarding_query");
        }else if(phase==4){
            require(input.expanded()&&!input.focused()&&input.value().equals("egg"),"Dirty field stays expanded after blur");
            require(!(boolean)get(get(book,"cookingTheBook$extension"),"typingRequested"),"Retained dirty query releases upstream typing on blur");
            call(get(binding,"source"),"query",new design.inherent.cooking_the_book.client.RecipeQuery.State(true,design.inherent.cooking_the_book.client.RecipeQuery.Sort.COMBINED,design.inherent.cooking_the_book.client.RecipeQuery.Direction.DESCENDING));
            mc.options.guiScale().set(originalScale==3?4:3);mc.resizeDisplay();
            report.put("resizedGui",List.of(mc.getWindow().getGuiScaledWidth(),mc.getWindow().getGuiScaledHeight()));
            move(view,book,search.x(),search.y());next("retained_field_reedit_pointer_after_gui_reflow");
        }else if(phase==5){click();next("retained_field_reedit_click");
        }else if(phase==6){
            require(input.focused()&&input.value().equals("egg"),"Re-edit retains original text");
            require((boolean)get(get(book,"cookingTheBook$extension"),"typingRequested"),"Re-edit requests upstream text input again");
            press(GLFW.GLFW_KEY_ESCAPE);require(!input.focused() && !(boolean)get(get(book,"cookingTheBook$extension"),"typingRequested"),"Escape releases typing without closing the dirty field");
            ((ExtendedBook)book).cookingTheBook$openSearch();press(GLFW.GLFW_KEY_TAB);
            require(!input.focused() && !(boolean)get(get(book,"cookingTheBook$extension"),"typingRequested"),"Tab releases typing before ordinary action navigation");
            ((ExtendedBook)book).cookingTheBook$openSearch();
            press(GLFW.GLFW_KEY_HOME);press(GLFW.GLFW_KEY_DELETE);require(input.value().equals("gg"),"Native Home/Delete semantics");type("e");require(input.value().equals("egg"),"Caret insertion preserves other text");
            press(GLFW.GLFW_KEY_END);type("_cookingthebook_nomatch_928461");next("native_caret_and_no_match_query");
        }else if(phase==7){
            require(keys(book).isEmpty()&&input.focused(),"No-match retains editable field");
            call(get(binding,"source"),"query",design.inherent.cooking_the_book.client.RecipeQuery.State.DEFAULT);
            capture("inline-search-narrow.png");move(view,book,144+44,search.y());next("trailing_clear_pointer");
        }else if(phase==8){click();next("trailing_clear_click");
        }else if(phase==9){
            require(!input.expanded()&&!input.focused()&&get(book,"query").equals(""),"Trailing clear resets query and collapses field");
            require(keys(book).equals(initial),"Clear restores exact original ranking");
            require(!(boolean)get(get(book,"cookingTheBook$extension"),"typingRequested"),"Clear releases upstream typing without reopening it");
            // The original corner remains discoverable for deliberate resizing; idle hover no longer lifts it.
            mc.options.guiScale().set(originalScale);mc.resizeDisplay();next("native_resize_corner_hover");
        }else if(phase==10){
            // Resize updates the projector on the next rendered frame; project only after it settles.
            if (!cornerMoved) { moveCoverCorner(view); cornerMoved=true; wait=0; return false; }
            report.put("resizeCorner",Map.of("pointer",String.valueOf(get(book,"pointer")),"cursorX",get(book,"cursorX"),"cursorY",get(book,"cursorY")));
            require(call(book,"corner",0f)!=null,"Original resize corner remains available");
            require((float)get(book,"riseX")==0&&(float)get(book,"riseY")==0,"Passive corner hover does not jerk the book");
            require(!(boolean)call(get(book,"cookingTheBook$extension"),"overAction"),"Resize sample uses exposed native corner, outside favorite bookmark");
            var point=FocusScreen.forcedMouse;mc.screen.mouseClicked(point[0],point[1],0);
            Object hold=get(book,"hold");require(hold!=null&&(boolean)call(hold,"bySize"),"Original corner press enters native resize");
            mc.screen.mouseReleased(point[0],point[1],0);retired=input;next("deliberate_native_resize_press_and_release");
        }else if(phase==11){
            require(get(book,"hold")==null,"Next native frame retires the resize hold after button release");
            unchanged();retiredExtension=(BookExtension)get(book,"cookingTheBook$extension");((ExtendedBook)book).cookingTheBook$openSearch();
            require((boolean)get(retiredExtension,"typingRequested"),"Close begins with an owned typing request");var close=action(binding,"close");move(view,book,close.x(),close.y());next("final_close_artwork_pointer");
        }else if(phase==12){
            click();next("final_close_bookmark_click");
        }else if(phase==14){
            if(view==original)return false;
            require(!retired.expanded()&&!retired.focused(),"Old query port retired on original close");
            require(!input.expanded()&&get(book,"query").equals("")&&keys(book).equals(initial),"Reopen has no stale text or capture");
            var active=(BookExtension)get(book,"cookingTheBook$extension");
            report.put("reopenedReadiness",Map.of("interactive",active.interactive(),"open",get(book,"open"),"flip",get(book,"flip")));
            if (!active.interactive()) return false;
            ((ExtendedBook)book).cookingTheBook$openSearch();
            require((boolean)get(active,"typingRequested"),"New session owns its typing request");
            retiredExtension.closeSearch();
            require((boolean)get(active,"typingRequested")&&input.focused(),"Late retired close cannot withdraw the newer session's text focus");
            active.closeSearch();require(!(boolean)get(active,"typingRequested"),"Active close releases typing");
            report.put("typingTransitions",get(active,"typingTransitions"));
            unchanged();report.put("inlineSearchPassed",true);capture("inline-search-reopened.png");next("original_reopen_and_inventory_conserved");return true;
        }
        return false;
    }
    static void closed(){if(phase==13&&Minecraft.getInstance().screen==null&&++wait>12){NativeClientSmoke.requestUse();next("native_reopen_requested");}}
    private static BookBinding.Action action(BookBinding b,String id){return b.actions().stream().filter(a->a.id().equals(id)).findFirst().orElseThrow();}
    private static BookBinding binding()throws Exception{var f=FocusScreen.class.getDeclaredField("overlay");f.setAccessible(true);return (BookBinding)f.get(null);}
    private static Object book(StationView v)throws Exception{var n=v.node(BookStyle.DEFAULT.node()).orElseThrow();var m=n.getClass().getDeclaredMethod("painter");m.setAccessible(true);return m.invoke(n);}
    private static List<String> keys(Object b){return ((List<?>)get(b,"entries")).stream().flatMap(e->((List<?>)call(e,"variants")).stream()).map(e->((com.pockyl.diegesis.api.client.book.BookPage)call(e,"page")).key().toString()).toList();}
    private static void move(StationView v,Object b,float x,float y){NativeExtensionJourney.move(v,b,x,y);}
    private static void moveCoverCorner(StationView view) {
        // Book.corner reads pointerOn(node, 0), not the tilted page plane used by actions.
        // Use its exposed lower portion: the taller favorite bookmark owns the upper part.
        var scene=view.node(BookStyle.DEFAULT.node()).orElseThrow().toScene(-4.6f,0,2.7f);
        var p=com.pockyl.diegesis.impl.client.focus.Projector.toScreen(view.toWorld(scene.x,scene.y,scene.z));
        require(p!=null,"Cover corner projects");FocusScreen.forcedMouse=new double[]{p.x,p.y};Minecraft.getInstance().screen.mouseMoved(p.x,p.y);
    }
    private static void click(){var p=FocusScreen.forcedMouse;var s=Minecraft.getInstance().screen;s.mouseClicked(p[0],p[1],0);s.mouseReleased(p[0],p[1],0);}
    private static void type(String value){for(char c:value.toCharArray())Minecraft.getInstance().screen.charTyped(c,0);}
    private static void press(int k){Minecraft.getInstance().screen.keyPressed(k,0,0);}
    private static void unchanged(){var mc=Minecraft.getInstance();for(int i=0;i<inventory.size();i++)require(ItemStack.matches(inventory.get(i),mc.player.getInventory().getItem(i)),"Search preserves inventory "+i);require(mc.player.inventoryMenu.getCarried().isEmpty(),"Cursor remains empty");}
    private static void capture(String n){var mc=Minecraft.getInstance();net.minecraft.client.Screenshot.grab(java.nio.file.Path.of(System.getProperty("cookingthebook.reportRoot")).toFile(),n,mc.getMainRenderTarget(),ignored->{});}
    private static void next(String name){observations.add(Map.of("phase",phase,"name",name));phase++;wait=0;}
    private static void require(boolean value,String message){if(!value)throw new IllegalStateException(message);}
}
