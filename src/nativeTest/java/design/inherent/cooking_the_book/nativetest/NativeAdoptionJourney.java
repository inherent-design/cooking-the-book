package design.inherent.cooking_the_book.nativetest;

import com.pockyl.diegesis.api.client.StationView;
import com.pockyl.diegesis.api.client.book.BookStyle;
import com.pockyl.diegesis.impl.client.focus.FocusScreen;
import design.inherent.cooking_the_book.*;
import design.inherent.cooking_the_book.client.CookbookPreferences;
import design.inherent.diegesisbook.BookBinding;
import design.inherent.reform.definition.*;
import design.inherent.reform.minecraft.client.*;
import java.nio.file.*;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.components.events.*;
import org.lwjgl.glfw.GLFW;

/** Original preferences owner/form/managed-host input, not a second settings writer or packet simulator. */
final class NativeAdoptionJourney {
    private static final CookbookSettings.Values SAVED = new CookbookSettings.Values(2,false,false,101,37,CookbookSettings.Nutrition.ICONS,100,100,12);
    private static int phase, wait, gesture, discard, filterStep;
    private static AbstractWidget slider, segments;
    private static Object originalSource;
    private static StationView original;
    private static ClientEditingWorkflow workflow;
    private static ClientEditor<?> editor;
    private static byte[] fileBefore;
    private static UUID bookId;
    private static Button oldSourceButton;
    private static long sourceRevision;
    private static List<net.minecraft.world.item.ItemStack> items;
    private static final List<String> observations = new ArrayList<>();
    static boolean tick(StationView view, Map<String,Object> report, boolean reader) throws Exception {
        var mc=Minecraft.getInstance();report.put("adoptionPhase",phase);report.put("adoptionObservations",observations);
        if(!report.containsKey("reformRuntimePath")){var info=net.neoforged.fml.ModList.get().getModContainerById("reform").orElseThrow().getModInfo();report.put("reformVersion",info.getVersion().toString());report.put("reformRuntimePath",info.getOwningFile().getFile().getFilePath().toString());}
        if(++wait<12)return false;
        if(System.getProperty("cookingthebook.nativeScenario","").startsWith("adoptionView"))return viewSettings(view,report);
        boolean directSettings=System.getProperty("cookingthebook.nativeScenario", "").startsWith("settingsUx");
        if(reader){
            require(CookbookPreferences.current().orElseThrow().equals(SAVED),"Fresh JVM reads actual saved preferences");
            require(!view.isInventoryOpen() && sourceLimit()==2,"Fresh book consumes saved drawer and missing default");
            require(Math.abs(tilt(view)+37)<.01,"Fresh scene uses the saved negative-X tilt");
            if(phase==0){
                original=view;bookId=view.state().data().getUUID("book_id");items=mc.player.getInventory().items.stream().map(net.minecraft.world.item.ItemStack::copy).toList();fileBefore=Files.readAllBytes(file());sourceRevision=view.state().data().getLong(CookbookLogic.REVISION);
                report.put("savedPreferences",CookbookPreferences.current().orElseThrow().toString());report.put("freshSavedBookId",bookId.toString());project(view,directSettings?"settings":"filters");next(directSettings?"fresh_reader_settings_bookmark":"fresh_reader_filter_bookmark");return false;
            }
            if(phase==1){NativeExtensionJourney.click(0);next("fresh_reader_open_same_book_child");return false;}
            if(phase==2 && directSettings){
                var field=CookbookPreferences.class.getDeclaredField("workflow");field.setAccessible(true);workflow=(ClientEditingWorkflow)field.get(null);
                require(workflow.navigation().current().isPresent() && !(workflow.navigation().current().orElseThrow() instanceof ClientDestination.Home),"Fresh reader directly opens document rather than Home");
                try{editor=workflow.editor(CookbookSettings.SCHEMA);}catch(IllegalStateException pending){return false;}
                if(!editor.canSubmit())return false;
                require(!editor.dirty()&&Arrays.equals(fileBefore,Files.readAllBytes(file())),"Fresh direct entry does not write or dirty the saved source");
                focus("nutrition");require(control("nutrition").getMessage().getString().contains("Icon row"),"Saved ICONS is presented as Icon row");
                capture("settings-ux-fresh.png");mc.screen.onClose();next("fresh_direct_settings_done");return false;
            }
            if(phase==2){
                require(mc.screen.getClass().getName().startsWith("design.inherent.reform."),"Fresh reader opens actual managed Filters");
                var row=widgets(mc.screen).stream().filter(w->w.active&&w.visible&&w.getClass().getSimpleName().equals("ChoiceListWidget")&&w.getMessage().getString().equals("Missing ingredients upto")).findFirst().orElseThrow();
                double x=row.getX()+row.getWidth()*2.5/4,y=row.getY()+row.getHeight()/2.;mc.screen.mouseMoved(x,y);mc.screen.mouseClicked(x,y,0);mc.screen.mouseReleased(x,y,0);mc.screen.keyPressed(GLFW.GLFW_KEY_ESCAPE,0,0);next("native_escape_from_focused_choice");return false;
            }
            if(!(mc.screen instanceof FocusScreen))return false;
            require(view==original&&view.state().data().getLong(CookbookLogic.REVISION)==sourceRevision&&Arrays.equals(fileBefore,Files.readAllBytes(file())),"Closing child returns to same book without source or preference writes");conserved(view);capture("adoption-fresh-reader.png");report.put(directSettings?"readerSettingsReturned":"readerEscapeReturned",true);report.put("adoptionReaderPassed",true);return true;
        }
        switch(phase){
            case 0 -> {sourceLimit();original=view;bookId=view.state().data().getUUID("book_id");report.put("originalBookId",bookId.toString());items=mc.player.getInventory().items.stream().map(net.minecraft.world.item.ItemStack::copy).toList();require(CookbookPreferences.current().orElseThrow().equals(CookbookSettings.SCHEMA.defaults()),"New alpha defaults are actually active");fileBefore=Files.readAllBytes(file());if(directSettings){project(view,"settings");observations.add("project_original_settings_bookmark");phase=7;wait=0;}else{project(view,"filters");next("project_actual_filter_bookmark");}}
            case 1 -> {NativeExtensionJourney.click(0);next("open_managed_filters_from_native_book");}
            case 2 -> {
                require(mc.screen.getClass().getName().startsWith("design.inherent.reform."),"Actual managed native child opens");
                segments=widgets(mc.screen).stream().filter(w->w.visible&&w.active&&w.getClass().getSimpleName().equals("ChoiceListWidget")&&w.getMessage().getString().equals("Missing ingredients upto")).findFirst().orElseThrow();
                require(segments.getWidth()>=80&&segments.getHeight()>=20,"Four-way native row has its declared control offer");
                report.put("filterSegments",Map.of("x",segments.getX(),"y",segments.getY(),"width",segments.getWidth(),"height",segments.getHeight(),"choices",4,"geometry","One horizontal native target; equal subdivisions verified against frozen drawSegments source and original screenshot"));
                oldSourceButton=(Button)button("Tray only");click(oldSourceButton);next("native_source_request_sent");}
            case 3 -> {
                if(!CookbookLogic.sourceMode(view.state().data()).equals("tray"))return false;
                int[] expected={0,1,2,3,0,0,3,3,2,3,0,3};
                int[] keys={GLFW.GLFW_KEY_HOME,GLFW.GLFW_KEY_LEFT,GLFW.GLFW_KEY_END,GLFW.GLFW_KEY_RIGHT,GLFW.GLFW_KEY_LEFT,GLFW.GLFW_KEY_RIGHT,GLFW.GLFW_KEY_HOME,GLFW.GLFW_KEY_END};
                if(filterStep==0)sourceRevision=view.state().data().getLong(CookbookLogic.REVISION);
                else{require(sourceLimit()==expected[filterStep-1],"Original local value follows native segmented input step "+filterStep);observations.add("native_segment_"+(filterStep<=4?"pointer":"key")+"_accepted_"+expected[filterStep-1]);}
                if(filterStep<expected.length){
                    if(filterStep<4){double x=segments.getX()+segments.getWidth()*(filterStep+.5)/4,y=segments.getY()+segments.getHeight()/2.;mc.screen.mouseMoved(x,y);mc.screen.mouseClicked(x,y,0);mc.screen.mouseReleased(x,y,0);}
                    else{mc.screen.keyPressed(keys[filterStep-4],0,0);mc.screen.keyReleased(keys[filterStep-4],0,0);}
                    filterStep++;wait=0;return false;
                }
                next("server_selected_source_and_original_owned_segmented_choice");}
            case 4 -> {require(sourceLimit()==3,"Actual local browsing limit changes");require(view.state().data().getLong(CookbookLogic.REVISION)==sourceRevision,"Missing limit does not manufacture a server edit");require(Arrays.equals(fileBefore,Files.readAllBytes(file())),"Filters do not save preferences");capture("adoption-filters.png");click(button("Back"));next("managed_back_to_original_book");}
            case 5 -> {if(!(mc.screen instanceof FocusScreen))return false;require(view==original,"Same held station returns from managed child");oldSourceButton.onPress();segments.setFocused(true);segments.keyPressed(GLFW.GLFW_KEY_HOME,0,0);next("invoke_retired_source_and_segment_offers");}
            case 6 -> {require(view.state().data().getLong(CookbookLogic.REVISION)==sourceRevision&&sourceLimit()==3,"Retired callbacks cannot change book or local browsing state");conserved(view);project(view,"settings");next("project_settings_bookmark");}
            case 7 -> {NativeExtensionJourney.click(0);next("open_same_owner_settings_workflow");}
            case 8 -> {var f=CookbookPreferences.class.getDeclaredField("workflow");f.setAccessible(true);workflow=(ClientEditingWorkflow)f.get(null);require(workflow!=null&&workflow.screen()==mc.screen,"Actual role-backed workflow retained");if(directSettings){require(workflow.navigation().current().isPresent()&&!(workflow.navigation().current().orElseThrow() instanceof ClientDestination.Home),"First settings entry is the actual document, not Home");require(Arrays.equals(fileBefore,Files.readAllBytes(file())),"Direct opening leaves the existing source byte-exact");next("direct_original_document_without_home_card");}else{click(button("Cooking: The Book settings"));next("open_authored_document");}}
            case 9 -> {try{editor=workflow.editor(DocumentId.parse("cooking_the_book:preferences"));}catch(IllegalStateException pending){return false;}if(!editor.canSubmit())return false;require(!editor.dirty(),"Fresh form is clean");capture("adoption-settings-wide.png");focus("textScale");next("reveal_canonical_numeric_field");}
            case 10 -> {
                if(gesture==0){report.put("numericWidgets",widgets(mc.screen).stream().filter(w->w.visible).map(w->Map.of("class",w.getClass().getSimpleName(),"text",w.getMessage().getString(),"x",w.getX(),"y",w.getY())).toList());slider=widgets(mc.screen).stream().filter(w->w.visible&&w.active&&w.getClass().getSimpleName().equals("ScalarSliderWidget")&&w.getY()==number("textScale").getY()).findFirst().orElseThrow();double x=slider.getX()+slider.getWidth()/2.,y=slider.getY()+slider.getHeight()/2.;mc.screen.mouseMoved(x,y);report.put("sliderPressWindowActive",mc.isWindowActive());report.put("sliderPressHandled",mc.screen.mouseClicked(x,y,0));report.put("sliderAfterPress",Map.of("x",slider.getX(),"y",slider.getY(),"focused",slider.isFocused(),"label",slider.getMessage().getString()));gesture++;wait=0;return false;}
                if(gesture==1){double x=slider.getX()+slider.getWidth()*.8,y=slider.getY()+slider.getHeight()/2.;report.put("sliderDragWindowActive",mc.isWindowActive());report.put("sliderBeforeDrag",Map.of("x",slider.getX(),"y",slider.getY(),"focused",slider.isFocused(),"label",slider.getMessage().getString(),"current",widgets(mc.screen).stream().anyMatch(w->w==slider)));report.put("sliderDragHandled",mc.screen.mouseDragged(x,y,0,slider.getWidth()*.3,0));gesture++;wait=0;return false;}
                if(gesture==2){report.put("sliderProposal",slider.getMessage().getString());require(!slider.getMessage().getString().startsWith("100 "),"Actual slider preview changes before cancellation");require(!editor.dirty()&&number("textScale").getValue().equals("100"),"Slider proposal does not accept the field or save");mc.screen.keyPressed(GLFW.GLFW_KEY_ESCAPE,0,0);mc.screen.mouseReleased(slider.getX()+slider.getWidth()*.8,slider.getY()+slider.getHeight()/2.,0);gesture++;wait=0;return false;}
                require(workflow.screen()==mc.screen&&!editor.dirty()&&number("textScale").getValue().equals("100")&&Arrays.equals(fileBefore,Files.readAllBytes(file())),"Escape cancels actual slider proposal and preserves owner/file");observations.add("native_slider_preview_escape_without_acceptance");report.put("textControl",control("textScale").getClass().getName());replace("textScale","121");next("native_invalid_raw_input");}
            case 11 -> {require(!editor.canSubmit()&&number("textScale").getValue().equals("121"),"Invalid raw value remains visible and blocks Save");require(CookbookPreferences.current().orElseThrow().textScale()==100&&Arrays.equals(fileBefore,Files.readAllBytes(file())),"Invalid draft neither publishes nor writes");capture("adoption-invalid.png");replace("textScale","100");next("repair_to_original_value");}
            case 12 -> {if(!editor.canSubmit()||editor.dirty())return false;replace("textScale","101");next("native_exact_nonpreset_value");}
            case 13 -> {if(!editor.canSubmit()||!editor.dirty())return false;click(starts("Document actions"));next("open_document_history_menu");}
            case 14 -> {click(button("Undo"));next("native_original_undo");}
            case 15 -> {if(editor.busy())return false;require(number("textScale").getValue().equals("100"),"Undo restores original exact number");click(starts("Document actions"));next("open_redo_menu");}
            case 16 -> {click(button("Redo"));next("native_original_redo");}
            case 17 -> {
                if(editor.busy()||!editor.canSubmit())return false;
                if(discard==0){require(number("textScale").getValue().equals("101"),"Redo restores non-preset number");click(button("Revert"));discard++;wait=0;return false;}
                if(discard==1){if(editor.dirty())return false;require(number("textScale").getValue().equals("100")&&Arrays.equals(fileBefore,Files.readAllBytes(file()))&&CookbookPreferences.current().orElseThrow().equals(CookbookSettings.SCHEMA.defaults()),"Revert cancels the original draft without saving or applying");observations.add("native_revert_discards_unsaved_edit");replace("textScale","101");discard++;wait=0;return false;}
                if(!editor.dirty())return false;focus("missingIngredients");next("reveal_offered_missing_choices");}
            case 18 -> {cycle("missingIngredients",1);next("native_missing_default_choice");}
            case 19 -> {focus("nutrition");next("reveal_nutrition_choices");}
            case 20 -> {var c=control("nutrition");report.put("nutritionBeforeClick",Map.of("text",c.getMessage().getString(),"x",c.getX(),"y",c.getY(),"width",c.getWidth(),"height",c.getHeight(),"screenHeight",mc.screen.height));cycle("nutrition",1);next("native_named_nutrition_choice");}
            case 21 -> {var c=control("nutrition");report.put("nutritionAfterClick",Map.of("text",c.getMessage().getString(),"x",c.getX(),"y",c.getY(),"width",c.getWidth(),"height",c.getHeight(),"screenHeight",mc.screen.height));if(directSettings)require(c.getMessage().getString().contains("Icon row"),"Display label is Icon row without changing its codec");focus("openInventory");next("reveal_drawer_toggle");}
            case 22 -> {cycle("openInventory",1);next("native_drawer_choice");}
            case 23 -> {focus("rememberSelection");next("reveal_memory_toggle");}
            case 24 -> {cycle("rememberSelection",1);next("native_memory_choice");}
            case 25 -> {focus("tilt");next("reveal_tilt_slider_with_exact_input");}
            case 26 -> {replace("tilt","37");next("native_exact_tilt_value");}
            case 27 -> {if(!editor.canSubmit()||!editor.dirty())return false;require(CookbookPreferences.current().orElseThrow().equals(CookbookSettings.SCHEMA.defaults()),"All edits remain draft until Save");mc.options.guiScale().set(3);mc.resizeDisplay();focus("tilt");next("actual_narrow_reflow_retains_editor");}
            case 28 -> {require(editor==workflow.editor(DocumentId.parse("cooking_the_book:preferences")),"Reflow retains exact editor");require(number("tilt").getValue().equals("37"),"Narrow reflow retains exact input");report.put("settingsWidgets",widgets(mc.screen).stream().filter(w->w.visible).map(w->Map.of("type",w.getClass().getSimpleName(),"text",w.getMessage().getString(),"x",w.getX(),"y",w.getY(),"w",w.getWidth(),"h",w.getHeight())).toList());capture("adoption-narrow.png");click(button("Save and apply"));next("native_explicit_save");}
            case 29 -> {if(editor.busy()||editor.dirty()||editor.view().lastReceipt().isEmpty())return false;report.put("actualPreferences",CookbookPreferences.current().orElseThrow().toString());require(CookbookPreferences.current().orElseThrow().equals(SAVED),"Original role publishes all nine saved values");report.put("saveReceipt",editor.view().lastReceipt().orElseThrow().toString());report.put("savedFile",Files.readString(file()));capture("adoption-saved.png");mc.options.guiScale().set(2);mc.resizeDisplay();mc.screen.onClose();next("return_from_saved_settings");}
            case 30 -> {if(!(mc.screen instanceof FocusScreen))return false;require(view==original&&view.isInventoryOpen(),"Opening preference does not replace active drawer");require(Math.abs(tilt(view)+42)<.01,"Saving tilt leaves original scene base intact");require(sourceLimit()==2,"Immediate preference reaches book publication");conserved(view);capture("adoption-book-after-save.png");mc.screen.onClose();next("close_for_reopen_consumption");}
            case 32 -> {if(view==original)return false;require(!view.isInventoryOpen()&&sourceLimit()==2,"New opening consumes drawer and default limit");require(Math.abs(tilt(view)+37)<.01,"New opening uses exact saved base tilt");require(view.state().data().getUUID("book_id").equals(bookId),"Same actual book identity survives child/settings/reopen");conserved(view);capture("adoption-reopened.png");report.put("adoptionWriterPassed",true);return true;}
        }
        return false;
    }
    private static CookbookSettings.Values viewBefore,viewSaved;
    private static float oldBookScale,oldTraySize;
    private static net.minecraft.nbt.CompoundTag viewStateBefore;
    private static boolean viewSettings(StationView view,Map<String,Object> report)throws Exception {
        var mc=Minecraft.getInstance();
        switch(phase) {
            case 0 -> {original=view;viewBefore=CookbookPreferences.current().orElseThrow();fileBefore=Files.readAllBytes(file());
                if(System.getProperty("cookingthebook.nativeScenario","").equals("adoptionViewCompact")) {
                    try(var stack=org.lwjgl.system.MemoryStack.stackPush()) {
                        var w=stack.mallocInt(1);var h=stack.mallocInt(1);GLFW.glfwGetWindowSize(mc.getWindow().getWindow(),w,h);
                        float sx=(float)mc.getWindow().getWidth()/w.get(0),sy=(float)mc.getWindow().getHeight()/h.get(0);
                        GLFW.glfwSetWindowSize(mc.getWindow().getWindow(),Math.round(1920/sx),Math.round(1080/sy));
                    }
                    mc.options.guiScale().set(5);mc.resizeDisplay();
                }
                viewStateBefore=view.state().save(view.level().registryAccess());bookId=view.state().data().getUUID("book_id");items=mc.player.getInventory().items.stream().map(net.minecraft.world.item.ItemStack::copy).toList();
                oldBookScale=view.node(BookStyle.DEFAULT.node()).orElseThrow().definition().transform().scale().x();oldTraySize=view.node("tray_0").orElseThrow().definition().slot().orElseThrow().shownItemSize()*oldBookScale;
                if(System.getProperty("cookingthebook.nativeScenario","").equals("adoptionViewCompact")) {require(viewBefore.equals(CookbookSettings.SCHEMA.defaults())&&Math.abs(oldBookScale-.918f)<.001f,"Declared upgrade publishes normalized100percent book and defaultgap12");report.put("normalizedViewDefaults",Map.of("bookScale",viewBefore.bookScale(),"trayGap",viewBefore.trayGap(),"worldBookScale",oldBookScale));}
                viewSaved=new CookbookSettings.Values(viewBefore.missingIngredients(),viewBefore.openInventory(),viewBefore.rememberSelection(),viewBefore.textScale(),viewBefore.tilt(),viewBefore.nutrition(),90,110,8);
                project(view,"settings");next("project_original_settings");}
            case 1 -> {NativeExtensionJourney.click(0);next("open_original_settings");}
            case 2 -> {var f=CookbookPreferences.class.getDeclaredField("workflow");f.setAccessible(true);workflow=(ClientEditingWorkflow)f.get(null);try{editor=workflow.editor(CookbookSettings.SCHEMA);}catch(IllegalStateException pending){return false;}if(!editor.canSubmit())return false;require(!editor.dirty(),"View settings open clean");focus("bookScale");next("reveal_book_size");}
            case 3 -> {if(System.getProperty("cookingthebook.nativeScenario","").equals("adoptionViewCompact"))singleRow("bookScale",report);replace("bookScale","131");next("invalid_book_size_draft");}
            case 4 -> {require(!editor.canSubmit()&&Arrays.equals(fileBefore,Files.readAllBytes(file())),"Invalid view size blocks Save without writing");replace("bookScale","90");next("repair_book_size_to90");}
            case 5 -> {focus("trayScale");next("reveal_tray_size");}
            case 6 -> {if(System.getProperty("cookingthebook.nativeScenario","").equals("adoptionViewCompact"))singleRow("trayScale",report);replace("trayScale","110");next("native_tray_size110");}
            case 7 -> {focus("trayGap");next("reveal_tray_gap");}
            case 8 -> {if(System.getProperty("cookingthebook.nativeScenario","").equals("adoptionViewCompact"))singleRow("trayGap",report);replace("trayGap","8");next("native_tray_gap8");}
            case 9 -> {if(!editor.canSubmit()||!editor.dirty())return false;require(CookbookPreferences.current().orElseThrow().equals(viewBefore)&&Arrays.equals(fileBefore,Files.readAllBytes(file())),"View edits remain one unsaved draft");capture("view-settings-draft.png");click(button("Save and apply"));next("explicit_view_save");}
            case 10 -> {if(editor.busy()||editor.dirty()||editor.view().lastReceipt().isEmpty())return false;require(CookbookPreferences.current().orElseThrow().equals(viewSaved),"Original owner publishes all saved view values");require(view.node(BookStyle.DEFAULT.node()).orElseThrow().definition().transform().scale().x()==oldBookScale,"Save does not mutate current scene size");report.put("viewSaveReceipt",editor.view().lastReceipt().orElseThrow().toString());report.put("viewSavedFile",Files.readString(file()));mc.screen.onClose();next("return_from_view_settings");}
            case 11 -> {if(!(mc.screen instanceof FocusScreen))return false;require(view==original,"Same original book after settings return");require(view.node("tray_0").orElseThrow().definition().slot().orElseThrow().shownItemSize()*oldBookScale==oldTraySize,"Active tray keeps its opening geometry");conserved(view);capture("view-settings-before-reopen.png");next("current_scene_stays_unchanged");}
            case 12 -> {mc.screen.onClose();next("close_for_view_reopen");}
            case 14 -> {if(view==original)return false;float scale=view.node(BookStyle.DEFAULT.node()).orElseThrow().definition().transform().scale().x();require(Math.abs(scale-.8262f)<.001f,"New opening consumes90percent book size");float tray=view.node("tray_0").orElseThrow().definition().slot().orElseThrow().shownItemSize()*scale;require(Math.abs(tray-1.8f*.40106304f*1.1f)<.001f,"Tray size is independent of book size");require(view.state().save(view.level().registryAccess()).equals(viewStateBefore),"View settings do not edit book/tray state");conserved(view);capture("view-settings-reopened.png");report.put("viewSettingsPassed",true);report.put("reopenedBookScale",scale);report.put("reopenedTrayWorldSize",tray);return true;}
        }
        return false;
    }
    static void closed(){boolean views=System.getProperty("cookingthebook.nativeScenario","").startsWith("adoptionView");if(((views&&phase==13)||(!views&&phase==31))&&Minecraft.getInstance().screen==null&&++wait>12){NativeClientSmoke.requestUse();next("native_reopen");}}
    @SuppressWarnings("unchecked") private static void singleRow(String key,Map<String,Object> report)throws Exception {
        var mc=Minecraft.getInstance();
        require(mc.getWindow().getWidth()==1920&&mc.getWindow().getHeight()==1080&&mc.getWindow().getGuiScale()==4,"Actual1080p/requestedGUI5 uses effectiveGUI4");
        Object form=editor.form();
        if(!form.getClass().getSimpleName().equals("SettingsView"))form=design.inherent.diegesisbook.NativeBookAccess.get(form,"view");
        var controls=(Map<FieldPath,?>)design.inherent.diegesisbook.NativeBookAccess.get(form,"controls");
        Object quantity=design.inherent.diegesisbook.NativeBookAccess.call(controls.get(FieldPath.ROOT.field(key)),"quantity");
        var row=new ArrayList<AbstractWidget>();row.add(control(key));
        for(String part:List.of("less","more","units","slider"))row.add((AbstractWidget)design.inherent.diegesisbook.NativeBookAccess.get(quantity,part));
        var bounds=row.stream().map(w->Map.of("kind",w.getClass().getSimpleName(),"x",w.getX(),"y",w.getY(),"width",w.getWidth(),"height",w.getHeight())).toList();
        report.put("compact_"+key,bounds);capture("compact-"+key+".png");
        int y=row.getFirst().getY();
        require(row.stream().allMatch(w->w.getY()==y),"Original numeric group stays on one row: "+key+" "+bounds);
        for(int i=0;i<row.size();i++){
            var w=row.get(i);require(w.getWidth()>=20&&w.getX()>=0&&w.getX()+w.getWidth()<=mc.getWindow().getGuiScaledWidth(),"Numeric control remains usable and in bounds");
            if(i>0)require(row.get(i-1).getX()+row.get(i-1).getWidth()<=w.getX(),"Numeric controls do not overlap");
        }
    }
    private static void focus(String key){require(editor.form().focusField(FieldPath.ROOT.field(key)),"Reveal current field: "+key);}
    private static AbstractWidget control(String key){return editor.form().fieldControl(FieldPath.ROOT.field(key)).orElseThrow();}
    private static EditBox number(String key){var widget=control(key);if(widget instanceof EditBox box)return box;if(widget instanceof ContainerEventHandler container)return widgets(container).stream().filter(w->w instanceof EditBox).map(w->(EditBox)w).findFirst().orElseThrow();throw new IllegalStateException("Numeric field has no actual text input: "+widget.getClass());}
    private static void replace(String key,String text){var box=number(key);click(box);var s=Minecraft.getInstance().screen;s.keyPressed(GLFW.GLFW_KEY_END,0,0);int old=box.getValue().length();for(int i=0;i<old;i++)s.keyPressed(GLFW.GLFW_KEY_BACKSPACE,0,0);for(char c:text.toCharArray())s.charTyped(c,0);s.keyPressed(GLFW.GLFW_KEY_ENTER,0,0);}
    private static void cycle(String key,int count){var c=control(key);require(c instanceof CycleButton<?>,"Actual canonical choice/toggle: "+key+" "+c.getClass());for(int i=0;i<count;i++)click(c);}
    private static AbstractWidget button(String label){return widgets(Minecraft.getInstance().screen).stream().filter(w->w.active&&w.visible&&w.getMessage().getString().equals(label)).findFirst().orElseThrow(()->new IllegalStateException("No visible enabled button "+label+" among "+widgets(Minecraft.getInstance().screen).stream().filter(w->w.visible).map(w->w.getMessage().getString()).toList()));}
    private static AbstractWidget starts(String label){return widgets(Minecraft.getInstance().screen).stream().filter(w->w.active&&w.visible&&w.getMessage().getString().startsWith(label)).findFirst().orElseThrow();}
    private static void click(AbstractWidget w){var s=Minecraft.getInstance().screen;double x=w.getX()+w.getWidth()/2.,y=w.getY()+w.getHeight()/2.;s.mouseMoved(x,y);s.mouseClicked(x,y,0);s.mouseReleased(x,y,0);}
    private static List<AbstractWidget> widgets(ContainerEventHandler c){var result=new ArrayList<AbstractWidget>();for(GuiEventListener child:c.children()){if(child instanceof AbstractWidget w)result.add(w);if(child instanceof ContainerEventHandler nested)result.addAll(widgets(nested));}return result;}
    private static void project(StationView view,String id)throws Exception{var f=FocusScreen.class.getDeclaredField("overlay");f.setAccessible(true);var binding=(BookBinding)f.get(null);var action=binding.actions().stream().filter(a->a.id().equals(id)).findFirst().orElseThrow();var node=view.node(BookStyle.DEFAULT.node()).orElseThrow();var p=node.getClass().getDeclaredMethod("painter");p.setAccessible(true);NativeExtensionJourney.move(view,p.invoke(node),action.x(),action.y());}
    private static int sourceLimit()throws Exception{var f=FocusScreen.class.getDeclaredField("overlay");f.setAccessible(true);var o=f.get(null);if(o!=null){var source=o.getClass().getDeclaredField("source");source.setAccessible(true);originalSource=source.get(o);}var limit=originalSource.getClass().getDeclaredField("limit");limit.setAccessible(true);return limit.getInt(originalSource);}
    private static float tilt(StationView v){return v.node(BookStyle.DEFAULT.node()).orElseThrow().definition().transform().rotation().x();}
    private static void conserved(StationView view){var mc=Minecraft.getInstance();require(view.state().data().getUUID("book_id").equals(bookId),"Original book UUID retained");for(int i=1;i<items.size();i++)require(net.minecraft.world.item.ItemStack.matches(items.get(i),mc.player.getInventory().getItem(i)),"Inventory retained: "+i);require(mc.player.inventoryMenu.getCarried().isEmpty(),"No item cursor transfer");}
    private static Path file(){return Minecraft.getInstance().gameDirectory.toPath().resolve("config/cooking_the_book/preferences.json");}
    private static void capture(String name){var mc=Minecraft.getInstance();net.minecraft.client.Screenshot.grab(Path.of(System.getProperty("cookingthebook.reportRoot")).toFile(),name,mc.getMainRenderTarget(),ignored->{});}
    private static void next(String observation){observations.add(observation);phase++;wait=0;}
    private static void require(boolean value,String text){if(!value)throw new IllegalStateException(text);}
    private NativeAdoptionJourney(){}
}
