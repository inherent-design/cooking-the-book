package design.inherent.cooking_the_book.nativetest;

import com.pockyl.diegesis.api.client.DiegesisClient;
import com.pockyl.diegesis.api.client.StationView;
import com.pockyl.diegesis.impl.client.focus.FocusScreen;
import design.inherent.cooking_the_book.client.CookbookPreferences;
import design.inherent.reform.definition.DocumentId;
import design.inherent.reform.definition.FieldPath;
import design.inherent.reform.minecraft.client.ClientEditingWorkflow;
import design.inherent.reform.minecraft.client.ClientEditor;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.nbt.CompoundTag;

/** Real settings Save and held-session reopen; a second JVM consumes the first one's saved row mode. */
final class NativeNutritionJourney {
    private static final DocumentId DOCUMENT=new DocumentId("cooking_the_book","client");
    private static final FieldPath MODE=FieldPath.ROOT.field("nutrition_numbers");
    private static int phase,wait,cycles;
    private static StationView original;
    private static CompoundTag state;
    private static String originalFile;
    private static ClientEditingWorkflow workflow;
    private static ClientEditor<?> editor;
    private static final List<String> observations=new ArrayList<>();
    static boolean tick(StationView view,Map<String,Object> report,boolean reader)throws Exception {
        var mc=Minecraft.getInstance();report.put("nutritionPhase",phase);report.put("observations",observations);
        if(++wait<12)return false;
        if(wait>400)throw new IllegalStateException("Nutrition settings phase timed out: "+phase);
        boolean target=reader;
        if(phase==0) {
            original=view;state=view.state().save(mc.level.registryAccess());originalFile=Files.readString(file());
            require(CookbookPreferences.current().orElseThrow().nutrition() == design.inherent.cooking_the_book.CookbookSettings.Nutrition.NUMBERS==!reader,"Legacy defaults to numbers; fresh reader restores saved row mode");
            var values=com.google.gson.JsonParser.parseString(originalFile).getAsJsonObject().getAsJsonObject("values");
            if(reader)require(values.has("nutrition_numbers")&&!values.get("nutrition_numbers").getAsBoolean(),"Second JVM reads actual saved false");
            else require(!values.has("nutrition_numbers"),"Original legacy file needs no migration to use numeric default");
            NativeDetailChecks.check(view,source(),report);capture(reader?"fresh-row.png":"default-summary.png");
            NativeCookbookJourney.button("Settings");next(reader?"fresh_jvm_restores_actual_saved_row":"old_file_defaults_numeric_without_rewrite");
        } else if(phase==1) {
            workflow=(ClientEditingWorkflow)staticField(CookbookPreferences.class,"childWorkflow");clickButton("Cooking: The Book settings");next("original_workflow_document");
        } else if(phase==2) {
            try{editor=workflow.editor(DOCUMENT);}catch(IllegalStateException pending){return false;}
            if(!editor.canSubmit())return false;
            require(editor.form().focusField(MODE),"Actual nutrition field can be focused");next("nutrition_field_focused");
        } else if(phase==3) {
            var control=(AbstractWidget)editor.form().fieldControl(MODE).orElseThrow();
            String wanted=reader?"Default (On)":"Off";
            if(!control.getMessage().getString().equals(wanted)) {
                require(++cycles<=3,"Native boolean choices must reach "+wanted+", got "+control.getMessage().getString());click(control);wait=0;return false;
            }
            require(CookbookPreferences.current().orElseThrow().nutrition() == design.inherent.cooking_the_book.CookbookSettings.Nutrition.NUMBERS==!reader,"Draft does not apply early");
            require(Files.readString(file()).equals(originalFile),"Draft does not write early");next("explicit_draft_mode_without_file_or_effective_change");
        } else if(phase==4) {
            if(!editor.dirty()||!editor.canSubmit())return false;clickButton("Save and apply");next("native_save_and_apply");
        } else if(phase==5) {
            if(editor.busy()||editor.dirty()||editor.view().lastReceipt().isEmpty())return false;
            require(CookbookPreferences.current().orElseThrow().nutrition() == design.inherent.cooking_the_book.CookbookSettings.Nutrition.NUMBERS==target,"Saved mode publishes through original owner");
            var values=com.google.gson.JsonParser.parseString(Files.readString(file())).getAsJsonObject().getAsJsonObject("values");
            require((values.has("nutrition_numbers")?values.get("nutrition_numbers").getAsBoolean():true)==target,"Serialized mode agrees, including omitted default");
            capture(reader?"numbers-saved.png":"row-saved.png");mc.screen.onClose();next("saved_file_and_effective_mode_agree");
        } else if(phase==6) {
            if(!DiegesisClient.isStationScreen(mc.screen))return false;
            require(view==original,"Settings return retains original held session");
            require(((design.inherent.cooking_the_book.CookbookSettings.Values)field(source(),"previousPreferences")).nutrition() == design.inherent.cooking_the_book.CookbookSettings.Nutrition.NUMBERS==target,"Already-open book publishes the saved mode");
            require(state.equals(view.state().save(mc.level.registryAccess())),"Presentation save does not mutate book state");
            NativeDetailChecks.check(view,source(),report);capture(reader?"summary-after-save.png":"row-after-save.png");
            mc.screen.onClose();next("same_book_changes_presentation_after_save");
        } else if(phase==8) {
            if(view==original)return false;
            require(CookbookPreferences.current().orElseThrow().nutrition() == design.inherent.cooking_the_book.CookbookSettings.Nutrition.NUMBERS==target,"Reopened session keeps saved mode");
            require(state.equals(view.state().save(mc.level.registryAccess())),"Reopened book data unchanged");
            NativeDetailChecks.check(view,source(),report);capture(reader?"reopened-summary.png":"reopened-row.png");
            report.put("nutritionSettingsPassed",true);report.put("reader",reader);observations.add("new_held_session_uses_saved_presentation");return true;
        }
        return false;
    }
    static void closed(){if(phase==7 && Minecraft.getInstance().screen==null && ++wait>15){NativeClientSmoke.requestUse();phase=8;wait=0;}}
    private static Object source()throws Exception{return field(staticField(FocusScreen.class,"overlay"),"source");}
    private static Path file(){return Minecraft.getInstance().gameDirectory.toPath().resolve("config/cooking_the_book/client.json");}
    private static void clickButton(String label){var control=widgets(Minecraft.getInstance().screen).stream().filter(w->w.visible&&w.active&&w.getMessage().getString().equals(label)).findFirst().orElseThrow(()->new IllegalStateException("No enabled "+label));click(control);}
    private static void click(AbstractWidget control){double x=control.getX()+control.getWidth()/2.0,y=control.getY()+control.getHeight()/2.0;FocusScreen.forcedMouse=new double[]{x,y};var screen=Minecraft.getInstance().screen;screen.mouseMoved(x,y);screen.mouseClicked(x,y,0);screen.mouseReleased(x,y,0);}
    private static List<AbstractWidget> widgets(ContainerEventHandler parent){var result=new ArrayList<AbstractWidget>();for(GuiEventListener child:parent.children()){if(child instanceof AbstractWidget widget)result.add(widget);if(child instanceof ContainerEventHandler nested)result.addAll(widgets(nested));}return result;}
    private static Object staticField(Class<?> type,String name)throws Exception{Field f=type.getDeclaredField(name);f.setAccessible(true);return f.get(null);}
    private static Object field(Object object,String name)throws Exception{Field f=object.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(object);}
    private static void capture(String name){var mc=Minecraft.getInstance();net.minecraft.client.Screenshot.grab(Path.of(System.getProperty("cookingthebook.reportRoot")).toFile(),name,mc.getMainRenderTarget(),ignored->{});}
    private static void next(String observation){observations.add(observation);phase++;wait=0;}
    private static void require(boolean okay,String message){if(!okay)throw new IllegalStateException(message);}
    private NativeNutritionJourney(){}
}
