package design.inherent.diegesisbook;

import org.joml.Vector3fc;

/** Intersect a node-local ray with either resting page, including attachments beyond its edge. */
public final class PagePlane {
    public record Point(float x, float y) {}
    public static Point intersect(Vector3fc origin, Vector3fc ray, float tilt, float fold, int sign) {
        float cosine = (float)Math.cos(tilt), tangent = (float)Math.tan(tilt) * sign;
        float divisor = ray.y() - ray.x() * tangent;
        if (Math.abs(divisor) < 1e-5f || Math.abs(cosine) < 1e-5f) return null;
        float distance = (fold + origin.x() * tangent - origin.y()) / divisor;
        float px = origin.x() + ray.x() * distance, pz = origin.z() + ray.z() * distance;
        if (!Float.isFinite(px) || !Float.isFinite(pz) || px * sign < 0) return null;
        float along = Math.abs(px) / cosine;
        return new Point(sign > 0 ? (4.32f - along) / .06f : 72 + along / .06f, (2.88f - pz) / .06f);
    }
    private PagePlane() {}
}
