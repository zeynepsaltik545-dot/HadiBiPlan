package com.hadibiplan.repository;

import com.hadibiplan.model.AcikHavaEtkinligi;
import com.hadibiplan.model.Etkinlik;
import com.hadibiplan.model.EtkinlikDurumu;
import com.hadibiplan.model.EtkinlikKategorisi;
import com.hadibiplan.model.KapaliMekanEtkinligi;
import com.hadibiplan.model.PiknikEtkinligi;
import com.hadibiplan.model.SinemaEtkinligi;
import com.hadibiplan.util.DosyaIslemleri;
import com.hadibiplan.util.TarihIslemleri;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Etkinlik alt türlerini dosyaya dönüştürür ve eksik varsayılan şablonları tamamlar. */
final class EtkinlikDosyasi {
    private final EtkinlikDeposu<Etkinlik> etkinlikDeposu;

    /** Etkinlik dosyası işlemleri için yardımcı sınıftır. */
    EtkinlikDosyasi(EtkinlikDeposu<Etkinlik> etkinlikDeposu) {
        this.etkinlikDeposu = etkinlikDeposu;
    }

    /**
     * 4 zorunlu varsayılan etkinlik öneri şablonunu yalnızca eksikse ekler.
     * Program her açıldığında tekrarlanan kayıt oluşturmaz.
     */
    void varsayilanSablonlariHazirla() {
        sablonYoksaEkle(new KapaliMekanEtkinligi(
                "TPL-KAFE", "Kafeye çıkmak", EtkinlikKategorisi.KAFE,
                null, null, 120.0, "Şehir merkezi / kampüs çevresi kafe", (byte) 10,
                EtkinlikDurumu.SABLON, true, null,
                "Kahve eşliğinde sohbet edip haftayı değerlendirmek için genel öneri.",
                "Tercih Edilen Kafe", false, true, "Yürüyüş veya toplu taşıma"));

        sablonYoksaEkle(new AcikHavaEtkinligi(
                "TPL-KAMPUS", "Kampüste dolaşmak", EtkinlikKategorisi.KAMPUS,
                null, null, 0.0, "Üniversite kampüsü", (byte) 15,
                EtkinlikDurumu.SABLON, true, null,
                "Ücretsiz, rahat ve spontane bir yürüyüş ve kampüs keşif önerisi.",
                "Açık / Hafif Serin", true, "Rahat yürüyüş ayakkabısı", "Yürüyüş yolu"));

        sablonYoksaEkle(new KapaliMekanEtkinligi(
                "TPL-OYUN", "Birlikte kutu oyunu oynamak", EtkinlikKategorisi.OYUN,
                null, null, 50.0, "Oyun kafesi veya ev ortamı", (byte) 8,
                EtkinlikDurumu.SABLON, true, null,
                "Ekipçe eğlenceli masa/kutu oyunları oynayarak sosyalleşme önerisi.",
                "Oyun Alanı / Masa", false, true, "Merkezi ulaşım"));

        sablonYoksaEkle(new PiknikEtkinligi(
                "TPL-PIKNIK", "Parkta piknik yapmak", null, null, 80.0,
                "Şehir parkı / yeşil alan", (byte) 20, EtkinlikDurumu.SABLON, true, null,
                "Açık havada hafif atıştırmalıklarla keyifli bir park buluşması önerisi.",
                "Güneşli / Parçalı Bulutlu", true, "Piknik örtüsü, termos, su", "Çim alan",
                true, false, "Sandviç, meyve, kuruyemiş", (short) 180));
    }

    /** Kimliği veya adı kayıtlı şablonların tekrarını önler. */
    private void sablonYoksaEkle(Etkinlik aday) {
        if (etkinlikDeposu.idIleBul(aday.getId()) != null) {
            return;
        }
        boolean ayniAdVar = false;
        for (Etkinlik mevcut : etkinlikDeposu.tumunuGetir()) {
            if (mevcut.isSablonMu() && mevcut.getAd().equalsIgnoreCase(aday.getAd())) {
                ayniAdVar = true;
                break;
            }
        }
        if (!ayniAdVar) {
            etkinlikDeposu.ekle(aday);
        }
    }

