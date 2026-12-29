import Utility.RandomUtils;
import algorithms.GA;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import problems.TSP;

public final class Experiments {
  public static void main(String[] args) throws Exception {
    Path root = Paths.get(args.length > 0 ? args[0] : "UEA"), out = root.resolve("experiments");
    Files.createDirectories(out);
    double[][] settings = {
      {100, .8, .1},
      {50, .8, .1},
      {200, .8, .1},
      {100, .6, .1},
      {100, .95, .1},
      {100, .8, .05},
      {100, .8, .2}
    };
    List<String> report =
        new ArrayList<>(
            Arrays.asList(
                "# Primerjava parametrov",
                "",
                "10 ponovitev na nastavitev in cilj. Semena 123–132. Proračun 126000 ovrednotenj."
                    + " Čas je izmerjen na računalniku.",
                "",
                "| Cilj | Populacija | PMX | Mutacija | Najboljše | Povprečje | Std. odklon |"
                    + " Povprečni čas (s) |",
                "|---|---:|---:|---:|---:|---:|---:|---:|"));
    for (String mode : new String[] {"distance", "duration"}) {
      double[][] weights;
      try (InputStream in = Files.newInputStream(root.resolve("data/" + mode + ".tsp"))) {
        weights = TSP.read(in);
      }
      double best = Double.POSITIVE_INFINITY;
      int[] bestPath = null;
      for (double[] config : settings) {
        double[] values = new double[10];
        double elapsed = 0;
        List<String> raw =
            new ArrayList<>(
                Arrays.asList("seed,population,crossover,mutation,evaluations,value,seconds"));
        for (int i = 0; i < 10; i++) {
          RandomUtils.setSeed(123 + i);
          TSP p = new TSP(weights, 1000 * weights.length);
          long start = System.nanoTime();
          TSP.Tour t = new GA((int) config[0], config[1], config[2]).execute(p);
          double seconds = (System.nanoTime() - start) / 1e9;
          elapsed += seconds;
          values[i] = t.getDistance();
          if (values[i] < best) {
            best = values[i];
            bestPath = t.getPath();
          }
          raw.add(
              String.format(
                  Locale.ROOT,
                  "%d,%d,%.2f,%.2f,%d,%.1f,%.6f",
                  123 + i,
                  (int) config[0],
                  config[1],
                  config[2],
                  p.getNumberOfEvaluations(),
                  values[i],
                  seconds));
        }
        double mean = Arrays.stream(values).average().getAsDouble(),
            sd =
                Math.sqrt(
                    Arrays.stream(values)
                        .map(v -> (v - mean) * (v - mean))
                        .average()
                        .getAsDouble());
        String tag = mode + "-" + (int) config[0] + "-" + config[1] + "-" + config[2];
        Files.write(out.resolve(tag + ".csv"), raw);
        report.add(
            String.format(
                Locale.ROOT,
                "| %s | %d | %.2f | %.2f | %.1f | %.1f | %.1f | %.3f |",
                mode,
                (int) config[0],
                config[1],
                config[2],
                Arrays.stream(values).min().getAsDouble(),
                mean,
                sd,
                elapsed / 10));
        System.out.println(tag);
      }
      Files.writeString(out.resolve(mode + "-best-tour.json"), Arrays.toString(bestPath));
    }
    Files.write(out.resolve("REPORT.md"), report);
  }
}
