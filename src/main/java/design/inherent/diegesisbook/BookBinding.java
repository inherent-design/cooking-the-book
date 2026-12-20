package design.inherent.diegesisbook;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/** Consumer-owned actions. Coordinates are centers in the complete 144 × 96 spread. */
public interface BookBinding {
    enum Edge { TOP, OUTER_RIGHT, PAPER }
    enum Role { ACTION, QUERY, INFORMATION, CHECKBOX, SELECTOR, MENU_ITEM, ICON, SEGMENTED, SOURCE_CHOICE }
    default java.util.Optional<BookTextInput> queryInput() { return java.util.Optional.empty(); }
    /** Optional paper in the right page's own plane; the consumer owns its state and commands. */
    record Paper(float x, float y, float width, float height, List<Caption> captions, boolean replacesPage) {
        public Paper(float x,float y,float width,float height,List<Caption> captions) { this(x,y,width,height,captions,false); }
        public Paper { captions = List.copyOf(captions); }
        public boolean contains(float px, float py) { return px >= x && px < x + width && py >= y && py < y + height; }
    }
    record Caption(float x, float y, float width, float scale, Component text) {}
    default java.util.Optional<Paper> paper() { return java.util.Optional.empty(); }
    default void dismissPaper() {}
    record Action(String id, float x, float y, float width, float height, ResourceLocation icon,
                  Component label, boolean enabled, boolean selected, boolean bookmark, Edge edge, Role role, Component face) {
        public Action(String id,float x,float y,float width,float height,ResourceLocation icon,Component label,boolean enabled,boolean selected,boolean bookmark,Edge edge,Role role) {
            this(id,x,y,width,height,icon,label,enabled,selected,bookmark,edge,role,label);
        }
        public boolean contains(float px, float py) { return px >= x - width / 2 && px < x + width / 2 && py >= y - height / 2 && py < y + height / 2; }
    }
    /** Consumer facts for a list row; this bridge owns only their measured presentation. */
    record Artwork(ResourceLocation texture, float u0, float u1, float v0, float v1) {
        public static Artwork image(ResourceLocation texture) { return new Artwork(texture, 0, 1, 0, 1); }
    }
    record Summary(Component value, Artwork icon, List<Component> tooltip) {
        public Summary { value = value.copy(); tooltip = tooltip.stream().map(Component::copy).map(c -> (Component)c).toList(); }
    }
    default Summary summary(com.pockyl.diegesis.api.client.book.BookPage page) { return null; }
    default void pointerMoved() {}
    default long presentationRevision() { return 0; }
    List<Action> actions();
    void activate(String id);
    default String keyboardFocus() { return ""; }
    /** The consumer can suppress controls while its own modal owns input. */
    default boolean acceptsInput() { return true; }
    /** Keep a variants grid available after an inspection-only recipe selection. */
    default boolean keepVariantsOpen() { return false; }
}
