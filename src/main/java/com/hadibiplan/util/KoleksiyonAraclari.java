package com.hadibiplan.util;

import com.hadibiplan.model.Etkinlik;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

/**
 * Generics, wildcard ve Comparator uygulamalarını barındıran yardımcı sınıf.
 */
public class KoleksiyonAraclari {

    /** Statik koleksiyon araçlarının örneklenmesini önler. */
    private KoleksiyonAraclari() {
    }

    /**
     * Generic metot 1: Verilen koşula göre herhangi bir liste türünü filtreler.
     */
    public static <T> List<T> filtrele(List<T> kaynak, Predicate<T> kosul) {
        List<T> sonuc = new ArrayList<>();
        if (kaynak == null || kosul == null) {
            return sonuc;
        }
        for (T eleman : kaynak) {
            if (kosul.test(eleman)) {
                sonuc.add(eleman);
            }
        }
        return sonuc;
    }

    /**
     * Generic metot 2: Comparable uygulayan öğeleri kopya listede doğal sıralar.
     */
    public static <T extends Comparable<T>> List<T> dogalSirala(List<T> kaynak) {
        List<T> kopya = new ArrayList<>();
        if (kaynak != null) {
            kopya.addAll(kaynak);
        }
        Collections.sort(kopya);
        return kopya;
    }

    /**
     * Wildcard kullanımı 1 (? extends Etkinlik): Etkinlik veya alt sınıflarının
     * ortalama kişi başı maliyetini hesaplar.
     */
    public static double ortalamaMaliyet(List<? extends Etkinlik> etkinlikler) {
        if (etkinlikler == null || etkinlikler.isEmpty()) {
            return 0.0;
        }
        return ortalama(etkinlikler.stream().map(Etkinlik::getKisiBasiMaliyet).toList());
    }

    /** Tamsayı ve ondalık listelerini ortak bir ortalamaya dönüştürür. */
    public static double ortalama(List<? extends Number> degerler) {
        return degerler.stream().mapToDouble(Number::doubleValue).average().orElse(0.0);
    }

    /**
     * Wildcard kullanımı 2 (? extends Etkinlik): Etkinlik listesini konsola özetler.
     */
    public static void etkinlikOzetiYazdir(List<? extends Etkinlik> etkinlikler) {
        if (etkinlikler == null || etkinlikler.isEmpty()) {
            System.out.println("  (Listede gösterilecek etkinlik bulunmuyor.)");
            return;
        }
        for (int i = 0; i < etkinlikler.size(); i++) {
            Etkinlik e = etkinlikler.get(i);
            System.out.printf("  %2d. %s%n", i + 1, e.toString());
        }
    }

    /**
     * Comparator 1: Kişi başı bütçeye (maliyete) göre artan sıralama.
     */
    public static class ButceComparator implements Comparator<Etkinlik> {
        /** İki etkinliğin bu sıralama ölçütündeki göreli konumunu verir. */
        @Override
        public int compare(Etkinlik e1, Etkinlik e2) {
            int sonuc = Double.compare(e1.getKisiBasiMaliyet(), e2.getKisiBasiMaliyet());
            return (sonuc != 0) ? sonuc : e1.getAd().compareToIgnoreCase(e2.getAd());
        }
    }

    /**
     * Comparator 2: Grup tercihleriyle hesaplanan öneri uyum yüzdesine göre azalan sıralama.
     */
    public static class UyumComparator implements Comparator<Etkinlik> {
        private final Map<String, Double> uyumPuanHaritasi;

        /** Karşılaştırmada kullanılacak grup uyum haritasını saklar. */
        public UyumComparator(Map<String, Double> uyumPuanHaritasi) {
            this.uyumPuanHaritasi = uyumPuanHaritasi;
        }

        /** İki etkinliğin bu sıralama ölçütündeki göreli konumunu verir. */
        @Override
        public int compare(Etkinlik e1, Etkinlik e2) {
            double u1 = uyumPuanHaritasi.getOrDefault(e1.getId(), 0.0);
            double u2 = uyumPuanHaritasi.getOrDefault(e2.getId(), 0.0);
            int sonuc = Double.compare(u2, u1); // yüksek uyum üstte
            return (sonuc != 0) ? sonuc : Double.compare(e1.getKisiBasiMaliyet(), e2.getKisiBasiMaliyet());
        }
    }
}
