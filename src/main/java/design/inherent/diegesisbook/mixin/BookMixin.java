package design.inherent.diegesisbook.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.pockyl.diegesis.api.client.StationView;
import com.pockyl.diegesis.api.client.book.Book;
import design.inherent.diegesisbook.*;
import net.minecraft.client.renderer.MultiBufferSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

/** Glue only: all additional behavior is opt-in and lives in the extractable bridge. */
@Mixin(value = Book.class, remap = false)
public abstract class BookMixin implements ExtendedBook {
    @Unique private BookExtension cookingTheBook$extension;
    @Override public boolean cookingTheBook$interactive() { return cookingTheBook$extension != null && cookingTheBook$extension.interactive(); }
    @Override public java.util.List<BookBinding.Action> cookingTheBook$information() { return cookingTheBook$extension == null ? java.util.List.of() : cookingTheBook$extension.information(); }
    @Override public void cookingTheBook$attach(BookBinding binding) { cookingTheBook$extension = new BookExtension(this, binding); }
    @Override public void cookingTheBook$openSearch() { if (cookingTheBook$extension != null) cookingTheBook$extension.openSearch(); }
    @Override public void cookingTheBook$pointer(double x, double y) { if (cookingTheBook$extension != null) cookingTheBook$extension.pointer(x, y); }
    @Override public boolean cookingTheBook$clickAt(StationView view, double x, double y, int button) {
        if (cookingTheBook$extension == null) return false;
        cookingTheBook$extension.pointer(x, y); return cookingTheBook$extension.click(view, button);
    }
    @Override public boolean cookingTheBook$key(int key,int scan,int modifiers) { return cookingTheBook$extension != null && cookingTheBook$extension.key(key,scan,modifiers); }
    @Override public boolean cookingTheBook$character(char character,int modifiers) { return cookingTheBook$extension != null && cookingTheBook$extension.character(character,modifiers); }
    @Inject(method = "shut", at = @At("HEAD"))
    private void cookingTheBook$closeSearch(StationView view, CallbackInfo ci) { if (cookingTheBook$extension != null) cookingTheBook$extension.closeSearch(); }
    @Inject(method = "drawTabs", at = @At("HEAD"), cancellable = true)
    private void cookingTheBook$searchSlip(@Coerce Object sheet, CallbackInfo ci) { if (cookingTheBook$extension != null && cookingTheBook$extension.handlesSearch() && (boolean)NativeBookAccess.call(this,"searching")) ci.cancel(); }
    @Inject(method = "pages", at = @At("HEAD"), cancellable = true)
    private void cookingTheBook$pages(CallbackInfoReturnable<Integer> ci) { if (cookingTheBook$extension != null && cookingTheBook$extension.lines()) ci.setReturnValue(cookingTheBook$extension.pages()); }
    @Inject(method = "placeIndex", at = @At("RETURN"), cancellable = true)
    private void cookingTheBook$index(@Coerce Object entry, CallbackInfoReturnable<Integer> ci) { if (cookingTheBook$extension != null && cookingTheBook$extension.lines()) ci.setReturnValue(cookingTheBook$extension.pageIndex(ci.getReturnValue())); }
    @Inject(method = "entryAt", at = @At("HEAD"), cancellable = true)
    private void cookingTheBook$entry(float x, float y, CallbackInfoReturnable<Object> ci) { if (cookingTheBook$extension != null && cookingTheBook$extension.lines()) ci.setReturnValue(cookingTheBook$extension.entryAt(x, y)); }
    @Redirect(method = "side", at = @At(value = "INVOKE", target = "Lcom/pockyl/diegesis/api/client/book/BookSource;drawer(Lcom/pockyl/diegesis/api/client/book/BookPage;)Lcom/pockyl/diegesis/api/client/book/BookPageDrawer;"))
    private com.pockyl.diegesis.api.client.book.BookPageDrawer cookingTheBook$rightDrawer(com.pockyl.diegesis.api.client.book.BookSource source, com.pockyl.diegesis.api.client.book.BookPage page) {
        if (cookingTheBook$extension != null && cookingTheBook$extension.replacesRightPage()) return (canvas, selected) -> {};
        return source.drawer(page);
    }
    @Inject(method = "drawDish", at = @At("HEAD"), cancellable = true)
    private void cookingTheBook$replaceRight(@Coerce Object sheet, @Coerce Object entry, boolean live, CallbackInfo ci) {
        if (cookingTheBook$extension != null && cookingTheBook$extension.replacesRightPage()) ci.cancel();
    }
    @Inject(method = "drawList", at = @At("HEAD"), cancellable = true)
    private void cookingTheBook$list(@Coerce Object sheet, @Coerce Object leaf, boolean live, CallbackInfo ci) { if (cookingTheBook$extension != null && cookingTheBook$extension.drawList(sheet, leaf, live)) ci.cancel(); }
    @Inject(method = "drawList", at = @At("TAIL"))
    private void cookingTheBook$batchBack(@Coerce Object sheet, @Coerce Object leaf, boolean live, CallbackInfo ci) { if (cookingTheBook$extension != null) cookingTheBook$extension.drawBatchBack(sheet, leaf, live); }
    @Redirect(method = "lay", at = @At(value = "INVOKE", target = "Lcom/pockyl/diegesis/api/client/book/Book;closePlace()V"))
    private void cookingTheBook$keepVariants(Book target) { if (cookingTheBook$extension == null || !cookingTheBook$extension.keepVariantsOpen()) NativeBookAccess.call(target, "closePlace"); }
    @Inject(method = "seeShown", at = @At("HEAD"), cancellable = true)
    private void cookingTheBook$seen(CallbackInfo ci) { if (cookingTheBook$extension != null && cookingTheBook$extension.lines()) { cookingTheBook$extension.seeShown(); ci.cancel(); } }
    @Inject(method = "shownAt", at = @At("HEAD"), cancellable = true)
    private void cookingTheBook$shown(@Coerce Object entry, CallbackInfoReturnable<Object> ci) { if (cookingTheBook$extension != null) ci.setReturnValue(cookingTheBook$extension.preferred(entry)); }
    @Inject(method = "onRibbon", at = @At("HEAD"), cancellable = true)
    private void cookingTheBook$ribbon(CallbackInfoReturnable<Boolean> ci) { if (cookingTheBook$extension != null) ci.setReturnValue(false); }
    @Redirect(method = "side", at = @At(value = "INVOKE", target = "Lcom/pockyl/diegesis/api/client/book/Book$Sheet;ribbon(Z)V"))
    private void cookingTheBook$drawRibbon(@Coerce Object sheet, boolean lit) { if (cookingTheBook$extension == null) NativeBookAccess.call(sheet, "ribbon", lit); }
    @Inject(method = "side", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;popPose()V", remap = true))
    private void cookingTheBook$actions(PoseStack pose, MultiBufferSource buffers, boolean left, float turn, float height, @Coerce Object leaf, boolean resting, CallbackInfo ci) { if (cookingTheBook$extension != null) cookingTheBook$extension.drawActions(pose, buffers, left, resting); }
    @Inject(method = "followCursor", at = @At("TAIL"))
    private void cookingTheBook$cursor(StationView view, CallbackInfo ci) { if (cookingTheBook$extension != null) cookingTheBook$extension.cursor(view); }
    // Native take() still recognizes a deliberate resize. Only the idle corner hover cue is suppressed.
    @Redirect(method = "place", at = @At(value = "INVOKE", target = "Lcom/pockyl/diegesis/api/client/book/Book;corner(F)[I"))
    private int[] cookingTheBook$quietCorner(Book target, float margin) { return cookingTheBook$extension == null ? (int[])NativeBookAccess.call(target, "corner", margin) : null; }
    @Inject(method = "onNothing", at = @At("HEAD"), cancellable = true)
    private void cookingTheBook$empty(CallbackInfoReturnable<Boolean> ci) { if (cookingTheBook$extension != null && cookingTheBook$extension.overAction()) ci.setReturnValue(false); }
    @Inject(method = "click", at = @At("HEAD"), cancellable = true)
    private void cookingTheBook$click(StationView view, int button, CallbackInfo ci) { if (cookingTheBook$extension != null && cookingTheBook$extension.click(view, button)) ci.cancel(); }
    @Inject(method = "frame", at = @At("TAIL"))
    private void cookingTheBook$tooltip(StationView view, float dt, CallbackInfo ci) { if (cookingTheBook$extension != null) cookingTheBook$extension.frame(view); }
}
