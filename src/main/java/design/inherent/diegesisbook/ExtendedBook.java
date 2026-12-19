package design.inherent.diegesisbook;

/** Implemented only when the reviewed native implementation can be adapted safely. */
public interface ExtendedBook {
    boolean cookingTheBook$interactive();
    java.util.List<BookBinding.Action> cookingTheBook$information();
    void cookingTheBook$attach(BookBinding binding);
    void cookingTheBook$openSearch();
    void cookingTheBook$pointer(double x, double y);
    boolean cookingTheBook$clickAt(com.pockyl.diegesis.api.client.StationView view, double x, double y, int button);
    boolean cookingTheBook$key(int key, int scan, int modifiers);
    boolean cookingTheBook$character(char character, int modifiers);
}
