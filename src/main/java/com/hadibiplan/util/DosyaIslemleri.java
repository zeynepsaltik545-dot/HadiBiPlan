package com.hadibiplan.util;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Platform bağımsız (File.separator kullanan), UTF-8 destekli dosya okuma/yazma sınıfı.
 * Scanner(File), BufferedReader/FileReader ve BufferedWriter/FileWriter yapılarını
 * try-with-resources ile güvenli şekilde kullanır.
 */
public class DosyaIslemleri {

    public static final String AYIRAC = "|";
    public static final String AYIRAC_REGEX = "\\|";
    public static final String VARSAYILAN_VERI_DIZINI = "data";

    /** Yalnız statik işlemler sunan sınıfın örneklenmesini önler. */
    private DosyaIslemleri() {
    }

    /** Dizin ile dosya adını platformun ayıracıyla birleştirir. */
    public static String yolOlustur(String dizin, String dosyaAdi) {
        return dizin + File.separator + dosyaAdi;
    }

    /**
     * Dizin ve dosya yoksa oluşturur.
     */
    public static File dosyaHazirla(String dizin, String dosyaAdi) throws IOException {
        File klasor = new File(dizin);
        if (!klasor.exists()) {
            klasor.mkdirs();
        }
        File dosya = new File(yolOlustur(dizin, dosyaAdi));
        if (!dosya.exists()) {
            dosya.createNewFile();
        }
        return dosya;
    }

    /** İki okuyucuda da boş satırları ve yorumları atlar, kayıtların sırasını korur. */
    private static void kayitSatiriEkle(List<String> satirlar, String satir) {
        String temiz = satir.trim();
        if (!temiz.isEmpty() && !temiz.startsWith("#")) {
            satirlar.add(temiz);
        }
    }

    /**
     * UTF-8 kayıtlarını satır satır okur. readLine() null döndürdüğünde dosya bitmiştir.
     */
    public static List<String> bufferedReaderIleOku(String dizin, String dosyaAdi) {
        List<String> satirlar = new ArrayList<>();
        try {
            File dosya = dosyaHazirla(dizin, dosyaAdi);
            try (BufferedReader okuyucu = new BufferedReader(new FileReader(dosya, StandardCharsets.UTF_8))) {
                String satir;
                while ((satir = okuyucu.readLine()) != null) {
                    kayitSatiriEkle(satirlar, satir);
                }
            }
        } catch (java.io.FileNotFoundException e) {
            throw new java.io.UncheckedIOException("Dosya açılamadı: " + dosyaAdi, e);
        } catch (IOException e) {
            throw new java.io.UncheckedIOException("Dosya okunamadı: " + dosyaAdi, e);
        } catch (SecurityException e) {
            throw new java.io.UncheckedIOException("Okuma izni yok: " + dosyaAdi, new IOException(e));
        }
        return satirlar;
    }

    /**
     * Her nextLine() çağrısından önce hasNextLine() ile kayıt varlığını denetler.
     * Satırdaki boş sütunlar ve sözcük araları ayrıştırma aşamasına kadar korunur.
     */
    public static List<String> scannerIleOku(String dizin, String dosyaAdi) {
        List<String> satirlar = new ArrayList<>();
        try {
            File dosya = dosyaHazirla(dizin, dosyaAdi);
            try (Scanner tarayici = new Scanner(dosya, StandardCharsets.UTF_8.name())) {
                while (tarayici.hasNextLine()) {
                    kayitSatiriEkle(satirlar, tarayici.nextLine());
                }
                if (tarayici.ioException() != null) throw tarayici.ioException();
            }
        } catch (java.io.FileNotFoundException e) {
            throw new java.io.UncheckedIOException("Dosya açılamadı: " + dosyaAdi, e);
        } catch (IOException e) {
            throw new java.io.UncheckedIOException("Dosya okunamadı: " + dosyaAdi, e);
        } catch (SecurityException e) {
            throw new java.io.UncheckedIOException("Okuma izni yok: " + dosyaAdi, new IOException(e));
        }
        return satirlar;
    }

    /**
     * FileWriter ve BufferedWriter kullanarak satırları dosyaya yazar.
     */
    public static boolean satirlariYaz(String dizin, String dosyaAdi, List<String> satirlar) {
        java.nio.file.Path gecici = null;
        try {
            var klasor = java.nio.file.Files.createDirectories(java.nio.file.Path.of(dizin));
            var hedef = klasor.resolve(dosyaAdi);
            gecici = java.nio.file.Files.createTempFile(klasor, "hbp-", ".tmp");
            try (BufferedWriter yazici = new BufferedWriter(new FileWriter(gecici.toFile(), StandardCharsets.UTF_8))) {
                for (int i = 0; i < satirlar.size(); i++) {
                    yazici.write(satirlar.get(i));
                    if (i < satirlar.size() - 1) {
                        yazici.newLine();
                    }
                }
            }
            try {
                java.nio.file.Files.move(gecici, hedef, java.nio.file.StandardCopyOption.ATOMIC_MOVE,
                        java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            } catch (java.nio.file.AtomicMoveNotSupportedException ex) {
                java.nio.file.Files.move(gecici, hedef, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            }
            return true;
        } catch (IOException | SecurityException e) {
            throw new com.hadibiplan.exception.VeriKayitException(dosyaAdi,
                    e instanceof IOException io ? io : new IOException(e));
        } finally {
            if (gecici != null) {
                try {
                    java.nio.file.Files.deleteIfExists(gecici);
                } catch (IOException | SecurityException ex) {
                    System.err.println("Geçici dosya temizlenemedi: " + gecici);
                }
            }
        }
    }

    /**
     * Pipe-tabanlı dosya formatını bozacak karakterleri temizler.
     */
    public static String temizle(String metin) {
        if (metin == null) {
            return "";
        }
        return metin.replace("|", "/").replace("\r", " ").replace("\n", " ").trim();
    }
}
