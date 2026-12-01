# Iris PCA with Aspect-Oriented Monitoring

Java 17 project demonstrating Principal Component Analysis (PCA) on the Iris dataset and AspectJ-based cross-cutting monitoring.

## What the project does

- Loads 150 flower observations and validates their four measurements and species labels.
- Standardizes each measurement using its sample mean and sample standard deviation.
- Calculates the covariance matrix, eigenvalues and eigenvectors, then projects the data onto the two principal components with the greatest variance.
- Saves a species-coloured scatter plot to `output/iris_pca_scatter.png`.
- Uses an AspectJ aspect to validate method inputs, log method start/completion/failures, and collect call counts, elapsed time, errors and heap usage.

## Requirements

- JDK 17 or newer
- Maven 3.8 or newer
- Internet access on the first Maven build to download dependencies

## Run

From this directory:

```bash
mvn clean package
mvn exec:java -Dexec.mainClass=tr.edu.kirklareli.pca.aop.Main -Djava.awt.headless=true
```

The chart is written to `output/iris_pca_scatter.png`, the append-only log to `logs/iris-pca-aop.log`, and the performance summary is printed in the terminal. `output/` and `logs/` are generated when the program runs.

## Dataset fields

The CSV contains 150 observations, with 50 observations for each species (`setosa`, `versicolor`, and `virginica`). The four measurements are sepal length, sepal width, petal length, and petal width, in centimetres. Species is the class label and is not included in PCA.

## Project layout

```text
src/main/java/tr/edu/kirklareli/pca/aop/  Java source
src/main/resources/iris.csv               Dataset
ODEV_RAPORU.md                             Five-page handwritten report guide
VIDEO_KONUSMA_METNI.md                    4–10 minute presentation script
```

## GitHub submission checklist

Create a public repository, add this project, and push the source, CSV, README and report/presentation guides. Do not commit `target/`, generated logs, or generated chart files. Put group members' full names and the video link in the report or repository description before submission.

## Dependencies

- Apache Commons Math: matrix and eigenvalue calculations
- JFreeChart: scatter-plot generation
- AspectJ: compile-time weaving and AOP advice

