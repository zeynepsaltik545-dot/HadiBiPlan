package com.hadibiplan.app.menu;

import com.hadibiplan.exception.OylamaException;
import com.hadibiplan.model.Etkinlik;
import com.hadibiplan.model.OneriSonucu;
import com.hadibiplan.service.EtkinlikService;
import com.hadibiplan.service.KatilimService;
import com.hadibiplan.util.GirdiYardimcisi;

import java.io.EOFException;
import java.util.List;

/** Önerileri gösterir ve seçilen planı ilgili menüye iletir. */
public final class OneriMenu {
    private final EtkinlikService etkinlikService;
    private final KatilimService katilimService;
    private final GirdiYardimcisi girdi;
    private final GrupMenu grupMenu;
    private final EtkinlikMenu etkinlikMenu;
    private final OylamaMenu oylamaMenu;

    /** Menünün kullanacağı bileşenleri alır. */
    public OneriMenu(EtkinlikService etkinlikService, KatilimService katilimService,
            GirdiYardimcisi girdi, GrupMenu grupMenu, EtkinlikMenu etkinlikMenu,
            OylamaMenu oylamaMenu) {
        this.etkinlikService = etkinlikService;
        this.katilimService = katilimService;
        this.girdi = girdi;
        this.grupMenu = grupMenu;
        this.etkinlikMenu = etkinlikMenu;
        this.oylamaMenu = oylamaMenu;
    }

    /** Gruba uygun planları veya genel şablonları gösterir. */
    public void oneriEkrani() throws EOFException {
        System.out.println("=== GRUBA ÖZEL ETKİNLİK ÖNERİLERİ ===");
        String grupId = null;
        if (grupMenu.gruplariListele()) {
            String giris = girdi.metinOku("Öneri üretilecek grup ID (boş=genel fikirler): ");
            if (!giris.isEmpty()) {
                grupId = giris;
            }
        } else {
            System.out.println("[BİLGİ] Henüz grup oluşturulmamış; genel varsayılan öneriler gösteriliyor.");
        }

        List<OneriSonucu> oneriler = etkinlikService.akilliOnerilerUret(grupId);
        if (oneriler.isEmpty()) {
            System.out.println("[!] Bütçe ve kontenjan koşullarına uygun öneri bulunamadı.");
            return;
        }

        boolean kisisellestirilmisVar = oneriler.get(0).isKisisellestirilmisMi();
        if (kisisellestirilmisVar) {
            System.out.println("\nKİŞİSELLEŞTİRİLMİŞ ÖNERİLEN ETKİNLİKLER:");
            System.out.println("(Not: Uyum yüzdesi kişilere değil, yalnızca etkinlik adaylarını karşılaştırmaya yöneliktir.)");
        } else {
            System.out.println("\nGENEL ALTERNATİFLER (KİŞİSELLEŞTİRİLMİŞ DEĞİLDİR):");
            System.out.println("Sebep: " + oneriler.get(0).getAciklama());
        }

        for (int i = 0; i < oneriler.size(); i++) {
            OneriSonucu o = oneriler.get(i);
            Etkinlik e = o.getEtkinlik();
            System.out.printf("%n%d. %s [%s]%n", i + 1, e.getAd(), e.getId());
            if (o.isKisisellestirilmisMi()) {
                System.out.printf("   %s | %.2f TL%n   %s%n", e.getKonum(), e.getKisiBasiMaliyet(), o);
                katilimService.oturumCakismasi(e).ifPresent(uyari -> System.out.println("   [UYARI] " + uyari));
            } else {
                System.out.printf("   Tür / Kategori   : %s | Tahmini maliyet: %.0f TL%n",
                        e.getKategori().getGorunenAd(), e.getKisiBasiMaliyet());
                System.out.println("   Durum            : Genel varsayılan fikir (henüz tarih/saat atanmamış)");
            }
        }

        if (kisisellestirilmisVar && oneriler.size() >= 2
                && girdi.evetHayirOku("Bu önerilerden oylama açmak ister misiniz?")) {
            try {
                oylamaMenu.oylamaAc(grupId, oneriler.stream().map(OneriSonucu::getEtkinlik).toList());
            } catch (OylamaException ex) {
                System.out.println("[!] " + ex.getMessage());
            }
        }
        if (!kisisellestirilmisVar && girdi.evetHayirOku("\nBu genel önerilerden birini seçip tarih/saat ile planlamak ister misiniz?")) {
            etkinlikMenu.sablondanEtkinlikPlanla(oneriler.stream().map(OneriSonucu::getEtkinlik).toList(), grupId);
        }
    }
}