    /** Etkinlik kayıtlarını satır bazında doğrular ve belleğe alır. */
    void etkinlikleriYukle(List<String> satirlar, List<String> yuklemeUyarilari) {
        for (int i = 0; i < satirlar.size(); i++) {
            String satir = satirlar.get(i);
            try {
                String[] p = satir.split(DosyaIslemleri.AYIRAC_REGEX, -1);
                if (p.length < 13) {
                    throw new IllegalArgumentException("Eksik sütun");
                }
                String tip = p[0];
                String id = p[1];
                String ad = p[2];
                EtkinlikKategorisi kat = EtkinlikKategorisi.valueOf(p[3]);
                LocalDateTime bas = p[4].isEmpty() ? null : LocalDateTime.parse(p[4], TarihIslemleri.DOSYA_TARIH_SAAT);
                LocalDateTime bit = p[5].isEmpty() ? null : LocalDateTime.parse(p[5], TarihIslemleri.DOSYA_TARIH_SAAT);
                double maliyet = Double.parseDouble(p[6]);
                String konum = p[7];
                byte kontenjan = Byte.parseByte(p[8]);
                EtkinlikDurumu durum = EtkinlikDurumu.valueOf(p[9]);
                boolean sablonMu = Boolean.parseBoolean(p[10]);
                boolean hatirlatildi = Boolean.parseBoolean(p[11]);
                String grupId = p[12].isEmpty() ? null : p[12];
                String aciklama = (p.length > 13) ? p[13] : "";

                Etkinlik e;
                switch (tip) {
                    case "PIKNIK":
                        String havaP = (p.length > 14 && !p[14].isEmpty()) ? p[14] : "Güneşli / Ilık";
                        boolean yedekP = p.length > 15 && Boolean.parseBoolean(p[15]);
                        String ekP = (p.length > 16) ? p[16] : "Örtü";
                        String zeminP = (p.length > 17) ? p[17] : "Çim alan";
                        boolean golge = p.length > 18 && Boolean.parseBoolean(p[18]);
                        boolean mangal = p.length > 19 && Boolean.parseBoolean(p[19]);
                        String sepet = (p.length > 20) ? p[20] : "Atıştırmalık";
                        short sureP = (p.length > 21 && !p[21].isEmpty()) ? Short.parseShort(p[21]) : (short) 180;
                        e = new PiknikEtkinligi(id, ad, bas, bit, maliyet, konum, kontenjan, durum, sablonMu, grupId, aciklama,
                                havaP, yedekP, ekP, zeminP, golge, mangal, sepet, sureP);
                        break;
                    case "SINEMA":
                        String mekanS = (p.length > 14 && !p[14].isEmpty()) ? p[14] : konum;
                        boolean rezS = p.length > 15 && Boolean.parseBoolean(p[15]);
                        boolean klimaS = p.length > 16 && Boolean.parseBoolean(p[16]);
                        String ulasimS = (p.length > 17) ? p[17] : "Merkezi";
                        String film = (p.length > 18 && !p[18].isEmpty()) ? p[18] : "Film";
                        int salon = (p.length > 19 && !p[19].isEmpty()) ? Integer.parseInt(p[19]) : 1;
                        short sureS = (p.length > 20 && !p[20].isEmpty()) ? Short.parseShort(p[20]) : (short) 120;
                        String format = (p.length > 21 && !p[21].isEmpty()) ? p[21] : "2D";
                        e = new SinemaEtkinligi(id, ad, bas, bit, maliyet, konum, kontenjan, durum, sablonMu, grupId, aciklama,
                                mekanS, rezS, klimaS, ulasimS, film, salon, sureS, format);
                        break;
                    case "ACIK_HAVA":
                        String havaA = (p.length > 14 && !p[14].isEmpty()) ? p[14] : "Açık";
                        boolean yedekA = p.length > 15 && Boolean.parseBoolean(p[15]);
                        String ekA = (p.length > 16) ? p[16] : "Standart";
                        String zeminA = (p.length > 17) ? p[17] : "Karma";
                        e = new AcikHavaEtkinligi(id, ad, kat, bas, bit, maliyet, konum, kontenjan, durum, sablonMu, grupId, aciklama,
                                havaA, yedekA, ekA, zeminA);
                        break;
                    case "KAPALI_MEKAN":
                        String mekanK = (p.length > 14 && !p[14].isEmpty()) ? p[14] : konum;
                        boolean rezK = p.length > 15 && Boolean.parseBoolean(p[15]);
                        boolean klimaK = p.length > 16 && Boolean.parseBoolean(p[16]);
                        String ulasimK = (p.length > 17) ? p[17] : "Merkezi";
                        e = new KapaliMekanEtkinligi(id, ad, kat, bas, bit, maliyet, konum, kontenjan, durum, sablonMu, grupId, aciklama,
                                mekanK, rezK, klimaK, ulasimK);
                        break;
                    default:
                        throw new IllegalArgumentException("Bilinmeyen etkinlik türü: " + tip);
                }
                e.setHatirlatildi(hatirlatildi);
                if (!etkinlikDeposu.ekle(e)) throw new IllegalArgumentException("Tekrarlı etkinlik kimliği.");
            } catch (RuntimeException e) {
                yuklemeUyarilari.add(VeriYonetimi.DOSYA_ETKINLIKLER + " satır " + (i + 1) + " atlandı: " + e.getMessage());
            }
        }
    }

