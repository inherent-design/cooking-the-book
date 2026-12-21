package design.inherent.diegesisbook;

import com.mojang.blaze3d.vertex.PoseStack;
import com.pockyl.diegesis.api.client.StationView;
import com.pockyl.diegesis.api.client.DiegesisClient;
import com.pockyl.diegesis.api.client.book.BookPage;
import com.pockyl.diegesis.api.client.book.BookSource;
import com.pockyl.diegesis.api.client.book.BookStyle;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;
import org.joml.Vector3f;
import static design.inherent.diegesisbook.NativeBookAccess.*;

/** Per-book presentation, using the native sheet renderer and the native selection/animation. */
public final class BookExtension {
    private final Object book;
    private final BookBinding binding;
    private List<?> cached = List.of();
    private Object language;
    private MeasuredList layout = MeasuredList.of(List.of());
    private List<List<FormattedCharSequence>> names = List.of(), notes = List.of();
    private static long resourceEpoch;
    private long observedResources = -1;
    private record Cached(List<?> entries, Object language, MeasuredList layout, List<List<FormattedCharSequence>> names, List<List<FormattedCharSequence>> notes) {}
    private Cached previous;
    private List<BookBinding.Action> information = List.of();
    private long informationRevision = -1;
    public List<BookBinding.Action> information() {
        return interactive() && informationRevision == binding.presentationRevision() && binding.paper().isEmpty() ? information : List.of();
    }
    public static void resourcesChanged() { resourceEpoch++; }
    private String hovered = "";
    private float pointerX = Float.NaN, pointerY = Float.NaN;
    private double screenX = Double.NaN, screenY = Double.NaN;
    public void pointer(double x, double y) {
        if (Double.isFinite(screenX) && Double.isFinite(screenY) && (screenX != x || screenY != y)) binding.pointerMoved();
        screenX = x; screenY = y;
    }
    private final BookTextInput query;
    private boolean mouseHeld, controlHeld;
    // Ownership of a forwarded library request, not another query or keyboard service.
    private static BookExtension typingRequestOwner;
    private StationView typingView;
    private boolean typingRequested;
    private long typingTransitions;
    private void syncTyping(StationView view) {
        boolean wanted = query != null && query.focused() && interactive() && view.isFocused() && get(book, "station") == view;
        if (!wanted) { releaseTyping(); return; }
        if (!typingRequested || typingRequestOwner != this) {
            DiegesisClient.textInput(true); typingRequestOwner = this; typingView = view;
            typingRequested = true; typingTransitions++;
        }
    }
    private void syncTyping() {
        Object station = get(book, "station");
        if (station instanceof StationView view) syncTyping(view); else releaseTyping();
    }
    private void releaseTyping() {
        if (!typingRequested) return;
        if (typingRequestOwner == this) {
            // A retired book must not dismiss another station's newly focused keyboard.
            if (DiegesisClient.focusedStation().map(view -> view == typingView).orElse(true)) {
                DiegesisClient.textInput(false); typingTransitions++;
            }
            typingRequestOwner = null;
        }
        typingRequested = false; typingView = null;
    }
    private static final float QUERY_WIDTH = 48, QUERY_SCALE = .55f;
    private record QueryGeometry(float x, float y, float width, float height) {
        boolean contains(float px,float py) { return px >= x && px < x + width && py >= y && py < y + height; }
        float textX() { return x + 11; }
        float textWidth() { return clearX() - textX() - 2; }
        float clearX() { return x + width - 10; }
    }
    private static final float TEXT = .55f;
    public BookExtension(Object book, BookBinding binding) { this.book = book; this.binding = binding; query = binding.queryInput().orElse(null); }
    public boolean lines() { return (boolean)call(book, "lines") && !source().spreads(); }
    private BookSource source() { return (BookSource)get(book, "source"); }
    @SuppressWarnings("unchecked") private static List<Object> list(Object leaf) { return (List<Object>)call(leaf, "list"); }
    @SuppressWarnings("unchecked") private List<Object> listed() { return (List<Object>)call(book, "listed"); }
    private static BookPage page(Object entry) { return (BookPage)call(entry, "page"); }
    private Object shown(Object place) { return call(book, "shownAt", place); }
    private void measure(List<Object> entries) {
        Object lang = net.minecraft.locale.Language.getInstance();
        if (observedResources != resourceEpoch) { invalidate(); previous = null; observedResources = resourceEpoch; }
        if (cached == entries && language == lang) return;
        Cached old = new Cached(cached, language, layout, names, notes);
        if (previous != null && previous.entries() == entries && previous.language() == lang) {
            cached = entries; language = lang; layout = previous.layout(); names = previous.names(); notes = previous.notes(); previous = old; return;
        }
        var font = Minecraft.getInstance().font; List<Float> heights = new ArrayList<>();
        List<List<FormattedCharSequence>> n = new ArrayList<>(), s = new ArrayList<>();
        for (Object entry : entries) {
            BookPage p = page(shown(entry));
            var name = font.split(p.result().getHoverName(), 94); var note = font.split(p.note(), 94);
            int budget = Math.max(1, (int)Math.floor(69 / (font.lineHeight * TEXT)));
            if (name.size() + note.size() > budget) {
                int noteBudget = Math.min(note.size(), budget / 3);
                name = clipped(name, budget - noteBudget); note = clipped(note, noteBudget);
            }
            n.add(name); s.add(note);
            heights.add(Math.max(9, (name.size() + note.size()) * font.lineHeight * TEXT + 3 + (binding.summary(p) == null ? 0 : 7)));
        }
        previous = old; cached = entries; language = lang; names = List.copyOf(n); notes = List.copyOf(s); layout = MeasuredList.of(heights);
    }
    private static List<FormattedCharSequence> clipped(List<FormattedCharSequence> lines, int budget) {
        if (lines.size() <= budget) return lines;
        if (budget <= 0) return List.of();
        List<FormattedCharSequence> result = new ArrayList<>(lines.subList(0, budget - 1));
        result.add(Component.literal("…").getVisualOrderText()); return List.copyOf(result);
    }
    public void invalidate() { cached = List.of(); }
    public int pages() { measure(listed()); return layout.pages().size(); }
    public int pageIndex(int original) { measure(listed()); return layout.pageOf(original) * 8; }
    public Object entryAt(float x, float y) { var entries = listed(); measure(entries); int at = layout.at((int)get(book, "page"), x, y); return at < 0 ? null : entries.get(at); }
    public void seeShown() {
        var entries = listed(); measure(entries);
        for (var row : layout.page((int)get(book, "page"))) for (Object entry : variants(entries.get(row.index()))) {
            if (source().isNew(page(entry))) {
                @SuppressWarnings("unchecked") var fresh = (java.util.Set<Object>)get(book, "fresh"); fresh.add(page(entry).key());
                source().seen(page(entry)); set(book, "readPages", null);
            }
        }
    }
    @SuppressWarnings("unchecked") private static List<Object> variants(Object place) { return (List<Object>)call(place, "variants"); }
    /** Retain an explicitly chosen member; otherwise use the source's first ranked concrete recipe. */
    public Object preferred(Object place) { var variants = variants(place); Object picked = get(book, "picked"); return picked != null && variants.contains(picked) ? picked : variants.getFirst(); }
    public boolean keepVariantsOpen() { return binding.keepVariantsOpen() && get(book, "openPlace") != null; }
    public BatchBackButton batchBackButton() {
        if (!keepVariantsOpen()) return null;
        int count = listed().size(), page = (int)get(book, "page"), perPage = (int)call(book, "perPage");
        return BatchBackButton.below(Math.min(perPage, count - page * perPage), count > perPage);
    }
    private boolean overBatchBack() { var back = batchBackButton(); return interactive() && back != null && back.contains(pointerX, pointerY); }
    public void drawBatchBack(Object sheet, Object leaf, boolean live) {
        if (!binding.keepVariantsOpen() || !(boolean)call(leaf, "card")) return;
        int count = list(leaf).size(), page = (int)call(leaf, "page"), perPage = 12;
        var back = BatchBackButton.below(Math.min(perPage, count - page * perPage), count > perPage);
        PoseStack pose = (PoseStack)get(sheet, "poseStack");
        pose.pushPose();
        try {
            pose.translate(back.x() + back.width() / 2 - 3.6f, back.centerY() - 3.3f, 0); pose.scale(.6f, .6f, 1);
            call(sheet, "arrow", 0f, 0f, false, live && overBatchBack());
        } finally { pose.popPose(); }
    }
    public boolean drawList(Object sheet, Object leaf, boolean live) {
        if ((boolean)call(leaf, "card") || !source().listedAsLines() || source().spreads()) return false;
        var entries = list(leaf); measure(entries); int current = (int)call(leaf, "page");
        Object picked = get(book, "picked"), pointed = get(book, "hovered");
        var targets = new ArrayList<BookBinding.Action>();
        for (var row : layout.page(current)) {
            Object place = entries.get(row.index()), shown = shown(place); BookPage p = page(shown);
            if (picked != null && variants(place).contains(picked) || pointed != null && variants(place).contains(pointed)) call(sheet, "rect", 3f, row.y(), 63f, row.height(), .2f, 0x332F2318);
            call(sheet, "item", p.result(), 4f, row.y() + 1, 7f);
            float y = row.y() + 1;
            for (var line : names.get(row.index())) { call(sheet, "text", line, 13f, y, TEXT); y += Minecraft.getInstance().font.lineHeight * TEXT; }
            for (var line : notes.get(row.index())) { call(sheet, "text", line, 13f, y, TEXT); y += Minecraft.getInstance().font.lineHeight * TEXT; }
            var summary = binding.summary(p);
            if (summary != null) {
                var art = summary.icon();
                float centerY = y + 3;
                if (art != null) call(sheet, "image", art.texture(), 13f, centerY - 2.5f, 5f, 5f, art.u0(), art.u1(), art.v0(), art.v1(), .6f, 0xFFFFFFFF);
                call(sheet, "text", summary.value().getVisualOrderText(), 20f, centerY - Minecraft.getInstance().font.lineHeight * .48f / 2, .48f);
                if (live) {
                    var label = Component.empty();
                    for (var line : summary.tooltip()) { if (!label.getString().isEmpty()) label.append("\n"); label.append(line); }
                    targets.add(new BookBinding.Action("recipe_summary_" + p.key(), 39, y + 3, 52, 6, null, label, true, false, false, BookBinding.Edge.TOP, BookBinding.Role.INFORMATION));
                }
            }
            if (variants(place).size() > 1) call(sheet, "text", "+", 7f, row.y() + 8, .4f);
        }
        if (live) { information = List.copyOf(targets); informationRevision = binding.presentationRevision(); }
        if (layout.pages().size() > 1) {
            String number = (current + 1) + "/" + layout.pages().size(); float scale = .6f;
            call(sheet, "text", number, 33.5f - Minecraft.getInstance().font.width(number) * scale / 2, 84f, scale);
            PoseStack pose = (PoseStack)get(sheet, "poseStack");
            for (int i = 0; i < 2; i++) {
                pose.pushPose(); pose.translate(i == 0 ? 9 : 51, 83, 0); pose.scale(.6f, .6f, 1);
                call(sheet, "arrow", 0f, 0f, i != 0, live && (int)call(book, "footSide") == (i == 0 ? -1 : 1)); pose.popPose();
            }
        }
        return true;
    }
    public boolean handlesSearch() { return query != null; }
    private BookBinding.Action searchAction() { return binding.actions().stream().filter(a -> a.role() == BookBinding.Role.QUERY).findFirst().orElse(null); }
    private QueryGeometry queryGeometry() {
        var action = searchAction();
        return action == null ? null : new QueryGeometry(action.x() - action.width() / 2, action.y() - action.height() / 2, QUERY_WIDTH, action.height());
    }
    public void openSearch() {
        Object station = get(book,"station");
        if (query == null || !(station instanceof StationView view) || !interactive() || !view.isFocused()) return;
        query.open((String)get(book,"query"),(int)get(book,"QUERY_MOST"), text -> {
            if (get(book,"station") != view || !view.isFocused() || !(boolean)get(book,"wanted")) return;
            call(book,"setQuery",view,text);
        });
        var geometry = queryGeometry(); if (geometry != null) query.update(geometry.textWidth(),QUERY_SCALE);
        syncTyping(view);
        Minecraft.getInstance().getNarrator().sayNow(Component.literal("Search recipes. " + query.value()));
    }
    public boolean key(int key,int scan,int modifiers) { boolean handled = query != null && interactive() && query.key(key,scan,modifiers); syncTyping(); return handled; }
    public boolean character(char character,int modifiers) { return query != null && interactive() && query.character(character,modifiers); }
    public void closeSearch() { if (query != null) query.close(); releaseTyping(); }
    public void frame(StationView view) {
        controlHeld = view.isPointerHeld();
        if (query != null && query.expanded()) {
            var geometry = queryGeometry();
            boolean held = view.isPointerHeld();
            if (held && !mouseHeld && geometry != null && !geometry.contains(pointerX,pointerY)) query.blur();
            mouseHeld = held;
            if (geometry != null) query.update(geometry.textWidth(),QUERY_SCALE);
        }
        syncTyping(view);
        tooltip(view);
    }
    public boolean interactive() { return binding.acceptsInput() && (boolean)get(book, "wanted") && (float)get(book, "open") >= 1 && (float)get(book, "flip") >= 1; }
    private BookBinding.Action hovered() { if (!interactive()) return null; return binding.actions().stream().filter(a -> a.id().equals(hovered)).findFirst().orElse(null); }
    public boolean overAction() { return binding.paper().isPresent() || hovered() != null || overBatchBack(); }
    public void cursor(StationView view) {
        hovered = ""; pointerX = Float.NaN; pointerY = Float.NaN; if (!interactive() || !view.isFocused()) return;
        String node = ((BookStyle)get(book, "style")).node();
        if (replacesRightPage() && view.node(node).map(n -> !n.isHovered()).orElse(true)) return;
        Vector3f origin, ray;
        if (binding.paper().isPresent() && Double.isFinite(screenX) && Double.isFinite(screenY)) {
            // Explicit screen coordinates remain available when the modal overlay suppresses
            // native scene hover. Transform the same current scene ray into the moving node.
            var window = Minecraft.getInstance().getWindow();
            float sx = (float)(screenX / window.getGuiScaledWidth()), sy = (float)(screenY / window.getGuiScaledHeight());
            var p0 = view.screenOn(sx, sy, 0); var p1 = view.screenOn(sx, sy, 1);
            var target = view.node(node);
            if (p0.isEmpty() || p1.isEmpty() || target.isEmpty()) return;
            var inverse = new org.joml.Matrix4f(target.get().sceneMatrix()).invert();
            origin = inverse.transformPosition(new Vector3f(p0.get()));
            ray = inverse.transformPosition(new Vector3f(p1.get())).sub(origin);
        } else {
            var p0 = view.pointerOn(node, 0); var p1 = view.pointerOn(node, 1);
            if (p0.isEmpty() || p1.isEmpty()) return;
            origin = p0.get(); ray = new Vector3f(p1.get()).sub(origin);
        }
        float tilt = (float)call(book, "pageTilt"), fold = (float)call(book, "foldHeight");
        for (int sign : new int[]{1, -1}) {
            var point = PagePlane.intersect(origin, ray, tilt, fold, sign);
            if (point == null) continue;
            float x = point.x(), y = point.y();
            pointerX = x; pointerY = y;
            if (query != null && query.expanded()) {
                var geometry = queryGeometry();
                if (geometry != null && geometry.contains(x,y)) { var action = searchAction(); if (action != null) hovered = action.id(); return; }
            }
            for (var action : binding.actions()) if (action.contains(x, y)) { hovered = action.id(); return; }
        }
    }
    public boolean click(StationView view, int button) {
        cursor(view); var action = hovered();
        var paper = binding.paper();
        if (paper.isPresent()) {
            if (button == 0 && action != null && action.enabled()) binding.activate(action.id());
            else if (button == 0 && !paper.get().contains(pointerX, pointerY)) binding.dismissPaper();
            // Consume the dismissing click: it must never select a recipe or move an item underneath.
            return true;
        }
        if (button == 0 && overBatchBack()) { if (query != null) query.blur(); syncTyping(view); call(book, "closePlace"); return true; }
        if (query != null && query.expanded()) {
            var geometry = queryGeometry();
            if (geometry != null && geometry.contains(pointerX,pointerY)) {
                if (button == 0 && action != null && action.enabled()) {
                    if (pointerX >= geometry.clearX()) query.clear();
                    else {
                        binding.activate(action.id());
                        if (pointerX >= geometry.textX()) query.click(pointerX - geometry.textX(),view.isShiftDown());
                    }
                    syncTyping(view);
                }
                return true;
            }
        }
        if (action == null) { if (query != null) query.blur(); syncTyping(view); return false; }
        if (action.role() != BookBinding.Role.QUERY && query != null) { query.blur(); syncTyping(view); }
        if (button == 0 && action.enabled()) binding.activate(action.id()); return true;
    }

