package com.hadibiplan.service;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** Parolaları her üyeye ayrı rastgele tuzla doğrulanabilir biçimde saklar. */
final class Parola {
    private static final SecureRandom RASTGELE = new SecureRandom();

    /** Yardımcı sınıf örneklenmez. */
    private Parola() { }

    /** JDK sağlayıcısıyla 256 bit doğrulama değeri üretir. */
    private static byte[] turet(char[] parola, byte[] tuz) {
        var ayar = new PBEKeySpec(parola, tuz, 600_000, 256);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(ayar).getEncoded();
        } catch (java.security.GeneralSecurityException ex) {
            throw new IllegalStateException("Parola sağlayıcısı bulunamadı.", ex);
        } finally {
            ayar.clearPassword();
        }
    }

    /** Kayda açık parola yerine sürüm, tuz ve türetilen değeri yazar. */
    static String olustur(char[] parola) {
        if (parola == null || parola.length < 10 || java.nio.CharBuffer.wrap(parola).chars().allMatch(Character::isWhitespace)) {
            throw new IllegalArgumentException("Parola en az 10 karakter olmalıdır.");
        }
        byte[] tuz = new byte[16];
        RASTGELE.nextBytes(tuz);
        var kod = Base64.getEncoder();
        return "v1:" + kod.encodeToString(tuz) + ":" + kod.encodeToString(turet(parola, tuz));
    }

    /** Eksik ya da bozuk parola kaydını reddeder. */
    static boolean dogru(String kayit, char[] parola) {
        String[] alan = kayit.split(":", -1);
        if (parola == null || alan.length != 3 || !alan[0].equals("v1")) return false;
        try {
            var kod = Base64.getDecoder();
            return MessageDigest.isEqual(kod.decode(alan[2]), turet(parola, kod.decode(alan[1])));
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }
}