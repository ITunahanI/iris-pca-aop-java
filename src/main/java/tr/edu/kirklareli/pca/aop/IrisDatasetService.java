package tr.edu.kirklareli.pca.aop;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class IrisDatasetService {

    public List<IrisRecord> loadCsv(String resourcePath) {
        InputStream is = getClass().getResourceAsStream(resourcePath);
        if (is == null) {
            throw new IllegalArgumentException("Kaynak bulunamadi: " + resourcePath);
        }
        List<IrisRecord> records = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            String line;
            boolean headerSkipped = false;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                if (!headerSkipped) {
                    headerSkipped = true;
                    if (line.toLowerCase(Locale.ROOT).startsWith("sepal_length,")) continue;
                }
                String[] parts = line.split(",");
                if (parts.length != 5) throw new IllegalArgumentException("CSV satirinda 5 sutun bekleniyordu.");
                double sl = Double.parseDouble(parts[0].trim());
                double sw = Double.parseDouble(parts[1].trim());
                double pl = Double.parseDouble(parts[2].trim());
                double pw = Double.parseDouble(parts[3].trim());
                String species = parts[4].trim();
                if (!Double.isFinite(sl) || !Double.isFinite(sw) || !Double.isFinite(pl) || !Double.isFinite(pw))
                    throw new IllegalArgumentException("CSV satiri sonlu olmayan olcum iceriyor.");
                if (species.isBlank()) throw new IllegalArgumentException("CSV satirinda tur etiketi bos.");
                records.add(new IrisRecord(sl, sw, pl, pw, species));
            }
        } catch (IOException | NumberFormatException e) {
            throw new IllegalStateException("Iris CSV okuma hatasi: " + e.getMessage(), e);
        }
        if (records.isEmpty()) throw new IllegalStateException("Iris CSV kayit icermiyor.");
        return records;
    }

    public void printDatasetSummary(List<IrisRecord> records) {
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (IrisRecord r : records) {
            counts.merge(r.species(), 1, Integer::sum);
        }
        System.out.println("=== IRIS VERI SETI OZETI ===");
        System.out.println("Toplam kayit sayisi: " + records.size());
        System.out.println("Ozellikler: sepal_length, sepal_width, petal_length, petal_width (4 sayisal ozellik)");
        System.out.println("Sinif dagilimi: " + counts);
    }

    public double[][] preprocessStandardize(List<IrisRecord> records) {
        if (records == null || records.isEmpty()) throw new IllegalArgumentException("Standartlastirma icin veri bos olamaz.");
        int n = records.size();
        int d = 4;
        double[][] raw = new double[n][d];
        for (int i = 0; i < n; i++) {
            raw[i] = records.get(i).features();
        }
        double[][] scaled = new double[n][d];
        for (int j = 0; j < d; j++) {
            double sum = 0.0;
            for (int i = 0; i < n; i++) sum += raw[i][j];
            double mean = sum / n;

            double sqDiffSum = 0.0;
            for (int i = 0; i < n; i++) {
                double diff = raw[i][j] - mean;
                sqDiffSum += diff * diff;
            }
            double std = Math.sqrt(sqDiffSum / Math.max(1, n - 1));
            if (std == 0.0) std = 1.0;

            for (int i = 0; i < n; i++) {
                scaled[i][j] = (raw[i][j] - mean) / std;
            }
        }
        return scaled;
    }
}
