package design.inherent.cooking_the_book.nativetest;

import com.pockyl.diegesis.api.client.StationView;
import com.pockyl.diegesis.impl.client.focus.FocusScreen;
import java.lang.reflect.Field;
import java.util.Map;
import net.minecraft.client.Minecraft;

/** Runs the original loaded recipe drawer and checks presentation does not edit the book. */
final class NativeBookLayoutJourney {
    private static int frames;
    static boolean tick(StationView view, Map<String,Object> report) throws Exception {
        var registries = Minecraft.getInstance().level.registryAccess();
        var original = view.state().save(registries);
        Field overlay = FocusScreen.class.getDeclaredField("overlay"); overlay.setAccessible(true);
        Object book = overlay.get(null);
        Field source = book.getClass().getDeclaredField("source"); source.setAccessible(true);
        if(frames++==0){
            String title = new net.minecraft.world.item.ItemStack(design.inherent.cooking_the_book.Cookbook.ITEM.get()).getHoverName().getString();
            if (!title.equals("Cooking: The Book")) throw new IllegalStateException("Unexpected translated cookbook name: " + title);
            report.put("translatedItemName", title);
            NativeDetailChecks.check(view, source.get(book), report);
            var owner=source.get(book);
            Field matches=owner.getClass().getDeclaredField("matches");matches.setAccessible(true);
            var published=(Map<?,?>)matches.get(owner);
            var missing=((com.pockyl.diegesis.api.client.book.BookSource)owner).pages(view).stream().filter(p->{
                var match=published.get(p.key().toString());return match instanceof design.inherent.cooking_the_book.RecipeCatalog.Match actual&&java.util.Arrays.stream(actual.missingByPosition()).anyMatch(n->n>0);
            }).findFirst().orElseThrow();
            var node=view.node(com.pockyl.diegesis.api.client.book.BookStyle.DEFAULT.node()).orElseThrow();
            var painter=node.getClass().getDeclaredMethod("painter");painter.setAccessible(true);
            design.inherent.diegesisbook.NativeBookAccess.call(painter.invoke(node),"goTo",view,missing);
            report.put("visibleShortageRecipe",missing.key().toString());
        }
        if (!original.equals(view.state().save(registries))) throw new IllegalStateException("Presentation changed server book state");
        if(frames==20)NativeExtensionJourney.move(view,nativeBook(view),100,8);
        if(frames==28){
            if(design.inherent.diegesisbook.NativeBookAccess.get(nativeBook(view),"tip")!=null)throw new IllegalStateException("Wrapped right recipe title still has a redundant tooltip");
            report.put("rightTitleTooltipSuppressed",true);
            var target=(Map<?,?>)report.get("detailHover");
            if(!target.get("recipe").equals(report.get("visibleShortageRecipe")))throw new IllegalStateException("Tooltip target must match the actual selected shortage recipe");
            NativeExtensionJourney.move(view,nativeBook(view),72+((Number)target.get("x")).floatValue(),((Number)target.get("y")).floatValue());
        }
        if(frames==44){
            var tip=design.inherent.diegesisbook.NativeBookAccess.get(nativeBook(view),"tip");
            if(!(tip instanceof net.minecraft.network.chat.Component text)||text.getString().contains("×")||text.getString().contains("missing")||text.getString().contains("quality")||text.getString().contains("\n"))throw new IllegalStateException("Ingredient hover should contain only its name and alternatives: "+tip);
            report.put("actualIngredientTooltip",((net.minecraft.network.chat.Component)tip).getString());
            var mc=Minecraft.getInstance();net.minecraft.client.Screenshot.grab(java.nio.file.Path.of(System.getProperty("cookingthebook.reportRoot")).toFile(),"ingredient-tooltip.png",mc.getMainRenderTarget(),ignored->{});
            FocusScreen.forcedMouse=new double[]{0,0};mc.screen.mouseMoved(0,0);
        }
        if(frames<52)return false;
        report.put("layoutPassed", true);
        return true;
    }
    private static Object nativeBook(StationView view)throws Exception{var node=view.node(com.pockyl.diegesis.api.client.book.BookStyle.DEFAULT.node()).orElseThrow();var painter=node.getClass().getDeclaredMethod("painter");painter.setAccessible(true);return painter.invoke(node);}
    private NativeBookLayoutJourney() {}
}
