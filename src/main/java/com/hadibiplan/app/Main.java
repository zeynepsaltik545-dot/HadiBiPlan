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
        VeriYonetimi veri = VeriYonetimi.getInstance();
        try {
            veri.verileriYukle();
        } catch (java.io.UncheckedIOException ex) {
            System.err.println("[HATA] " + ex.getMessage() + " Veri dosyalarını kontrol edin.");
            return;
        }

        GrupService grupService = new GrupService(veri);
        EtkinlikService etkinlikService = new EtkinlikService(veri, grupService);
        OylamaService oylamaService = new OylamaService(veri, grupService);
        KatilimService katilimService = new KatilimService(veri, grupService);
        HatirlatmaService hatirlatmaService = new HatirlatmaService(veri);
        MeydanOkumaService meydanOkumaService = new MeydanOkumaService(veri);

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
