package algorithms;

import Utility.RandomUtils;
import java.util.*;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import problems.TSP;

public final class GA {
  private final int populationSize;
  private final double crossover, mutation;

  public GA(int populationSize, double crossover, double mutation) {
    if (populationSize < 2
        || !Double.isFinite(crossover)
        || !Double.isFinite(mutation)
        || crossover < 0
        || crossover > 1
        || mutation < 0
        || mutation > 1) throw new IllegalArgumentException("Invalid GA parameters");
    this.populationSize = populationSize;
    this.crossover = crossover;
    this.mutation = mutation;
  }

  public TSP.Tour execute(TSP p) {
    return execute(p, t -> {}, () -> false);
  }

  public TSP.Tour execute(TSP p, Consumer<TSP.Tour> improved, BooleanSupplier cancelled) {
    List<TSP.Tour> population = new ArrayList<>();
    TSP.Tour best = null;
    while (population.size() < populationSize
        && p.getNumberOfEvaluations() < p.getMaxEvaluations()
        && !cancelled.getAsBoolean()) {
      TSP.Tour t = p.generateTour();
      p.evaluate(t);
      population.add(t);
      if (best == null || t.getDistance() < best.getDistance()) {
        best = t.clone();
        improved.accept(best.clone());
      }
    }
    while (p.getNumberOfEvaluations() < p.getMaxEvaluations()
        && !cancelled.getAsBoolean()
        && population.size() > 1) {
      List<TSP.Tour> next = new ArrayList<>();
      next.add(best.clone());
      while (next.size() < populationSize
          && p.getNumberOfEvaluations() < p.getMaxEvaluations()
          && !cancelled.getAsBoolean()) {
        int a = select(population), b = select(population);
        if (a == b) b = (a + 1 + RandomUtils.nextInt(population.size() - 1)) % population.size();
        int[] x = population.get(a).getPath(), y = population.get(b).getPath();
        if (x.length > 2 && RandomUtils.nextDouble() < crossover) {
          int left = 1 + RandomUtils.nextInt(x.length - 1),
              right = 1 + RandomUtils.nextInt(x.length - 1);
          if (left > right) {
            int tmp = left;
            left = right;
            right = tmp;
          }
          int[] first = pmx(x, y, left, right);
          y = pmx(y, x, left, right);
          x = first;
        }
        for (int[] path : new int[][] {x, y}) {
          if (next.size() >= populationSize
              || p.getNumberOfEvaluations() >= p.getMaxEvaluations()
              || cancelled.getAsBoolean()) break;
          if (path.length > 2 && RandomUtils.nextDouble() < mutation) {
            int i = 1 + RandomUtils.nextInt(path.length - 1),
                j = 1 + RandomUtils.nextInt(path.length - 2);
            if (j >= i) j++;
            int tmp = path[i];
            path[i] = path[j];
            path[j] = tmp;
          }
          TSP.Tour t = new TSP.Tour(path);
          p.evaluate(t);
          next.add(t);
          if (t.getDistance() < best.getDistance()) {
            best = t.clone();
            improved.accept(best.clone());
          }
        }
      }
      population = next;
    }
    return best;
  }

  private int select(List<TSP.Tour> p) {
    int a = RandomUtils.nextInt(p.size()), b = RandomUtils.nextInt(p.size() - 1);
    if (b >= a) b++;
    return p.get(a).getDistance() <= p.get(b).getDistance() ? a : b;
  }

  public static int[] pmx(int[] a, int[] b, int left, int right) {
    int[] child = b.clone(), map = new int[a.length];
    Arrays.fill(map, -1);
    for (int i = left; i <= right; i++) {
      child[i] = a[i];
      map[a[i]] = b[i];
    }
    for (int i = 0; i < a.length; i++)
      if (i < left || i > right) {
        int v = b[i];
        while (map[v] != -1) v = map[v];
        child[i] = v;
      }
    return child;
  }
}
