package com.hadibiplan.exception;

/** Metin alanı boşsa veya uzunluğu izin verilen aralığın dışındaysa oluşur. */
public final class GecersizAlanException extends IllegalArgumentException {
    @java.io.Serial
    private static final long serialVersionUID = 1L;

    /** Kullanıcının düzeltebileceği alanı ve sınırlarını bildirir. */
    public GecersizAlanException(String alan, int min, int maks) {
        super(alan + " uzunluğu " + min + " ile " + maks + " karakter arasında olmalıdır.");
    }
}
