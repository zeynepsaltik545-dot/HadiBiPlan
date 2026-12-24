package com.hadibiplan.repository;

import com.hadibiplan.model.KatilimDurumu;
import com.hadibiplan.model.KatilimKaydi;
import com.hadibiplan.util.DosyaIslemleri;
import com.hadibiplan.util.TarihIslemleri;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;

/** Katılım kayıtlarını ve etkinliklere bağlı katılım sorgularını yönetir. */
final class KatilimDeposu {
    private final List<KatilimKaydi> katilimKayitlari = new LinkedList<>();

    /** Bellekteki kayıtları temizler. */
    void temizle() {
        katilimKayitlari.clear();
    }

    /** Depodaki kayıt sayısını verir. */
    int boyut() {
        return katilimKayitlari.size();
    }

    /** Belirtilen kaydı depodan kaldırır. */
    void sil(KatilimKaydi kayit) {
        katilimKayitlari.remove(kayit);
    }

    /** Silinen kayıtlarla ilişkili katılım bilgilerini kaldırır. */
    void iliskiliKayitlariSil(Set<String> etkinlikler, Set<String> uyeler) {
        katilimKayitlari.removeIf(k -> etkinlikler.contains(k.getEtkinlikId()) || uyeler.contains(k.getUyeId()));
    }

    /** Etkinliğe katılacağını bildiren üyeleri sayar. */
    long katilanSayisi(String id) {
        return katilimKayitlari.stream().filter(k -> id.equalsIgnoreCase(k.getEtkinlikId())
                && k.getDurum() == KatilimDurumu.KATILIYOR).count();
    }

    /** Üyenin bu etkinlik için kaydı olup olmadığını kontrol eder. */
    boolean kayitVarMi(String id) {
        return katilimKayitlari.stream().anyMatch(k -> id.equalsIgnoreCase(k.getEtkinlikId()));
    }

    /** Aynı kayıt kimliğinin ikinci kez eklenmesini önler. */
    void katilimEkle(KatilimKaydi kayit) {
        if (katilimKayitlari.contains(kayit)) throw new IllegalArgumentException("Katılım zaten kayıtlı.");
        katilimKayitlari.add(kayit);
    }

    /** Katılım listesinin yapısal değişikliklere kapalı kopyasını verir. */
    List<KatilimKaydi> getKatilimKayitlari() {
        return List.copyOf(katilimKayitlari);
    }

    /** Katılım kayıtlarını satır bazında doğrular ve belleğe alır. */
    void katilimlariYukle(List<String> satirlar, List<String> yuklemeUyarilari) {
        for (int i = 0; i < satirlar.size(); i++) {
            String satir = satirlar.get(i);
            try {
                String[] p = satir.split(DosyaIslemleri.AYIRAC_REGEX, -1);
                if (p.length < 6) {
                    throw new IllegalArgumentException("Eksik sütun");
                }
                KatilimDurumu durum = KatilimDurumu.valueOf(p[3]);
                LocalDateTime zaman = LocalDateTime.parse(p[5], TarihIslemleri.DOSYA_TARIH_SAAT);
                katilimEkle(new KatilimKaydi(p[0], p[1], p[2], durum, p[4], zaman));
            } catch (RuntimeException e) {
                yuklemeUyarilari.add(VeriYonetimi.DOSYA_KATILIM + " satır " + (i + 1) + " atlandı: " + e.getMessage());
            }
        }
    }

    /** Katılım kayıtlarını göreli veri dizinine UTF-8 olarak yazar. */
    void katilimlariKaydet(String veriDizini) {
        List<String> satirlar = new ArrayList<>();
        for (KatilimKaydi k : katilimKayitlari) {
            satirlar.add(String.join(DosyaIslemleri.AYIRAC,
                    DosyaIslemleri.temizle(k.getKayitId()),
                    DosyaIslemleri.temizle(k.getEtkinlikId()),
                    DosyaIslemleri.temizle(k.getUyeId()),
                    k.getDurum().name(),
                    DosyaIslemleri.temizle(k.getNot()),
                    k.getGuncellemeZamani().format(TarihIslemleri.DOSYA_TARIH_SAAT)));
        }
        DosyaIslemleri.satirlariYaz(veriDizini, VeriYonetimi.DOSYA_KATILIM, satirlar);
    }
}
