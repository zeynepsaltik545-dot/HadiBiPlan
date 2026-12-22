package com.hadibiplan.model;

import com.hadibiplan.interfaces.Kimlikli;


/**
 * Sistemdeki tüm kullanıcıların temel özelliklerini taşıyan soyut üst sınıf.
 * Kalıtım hiyerarşisi 1: Kullanici -> GrupUyesi -> (GrupYoneticisi, StandartUye).
 */
public abstract class Kullanici implements Kimlikli {

    private final String id;
    private String adSoyad;
    private String eposta;
    private String telefon;
    private boolean aktif;

    /** Alt rollerde ortak kimlik ve iletişim bilgilerini başlatır. */
    protected Kullanici(String id, String adSoyad, String eposta, String telefon) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Kullanıcı kimliği (ID) boş olamaz.");
        }
        this.id = id.trim();
        setAdSoyad(adSoyad);
        setEposta(eposta);
        setTelefon(telefon);
        this.aktif = true;
    }

    /**
     * Alt sınıfların rol bilgisini döndürmesini zorunlu kılan soyut metot.
     */
    public abstract String getRolAdi();

    /**
     * Kullanıcının sistemdeki yetkilerini açıklayan soyut metot.
     */
    public abstract String yetkiOzetiOlustur();

    /**
     * Somut metot 1: Kimlik ve iletişim özetini döndürür.
     */
    public String temelBilgiGetir() {
        String durumMetni = aktif ? "Aktif" : "Pasif";
        String iletisimNotu = iletisimBilgisiGecerliMi() ? "Doğrulanmış e-posta" : "Eksik/geçersiz e-posta";
        return String.format("%s [%s] - %s (%s | %s)", adSoyad, id, getRolAdi(), durumMetni, iletisimNotu);
    }

    /**
     * Somut metot 2: Alt sınıflarda ortak doğrulama için protected yardımcı metot.
     */
    protected boolean iletisimBilgisiGecerliMi() {
        return eposta != null && eposta.contains("@") && eposta.indexOf('.') > eposta.indexOf('@');
    }

    /** Eşitlik ve depo aramasında kullanılan değişmez kimliği verir. */
    public final String getId() {
        return id;
    }

    /** Üye listesinde gösterilen tam adı verir. */
    public String getAdSoyad() {
        return adSoyad;
    }

    /** Ad ve soyadı 2–120 karakter aralığında doğrular. */
    public void setAdSoyad(String adSoyad) {
        this.adSoyad = adSoyadDogrula(adSoyad);
    }

    private static String adSoyadDogrula(String adSoyad) {
        if (adSoyad == null || adSoyad.trim().length() < 2 || adSoyad.trim().length() > 120) {
            throw new com.hadibiplan.exception.GecersizAlanException("Ad soyad", 2, 120);
        }
        return adSoyad.trim();
    }

    /** Kullanıcının kayıtlı e-posta adresini verir. */
    public String getEposta() {
        return eposta;
    }

    /** Adresin temel biçimini denetler ve küçük harfle saklar. */
    public void setEposta(String eposta) {
        this.eposta = epostaDogrula(eposta);
    }

    private static String epostaDogrula(String eposta) {
        if (eposta != null && !eposta.trim().isEmpty() && !eposta.contains("@")) {
            throw new IllegalArgumentException("Geçerli bir e-posta adresi giriniz (ör: ad@mail.com).");
        }
        return (eposta == null || eposta.trim().isEmpty()) ? "belirtilmedi@hadibiplan.local" : eposta.trim().toLowerCase(java.util.Locale.ROOT);
    }

    /** Üyenin kayıtlı telefon bilgisini verir. */
    public String getTelefon() {
        return telefon;
    }

    /** Telefon belirtilmemişse kısa çizgi kullanır. */
    public void setTelefon(String telefon) {
        this.telefon = telefonDuzenle(telefon);
    }

    private static String telefonDuzenle(String telefon) {
        return (telefon == null || telefon.trim().isEmpty()) ? "-" : telefon.trim();
    }

    /** Boş alanları korur ve tüm doğrulamalar geçtikten sonra bilgileri değiştirir. */
    public void bilgileriGuncelle(String yeniAd, String yeniEposta, String yeniTelefon) {
        String ad = yeniAd == null || yeniAd.trim().isEmpty() ? adSoyad : adSoyadDogrula(yeniAd);
        String adres = yeniEposta == null || yeniEposta.trim().isEmpty() ? eposta : epostaDogrula(yeniEposta);
        String tel = yeniTelefon == null || yeniTelefon.trim().isEmpty() ? telefon : telefonDuzenle(yeniTelefon);

        adSoyad = ad;
        eposta = adres;
        telefon = tel;
    }

    /** Kullanıcı kaydının etkin olup olmadığını bildirir. */
    public boolean isAktif() {
        return aktif;
    }

    /** Oy ve katılım denetimlerinde kullanılan etkinlik işaretini değiştirir. */
    public void setAktif(boolean aktif) {
        this.aktif = aktif;
    }

    /** Değişebilir açıklamalar yerine kalıcı kimliği karşılaştırır. */
    @Override
    public final boolean equals(Object obj) {
        return obj instanceof Kullanici diger && id.equalsIgnoreCase(diger.id);
    }

    /** Eşit kayıtlar için aynı küme anahtarını üretir. */
    @Override
    public final int hashCode() {
        return kimlikHashKodu();
    }

    /** Konsolda gösterilecek okunabilir kayıt özetini üretir. */
    @Override
    public String toString() {
        return temelBilgiGetir() + " | E-posta: " + eposta;
    }
}
