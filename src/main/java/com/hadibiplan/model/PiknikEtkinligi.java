package com.hadibiplan.model;

import java.time.LocalDateTime;

/**
 * Açık hava etkinliğinin özelleşmiş alt sınıfı: Piknik.
 */
public class PiknikEtkinligi extends AcikHavaEtkinligi {

    private boolean golgelikAlanVar;
    private boolean mangalIzinliMi;
    private String piknikSepetiNotu;
    private short onerilenSureDakika; // primitive short

    /** Açık hava koşullarını pikniğe özgü alan ve sepet bilgileriyle tamamlar. */
    public PiknikEtkinligi(String id, String ad, LocalDateTime baslangicZamani, LocalDateTime bitisZamani,
                           double kisiBasiMaliyet, String konum, byte kontenjan,
                           EtkinlikDurumu durum, boolean sablonMu, String grupId, String aciklama) {
        this(id, ad, baslangicZamani, bitisZamani, kisiBasiMaliyet, konum, kontenjan,
                durum, sablonMu, grupId, aciklama,
                "Güneşli / Ilık", true, "Örtü, termos, su", "Çim alan",
                true, false, "Sandviç, meyve ve atıştırmalık", (short) 180);
    }

    /** Açık hava koşullarını pikniğe özgü alan ve sepet bilgileriyle tamamlar. */
    public PiknikEtkinligi(String id, String ad, LocalDateTime baslangicZamani, LocalDateTime bitisZamani,
                           double kisiBasiMaliyet, String konum, byte kontenjan,
                           EtkinlikDurumu durum, boolean sablonMu, String grupId, String aciklama,
                           String havaDurumuKosulu, boolean yagmurYedekPlaniVar,
                           String ekipmanListesi, String zeminTuru,
                           boolean golgelikAlanVar, boolean mangalIzinliMi,
                           String piknikSepetiNotu, short onerilenSureDakika) {
        super(id, ad, EtkinlikKategorisi.PIKNIK, baslangicZamani, bitisZamani, kisiBasiMaliyet, konum, kontenjan,
                durum, sablonMu, grupId, aciklama, havaDurumuKosulu, yagmurYedekPlaniVar, ekipmanListesi, zeminTuru);
        this.golgelikAlanVar = golgelikAlanVar;
        this.mangalIzinliMi = mangalIzinliMi;
        this.piknikSepetiNotu = (piknikSepetiNotu == null || piknikSepetiNotu.trim().isEmpty())
                ? "Hafif atıştırmalıklar"
                : piknikSepetiNotu.trim();
        setOnerilenSureDakika(onerilenSureDakika);
    }

    /** Menüde gösterilecek etkinlik türünü bildirir. */
    @Override
    public String etkinlikTuruAdi() {
        return "Piknik Etkinliği";
    }

    /** Bu etkinlik türüne özgü bilgileri tek satırda toplar. */
    @Override
    public String ozelDetayOzeti() {
        return super.ozelDetayOzeti() + String.format(" | Gölgelik: %s | Mangal: %s | Sepet: %s | Önerilen: %d dk",
                golgelikAlanVar ? "Var" : "Yok",
                mangalIzinliMi ? "İzinli" : "Yasak",
                piknikSepetiNotu,
                onerilenSureDakika);
    }

    /** Alt türe özgü alanları yeni kimlik ve tarihlerle oluşturulan plana aktarır. */
    @Override
    public Etkinlik planlanmisKopyaOlustur(String yeniId, String yeniGrupId,
                                            LocalDateTime baslangic, LocalDateTime bitis,
                                            double guncelMaliyet, String guncelKonum, byte guncelKontenjan) {
        return new PiknikEtkinligi(yeniId, getAd(), baslangic, bitis, guncelMaliyet, guncelKonum,
                guncelKontenjan, EtkinlikDurumu.PLANLANDI, false, yeniGrupId, getAciklama(),
                getHavaDurumuKosulu(), isYagmurYedekPlaniVar(), getEkipmanListesi(), getZeminTuru(),
                golgelikAlanVar, mangalIzinliMi, piknikSepetiNotu, onerilenSureDakika);
    }

    /** Piknik alanında gölge bulunup bulunmadığını belirtir. */
    public boolean isGolgelikAlanVar() {
        return golgelikAlanVar;
    }

    /** Piknik alanının gölge bilgisini günceller. */
    public void setGolgelikAlanVar(boolean golgelikAlanVar) {
        this.golgelikAlanVar = golgelikAlanVar;
    }

    /** Piknik alanındaki mangal iznini bildirir. */
    public boolean isMangalIzinliMi() {
        return mangalIzinliMi;
    }

    /** Alan kurallarına göre mangal iznini işaretler. */
    public void setMangalIzinliMi(boolean mangalIzinliMi) {
        this.mangalIzinliMi = mangalIzinliMi;
    }

    /** Pikniğe getirilecek yiyeceklerle ilgili notu verir. */
    public String getPiknikSepetiNotu() {
        return piknikSepetiNotu;
    }

    /** Piknik sepeti için isteğe bağlı notu kaydeder. */
    public void setPiknikSepetiNotu(String piknikSepetiNotu) {
        this.piknikSepetiNotu = (piknikSepetiNotu == null) ? "" : piknikSepetiNotu.trim();
    }

    /** Piknik için önerilen süreyi dakika olarak verir. */
    public short getOnerilenSureDakika() {
        return onerilenSureDakika;
    }

    /** Piknik önerisini 30–720 dakika ile sınırlar. */
    public void setOnerilenSureDakika(short onerilenSureDakika) {
        if (onerilenSureDakika < 30 || onerilenSureDakika > 720) {
            throw new IllegalArgumentException("Piknik süresi 30 ile 720 dakika arasında olmalıdır.");
        }
        this.onerilenSureDakika = onerilenSureDakika;
    }

    /** Konsolda gösterilecek okunabilir kayıt özetini üretir. */
    @Override
    public String toString() {
        return super.toString();
    }
}
