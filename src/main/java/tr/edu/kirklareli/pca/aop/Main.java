package tr.edu.kirklareli.pca.aop;

import java.util.List;

public class Main {
    public static void main(String[] args) {
        IrisDatasetService datasetService = new IrisDatasetService();
        PcaService pcaService = new PcaService();
        PcaChartExporter chartExporter = new PcaChartExporter();

        List<IrisRecord> records = datasetService.loadCsv("/iris.csv");
        datasetService.printDatasetSummary(records);

        double[][] scaled = datasetService.preprocessStandardize(records);
        PcaService.PcaResult pcaResult = pcaService.fitTransform(scaled, 2);

        System.out.println("\n=== PCA SONUCLARI ===");
        System.out.printf("PC1 Aciklanan Varyans Orani: %.2f%%%n", pcaResult.explainedVarianceRatio()[0] * 100.0);
        System.out.printf("PC2 Aciklanan Varyans Orani: %.2f%%%n", pcaResult.explainedVarianceRatio()[1] * 100.0);
        System.out.printf("Toplam Aciklanan Varyans (PC1+PC2): %.2f%%%n",
                (pcaResult.explainedVarianceRatio()[0] + pcaResult.explainedVarianceRatio()[1]) * 100.0);

        String chartPath = "output/iris_pca_scatter.png";
        chartExporter.saveScatterPng(records, pcaResult.projected2D(), chartPath);
        System.out.println("Gorsel olusturuldu: " + chartPath);

        PcaMonitoringAspect.printPerformanceReport();
    }
}