package problems;

import Utility.RandomUtils;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** Directed closed tour. Position zero is fixed; every node remains distinct. */
public final class TSP {
  public static final class Tour {
    private final int[] path;
    private double distance;

    public Tour(int[] path) {
      this.path = path.clone();
      this.distance = Double.POSITIVE_INFINITY;
    }

    public int[] getPath() {
      return path.clone();
    }

    public double getDistance() {
      return distance;
    }

    public Tour clone() {
      Tour t = new Tour(path);
      t.distance = distance;
      return t;
    }
  }

  private final double[][] weights;
  private final int maxEvaluations;
  private int evaluations;

  public TSP(String resource, int budget) {
    this(readResource(resource), budget);
  }

  public TSP(double[][] matrix, int budget) {
    if (matrix.length < 2 || budget < 1)
      throw new IllegalArgumentException("Invalid dimension or budget");
    weights = new double[matrix.length][];
    for (int i = 0; i < matrix.length; i++) {
      if (matrix[i].length != matrix.length)
        throw new IllegalArgumentException("Incomplete matrix");
      weights[i] = matrix[i].clone();
      for (double v : weights[i])
        if (!Double.isFinite(v) || v < 0) throw new IllegalArgumentException("Invalid weight");
    }
    maxEvaluations = budget;
  }

  private static double[][] readResource(String name) {
    try (InputStream s = TSP.class.getClassLoader().getResourceAsStream(name)) {
      if (s == null) throw new IllegalArgumentException("Missing resource " + name);
      return read(s);
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  public static double[][] read(InputStream stream) throws IOException {
    Map<String, String> header = new HashMap<>();
    List<String> data = new ArrayList<>();
    String section = "";
    try (BufferedReader r =
        new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
      String line;
      while ((line = r.readLine()) != null) {
        line = line.trim();
        if (line.isEmpty()) continue;
        if (line.equals("EOF")) break;
        if (line.endsWith("_SECTION")) {
          section = line;
          continue;
        }
        if (section.isEmpty()) {
          String[] h = line.split(":", 2);
          if (h.length == 2) header.put(h[0].trim(), h[1].trim());
        } else if (section.equals("NODE_COORD_SECTION") || section.equals("EDGE_WEIGHT_SECTION"))
          data.add(line);
      }
    }
    if (!Arrays.asList("TSP", "ATSP").contains(header.getOrDefault("TYPE", "TSP")))
      throw new IllegalArgumentException("Unsupported problem type");
    int n = Integer.parseInt(header.getOrDefault("DIMENSION", "0"));
    if (n < 2) throw new IllegalArgumentException("Invalid dimension");
    double[][] w = new double[n][n];
    String type = header.get("EDGE_WEIGHT_TYPE");
    if ("EXPLICIT".equals(type)) {
      if (!"FULL_MATRIX".equals(header.get("EDGE_WEIGHT_FORMAT")))
        throw new IllegalArgumentException("FULL_MATRIX required");
      String[] tokens = String.join(" ", data).split("\\s+");
      if (tokens.length != n * n) throw new IllegalArgumentException("Incomplete matrix");
      for (int i = 0; i < n; i++)
        for (int j = 0; j < n; j++) w[i][j] = Double.parseDouble(tokens[i * n + j]);
    } else if ("EUC_2D".equals(type)) {
      double[][] xy = new double[n][2];
      boolean[] seen = new boolean[n];
      if (data.size() != n) throw new IllegalArgumentException("Incomplete coordinates");
      for (String line : data) {
        String[] t = line.split("\\s+");
        if (t.length != 3) throw new IllegalArgumentException("Invalid coordinate row");
        int id = Integer.parseInt(t[0]) - 1;
        if (id < 0 || id >= n || seen[id]) throw new IllegalArgumentException("Invalid node ID");
        seen[id] = true;
        xy[id][0] = Double.parseDouble(t[1]);
        xy[id][1] = Double.parseDouble(t[2]);
        if (!Double.isFinite(xy[id][0]) || !Double.isFinite(xy[id][1]))
          throw new IllegalArgumentException("Invalid coordinate");
      }
      for (int i = 0; i < n; i++)
        for (int j = 0; j < n; j++)
          w[i][j] = Math.floor(Math.hypot(xy[i][0] - xy[j][0], xy[i][1] - xy[j][1]) + 0.5);
    } else throw new IllegalArgumentException("Unsupported edge type " + type);
    return w;
  }

  public int size() {
    return weights.length;
  }

  public int getMaxEvaluations() {
    return maxEvaluations;
  }

  public int getNumberOfEvaluations() {
    return evaluations;
  }

  public Tour generateTour() {
    int[] p = new int[size()];
    for (int i = 0; i < p.length; i++) p[i] = i;
    for (int i = p.length - 1; i > 1; i--) {
      int j = 1 + RandomUtils.nextInt(i);
      int v = p[i];
      p[i] = p[j];
      p[j] = v;
    }
    return new Tour(p);
  }

  public double cost(int[] p) {
    if (p.length != size()) throw new IllegalArgumentException("Invalid tour size");
    boolean[] seen = new boolean[size()];
    double sum = 0;
    for (int i = 0; i < p.length; i++) {
      if (p[i] < 0 || p[i] >= size() || seen[p[i]])
        throw new IllegalArgumentException("Invalid permutation");
      seen[p[i]] = true;
    }
    for (int i = 0; i < p.length; i++) sum += weights[p[i]][p[(i + 1) % p.length]];
    return sum;
  }

  public void evaluate(Tour t) {
    if (evaluations >= maxEvaluations)
      throw new IllegalStateException("Evaluation budget exhausted");
    t.distance = cost(t.path);
    evaluations++;
  }
}
