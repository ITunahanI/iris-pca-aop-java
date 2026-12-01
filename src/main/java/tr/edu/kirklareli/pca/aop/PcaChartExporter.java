package tr.edu.kirklareli.pca.aop;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartUtils;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;

import java.io.File;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class PcaChartExporter {

    public void saveScatterPng(List<IrisRecord> records, double[][] pc2D, String outputPath) {
        Map<String, XYSeries> seriesMap = new LinkedHashMap<>();
        for (int i = 0; i < records.size(); i++) {
            String sp = records.get(i).species();
            XYSeries s = seriesMap.computeIfAbsent(sp, XYSeries::new);
            s.add(pc2D[i][0], pc2D[i][1]);
        }
        XYSeriesCollection dataset = new XYSeriesCollection();
        seriesMap.values().forEach(dataset::addSeries);

        JFreeChart chart = ChartFactory.createScatterPlot(
                "Iris Veri Seti - PCA (PC1 vs PC2)",
                "PC1",
                "PC2",
                dataset,
                PlotOrientation.VERTICAL,
                true,
                true,
                false
        );

        try {
            File out = new File(outputPath);
            if (out.getParentFile() != null) {
                out.getParentFile().mkdirs();
            }
            ChartUtils.saveChartAsPNG(out, chart, 900, 600);
        } catch (IOException e) {
            throw new IllegalStateException("Grafik kaydedilemedi: " + e.getMessage(), e);
        }
    }
}