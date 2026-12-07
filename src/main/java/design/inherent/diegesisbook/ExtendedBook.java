package design.inherent.diegesisbook;

/** Implemented only when the reviewed native implementation can be adapted safely. */
public interface ExtendedBook {
    void cookingTheBook$attach(BookBinding binding);
    void cookingTheBook$openSearch();
    boolean cookingTheBook$key(int key, int scan, int modifiers);
    boolean cookingTheBook$character(char character, int modifiers);
}
