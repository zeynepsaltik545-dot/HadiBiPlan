package com.hadibiplan.repository;

import com.hadibiplan.model.ArkadasGrubu;
import com.hadibiplan.model.GrupUyesi;
import com.hadibiplan.util.DosyaIslemleri;
import com.hadibiplan.util.TarihIslemleri;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Grup kayıtlarını ve her grupla birlikte oluşturulan haftalık ilerlemeyi saklar. */
final class GrupDeposu {
    private final Map<String, ArkadasGrubu> gruplar = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
    private final Map<String, boolean[]> haftalikIlerleme = new HashMap<>();

    /** Bellekteki kayıtları temizler. */
    void temizle() {
        gruplar.clear();
        haftalikIlerleme.clear();
    }

    /** Depodaki kayıt sayısını verir. */
    int boyut() {
        return gruplar.size();
    }

    /** Kimliğe göre grubu arar. */
    ArkadasGrubu bul(String id) {
        return gruplar.get(id);
    }

    /** Belirtilen kaydı depodan kaldırır. */
    ArkadasGrubu sil(String id) {
        var grup = gruplar.remove(id);
        if (grup != null) haftalikIlerleme.remove(grup.getId());
        return grup;
    }

    /** Yeni grubun kaydını ve boş ilerleme dizisini birlikte oluşturur. */
    void grupEkle(ArkadasGrubu grup) {
        if (gruplar.putIfAbsent(grup.getId(), grup) != null) {
            throw new IllegalArgumentException("Grup zaten kayıtlı.");
        }
        haftalikIlerleme.put(grup.getId(), new boolean[52]);
    }

    /** Grupları kimliğe göre sıralı ve değiştirilemez bir haritada sunar. */
    Map<String, ArkadasGrubu> getGruplar() {
        return java.util.Collections.unmodifiableMap(new TreeMap<>(gruplar));
    }

    /** Her grup için güncel üyelik kümesinden liste kopyası üretir. */
    Map<String, List<GrupUyesi>> getGrupUyeleriMap() {
        Map<String, List<GrupUyesi>> sonuc = new TreeMap<>();
        gruplar.forEach((id, grup) -> sonuc.put(id, List.copyOf(grup.getUyeler())));
        return java.util.Collections.unmodifiableMap(sonuc);
    }

    /** Doğrulanan grubun iç ilerleme dizisine erişir. */
    private boolean[] ilerleme(String id) {
        var grup = gruplar.get(id);
        if (grup == null) throw new IllegalArgumentException("Grup bulunamadı.");
        return haftalikIlerleme.get(grup.getId());
    }

    /** Hafta durumlarını bağımsız bir dizi olarak verir. */
    boolean[] grupIlerlemesi(String id) {
        return ilerleme(id).clone();
    }

    /** Birden başlayan hafta numarasını dizi indisine dönüştürür. */
    boolean haftaGuncelle(String id, int haftaNo, boolean tamamlandi) {
        boolean[] haftalar = ilerleme(id);
        if (haftaNo < 1 || haftaNo > haftalar.length) throw new IllegalArgumentException("Geçersiz hafta.");
        boolean onceki = haftalar[haftaNo - 1];
        haftalar[haftaNo - 1] = tamamlandi;
        return onceki;
    }

    /** Grup haritasını ve her gruba ait hafta dizisini ayrı ayrı kopyalar. */
    Map<String, boolean[]> getHaftalikIlerleme() {
        Map<String, boolean[]> kopya = new HashMap<>();
        haftalikIlerleme.forEach((id, haftalar) -> kopya.put(id, haftalar.clone()));
        return Map.copyOf(kopya);
    }

