# Iris Veri Setinde PCA ve AOP ile İzleme

Java 17 kullanılarak geliştirilen bu proje, Iris veri setine Temel Bileşenler Analizi (PCA) uygular. AspectJ tabanlı Aspect Oriented Programming (AOP) ile metot çağrılarını izler; girdi doğrulaması, loglama, hata yakalama ve performans ölçümü yapar.

## Proje neler yapıyor?

- Iris veri setindeki 150 çiçek kaydını yükler ve ölçümleri doğrular.
- Dört sayısal özelliği ortalama ve örnek standart sapmasını kullanarak standartlaştırır.
- Kovaryans matrisini, özdeğerleri ve özvektörleri hesaplar.
- En yüksek varyansı açıklayan iki temel bileşene izdüşüm yapar.
- Türlere göre renklendirilmiş PCA dağılım grafiğini `output/iris_pca_scatter.png` konumuna kaydeder.
- AOP aspect'i ile metot girdilerini doğrular; başlangıç, tamamlanma ve hata kayıtlarını tutar.
- Metot başına çağrı sayısını, geçen süreyi, hata sayısını ve JVM bellek kullanımını raporlar.

## Gereksinimler

- JDK 17 veya üzeri
- Maven 3.8 veya üzeri
- İlk derlemede bağımlılıkları indirmek için internet bağlantısı

## Çalıştırma

Terminali bu README dosyasının bulunduğu proje klasöründe açın ve komutları sırayla çalıştırın:

```bash
mvn clean package
mvn exec:java -Dexec.mainClass=tr.edu.kirklareli.pca.aop.Main -Djava.awt.headless=true
```

Program PCA grafiğini `output/iris_pca_scatter.png` dosyasına, ayrıntılı logları `logs/iris-pca-aop.log` dosyasına yazar. Metot süreleri ve performans özeti terminalde gösterilir. `output/` ve `logs/` klasörleri program çalışırken oluşturulur.

## Veri seti

CSV dosyasında üç Iris türünün her birinden 50 olmak üzere toplam 150 gözlem vardır: `setosa`, `versicolor` ve `virginica`. Dört sayısal özellik çanak yaprak uzunluğu ve genişliği ile taç yaprak uzunluğu ve genişliğidir. Tür adı sınıf etiketidir; PCA hesabında kullanılmaz, grafikte türleri ayırt etmek için kullanılır.

## Klasör yapısı

```text
src/main/java/tr/edu/kirklareli/pca/aop/  Java kaynak kodları
src/main/resources/iris.csv               Iris veri seti
ODEV_RAPORU.md                             Elle yazılacak rapor için beş sayfalık taslak
VIDEO_KONUSMA_METNI.md                     4–10 dakikalık video için konuşma metni
```

## GitHub'a yükleme

Yeni bir GitHub deposu oluştururken görünürlüğü **Public (Herkese açık)** seçin. Proje kaynak kodlarını, CSV dosyasını, README'yi ve rapor/video metinlerini depoya ekleyin. Grup üyelerinin adlarını rapora yazın ve video bağlantısını teslimden önce ekleyin. `target/`, `logs/` ve program tarafından oluşturulan grafikleri depoya eklemeniz gerekmez.

## Kullanılan kütüphaneler

- **Apache Commons Math:** Matris işlemleri ve özdeğer hesapları
- **JFreeChart:** Dağılım grafiği oluşturma
- **AspectJ:** Derleme sırasında AOP uygulama (weaving)
