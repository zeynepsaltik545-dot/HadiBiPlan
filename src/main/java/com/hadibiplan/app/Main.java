package com.hadibiplan.app;

import com.hadibiplan.repository.VeriYonetimi;
import com.hadibiplan.service.EtkinlikService;
import com.hadibiplan.service.GrupService;
import com.hadibiplan.service.HatirlatmaService;
import com.hadibiplan.service.KatilimService;
import com.hadibiplan.service.MeydanOkumaService;
import com.hadibiplan.service.OylamaService;
import com.hadibiplan.util.GirdiYardimcisi;

import java.nio.charset.StandardCharsets;
import java.util.Scanner;

/**
 * HadiBiPlan uygulamasının giriş noktası.
 * Tüm bağımlılıkları hazırlar, verileri yükler, arka plan hatırlatma thread'ini
 * başlatır ve menü döngüsünü çalıştırır.
 */
public class Main {

    /** Dosyaları yükler, menüyü açar ve kapanışta hatırlatma görevini durdurur. */
    public static void main(String[] args) {
        var dizin = java.nio.file.Path.of(com.hadibiplan.util.DosyaIslemleri.VARSAYILAN_VERI_DIZINI);
        try {
            java.nio.file.Files.createDirectories(dizin);
            try (var kanal = java.nio.channels.FileChannel.open(dizin.resolve(".uygulama.lock"),
                    java.nio.file.StandardOpenOption.CREATE, java.nio.file.StandardOpenOption.WRITE);
                 var kilit = kanal.tryLock()) {
                if (kilit == null) {
                    System.err.println("[UYARI] Bu veri dizini başka bir uygulama tarafından kullanılıyor.");
                    return;
                }
                calistir(args);
            }
        } catch (java.io.IOException | java.nio.channels.OverlappingFileLockException ex) {
            System.err.println("[HATA] Veri dizini kilitlenemedi: " + ex.getMessage());
        }
    }

    /** Veri kilidi alındıktan sonra normal menüyü veya ilk parola bakımını çalıştırır. */
    private static void calistir(String[] args) {
        VeriYonetimi veri = VeriYonetimi.getInstance();
        try {
            veri.verileriYukle();
        } catch (java.io.UncheckedIOException ex) {
            System.err.println("[HATA] " + ex.getMessage() + " Veri dosyalarını kontrol edin.");
            return;
        }

        GrupService grupService = new GrupService(veri);
        if (args.length == 2 && "--ilk-parola".equals(args[0])) {
            var terminal = System.console();
            if (terminal == null || !veri.getYuklemeUyarilari().isEmpty()) {
                System.err.println("İlk parola için doğrudan terminal ve hatasız kayıtlar gerekir.");
                return;
            }
            char[] parola = terminal.readPassword("Üye %s için ilk parola (en az 10 karakter): ", args[1]);
            if (parola == null) return;
            try {
                grupService.ilkParolaAta(args[1], parola);
                System.out.println("İlk parola kaydedildi.");
            } catch (IllegalArgumentException | SecurityException | java.io.UncheckedIOException ex) {
                System.err.println(ex.getMessage());
            } finally {
                java.util.Arrays.fill(parola, '\0');
            }
            return;
        }
        EtkinlikService etkinlikService = new EtkinlikService(veri, grupService);
        OylamaService oylamaService = new OylamaService(veri, grupService);
        KatilimService katilimService = new KatilimService(veri, grupService);
        HatirlatmaService hatirlatmaService = new HatirlatmaService(veri);
        MeydanOkumaService meydanOkumaService = new MeydanOkumaService(veri, grupService);

        hatirlatmaService.baslat();

        try (Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8.name())) {
            GirdiYardimcisi girdi = new GirdiYardimcisi(scanner);
            MenuYonetimi menu = new MenuYonetimi(
                    veri, grupService, etkinlikService, oylamaService,
                    katilimService, hatirlatmaService, meydanOkumaService, girdi);
            menu.baslat();
        } catch (java.io.EOFException ex) {
            System.out.println(ex.getMessage());
        } finally {
            hatirlatmaService.guvenliDurdur();
        }
    }
}
