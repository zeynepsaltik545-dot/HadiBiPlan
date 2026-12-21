package com.hadibiplan.exception;

import java.io.IOException;
import java.io.UncheckedIOException;

/** Yazılamayan dosyanın adını özgün G/Ç hatasıyla birlikte taşır. */
public final class VeriKayitException extends UncheckedIOException {
    @java.io.Serial
    private static final long serialVersionUID = 1L;
    private final String dosyaAdi;

    /** Dosya adını ve yazma hatasını üst katmana iletir. */
    public VeriKayitException(String dosyaAdi, IOException neden) {
        super("Kayıt başarısız (" + dosyaAdi + "): " + neden.getMessage(), neden);
        this.dosyaAdi = dosyaAdi;
    }

    /** Kaydedilemeyen dosyanın adını verir. */
    public String getDosyaAdi() {
        return dosyaAdi;
    }
}
