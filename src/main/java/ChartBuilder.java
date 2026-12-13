import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.ChartUtils;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.CategoryAxis;
import org.jfree.chart.labels.StandardCategoryItemLabelGenerator;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.chart.renderer.category.StandardBarPainter;
import org.jfree.data.category.DefaultCategoryDataset;

import javax.swing.JFrame;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.io.File;
import java.io.IOException;
import java.util.List;

/** Построение гистограммы «количество объектов спорта по регионам». */
public class ChartBuilder {

    private static final int WIDTH = 1400;

    public static JFreeChart createChart(List<RegionCount> data) {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        for (RegionCount rc : data) {
            dataset.addValue(rc.count(), "Объекты спорта", rc.region());
        }

        JFreeChart chart = ChartFactory.createBarChart(
                "Количество объектов спорта по регионам",
                "Регион",
                "Количество объектов",
                dataset,
                PlotOrientation.HORIZONTAL,
                false, true, false);

        chart.getTitle().setFont(new Font("SansSerif", Font.BOLD, 20));

        CategoryPlot plot = chart.getCategoryPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setRangeGridlinePaint(Color.LIGHT_GRAY);

        CategoryAxis domainAxis = plot.getDomainAxis();
        domainAxis.setTickLabelFont(new Font("SansSerif", Font.PLAIN, 12));
        domainAxis.setLabelFont(new Font("SansSerif", Font.BOLD, 14));
        plot.getRangeAxis().setLabelFont(new Font("SansSerif", Font.BOLD, 14));

        BarRenderer renderer = (BarRenderer) plot.getRenderer();
        renderer.setBarPainter(new StandardBarPainter());
        renderer.setShadowVisible(false);
        renderer.setSeriesPaint(0, new Color(52, 120, 190));
        renderer.setMaximumBarWidth(0.8);
        renderer.setDefaultItemLabelGenerator(new StandardCategoryItemLabelGenerator());
        renderer.setDefaultItemLabelsVisible(true);
        renderer.setDefaultItemLabelFont(new Font("SansSerif", Font.PLAIN, 11));
        return chart;
    }

    private static int heightFor(int regions) {
        return 140 + 22 * regions;
    }

    public static void savePng(JFreeChart chart, int regions, File file) throws IOException {
        File dir = file.getAbsoluteFile().getParentFile();
        if (dir != null) {
            dir.mkdirs();
        }
        ChartUtils.saveChartAsPNG(file, chart, WIDTH, heightFor(regions));
    }

    public static void show(JFreeChart chart, int regions) {
        if (GraphicsEnvironment.isHeadless()) {
            return;
        }
        final int height = heightFor(regions);
        SwingUtilities.invokeLater(() -> {
            ChartPanel panel = new ChartPanel(chart);
            panel.setPreferredSize(new Dimension(WIDTH, height));
            panel.setMinimumDrawWidth(WIDTH);
            panel.setMinimumDrawHeight(height);
            panel.setMaximumDrawWidth(WIDTH);
            panel.setMaximumDrawHeight(height);

            JFrame frame = new JFrame("Объекты спорта по регионам");
            frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            frame.add(new JScrollPane(panel));
            frame.setSize(1100, 800);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
