package design.inherent.cooking_the_book.nativetest;

import com.pockyl.diegesis.api.client.StationView;
import com.pockyl.diegesis.api.client.book.BookSource;
import com.pockyl.diegesis.api.client.book.PageCanvas;
import java.lang.reflect.*;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

/** Loaded recipes through the real drawer at the exact native page dimensions. */
final class NativeDetailChecks {
    static void check(StationView view, Object source, Map<String,Object> report) throws Exception {
        var active = design.inherent.cooking_the_book.client.CookbookPreferences.current().orElseThrow();
        var consumed = (design.inherent.cooking_the_book.CookbookSettings.Values)field(source,"previousPreferences").get(source);
        require(active.equals(consumed),"Actual book publication consumes the current preferences");
        boolean numbers = consumed.nutrition() == design.inherent.cooking_the_book.CookbookSettings.Nutrition.NUMBERS;
        BookSource book = (BookSource)source; int rows=0, shortages=0, bases=0; List<Object> examples=new ArrayList<>(); Map<String,Integer> categories=new TreeMap<>();
        var foldField=com.pockyl.diegesis.api.client.book.Book.class.getDeclaredField("FOLD_WIDTH");foldField.setAccessible(true);float fold=((Number)foldField.get(null)).floatValue();
        for(var recipe:book.pages(view)) {
            List<Map<String,Object>> drawn=new ArrayList<>(); List<float[]> images=new ArrayList<>(); List<float[]> cells=new ArrayList<>(); List<String> labels=new ArrayList<>(); List<List<String>> tips=new ArrayList<>();
            int[] counts={0,0};
            PageCanvas c=(PageCanvas)Proxy.newProxyInstance(PageCanvas.class.getClassLoader(),new Class<?>[]{PageCanvas.class},(proxy,m,a)->{
                switch(m.getName()) {
                    case "width":return 72f; case "height":return 96f;case "left":return fold;case "middle":return 36f;case "time":return 0f;
                    case "live", "leftPage", "hovered":return false;
                    case "ink":return 0xFF202020;
                    case "measure":return Minecraft.getInstance().font.width((Component)a[0])*((Number)a[1]).floatValue();
                    case "rect", "item": {
                        float x=((Number)a[1-(m.getName().equals("rect")?1:0)]).floatValue();
                        if(m.getName().equals("item")) {bounds(((Number)a[1]).floatValue(),((Number)a[2]).floatValue(),((Number)a[3]).floatValue(),((Number)a[3]).floatValue());counts[0]++;}
                        else {bounds(((Number)a[0]).floatValue(),((Number)a[1]).floatValue(),((Number)a[2]).floatValue(),((Number)a[3]).floatValue());require((Integer)a[4]!=0xFFB52F2F,"Old dark shortage bar is absent");if((Integer)a[4]==0xFFFF5555)counts[1]++;if((Integer)a[4]==0x282C241A)cells.add(new float[]{((Number)a[0]).floatValue(),((Number)a[1]).floatValue(),((Number)a[2]).floatValue(),((Number)a[3]).floatValue()});}
                        return null;
                    }
                    case "image": { float x=((Number)a[7]).floatValue(),y=((Number)a[8]).floatValue(),w=((Number)a[9]).floatValue(),h=((Number)a[10]).floatValue();bounds(x,y,w,h);if(a[0].toString().contains("textures/gui/sprites/hud/food_"))images.add(new float[]{x,y,w,h});return null; }
                    case "tooltip":{if(a[4] instanceof List<?> lines)tips.add(lines.stream().map(line->((Component)line).getString()).toList());return null;}
                    case "text", "wrapped": {
                        boolean wrapped=m.getName().equals("wrapped");
                        Component text=(Component)a[0]; float x=((Number)a[1]).floatValue(),y=((Number)a[2]).floatValue(),scale=((Number)a[wrapped?4:3]).floatValue();
                        int lines=wrapped?Math.min(((Number)a[5]).intValue(),Minecraft.getInstance().font.split(text,Math.max(1,(int)(((Number)a[3]).floatValue()/scale))).size()):1;
                        float height=lines*Minecraft.getInstance().font.lineHeight*scale;
                        bounds(x,y,wrapped?((Number)a[3]).floatValue():Minecraft.getInstance().font.width(text)*scale,height);
                        require(!text.getString().equals("−1"),"Shortage text is absent; missing units keep their spatial bars");
                        labels.add(text.getString());drawn.add(Map.of("text",text.getString(),"x",x,"y",y,"height",height,"scale",scale));
                        return wrapped?height:Minecraft.getInstance().font.width(text)*scale;
                    }
                    default:throw new IllegalStateException("Unexpected canvas "+m.getName());
                }
            });
            book.drawer(recipe).draw(c,recipe); if(labels.stream().anyMatch(s->s.startsWith("No ")||s.startsWith("Recipe unavailable")))continue;
            var match=((Map<?,?>)field(source,"matches").get(source)).get(recipe.key().toString());
            if(match instanceof design.inherent.cooking_the_book.RecipeCatalog.Match actual){categories.merge(actual.recipe().station() + (actual.recipe().flexible()?" flex":" normal"),1,Integer::sum);require(cells.size()==actual.recipe().ingredients().size(),"Every category uses only actual ingredient cells");for(float[] cell:cells)require(cell[2]==cell[3],"Compact input cells are square");require(recipe.note().getString().equals(actual.stockReady()?"Ready":actual.missingTypes()==0?"Vessel":"−"+actual.missingTypes()),"Visible suggestion subtext stays unchanged");if(!report.containsKey("detailHover")&&counts[1]>0&&!cells.isEmpty()){var cell=cells.getFirst();report.put("detailHover",Map.of("recipe",recipe.key().toString(),"x",cell[0]+cell[2]/2,"y",cell[1]+cell[3]/2));}}
            var food = recipe.result().getFoodProperties(Minecraft.getInstance().player);
            require(food!=null,"The loaded food recipe has actual food properties");
            int expectedImages = numbers ? 2 : (int)Math.ceil(Math.min(20,food.nutrition())/2.0);
            require(images.size()==expectedImages,"Actual drawer uses the selected nutrition mode's icon count");
            require(labels.stream().filter(s->s.matches("(?:\\+\\d+(?:\\.\\d)?|<0\\.1)")).count()==(numbers ? 2 : 0),"Only numeric mode has two visible rounded amounts");
            require(labels.contains("Vessel:"),"Vessel label is separate");
            for(int i=0;i<drawn.size();i++)if(drawn.get(i).get("text").equals("Vessel:")||drawn.get(i).get("text").equals("Base:")){
                require(Math.abs(((Number)drawn.get(i).get("x")).floatValue()-(fold+12))<.01f,"Footer icon gutter remains reserved with or without an icon");
                require(Math.abs(((Number)drawn.get(i+1).get("x")).floatValue()-(fold+12))<.01f,"Footer value keeps the label's icon gutter");
            }
            for(var tip:tips){
                if(!numbers && tip.size()==2 && tip.getFirst().startsWith("Hunger: +")){
                    require(tip.equals(List.of("Hunger: +"+food.nutrition(),"Saturation: +"+new java.math.BigDecimal(Float.toString(food.saturation())).stripTrailingZeros().toPlainString())),"Icon mode retains exact loaded food values in its own tooltip");
                    continue;
                }
                require(tip.size()==1,"Tooltip contains a name, not a paragraph");String text=tip.getFirst();require(!text.contains(" ×1")&&!text.contains("missing")&&!text.contains("quality")&&!text.startsWith("Vessel: ")&&!text.startsWith("Base: "),"No redundant quantity, status, or technical prose in tooltips");}
            for(String label:labels) require(!label.equals("Stock ready")&&!label.matches("Missing \\d+ types?")&&!label.startsWith("Base: "),"Removed summary and inline base");
            if(labels.contains("Base:"))bases++;
            var vessel=drawn.stream().filter(r->r.get("text").equals("Vessel:")).findFirst().orElseThrow();
            for(float[] image:images)require(image[1]+image[3]<=((Number)vessel.get("y")).floatValue(),"Nutrition clears footer");
            require(field(source,"detailPages").getInt(source)==1,"Compact details fit one native page");
            shortages+=counts[1];rows++;
            if(examples.size()<4)examples.add(Map.of("recipe",recipe.key().toString(),"text",drawn,"items",counts[0],"shortages",counts[1]));
        }
        require(rows>0&&shortages>0&&bases>0,"Loaded recipes cover detail pages, shortages, and soup bases");
        NativeNutritionChecks.check(report);
        NativeBatchFamilyChecks.check(view,report);
        report.put("detailProjection",Map.of("canvas","72x96 native dimensions; recording commands, not pixels","nutritionMode",consumed.nutrition().name(),"recipes",rows,"shortages",shortages,"bases",bases,"examples",examples,"categories",categories));
    }
    private static void bounds(float x,float y,float w,float h){require(x>=-.01&&y>=-.01&&x+w<=72.01&&y+h<=96.01,"Detail bounds "+List.of(x,y,w,h));}
    private static Field field(Object o,String n)throws Exception{Field f=o.getClass().getDeclaredField(n);f.setAccessible(true);return f;}
    private static void require(boolean b,String s){if(!b)throw new IllegalStateException(s);}
}
