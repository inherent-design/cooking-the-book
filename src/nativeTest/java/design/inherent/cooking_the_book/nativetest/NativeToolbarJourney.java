package design.inherent.cooking_the_book.nativetest;

import com.pockyl.diegesis.api.client.DiegesisClient;
import com.pockyl.diegesis.api.client.StationView;
import com.pockyl.diegesis.api.client.book.BookStyle;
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
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.nbt.CompoundTag;
import org.lwjgl.glfw.GLFW;

/** Excluded original-screen checks for filter choices, details, focus, and tilt lifecycle. */
final class NativeToolbarJourney {
    private static int phase, wait, target = 0, originalScale;
    private static StationView original;
    private static CompoundTag bookState;
    private static ClientEditingWorkflow workflow;
    private static ClientEditor<?> editor;
    private static final List<String> observations = new ArrayList<>();
    private static final FieldPath TILT_VALUE = FieldPath.ROOT.field("book_tilt").append(FieldPath.Part.VALUE);
    private static final DocumentId DOCUMENT = new DocumentId("cooking_the_book", "client");
    static boolean tick(StationView view, Map<String,Object> report) throws Exception {
        var mc = Minecraft.getInstance(); report.put("toolbarPhase",phase);report.put("observations",observations);
        if (++wait < 12) return false;
        if (wait > 500) throw new IllegalStateException("Toolbar phase timed out: " + phase);
        if (phase == 0) {
            original = view; bookState = view.state().save(mc.level.registryAccess()); originalScale = mc.options.guiScale().get();
            require(CookbookPreferences.current().orElseThrow().bookTilt()==42 && tilt(view)==-42,"Old four-field file defaults to base X -42 without resetting existing fields");
            require(CookbookPreferences.current().orElseThrow().missingTypes()==1,"Owned input missing-one default");
            require(buttons().size()==7 && buttons().stream().noneMatch(b->b.getMessage().getString().equals("Actions")),"Seven direct controls; Actions menu removed");
            for(int i=3;i<7;i++) {
                Button b=buttons().get(i);require((Boolean)field(b,"iconOnly") && b.getWidth()==24 && !b.getMessage().getString().isBlank(),"Action icon retains full native label/narration");
            }
            require(!(Boolean)field(buttons().getFirst(),"iconOnly"),"Filters retains its visible label");
            press(GLFW.GLFW_KEY_TAB,GLFW.GLFW_MOD_SHIFT);require(focused().equals("Settings"),"Reverse Tab directly reaches Settings");
            NativeCookbookJourney.button("Read recipe");
            require(tooltip(-100,-100)==null,"Pointer click does not retain a tooltip away from its button");
            mc.screen.mouseClicked(mc.getWindow().getGuiScaledWidth()-5,((Integer)field(overlay(),"bottom"))-1,0);
            require(focused().isEmpty(),"Clicking unused toolbar space clears pointer focus");
            press(GLFW.GLFW_KEY_TAB,GLFW.GLFW_MOD_SHIFT);
            require(focused().equals("Settings") && tooltip(-100,-100)!=null,"Keyboard focus still supplies tooltip and narration");
            NativeDetailChecks.check(view, field(overlay(),"source"), report);
            capture("toolbar-default.png"); NativeCookbookJourney.button("Filters");next("direct_icons_default42_keyboard_and_pointer_tooltips");
        } else if(phase==1) {
            require(buttons().size()==14,"Three source choices and four missing-ingredient choices");
            for(int value=0;value<4;value++) {
                Button choice=missing(value);require(choice.getMessage().getString().equals(Integer.toString(value)),"Numeric choice label");
                click(choice,choice.getX()+choice.getWidth()/2.0);require(limit()==value,"Actual choice selects "+value);
                require(tooltip(-100,-100)==null,"Mouse-selected choice does not leave persistent tooltip");
            }
            int first=missing(0).getX(), last=missing(3).getX()+missing(3).getWidth();
            require(first==(Integer)field(overlay(),"panelX")+5 && last==first+(Integer)field(overlay(),"panelWidth")-10,"Choice row fills the content width");
            for(int i=1;i<4;i++) {
                require(Math.abs(missing(i).getWidth()-missing(0).getWidth())<=1,"Evenly distributed widths");
                require(missing(i).getX()-(missing(i-1).getX()+missing(i-1).getWidth())==4,"Consistent row gaps");
            }
            press(GLFW.GLFW_KEY_HOME,0);press(GLFW.GLFW_KEY_LEFT,0);require(limit()==0,"Keyboard lower endpoint clamps");
            press(GLFW.GLFW_KEY_END,0);press(GLFW.GLFW_KEY_RIGHT,0);require(limit()==3,"Keyboard upper endpoint clamps");
            press(GLFW.GLFW_KEY_LEFT,0);press(GLFW.GLFW_KEY_LEFT,0);require(limit()==1,"Keyboard restores missing one");
            require(tooltip(-100,-100)!=null,"Keyboard value retains accessible tooltip");
            capture("filters-choices.png");phase=4;wait=0;observations.add("four_justified_choices_actual_click_keyboard_clamping");
        } else if(phase==4) {
            press(GLFW.GLFW_KEY_ESCAPE,0);require(focused().equals("Filters") && field(overlay(),"menu").toString().equals("NONE"),"Escape dismisses filter only and restores trigger");
            NativeCookbookJourney.button("Filters");mc.options.guiScale().set(3);mc.resizeDisplay();next("filter_dismissal_and_native_reflow");
        } else if(phase==5) {
            var widgets=new ArrayList<AbstractWidget>(buttons());int w=mc.getWindow().getGuiScaledWidth(),h=mc.getWindow().getGuiScaledHeight();
            for(var b:widgets)require(b.getX()>=4&&b.getY()>=4&&b.getX()+b.getWidth()<=w-4&&b.getY()+b.getHeight()<=h-4,"Reflow stays within native viewport: "+b.getMessage().getString());
            capture("filters-narrow.png");mc.options.guiScale().set(originalScale);mc.resizeDisplay();press(GLFW.GLFW_KEY_ESCAPE,0);NativeCookbookJourney.button("Settings");next("narrow_bounds_and_direct_settings");
        } else if(phase==6) {
            workflow=(ClientEditingWorkflow)staticField(CookbookPreferences.class,"childWorkflow");
            clickButton("Cooking: The Book settings");next("original_settings_home_entry");
        } else if(phase==7) {
            try {editor=workflow.editor(DOCUMENT);}catch(IllegalStateException pending){return false;}
            if(!editor.canSubmit())return false;
            require(editor.form().focusField(FieldPath.ROOT.field("book_tilt")),"Actual tilt field can be focused");
            clickButton("Override");phase=18;wait=0;
        } else if(phase==8) {
            require(!editor.canSubmit() && CookbookPreferences.current().orElseThrow().bookTilt()==42,"Invalid tilt stays unapplied");
            var input=com.google.gson.JsonParser.parseString(Files.readString(file())).getAsJsonObject().getAsJsonObject("values");require(!input.has("book_tilt"),"Invalid draft leaves original legacy file unchanged");
            capture("tilt-invalid.png");replace(Integer.toString(target));next("valid_endpoint_tilt_staged");
        } else if(phase==9) {
            if(!editor.dirty()||!editor.canSubmit())return false;
            clickButton("Save and apply");next("explicit_native_tilt_save");
        } else if(phase==10) {
            if(editor.busy()||editor.dirty()||editor.view().lastReceipt().isEmpty())return false;
            require(CookbookPreferences.current().orElseThrow().bookTilt()==target,"Original owner publishes requested tilt");
            var saved=com.google.gson.JsonParser.parseString(Files.readString(file())).getAsJsonObject().getAsJsonObject("values");
            require((saved.has("book_tilt")?saved.get("book_tilt").getAsInt():42)==target,"Actual file contains saved tilt, or omits default42");
            capture("tilt-saved-"+target+".png");mc.screen.onClose();next("same_workflow_save_return");
        } else if(phase==11) {
            if(!DiegesisClient.isStationScreen(mc.screen))return false;
            require(view==original,"Returning from Settings keeps existing held session");
            require(tilt(view)==(target==0?-42:target==90?0:-90),"Saved tilt does not mutate active base or compete with animation");
            require(bookState.equals(view.state().save(mc.level.registryAccess())),"Save leaves server book state unchanged");
            mc.screen.onClose();next("full_book_close_for_base_tilt");
        } else if(phase==13) {
            if(view==original)return false;
            require(tilt(view)==-target,"New held session uses requested base tilt: "+target);
            require(bookState.equals(view.state().save(mc.level.registryAccess())),"Reopen preserves same original server state");
            for(int i=0;i<9;i++){var at=view.node("tray_"+i).orElseThrow().definition().transform().pos();require(at.y()==5&&at.z()==2.2f,"Tilt leaves original tray placement unchanged");}
            capture("reopened-tilt-"+target+".png");observations.add("actual_reopen_base_x_"+(-target));original=view;
            if(target==42){report.put("toolbarPassed",true);return true;}
            target=target==0?90:42;NativeCookbookJourney.button("Settings");phase=14;wait=0;
        } else if(phase==14) {
            workflow=(ClientEditingWorkflow)staticField(CookbookPreferences.class,"childWorkflow");clickButton("Cooking: The Book settings");next("original_settings_again");
        } else if(phase==15) {
            try{editor=workflow.editor(DOCUMENT);}catch(IllegalStateException pending){return false;}
            if(!editor.canSubmit())return false;
            editor.form().focusField(FieldPath.ROOT.field("book_tilt"));phase=16;wait=0;
        }
        if(phase==18) {
            if(editor.form().fieldControl(TILT_VALUE).isEmpty())return false;
            replace("91");observations.add("out_of_range_tilt_draft");phase=8;wait=0;
        } else if(phase==16) {
            if(editor.form().fieldControl(TILT_VALUE).isEmpty())return false;
            replace(Integer.toString(target));phase=9;wait=0;
        }
        return false;
    }
    static void closed(){if(phase==12&&Minecraft.getInstance().screen==null&&++wait>15){NativeClientSmoke.requestUse();next("native_use_reopens_new_scene");}}
    private static float tilt(StationView v){return v.node(BookStyle.DEFAULT.node()).orElseThrow().definition().transform().rotation().x();}
    private static Path file(){return Minecraft.getInstance().gameDirectory.toPath().resolve("config/cooking_the_book/client.json");}
    private static void replace(String text){var box=(EditBox)editor.form().fieldControl(TILT_VALUE).orElseThrow();click(box,box.getX()+box.getWidth()/2.0);var screen=Minecraft.getInstance().screen;screen.keyPressed(GLFW.GLFW_KEY_END,0,0);int old=box.getValue().length();for(int i=0;i<old;i++)screen.keyPressed(GLFW.GLFW_KEY_BACKSPACE,0,0);for(char c:text.toCharArray())screen.charTyped(c,0);screen.keyPressed(GLFW.GLFW_KEY_ENTER,0,0);}
    private static void clickButton(String text){var b=widgets(Minecraft.getInstance().screen).stream().filter(w->w.visible&&w.active&&w.getMessage().getString().equals(text)).findFirst().orElseThrow(()->new IllegalStateException("No enabled "+text));click(b,b.getX()+b.getWidth()/2.0);}
    private static List<AbstractWidget> widgets(ContainerEventHandler c){var out=new ArrayList<AbstractWidget>();for(GuiEventListener child:c.children()){if(child instanceof AbstractWidget w)out.add(w);if(child instanceof ContainerEventHandler nested)out.addAll(widgets(nested));}return out;}
    private static void click(AbstractWidget b,double x){move(x,b.getY()+b.getHeight()/2.0);var s=Minecraft.getInstance().screen;s.mouseClicked(x,b.getY()+b.getHeight()/2.0,0);s.mouseReleased(x,b.getY()+b.getHeight()/2.0,0);}
    private static void move(double x,double y){FocusScreen.forcedMouse=new double[]{x,y};Minecraft.getInstance().screen.mouseMoved(x,y);}
    private static Object staticField(Class<?> c,String name)throws Exception{Field f=c.getDeclaredField(name);f.setAccessible(true);return f.get(null);}
    private static Object field(Object o,String name)throws Exception{Field f=o.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(o);}
    private static Object overlay()throws Exception{return staticField(FocusScreen.class,"overlay");}
    @SuppressWarnings("unchecked") private static List<Button> buttons()throws Exception{return (List<Button>)field(overlay(),"buttons");}
    private static Button missing(int value)throws Exception{return buttons().stream().filter(b->b.getMessage().getString().equals(Integer.toString(value))).findFirst().orElseThrow();}
    private static Object tooltip(int x,int y)throws Exception{Object o=overlay();var m=o.getClass().getDeclaredMethod("tooltipButton",int.class,int.class);m.setAccessible(true);return m.invoke(o,x,y);}
    private static int limit()throws Exception{return (Integer)field(field(overlay(),"source"),"limit");}
    private static String focused()throws Exception{return buttons().stream().filter(Button::isFocused).map(b->b.getMessage().getString()).findFirst().orElse("");}
    private static void press(int key,int modifiers){Minecraft.getInstance().screen.keyPressed(key,0,modifiers);}
    private static void capture(String name){var mc=Minecraft.getInstance();net.minecraft.client.Screenshot.grab(Path.of(System.getProperty("cookingthebook.reportRoot")).toFile(),name,mc.getMainRenderTarget(),ignored->{});}
    private static void next(String observation){observations.add(observation);phase++;wait=0;}
    private static void require(boolean okay,String message){if(!okay)throw new IllegalStateException(message);}
    private NativeToolbarJourney(){}
}
