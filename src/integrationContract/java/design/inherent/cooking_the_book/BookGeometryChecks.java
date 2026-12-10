package design.inherent.cooking_the_book;

import design.inherent.diegesisbook.MeasuredList;
import java.util.List;
import java.util.ArrayList;

/** Independent bounds and coverage assertions for mixed-height native list pagination. */
public final class BookGeometryChecks {
    public static void main(String[] ignored) {
        int assertions = 0;
        for (var heights : List.of(List.<Float>of(), List.of(9f), List.of(72f,9f), List.of(21f,36f,14f,19f,9f,40f))) {
            var plan = MeasuredList.of(heights); List<Integer> seen = new ArrayList<>();
            for (int p = 0; p < plan.pages().size(); p++) {
                float bottom = 5;
                for (var row : plan.page(p)) {
                    require(row.y() >= bottom && row.y() + row.height() <= 77, "Rows fit the native list area"); assertions++;
                    require(plan.at(p, 13, row.y() + .1f) == row.index(), "Painted row is hit"); assertions++;
                    require(plan.pageOf(row.index()) == p, "Selection restores the row's measured page"); assertions++;
                    require(plan.at(p, 2, row.y()) == -1 && plan.at(p, 66, row.y()) == -1, "Side gutters are not rows"); assertions++;
                    bottom = row.y() + row.height(); seen.add(row.index());
                }
                require(plan.at(p, 13, 78) == -1, "Footer is never a recipe"); assertions++;
            }
            require(seen.equals(java.util.stream.IntStream.range(0, heights.size()).boxed().toList()), "Every row appears exactly once"); assertions++;
        }
        try {
            for (String altered : List.of("", "Book", "Book$Sheet", "Book$Entry", "Book$Leaf")) {
                var url = design.inherent.diegesisbook.BookMixinPlugin.class.getProtectionDomain().getCodeSource().getLocation();
                try (var loader = new java.net.URLClassLoader(new java.net.URL[]{url}, BookGeometryChecks.class.getClassLoader()) {
                    @Override public Class<?> loadClass(String name) throws ClassNotFoundException {
                        if (name.equals("design.inherent.diegesisbook.BookMixinPlugin")) { var found=findLoadedClass(name); return found == null ? findClass(name) : found; }
                        return super.loadClass(name);
                    }
                    @Override public java.io.InputStream getResourceAsStream(String name) {
                        if (!altered.isEmpty() && name.equals("com/pockyl/diegesis/api/client/book/" + altered + ".class")) return new java.io.ByteArrayInputStream(new byte[]{0});
                        return super.getResourceAsStream(name);
                    }
                }) {
                    var plugin=(org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin)loader.loadClass("design.inherent.diegesisbook.BookMixinPlugin").getConstructor().newInstance();
                    plugin.onLoad("design.inherent.diegesisbook.mixin");
                    require(plugin.shouldApplyMixin("com.pockyl.diegesis.api.client.book.Book", "BookMixin") == altered.isEmpty(), "Exact implementation admits; changed bytes keep fallback"); assertions++;
                }
            }
        } catch (Exception e) { throw new AssertionError("Implementation guard check", e); }
        for(int count=1;count<=12;count++)for(boolean paged:new boolean[]{false,true}){
            var back=design.inherent.diegesisbook.BatchBackButton.below(count,paged);
            float bottom=5+((count+2)/3)*18-1,limit=paged?83:92;
            require(back.y()>=bottom&&back.y()+back.height()<=limit,"Batch back hit area stays between grid and footer");assertions++;
            require(back.contains(36,back.centerY())&&!back.contains(10,back.centerY()),"Centered arrow and blank-space return have distinct hit areas");assertions++;
            require(Math.abs(back.centerY()-(bottom+limit)/2)<.001f,"Arrow is vertically centered in remaining whitespace");assertions++;
        }
        // Build target points by the actual page's forward rotation, independently of ray inversion.
        for (float x : new float[]{1,12,70,74,145,159,165,198,230.25f,236.5f})
            for (float y : new float[]{0,12,44,87,95})
                for (float tilt : new float[]{0,.1f,.35f}) for (float fold : new float[]{.4f,.8f}) {
                    int sign=x<72?1:-1;
                    var target=new org.joml.Vector3f((x<72?72-x:-(x-72))*.06f,0,2.88f-y*.06f)
                            .rotateZ(sign*tilt).add(0,fold,0);
                    var origin=new org.joml.Vector3f(1.6f,4.2f,7.3f);
                    var ray=new org.joml.Vector3f(target).sub(origin).mul(.37f);
                    var actual=design.inherent.diegesisbook.PagePlane.intersect(origin,ray,tilt,fold,sign);
                    require(actual!=null&&Math.abs(actual.x()-x)<.002f&&Math.abs(actual.y()-y)<.002f,
                            "General scene ray meets the actual rendered page/attachment point "+x+","+y);assertions++;
                }
        require(design.inherent.diegesisbook.PagePlane.intersect(new org.joml.Vector3f(),new org.joml.Vector3f(1,0,0),0,1,1)==null,
                "Parallel ray cannot activate a paper control");assertions++;
        System.out.println(assertions + " measured book geometry assertions passed.");
    }
    private static void require(boolean b, String s) { if (!b) throw new AssertionError(s); }
}
