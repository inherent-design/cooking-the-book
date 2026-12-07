package design.inherent.cooking_the_book.nativetest;

import com.pockyl.diegesis.api.client.StationView;
import com.pockyl.diegesis.api.client.book.*;
import com.pockyl.diegesis.impl.client.focus.FocusScreen;
import design.inherent.cooking_the_book.CookbookLogic;
import design.inherent.diegesisbook.*;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;
import static design.inherent.diegesisbook.NativeBookAccess.*;

/** Actual projected page controls, root input, native grouping, and lifecycle. Excluded from products. */
final class NativeExtensionJourney {
    private static int phase, wait;
    private static StationView original;
    private static CompoundTag state;
    private static String favorite;
    private static double[] point;
    private static List<ItemStack> inventory;
    private static final List<Object> observations = new ArrayList<>();
    static boolean tick(StationView view, Map<String,Object> report) throws Exception {
        var mc=Minecraft.getInstance(); report.put("extensionPhase",phase);report.put("observations",observations);
        if(++wait<10)return false;require(wait<400,"Extension phase deadline "+phase);
        Object book=book(view), controls=overlay(); BookBinding binding=(BookBinding)controls;
        if(phase==0){
            original=view; state=view.state().save(mc.level.registryAccess());inventory=new ArrayList<>();
            for(int i=0;i<mc.player.getInventory().getContainerSize();i++)inventory.add(mc.player.getInventory().getItem(i).copy());
            require(book instanceof ExtendedBook,"Reviewed mixin attached to the original book");require((boolean)get(controls,"extended"),"Flat toolbar is replaced only for adapted book");
            require(!(boolean)call(book,"onRibbon"),"Old close ribbon hit target removed");
            var plain=new Book((BookSource)get(controls,"source"));set(plain,"cursorX",135f);set(plain,"cursorY",3f);
            require((boolean)call(plain,"onRibbon"),"An unattached book retains original ribbon behavior");
            NativeDetailChecks.check(view,get(controls,"source"),report);
            var extension=(BookExtension)get(book,"cookingTheBook$extension");
            @SuppressWarnings("unchecked") var entries=(List<Object>)get(book,"entries");
            require(extension.pages()>1,"Measured list has several pages");
            report.put("groups",entries.size());report.put("measuredPages",extension.pages());
            report.put("batchFamilies",get(get(controls,"source"),"batchFamilies"));
            move(view,book,action(binding,"favorite")); next("reviewed_bridge_native_geometry_and_unattached_control");
        } else if(phase==1){
            require(view.node(BookStyle.DEFAULT.node()).orElseThrow().isHovered(),"Real native book collider receives edge bookmark");
            require(((BookExtension)get(book,"cookingTheBook$extension")).overAction(),"Pointer meets the animated page action");
            click(0);next("actual_favorite_bookmark_click");
        } else if(phase==2){
            var favorites=CookbookLogic.favorites(view.state().data());if(favorites.isEmpty())return false;
            require(favorites.size()==1,"One original server favorite");favorite=favorites.getFirst();
            require(action(binding,"favorite").selected(),"Conditional bookmark now selected");capture("favorite-selected.png");
            move(view,book,action(binding,"favorites"));next("conditional_selected_bookmark");
        } else if(phase==3){click(0);next("show_favorites_edge_tab_click");
        } else if(phase==4){
            require((boolean)get(get(controls,"source"),"favoritesOnly"),"Edge tab shows actual favorite publication");
            require(action(binding,"favorites").selected() && action(binding,"favorites").icon().getPath().equals("textures/gui/icons/recipe-details.png"),"Active Show suggestions bookmark keeps its pale glyph");
            capture("favorites-active.png");
            require(((BookSource)get(controls,"source")).pages(view).stream().allMatch(p->p.key().equals(favorite)),"Favorite keeps its concrete recipe ID");
            move(view,book,action(binding,"favorites"));next("favorite_publication_real_id");
        } else if(phase==5){click(0);next("suggestions_edge_tab_click");
        } else if(phase==6){
            require(!(boolean)get(get(controls,"source"),"favoritesOnly"),"Suggestions restored");
            move(view,book,action(binding,"filters"));next("filter_utility_projected");
        } else if(phase==7){click(0);next("filter_utility_clicked");
        } else if(phase==8){
            require((boolean)call(controls,"menuOpen"),"Original filter owns modal input");
            require(!binding.acceptsInput(),"Page controls yield to filter modal");
            press(GLFW.GLFW_KEY_END,0); // Only moves a focused missing control; source controls are unchanged.
            for(int n=0;n<8 && !binding.keyboardFocus().equals("missing_0");n++)press(GLFW.GLFW_KEY_TAB,0);
            require(binding.keyboardFocus().equals("missing_0"),"Tab reaches the original missing-choice row");
            press(GLFW.GLFW_KEY_END,0);require((int)get(get(controls,"source"),"limit")==3,"Original justified missing row supports keyboard upper bound");
            press(GLFW.GLFW_KEY_HOME,0);require((int)get(get(controls,"source"),"limit")==0,"Ready-only keyboard lower bound");
            press(GLFW.GLFW_KEY_RIGHT,0);require((int)get(get(controls,"source"),"limit")==1,"Missing-one restored");
            press(GLFW.GLFW_KEY_ESCAPE,0);require(!(boolean)call(controls,"menuOpen"),"Escape dismisses only modal");
            move(view,book,action(binding,"read"));next("modal_precedence_and_original_filter_keyboard");
        } else if(phase==9){click(0);require(mc.screen instanceof FocusScreen,"Read retains original screen");FocusScreen.forcedMouse=new double[]{0,0};mc.screen.mouseMoved(0,0);next("read_at_captured_outer_edge");
        } else if(phase==10){require(get(book,"tip")==null,"Page action tooltip clears after pointer leaves");move(view,book,action(binding,"settings"));next("settings_projected");
        } else if(phase==11){click(0);next("settings_clicked");
        } else if(phase==12){
            require(!(mc.screen instanceof FocusScreen),"Original settings workflow opens");require(view==original,"Same held station while settings open");mc.screen.onClose();next("same_owner_settings_return");
        } else if(phase==13){
            require(mc.screen instanceof FocusScreen&&view==original,"Settings returns to same book");
            // Hit a measured row through the native pointer and check real selection, not a replacement writer.
            var ext=(BookExtension)get(book,"cookingTheBook$extension");Object entry=ext.entryAt(20,7);require(entry!=null,"First measured row exists");
            move(view,book,20,7);next("measured_row_pointer");
        } else if(phase==14){
            require(get(book,"hovered")!=null,"Painted wrapped row is native hovered row");click(0);next("native_row_selection");
        } else if(phase==15){
            require(get(book,"picked")!=null,"Native recipe selection retained");
            press(GLFW.GLFW_KEY_END,0);next("measured_end_navigation");
        } else if(phase==16){
            require((int)get(book,"page")==((BookExtension)get(book,"cookingTheBook$extension")).pages()-1,"End uses measured final page");
            press(GLFW.GLFW_KEY_HOME,0);capture("compact-book.png");
            unchanged(view);move(view,book,action(binding,"close"));next("measured_home_and_item_conservation");
        } else if(phase==17){click(0);next("explicit_close_clicked");
        } else if(phase==19){
            if(view==original)return false;
            require(CookbookLogic.favorites(view.state().data()).equals(List.of(favorite)),"Favorite survives actual close and reopen");
            require(action((BookBinding)overlay(),"favorite").selected(),"Reopened original selected recipe retains bookmark");
            unchanged(view);press(GLFW.GLFW_KEY_TAB,GLFW.GLFW_MOD_SHIFT);require(((BookBinding)overlay()).keyboardFocus().equals("read"),"Reverse Tab reaches the last explicit Read action");
            report.put("extensionPassed",true);capture("reopened-book.png");next("reopened_identity_favorite_keyboard_and_items");return true;
        }
        return false;
    }
    static void closed(){if(phase==18&&Minecraft.getInstance().screen==null&&++wait>10){NativeClientSmoke.requestUse();next("native_reopen_requested");}}
    private static BookBinding.Action action(BookBinding b,String id){return b.actions().stream().filter(a->a.id().equals(id)).findFirst().orElseThrow();}
    private static Object overlay()throws Exception{var f=FocusScreen.class.getDeclaredField("overlay");f.setAccessible(true);return f.get(null);}
    private static Object book(StationView v)throws Exception{var n=v.node(BookStyle.DEFAULT.node()).orElseThrow();var m=n.getClass().getDeclaredMethod("painter");m.setAccessible(true);return m.invoke(n);}
    private static void move(StationView v,Object b,BookBinding.Action a){move(v,b,a.x(),a.y());}
    static void move(StationView v,Object b,float x,float y){
        float tilt=(float)call(b,"pageTilt"),fold=(float)call(b,"foldHeight");float local=x<72?(72-x)*.06f:-(x-72)*.06f;
        float px=local*(float)Math.cos(tilt),py=fold+Math.abs(local)*(float)Math.sin(tilt),pz=2.88f-y*.06f;
        var scene=v.node(BookStyle.DEFAULT.node()).orElseThrow().toScene(px,py,pz);
        var p=com.pockyl.diegesis.impl.client.focus.Projector.toScreen(v.toWorld(scene.x,scene.y,scene.z));require(p!=null,"Page point projects");
        point=new double[]{p.x,p.y};FocusScreen.forcedMouse=point;Minecraft.getInstance().screen.mouseMoved(point[0],point[1]);
    }
    private static void unchanged(StationView v){
        var mc=Minecraft.getInstance();var actual=v.state().save(mc.level.registryAccess());var expected=state.copy();
        // Only the explicitly selected favorite/revision is allowed to change; compare all item/source state directly.
        require(v.state().data().getString("source").equals("auto"),"Source mode unchanged");
        require(mc.player.getInventory().getItem(0).is(design.inherent.cooking_the_book.Cookbook.ITEM) && mc.player.getInventory().getItem(0).getCount()==inventory.getFirst().getCount(),"Original held book count retained; its favorite NBT may change");
        for(int i=1;i<inventory.size();i++)require(ItemStack.matches(inventory.get(i),mc.player.getInventory().getItem(i)),"Inventory preserved "+i);
        for(var stack:v.state().getItems(design.inherent.cooking_the_book.Cookbook.TRAY))require(stack.isEmpty(),"Tray stays empty during display actions");
        require(mc.player.inventoryMenu.getCarried().isEmpty(),"Cursor stays empty");
    }
    private static void click(int button){var s=Minecraft.getInstance().screen;s.mouseClicked(point[0],point[1],button);s.mouseReleased(point[0],point[1],button);}
    private static void press(int k,int mods){Minecraft.getInstance().screen.keyPressed(k,0,mods);}
    private static void capture(String n){var mc=Minecraft.getInstance();net.minecraft.client.Screenshot.grab(java.nio.file.Path.of(System.getProperty("cookingthebook.reportRoot")).toFile(),n,mc.getMainRenderTarget(),ignored->{});}
    private static void next(String s){observations.add(Map.of("phase",phase,"name",s));phase++;wait=0;}
    private static void require(boolean b,String s){if(!b)throw new IllegalStateException(s);}
}