    public void tooltip(StationView view) {
        var action = interactive() && !binding.keyboardFocus().isEmpty()
                ? binding.actions().stream().filter(a -> a.id().equals(binding.keyboardFocus())).findFirst().orElse(null) : hovered();
        if (action == null && overBatchBack()) { recipeTooltip(view, Component.literal("Back to recipes")); return; }
        if (action == null && interactive()) action = binding.actions().stream().filter(a -> a.id().equals(binding.keyboardFocus())).findFirst().orElse(null);
        if (action == null && binding.paper().isPresent()) { recipeTooltip(view, null); return; }
        if (action != null && binding.paper().isPresent() && action.edge() != BookBinding.Edge.PAPER) { recipeTooltip(view, null); return; }
        if (action == null && interactive()) {
            Object nativeHover = get(book, "hovered");
            if (nativeHover != null) {
                BookPage p = page(get(book, "openPlace") != null ? nativeHover : shown(nativeHover));
                Component text = null;
                if (get(book, "openPlace") != null) text = p.result().getHoverName().copy().append(p.result().getCount() > 1 ? " ×" + p.result().getCount() : "");
                else if (clippedListTitle(nativeHover)) text = p.result().getHoverName();
                recipeTooltip(view, text);
            }
        }
        if (action != null) { var a = action;
            Component label = a.label();
            if (a.role() == BookBinding.Role.QUERY && query != null && query.expanded()) {
                var geometry = queryGeometry();
                if (geometry == null || !a.id().equals(hovered) || pointerX < geometry.clearX()) {
                    // An input's action tooltip must not cover its visible text while editing or retained.
                    view.node(((BookStyle)get(book,"style")).node()).ifPresent(n -> { n.setTooltip(null); n.setTooltipItem(ItemStack.EMPTY); });
                    set(book,"tip",null); set(book,"tipItem",ItemStack.EMPTY); return;
                }
                label = Component.literal("Clear search");
            }
            Component shownLabel = label;
            view.node(((BookStyle)get(book, "style")).node()).ifPresent(n -> { n.setTooltip(shownLabel); set(book, "tip", shownLabel); n.setTooltipItem(ItemStack.EMPTY); set(book, "tipItem", ItemStack.EMPTY); }); }
    }
    private boolean clippedListTitle(Object entry) {
        var entries = listed(); measure(entries);
        for (int i = 0; i < entries.size(); i++) if (variants(entries.get(i)).contains(entry))
            return Minecraft.getInstance().font.split(page(entry).result().getHoverName(), 94).size() > names.get(i).size();
        return false;
    }
    private void recipeTooltip(StationView view, Component text) {
        view.node(((BookStyle)get(book, "style")).node()).ifPresent(n -> { n.setTooltip(text); n.setTooltipItem(ItemStack.EMPTY); });
        set(book, "tip", text); set(book, "tipItem", ItemStack.EMPTY);
    }
    public boolean replacesRightPage() { return binding.paper().map(BookBinding.Paper::replacesPage).orElse(false); }
    /** One paper theme: fixed text baseline, inset artwork, and filled state feedback. */
    private void drawPaperControl(Object sheet, BookBinding.Action a, float x, float y, boolean lit) {
        int ink = ((int)get(book, "INK") & 0xFFFFFF) | (a.enabled() ? 0xFF000000 : 0x66000000);
        boolean pressed = lit && a.enabled() && controlHeld;
        int fill = !a.enabled() ? 0x082F2318 : pressed ? 0x77564028 : lit ? 0x554E3924 : a.selected() ? 0x444E3924 : 0x102F2318;
        if (a.role()!=BookBinding.Role.CHECKBOX && (a.role()!=BookBinding.Role.ICON || lit)) call(sheet,"rect",x,y,a.width(),a.height(),.6f,fill);
        if (a.role()==BookBinding.Role.SEGMENTED) call(sheet,"outline",x,y,a.width(),a.height(),.7f,(ink&0xFFFFFF)|(a.enabled()?0x99000000:0x44000000));
        float scale=.48f, glyph=6, padding=3, centerY=y+a.height()/2;
        if (a.role()==BookBinding.Role.ICON) {
            if(a.icon()!=null)call(sheet,"image",a.icon(),x+(a.width()-glyph)/2,centerY-glyph/2,glyph,glyph,0f,1f,0f,1f,.8f,ink);
            return;
        }
        float textX=x+padding, textWidth=a.width()-2*padding;
        if(a.role()==BookBinding.Role.CHECKBOX){
            float side=a.height(), bx=x+2, by=y, dot=.75f;
            if(lit)call(sheet,"rect",bx,by,side,side,.6f,pressed?0x77564028:0x334E3924);
            for(int i=0;i<5;i++) {
                float at=i*(side-dot)/4;
                call(sheet,"rect",bx+at,by,dot,dot,.8f,ink);call(sheet,"rect",bx+at,by+side-dot,dot,dot,.8f,ink);
                if(i>0&&i<4){call(sheet,"rect",bx,by+at,dot,dot,.8f,ink);call(sheet,"rect",bx+side-dot,by+at,dot,dot,.8f,ink);}
            }
            if(a.selected()&&a.icon()!=null)call(sheet,"image",a.icon(),bx+1,by+1,side-2,side-2,0f,1f,0f,1f,.9f,ink);
            textX=bx+side+3;textWidth=x+a.width()-padding-textX;
        } else if(a.icon()!=null){
            boolean right=a.role()==BookBinding.Role.SELECTOR;
            boolean nutrition=a.icon().getPath().matches(".*query-(hunger|saturation|combined)\\.png");
            call(sheet,"image",a.icon(),right?x+a.width()-padding-glyph:x+padding,centerY-glyph/2,glyph,glyph,0f,1f,0f,1f,.8f,nutrition?(a.enabled()?0xFFFFFFFF:0x66FFFFFF):ink);
            if(!right)textX+=glyph+2;
            textWidth-=glyph+2;
        }
        var face=a.enabled()?a.face():a.face().copy().withStyle(net.minecraft.ChatFormatting.GRAY);
        var lines=Minecraft.getInstance().font.split(face,Math.max(1,(int)(textWidth/scale)));
        // Menu names can wrap; row height reserves the complete lines at the same readable scale.
        float ty=centerY-lines.size()*Minecraft.getInstance().font.lineHeight*scale/2;
        // Single numeric segments center the digit face, excluding two trailing font rows.
        if(a.role()==BookBinding.Role.SEGMENTED && a.icon()==null && lines.size()==1
                && a.face().getString().matches("[0-9]+"))ty+=scale;
        if(a.role()==BookBinding.Role.SOURCE_CHOICE) {
            if(a.selected())call(sheet,"text","> ",x+padding,centerY-9*scale/2,scale);
        } else if(a.icon()==null&&a.role()!=BookBinding.Role.CHECKBOX)textX=x+(a.width()-Minecraft.getInstance().font.width(a.face())*scale)/2;
        for(var line:lines){float lineX=a.role()==BookBinding.Role.SOURCE_CHOICE?x+a.width()-padding-Minecraft.getInstance().font.width(line)*scale:textX;call(sheet,"text",line,lineX,ty,scale);ty+=Minecraft.getInstance().font.lineHeight*scale;}
    }
    public void drawActions(PoseStack pose, MultiBufferSource buffers, boolean left, boolean resting) {
        if (!resting || (float)get(book, "open") < 1) return;
        Object sheet = sheet(book, pose, buffers);
        if (!left) binding.paper().ifPresent(paper -> {
            float x = paper.x() - 72;
            if (!paper.replacesPage()) {
                call(sheet, "rect", x + 1, paper.y() + 1, paper.width(), paper.height(), .1f, 0x55382718);
                pose.pushPose();
                try {
                    pose.translate(x, paper.y(), .3f); pose.scale(paper.width() / 72, paper.height() / 96, 1);
                    call(sheet, "paper", false);
                } finally { pose.popPose(); }
            }
            for (var caption : paper.captions()) {
                float y = caption.y();
                for (var line : Minecraft.getInstance().font.split(caption.text(), Math.max(1, (int)(caption.width() / caption.scale())))) {
                    call(sheet, "text", line, caption.x() - 72, y, caption.scale());
                    y += Minecraft.getInstance().font.lineHeight * caption.scale();
                }
            }
        });
        for (var action : binding.actions()) {
            if ((action.x() < 72) != left) continue;
            float pageOffset = left ? 0 : 72;
            float x = action.x() - pageOffset - action.width() / 2, y = action.y() - action.height() / 2;
            boolean lit = action.id().equals(hovered) || action.id().equals(binding.keyboardFocus());
            if (action.role() == BookBinding.Role.INFORMATION) {
                if (lit) call(sheet, "outline", x, y, action.width(), action.height(), .7f, ((int)get(book, "INK") & 0xFFFFFF) | 0x66000000);
                continue;
            }
            boolean expanded = action.role() == BookBinding.Role.QUERY && query != null && query.expanded();
            if (action.edge() == BookBinding.Edge.PAPER) {
                drawPaperControl(sheet, action, x, y, lit);
                continue;
            }
            // One explicit attachment edge. Use the same native paper, ink, and edge strokes as Search.
            pose.pushPose();
            if (action.edge() == BookBinding.Edge.OUTER_RIGHT) {
                pose.translate(x,y,.4f); pose.mulPose(new org.joml.Quaternionf().rotationZ((float)Math.PI / 2));
                if (expanded) call(sheet,"slip",0f,action.height(),QUERY_WIDTH - 1,query.focused());
                else call(sheet,"tab",0f,action.height(),0f,false,lit,ItemStack.EMPTY,0f,false,false);
            } else {
                pose.translate(x,y + action.height(),.4f); pose.scale(1,action.height() / 11,1);
                call(sheet,"tab",0f,action.width(),0f,false,lit,ItemStack.EMPTY,0f,false,false);
            }
            pose.popPose();
            if (action.bookmark() && action.selected()) call(sheet,"rect",x + 1,y + 1,action.width() - 2,action.height() - 1,.6f,0xFF9C3E37);
            int ink = action.bookmark() && action.selected() ? 0xFFFFF3DB : action.enabled() ? (int)get(book,"INK") : 0xFF9C947F;
            float iconX = x + (action.width() - 7) / 2 - (action.edge()==BookBinding.Edge.OUTER_RIGHT ? 1 : 0), iconY = y + (action.height() - 7) / 2;
            if (action.role() == BookBinding.Role.QUERY && action.icon() == null) call(sheet,"magnifier",iconX,iconY);
            else if (action.icon() == null) call(sheet,"text","×",x + 2,y + (action.height() - 7) / 2,.75f);
            else call(sheet,"image",action.icon(),iconX,iconY,7f,7f,0f,1f,0f,1f,.7f,ink);
            if (expanded) {
                var geometry = queryGeometry(); var text = query.display();
                float tx = geometry.textX() - pageOffset, ty = y + (action.height() - 9 * QUERY_SCALE) / 2;
                if (text.selectionTo() > text.selectionFrom()) call(sheet,"rect",tx + text.selectionFrom(),ty,text.selectionTo() - text.selectionFrom(),9 * QUERY_SCALE,.62f,0x557C683B);
                call(sheet,"text",text.text(),tx,ty,QUERY_SCALE);
                if (text.focused() && (float)get(book,"time") % 1 < .5f) call(sheet,"rect",tx + text.caret(),ty,.4f,9 * QUERY_SCALE,.72f,ink);
                call(sheet,"text","×",geometry.clearX() - pageOffset + 2,ty,.6f);
            }
        }
    }
}
