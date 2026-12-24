package com.hadibiplan.repository;

import com.hadibiplan.model.Oylama;
import com.hadibiplan.model.OylamaDurumu;
import com.hadibiplan.util.DosyaIslemleri;
import com.hadibiplan.util.TarihIslemleri;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Adayları, oyları ve kaydedilmiş kazananı oylama kimliğine göre saklar. */
final class OylamaDeposu {
    private final Map<String, Oylama> oylamalar = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);

    /** Bellekteki kayıtları temizler. */
    void temizle() {
        oylamalar.clear();
    }

    /** Depodaki kayıt sayısını verir. */
    int boyut() {
        return oylamalar.size();
    }

    /** Belirtilen kaydı depodan kaldırır. */
    void sil(String id) {
        oylamalar.remove(id);
    }

    /** Gruba ait oylamaları kaldırır. */
    void grupOylamalariniSil(String grupId) {
        oylamalar.values().removeIf(o -> grupId.equalsIgnoreCase(o.getGrupId()));
    }

    /** Etkinliğin oylama adayları arasında olup olmadığını kontrol eder. */
    boolean adayMi(String etkinlikId) {
        return oylamalar.values().stream().anyMatch(o -> o.getAdayEtkinlikIdleri()
                .stream().anyMatch(etkinlikId::equalsIgnoreCase));
    }

    /** Benzersiz kimlikli oylamayı kaydeder. */
    void oylamaEkle(Oylama oylama) {
        if (oylamalar.putIfAbsent(oylama.getId(), oylama) != null) {
            throw new IllegalArgumentException("Oylama zaten kayıtlı.");
        }
    }

    /** Oylamaları kimlikleriyle eşleyen haritanın değiştirilemez kopyasını verir. */
    Map<String, Oylama> getOylamalar() {
        return Map.copyOf(oylamalar);
    }

    /** Oylama kayıtlarını satır bazında doğrular ve belleğe alır. */
    void oylamalariYukle(List<String> satirlar, List<String> yuklemeUyarilari) {
        for (int i = 0; i < satirlar.size(); i++) {
            String satir = satirlar.get(i);
            try {
                String[] p = satir.split(DosyaIslemleri.AYIRAC_REGEX, -1);
                if (p.length < 8) {
                    throw new IllegalArgumentException("Eksik sütun");
                }
                LocalDateTime bitis = LocalDateTime.parse(p[3], TarihIslemleri.DOSYA_TARIH_SAAT);
                OylamaDurumu durum = OylamaDurumu.valueOf(p[4]);
                boolean degistirme = Boolean.parseBoolean(p[5]);
                Oylama oylama = new Oylama(p[0], p[1], p[2], bitis, durum, degistirme);
                if (!p[6].isEmpty()) {
                    for (String aday : p[6].split(",")) {
                        oylama.adayEkle(aday);
                    }
                }
                if (!p[7].isEmpty()) {
                    for (String cift : p[7].split(",")) {
                        String[] kv = cift.split("=", 2);
                        if (kv.length == 2) {
                            oylama.kayitliOyYukle(kv[0], kv[1]);
                        }
                    }
                }
                if (p.length > 8 && !p[8].isEmpty()) {
                    oylama.setSecilenEtkinlikId(p[8]);
                }
                oylamaEkle(oylama);
            } catch (RuntimeException e) {
                yuklemeUyarilari.add(VeriYonetimi.DOSYA_OYLAMALAR + " satır " + (i + 1) + " atlandı: " + e.getMessage());
            }
        }
    }

    /** Oylama kayıtlarını göreli veri dizinine UTF-8 olarak yazar. */
    void oylamalariKaydet(String veriDizini) {
        List<String> satirlar = new ArrayList<>();
        for (Oylama o : oylamalar.values()) {
            List<String> oyCiftleri = new ArrayList<>();
            for (Map.Entry<String, String> entry : o.getUyeOylari().entrySet()) {
                oyCiftleri.add(DosyaIslemleri.temizle(entry.getKey()) + "=" + DosyaIslemleri.temizle(entry.getValue()));
            }
            oyCiftleri.sort(String::compareTo);
            satirlar.add(String.join(DosyaIslemleri.AYIRAC,
                    DosyaIslemleri.temizle(o.getOylamaId()),
                    DosyaIslemleri.temizle(o.getGrupId()),
                    DosyaIslemleri.temizle(o.getBaslik()),
                    o.getBitisTarihi().format(TarihIslemleri.DOSYA_TARIH_SAAT),
                    o.getDurum().name(),
                    String.valueOf(o.isOyDegistirmeIzni()),
                    String.join(",", o.getAdayEtkinlikIdleri()),
                    String.join(",", oyCiftleri),
                    DosyaIslemleri.temizle(o.getSecilenEtkinlikId() == null ? "" : o.getSecilenEtkinlikId())));
        }
        DosyaIslemleri.satirlariYaz(veriDizini, VeriYonetimi.DOSYA_OYLAMALAR, satirlar);
    }
}
