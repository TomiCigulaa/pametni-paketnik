import Utility.RandomUtils;
import algorithms.GA;
import java.awt.*;
import java.io.*;
import java.util.*;
import javax.swing.*;
import problems.TSP;

/** Optional live benchmark view. Each improvement is delivered on the Swing event thread. */
public final class LiveTour extends JPanel {
  private final double[][] points;
  private volatile int[] path;
  private volatile String caption = "Inicializacija";

  private LiveTour(double[][] points) {
    this.points = points;
    setPreferredSize(new Dimension(900, 700));
    setBackground(Color.WHITE);
  }

  @Override
  protected void paintComponent(Graphics graphics) {
    super.paintComponent(graphics);
    Graphics2D g = (Graphics2D) graphics.create();
    g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    double minX = Double.POSITIVE_INFINITY, minY = minX, maxX = -minX, maxY = -minX;
    for (double[] p : points) {
      minX = Math.min(minX, p[0]);
      minY = Math.min(minY, p[1]);
      maxX = Math.max(maxX, p[0]);
      maxY = Math.max(maxY, p[1]);
    }
    double scale =
        Math.min(
            (getWidth() - 80) / Math.max(1, maxX - minX),
            (getHeight() - 100) / Math.max(1, maxY - minY));
    int[] x = new int[points.length], y = x.clone();
    for (int i = 0; i < points.length; i++) {
      x[i] = 40 + (int) ((points[i][0] - minX) * scale);
      y[i] = getHeight() - 40 - (int) ((points[i][1] - minY) * scale);
    }
    int[] snapshot = path;
    if (snapshot != null) {
      g.setColor(new Color(21, 101, 192));
      for (int i = 0; i < snapshot.length; i++) {
        int a = snapshot[i], b = snapshot[(i + 1) % snapshot.length];
        g.drawLine(x[a], y[a], x[b], y[b]);
      }
    }
    g.setColor(Color.BLACK);
    for (int i = 0; i < x.length; i++) g.fillOval(x[i] - 3, y[i] - 3, 6, 6);
    g.drawString(caption, 20, 25);
    g.dispose();
  }

  public static void main(String[] args) throws Exception {
    String name = args.length > 0 ? args[0] : "eil101.tsp";
    TSP problem = new TSP(name, 1000 * new TSP(name, 1).size());
    double[][] points = new double[problem.size()][2];
    try (BufferedReader r =
        new BufferedReader(
            new InputStreamReader(
                Objects.requireNonNull(LiveTour.class.getResourceAsStream("/" + name))))) {
      boolean coordinates = false;
      String line;
      while ((line = r.readLine()) != null) {
        line = line.trim();
        if (line.equals("NODE_COORD_SECTION") || line.equals("DISPLAY_DATA_SECTION")) {
          coordinates = true;
          continue;
        }
        if (line.equals("EOF")) break;
        if (coordinates) {
          String[] t = line.split("\\s+");
          int i = Integer.parseInt(t[0]) - 1;
          points[i] = new double[] {Double.parseDouble(t[1]), Double.parseDouble(t[2])};
        }
      }
    }
    LiveTour panel = new LiveTour(points);
    if (args.length > 1 && args[1].equals("--render")) {
      RandomUtils.setSeed(123);
      new GA(100, .8, .1)
          .execute(
              problem,
              t -> {
                panel.path = t.getPath();
                panel.caption =
                    "Pot "
                        + t.getDistance()
                        + " · ovrednotenja "
                        + problem.getNumberOfEvaluations();
              },
              () -> false);
      panel.setSize(900, 700);
      java.awt.image.BufferedImage image =
          new java.awt.image.BufferedImage(900, 700, java.awt.image.BufferedImage.TYPE_INT_RGB);
      Graphics2D g = image.createGraphics();
      panel.paint(g);
      g.dispose();
      javax.imageio.ImageIO.write(
          image, "png", new File(args.length > 2 ? args[2] : "live-tour.png"));
      return;
    }
    JFrame frame = new JFrame("DeltaForce · Sprotni izris TSP");
    SwingUtilities.invokeAndWait(
        () -> {
          frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
          frame.add(panel);
          frame.pack();
          frame.setVisible(true);
        });
    RandomUtils.setSeedFromTime();
    long seed = RandomUtils.getSeed();
    new GA(100, .8, .1)
        .execute(
            problem,
            t -> {
              int fes = problem.getNumberOfEvaluations();
              SwingUtilities.invokeLater(
                  () -> {
                    panel.path = t.getPath();
                    panel.caption =
                        "Pot " + t.getDistance() + " · ovrednotenja " + fes + " · seme " + seed;
                    panel.repaint();
                  });
            },
            () -> !frame.isDisplayable());
  }
}
