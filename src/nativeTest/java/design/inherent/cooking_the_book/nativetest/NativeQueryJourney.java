package design.inherent.cooking_the_book.nativetest;

import com.pockyl.diegesis.api.client.StationView;
import com.pockyl.diegesis.api.client.book.BookSource;
import com.pockyl.diegesis.api.client.book.BookStyle;
import com.pockyl.diegesis.impl.client.focus.FocusScreen;
import design.inherent.cooking_the_book.RecipeCatalog;
import design.inherent.cooking_the_book.client.RecipeQuery;
import design.inherent.diegesisbook.BookBinding;
import design.inherent.diegesisbook.ExtendedBook;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import org.lwjgl.glfw.GLFW;
import static design.inherent.diegesisbook.NativeBookAccess.*;

/** Native projected controls plus an explicitly controlled client-only effect-output catalog fixture. */
final class NativeQueryJourney {
    private record Step(String name, Runnable action) {}
    private static final List<Step> plan = new ArrayList<>();
    private static final List<String> observations = new ArrayList<>();
    private static StationView view;
    private static Object book, source;
    private static BookBinding binding;
    private static CompoundTag before;
    private static byte[] preferences;
    private static List<RecipeCatalog.Entry> originalIndex;
    private static int step, wait;
    private static int checks;
    private static int originalScale, originalFov;
    private static int logicalWidth, logicalHeight;
    private static float deviceScaleX, deviceScaleY;
    private static final List<Map<String,Object>> viewCases=new ArrayList<>();
    private static boolean awaitingReopen, reopenRequested;
    private static Map<String,Object> activeReport;
    private static final String FIXTURE = "cooking_the_book:native_effect_output";
    static boolean tick(StationView actual, Map<String,Object> report) throws Exception {
        activeReport=report;
        if (awaitingReopen && reopenRequested) {
            if (!(Minecraft.getInstance().screen instanceof FocusScreen)) return false;
            var reopened=binding();
            if (reopened==null || !reopened.acceptsInput()) return false;
            view=actual;book=book(actual);binding=reopened;source=get(binding,"source");awaitingReopen=false;
        }
        if (plan.isEmpty()) {
            view = actual; book = book(actual); binding = binding(); source = get(binding, "source");
            require(book instanceof ExtendedBook, "Reviewed beta28 book extension actually attached");
            require(((RecipeQuery.State)get(source, "query")).equals(RecipeQuery.State.DEFAULT), "Native book query defaults");
            before = view.state().save(view.level().registryAccess());
            preferences = Files.readAllBytes(Minecraft.getInstance().gameDirectory.toPath().resolve("config/cooking_the_book/preferences.json"));
            var prefs=design.inherent.cooking_the_book.client.CookbookPreferences.current().orElseThrow();
            float base=view.node(BookStyle.DEFAULT.node()).orElseThrow().definition().transform().scale().x();
            require(Math.abs(base-.918f*prefs.bookScale()/100f)<.001f,"Book follows mod-level size preference");
            float traySize=view.node("tray_0").orElseThrow().definition().slot().orElseThrow().shownItemSize()*base;
            require(Math.abs(traySize-1.8f*.40106304f*prefs.trayScale()/100f)<.001f,"Tray world size stays independent of book scale");
            var prefJson=com.google.gson.JsonParser.parseString(new String(preferences,java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject();
            require(prefJson.get("schemaVersion").getAsInt()==2,"Original preferences owner initializes current schema2");
            report.put("viewPreferences",Map.of("bookScale",prefs.bookScale(),"trayScale",prefs.trayScale(),"trayGap",prefs.trayGap(),"bookNodeScale",base,"trayWorldItemSize",traySize));
            RecipeFactsChecks.check(report);
            var itemStack=new ItemStack(design.inherent.cooking_the_book.Cookbook.ITEM.get());
            var model=Minecraft.getInstance().getItemRenderer().getModel(itemStack,view.level(),Minecraft.getInstance().player,0);
            var sprite=model.getParticleIcon().contents().name();
            require(sprite.equals(ResourceLocation.fromNamespaceAndPath("cooking_the_book","item/cookbook")),"Actual baked cookbook model uses selected item sprite");
            var itemTexture=ResourceLocation.fromNamespaceAndPath("cooking_the_book","textures/item/cookbook.png");
            try(var stream=Minecraft.getInstance().getResourceManager().open(itemTexture);var image=com.mojang.blaze3d.platform.NativeImage.read(stream)){
                require(image.getWidth()>0&&image.getHeight()>0,"Current item export decodes through game resource manager");
                report.put("itemArtwork",Map.of("sprite",sprite.toString(),"width",image.getWidth(),"height",image.getHeight()));
            }
            initialize();
        }
        report.put("queryStep", step); report.put("queryObservations", observations);
        if (++wait < 6) return false;
        if (step >= plan.size()) { report.put("queryChecks", checks); if(System.getProperty("cookingthebook.nativeScenario","").equals("queryPointer"))report.put("pointerDiagnosticCompleted",true);else if(System.getProperty("cookingthebook.nativeScenario","").startsWith("queryFraming"))report.put("framingPassed",true);else if(System.getProperty("cookingthebook.nativeScenario","").equals("queryArtReference"))report.put("artReferencesCaptured",true);else report.put("queryPassed", true); return true; }
        var current = plan.get(step); report.put("queryCurrentAction", current.name());
        if ((current.name().startsWith("project ") || current.name().equals("same-output right effect rows") || current.name().equals("crowded effect overflow stays inspectable") || current.name().equals("reopened query resets only local choices")) && !((ExtendedBook)book).cookingTheBook$interactive()) {
            report.put("waitingForAnimation",Map.of("step",step,"open",get(book,"open"),"flip",get(book,"flip")));
            require(wait < 160,"Native animation settles before input/info acceptance"); return false;
        }
        if (current.name().equals("native drawer tab closes") && view.isInventoryOpen()) {
            require(wait<60,"Unpinned native drawer finishes closing after pointer exit");return false;
        }
        if (current.name().startsWith("measure view") && wait<20) return false;
        if (current.name().startsWith("capture art") && wait<24) return false;
        if (current.name().equals("capture art closed cover") && (float)get(book,"open")>.001f) {require(wait<160,"Native close animation reaches the closed cover");return false;}
        current.action().run(); observations.add(current.name()); step++; wait = 0; return false;
    }
    private static void initialize() {
        if (System.getProperty("cookingthebook.nativeScenario","").equals("queryEffects")) {
            add("controlled effect alignment fixture", () -> {call(source,"query",new RecipeQuery.State(false,RecipeQuery.Sort.DURATION,RecipeQuery.Direction.ASCENDING));installControlledOutput();});
            effectSteps();
            return;
        }
        if (System.getProperty("cookingthebook.nativeScenario","").equals("queryArtReference")) {
            add("prepare clean art reference",()->{view.setInventoryOpen(false);FocusScreen.forcedMouse=new double[]{0,0};Minecraft.getInstance().screen.mouseMoved(0,0);});
            add("capture art open pages",()->capture("open-book.png"));
            add("close through native book API",()->{
                ((com.pockyl.diegesis.api.client.book.Book)book).toggle(view);
                view.showOverlay(new com.pockyl.diegesis.api.client.ScreenOverlay(){public boolean beside(){return true;}public void render(net.minecraft.client.gui.GuiGraphics graphics,int x,int y,float partial){}});
            });
            add("capture art closed cover",()->{capture("closed-book-cover.png");require(before.equals(view.state().save(view.level().registryAccess())),"Reference captures do not edit book items or state");});
            return;
        }
        if (System.getProperty("cookingthebook.nativeScenario","").equals("queryPointer")) {
            add("controlled pointer fixture", () -> {call(source,"query",new RecipeQuery.State(false,RecipeQuery.Sort.DURATION,RecipeQuery.Direction.ASCENDING));installControlledOutput();});
            add("select controlled output", () -> call(book,"goTo",view,((BookSource)source).pages(view).stream().filter(p->p.key().toString().equals(FIXTURE)).findFirst().orElseThrow()));
            add("same-output right effect rows", () -> {var a=binding.actions().stream().filter(v->v.id().startsWith("recipe_effect_")).findFirst().orElseThrow();NativeExtensionJourney.move(view,book,a.x(),a.y());});
            add("capture original pointer route", () -> {activeReport.put("pointerBeforeReset",pointerState());binding.pointerMoved();});
            add("capture after explicit mode reset", () -> {activeReport.put("pointerAfterReset",pointerState());capture("pointer-diagnostic.png");set(source,"index",originalIndex);invalidateFacts();});
            return;
        }
        add("remember original test window", () -> {
            var mc=Minecraft.getInstance();originalScale=mc.options.guiScale().get();originalFov=mc.options.fov().get();
            try(var stack=org.lwjgl.system.MemoryStack.stackPush()){
                var w=stack.mallocInt(1);var h=stack.mallocInt(1);GLFW.glfwGetWindowSize(mc.getWindow().getWindow(),w,h);logicalWidth=w.get(0);logicalHeight=h.get(0);
            }
            deviceScaleX=(float)mc.getWindow().getWidth()/logicalWidth;deviceScaleY=(float)mc.getWindow().getHeight()/logicalHeight;
            FocusScreen.forcedMouse=new double[]{0,0};mc.screen.mouseMoved(0,0);
            activeReport.put("bookModelScale",view.node(BookStyle.DEFAULT.node()).orElseThrow().definition().transform().scale().toString());
        });
        for(int[] dimensions:System.getProperty("cookingthebook.nativeScenario","").equals("queryFraming1080")?new int[][]{{1920,1080}}:new int[][]{{1920,1080},{2560,1440}}){
        final int targetWidth=dimensions[0],targetHeight=dimensions[1];
        for(int testedFov:new int[]{70,90}){
            add("resize for "+targetWidth+"x"+targetHeight+" FOV "+testedFov, () -> {
                var mc=Minecraft.getInstance();mc.options.fov().set(testedFov);mc.options.guiScale().set(5);
                GLFW.glfwSetWindowSize(mc.getWindow().getWindow(),Math.round(targetWidth/deviceScaleX),Math.round(targetHeight/deviceScaleY));mc.resizeDisplay();
            });
            add("request GUI5 after framebuffer resize", () -> {var mc=Minecraft.getInstance();mc.options.guiScale().set(5);mc.resizeDisplay();});
            add("measure view "+targetWidth+"x"+targetHeight+" FOV "+testedFov, () -> {
                var mc=Minecraft.getInstance();require(mc.getWindow().getWidth()==targetWidth && mc.getWindow().getHeight()==targetHeight,"Actual framebuffer matches requested dimensions");
                var measured=frame();capture("tray-framing-before-check-"+targetWidth+"-fov"+testedFov+".png");trayVisible();
                viewCases.add(Map.of("framebuffer",List.of(mc.getWindow().getWidth(),mc.getWindow().getHeight()),"requestedGuiScale",5,"acceptedGuiScale",mc.options.guiScale().get(),"effectiveGuiScale",mc.getWindow().getGuiScale(),"gui",List.of(mc.getWindow().getGuiScaledWidth(),mc.getWindow().getGuiScaledHeight()),"fov",testedFov,"bookCorners",java.util.Arrays.stream(measured).map(p->List.of(p[0],p[1])).toList()));activeReport.put("viewCases",viewCases);
                capture("view-"+targetWidth+"-fov"+testedFov+".png");
                for(int i=0;i<24 && !binding.keyboardFocus().equals("filters");i++)press(GLFW.GLFW_KEY_TAB);
                require(binding.keyboardFocus().equals("filters"),"Filters remains reachable at GUI5");press(GLFW.GLFW_KEY_ENTER);
            });
            add("paper fits at "+targetWidth+" FOV "+testedFov, () -> {paperVisible();capture("filters-"+targetWidth+"-fov"+testedFov+".png");});
            click("filter_hide_flex");
            add("checkbox accepts at 1080 FOV "+testedFov,()->{require(((RecipeQuery.State)get(source,"query")).hideFlex(),"Actual projected checkbox accepts at USER display settings");capture("checked-filter-"+targetWidth+"-fov"+testedFov+".png");});
            click("filter_hide_flex");
            add("close paper at 1080 FOV "+testedFov,()->press(GLFW.GLFW_KEY_ESCAPE));
        }
        }
        add("restore original test window", () -> {
            var mc=Minecraft.getInstance();mc.options.fov().set(originalFov);mc.options.guiScale().set(originalScale);GLFW.glfwSetWindowSize(mc.getWindow().getWindow(),logicalWidth,logicalHeight);mc.resizeDisplay();
            require(before.equals(view.state().save(view.level().registryAccess())),"Framing changes do not write book state");
        });
        if(System.getProperty("cookingthebook.nativeScenario","").startsWith("queryFraming")) {
            click("filters");
            for(String choice:List.of("tray","all","auto")){click("filter_source_"+choice);add("accepted compact source "+choice,()->require(design.inherent.cooking_the_book.CookbookLogic.sourceMode(view.state().data()).equals(choice),"Original server accepted source "+choice));}
            for(int value:new int[]{0,1,2,3,1}){final int accepted=value;click("filter_missing_"+value);add("accepted compact missing "+value,()->require((int)get(source,"limit")==accepted,"Original missing limit accepted "+accepted));}
            click("filter_sort_open");click("filter_sort_hunger");click("filter_direction_descending");
            add("accepted compact Desc",()->require(((RecipeQuery.State)get(source,"query")).direction()==RecipeQuery.Direction.DESCENDING,"Bordered Desc accepts native click"));
            click("filter_direction_ascending");
            add("accepted compact Asc",()->require(((RecipeQuery.State)get(source,"query")).direction()==RecipeQuery.Direction.ASCENDING,"Bordered Asc accepts native click"));
            click("filter_sort_open");click("filter_sort_suggested");
            add("close original filters before tray hit checks",()->press(GLFW.GLFW_KEY_ESCAPE));
            for(int i=0;i<9;i++) { final int slot=i;
                add("project compact tray "+i,()->{var p=com.pockyl.diegesis.impl.client.focus.Projector.toScreen(view.node("tray_"+slot).orElseThrow().worldPosition());require(p!=null,"Compact tray center projects");FocusScreen.forcedMouse=new double[]{p.x,p.y};Minecraft.getInstance().screen.mouseMoved(p.x,p.y);});
                add("native compact tray hit "+i,()->{capture("tray-hit-"+slot+".png");require(view.node("tray_"+slot).orElseThrow().isHovered(),"Original native hit selects compact tray slot "+slot);});
            }
            add("open native inventory for compact tray transfer",()->{moveDrawerTab();clickCurrentPointer();});
            add("pick five actual inventory eggs",()->{require(view.isInventoryOpen(),"Native drawer opened");var p=FocusScreen.slotCenter(1);require(p!=null,"Egg slot visible");FocusScreen.forcedMouse=new double[]{p[0],p[1]};Minecraft.getInstance().screen.mouseMoved(p[0],p[1]);clickCurrentPointer();});
            add("carry five actual eggs toward compact tray",()->{require(Minecraft.getInstance().player.inventoryMenu.getCarried().getCount()==5,"Five eggs actually carried");var p=com.pockyl.diegesis.impl.client.focus.Projector.toScreen(view.node("tray_0").orElseThrow().worldPosition());FocusScreen.forcedMouse=new double[]{p.x,p.y};Minecraft.getInstance().screen.mouseMoved(p.x,p.y);});
            add("drop five eggs into compact tray",()->{require(view.node("tray_0").orElseThrow().isHovered(),"Tray receives original native drop");clickCurrentPointer();});
            add("compact tray transfer conserved",()->{require(view.state().getItem(design.inherent.cooking_the_book.Cookbook.slot(0)).getCount()==5 && Minecraft.getInstance().player.inventoryMenu.getCarried().isEmpty(),"All five eggs transferred with empty cursor");capture("compact-tray-five-eggs.png");moveDrawerTab();clickCurrentPointer();FocusScreen.forcedMouse=new double[]{0,0};Minecraft.getInstance().screen.mouseMoved(0,0);});
            add("native drawer tab closes",()->require(!view.isInventoryOpen(),"Drawer closes before original Return action"));
            click("return");
            add("compact tray return conserved",()->{require(view.state().getItem(design.inherent.cooking_the_book.Cookbook.slot(0)).isEmpty() && Minecraft.getInstance().player.getInventory().getItem(1).getCount()==5 && Minecraft.getInstance().player.inventoryMenu.getCarried().isEmpty(),"Return all conserves the original five eggs");});
            return;
        }
        add("drawer starts closed",()->{require(!view.isInventoryOpen(),"Current review default keeps drawer closed");moveDrawerTab();});
        add("hover alone keeps drawer closed",()->{require(!view.isInventoryOpen(),"Hover dwell is disabled for the click-open drawer");clickCurrentPointer();});
        add("native drawer tab opens",()->{require(view.isInventoryOpen(),"Original drawer tab click opens inventory");capture("book-inventory-overlap.png");moveDrawerTab();clickCurrentPointer();FocusScreen.forcedMouse=new double[]{0,0};Minecraft.getInstance().screen.mouseMoved(0,0);});
        add("native drawer tab closes",()->{require(!view.isInventoryOpen(),"Original drawer tab click closes inventory");FocusScreen.forcedMouse=new double[]{0,0};Minecraft.getInstance().screen.mouseMoved(0,0);});
        click("filters");
        add("paper contains all offered controls", () -> {
            var paper = binding.paper().orElseThrow();
            paperVisible();
            for (var a : binding.actions()) if (a.edge() == BookBinding.Edge.PAPER)
                require(paper.contains(a.x()-a.width()/2,a.y()-a.height()/2) && paper.contains(a.x()+a.width()/2-.01f,a.y()+a.height()/2-.01f), "Painted control fits paper: " + a.id());
            require(!action("filter_direction_ascending").enabled() && !action("filter_direction_descending").enabled(), "Suggested disables direction controls");
            require(action("filter_hide_flex").role()==BookBinding.Role.CHECKBOX && action("filter_hide_flex").y()>action("filter_direction_descending").y(),"Hide flex is the last control and uses the checkbox semantic");
            require(paper.replacesPage() && (boolean)call(get(book,"cookingTheBook$extension"),"replacesRightPage"),"Filters replaces original right-page content");
            require(action("filter_close").role()==BookBinding.Role.ICON,"Filter close is a bare centered glyph");
            require(action("filter_sort_open").face().getString().equals("Sort by:") && action("filter_sort_open").role()==BookBinding.Role.SELECTOR,"Collapsed selector combines label and right value icon");
            require(action("filter_direction_ascending").label().getString().equals("Asc") && action("filter_direction_descending").label().getString().equals("Desc"),"Selected short direction copy");
            capture("query-default.png");
        });
        click("filter_hide_flex");
        add("hide real flex recipes", () -> {
            require(((RecipeQuery.State)get(source,"query")).hideFlex(), "Native checkbox updates accepted source query");
            for (var page : ((BookSource)source).pages(view)) {
                var match = ((Map<?,?>)get(source,"matches")).get(page.key().toString());
                if (match instanceof RecipeCatalog.Match m) require(!m.recipe().flexible(), "Actual flex entry hidden");
            }
        });
        click("filter_hide_flex");
        for (var sort : RecipeQuery.Sort.values()) {
            click("filter_sort_open"); click("filter_sort_"+sort.key());
            add("accepted sort "+sort, () -> require(((RecipeQuery.State)get(source,"query")).sort()==sort, "Native choice selects original source sort"));
            if (sort != RecipeQuery.Sort.SUGGESTED) {
                click("filter_direction_descending");
                add("descending "+sort, () -> require(((RecipeQuery.State)get(source,"query")).direction()==RecipeQuery.Direction.DESCENDING,"Native descending accepted"));
                click("filter_direction_ascending");
            }
        }
        add("capture and Escape only filters", () -> {capture("query-duration.png");press(GLFW.GLFW_KEY_ESCAPE);});
        add("query stays local", () -> {
            require(binding.paper().isEmpty(),"Escape keeps original book");
            require(before.equals(view.state().save(view.level().registryAccess())),"Query controls do not write book/tray/favorites/revision");
            try { require(java.util.Arrays.equals(preferences,Files.readAllBytes(Minecraft.getInstance().gameDirectory.toPath().resolve("config/cooking_the_book/preferences.json"))),"Query controls never save preferences"); }
            catch(Exception e){throw new IllegalStateException(e);}
        });
        click("favorites");
        add("favorites retains query", () -> require(((RecipeQuery.State)get(source,"query")).sort()==RecipeQuery.Sort.DURATION,"Favorites uses same local query"));
        click("favorites");
        click("settings");
        add("original preferences child opens without a second owner", () -> {
            require(Minecraft.getInstance().screen.getClass().getName().startsWith("design.inherent.reform."),"Actual public090 settings screen opens");
            press(GLFW.GLFW_KEY_ESCAPE);
        });
        add("same book and query after preferences", () -> {
            require(Minecraft.getInstance().screen instanceof FocusScreen,"Original book returned");
            require(((RecipeQuery.State)get(source,"query")).sort()==RecipeQuery.Sort.DURATION,"Child return does not reset query");
            originalScale=Minecraft.getInstance().options.guiScale().get();
        });
        add("high GUI scale", () -> {Minecraft.getInstance().options.guiScale().set(4);Minecraft.getInstance().resizeDisplay();});
        add("keyboard opens filters above the native inventory drawer", () -> {
            for(int i=0;i<24 && !binding.keyboardFocus().equals("filters");i++)press(GLFW.GLFW_KEY_TAB);
            require(binding.keyboardFocus().equals("filters"),"Native keyboard reaches Filters when the larger inventory drawer overlaps its pointer region");
            press(GLFW.GLFW_KEY_ENTER);
        });
        for(int point=0;point<9;point++){
            final int n=point;
            add("project checkbox surface "+point, () -> {var a=action("filter_hide_flex");NativeExtensionJourney.move(view,book,a.x()-a.width()/2+.75f+(n%3)*(a.width()-1.5f)/2,a.y()-a.height()/2+.75f+(n/3)*(a.height()-1.5f)/2);});
            add("click checkbox surface "+point, () -> NativeExtensionJourney.click(0));
            add("accepted checkbox surface "+point, () -> require(((RecipeQuery.State)get(source,"query")).hideFlex()==(n%2==0),"High-scale checkbox surface matches visible target "+n));
        }
        click("filter_hide_flex");
        add("restore GUI scale without resetting query", () -> {press(GLFW.GLFW_KEY_ESCAPE);Minecraft.getInstance().options.guiScale().set(originalScale);Minecraft.getInstance().resizeDisplay();installControlledOutput();});
        add("leave transient recipe hover before explicit selection", () -> NativeExtensionJourney.move(view,book,140,90));
        effectSteps();
    }
    private static void effectSteps() {
        add("inspect controlled effect output through original native selection", () -> {
            var page=((BookSource)source).pages(view).stream().filter(p->p.key().toString().equals(FIXTURE)).findFirst().orElseThrow();
            call(book,"goTo",view,page);
        });
        add("same-output right effect rows", () -> {
            var targets=binding.actions().stream().filter(a->a.id().startsWith("recipe_effect_")).toList();
            require(!targets.isEmpty(),"Actual page exposes measured effect information");
            NativeEffectLayoutChecks.check(source,FIXTURE,activeReport);
            require(get(source,"displayed").equals(FIXTURE),"Information targets belong to the selected output, not a transient list preview");
            var first=targets.getFirst();require(first.label().getString().contains("Speed"),"Native tooltip derives the exact displayed effect");
            NativeExtensionJourney.move(view,book,first.x(),first.y());capture("effect-rows.png");
        });
        add("same-output effect tooltip and info focus", () -> {
            var tip=get(book,"tip");activeReport.put("effectPointerState",pointerState());require(tip instanceof net.minecraft.network.chat.Component c && c.getString().contains("Speed"),"Original native node receives effect tooltip");capture("effect-tooltip.png");
            for(int i=0;i<24 && !binding.keyboardFocus().startsWith("recipe_");i++)press(GLFW.GLFW_KEY_TAB);
            require(binding.keyboardFocus().startsWith("recipe_"),"Read-only metadata participates in Tab navigation");
        });
        add("focused information owns its tooltip", () -> {
            var focused=binding.actions().stream().filter(a->a.id().equals(binding.keyboardFocus())).findFirst().orElseThrow();
            var tip=get(book,"tip");
            reportFocus(focused,tip);
            require(tip instanceof net.minecraft.network.chat.Component c && c.getString().equals(focused.label().getString()),"Keyboard info focus replaces the previous pointer tooltip");capture("effect-keyboard-focus.png");
        });
        add("select crowded effect output", () -> {
            var page=((BookSource)source).pages(view).stream().filter(p->p.key().toString().equals(FIXTURE+"_many")).findFirst().orElseThrow();
            call(book,"goTo",view,page);
        });
        add("crowded effect overflow stays inspectable", () -> {
            require(binding.actions().stream().anyMatch(a->a.id().equals("recipe_effect_more")),"Nine-slot recipe exposes measured effect overflow without another page");
            capture("effect-overflow.png");
        });
        add("fresh retirement boundary", () -> {
            require(before.equals(view.state().save(view.level().registryAccess())),"Inspection has no gameplay effect");
            set(source,"index",originalIndex);invalidateFacts();
            capture("query-complete.png");
        });
        add("close original held book", () -> {awaitingReopen=true;Minecraft.getInstance().screen.onClose();});
        add("reopened query resets only local choices", () -> {
            require(!awaitingReopen && ((RecipeQuery.State)get(source,"query")).equals(RecipeQuery.State.DEFAULT),"Reopen resets local query defaults");
            require(before.equals(view.state().save(view.level().registryAccess())),"Same saved book/tray/favorites retained on reopen");
        });
    }
    @SuppressWarnings("unchecked") private static void installControlledOutput() {
        originalIndex=(List<RecipeCatalog.Entry>)get(source,"index");var expanded=new ArrayList<>(originalIndex);
        expanded.add(new RecipeCatalog.Entry(ResourceLocation.parse(FIXTURE),"Wok",false,List.of(Ingredient.of(Items.EGG)),Ingredient.EMPTY,null,RecipeFactsChecks.fixtureFood(),new int[]{0}));
        var many=RecipeFactsChecks.fixtureFood();
        var builder=new net.minecraft.world.food.FoodProperties.Builder().nutrition(8).saturationModifier(.75f);
        for(int i=0;i<16;i++){final int n=i;builder.effect(()->new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SPEED,100*(n+1),n%3),1);}
        many.set(net.minecraft.core.component.DataComponents.FOOD,builder.build());
        expanded.add(new RecipeCatalog.Entry(ResourceLocation.parse(FIXTURE+"_many"),"Stockpot",false,java.util.Collections.nCopies(9,Ingredient.of(Items.EGG)),Ingredient.EMPTY,null,many,new int[9]));
        set(source,"index",List.copyOf(expanded));invalidateFacts();
    }
    private static void invalidateFacts(){try{var f=source.getClass().getDeclaredField("presentationEpoch");f.setAccessible(true);f.setLong(null,f.getLong(null)+1);call(source,"refresh");}catch(Exception e){throw new IllegalStateException(e);}}
    private static BookBinding.Action action(String id){return binding.actions().stream().filter(a->a.id().equals(id)).findFirst().orElseThrow(()->new IllegalStateException("Missing action "+id));}
    private static void clickCurrentPointer() {
        var point=FocusScreen.forcedMouse;var screen=Minecraft.getInstance().screen;
        activeReport.put("drawerActualClick",List.of(point[0],point[1]));
        screen.mouseClicked(point[0],point[1],0);screen.mouseReleased(point[0],point[1],0);
    }
    private static void moveDrawerTab() {
        try {
            var method=FocusScreen.class.getDeclaredMethod("drawer");method.setAccessible(true);
            var drawer=(com.pockyl.diegesis.api.scene.InventoryDrawer)method.invoke(null);
            var geometry=FocusScreen.class.getDeclaredMethod("tab",com.pockyl.diegesis.api.scene.InventoryDrawer.class);geometry.setAccessible(true);
            int[] bounds=(int[])geometry.invoke(null,drawer);
            activeReport.put("drawerTab",java.util.Arrays.stream(bounds).boxed().toList());
            FocusScreen.forcedMouse=new double[]{bounds[0]+bounds[2]/2.0,bounds[1]+bounds[3]/2.0};
            Minecraft.getInstance().screen.mouseMoved(FocusScreen.forcedMouse[0],FocusScreen.forcedMouse[1]);
        }catch(ReflectiveOperationException error){throw new IllegalStateException("Original drawer geometry",error);}
    }
    private static void click(String id){add("project "+id,()->{var a=action(id);require(a.enabled(),"Enabled "+id);NativeExtensionJourney.move(view,book,a.x(),a.y());});add("native click "+id,()->NativeExtensionJourney.click(0));}
    private static void add(String name,Runnable action){plan.add(new Step(name,action));}
    private static Object book(StationView v)throws Exception{var n=v.node(BookStyle.DEFAULT.node()).orElseThrow();var m=n.getClass().getDeclaredMethod("painter");m.setAccessible(true);return m.invoke(n);}
    private static BookBinding binding()throws Exception{var f=FocusScreen.class.getDeclaredField("overlay");f.setAccessible(true);return(BookBinding)f.get(null);}
    private static void press(int k){Minecraft.getInstance().screen.keyPressed(k,0,0);}
    private static void capture(String name){var mc=Minecraft.getInstance();net.minecraft.client.Screenshot.grab(Path.of(System.getProperty("cookingthebook.reportRoot")).toFile(),name,mc.getMainRenderTarget(),ignored->{});}
    static void closed(){if(awaitingReopen && !reopenRequested){reopenRequested=true;NativeClientSmoke.requestUse();}}
    private static void paperVisible(){var p=binding.paper().orElseThrow();visible(p.x(),p.y());visible(p.x()+p.width(),p.y());visible(p.x(),p.y()+p.height());visible(p.x()+p.width(),p.y()+p.height());}
    private static void trayVisible(){
        if(view.node("tray_0").isEmpty()){for(int i=0;i<9;i++)require(view.node("tray_"+i).isEmpty(),"Tray scene node/collider omitted: "+i);return;}
        var mc=Minecraft.getInstance();
        float bookScale=view.node(BookStyle.DEFAULT.node()).orElseThrow().definition().transform().scale().x();
        float previousLeft=Float.NaN;
        for(int i=0;i<9;i++) {
            var pad=view.node("tray_"+i+"_pad").orElseThrow();
            var edgeA=pad.toScene(-8,0,0);var edgeB=pad.toScene(8,0,0);
            float left=Math.min(edgeA.x,edgeB.x),right=Math.max(edgeA.x,edgeB.x);
            if(i>0)require(Math.abs((previousLeft-right)/bookScale-.06f)<.0001f,"Adjacent rendered pads have one page-unit clearance: "+i);
            previousLeft=left;

            var node=view.node("tray_"+i).orElseThrow();var box=node.definition().collider().orElseThrow();
            for(float x:new float[]{box.from().x(),box.to().x()})for(float z:new float[]{box.from().z(),box.to().z()}) {
                var v=node.toScene(x,box.from().y(),z);var p=com.pockyl.diegesis.impl.client.focus.Projector.toScreen(view.toWorld(v.x,v.y,v.z));
                require(p!=null && p.x>=0 && p.y>=0 && p.x<mc.getWindow().getGuiScaledWidth() && p.y<mc.getWindow().getGuiScaledHeight(),"Nine tray pads stay visible: "+i+" / "+p);
            }
        }
    }
    private static double[][] frame(){return new double[][]{visible(0,0),visible(144,0),visible(0,96),visible(144,96)};}
    private static double[] visible(float x,float y){
        float tilt=(float)call(book,"pageTilt"),fold=(float)call(book,"foldHeight"),local=x<72?(72-x)*.06f:-(x-72)*.06f;
        var scene=view.node(BookStyle.DEFAULT.node()).orElseThrow().toScene(local*(float)Math.cos(tilt),fold+Math.abs(local)*(float)Math.sin(tilt),2.88f-y*.06f);
        var p=com.pockyl.diegesis.impl.client.focus.Projector.toScreen(view.toWorld(scene.x,scene.y,scene.z));
        require(p!=null && p.x>=0 && p.y>=0 && p.x<Minecraft.getInstance().getWindow().getGuiScaledWidth() && p.y<Minecraft.getInstance().getWindow().getGuiScaledHeight(),"Projected book/paper corner stays inside viewport: "+x+","+y+" / "+p);
        return new double[]{p.x,p.y};
    }
    private static Map<String,Object> pointerState(){var e=get(book,"cookingTheBook$extension");var tip=get(book,"tip");return Map.of("keyboardFocus",binding.keyboardFocus(),"hovered",get(e,"hovered"),"pointerX",String.valueOf(get(e,"pointerX")),"pointerY",String.valueOf(get(e,"pointerY")),"screenX",String.valueOf(get(e,"screenX")),"screenY",String.valueOf(get(e,"screenY")),"tip",tip instanceof net.minecraft.network.chat.Component c?c.getString():String.valueOf(tip),"nodeHovered",view.node(BookStyle.DEFAULT.node()).orElseThrow().isHovered());}
    private static void reportFocus(BookBinding.Action a,Object tip){activeReport.put("focusedInformation",Map.of("id",a.id(),"expected",a.label().getString(),"actual",tip instanceof net.minecraft.network.chat.Component c?c.getString():String.valueOf(tip)));}
    private static void require(boolean value,String label){if(!value)throw new IllegalStateException(label);checks++;}
}
