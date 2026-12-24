package com.hadibiplan.util;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;

/**
 * Tarih ve saat işlemleri için final yardımcı sınıf.
 * LocalDate, LocalDateTime, LocalTime ve DateTimeFormatter kullanır.
 */
public final class TarihIslemleri {

    public static final DateTimeFormatter TARIH_FORMATI = DateTimeFormatter.ofPattern("dd.MM.uuuu").withResolverStyle(java.time.format.ResolverStyle.STRICT);
    public static final DateTimeFormatter TARIH_SAAT_FORMATI = DateTimeFormatter.ofPattern("dd.MM.uuuu HH:mm").withResolverStyle(java.time.format.ResolverStyle.STRICT);
    public static final DateTimeFormatter SAAT_FORMATI = DateTimeFormatter.ofPattern("HH:mm").withResolverStyle(java.time.format.ResolverStyle.STRICT);
    public static final DateTimeFormatter DOSYA_TARIH_SAAT = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
    public static final DateTimeFormatter DOSYA_TARIH = DateTimeFormatter.ISO_LOCAL_DATE;

    /** Statik tarih araçlarının örneklenmesini önler. */
    private TarihIslemleri() {
        // Yardımcı sınıf örneklenemez
    }

    /** Tarihi gün, ay ve yıl sırasıyla gösterir. */
    public static String tarihFormatla(LocalDate tarih) {
        return (tarih == null) ? "Belirtilmedi" : tarih.format(TARIH_FORMATI);
    }

    /** Planın tarihini ve saatini konsol biçimine dönüştürür. */
    public static String tarihSaatFormatla(LocalDateTime zaman) {
        return (zaman == null) ? "Belirtilmedi" : zaman.format(TARIH_SAAT_FORMATI);
    }

    /** Saati saat ve dakika olarak gösterir. */
    public static String saatFormatla(LocalTime saat) {
        return (saat == null) ? "-" : saat.format(SAAT_FORMATI);
    }

    /** Takvim tarihini geçerlilik kontrolüyle ayrıştırır. */
    public static LocalDate tarihCoz(String metin) throws DateTimeParseException {
        if (metin == null || metin.trim().isEmpty()) {
            throw new DateTimeParseException("Tarih boş olamaz.", "", 0);
        }
        String temiz = metin.trim().replace('/', '.').replace('-', '.');
        return LocalDate.parse(temiz, TARIH_FORMATI);
    }

    /** Konsoldaki tarih ve saat metnini yerel zamana çevirir. */
    public static LocalDateTime tarihSaatCoz(String metin) throws DateTimeParseException {
        if (metin == null || metin.trim().isEmpty()) {
            throw new DateTimeParseException("Tarih-saat boş olamaz.", "", 0);
        }
        String temiz = metin.trim().replace('/', '.');
        return LocalDateTime.parse(temiz, TARIH_SAAT_FORMATI);
    }

    /** Saat ve dakikayı doğrulayarak yerel saate çevirir. */
    public static LocalTime saatCoz(String metin) throws DateTimeParseException {
        if (metin == null || metin.trim().isEmpty()) {
            throw new DateTimeParseException("Saat boş olamaz.", "", 0);
        }
        return LocalTime.parse(metin.trim(), SAAT_FORMATI);
    }

    /**
     * Gün ekleme ve çıkarma örneği.
     */
    public static LocalDate gunEkle(LocalDate tarih, long gunSayisi) {
        return tarih.plusDays(gunSayisi);
    }

    /**
     * İki tarih-saat arasında karşılaştırma yapar (zaman1 gelecekte mi?).
     */
    public static boolean gecmisMi(LocalDateTime zaman, LocalDateTime referans) {
        return zaman != null && referans != null && zaman.isBefore(referans);
    }

    /** Haftanın gününü Türkçe adıyla gösterir. */
    public static String gunTurkceAdi(DayOfWeek gun) {
        return gun == null ? "-" : gun.getDisplayName(java.time.format.TextStyle.FULL, Locale.forLanguageTag("tr"));
    }

    /** Tam gün adını veya kısaltmasını okur. Tanınmayan değerlerde null döner. */
    public static DayOfWeek gunCoz(String metin) {
        if (metin == null) return null;
        String ad = metin.strip().toUpperCase(Locale.ROOT).replace('İ', 'I');
        return switch (ad) {
            case "PZT", "PAZARTESI", "MONDAY" -> DayOfWeek.MONDAY;
            case "SAL", "SALI", "TUESDAY" -> DayOfWeek.TUESDAY;
            case "ÇAR", "CAR", "ÇARŞAMBA", "CARSAMBA", "WEDNESDAY" -> DayOfWeek.WEDNESDAY;
            case "PER", "PERŞEMBE", "PERSEMBE", "THURSDAY" -> DayOfWeek.THURSDAY;
            case "CUM", "CUMA", "FRIDAY" -> DayOfWeek.FRIDAY;
            case "CMT", "CUMARTESI", "SATURDAY" -> DayOfWeek.SATURDAY;
            case "PAZ", "PZR", "PAZAR", "SUNDAY" -> DayOfWeek.SUNDAY;
            default -> null;
        };
    }
}
