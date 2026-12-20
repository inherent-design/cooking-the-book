package design.inherent.cooking_the_book.nativetest;

import com.pockyl.diegesis.api.client.book.PageCanvas;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

/** Records the loaded effect drawer using the actual translated font metrics. */
final class NativeEffectLayoutChecks {
    private record Box(float y, float height) { float center() { return y + height / 2; } }

    static void check(Object source, String recipe, Map<String, Object> report) {
        var observations = new ArrayList<Object>();
        boolean[] nameShapes = new boolean[2];
        try {
            var draw = source.getClass().getDeclaredMethod("drawEffects", PageCanvas.class, String.class,
                    float.class, float.class, float.class, float.class, float.class);
            draw.setAccessible(true);
            for (float width : new float[]{59, 42}) {
                var contents = new ArrayList<Box>();
                var font = Minecraft.getInstance().font;
                PageCanvas canvas = (PageCanvas) Proxy.newProxyInstance(PageCanvas.class.getClassLoader(),
                        new Class<?>[]{PageCanvas.class}, (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "live": return false;
                        case "ink": return 0xFF202020;
                        case "measure": return font.width((Component)args[0]) * ((Number)args[1]).floatValue();
                        case "image": contents.add(new Box(((Number)args[8]).floatValue(), ((Number)args[10]).floatValue())); return null;
                        case "text", "wrapped": {
                            boolean wrap = method.getName().equals("wrapped");
                            float scale = ((Number)args[wrap ? 4 : 3]).floatValue();
                            int lines = wrap ? Math.min(((Number)args[5]).intValue(), font.split((Component)args[0],
                                    Math.max(1, (int)(((Number)args[3]).floatValue() / scale))).size()) : 1;
                            if (wrap) nameShapes[lines > 1 ? 1 : 0] = true;
                            float height = lines * font.lineHeight * scale;
                            contents.add(new Box(((Number)args[2]).floatValue(), height));
                            return wrap ? height : font.width((Component)args[0]) * scale;
                        }
                        case "tooltip": {
                            var row = new Box(((Number)args[1]).floatValue(), ((Number)args[3]).floatValue());
                            if (contents.size() != 3) throw new IllegalStateException("Expected effect name, clock, and duration");
                            for (var box : contents) if (Math.abs(box.center() - row.center()) > .001f
                                    || box.y < row.y || box.y + box.height > row.y + row.height)
                                throw new IllegalStateException("Effect contents do not share their hover row center: " + contents + " in " + row);
                            observations.add(Map.of("width", width, "row", row.toString(), "contents", List.copyOf(contents).toString()));
                            contents.clear(); return null;
                        }
                        default: throw new IllegalStateException("Unexpected effect canvas command " + method.getName());
                    }
                });
                draw.invoke(source, canvas, recipe, 8f, 10f, width, .432f, 94f);
            }
            if (!nameShapes[0] || !nameShapes[1]) throw new IllegalStateException("Effect alignment must cover single and wrapped names");
            report.put("effectRowAlignment", observations);
        } catch (ReflectiveOperationException error) {
            Throwable cause = error instanceof java.lang.reflect.InvocationTargetException ? error.getCause() : error;
            throw new IllegalStateException(cause.getMessage(), cause);
        }
    }
    private NativeEffectLayoutChecks() {}
}
