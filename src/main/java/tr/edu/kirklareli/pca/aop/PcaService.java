package tr.edu.kirklareli.pca.aop;

import org.apache.commons.math3.linear.*;

public class PcaService {

    public record PcaResult(
            double[][] projected2D,
            double[] explainedVarianceRatio,
            double[][] components
    ) {}

    public PcaResult fitTransform(double[][] standardizedData, int nComponents) {
        if (standardizedData == null || standardizedData.length < 2) throw new IllegalArgumentException("PCA icin en az iki gozlem gerekli.");
        int columns = standardizedData[0] == null ? 0 : standardizedData[0].length;
        if (columns < 2 || nComponents < 1 || nComponents > Math.min(standardizedData.length, columns))
            throw new IllegalArgumentException("Gecersiz veri boyutu veya bilesen sayisi.");
        for (double[] row : standardizedData) {
            if (row == null || row.length != columns) throw new IllegalArgumentException("PCA matrisi duzensiz.");
            for (double value : row) if (!Double.isFinite(value)) throw new IllegalArgumentException("PCA girdisi sonlu olmali.");
        }
        RealMatrix x = MatrixUtils.createRealMatrix(standardizedData);
        int n = x.getRowDimension();
        RealMatrix cov = x.transpose().multiply(x).scalarMultiply(1.0 / Math.max(1, n - 1));

        EigenDecomposition eig = new EigenDecomposition(cov);
        double[] eigenValues = eig.getRealEigenvalues();

        Integer[] idx = new Integer[eigenValues.length];
        for (int i = 0; i < idx.length; i++) idx[i] = i;
        java.util.Arrays.sort(idx, (a, b) -> Double.compare(eigenValues[b], eigenValues[a]));

        double totalVar = 0.0;
        for (double v : eigenValues) totalVar += Math.max(0.0, v);

        int k = Math.min(nComponents, eigenValues.length);
        RealMatrix w = MatrixUtils.createRealMatrix(eigenValues.length, k);
        double[] ratio = new double[k];
        double[][] comps = new double[k][eigenValues.length];

        for (int c = 0; c < k; c++) {
            int origIdx = idx[c];
            double val = Math.max(0.0, eigenValues[origIdx]);
            ratio[c] = totalVar > 0.0 ? val / totalVar : 0.0;
            RealVector vec = eig.getEigenvector(origIdx);
            w.setColumnVector(c, vec);
            comps[c] = vec.toArray();
        }

        RealMatrix projected = x.multiply(w);
        return new PcaResult(projected.getData(), ratio, comps);
    }
}
