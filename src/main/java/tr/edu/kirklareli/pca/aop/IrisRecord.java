package tr.edu.kirklareli.pca.aop;

public record IrisRecord(
        double sepalLength,
        double sepalWidth,
        double petalLength,
        double petalWidth,
        String species
) {
    public double[] features() {
        return new double[]{sepalLength, sepalWidth, petalLength, petalWidth};
    }
}