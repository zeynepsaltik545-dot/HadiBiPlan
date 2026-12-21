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

    /** Verilen tarihten belirtilen gün kadar geriye gider. */
    public static LocalDate gunCikar(LocalDate tarih, long gunSayisi) {
        return tarih.minusDays(gunSayisi);
    }

    /**
     * İki tarih-saat arasında karşılaştırma yapar (zaman1 gelecekte mi?).
     */
    public static boolean gecmisMi(LocalDateTime zaman, LocalDateTime referans) {
        return zaman != null && referans != null && zaman.isBefore(referans);
    }

    /** Haftanın gününü Türkçe adıyla gösterir. */
    public static String gunTurkceAdi(DayOfWeek gun) {
        if (gun == null) {
            return "-";
        }
        switch (gun) {
            case MONDAY:
                return "Pazartesi";
            case TUESDAY:
                return "Salı";
            case WEDNESDAY:
                return "Çarşamba";
            case THURSDAY:
                return "Perşembe";
            case FRIDAY:
                return "Cuma";
            case SATURDAY:
                return "Cumartesi";
            case SUNDAY:
                return "Pazar";
            default:
                return gun.name();
        }
    }

    /** Gün adını veya kısaltmasını haftanın gününe dönüştürür. */
    public static DayOfWeek gunCoz(String metin) {
        if (metin == null || metin.trim().isEmpty()) {
            return null;
        }
        String temiz = metin.trim().toUpperCase(new Locale("tr", "TR"));
        if (temiz.startsWith("PZT") || temiz.startsWith("PAZART") || temiz.equals("MONDAY")) {
            return DayOfWeek.MONDAY;
        } else if (temiz.startsWith("SAL") || temiz.equals("TUESDAY")) {
            return DayOfWeek.TUESDAY;
        } else if (temiz.startsWith("CAR") || temiz.startsWith("ÇAR") || temiz.equals("WEDNESDAY")) {
            return DayOfWeek.WEDNESDAY;
        } else if (temiz.startsWith("PER") || temiz.equals("THURSDAY")) {
            return DayOfWeek.THURSDAY;
        } else if (temiz.startsWith("CUM") && !temiz.startsWith("CUMA") && !temiz.startsWith("CUMART")) {
            return DayOfWeek.FRIDAY;
        } else if (temiz.startsWith("CMT") || temiz.startsWith("CUMART") || temiz.equals("SATURDAY")) {
            return DayOfWeek.SATURDAY;
        } else if (temiz.startsWith("CUMA") || temiz.equals("FRIDAY")) {
            return DayOfWeek.FRIDAY;
        } else if (temiz.startsWith("PAZ") || temiz.startsWith("PZR") || temiz.equals("SUNDAY")) {
            return DayOfWeek.SUNDAY;
        }
        return null;
    }
}
