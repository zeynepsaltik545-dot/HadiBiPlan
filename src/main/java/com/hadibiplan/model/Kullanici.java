package com.hadibiplan.model;

import com.hadibiplan.interfaces.Kimlikli;
import java.util.regex.Pattern;


/**
 * Sistemdeki tüm kullanıcıların temel özelliklerini taşıyan soyut üst sınıf.
 * Kalıtım hiyerarşisi 1: Kullanici -> GrupUyesi -> (GrupYoneticisi, StandartUye).
 */
public abstract class Kullanici implements Kimlikli {
    private static final Pattern EPOSTA = Pattern.compile(
            "[A-Za-z0-9_%+~-]+(?:\\.[A-Za-z0-9_%+~-]+)*@"
            + "(?:[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?\\.)+[A-Za-z]{2,63}");
    private static final Pattern TELEFON = Pattern.compile(
            "(?:(?:\\+90|0090|90|0)[ -]?)?(?:\\([2-5][0-9]{2}\\)|[2-5][0-9]{2})"
            + "[ -]?[0-9]{3}[ -]?[0-9]{2}[ -]?[0-9]{2}");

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
        String iletisimNotu = iletisimBilgisiGecerliMi() ? "E-posta kayıtlı" : "E-posta belirtilmedi";
        return String.format("%s [%s] - %s (%s | %s)", adSoyad, id, getRolAdi(), durumMetni, iletisimNotu);
    }

    /**
     * Somut metot 2: Alt sınıflarda ortak doğrulama için protected yardımcı metot.
     */
    protected boolean iletisimBilgisiGecerliMi() {
        return !eposta.endsWith("@hadibiplan.local");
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

    /** Ad ve soyad için giriş kurallarını denetler. */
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

    /** Girilen e-posta adresinin biçimini kontrol eder. */
    public static String epostaDogrula(String eposta) {
        if (eposta == null || eposta.isBlank()) return "belirtilmedi@hadibiplan.local";
        String adres = eposta.strip();
        if (adres.length() > 254 || adres.indexOf('@') > 64 || !EPOSTA.matcher(adres).matches()) {
            throw new IllegalArgumentException("Geçerli bir e-posta adresi giriniz (ör: ad@mail.com).");
        }
        return adres.toLowerCase(java.util.Locale.ROOT);
    }

    /** Üyenin kayıtlı telefon bilgisini verir. */
    public String getTelefon() {
        return telefon;
    }

    /** Telefon belirtilmemişse kısa çizgi kullanır. */
    public void setTelefon(String telefon) {
        this.telefon = telefonDuzenle(telefon);
    }

    /** Telefon numarasını kontrol ederek ortak biçime getirir. */
    private static String telefonDuzenle(String telefon) {
        if (telefon == null || telefon.isBlank() || telefon.equals("-")) return "-";
        return telefonDogrula(telefon);
    }

    /** Türkiye cep ve sabit hat numaralarını başında sıfırla saklar. */
    public static String telefonDogrula(String telefon) {
        String numara = telefon.strip();
        if (!TELEFON.matcher(numara).matches()) {
            throw new IllegalArgumentException("Geçerli bir telefon numarası giriniz (ör: 0532 123 45 67 veya +90 212 123 45 67).");
        }
        String rakamlar = numara.replaceAll("[^0-9]", "");
        return "0" + rakamlar.substring(rakamlar.length() - 10);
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
