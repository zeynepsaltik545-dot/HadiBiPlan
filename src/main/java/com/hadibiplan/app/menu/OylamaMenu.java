package com.hadibiplan.app.menu;

import com.hadibiplan.exception.OylamaException;
import com.hadibiplan.model.Etkinlik;
import com.hadibiplan.model.Oylama;
import com.hadibiplan.service.OylamaService;
import com.hadibiplan.util.GirdiYardimcisi;
import com.hadibiplan.util.KoleksiyonAraclari;
import com.hadibiplan.util.TarihIslemleri;

import java.io.EOFException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Oylama işlemlerini ve eşzamanlı oy denemesini yönetir. */
public final class OylamaMenu {
    private final OylamaService oylamaService;
    private final GirdiYardimcisi girdi;
    private final GirisMenu girisMenu;
    private final GrupMenu grupMenu;

    /** Menünün kullanacağı bileşenleri alır. */
    public OylamaMenu(OylamaService oylamaService, GirdiYardimcisi girdi, GirisMenu girisMenu,
            GrupMenu grupMenu) {
        this.oylamaService = oylamaService;
        this.girdi = girdi;
        this.girisMenu = girisMenu;
        this.grupMenu = grupMenu;
    }

    /** İki ekrandan seçilen planları servis doğrulamasıyla oylamaya sunar. */
    void oylamaAc(String grupId, List<Etkinlik> adaylar) throws EOFException, OylamaException {
        if (adaylar.size() < 2) {
            System.out.println("[!] Oylama için bütçe, zaman ve kapasiteye uyan en az 2 planlanmış etkinlik gereklidir.");
            return;
        }
        KoleksiyonAraclari.etkinlikOzetiYazdir(adaylar);
        String idMetin = girdi.zorunluMetinOku("Aday etkinlik ID'lerini virgülle yazın (ör: ETK-001,ETK-002): ");
        List<String> secilenIdler = new ArrayList<>();
        for (String p : idMetin.split(",")) {
            String temiz = p.trim();
            secilenIdler.add(temiz);
        }
        var ilk = OylamaService.ilkAday(adaylar, secilenIdler);
        var baslangic = ilk.getBaslangicZamani();
        var sonDakika = baslangic.minusNanos(1).truncatedTo(java.time.temporal.ChronoUnit.MINUTES);
        System.out.println("İlk etkinlik: " + ilk.getAd() + " (" + ilk.getId() + ") | "
                + TarihIslemleri.tarihSaatFormatla(baslangic));
        if (!sonDakika.isAfter(LocalDateTime.now())) {
            System.out.println("[!] İlk etkinlikten önce oylama için yeterli süre kalmadı.");
            return;
        }
        String baslik = girdi.zorunluMetinOku("Oylama başlığı: ");
        var oneri = TarihIslemleri.gunEkle(java.time.LocalDate.now(), 3).atTime(23, 59);
        System.out.println("Önerilen bitiş tarihi: " + TarihIslemleri.tarihSaatFormatla(
                oneri.isAfter(sonDakika) ? sonDakika : oneri));
        LocalDateTime bitis;
        while (true) {
            bitis = girdi.tarihSaatOku("Oylama bitiş tarihi");
            if (!sonDakika.isAfter(LocalDateTime.now())) {
                System.out.println("[!] İlk etkinlikten önce oylama için yeterli süre kalmadı.");
                return;
            }
            try {
                OylamaService.bitisDogrula(bitis, baslangic);
                break;
            } catch (OylamaException ex) {
                System.out.println("[UYARI] " + ex.getMessage() + " En geç "
                        + TarihIslemleri.tarihSaatFormatla(sonDakika) + " girilebilir.");
            }
        }
        boolean oyDegistirme = girdi.evetHayirOku("Üyelerin sonradan oyunu değiştirmesine izin verilsin mi?");
        Oylama yeni = oylamaService.oylamaOlustur(grupId, baslik, bitis, secilenIdler, oyDegistirme);
        System.out.println("[OK] Oylama başlatıldı: " + yeni);
    }

    // ==================== 7. OYLAMA ====================
    /** Aday seçimi, oy verme ve sonuçlandırmayı yönetir. */
    public void oylamaYonet() throws EOFException {
        System.out.println("=== ETKİNLİK OYLAMASI VE SONUÇLARI ===");
        System.out.println("  1. Yeni Oylama Oluştur");
        System.out.println("  2. Oylamaları ve Sonuçları Görüntüle");
        System.out.println("  3. Oy Kullan");
        System.out.println("  4. Oylamayı Sonuçlandır ve Kazananı Seç");
        System.out.println("  0. Geri");
        int secim = girdi.tamSayiOku("Seçim: ", 0, 4);
        try {
            switch (secim) {
                case 1:
                    if (!grupMenu.gruplariListele()) {
                        return;
                    }
                    String grupId = girdi.zorunluMetinOku("Grup ID: ");
                    oylamaAc(grupId, oylamaService.uygunAdaylar(grupId));
                    break;
                case 2:
                    List<Oylama> oylamalar = oylamaService.tumOylamalariGetir();
                    if (oylamalar.isEmpty()) {
                        System.out.println("  (Henüz oylama bulunmuyor.)");
                    } else {
                        for (Oylama o : oylamalar) {
                            System.out.println(o.oySonuclariniGoster());
                            System.out.println("  ---");
                        }
                    }
                    break;
                case 3:
                    var oyVeren = girisMenu.oturumGerekli();
                    for (Oylama o : oylamaService.tumOylamalariGetir()) {
                        if (!oyVeren.getGrupId().equalsIgnoreCase(o.getGrupId())) continue;
                        System.out.println("  " + o);
                    }
                    String oId = girdi.zorunluMetinOku("Oylama ID: ");
                    String eId = girdi.zorunluMetinOku("Oy verilecek etkinlik ID: ");
                    oylamaService.oyKullan(oId, oyVeren.getId(), eId);
                    System.out.println("[OK] Oy başarıyla kaydedildi.");
                    break;
                case 4:
                    for (Oylama o : oylamaService.tumOylamalariGetir()) {
                        System.out.println("  " + o);
                    }
                    String sonId = girdi.zorunluMetinOku("Sonuçlandırılacak oylama ID: ");
                    System.out.println("[OK] " + oylamaService.oylamayiSonuclandir(sonId));
                    break;
                default:
                    break;
            }
        } catch (OylamaException | IllegalArgumentException e) {
            System.out.println("[UYARI] " + e.getMessage());
        }
    }

    /** İki iş parçacığının yarışını gerçek oylamalara dokunmadan gösterir. */
    public void eszamanliTestEkrani() {
        System.out.println("=== EŞZAMANLI OY KULLANMA TESTİ (2 Thread + Runnable + synchronized + join) ===");
        System.out.println("Senaryo: İki farklı thread aynı üye adına aynı oylamaya aynı anda oy vermeye çalışır.");
        List<String> rapor = oylamaService.eszamanliOyTestiCalistir("GRP-TEST", "UYE-TEST", "ETK-A", "ETK-B");
        for (String satir : rapor) {
            System.out.println("  " + satir);
        }
        System.out.println("  Açıklama: synchronized olmasaydı check-then-act yarışı (race condition) oluşup");
        System.out.println("  aynı üyenin oyu iki kez kabul edilebilir veya önceki oy ezilebilirdi.");
    }
}
