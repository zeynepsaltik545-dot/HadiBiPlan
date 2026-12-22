package com.hadibiplan.app.menu;

import com.hadibiplan.exception.GecersizButceException;
import com.hadibiplan.model.EtkinlikKategorisi;
import com.hadibiplan.model.GrupUyesi;
import com.hadibiplan.model.KatilimDurumu;
import com.hadibiplan.model.OylamaDurumu;
import com.hadibiplan.model.StandartUye;
import com.hadibiplan.repository.VeriYonetimi;
import com.hadibiplan.service.EtkinlikService;
import com.hadibiplan.service.GrupService;
import com.hadibiplan.service.MeydanOkumaService;
import com.hadibiplan.service.OylamaService;
import com.hadibiplan.util.GirdiYardimcisi;
import com.hadibiplan.util.TarihIslemleri;

import java.io.EOFException;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/** Oturumdaki üyenin özetini ve tercihlerini yönetir. */
public final class ProfilMenu {
    private final VeriYonetimi veri;
    private final GrupService grupService;
    private final EtkinlikService etkinlikService;
    private final OylamaService oylamaService;
    private final MeydanOkumaService meydanOkumaService;
    private final GirdiYardimcisi girdi;
    private final GirisMenu girisMenu;

    public ProfilMenu(VeriYonetimi veri, GrupService grupService, EtkinlikService etkinlikService,
            OylamaService oylamaService, MeydanOkumaService meydanOkumaService,
            GirdiYardimcisi girdi, GirisMenu girisMenu) {
        this.veri = veri;
        this.grupService = grupService;
        this.etkinlikService = etkinlikService;
        this.oylamaService = oylamaService;
        this.meydanOkumaService = meydanOkumaService;
        this.girdi = girdi;
        this.girisMenu = girisMenu;
    }

    /** Her menü dönüşünde geçerli hesabın planlarını ve bekleyen işlemlerini yeniler. */
    public void kisiselOzetGoster(GrupUyesi uye) {
        var grup = grupService.grupBul(uye.getGrupId());
        var simdi = LocalDateTime.now();
        Map<String, KatilimDurumu> yanitlar = new java.util.TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        for (var kayit : veri.getKatilimKayitlari()) {
            if (uye.getId().equalsIgnoreCase(kayit.getUyeId())) {
                yanitlar.put(kayit.getEtkinlikId(), kayit.getDurum());
            }
        }
        var planlar = etkinlikService.yaklasanEtkinlikleriGetir(simdi).stream()
                .filter(e -> e.getGrupId() == null || grup.getId().equalsIgnoreCase(e.getGrupId()))
                .filter(e -> yanitlar.get(e.getId()) != KatilimDurumu.KATILMIYOR)
                .toList();
        long bekleyen = planlar.stream().filter(e -> yanitlar.get(e.getId()) != KatilimDurumu.KATILIYOR).count();
        var butce = uye.getMaksButce() == null ? "Belirtilmedi" : String.format("%.2f TL", uye.getMaksButce());
        System.out.printf("Hoş geldin, %s!  |  %s  |  %s%n", uye.getAdSoyad(), uye.getId(), uye.getRolAdi());
        System.out.printf("Grubun: %s (%s)  |  Bütçen: %s%n", grup.getGrupAdi(), grup.getId(), butce);
        System.out.printf("Yaklaşan etkinlikler: %d  |  Yanıt bekleyenler: %d (8)%n", planlar.size(), bekleyen);
        System.out.printf("Oy bekleyen oylamalar: %d (7)  |  Grup ilerlemesi: %d/%d hafta (11)%n",
                bekleyenOylamaSayisi(uye, simdi), meydanOkumaService.tamamlananSayisi(grup.getId()),
                MeydanOkumaService.TOPLAM_HAFTA);
        if (planlar.isEmpty()) {
            System.out.println("Yaklaşan etkinliğin yok.");
        } else {
            var ilk = planlar.get(0);
            var durum = yanitlar.get(ilk.getId());
            System.out.printf("En yakın etkinlik: %s (%s) | %s | %s | %s%n", ilk.getAd(), ilk.getId(),
                    TarihIslemleri.tarihSaatFormatla(ilk.getBaslangicZamani()), ilk.getKonum(),
                    durum == null ? "Yanıt verilmedi" : durum.getGorunenAd());
        }
    }