    /** Grup kayıtlarını satır bazında doğrular ve belleğe alır. */
    void gruplariYukle(List<String> satirlar, List<String> yuklemeUyarilari) {
        for (int i = 0; i < satirlar.size(); i++) {
            String satir = satirlar.get(i);
            try {
                String[] parca = satir.split(DosyaIslemleri.AYIRAC_REGEX, -1);
                if (parca.length < 5) {
                    throw new IllegalArgumentException("Eksik sütun");
                }
                LocalDate tarih = LocalDate.parse(parca[4], TarihIslemleri.DOSYA_TARIH);
                ArkadasGrubu grup = new ArkadasGrubu(parca[0], parca[1], parca[2], parca[3], tarih);
                grupEkle(grup);
            } catch (RuntimeException e) {
                yuklemeUyarilari.add(VeriYonetimi.DOSYA_GRUPLAR + " satır " + (i + 1) + " atlandı: " + e.getMessage());
            }
        }
    }

    /** Grup kayıtlarını göreli veri dizinine UTF-8 olarak yazar. */
    void gruplariKaydet(String veriDizini) {
        List<String> satirlar = new ArrayList<>();
        for (ArkadasGrubu g : gruplar.values()) {
            satirlar.add(String.join(DosyaIslemleri.AYIRAC,
                    DosyaIslemleri.temizle(g.getGrupId()),
                    DosyaIslemleri.temizle(g.getGrupAdi()),
                    DosyaIslemleri.temizle(g.getAciklama()),
                    DosyaIslemleri.temizle(g.getYoneticiId() == null ? "" : g.getYoneticiId()),
                    g.getOlusturmaTarihi().format(TarihIslemleri.DOSYA_TARIH)));
        }
        DosyaIslemleri.satirlariYaz(veriDizini, VeriYonetimi.DOSYA_GRUPLAR, satirlar);
    }

    /** Haftalık ilerleme kayıtlarını satır bazında doğrular ve belleğe alır. */
    void meydanOkumalariYukle(List<String> satirlar, List<String> yuklemeUyarilari) {
        for (int i = 0; i < satirlar.size(); i++) {
            String satir = satirlar.get(i);
            try {
                String[] p = satir.split(DosyaIslemleri.AYIRAC_REGEX, -1);
                if (p.length < 2) {
                    throw new IllegalArgumentException("Eksik sütun");
                }
                String grupId = p[0];
                boolean[] haftalar = new boolean[52];
                String[] bitler = p[1].split(",");
                for (int h = 0; h < Math.min(52, bitler.length); h++) {
                    if (!bitler[h].trim().matches("(?i)0|1|true|false")) throw new IllegalArgumentException("Geçersiz hafta değeri.");
                    haftalar[h] = "1".equals(bitler[h].trim()) || Boolean.parseBoolean(bitler[h].trim());
                }
                var grup = gruplar.get(grupId);
                if (grup == null || bitler.length != 52) throw new IllegalArgumentException("Grup veya hafta sayısı geçersiz.");
                haftalikIlerleme.put(grup.getId(), haftalar);
            } catch (RuntimeException e) {
                yuklemeUyarilari.add(VeriYonetimi.DOSYA_MEYDAN_OKUMA + " satır " + (i + 1) + " atlandı: " + e.getMessage());
            }
        }
    }

    /** Haftalık ilerleme kayıtlarını göreli veri dizinine UTF-8 olarak yazar. */
    void meydanOkumalariKaydet(String veriDizini) {
        List<String> satirlar = new ArrayList<>();
        for (Map.Entry<String, boolean[]> entry : haftalikIlerleme.entrySet()) {
            boolean[] durumlar = entry.getValue();
            StringBuilder sb = new StringBuilder();
            for (int h = 0; h < durumlar.length; h++) {
                sb.append(durumlar[h] ? "1" : "0");
                if (h < durumlar.length - 1) {
                    sb.append(",");
                }
            }
            satirlar.add(DosyaIslemleri.temizle(entry.getKey()) + DosyaIslemleri.AYIRAC + sb);
        }
        DosyaIslemleri.satirlariYaz(veriDizini, VeriYonetimi.DOSYA_MEYDAN_OKUMA, satirlar);
    }
}
