package design.inherent.cooking_the_book;

import java.util.Arrays;
import java.util.Random;

/** Compare allocation against an independent exhaustive assignment oracle, including competing predicates. */
public final class IngredientAllocationChecks {
    private static int checked;
    public static void main(String[] args) {
        check(new int[]{0,1}, new int[]{1,1}, new boolean[][]{{true,true},{true,false}});
        check(new int[]{0,0,1}, new int[]{1}, new boolean[][]{{true},{true},{true}});
        check(new int[]{0,0,0}, new int[]{1}, new boolean[][]{{true},{true},{true}});
        check(new int[]{0,1}, new int[]{1}, new boolean[][]{{true},{true}});
        check(new int[]{0}, new int[]{0}, new boolean[][]{{true}});
        var random = new Random(785093);
        for (int run = 0; run < 300; run++) {
            int n = 1 + random.nextInt(5), groups = 1 + random.nextInt(n);
            int[] group = new int[n]; for (int p = 0; p < n; p++) group[p] = p < groups ? p : random.nextInt(groups);
            int[] stock = new int[3]; for (int s = 0; s < 3; s++) stock[s] = random.nextInt(3);
            boolean[][] accepts = new boolean[n][3]; for (boolean[] row : accepts) for (int s = 0; s < 3; s++) row[s] = random.nextBoolean();
            check(group, stock, accepts);
        }
        System.out.println(checked + " independent ingredient allocation checks passed.");
    }
    private static void check(int[] group, int[] stock, boolean[][] accepts) {
        int[] assignment = new int[group.length]; Arrays.fill(assignment, -1);
        int[] best = {Integer.MAX_VALUE, -1}; oracle(0, group, stock.clone(), accepts, assignment, best);
        var actual = IngredientAllocation.allocate(group, stock, accepts);
        if (actual.missingTypes() != best[0] || actual.matchedUnits() != best[1]) throw new AssertionError("Allocation differs from exhaustive oracle: " + actual + " / " + Arrays.toString(best));
        int[] used = new int[stock.length]; int[] result = actual.stockForPosition();
        for (int p = 0; p < result.length; p++) if (result[p] >= 0) { if (!accepts[p][result[p]]) throw new AssertionError("Predicate mismatch"); used[result[p]]++; }
        for (int s = 0; s < stock.length; s++) if (used[s] > stock[s]) throw new AssertionError("Stock counted twice");
        checked++;
    }
    private static void oracle(int p, int[] group, int[] stock, boolean[][] accepts, int[] assignment, int[] best) {
        if (p == group.length) {
            boolean[] missing = new boolean[group.length]; int used = 0, shortTypes = 0;
            for (int i = 0; i < p; i++) { if (assignment[i] < 0) missing[group[i]] = true; else used++; }
            for (boolean value : missing) if (value) shortTypes++;
            if (shortTypes < best[0] || (shortTypes == best[0] && used > best[1])) { best[0] = shortTypes; best[1] = used; } return;
        }
        assignment[p] = -1; oracle(p + 1, group, stock, accepts, assignment, best);
        for (int s = 0; s < stock.length; s++) if (stock[s] > 0 && accepts[p][s]) {
            stock[s]--; assignment[p] = s; oracle(p + 1, group, stock, accepts, assignment, best); stock[s]++;
        }
        assignment[p] = -1;
    }
}
