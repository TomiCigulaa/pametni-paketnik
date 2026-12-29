import Utility.RandomUtils;
import algorithms.GA;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import problems.TSP;

public final class CoreChecks {
  static void check(boolean b, String m) {
    if (!b) throw new AssertionError(m);
  }

  static void reject(Runnable r) {
    try {
      r.run();
    } catch (IllegalArgumentException | IllegalStateException e) {
      return;
    }
    throw new AssertionError("Expected rejection");
  }

  public static void main(String[] args) throws Exception {
    double[][] w = {{0, 1, 9, 7}, {9, 0, 2, 6}, {3, 9, 0, 4}, {2, 8, 7, 0}};
    for (int budget : new int[] {1, 2, 9, 10, 11, 101})
      for (double cr : new double[] {0, 1})
        for (double pm : new double[] {0, 1}) {
          TSP p = new TSP(w, budget);
          double[] best = {Double.POSITIVE_INFINITY};
          RandomUtils.setSeed(123);
          TSP.Tour t =
              new GA(10, cr, pm)
                  .execute(
                      p,
                      x -> {
                        check(x.getDistance() < best[0], "Strict improvement");
                        best[0] = x.getDistance();
                      },
                      () -> false);
          check(p.getNumberOfEvaluations() == budget, "Exact budget");
          check(t.getPath()[0] == 0, "Fixed start");
          check(p.cost(t.getPath()) == t.getDistance(), "Cycle fitness");
          int[] path = t.getPath();
          path[0] = 99;
          check(t.getPath()[0] == 0, "Defensive copy");
          reject(() -> p.evaluate(t));
        }
    TSP p = new TSP(w, 100);
    new GA(10, .8, .1).execute(p, t -> {}, () -> p.getNumberOfEvaluations() >= 13);
    check(p.getNumberOfEvaluations() == 13, "Cancellation");
    String input =
        "NAME : test\n"
            + "DIMENSION:3\n"
            + "EDGE_WEIGHT_TYPE:EUC_2D\n"
            + "NODE_COORD_SECTION\n"
            + "1 0 0\n"
            + "2 0 0\n"
            + "3 1 1\n";
    double[][] parsed = TSP.read(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)));
    check(parsed[0][1] == 0 && parsed[0][2] == 1, "TSPLIB rounding and coincident nodes");
    reject(() -> new TSP(new double[][] {{0, 1}, {1, Double.NaN}}, 10));
    reject(() -> new GA(1, .8, .1));
    reject(() -> new GA(10, Double.NaN, .1));
    reject(() -> new TSP(w, 10).cost(new int[] {0, 1, 1, 3}));
    System.out.println(
        "PASS: budgets, boundaries, cancellation, rounding, coincident nodes, copies, invalid"
            + " inputs");
  }
}
