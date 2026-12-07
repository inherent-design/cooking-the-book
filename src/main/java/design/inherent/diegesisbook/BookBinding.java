package design.inherent.diegesisbook;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/** Consumer-owned actions. Coordinates are centers in the complete 144 × 96 spread. */
public interface BookBinding {
    enum Edge { TOP, OUTER_RIGHT, PAPER }
    enum Role { ACTION, QUERY }
    default java.util.Optional<BookTextInput> queryInput() { return java.util.Optional.empty(); }
    /** Optional paper in the right page's own plane; the consumer owns its state and commands. */
    record Paper(float x, float y, float width, float height, List<Caption> captions) {
        public Paper { captions = List.copyOf(captions); }
        public boolean contains(float px, float py) { return px >= x && px < x + width && py >= y && py < y + height; }
    }
    record Caption(float x, float y, float width, float scale, Component text) {}
    default java.util.Optional<Paper> paper() { return java.util.Optional.empty(); }
    default void dismissPaper() {}
    record Action(String id, float x, float y, float width, float height, ResourceLocation icon,
                  Component label, boolean enabled, boolean selected, boolean bookmark, Edge edge, Role role) {
        public boolean contains(float px, float py) { return px >= x - width / 2 && px < x + width / 2 && py >= y - height / 2 && py < y + height / 2; }
    }
    List<Action> actions();
    void activate(String id);
    default String keyboardFocus() { return ""; }
    /** The consumer can suppress controls while its own modal owns input. */
    default boolean acceptsInput() { return true; }
    /** Keep a variants grid available after an inspection-only recipe selection. */
    default boolean keepVariantsOpen() { return false; }
}
