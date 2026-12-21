package com.hadibiplan.model;

import java.time.LocalDateTime;

/**
 * Açık alanda gerçekleştirilen etkinlikleri temsil eden alt sınıf.
 */
public class AcikHavaEtkinligi extends Etkinlik {

    private String havaDurumuKosulu;
    private boolean yagmurYedekPlaniVar;
    private String ekipmanListesi;
    private String zeminTuru;

    /** Ortak etkinlik bilgilerini hava, ekipman ve zemin koşullarıyla birleştirir. */
    public AcikHavaEtkinligi(String id, String ad, EtkinlikKategorisi kategori,
                             LocalDateTime baslangicZamani, LocalDateTime bitisZamani,
                             double kisiBasiMaliyet, String konum, byte kontenjan,
                             EtkinlikDurumu durum, boolean sablonMu, String grupId, String aciklama,
                             String havaDurumuKosulu, boolean yagmurYedekPlaniVar,
                             String ekipmanListesi, String zeminTuru) {
        super(id, ad, kategori, baslangicZamani, bitisZamani, kisiBasiMaliyet, konum, kontenjan,
                durum, sablonMu, grupId, aciklama);
        setHavaDurumuKosulu(havaDurumuKosulu);
        this.yagmurYedekPlaniVar = yagmurYedekPlaniVar;
        this.ekipmanListesi = (ekipmanListesi == null || ekipmanListesi.trim().isEmpty()) ? "Ekipman gerekmiyor" : ekipmanListesi.trim();
        this.zeminTuru = (zeminTuru == null || zeminTuru.trim().isEmpty()) ? "Karma açık alan" : zeminTuru.trim();
    }

    /** Menüde gösterilecek etkinlik türünü bildirir. */
    @Override
    public String etkinlikTuruAdi() {
        return "Açık Hava Etkinliği";
    }

    /** Bu etkinlik türüne özgü bilgileri tek satırda toplar. */
    @Override
    public String ozelDetayOzeti() {
        String yedek = yagmurYedekPlaniVar ? "Var" : "Yok";
        return String.format("Hava: %s | Yağmur Yedek Planı: %s | Zemin: %s | Ekipman: %s",
                havaDurumuKosulu, yedek, zeminTuru, ekipmanListesi)
                + (isSablonMu() ? "" : " | Süre: " + sureDakikaHesapla() + " dk");
    }

    /** Alt türe özgü alanları yeni kimlik ve tarihlerle oluşturulan plana aktarır. */
    @Override
    public Etkinlik planlanmisKopyaOlustur(String yeniId, String yeniGrupId,
                                            LocalDateTime baslangic, LocalDateTime bitis,
                                            double guncelMaliyet, String guncelKonum, byte guncelKontenjan) {
        return new AcikHavaEtkinligi(yeniId, getAd(), getKategori(), baslangic, bitis,
                guncelMaliyet, guncelKonum, guncelKontenjan, EtkinlikDurumu.PLANLANDI, false,
                yeniGrupId, getAciklama(), havaDurumuKosulu, yagmurYedekPlaniVar, ekipmanListesi, zeminTuru);
    }

    /** Açık hava planı için uygun hava koşulunu verir. */
    public String getHavaDurumuKosulu() {
        return havaDurumuKosulu;
    }

    /** Etkinliğin yapılabileceği hava koşulunu belirler. */
    public void setHavaDurumuKosulu(String havaDurumuKosulu) {
        this.havaDurumuKosulu = (havaDurumuKosulu == null || havaDurumuKosulu.trim().isEmpty())
                ? "Açık / Parçalı Bulutlu"
                : havaDurumuKosulu.trim();
    }

    /** Yağmur halinde alternatif plan olup olmadığını bildirir. */
    public boolean isYagmurYedekPlaniVar() {
        return yagmurYedekPlaniVar;
    }

    /** Yağmurlu gün için yedek plan durumunu değiştirir. */
    public void setYagmurYedekPlaniVar(boolean yagmurYedekPlaniVar) {
        this.yagmurYedekPlaniVar = yagmurYedekPlaniVar;
    }

    /** Etkinliğe getirilecek malzemeleri listeler. */
    public String getEkipmanListesi() {
        return ekipmanListesi;
    }

    /** Katılımcıların getireceği ekipmanları belirtir. */
    public void setEkipmanListesi(String ekipmanListesi) {
        this.ekipmanListesi = (ekipmanListesi == null) ? "" : ekipmanListesi.trim();
    }

    /** Etkinlik alanının zemin türünü verir. */
    public String getZeminTuru() {
        return zeminTuru;
    }

    /** Etkinlik alanının zemin bilgisini kaydeder. */
    public void setZeminTuru(String zeminTuru) {
        this.zeminTuru = (zeminTuru == null) ? "" : zeminTuru.trim();
    }

    /** Konsolda gösterilecek okunabilir kayıt özetini üretir. */
    @Override
    public String toString() {
        return super.toString() + " | " + ozelDetayOzeti();
    }
}
