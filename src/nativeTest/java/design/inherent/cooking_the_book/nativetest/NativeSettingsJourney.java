package design.inherent.cooking_the_book.nativetest;

import com.google.gson.JsonParser;
import com.pockyl.diegesis.api.client.StationView;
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
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.nbt.CompoundTag;
import org.lwjgl.glfw.GLFW;

/** Existing settings over actual controls and the original file owner; no direct preference writes. */
final class NativeSettingsJourney {
    private static final DocumentId DOCUMENT = new DocumentId("cooking_the_book", "client");
    private static final design.inherent.cooking_the_book.CookbookSettings.Values SAVED = new design.inherent.cooking_the_book.CookbookSettings.Values(2, false, true, 110, 42, design.inherent.cooking_the_book.CookbookSettings.Nutrition.NUMBERS,100,100,12);
    private static final List<Map<String, Object>> observations = new ArrayList<>();
    private static int phase, wait;
    private static ClientEditingWorkflow workflow;
    private static ClientEditor<?> editor;
    private static StationView original;
    private static CompoundTag state;
    private static long version;

    static boolean tick(StationView view, Map<String,Object> report, boolean reader) throws Exception {
        var mc = Minecraft.getInstance();
        report.put("settingsPhase", phase); report.put("observations", observations);
        if (++wait < 10) return false;
        if (phase == 0) {
            original = view; state = view.state().save(mc.level.registryAccess());
            if (reader) {
                require(CookbookPreferences.current().orElseThrow().equals(SAVED), "Fresh JVM restores the actual saved preferences");
                require(!view.isInventoryOpen(), "Saved drawer preference applies on fresh opening");
                require(sourceLimit() == 2, "Saved missing limit applies to actual book source");
                observe("fresh_jvm_saved_preferences_and_actual_drawer_source"); report.put("settingsReaderPassed",true); return true;
            }
            require(CookbookPreferences.current().orElseThrow().equals(new design.inherent.cooking_the_book.CookbookSettings.Values(1,true,true,100,42,design.inherent.cooking_the_book.CookbookSettings.Nutrition.NUMBERS,100,100,12)), "Prepared fixture preferences");
            require(view.isInventoryOpen(), "Original drawer open");
            NativeCookbookJourney.button("Settings"); next("actual_book_settings_action");
        } else if (phase == 1) {
            Field f=CookbookPreferences.class.getDeclaredField("childWorkflow");f.setAccessible(true);workflow=(ClientEditingWorkflow)f.get(null);
            require(workflow!=null && workflow.screen()==mc.screen,"Own actual retained workflow");
            clickButton("Cooking: The Book settings");next("native_home_document_action");
        } else if (phase == 2) {
            try {editor=workflow.editor(DOCUMENT);}catch(IllegalStateException notReady){return false;}
            if (!editor.canSubmit()) return false;
            require(!editor.dirty(),"Original draft is clean");version=editor.view().snapshot().orElseThrow().version();
            report.put("widgets",widgets(mc.screen).stream().map(w->w.getClass().getSimpleName()+": "+w.getMessage().getString()).toList());
            var factRows = new ArrayList<Map<String,Object>>();
            for (var widget : widgets(mc.screen)) if (widget.getClass().getSimpleName().equals("EntryFactWidget") && widget.visible) {
                Field icon = widget.getClass().getDeclaredField("icon"); icon.setAccessible(true);
                var gutter = widget.getClass().getDeclaredMethod("iconWidth"); gutter.setAccessible(true);
                factRows.add(Map.of("icon", icon.get(widget).toString(), "label", widget.getMessage().getString(),
                        "gutter", gutter.invoke(widget), "bounds", List.of(widget.getX(),widget.getY(),widget.getWidth(),widget.getHeight())));
            }
            report.put("actualSettingFactRows", factRows);
            for (var expected : List.of("CLIENT", "IMMEDIATE", "REOPEN"))
                require(factRows.stream().anyMatch(row -> row.get("icon").equals(expected) && row.get("gutter").equals(10)), "Actual native fact glyph retains its declared meaning and gutter: " + expected);
            verifyFooterPlacement(report, "initial");
            capture("settings-facts.png");
            replace("missing_types","9");next("native_invalid_missing_limit_typed");
        } else if (phase == 3) {
            require(!editor.canSubmit(),"Invalid input cannot save");
            report.put("invalidDraftVersionBefore",version);report.put("invalidDraftVersionAfter",editor.view().snapshot().orElseThrow().version());
            var file=mc.gameDirectory.toPath().resolve("config/cooking_the_book/client.json");
            require(JsonParser.parseString(Files.readString(file)).getAsJsonObject().getAsJsonObject("values").get("missing_types").getAsInt()==1,"Invalid retained draft leaves the actual file unchanged");
            require(((EditBox)control("missing_types")).getValue().equals("9"),"Invalid input remains available");
            require(CookbookPreferences.current().orElseThrow().missingIngredients()==1,"Invalid draft does not publish");
            capture("settings-invalid.png");replace("missing_types","2");next("native_valid_missing_limit_typed");
        } else if (phase == 4) {
            if (!editor.dirty() || !editor.canSubmit()) return false;
            require(CookbookPreferences.current().orElseThrow().missingIngredients()==1,"Valid draft remains unapplied before Save");
            click(control("inventory_open"));replace("detail_text_size","110");next("native_reopen_and_detail_preferences_staged");
        } else if (phase == 5) {
            require(editor.dirty() && editor.canSubmit(),"All native edits form a valid retained draft");
            capture("settings-staged.png");mc.options.guiScale().set(3);mc.resizeDisplay();next("actual_gui_scale_reflow");
        } else if (phase == 6) {
            require(editor==workflow.editor(DOCUMENT) && editor.dirty(),"Narrow layout retains original editor and draft");
            require(editor.form().focusField(FieldPath.ROOT.field("missing_types")),"Narrow native field can be revealed and focused");
            require(control("missing_types") instanceof EditBox,"Narrow field remains mounted");
            verifyFooterPlacement(report, "narrow");
            capture("settings-narrow.png");clickButton("Save and apply");next("native_save_and_apply_action");
        } else if (phase == 7) {
            if(editor.busy() || editor.dirty() || editor.view().lastReceipt().isEmpty())return false;
            require(CookbookPreferences.current().orElseThrow().equals(SAVED),"Actual owner publishes saved preferences");
            var file=mc.gameDirectory.toPath().resolve("config/cooking_the_book/client.json");
            var values=JsonParser.parseString(Files.readString(file)).getAsJsonObject().getAsJsonObject("values");
            require(values.get("missing_types").getAsInt()==2 && !values.get("inventory_open").getAsBoolean() && values.get("detail_text_size").getAsInt()==110,"Actual file contains requested values");
            report.put("receipt",editor.view().lastReceipt().orElseThrow().toString());report.put("savedFile",Files.readString(file));capture("settings-saved.png");
            mc.options.guiScale().set(2);mc.resizeDisplay();mc.screen.onClose();next("saved_settings_return_to_same_book");
        } else if (phase == 8) {
            if(!com.pockyl.diegesis.api.client.DiegesisClient.isStationScreen(mc.screen))return false;
            require(view==original && view.isInventoryOpen(),"VIEW_REOPEN preference does not change current drawer");
            require(sourceLimit()==2,"Immediate missing limit applies on book update");
            require(state.equals(view.state().save(mc.level.registryAccess())),"Configuration save leaves all server book state unchanged");
            capture("book-after-save.png");mc.screen.onClose();next("actual_book_close_for_reopen_preference");
        } else if(phase==10) {
            if(view==original)return false;
            require(!view.isInventoryOpen() && sourceLimit()==2,"Reopened book applies drawer preference and missing limit");
            require(state.equals(view.state().save(mc.level.registryAccess())),"Reopening after config retains original server state");
            next("saved_reopen_preferences_observed_without_item_mutation");report.put("settingsWriterPassed",true);return true;
        }
        return false;
    }
    static void closed(Map<String,Object> report) {
        if(phase==9 && Minecraft.getInstance().screen==null && ++wait>12){NativeClientSmoke.requestUse();next("native_reopen_after_saved_preferences");}
    }
    private static AbstractWidget control(String key){return editor.form().fieldControl(FieldPath.ROOT.field(key)).orElseThrow();}
    private static void verifyFooterPlacement(Map<String,Object> report, String stage) throws Exception {
        var fields = Map.of("Default missing ingredient limit", "missing_types", "Open inventory drawer", "inventory_open",
                "Remember selected recipe", "remember_recipe", "Recipe detail text size", "detail_text_size", "Book tilt", "book_tilt");
        List<Map<String,Object>> measured = new ArrayList<>();
        for (var widget : widgets(Minecraft.getInstance().screen)) if (widget.getClass().getSimpleName().equals("EntryFactWidget") && widget.visible) {
            Field subject = widget.getClass().getDeclaredField("subject"); subject.setAccessible(true);
            String label = ((net.minecraft.network.chat.Component)subject.get(widget)).getString();
            String key = fields.get(label); require(key != null, "Native fact belongs to a declared cookbook field: " + label);
            var input = key.equals("book_tilt") ? widgets(Minecraft.getInstance().screen).stream()
                    .filter(w -> w.visible && List.of("Override", "Use default").contains(w.getMessage().getString()))
                    .findFirst().orElseThrow() : control(key);
            require(widget.getY() >= input.getY() + input.getHeight(), "Fact footer stays below its original input: " + key);
            measured.add(Map.of("field", key, "inputBottom", input.getY()+input.getHeight(), "footerTop", widget.getY(), "caption", widget.getMessage().getString()));
        }
        require(!measured.isEmpty(), "Actual native fact footers measured at " + stage);
        report.put("footerPlacement_" + stage, measured);
    }
    private static void replace(String key,String text){
        var box=(EditBox)control(key);click(box);var screen=Minecraft.getInstance().screen;
        screen.keyPressed(GLFW.GLFW_KEY_END,0,0);int old=box.getValue().length();for(int i=0;i<old;i++)screen.keyPressed(GLFW.GLFW_KEY_BACKSPACE,0,0);
        for(char c:text.toCharArray())screen.charTyped(c,0);screen.keyPressed(GLFW.GLFW_KEY_ENTER,0,0);
    }
    private static List<AbstractWidget> widgets(ContainerEventHandler container){
        List<AbstractWidget> out=new ArrayList<>();for(GuiEventListener c:container.children()){if(c instanceof AbstractWidget w)out.add(w);if(c instanceof ContainerEventHandler child)out.addAll(widgets(child));}return out;
    }
    private static void clickButton(String text){
        var matches=widgets(Minecraft.getInstance().screen).stream().filter(w->w.active&&w.visible&&w.getMessage().getString().equals(text)).toList();
        require(!matches.isEmpty(),"Actual enabled button: "+text);click(matches.getFirst());
    }
    private static void click(AbstractWidget w){var s=Minecraft.getInstance().screen;double x=w.getX()+w.getWidth()/2.0,y=w.getY()+w.getHeight()/2.0;s.mouseMoved(x,y);s.mouseClicked(x,y,0);s.mouseReleased(x,y,0);}
    private static int sourceLimit() throws Exception{
        Field o=com.pockyl.diegesis.impl.client.focus.FocusScreen.class.getDeclaredField("overlay");o.setAccessible(true);Object overlay=o.get(null);require(overlay!=null,"Own overlay restored");
        Field s=overlay.getClass().getDeclaredField("source");s.setAccessible(true);Object source=s.get(overlay);Field l=source.getClass().getDeclaredField("limit");l.setAccessible(true);return l.getInt(source);
    }
    private static void capture(String name){Screenshot.grab(Path.of(System.getProperty("cookingthebook.reportRoot")).toFile(),name,Minecraft.getInstance().getMainRenderTarget(),ignored->{});}
    private static void observe(String name){observations.add(Map.of("name",name,"phase",phase));}
    private static void next(String name){observe(name);phase++;wait=0;}
    private static void require(boolean ok,String text){if(!ok)throw new IllegalStateException(text);}
    private NativeSettingsJourney(){}
}
