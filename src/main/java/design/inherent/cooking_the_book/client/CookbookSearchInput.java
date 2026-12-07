package design.inherent.cooking_the_book.client;

import design.inherent.diegesisbook.BookTextInput;
import design.inherent.reform.presentation.ui.UiTextBuffer;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import org.lwjgl.glfw.GLFW;

/** The same native text engine as re:form, with its exact UI-local text/selection value contract. */
final class CookbookSearchInput implements BookTextInput {
    private static final class Input extends EditBox {
        private int anchor;
        Input() { super(Minecraft.getInstance().font, 0, 0, 180, 20, Component.literal("Search recipes")); setBordered(false); }
        @Override public void setHighlightPos(int position) { super.setHighlightPos(position); anchor = Math.clamp(position, 0, getValue().length()); }
        UiTextBuffer state() { return new UiTextBuffer(getValue(), getCursorPosition(), Math.clamp(anchor, 0, getValue().length())); }
    }
    private Input input;
    private boolean expanded;
    private int first;
    private float scale = .55f;
    private Display display = new Display("",0,0,0,false);
    @Override public void open(String current, int maximumCharacters, Consumer<String> changed) {
        if (current.length() > maximumCharacters || maximumCharacters > 4096) throw new IllegalArgumentException("Search text exceeds the admitted input length");
        if (input == null) {
            input = new Input(); input.setMaxLength(maximumCharacters); input.setValue(current); input.setResponder(changed);
        }
        expanded = true; input.setFocused(true);
    }
    @Override public boolean expanded() { return expanded; }
    @Override public boolean focused() { return input != null && input.isFocused(); }
    @Override public String value() { return input == null ? "" : input.getValue(); }
    @Override public void blur() { if (input != null) input.setFocused(false); if (value().isEmpty()) expanded = false; }
    @Override public void clear() { if (input != null) { input.setValue(""); input.setFocused(false); } expanded = false; first = 0; }
    @Override public void close() { if (input != null) input.setResponder(ignored -> {}); input = null; expanded = false; first = 0; display = new Display("",0,0,0,false); }
    @Override public boolean key(int key, int scan, int modifiers) {
        if (!focused()) return false;
        if (key == GLFW.GLFW_KEY_ESCAPE || key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) { blur(); return true; }
        if (key == GLFW.GLFW_KEY_TAB) { blur(); return false; }
        input.keyPressed(key,scan,modifiers); return true;
    }
    @Override public boolean character(char character, int modifiers) { if (!focused()) return false; input.charTyped(character,modifiers); return true; }
    @Override public void click(float x, boolean extendSelection) {
        if (input == null) return;
        input.setFocused(true);
        int offset = Minecraft.getInstance().font.getSplitter().plainIndexAtWidth(display.text(), Math.max(0,Math.round(x / scale)), Style.EMPTY);
        input.moveCursorTo(Math.min(value().length(),first + offset), extendSelection);
    }
    @Override public void update(float width, float scale) {
        this.scale = scale;
        if (input == null || !expanded) { display = new Display("",0,0,0,false); return; }
        var state = input.state(); var font = Minecraft.getInstance().font;
        first = Math.clamp(first,0,state.caret());
        while (first < state.caret() && font.width(state.text().substring(first,state.caret())) * scale > width) first = Math.min(state.caret(),state.text().offsetByCodePoints(first,1));
        String visible = font.plainSubstrByWidth(state.text().substring(first), Math.max(1,(int)(width / scale)));
        int last = first + visible.length(), start = Math.clamp(Math.min(state.caret(),state.anchor()),first,last), end = Math.clamp(Math.max(state.caret(),state.anchor()),first,last);
        display = new Display(visible,font.width(state.text().substring(first,state.caret())) * scale,
                font.width(state.text().substring(first,start)) * scale,font.width(state.text().substring(first,end)) * scale,input.isFocused());
    }
    @Override public Display display() { return display; }
}
