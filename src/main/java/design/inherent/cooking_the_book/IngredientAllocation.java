package design.inherent.cooking_the_book;

import java.util.Arrays;

/** Bounded bipartite allocation: an inventory unit can satisfy only one recipe position. */
public final class IngredientAllocation {
    public record Result(int[] stockForPosition, int missingTypes, int matchedUnits) {
        public Result { stockForPosition = stockForPosition.clone(); }
        @Override public int[] stockForPosition() { return stockForPosition.clone(); }
    }

    public static Result allocate(int[] group, int[] counts, boolean[][] accepts) {
        int n = group.length;
        if (n > 9 || accepts.length != n) throw new IllegalArgumentException("Recipe must have at most nine positions");
        int groups = 0, units = 0;
        for (int g : group) { if (g < 0 || g >= n) throw new IllegalArgumentException("Invalid ingredient group"); groups = Math.max(groups, g + 1); }
        for (int count : counts) { if (count < 0) throw new IllegalArgumentException("Negative stock"); units += Math.min(n, count); }
        for (boolean[] row : accepts) if (row.length != counts.length) throw new IllegalArgumentException("Stock shape differs");
        int[] stock = new int[units];
        for (int s = 0, u = 0; s < counts.length; s++) for (int j = 0; j < Math.min(n, counts[s]); j++) stock[u++] = s;
        int[] best = new int[n]; Arrays.fill(best, -1);
        int bestTypes = groups, bestUnits = 0;
        // Try complete groups before partial quantities. Nine native positions bound this search to 512 subsets.
        for (int size = groups; size >= 0; size--) {
            boolean found = false;
            for (int mask = 0; mask < (1 << groups); mask++) {
                if (Integer.bitCount(mask) != size) continue;
                int[] owner = new int[units]; Arrays.fill(owner, -1);
                boolean feasible = true;
                for (int p = 0; p < n; p++) if ((mask & (1 << group[p])) != 0 && !assign(p, accepts, stock, owner, new boolean[units])) { feasible = false; break; }
                if (!feasible) continue;
                found = true;
                for (int p = 0; p < n; p++) if ((mask & (1 << group[p])) == 0) assign(p, accepts, stock, owner, new boolean[units]);
                int[] matched = new int[n]; Arrays.fill(matched, -1);
                for (int u = 0; u < units; u++) if (owner[u] >= 0) matched[owner[u]] = stock[u];
                boolean[] shortGroup = new boolean[groups]; int used = 0;
                for (int p = 0; p < n; p++) { if (matched[p] < 0) shortGroup[group[p]] = true; else used++; }
                int missing = 0; for (boolean value : shortGroup) if (value) missing++;
                if (missing < bestTypes || (missing == bestTypes && used > bestUnits)) { best = matched; bestTypes = missing; bestUnits = used; }
            }
            if (found) break;
        }
        return new Result(best, bestTypes, bestUnits);
    }

    private static boolean assign(int position, boolean[][] accepts, int[] stock, int[] owner, boolean[] seen) {
        for (int u = 0; u < owner.length; u++) {
            if (seen[u] || !accepts[position][stock[u]]) continue;
            seen[u] = true;
            if (owner[u] == -1 || assign(owner[u], accepts, stock, owner, seen)) { owner[u] = position; return true; }
        }
        return false;
    }

    private IngredientAllocation() {}
}
