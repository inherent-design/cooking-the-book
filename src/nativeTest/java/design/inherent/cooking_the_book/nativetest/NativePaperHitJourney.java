package design.inherent.cooking_the_book.nativetest;

import com.pockyl.diegesis.api.client.StationView;
import com.pockyl.diegesis.api.client.book.BookStyle;
import com.pockyl.diegesis.impl.client.focus.FocusScreen;
import design.inherent.cooking_the_book.CookbookLogic;
import design.inherent.diegesisbook.BookBinding;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import static design.inherent.diegesisbook.NativeBookAccess.*;

/** Exercise the visible button surface, not only its center, through original screen presses/releases. */
final class NativePaperHitJourney {
    private record Sample(String id, float x, float y) {}
    private static int phase, wait, index, originalScale;
    private static long before;
    private static List<Sample> samples;
    private static final List<Object> observations = new ArrayList<>();
    static boolean tick(StationView view, Map<String,Object> report) throws Exception {
        var mc=Minecraft.getInstance();report.put("paperHitPhase",phase);report.put("paperHitSamples",observations);
        Object book=book(view);var binding=binding();
        if (++wait < 3) return false;
        switch (phase) {
            case 0 -> { originalScale=mc.options.guiScale().get();var a=action(binding,"filters");NativeExtensionJourney.move(view,book,a.x(),a.y());next(1); }
            case 1 -> { NativeExtensionJourney.click(0);next(2); }
            case 2 -> {
                require(binding.paper().isPresent(),"Original Filters paper opened");
                samples=new ArrayList<>();
                for(String mode:List.of("tray","all","auto")) {
                    var a=action(binding,"filter_source_"+mode);
                    for(float x: new float[]{0,.5f,1}) for(float y:new float[]{0,.5f,1})
                        samples.add(new Sample(a.id(),a.x()-a.width()/2+.75f+x*(a.width()-1.5f),a.y()-a.height()/2+.75f+y*(a.height()-1.5f)));
                }
                next(3);
            }
            case 3 -> {
                var s=samples.get(index);before=view.state().data().getLong(CookbookLogic.REVISION);
                NativeExtensionJourney.move(view,book,s.x(),s.y());next(4);
            }
            case 4 -> {
                var s=samples.get(index);var extension=get(book,"cookingTheBook$extension");
                report.put("attempt",Map.of("index",index,"id",s.id(),"x",s.x(),"y",s.y(),"screen",List.of(FocusScreen.forcedMouse[0],FocusScreen.forcedMouse[1]),"extensionHover",get(extension,"hovered"),"nativeBookHovered",view.node(BookStyle.DEFAULT.node()).orElseThrow().isHovered(),"revisionBefore",before,"guiScale",mc.options.guiScale().get()));
                NativeExtensionJourney.click(0);next(5);
            }
            case 5 -> {
                long now=view.state().data().getLong(CookbookLogic.REVISION);
                if(now==before && wait<45)return false;
                var s=samples.get(index);
                report.put("outcome",Map.of("mode",CookbookLogic.sourceMode(view.state().data()),"revision",now,"message",view.state().data().getString("message"),"paperOpen",binding.paper().isPresent()));
                require(now==before+1,"Exactly one original source command accepted at visible point "+index+" ("+s.id()+" "+s.x()+","+s.y()+"): before="+before+" after="+now);
                require(CookbookLogic.sourceMode(view.state().data()).equals(s.id().substring("filter_source_".length())),"Accepted source matches clicked surface");
                observations.add(report.get("attempt"));
                if(++index<samples.size()){next(3);break;}
                if(mc.options.guiScale().get()!=4){mc.options.guiScale().set(4);mc.resizeDisplay();index=0;next(3);break;}
                mc.options.guiScale().set(originalScale);mc.resizeDisplay();
                report.put("paperHitPassed",true);return true;
            }
        }
        return false;
    }
    private static BookBinding binding() throws Exception {var f=FocusScreen.class.getDeclaredField("overlay");f.setAccessible(true);return (BookBinding)f.get(null);}
    private static Object book(StationView view) {var n=view.node(BookStyle.DEFAULT.node()).orElseThrow();return call(n,"painter");}
    private static BookBinding.Action action(BookBinding b,String id){return b.actions().stream().filter(a->a.id().equals(id)).findFirst().orElseThrow();}
    private static void next(int value){phase=value;wait=0;}
    private static void require(boolean condition,String message){if(!condition)throw new IllegalStateException(message);}
}
