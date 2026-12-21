package com.hadibiplan.model;

import java.time.LocalDateTime;

/**
 * Kapalı alanda gerçekleştirilen etkinlikleri temsil eden alt sınıf.
 */
public class KapaliMekanEtkinligi extends Etkinlik {

    private String mekanAdi;
    private boolean rezervasyonGerekliMi;
    private boolean klimaVarMi;
    private String ulasimNotu;

    /** Etkinlik bilgilerine rezervasyon, iklimlendirme ve ulaşım bilgilerini ekler. */
    public KapaliMekanEtkinligi(String id, String ad, EtkinlikKategorisi kategori,
                                LocalDateTime baslangicZamani, LocalDateTime bitisZamani,
                                double kisiBasiMaliyet, String konum, byte kontenjan,
                                EtkinlikDurumu durum, boolean sablonMu, String grupId, String aciklama,
                                String mekanAdi, boolean rezervasyonGerekliMi,
                                boolean klimaVarMi, String ulasimNotu) {
        super(id, ad, kategori, baslangicZamani, bitisZamani, kisiBasiMaliyet, konum, kontenjan,
                durum, sablonMu, grupId, aciklama);
        setMekanAdi(mekanAdi);
        this.rezervasyonGerekliMi = rezervasyonGerekliMi;
        this.klimaVarMi = klimaVarMi;
        this.ulasimNotu = (ulasimNotu == null || ulasimNotu.trim().isEmpty()) ? "Toplu taşıma uygun" : ulasimNotu.trim();
    }

    /** Menüde gösterilecek etkinlik türünü bildirir. */
    @Override
    public String etkinlikTuruAdi() {
        return "Kapalı Mekan Etkinliği";
    }

    /** Bu etkinlik türüne özgü bilgileri tek satırda toplar. */
    @Override
    public String ozelDetayOzeti() {
        return String.format("Mekan: %s | Rezervasyon: %s | İklimlendirme: %s | Ulaşım: %s",
                mekanAdi,
                rezervasyonGerekliMi ? "Gerekli" : "Gerekmiyor",
                klimaVarMi ? "Var" : "Standart",
                ulasimNotu);
    }

    /** Alt türe özgü alanları yeni kimlik ve tarihlerle oluşturulan plana aktarır. */
    @Override
    public Etkinlik planlanmisKopyaOlustur(String yeniId, String yeniGrupId,
                                            LocalDateTime baslangic, LocalDateTime bitis,
                                            double guncelMaliyet, String guncelKonum, byte guncelKontenjan) {
        return new KapaliMekanEtkinligi(yeniId, getAd(), getKategori(), baslangic, bitis,
                guncelMaliyet, guncelKonum, guncelKontenjan, EtkinlikDurumu.PLANLANDI, false,
                yeniGrupId, getAciklama(), mekanAdi, rezervasyonGerekliMi, klimaVarMi, ulasimNotu);
    }

    /** Kapalı etkinliğe ev sahipliği yapan yerin adını verir. */
    public String getMekanAdi() {
        return mekanAdi;
    }

    /** Kapalı etkinlik için mekân adını kaydeder. */
    public void setMekanAdi(String mekanAdi) {
        this.mekanAdi = (mekanAdi == null || mekanAdi.trim().isEmpty()) ? getKonum() : mekanAdi.trim();
    }

    /** Mekâna önceden rezervasyon gerekip gerekmediğini bildirir. */
    public boolean isRezervasyonGerekliMi() {
        return rezervasyonGerekliMi;
    }

    /** Önceden rezervasyon gereksinimini işaretler. */
    public void setRezervasyonGerekliMi(boolean rezervasyonGerekliMi) {
        this.rezervasyonGerekliMi = rezervasyonGerekliMi;
    }

    /** Mekânda iklimlendirme olup olmadığını bildirir. */
    public boolean isKlimaVarMi() {
        return klimaVarMi;
    }

    /** Mekânın iklimlendirme bilgisini günceller. */
    public void setKlimaVarMi(boolean klimaVarMi) {
        this.klimaVarMi = klimaVarMi;
    }

    /** Katılımcılara gösterilecek ulaşım bilgisini verir. */
    public String getUlasimNotu() {
        return ulasimNotu;
    }

    /** Mekâna nasıl ulaşılacağını belirten notu kaydeder. */
    public void setUlasimNotu(String ulasimNotu) {
        this.ulasimNotu = (ulasimNotu == null) ? "" : ulasimNotu.trim();
    }

    /** Konsolda gösterilecek okunabilir kayıt özetini üretir. */
    @Override
    public String toString() {
        return super.toString() + " | " + ozelDetayOzeti();
    }
}
