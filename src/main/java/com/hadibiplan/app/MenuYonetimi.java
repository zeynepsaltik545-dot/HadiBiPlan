package com.hadibiplan.app;

import com.hadibiplan.app.menu.EtkinlikMenu;
import com.hadibiplan.app.menu.GirisMenu;
import com.hadibiplan.app.menu.GrupMenu;
import com.hadibiplan.app.menu.KatilimMenu;
import com.hadibiplan.app.menu.OneriMenu;
import com.hadibiplan.app.menu.OylamaMenu;
import com.hadibiplan.app.menu.ProfilMenu;
import com.hadibiplan.app.menu.UyeMenu;
import com.hadibiplan.repository.VeriYonetimi;
import com.hadibiplan.service.EtkinlikService;
import com.hadibiplan.service.GrupService;
import com.hadibiplan.service.HatirlatmaService;
import com.hadibiplan.service.KatilimService;
import com.hadibiplan.service.MeydanOkumaService;
import com.hadibiplan.service.OylamaService;
import com.hadibiplan.util.GirdiYardimcisi;

import java.io.EOFException;
import java.time.LocalDateTime;

/** Başlatma, ana menü yönlendirmesi ve güvenli kapanışı yönetir. */
public class MenuYonetimi {
    private final VeriYonetimi veri;
    private final GrupService grupService;
    private final EtkinlikService etkinlikService;
    private final HatirlatmaService hatirlatmaService;
    private final GirdiYardimcisi girdi;
    private final GirisMenu girisMenu;
    private final GrupMenu grupMenu;
    private final UyeMenu uyeMenu;
    private final ProfilMenu profilMenu;
    private final EtkinlikMenu etkinlikMenu;
    private final OylamaMenu oylamaMenu;
    private final KatilimMenu katilimMenu;
    private final OneriMenu oneriMenu;

    /** İşlemlerde kullanılacak ortak servis ve veri bağımlılıklarını bağlar. */
    public MenuYonetimi(VeriYonetimi veri, GrupService grupService, EtkinlikService etkinlikService,
                        OylamaService oylamaService, KatilimService katilimService,
                        HatirlatmaService hatirlatmaService, MeydanOkumaService meydanOkumaService,
                        GirdiYardimcisi girdi) {
        this.veri = veri;
        this.grupService = grupService;
        this.etkinlikService = etkinlikService;
        this.hatirlatmaService = hatirlatmaService;
        this.girdi = girdi;
        this.girisMenu = new GirisMenu(grupService, girdi);
        this.grupMenu = new GrupMenu(grupService, meydanOkumaService, girdi, girisMenu);
        this.uyeMenu = new UyeMenu(grupService, girdi, girisMenu, grupMenu);
        this.profilMenu = new ProfilMenu(
                veri, grupService, etkinlikService, oylamaService, meydanOkumaService, girdi, girisMenu);
        this.etkinlikMenu = new EtkinlikMenu(grupService, etkinlikService, hatirlatmaService, girdi, grupMenu);
        this.oylamaMenu = new OylamaMenu(oylamaService, girdi, girisMenu, grupMenu);
        this.katilimMenu = new KatilimMenu(etkinlikService, katilimService, girdi, girisMenu);
        this.oneriMenu = new OneriMenu(etkinlikService, katilimService, girdi, grupMenu, etkinlikMenu, oylamaMenu);
    }

