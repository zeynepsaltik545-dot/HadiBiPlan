package com.hadibiplan.app.menu;

import com.hadibiplan.model.Etkinlik;
import com.hadibiplan.model.KatilimDurumu;
import com.hadibiplan.model.KatilimKaydi;
import com.hadibiplan.service.EtkinlikService;
import com.hadibiplan.service.KatilimService;
import com.hadibiplan.util.GirdiYardimcisi;
import com.hadibiplan.util.KoleksiyonAraclari;

import java.io.EOFException;
import java.util.List;
import java.util.Map;

/** Katılım yanıtlarını ve etkinlik özetlerini yönetir. */
public final class KatilimMenu {
    private final EtkinlikService etkinlikService;
    private final KatilimService katilimService;
    private final GirdiYardimcisi girdi;
    private final GirisMenu girisMenu;

    /** Menünün kullanacağı bileşenleri alır. */
    public KatilimMenu(EtkinlikService etkinlikService, KatilimService katilimService,
            GirdiYardimcisi girdi, GirisMenu girisMenu) {
        this.etkinlikService = etkinlikService;
        this.katilimService = katilimService;
        this.girdi = girdi;
        this.girisMenu = girisMenu;
    }

    /** Katılım durumunu günceller veya etkinliğin özetini gösterir. */
    public void katilimYonet() throws EOFException {
        System.out.println("=== ETKİNLİK KATILIM TAKİBİ ===");
        List<Etkinlik> etkinlikler = etkinlikService.planlanmisVeGecmisEtkinlikleriGetir();
        if (etkinlikler.isEmpty()) {
            System.out.println("  (Henüz planlanmış etkinlik bulunmuyor.)");
            return;
        }
        KoleksiyonAraclari.etkinlikOzetiYazdir(etkinlikler);
        String eId = girdi.zorunluMetinOku("Etkinlik ID: ");
        if (etkinlikService.etkinlikBul(eId) == null) {
            System.out.println("[!] Etkinlik bulunamadı.");
            return;
        }
        System.out.println("  1. Katılım Durumu Kaydet / Güncelle");
        System.out.println("  2. Katılım Listesini ve Özeti Gör");
        int secim = girdi.tamSayiOku("Seçim: ", 1, 2);
        if (secim == 1) {
            String uId = girisMenu.oturumGerekli().getId();
            System.out.println("  1. KATILIYOR  2. KATILMIYOR  3. BELIRSIZ");
            int d = girdi.tamSayiOku("Durum (1-3): ", 1, 3);
            KatilimDurumu durum = (d == 1) ? KatilimDurumu.KATILIYOR
                    : (d == 2 ? KatilimDurumu.KATILMIYOR : KatilimDurumu.BELIRSIZ);
            String not = girdi.metinOku("Not (opsiyonel): ");
            try {
                KatilimKaydi kayit = katilimService.katilimKaydetVeyaGuncelle(eId, uId, durum, not);
                System.out.println("[OK] Kaydedildi: " + kayit);
            } catch (IllegalArgumentException e) {
                System.out.println("[HATA] " + e.getMessage());
            }
        } else {
            List<KatilimKaydi> kayitlar = katilimService.etkinligeGoreGetir(eId);
            if (kayitlar.isEmpty()) {
                System.out.println("  (Bu etkinlik için henüz katılım kaydı yok.)");
                return;
            }
            for (KatilimKaydi k : kayitlar) {
                System.out.println("  - " + k);
            }
            Map<KatilimDurumu, Integer> ozet = katilimService.durumOzetiGetir(eId);
            System.out.printf("  Özet -> Katılıyor: %d | Katılmıyor: %d | Belirsiz: %d%n",
                    ozet.get(KatilimDurumu.KATILIYOR),
                    ozet.get(KatilimDurumu.KATILMIYOR),
                    ozet.get(KatilimDurumu.BELIRSIZ));
        }
    }
}
