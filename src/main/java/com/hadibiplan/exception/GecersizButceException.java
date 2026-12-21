package com.hadibiplan.exception;

/**
 * Geçersiz, negatif veya izin verilen sınırlar dışındaki bütçe/maliyet değerleri için
 * fırlatılan unchecked (RuntimeException tabanlı) özel istisna sınıfı.
 */
public class GecersizButceException extends RuntimeException {

    @java.io.Serial
    private static final long serialVersionUID = 1L;
    private final double hataliDeger;

    /** Hata mesajını ve varsa ilgili kayıt bilgisini taşır. */
    public GecersizButceException(String mesaj) {
        this(mesaj, Double.NaN);
    }

    /** Hata mesajını ve varsa ilgili kayıt bilgisini taşır. */
    public GecersizButceException(String mesaj, double hataliDeger) {
        this(mesaj, hataliDeger, null);
    }

    /** Hata mesajını ve varsa ilgili kayıt bilgisini taşır. */
    public GecersizButceException(String mesaj, double hataliDeger, Throwable neden) {
        super(mesaj, neden);
        this.hataliDeger = hataliDeger;
    }

    /** Bütçe denetiminde reddedilen sayıyı verir. */
    public double getHataliDeger() {
        return hataliDeger;
    }
}