    /** Etkinlik kayıtlarını göreli veri dizinine UTF-8 olarak yazar. */
    void etkinlikleriKaydet(String veriDizini) {
        List<String> satirlar = new ArrayList<>();
        for (Etkinlik e : etkinlikDeposu.tumunuGetir()) {
            String tip;
            String ozel;
            if (e instanceof PiknikEtkinligi) {
                PiknikEtkinligi p = (PiknikEtkinligi) e;
                tip = "PIKNIK";
                ozel = String.join(DosyaIslemleri.AYIRAC,
                        DosyaIslemleri.temizle(p.getHavaDurumuKosulu()),
                        String.valueOf(p.isYagmurYedekPlaniVar()),
                        DosyaIslemleri.temizle(p.getEkipmanListesi()),
                        DosyaIslemleri.temizle(p.getZeminTuru()),
                        String.valueOf(p.isGolgelikAlanVar()),
                        String.valueOf(p.isMangalIzinliMi()),
                        DosyaIslemleri.temizle(p.getPiknikSepetiNotu()),
                        String.valueOf(p.getOnerilenSureDakika()));
            } else if (e instanceof SinemaEtkinligi) {
                SinemaEtkinligi s = (SinemaEtkinligi) e;
                tip = "SINEMA";
                ozel = String.join(DosyaIslemleri.AYIRAC,
                        DosyaIslemleri.temizle(s.getMekanAdi()),
                        String.valueOf(s.isRezervasyonGerekliMi()),
                        String.valueOf(s.isKlimaVarMi()),
                        DosyaIslemleri.temizle(s.getUlasimNotu()),
                        DosyaIslemleri.temizle(s.getFilmAdi()),
                        String.valueOf(s.getSalonNo()),
                        String.valueOf(s.getFilmSuresiDakika()),
                        DosyaIslemleri.temizle(s.getGosterimFormati()));
            } else if (e instanceof AcikHavaEtkinligi) {
                AcikHavaEtkinligi a = (AcikHavaEtkinligi) e;
                tip = "ACIK_HAVA";
                ozel = String.join(DosyaIslemleri.AYIRAC,
                        DosyaIslemleri.temizle(a.getHavaDurumuKosulu()),
                        String.valueOf(a.isYagmurYedekPlaniVar()),
                        DosyaIslemleri.temizle(a.getEkipmanListesi()),
                        DosyaIslemleri.temizle(a.getZeminTuru()));
            } else {
                KapaliMekanEtkinligi k = (KapaliMekanEtkinligi) e;
                tip = "KAPALI_MEKAN";
                ozel = String.join(DosyaIslemleri.AYIRAC,
                        DosyaIslemleri.temizle(k.getMekanAdi()),
                        String.valueOf(k.isRezervasyonGerekliMi()),
                        String.valueOf(k.isKlimaVarMi()),
                        DosyaIslemleri.temizle(k.getUlasimNotu()));
            }

            satirlar.add(String.join(DosyaIslemleri.AYIRAC,
                    tip,
                    DosyaIslemleri.temizle(e.getId()),
                    DosyaIslemleri.temizle(e.getAd()),
                    e.getKategori().name(),
                    e.getBaslangicZamani() == null ? "" : e.getBaslangicZamani().format(TarihIslemleri.DOSYA_TARIH_SAAT),
                    e.getBitisZamani() == null ? "" : e.getBitisZamani().format(TarihIslemleri.DOSYA_TARIH_SAAT),
                    String.valueOf(e.getKisiBasiMaliyet()),
                    DosyaIslemleri.temizle(e.getKonum()),
                    String.valueOf(e.getKontenjan()),
                    e.getDurum().name(),
                    String.valueOf(e.isSablonMu()),
                    String.valueOf(e.isHatirlatildi()),
                    DosyaIslemleri.temizle(e.getGrupId() == null ? "" : e.getGrupId()),
                    DosyaIslemleri.temizle(e.getAciklama()),
                    ozel));
        }
        DosyaIslemleri.satirlariYaz(veriDizini, VeriYonetimi.DOSYA_ETKINLIKLER, satirlar);
    }
}
