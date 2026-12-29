import Utility.RandomUtils;
import algorithms.GA;
import java.nio.file.*;
import java.util.*;
import problems.TSP;

public final class TSPTest {
  public static void main(String[] args) throws Exception {
    boolean full = args.length > 0 && args[0].equals("benchmark");
    Path output = Paths.get(args.length > 1 ? args[1] : "results");
    if (full) Files.createDirectories(output);
    for (String name : new String[] {"bays29", "eil101", "a280", "pr1002", "dca1389"}) {
      RandomUtils.setSeed(123);
      List<String> values = new ArrayList<>();
      int n = new TSP(name + ".tsp", 1).size();
      for (int run = 0; run < (full ? 30 : 1); run++) {
        TSP p = new TSP(name + ".tsp", full ? 1000 * n : 1000);
        TSP.Tour t = new GA(100, .8, .1).execute(p);
        if (p.getNumberOfEvaluations() != p.getMaxEvaluations()
            || t.getPath()[0] != 0
            || t.getDistance() != p.cost(t.getPath())) throw new AssertionError(name);
        values.add(Double.toString(t.getDistance()));
        System.out.println(name + " " + (run + 1) + " " + t.getDistance());
      }
      if (full) Files.write(output.resolve("DeltaForce_" + name + ".txt"), values);
    }
    if (!full) {
      double[][] w = {{0, 1, 9}, {9, 0, 2}, {3, 9, 0}};
      TSP p = new TSP(w, 100);
      if (p.cost(new int[] {0, 1, 2}) != 6 || p.cost(new int[] {0, 2, 1}) != 27)
        throw new AssertionError("ATSP");
      RandomUtils.setSeed(123);
      TSP.Tour a = new GA(10, .8, .1).execute(p);
      RandomUtils.setSeed(123);
      TSP.Tour b = new GA(10, .8, .1).execute(new TSP(w, 100));
      if (!Arrays.equals(a.getPath(), b.getPath())) throw new AssertionError("Seed");
      for (int k = 0; k < 10000; k++) {
        TSP source = new TSP("eil101.tsp", 1);
        int[] x = source.generateTour().getPath(), y = source.generateTour().getPath();
        int left = 1 + RandomUtils.nextInt(100), right = 1 + RandomUtils.nextInt(100);
        source.cost(GA.pmx(x, y, Math.min(left, right), Math.max(left, right)));
      }
      System.out.println("PASS: resources, budgets, directed cycle, seed, 10000 PMX permutations");
    }
  }
}
