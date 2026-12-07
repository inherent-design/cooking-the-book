package design.inherent.cooking_the_book.nativetest;

import com.pockyl.diegesis.api.client.StationView;
import com.pockyl.diegesis.api.client.book.Book;
import com.pockyl.diegesis.api.client.book.BookPage;
import com.pockyl.diegesis.api.client.book.BookStyle;
import com.pockyl.diegesis.impl.client.focus.FocusScreen;
import design.inherent.cooking_the_book.client.CookbookPreferences;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;

/** Exact-beta observation only: read native picks, but select through the actual screen click. */
final class NativeMemoryJourney {
    private static final double[][] POINTS={{350,185},{350,194},{350,204},{350,174}};
    private static int phase,wait,point;
    private static StationView original;
    private static CompoundTag state;
    private static String before,target,memory;
    private static final List<Map<String,Object>> observations=new ArrayList<>();
    static boolean tick(StationView view,Map<String,Object> report) throws Exception {
        var mc=Minecraft.getInstance();report.put("memoryPhase",phase);report.put("observations",observations);if(++wait<10)return false;
        if(phase==0){
            boolean remember=!System.getProperty("cookingthebook.nativeScenario","memory").equals("memoryOff");
            require(CookbookPreferences.current().orElseThrow().rememberSelection()==remember,"Declared remembered-selection control");report.put("rememberExpected",remember);
            original=view;state=view.state().save(mc.level.registryAccess());before=key(field(book(view),"picked"));memory=memory();
            report.put("initialPick",before);report.put("memoryAtPick",memory);pointer(POINTS[point]);next("native_recipe_pointer_requested");
        }else if(phase==1){
            Object b=book(view);String hovered=key(field(b,"hovered"));
            if(hovered.isEmpty()||hovered.equals(before)){
                if(++point>=POINTS.length)throw new IllegalStateException("No distinct native recipe under reviewed list coordinates; last="+hovered);
                pointer(POINTS[point]);wait=0;return false;
            }
            require(view.node(BookStyle.DEFAULT.node()).orElseThrow().isHovered(),"Actual native book node hit");target=hovered;report.put("selectedTarget",target);
            double[] xy=POINTS[point];mc.screen.mouseClicked(xy[0],xy[1],0);mc.screen.mouseReleased(xy[0],xy[1],0);next("actual_native_recipe_click");
        }else if(phase==2){
            require(key(field(book(view),"picked")).equals(target),"Actual click selected the intended original recipe");
            Field f=Book.class.getDeclaredField("PICKS");f.setAccessible(true);Object kept=((Map<?,?>)f.get(null)).get(memory+"/");report.put("nativeKeptPick",String.valueOf(kept));
            require(target.equals(String.valueOf(kept)),"Native Diegesis memory retained the clicked recipe");
            require(state.equals(view.state().save(mc.level.registryAccess())),"Inspecting a recipe does not edit server book state");
            pointer(new double[]{9,45});next("native_pick_retained_without_item_effect");
        }else if(phase==3){mc.screen.onClose();next("native_close_requested");
        }else if(phase==5){
            if(view==original)return false;
            String restored=key(field(book(view),"picked"));report.put("restoredPick",restored);report.put("memoryAfterReopen",memory());
            require(state.equals(view.state().save(mc.level.registryAccess())),"Original book data survives inspection close/reopen");
            boolean remember=!System.getProperty("cookingthebook.nativeScenario","memory").equals("memoryOff");
            require(memory.equals(memory()),"One stable book presentation namespace with either preference");
            require(remember ? restored.equals(target) : restored.equals(before)&&!restored.equals(target),"Remember selection control: expected "+(remember?target:before)+" but got "+restored);
            next("actual_clicked_recipe_restored_after_reopen");report.put("rememberSelectionPassed",true);return true;
        }
        return false;
    }
    static void closed(){if(phase==4&&Minecraft.getInstance().screen==null&&++wait>12){NativeClientSmoke.requestUse();next("native_reopen_use_requested");}}
    private static Object book(StationView view) throws Exception {
        var n=view.node(BookStyle.DEFAULT.node()).orElseThrow();var m=n.getClass().getDeclaredMethod("painter");m.setAccessible(true);Object b=m.invoke(n);require(b instanceof Book,"Original native book painter");return b;
    }
    private static Object field(Object owner,String name)throws Exception {Field f=owner.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(owner);}
    private static String key(Object entry)throws Exception {if(entry==null)return "";var m=entry.getClass().getDeclaredMethod("page");m.setAccessible(true);return ((BookPage)m.invoke(entry)).key().toString();}
    private static String memory()throws Exception {Field f=FocusScreen.class.getDeclaredField("overlay");f.setAccessible(true);Object o=f.get(null);Object source=field(o,"source");var m=source.getClass().getDeclaredMethod("memory");m.setAccessible(true);return (String)m.invoke(source);}
    private static void pointer(double[] p){FocusScreen.forcedMouse=p;Minecraft.getInstance().screen.mouseMoved(p[0],p[1]);}
    private static void next(String name){observations.add(Map.of("name",name,"phase",phase));phase++;wait=0;}
    private static void require(boolean ok,String message){if(!ok)throw new IllegalStateException(message);}
    private NativeMemoryJourney(){}
}
