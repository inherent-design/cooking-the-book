package design.inherent.cooking_the_book.nativetest;

import com.pockyl.diegesis.api.client.book.PageCanvas;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

/** Deterministic boundary inputs through the real nutrition drawer in an initialized client. */
final class NativeNutritionChecks {
    static void check(Map<String,Object> report) throws Exception {
        Class<?> display=Class.forName("design.inherent.cooking_the_book.client.NutritionDisplay");
        Class<?> values=Class.forName(display.getName()+"$Values");
        var constructor=values.getDeclaredConstructor(int.class,float.class);constructor.setAccessible(true);
        var draw=display.getDeclaredMethod("draw",PageCanvas.class,values,float.class,float.class,float.class,float.class,boolean.class);draw.setAccessible(true);
        List<Map<String,Object>> cases=new ArrayList<>();
        for(boolean numbers:new boolean[]{true,false}) for(float[] input:new float[][]{{12,12},{3,.5f},{0,0},{24,22.25f},{2,.04f},{2,6.4000001f},{0,Float.NaN}}) {
            int hunger=(int)input[0];float saturation=input[1];
            List<String> sprites=new ArrayList<>(), text=new ArrayList<>(),tips=new ArrayList<>();
            List<List<Float>> goldPixels=new ArrayList<>(), blackPixels=new ArrayList<>();List<Integer> depths=new ArrayList<>();List<List<Float>> unitIcons=new ArrayList<>();
            PageCanvas canvas=(PageCanvas)Proxy.newProxyInstance(PageCanvas.class.getClassLoader(),new Class<?>[]{PageCanvas.class},(proxy,method,args)->{
                switch(method.getName()) {
                    case "image" -> {
                        String sprite=args[0].toString();sprites.add(sprite);depths.add((Integer)args[12]);
                        require(Minecraft.getInstance().getResourceManager().getResource((net.minecraft.resources.ResourceLocation)args[0]).isPresent(),"HUD texture resolves in actual client");
                        float x=((Number)args[7]).floatValue(),w=((Number)args[9]).floatValue();unitIcons.add(List.of(x,((Number)args[8]).floatValue(),w,((Number)args[10]).floatValue()));require(x>=3 && x+w<=108,"Icon row stays within available width");return null;
                    }
                    case "rect" -> {
                        boolean black=(Integer)args[4]==0xFF000000;
                        require(black ? (Integer)args[5]==0 : (Integer)args[4]==0xFFFFD45C && (Integer)args[5]>1,"Black exterior behind the hunger sprite; gold above it");
                        float w=((Number)args[2]).floatValue(), h=((Number)args[3]).floatValue();
                        require(w>0 && w<=1 && h>0 && h<=1,"Contours use silhouette pixels, not square frames");
                        float x=((Number)args[0]).floatValue(); require(x>=3 && x+w<=108,"Contour stays within available width");
                        (black ? blackPixels : goldPixels).add(List.of(((Number)args[0]).floatValue(),((Number)args[1]).floatValue(),w,h));return null;
                    }
                    case "measure" -> {return Minecraft.getInstance().font.width((Component)args[0])*((Number)args[1]).floatValue();}
                    case "text", "wrapped" -> {text.add(((Component)args[0]).getString());return 9f;}
                    case "tooltip" -> {for(Object line:(List<?>)args[4])tips.add(((Component)line).getString());return null;}
                    default -> throw new IllegalStateException("Unexpected nutrition canvas call "+method.getName());
                }
            });
            draw.invoke(null,canvas,constructor.newInstance(hunger,saturation),3f,20f,105f,.52f,numbers);
            long full=sprites.stream().filter(s->s.endsWith("/food_full.png")).count(),half=sprites.stream().filter(s->s.endsWith("/food_half.png")).count(),empty=sprites.stream().filter(s->s.endsWith("/food_empty.png")).count();
            for(int i=0;i<sprites.size();i++)require(depths.get(i)==1,"Full/half hunger sprites have their own layer");
            if(!sprites.isEmpty()) require(!blackPixels.isEmpty(),"Visible food icons have a black exterior contour");
            if(numbers && Float.isFinite(saturation)) {
                require(full==2 && half==0 && empty==0 && !goldPixels.isEmpty(),"Numeric mode always has two full unit icons, independent of gain");
                require(tips.isEmpty(),"Numeric mode does not require a tooltip");
                require(unitIcons.equals(List.of(List.of(4f,21f,9f,9f),List.of(56.5f,21f,9f,9f))),"Equal nutrition cells keep fixed icon positions and size across gains");
                if(hunger==12)require(text.equals(List.of("+12","+12")),"Twelve-point amounts are directly visible");
                if(hunger==3)require(text.equals(List.of("+3","+0.5")),"Fractional saturation is directly visible");
                if(hunger==24)require(text.equals(List.of("+24","+22.3")),"Numeric amounts have no twenty-point cap");
                if(hunger==2)require(text.equals(saturation<.1f?List.of("+2","<0.1"):List.of("+2","+6.4")),"Human rounding avoids float tails and false zero");
                if(hunger==0)require(text.equals(List.of("+0","+0")),"Known zeros stay explicit");
            } else if(!numbers) {
            if(hunger==12)require(full==6 && half==0 && empty==0 && !goldPixels.isEmpty() && tips.equals(List.of("Hunger: +12","Saturation: +12")),"Twelve points map to six symbols and exact tooltip");
            if(hunger==3)require(full==1 && half==1 && empty==0 && !goldPixels.isEmpty() && goldPixels.stream().allMatch(p->p.get(0)+p.get(2)<=6.25f) && tips.equals(List.of("Hunger: +3","Saturation: +0.5")),"Odd hunger and fractional saturation remain distinct");
            if(hunger==24)require(full==10 && empty==0 && text.equals(List.of("+")) && tips.equals(List.of("Hunger: +24","Saturation: +22.25")),"Visual limit discloses overflow and preserves uncapped values");
            if(hunger==0 && saturation==0)require(full==0 && half==0 && empty==0 && goldPixels.isEmpty() && tips.equals(List.of("Hunger: +0","Saturation: +0")),"Known zero draws no empty icons and keeps two explicit zeros");
            if(Float.isNaN(saturation))require(sprites.isEmpty() && text.equals(List.of("Nutrition unavailable")),"Invalid provider value is not a fake zero");
            }
            if(Float.isNaN(saturation))require(sprites.isEmpty() && text.equals(List.of("Nutrition unavailable")),"Invalid values are not false numeric zeros");
            var row = new java.util.LinkedHashMap<String,Object>(); row.put("blackPixelCount",blackPixels.size());
            row.putAll(Map.of("hunger",hunger,"saturation",Float.toString(saturation),"full",full,"half",half,"empty",empty,"goldPixelCount",goldPixels.size(),"tooltip",tips,"text",text,"numbers",numbers)); cases.add(row);
        }
        report.put("nutritionHudChecks",cases);
    }
    private static void require(boolean okay,String message){if(!okay)throw new IllegalStateException(message);}
    private NativeNutritionChecks(){}
}
