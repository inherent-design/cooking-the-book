package design.inherent.cooking_the_book.nativetest;

import com.pockyl.diegesis.api.client.StationView;
import design.inherent.cooking_the_book.Cookbook;
import design.inherent.cooking_the_book.client.CookbookPreferences;
import design.inherent.reform.minecraft.client.ClientFileSettings;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.world.item.Items;
import org.lwjgl.glfw.GLFW;

/** Unavailable preferences, native item recovery, persistent retry failure, and explicit fixture-file repair. */
final class NativeUnavailableJourney {
    private static int phase, wait, readyTicks;
    private static byte[] malformed, repair;
    private static Path file;
    private static UUID bookId;
    private static boolean documentOpened;
    private static design.inherent.reform.minecraft.client.ClientPreferences<?> originalOwner;
    private static design.inherent.reform.minecraft.client.ClientEditingWorkflow originalWorkflow;
    private static final List<Map<String,Object>> observations=new ArrayList<>();

    static boolean tick(StationView view,Map<String,Object> report)throws Exception {
        var mc=Minecraft.getInstance();report.put("unavailablePhase",phase);report.put("observations",observations);if(++wait<15)return false;
        if(phase==0){
            file=mc.gameDirectory.toPath().resolve("config/cooking_the_book/preferences.json");
            repair=Files.readAllBytes(Path.of(System.getProperty("cookingthebook.reportRoot"),"repair-input.json"));malformed=Files.readAllBytes(file);
            require(!Arrays.equals(repair,malformed),"Controlled broken preference input differs from retained valid repair input");
            require(settings().status().lifecycle()==ClientFileSettings.Lifecycle.UNAVAILABLE && CookbookPreferences.current().isEmpty(),"Failed initialization publishes no substitute preferences");
            require(view.state().getItem(Cookbook.slot(0)).is(Items.EGG)&&view.state().getItem(Cookbook.slot(0)).getCount()==5,"Controlled unopened fixture contains five tray eggs");
            bookId=view.state().data().getUUID("book_id");report.put("initialStatus",settings().status().toString());report.put("bookId",bookId.toString());capture("unavailable.png");
            keyboard("Return all to inventory");next("native_keyboard_return_with_unavailable_preferences");
        }else if(phase==1){
            if(!view.state().getItem(Cookbook.slot(0)).isEmpty())return false;
            require(mc.player.getInventory().getItem(1).is(Items.EGG)&&mc.player.getInventory().getItem(1).getCount()==5&&mc.player.inventoryMenu.getCarried().isEmpty(),"Native return conserves all five eggs without preferences");
            require(view.state().data().getString("result").equals("returned"),"Actual server return outcome retained");
            require(Arrays.equals(Files.readAllBytes(file),malformed)&&CookbookPreferences.current().isEmpty(),"Item recovery does not replace broken preferences or publish defaults");
            report.put("returnMessage",view.state().data().getString("message"));capture("returned.png");keyboard("Settings");next("native_keyboard_settings_open");
        }else if(phase==2){
            require(mc.screen!=null&&mc.screen.getClass().getName().startsWith("design.inherent.reform."),"Actual shared workflow opens without effective preferences");
            if(System.getProperty("cookingthebook.nativeScenario","").equals("unavailableOutcome")){
                require(CookbookPreferences.current().isEmpty()&&Arrays.equals(Files.readAllBytes(file),malformed),"Focused outcome control does not claim preference recovery");
                capture("settings-error.png");report.put("nativeRecoveryActionsPassed",true);report.put("fullRetryTestHeld",true);next("focused_native_item_recovery_and_settings_entry_complete");return true;
            }
            if(!documentOpened && !System.getProperty("cookingthebook.nativeScenario", "").equals("unavailableDirect")){
                var candidates=widgets(mc.screen).stream().filter(w->w.active&&w.visible&&w.getMessage().getString().equals("Cooking: The Book settings")).toList();
                report.put("documentCandidates",candidates.stream().map(w->Map.of("class",w.getClass().getName(),"x",w.getX(),"y",w.getY(),"width",w.getWidth(),"height",w.getHeight())).toList());
                // Choose the visible Home card in the main body, not a same-caption history/rail control.
                var card=candidates.stream().filter(w->w.getX()>mc.getWindow().getGuiScaledWidth()/4&&w.getY()>40).findFirst().orElseThrow();
                report.put("documentCardClick",List.of(card.getX()+card.getWidth()/2.0,card.getY()+card.getHeight()/2.0));clickWidget(card);documentOpened=true;wait=0;return false;
            }
            if(System.getProperty("cookingthebook.nativeScenario", "").equals("unavailableDirect")){
                originalOwner=settings();Field f=CookbookPreferences.class.getDeclaredField("workflow");f.setAccessible(true);originalWorkflow=(design.inherent.reform.minecraft.client.ClientEditingWorkflow)f.get(null);
                require(originalWorkflow.screen()==mc.screen && originalWorkflow.navigation().current().isPresent() && !(originalWorkflow.navigation().current().orElseThrow() instanceof design.inherent.reform.minecraft.client.ClientDestination.Home),"Malformed direct entry mounts original workflow document without Home");
            }
            for(String name:List.of("notice","selectedKey")){Field f=mc.screen.getClass().getDeclaredField(name);f.setAccessible(true);report.put("workflow_"+name,String.valueOf(f.get(mc.screen)));}
            report.put("workflowControls",widgets(mc.screen).stream().map(w->w.getMessage().getString()).toList());capture("settings-error.png");click("Retry");next("native_retry_unchanged_malformed_source");
        }else if(phase==3){
            if(settings().status().lifecycle()!=ClientFileSettings.Lifecycle.UNAVAILABLE)return false;
            require(Arrays.equals(Files.readAllBytes(file),malformed)&&CookbookPreferences.current().isEmpty(),"Failed Retry preserves malformed file and unavailable status");
            report.put("retryStatus",settings().status().toString());capture("retry-error.png");
            // This is controlled external repair of the owned fixture, not a shared Save action.
            Files.write(file,repair);click("Retry");next("controlled_fixture_file_repair_then_native_retry");
        }else if(phase==4){
            if(settings().status().lifecycle()!=ClientFileSettings.Lifecycle.READY){readyTicks=0;return false;}
            if(++readyTicks<5)return false;
            if(originalWorkflow!=null){
                require(settings()==originalOwner && originalWorkflow.screen()==mc.screen,"Retry retains the exact original owner and workflow screen");
                require(originalWorkflow.editor(design.inherent.cooking_the_book.CookbookSettings.SCHEMA)!=null,"Repair opens the original workflow editor");
            }
            require(Arrays.equals(Files.readAllBytes(file),repair),"Successful Retry reads the exact repaired input without replacing it");
            require(CookbookPreferences.current().orElseThrow().equals(new design.inherent.cooking_the_book.CookbookSettings.Values(1,true,true,100,42,design.inherent.cooking_the_book.CookbookSettings.Nutrition.NUMBERS,100,100,12)),"Actual original owner publishes repaired preferences");
            String narration=mc.screen.getNarrationMessage().getString();report.put("recoveredNarration",narration);
            require(!narration.contains("Malformed JSON document"),"Recovered workflow must not retain the old malformed-source error in native narration");
            report.put("recoveredStatus",settings().status().toString());capture("settings-recovered.png");mc.screen.onClose();next("native_return_after_source_recovery");
        }else if(phase==5){
            if(!com.pockyl.diegesis.api.client.DiegesisClient.isStationScreen(mc.screen))return false;
            require(view.state().data().getUUID("book_id").equals(bookId)&&view.state().getItem(Cookbook.slot(0)).isEmpty(),"Recovery retains same original book and returned tray state");
            require(mc.player.getInventory().getItem(1).getCount()==5&&mc.player.inventoryMenu.getCarried().isEmpty(),"Recovery and settings return do not repeat item transfer");
            report.put("preferencesUnavailablePassed",true);report.put("repairedFileExact",true);next("native_preferences_recovery_complete");return true;
        }
        return false;
    }
    private static design.inherent.reform.minecraft.client.ClientPreferences<?> settings()throws Exception{Field f=CookbookPreferences.class.getDeclaredField("preferences");f.setAccessible(true);return (design.inherent.reform.minecraft.client.ClientPreferences<?>)f.get(null);}
    private static void keyboard(String label)throws Exception {
        Field f=com.pockyl.diegesis.impl.client.focus.FocusScreen.class.getDeclaredField("overlay");f.setAccessible(true);Object o=f.get(null);require(o!=null,"Original overlay exists");Field b=o.getClass().getDeclaredField("buttons");b.setAccessible(true);
        if (!label.equals("Actions") && ((List<?>)b.get(o)).stream().noneMatch(v -> ((Button)v).getMessage().getString().equals(label))) keyboard("Actions");
        for(int n=0;n<16;n++){
            Minecraft.getInstance().screen.keyPressed(GLFW.GLFW_KEY_TAB,0,0);
            for(Object v:(List<?>)b.get(o)){Button button=(Button)v;if(button.isFocused()&&button.getMessage().getString().equals(label)){require(button.active,"Actual enabled keyboard action: "+label);Minecraft.getInstance().screen.keyPressed(GLFW.GLFW_KEY_ENTER,0,0);return;}}
        }
        throw new IllegalStateException("Could not reach original book control by Tab: "+label);
    }
    private static List<AbstractWidget> widgets(ContainerEventHandler c){List<AbstractWidget> out=new ArrayList<>();for(GuiEventListener child:c.children()){if(child instanceof AbstractWidget w)out.add(w);if(child instanceof ContainerEventHandler nested)out.addAll(widgets(nested));}return out;}
    private static void click(String label){var w=widgets(Minecraft.getInstance().screen).stream().filter(x->x.active&&x.visible&&x.getMessage().getString().equals(label)).findFirst().orElseThrow();clickWidget(w);}
    private static void clickWidget(AbstractWidget w){var s=Minecraft.getInstance().screen;double x=w.getX()+w.getWidth()/2.0,y=w.getY()+w.getHeight()/2.0;s.mouseMoved(x,y);s.mouseClicked(x,y,0);s.mouseReleased(x,y,0);}
    private static void capture(String name){var mc=Minecraft.getInstance();net.minecraft.client.Screenshot.grab(Path.of(System.getProperty("cookingthebook.reportRoot")).toFile(),name,mc.getMainRenderTarget(),ignored -> {});}
    private static void next(String name){observations.add(Map.of("name",name,"phase",phase));phase++;wait=0;}
    private static void require(boolean ok,String why){if(!ok)throw new IllegalStateException(why);}
    private NativeUnavailableJourney(){}
}