    /** Çıkış seçilene kadar ana menü seçimlerini işler. */
    public void baslat() throws EOFException {
        baslikYazdir();
        if (!veri.getYuklemeUyarilari().isEmpty()) {
            System.out.println("[BİLGİ] Veri yükleme sırasında bazı bozuk satırlar atlandı:");
            for (String uyari : veri.getYuklemeUyarilari()) {
                System.out.println("  - " + uyari);
            }
        }
        int tasinan = etkinlikService.gecmisEtkinlikleriGuncelle(LocalDateTime.now());
        if (tasinan > 0) {
            System.out.println("[BİLGİ] " + tasinan + " adet tamamlanmış etkinlik geçmiş kayıtlarına taşındı.");
        }

        boolean devam = true;
        do {
            anaMenuyuGoster();
            int secim = girdi.tamSayiOku("Seçiminiz (0-13): ", 0, 13);
            System.out.println();
            try {
                switch (secim) {
                    case 1 -> grupMenu.gruplariYonet();
                    case 2 -> uyeMenu.uyeleriYonet();
                    case 3 -> profilMenu.uyeTercihDuzenle();
                    case 4 -> etkinlikMenu.etkinlikleriGoruntule();
                    case 5 -> etkinlikMenu.etkinlikIslemleri();
                    case 6 -> oneriMenu.oneriEkrani();
                    case 7 -> oylamaMenu.oylamaYonet();
                    case 8 -> katilimMenu.katilimYonet();
                    case 9 -> etkinlikMenu.etkinlikSiralamaEkrani();
                    case 10 -> etkinlikMenu.yaklasanEtkinliklerEkrani();
                    case 11 -> grupMenu.meydanOkumaEkrani();
                    case 12 -> oylamaMenu.eszamanliTestEkrani();
                    case 13 -> girisMenu.hesapDegistir();
                    case 0 -> {
                        devam = false;
                        System.out.println("[BİLGİ] Veriler kaydediliyor ve hatırlatma servisi kapatılıyor...");
                        veri.tumVerileriKaydet();
                        hatirlatmaService.guvenliDurdur();
                        System.out.println("[OK] Tüm kayıtlar güvenle saklandı. HadiBiPlan'dan çıkılıyor. Görüşmek üzere!");
                    }
                    default -> System.out.println("[!] Geçersiz seçim.");
                }
            } catch (SecurityException ex) {
                System.out.println("[YETKİ] " + ex.getMessage());
            } catch (java.io.UncheckedIOException ex) {
                devam = true;
                System.err.println("[HATA] " + ex.getMessage() + " İşlem geri alındı. Yazma sorununu giderip işlemi tekrar deneyin.");
            } catch (IllegalArgumentException ex) {
                System.err.println("[HATA] " + ex.getMessage());
            }
        } while (devam);
    }

    /** Uygulama adını ve sloganını gösterir. */
    private void baslikYazdir() {
        System.out.println("======================================================================");
        System.out.println("  " + VeriYonetimi.UYGULAMA_BASLIGI);
        System.out.println("  Slogan: " + VeriYonetimi.SLOGAN);
        System.out.println("  Yüklü toplam kayıt sayısı: " + VeriYonetimi.getToplamKayitSayisi());
        System.out.println("======================================================================");
    }

    /** Seçeneklerin numaralarını ve çıkış komutunu yazdırır. */
    private void anaMenuyuGoster() {
        System.out.println();
        var hesap = grupService.oturumSahibi();
        if (hesap != null) profilMenu.kisiselOzetGoster(hesap);
        System.out.println("--------------------------- ANA MENÜ ---------------------------------");
        System.out.println("  GRUP VE PROFİL");
        System.out.println("  1. Grupları yönet");
        System.out.println("  2. Grup Üyelerini Yönet");
        System.out.println("  3. Üye Tercihlerini Düzenle");
        System.out.println("  ETKİNLİKLER");
        System.out.println("  4. Planlar, geçmiş ve şablonlar");
        System.out.println("  5. Etkinlik yönetimi ve şablondan planlama");
        System.out.println("  6. Gruba Özel Etkinlik Önerileri");
        System.out.println("  7. Etkinlik Oylaması ve Sonuçları");
        System.out.println("  8. Etkinlik Katılım Takibi");
        System.out.println("  9. Etkinlikleri Sırala");
        System.out.println("  TAKİP VE HESAP");
        System.out.println(" 10. Yaklaşan Etkinlikler");
        System.out.println(" 11. 52 Haftalık Etkinlik Takibi");
        System.out.println(" 12. Eşzamanlı İşlem Testi");
        System.out.println(hesap == null ? " 13. Giriş yap | Misafir" : " 13. Hesap değiştir / oturumu kapat");
        System.out.println("  0. Programdan Çık");
        System.out.println("----------------------------------------------------------------------");
    }
}
