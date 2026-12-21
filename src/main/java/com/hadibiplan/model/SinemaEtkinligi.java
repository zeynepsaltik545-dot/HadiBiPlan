package com.hadibiplan.model;

import java.time.LocalDateTime;

/**
 * Kapalı mekan etkinliğinin özelleşmiş alt sınıfı: Sinema.
 */
public class SinemaEtkinligi extends KapaliMekanEtkinligi {

    private String filmAdi;
    private int salonNo;
    private short filmSuresiDakika;
    private String gosterimFormati; // 2D, 3D, IMAX

    /** Kapalı mekân bilgilerini film ve salon ayrıntılarıyla tamamlar. */
    public SinemaEtkinligi(String id, String ad, LocalDateTime baslangicZamani, LocalDateTime bitisZamani,
                           double kisiBasiMaliyet, String konum, byte kontenjan,
                           EtkinlikDurumu durum, boolean sablonMu, String grupId, String aciklama,
                           String filmAdi, int salonNo) {
        this(id, ad, baslangicZamani, bitisZamani, kisiBasiMaliyet, konum, kontenjan,
                durum, sablonMu, grupId, aciklama, konum, true, true, "Merkezi konum",
                filmAdi, salonNo, (short) 120, "2D");
    }

    /** Kapalı mekân bilgilerini film ve salon ayrıntılarıyla tamamlar. */
    public SinemaEtkinligi(String id, String ad, LocalDateTime baslangicZamani, LocalDateTime bitisZamani,
                           double kisiBasiMaliyet, String konum, byte kontenjan,
                           EtkinlikDurumu durum, boolean sablonMu, String grupId, String aciklama,
                           String mekanAdi, boolean rezervasyonGerekliMi, boolean klimaVarMi, String ulasimNotu,
                           String filmAdi, int salonNo, short filmSuresiDakika, String gosterimFormati) {
        super(id, ad, EtkinlikKategorisi.SINEMA, baslangicZamani, bitisZamani, kisiBasiMaliyet, konum, kontenjan,
                durum, sablonMu, grupId, aciklama, mekanAdi, rezervasyonGerekliMi, klimaVarMi, ulasimNotu);
        setFilmAdi(filmAdi);
        setSalonNo(salonNo);
        setFilmSuresiDakika(filmSuresiDakika);
        setGosterimFormati(gosterimFormati);
    }

    /** Menüde gösterilecek etkinlik türünü bildirir. */
    @Override
    public String etkinlikTuruAdi() {
        return "Sinema Etkinliği";
    }

    /** Bu etkinlik türüne özgü bilgileri tek satırda toplar. */
    @Override
    public String ozelDetayOzeti() {
        return super.ozelDetayOzeti() + String.format(" | Film: %s | Salon: %d | Süre: %d dk | Format: %s",
                filmAdi, salonNo, filmSuresiDakika, gosterimFormati);
    }

    /** Alt türe özgü alanları yeni kimlik ve tarihlerle oluşturulan plana aktarır. */
    @Override
    public Etkinlik planlanmisKopyaOlustur(String yeniId, String yeniGrupId,
                                            LocalDateTime baslangic, LocalDateTime bitis,
                                            double guncelMaliyet, String guncelKonum, byte guncelKontenjan) {
        return new SinemaEtkinligi(yeniId, getAd(), baslangic, bitis, guncelMaliyet, guncelKonum,
                guncelKontenjan, EtkinlikDurumu.PLANLANDI, false, yeniGrupId, getAciklama(),
                guncelKonum, isRezervasyonGerekliMi(), isKlimaVarMi(), getUlasimNotu(),
                filmAdi, salonNo, filmSuresiDakika, gosterimFormati);
    }

    /** Gösterilecek filmin adını verir. */
    public String getFilmAdi() {
        return filmAdi;
    }

    /** Boş film adını reddeder. */
    public void setFilmAdi(String filmAdi) {
        if (filmAdi == null || filmAdi.trim().isEmpty()) {
            throw new IllegalArgumentException("Film adı boş olamaz.");
        }
        this.filmAdi = filmAdi.trim();
    }

    /** Gösterimin yapılacağı salon numarasını verir. */
    public int getSalonNo() {
        return salonNo;
    }

    /** Salon numarasını 1–50 aralığında doğrular. */
    public void setSalonNo(int salonNo) {
        if (salonNo < 1 || salonNo > 50) {
            throw new IllegalArgumentException("Salon numarası 1 ile 50 arasında olmalıdır.");
        }
        this.salonNo = salonNo;
    }

    /** Filmin süresini dakika olarak verir. */
    public short getFilmSuresiDakika() {
        return filmSuresiDakika;
    }

    /** Film süresini 30–360 dakika aralığında doğrular. */
    public void setFilmSuresiDakika(short filmSuresiDakika) {
        if (filmSuresiDakika < 30 || filmSuresiDakika > 360) {
            throw new IllegalArgumentException("Film süresi 30 ile 360 dakika arasında olmalıdır.");
        }
        this.filmSuresiDakika = filmSuresiDakika;
    }

    /** Filmin gösterim biçimini verir. */
    public String getGosterimFormati() {
        return gosterimFormati;
    }

    /** Gösterim biçimini 2D, 3D veya IMAX olarak düzenler. */
    public void setGosterimFormati(String gosterimFormati) {
        String temiz = (gosterimFormati == null) ? "2D" : gosterimFormati.trim().toUpperCase(java.util.Locale.ROOT);
        if (!temiz.equals("2D") && !temiz.equals("3D") && !temiz.equals("IMAX")) {
            this.gosterimFormati = "2D";
        } else {
            this.gosterimFormati = temiz;
        }
    }

    /** Konsolda gösterilecek okunabilir kayıt özetini üretir. */
    @Override
    public String toString() {
        return super.toString();
    }
}
