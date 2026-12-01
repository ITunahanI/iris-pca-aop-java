package tr.edu.kirklareli.pca.aop;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.JoinPoint;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.LongAdder;
import java.util.logging.FileHandler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

/** Cross-cutting monitoring: validation, step logs, errors, and timing metrics. */
@Aspect
public class PcaMonitoringAspect {
    private static final Logger LOG = createLogger();
    private static final ConcurrentHashMap<String, LongAdder> CALL_COUNTS = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, LongAdder> TOTAL_NANOS = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, LongAdder> ERROR_COUNTS = new ConcurrentHashMap<>();

    private static Logger createLogger() {
        Logger logger = Logger.getLogger("iris-pca-aop");
        logger.setUseParentHandlers(true);
        try {
            Files.createDirectories(Path.of("logs"));
            FileHandler handler = new FileHandler("logs/iris-pca-aop.log", true);
            handler.setFormatter(new SimpleFormatter());
            logger.addHandler(handler);
        } catch (IOException e) {
            logger.log(Level.WARNING, "Log dosyasi acilamadi; konsol logu devam edecek.", e);
        }
        return logger;
    }

    @Before("execution(* tr.edu.kirklareli.pca.aop..*(..)) && args(records,..)")
    public void validateRecords(JoinPoint jp, List<?> records) {
        if (records == null || records.isEmpty()) {
            throw new IllegalArgumentException(jp.getSignature().toShortString() + ": kayit listesi bos olamaz.");
        }
        for (int i = 0; i < records.size(); i++) {
            Object item = records.get(i);
            if (!(item instanceof IrisRecord record)) {
                throw new IllegalArgumentException("Kayit " + i + " IrisRecord degil.");
            }
            double[] values = record.features();
            for (double value : values) {
                if (!Double.isFinite(value)) throw new IllegalArgumentException("Kayit " + i + " sonlu olmayan olcum iceriyor.");
            }
            if (record.species() == null || record.species().isBlank()) {
                throw new IllegalArgumentException("Kayit " + i + " tur etiketi bos.");
            }
        }
    }

    @Before("execution(* tr.edu.kirklareli.pca.aop.PcaService.fitTransform(double[][], int)) && args(data, nComponents)")
    public void validateMatrix(JoinPoint jp, double[][] data, int nComponents) {
        if (data == null || data.length < 2 || data[0] == null || data[0].length < 2) {
            throw new IllegalArgumentException(jp.getSignature().toShortString() + ": PCA icin en az 2x2 matris gerekli.");
        }
        int columns = data[0].length;
        if (nComponents < 1 || nComponents > Math.min(data.length, columns)) {
            throw new IllegalArgumentException("Gecersiz bilesen sayisi: " + nComponents);
        }
        for (int i = 0; i < data.length; i++) {
            if (data[i] == null || data[i].length != columns) throw new IllegalArgumentException("Matris duzensiz: satir " + i);
            for (double value : data[i]) if (!Double.isFinite(value)) throw new IllegalArgumentException("Matris sonlu olmayan deger iceriyor.");
        }
    }

    @Around("execution(* tr.edu.kirklareli.pca.aop.Main.main(..)) || execution(* tr.edu.kirklareli.pca.aop.IrisDatasetService.*(..)) || execution(* tr.edu.kirklareli.pca.aop.PcaService.fitTransform(..)) || execution(* tr.edu.kirklareli.pca.aop.PcaChartExporter.saveScatterPng(..))")
    public Object monitor(ProceedingJoinPoint pjp) throws Throwable {
        String method = pjp.getSignature().toShortString();
        long start = System.nanoTime();
        LOG.info(() -> "BASLADI " + LocalDateTime.now() + " | " + method);
        try {
            Object result = pjp.proceed();
            long elapsed = System.nanoTime() - start;
            CALL_COUNTS.computeIfAbsent(method, key -> new LongAdder()).increment();
            TOTAL_NANOS.computeIfAbsent(method, key -> new LongAdder()).add(elapsed);
            long usedMb = (Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory()) / (1024 * 1024);
            LOG.info(String.format("TAMAMLANDI %s | %.3f ms | heap=%d MB", method, elapsed / 1_000_000.0, usedMb));
            return result;
        } catch (Throwable error) {
            long elapsed = System.nanoTime() - start;
            ERROR_COUNTS.computeIfAbsent(method, key -> new LongAdder()).increment();
            LOG.log(Level.SEVERE, String.format("HATA %s | %.3f ms | %s", method,
                    elapsed / 1_000_000.0, error.getMessage()), error);
            throw error;
        }
    }

    public static void printPerformanceReport() {
        System.out.println("\n=== AOP PERFORMANS RAPORU ===");
        System.out.printf("JVM heap: toplam %d MB, bos %d MB%n",
                Runtime.getRuntime().totalMemory() / (1024 * 1024), Runtime.getRuntime().freeMemory() / (1024 * 1024));
        CALL_COUNTS.forEach((method, count) -> {
            long calls = count.sum();
            double totalMs = TOTAL_NANOS.get(method).sum() / 1_000_000.0;
            long errors = ERROR_COUNTS.getOrDefault(method, new LongAdder()).sum();
            System.out.printf("%-40s cagri=%d hata=%d toplam=%.3f ms ortalama=%.3f ms%n",
                    method, calls, errors, totalMs, calls == 0 ? 0 : totalMs / calls);
        });
        System.out.println("Ayrintili log: logs/iris-pca-aop.log");
    }
}
