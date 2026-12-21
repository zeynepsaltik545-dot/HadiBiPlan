package com.hadibiplan.util;

import java.io.EOFException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

/**
 * Kullanıcı konsol girdilerini güvenli biçimde okuyan yardımcı sınıf.
 * Hatalı girişlerde programı sonlandırmaz; yeniden giriş ister.
 */
public class GirdiYardimcisi {

    private final Scanner scanner;

    /** Tüm istemlerin aynı giriş akışından okunmasını sağlar. */
    public GirdiYardimcisi(Scanner scanner) {
        this.scanner = scanner;
    }

    /** Boş satırı geçerli girdi sayar. Akış bittiyse menüye EOFException ile bildirir. */
    public String metinOku(String istem) throws EOFException {
        System.out.print(istem);
        if (!scanner.hasNextLine()) {
            throw new EOFException("Giriş akışı kapandı.");
        }
        return scanner.nextLine().trim();
    }

    /** Boş satır girilirse kullanıcıdan yeniden metin ister. */
    public String zorunluMetinOku(String istem) throws EOFException {
        String deger;
        do {
            deger = metinOku(istem);
            if (deger.isEmpty()) {
                System.out.println("[!] Bu alan boş bırakılamaz. Lütfen tekrar giriniz.");
            }
        } while (deger.isEmpty());
        return deger;
    }

    /** İzin verilen aralıkta tam sayı girilene kadar sorar. */
    public int tamSayiOku(String istem, int min, int max) throws EOFException {
        while (true) {
            String giris = metinOku(istem);
            try {
                int sayi = Integer.parseInt(giris);
                if (sayi < min || sayi > max) {
                    System.out.printf("[!] Lütfen %d ile %d arasında bir sayı giriniz.%n", min, max);
                    continue;
                }
                return sayi;
            } catch (NumberFormatException e) {
                System.out.println("[!] Geçersiz sayı formatı! Harf yerine rakam giriniz.");
            }
        }
    }

    /** Nokta veya virgül içeren sonlu sayıyı aralık denetimiyle okur. */
    public double ondalikliOku(String istem, double min, double max) throws EOFException {
        while (true) {
            String giris = metinOku(istem).replace(',', '.');
            try {
                double deger = Double.parseDouble(giris);
                if (deger < min || deger > max || Double.isNaN(deger) || Double.isInfinite(deger)) {
                    System.out.printf("[!] Lütfen %.0f ile %.0f arasında geçerli bir değer giriniz.%n", min, max);
                    continue;
                }
                return deger;
            } catch (NumberFormatException e) {
                System.out.println("[!] Geçersiz ondalıklı sayı! Lütfen örneğin 150 veya 75.5 gibi giriniz.");
            }
        }
    }

    /** Yanıtı doğrular ve mantıksal değere dönüştürür. */
    public boolean evetHayirOku(String istem) throws EOFException {
        while (true) {
            String giris = metinOku(istem + " (E/H): ").toUpperCase(java.util.Locale.ROOT);
            if (giris.equals("E") || giris.equals("EVET")) {
                return true;
            }
            if (giris.equals("H") || giris.equals("HAYIR")) {
                return false;
            }
            System.out.println("[!] Lütfen 'E' (Evet) veya 'H' (Hayır) giriniz.");
        }
    }

    /** Geçerli tarih ve saat girilene kadar sorar. */
    public LocalDateTime tarihSaatOku(String istem) throws EOFException {
        while (true) {
            String giris = metinOku(istem + " (gg.AA.yyyy SS:dd): ");
            try {
                return TarihIslemleri.tarihSaatCoz(giris);
            } catch (DateTimeParseException e) {
                System.out.println("[!] Geçersiz tarih/saat! Örnek format: 25.12.2026 14:30");
            }
        }
    }

    /** Takvimde geçerli bir gün girilmesini bekler. */
    public LocalDate tarihOku(String istem) throws EOFException {
        while (true) {
            String giris = metinOku(istem + " (gg.AA.yyyy): ");
            try {
                return TarihIslemleri.tarihCoz(giris);
            } catch (DateTimeParseException e) {
                System.out.println("[!] Geçersiz tarih! Örnek format: 25.12.2026");
            }
        }
    }

    /** Geçerli saat ve dakika girilmesini bekler. */
    public LocalTime saatOku(String istem) throws EOFException {
        while (true) {
            String giris = metinOku(istem + " (SS:dd): ");
            try {
                return TarihIslemleri.saatCoz(giris);
            } catch (DateTimeParseException e) {
                System.out.println("[!] Geçersiz saat! Örnek format: 18:30");
            }
        }
    }
}