    private long bekleyenOylamaSayisi(GrupUyesi uye, LocalDateTime simdi) {
        var acik = oylamaService.tumOylamalariGetir().stream()
                .filter(o -> uye.getGrupId().equalsIgnoreCase(o.getGrupId()))
                .filter(o -> o.getDurum() == OylamaDurumu.ACIK && o.getBitisTarihi().isAfter(simdi))
                .filter(o -> !o.getUyeOylari().containsKey(uye.getId())).toList();
        if (acik.isEmpty()) return 0;
        var uygun = new java.util.TreeSet<String>(String.CASE_INSENSITIVE_ORDER);
        for (var aday : oylamaService.uygunAdaylar(uye.getGrupId())) uygun.add(aday.getId());
        return acik.stream().filter(o -> o.getAdayEtkinlikIdleri().stream().anyMatch(uygun::contains)).count();
    }

    /** Üyenin ilgi, bütçe ve müsaitlik bilgilerini toplar. */
    public void uyeTercihDuzenle() throws EOFException {
        System.out.println("=== ÜYE TERCİHLERİNİ DÜZENLE ===");
        GrupUyesi uye = girisMenu.oturumGerekli();
        String grupId = uye.getGrupId();
        String uyeId = uye.getId();

        try {
            Double butce = uye.getMaksButce();
            if (girdi.evetHayirOku("Maksimum kişi başı bütçeyi güncellemek ister misiniz?")) {
                butce = girdi.ondalikliOku("Maksimum bütçe (TL, 0 - 100000): ", 0, 100000);
            }

            Set<EtkinlikKategorisi> ilgiler = uye.getIlgiAlanlari();
            if (girdi.evetHayirOku("İlgi alanlarını güncellemek ister misiniz?")) {
                System.out.println("  Kategoriler:");
                EtkinlikKategorisi[] tumKat = EtkinlikKategorisi.values();
                for (int i = 0; i < tumKat.length; i++) {
                    System.out.printf("   %d. %s (%s)%n", i + 1, tumKat[i].name(), tumKat[i].getGorunenAd());
                }
                String secimler = girdi.metinOku("Virgülle seçin (ör: 1,3,4): ");
                ilgiler = new HashSet<>();
                for (String parca : secimler.split(",")) {
                    try {
                        int no = Integer.parseInt(parca.trim());
                        if (no >= 1 && no <= tumKat.length) {
                            ilgiler.add(tumKat[no - 1]);
                        }
                    } catch (NumberFormatException ignored) {
                    }
                }
            }

            Set<DayOfWeek> gunler = uye.getMusaitGunler();
            if (girdi.evetHayirOku("Müsait günleri güncellemek ister misiniz?")) {
                String gunMetin = girdi.metinOku("Günler (ör: Cumartesi,Pazar,Cuma): ");
                gunler = new HashSet<>();
                for (String p : gunMetin.split(",")) {
                    DayOfWeek g = TarihIslemleri.gunCoz(p);
                    if (g != null) {
                        gunler.add(g);
                    }
                }
            }

            LocalTime bas = uye.getMusaitBaslangic();
            LocalTime bit = uye.getMusaitBitis();
            if (girdi.evetHayirOku("Müsait saat aralığını güncellemek ister misiniz?")) {
                bas = girdi.saatOku("Başlangıç saati");
                bit = girdi.saatOku("Bitiş saati");
            }

            String konum = girdi.metinOku("Konum tercihi [" + uye.getKonumTercihi()
                    + "] (boş bırakınca korunur, silmek için -): ");
            String bildirim = null;
            if (uye instanceof StandartUye s) {
                String durum = s.isHatirlatmaIstiyorMu() ? String.valueOf(s.getBildirimTercihi()) : "Kapalı";
                bildirim = girdi.metinOku("Hatırlatma [" + durum
                        + "] (K: konsol, S: yalnız kritik, 0: kapalı, boş: koru): ");
            }
            grupService.uyeTercihGuncelle(grupId, uyeId, butce, ilgiler, gunler, bas, bit,
                    konum.isBlank() ? null : "-".equals(konum.strip()) ? "" : konum, bildirim);
            System.out.println("[OK] Üye tercihleri güncellendi ve kaydedildi.");
        } catch (GecersizButceException | IllegalArgumentException e) {
            System.out.println("[HATA] " + e.getMessage());
        }
    }
}
