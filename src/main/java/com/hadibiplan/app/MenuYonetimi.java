package com.hadibiplan.app;

import java.io.EOFException;
import com.hadibiplan.exception.GecersizButceException;
import com.hadibiplan.exception.OylamaException;
import com.hadibiplan.model.AcikHavaEtkinligi;
import com.hadibiplan.model.ArkadasGrubu;
import com.hadibiplan.model.Etkinlik;
import com.hadibiplan.model.StandartUye;
import com.hadibiplan.model.EtkinlikDurumu;
import com.hadibiplan.model.EtkinlikKategorisi;
import com.hadibiplan.model.GrupUyesi;
import com.hadibiplan.model.Kullanici;
import com.hadibiplan.model.KapaliMekanEtkinligi;
import com.hadibiplan.model.KatilimDurumu;
import com.hadibiplan.model.KatilimKaydi;
import com.hadibiplan.model.OneriSonucu;
import com.hadibiplan.model.Oylama;
import com.hadibiplan.model.OylamaDurumu;
import com.hadibiplan.model.PiknikEtkinligi;
import com.hadibiplan.model.SinemaEtkinligi;
import com.hadibiplan.repository.VeriYonetimi;
import com.hadibiplan.service.EtkinlikService;
import com.hadibiplan.service.GrupService;
import com.hadibiplan.service.HatirlatmaService;
import com.hadibiplan.service.KatilimService;
import com.hadibiplan.service.MeydanOkumaService;
import com.hadibiplan.service.OylamaService;
import com.hadibiplan.util.GirdiYardimcisi;
import com.hadibiplan.util.KoleksiyonAraclari;
import com.hadibiplan.util.TarihIslemleri;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * HadiBiPlan konsol kullanıcı arayüzü ve menü yönlendirme sınıfı.
 */
public class MenuYonetimi {

    private final VeriYonetimi veri;
    private final GrupService grupService;
    private final EtkinlikService etkinlikService;
    private final OylamaService oylamaService;
    private final KatilimService katilimService;
    private final HatirlatmaService hatirlatmaService;
    private final MeydanOkumaService meydanOkumaService;
    private final GirdiYardimcisi girdi;

    /** İşlemlerde kullanılacak ortak servis ve veri bağımlılıklarını bağlar. */
    public MenuYonetimi(VeriYonetimi veri, GrupService grupService, EtkinlikService etkinlikService,
                        OylamaService oylamaService, KatilimService katilimService,
                        HatirlatmaService hatirlatmaService, MeydanOkumaService meydanOkumaService,
                        GirdiYardimcisi girdi) {
        this.veri = veri;
        this.grupService = grupService;
        this.etkinlikService = etkinlikService;
        this.oylamaService = oylamaService;
        this.katilimService = katilimService;
        this.hatirlatmaService = hatirlatmaService;
        this.meydanOkumaService = meydanOkumaService;
        this.girdi = girdi;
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
                case 1:
                    gruplariYonet();
                    break;
                case 2:
                    uyeleriYonet();
                    break;
                case 3:
                    uyeTercihDuzenle();
                    break;
                case 4:
                    etkinlikleriGoruntule();
                    break;
                case 5:
                    etkinlikIslemleri();
                    break;
                case 6:
                    oneriEkrani();
                    break;
                case 7:
                    oylamaYonet();
                    break;
                case 8:
                    katilimYonet();
                    break;
                case 9:
                    etkinlikSiralamaEkrani();
                    break;
                case 10:
                    yaklasanEtkinliklerEkrani();
                    break;
                case 11:
                    meydanOkumaEkrani();
                    break;
                case 13:
                    String hesap = girdi.metinOku("Üye ID (boş giriş oturumu kapatır): ");
                    grupService.cikisYap();
                    while (!hesap.isBlank()) {
                        char[] parola = parolaOku("Parola (boş giriş iptal): ");
                        try {
                            if (parola.length == 0) break;
                            grupService.girisYap(hesap, parola);
                            System.out.println("[OK] Giriş başarılı.");
                            break;
                        } catch (SecurityException ex) {
                            System.out.println("[GİRİŞ HATASI] Üye kimliği veya parola hatalı. "
                                    + "Parolayı tekrar girin ya da menüye dönmek için Enter'a basın.");
                        } finally {
                            java.util.Arrays.fill(parola, '\0');
                        }
                    }
                    break;
                case 12:
                    eszamanliTestEkrani();
                    break;
                case 0:
                    devam = false;
                    System.out.println("[BİLGİ] Veriler kaydediliyor ve hatırlatma servisi kapatılıyor...");
                    veri.tumVerileriKaydet();
                    hatirlatmaService.guvenliDurdur();
                    System.out.println("[OK] Tüm kayıtlar güvenle saklandı. HadiBiPlan'dan çıkılıyor. Görüşmek üzere!");
                    break;
                default:
                    System.out.println("[!] Geçersiz seçim.");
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

    /** Terminalde parolayı gizler. IDE konsolunda standart girdiyi kullanır. */
    private char[] parolaOku(String istem) throws EOFException {
        var terminal = System.console();
        if (terminal == null) return girdi.metinOku(istem + "(girdi görünür) ").toCharArray();
        var parola = terminal.readPassword("%s", istem);
        if (parola == null) throw new EOFException("Giriş akışı kapandı.");
        return parola;
    }

    /** Geçersiz girişte yalnızca ilgili iletişim alanını tekrar sorar. */
    private String iletisimOku(String istem, java.util.function.UnaryOperator<String> dogrula) throws EOFException {
        while (true) {
            String deger = girdi.metinOku(istem);
            if (deger.isBlank()) return "";
            try {
                return dogrula.apply(deger);
            } catch (IllegalArgumentException ex) {
                System.out.println("[GİRİŞ HATASI] " + ex.getMessage());
            }
        }
    }

    private GrupUyesi oturumGerekli() {
        var uye = grupService.oturumSahibi();
        if (uye == null) throw new SecurityException("Önce 13. menüden giriş yapın.");
        return uye;
    }

    /** Her menü dönüşünde geçerli hesabın planlarını ve bekleyen işlemlerini yeniler. */
    private void kisiselOzetGoster(GrupUyesi uye) {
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

    /** Seçeneklerin numaralarını ve çıkış komutunu yazdırır. */
    private void anaMenuyuGoster() {
        System.out.println();
        var hesap = grupService.oturumSahibi();
        if (hesap != null) kisiselOzetGoster(hesap);
        System.out.println("--------------------------- ANA MENÜ ---------------------------------");
        System.out.println("  1. Arkadaş Gruplarını Yönet");
        System.out.println("  2. Grup Üyelerini Yönet");
        System.out.println("  3. Üye Tercihlerini Düzenle");
        System.out.println("  4. Etkinlikleri Görüntüle (Planlı / Geçmiş / Varsayılan Öneriler)");
        System.out.println("  5. Etkinlik Ekle / Düzenle / Sil (ve Şablonu Planla)");
        System.out.println("  6. Gruba Özel Etkinlik Önerileri");
        System.out.println("  7. Etkinlik Oylaması ve Sonuçları");
        System.out.println("  8. Etkinlik Katılım Takibi");
        System.out.println("  9. Etkinlikleri Sırala");
        System.out.println(" 10. Yaklaşan Etkinlikler");
        System.out.println(" 11. 52 Haftalık Etkinlik Takibi");
        System.out.println(" 12. Eşzamanlı İşlem Testi");
        System.out.println(hesap == null ? " 13. Giriş yap | Misafir" : " 13. Hesap değiştir / oturumu kapat");
        System.out.println("  0. Programdan Çık");
        System.out.println("----------------------------------------------------------------------");
    }

    // ==================== 1. GRUPLAR ====================
    /** Grup oluşturma, değiştirme ve silme komutlarını yönlendirir. */
    private void gruplariYonet() throws EOFException {
        System.out.println("=== ARKADAŞ GRUPLARINI YÖNET ===");
        System.out.println("  1. Grupları Listele");
        System.out.println("  2. Yeni Grup Oluştur");
        System.out.println("  3. Grup Düzenle");
        System.out.println("  4. Grup Sil");
        System.out.println("  0. Geri");
        int secim = girdi.tamSayiOku("Seçim: ", 0, 4);
        switch (secim) {
            case 1:
                gruplariListele();
                break;
            case 2:
                String ad = girdi.zorunluMetinOku("Grup adı: ");
                String aciklama = girdi.metinOku("Grup açıklaması: ");
                String yoneticiAd = girdi.zorunluMetinOku("Grup yöneticisi ad soyad: ");
                char[] parola = parolaOku("Kurucu parolası (en az 10 karakter): ");
                ArkadasGrubu yeni;
                try {
                    yeni = grupService.grupOlustur(ad, aciklama, yoneticiAd, parola);
                } finally {
                    java.util.Arrays.fill(parola, '\0');
                }
                System.out.println("[OK] Grup oluşturuldu: " + yeni);
                break;
            case 3:
                if (gruplariListele()) {
                    String gId = girdi.zorunluMetinOku("Düzenlenecek grup ID: ");
                    String yeniAd = girdi.metinOku("Yeni ad (boş bırakılırsa değişmez): ");
                    String yeniAcik = girdi.metinOku("Yeni açıklama (boş bırakılırsa değişmez): ");
                    boolean ok = grupService.grupGuncelle(gId, yeniAd, yeniAcik.isEmpty() ? null : yeniAcik);
                    System.out.println(ok ? "[OK] Grup güncellendi." : "[!] Grup bulunamadı.");
                }
                break;
            case 4:
                if (gruplariListele()) {
                    String gId = girdi.zorunluMetinOku("Silinecek grup ID: ");
                    boolean ok = grupService.grupSil(gId);
                    System.out.println(ok ? "[OK] Grup silindi." : "[!] Grup bulunamadı.");
                }
                break;
            default:
                break;
        }
    }

    /** Grupları listeler ve seçim yapılabilecek kayıt olup olmadığını bildirir. */
    private boolean gruplariListele() {
        List<ArkadasGrubu> gruplar = grupService.tumGruplariGetir();
        if (gruplar.isEmpty()) {
            System.out.println("  (Henüz kayıtlı arkadaş grubu bulunmuyor.)");
            return false;
        }
        System.out.printf("  %-9s | %-22s | %-10s | %-12s | %s%n",
                "GRUP ID", "GRUP ADI", "ÜYE SAYISI", "OLUŞTURMA", "AÇIKLAMA");
        System.out.println("  -----------------------------------------------------------------------");
        for (ArkadasGrubu g : gruplar) {
            System.out.printf("  %-9s | %-22s | %-10d | %-12s | %s%n",
                    g.getGrupId(), g.getGrupAdi(), g.getUyeler().size(),
                    TarihIslemleri.tarihFormatla(g.getOlusturmaTarihi()), g.getAciklama());
        }
        return true;
    }

    // ==================== 2. ÜYELER ====================
    /** Seçilen grupta üye işlemlerini yürütür. */
    private void uyeleriYonet() throws EOFException {
        System.out.println("=== GRUP ÜYELERİNİ YÖNET ===");
        if (!gruplariListele()) {
            System.out.println("[!] Önce 1. menüden bir arkadaş grubu oluşturun.");
            return;
        }
        String grupId = girdi.zorunluMetinOku("İşlem yapılacak grup ID: ");
        ArkadasGrubu grup = grupService.grupBul(grupId);
        if (grup == null) {
            System.out.println("[!] Grup bulunamadı.");
            return;
        }
        System.out.println("  1. Üyeleri Listele");
        System.out.println("  2. Üye Ekle");
        System.out.println("  3. Üye Bilgilerini Güncelle");
        System.out.println("  4. Üye Sil");
        System.out.println("  0. Geri");
        int secim = girdi.tamSayiOku("Seçim: ", 0, 4);
        switch (secim) {
            case 1:
                uyeleriListele(grup.getGrupId());
                break;
            case 2:
                String ad = girdi.zorunluMetinOku("Üye ad soyad: ");
                String eposta = iletisimOku("E-posta (opsiyonel): ", Kullanici::epostaDogrula);
                String tel = iletisimOku("Telefon (opsiyonel): ", Kullanici::telefonDogrula);
                boolean yonetici = girdi.evetHayirOku("Yönetici yetkisi verilsin mi?");
                try {
                    grupService.uyeEklemeIzniDogrula(grup.getGrupId());
                    char[] parola = parolaOku("Yeni üyenin parolası (en az 10 karakter): ");
                    GrupUyesi yeni;
                    try {
                        yeni = grupService.uyeEkle(grup.getGrupId(), ad, eposta, tel, yonetici, parola);
                    } finally {
                        java.util.Arrays.fill(parola, '\0');
                    }
                    System.out.println("[OK] Üye eklendi: " + yeni.temelBilgiGetir());
                } catch (IllegalArgumentException e) {
                    System.out.println("[HATA] " + e.getMessage());
                }
                break;
            case 3:
                if (uyeleriListele(grup.getGrupId())) {
                    String guncelId = girdi.zorunluMetinOku("Güncellenecek üye ID: ");
                    String yeniAd = girdi.metinOku("Yeni ad soyad (boş=değişmez): ");
                    String yeniEposta = iletisimOku("Yeni e-posta (boş=değişmez): ", Kullanici::epostaDogrula);
                    String yeniTel = iletisimOku("Yeni telefon (boş=değişmez): ", Kullanici::telefonDogrula);
                    try {
                        boolean ok = grupService.uyeBilgiGuncelle(grup.getGrupId(), guncelId,
                                yeniAd, yeniEposta, yeniTel);
                        System.out.println(ok ? "[OK] Üye bilgileri güncellendi." : "[!] Üye bulunamadı.");
                    } catch (IllegalArgumentException e) {
                        System.out.println("[HATA] " + e.getMessage());
                    }
                }
                break;
            case 4:
                if (uyeleriListele(grup.getGrupId())) {
                    String uyeId = girdi.zorunluMetinOku("Silinecek üye ID: ");
                    boolean ok = grupService.uyeSil(grup.getGrupId(), uyeId);
                    System.out.println(ok ? "[OK] Üye gruptan silindi." : "[!] Üye bulunamadı.");
                }
                break;
            default:
                break;
        }
    }

    /** Üyeleri ad sırasıyla rol ve tercih bilgileriyle gösterir. */
    private boolean uyeleriListele(String grupId) {
        List<GrupUyesi> uyeler = grupService.grupUyeleriniGetir(grupId);
        if (uyeler.isEmpty()) {
            System.out.println("  (Bu grupta henüz üye bulunmuyor.)");
            return false;
        }
        java.util.Collections.sort(uyeler);
        for (GrupUyesi u : uyeler) {
            String butce = (u.getMaksButce() == null) ? "Belirtilmedi" : String.format("%.2f TL", u.getMaksButce());
            System.out.printf("  - %-8s | %-18s | %-15s | Bütçe: %-12s | %s%n",
                    u.getId(), u.getAdSoyad(), u.getRolAdi(), butce, grupService.uyeDetayliRolMetni(u));
            System.out.printf("             İlgi: %s | Müsait Gün: %s | Saat: %s-%s%n",
                    u.getIlgiAlanlari().isEmpty() ? "Girilmedi" : u.getIlgiAlanlari(),
                    u.getMusaitGunler().isEmpty() ? "Girilmedi" : u.getMusaitGunler(),
                    TarihIslemleri.saatFormatla(u.getMusaitBaslangic()),
                    TarihIslemleri.saatFormatla(u.getMusaitBitis()));
        }
        return true;
    }

    // ==================== 3. ÜYE TERCİHLERİ ====================
    /** Üyenin ilgi, bütçe ve müsaitlik bilgilerini toplar. */
    private void uyeTercihDuzenle() throws EOFException {
        System.out.println("=== ÜYE TERCİHLERİNİ DÜZENLE ===");
        GrupUyesi uye = oturumGerekli();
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

    // ==================== 4. ETKİNLİKLERİ GÖRÜNTÜLE ====================
    /** Planları, geçmişi ve tarihsiz fikirleri ayrı listeler. */
    private void etkinlikleriGoruntule() throws EOFException {
        System.out.println("=== ETKİNLİKLERİ GÖRÜNTÜLE ===");
        List<Etkinlik> planli = etkinlikService.planlanmisAktifEtkinlikleriGetir();
        List<Etkinlik> gecmis = etkinlikService.gecmisEtkinlikleriGetir();
        List<Etkinlik> sablonlar = etkinlikService.varsayilanSablonlariGetir();

        System.out.println("\n--- A) Planlanmış Etkinlikler ---");
        if (planli.isEmpty()) {
            System.out.println("  (Henüz planlanmış aktif bir etkinlik bulunmuyor.)");
        } else {
            KoleksiyonAraclari.etkinlikOzetiYazdir(etkinlikService.tariheGoreSirala(planli));
            System.out.printf("  Ortalama kişi başı maliyet: %.2f TL%n", KoleksiyonAraclari.ortalamaMaliyet(planli));
        }

        System.out.println("\n--- B) Geçmiş / Tamamlanmış Etkinlikler ---");
        if (gecmis.isEmpty()) {
            java.time.LocalDate birHaftaOnce = TarihIslemleri.gunCikar(java.time.LocalDate.now(), 7);
            System.out.println("  (Geçmiş etkinlik kaydı yok. Örnek tarih penceresi başlangıcı: "
                    + TarihIslemleri.tarihFormatla(birHaftaOnce) + ")");
        } else {
            KoleksiyonAraclari.etkinlikOzetiYazdir(gecmis);
        }

        System.out.println("\n--- C) Varsayılan Etkinlik Öneri Şablonları (Tarihsiz Genel Fikirler) ---");
        KoleksiyonAraclari.etkinlikOzetiYazdir(sablonlar);

        if (!planli.isEmpty() || !gecmis.isEmpty()) {
            String detayId = girdi.metinOku("\nAlt sınıf detayı görmek istediğiniz etkinlik ID (boş=geç): ");
            if (!detayId.isEmpty()) {
                Etkinlik secilen = etkinlikService.etkinlikBul(detayId);
                if (secilen != null) {
                    System.out.println("  " + etkinlikService.etkinlikAltSinifDetayi(secilen));
                } else {
                    System.out.println("  [!] Etkinlik bulunamadı.");
                }
            }
        }
    }

    // ==================== 5. ETKİNLİK EKLE / DÜZENLE / SİL ====================
    /** Etkinlik alt menüsündeki seçimi işler. */
    private void etkinlikIslemleri() throws EOFException {
        System.out.println("=== ETKİNLİK EKLE / DÜZENLE / SİL ===");
        System.out.println("  1. Yeni Etkinlik Oluştur");
        System.out.println("  2. Varsayılan Öneri Şablonunu Planlanmış Etkinliğe Dönüştür");
        System.out.println("  3. Etkinlik Düzenle");
        System.out.println("  4. Etkinlik Sil");
        System.out.println("  5. Gerçekleşmiş Etkinlikleri Geçmişe Taşı");
        System.out.println("  0. Geri");
        int secim = girdi.tamSayiOku("Seçim: ", 0, 5);
        switch (secim) {
            case 1:
                yeniEtkinlikOlustur();
                break;
            case 2:
                sablondanEtkinlikPlanla();
                break;
            case 3:
                etkinlikDuzenle();
                break;
            case 4:
                etkinlikSil();
                break;
            case 5:
                int sayi = etkinlikService.gecmisEtkinlikleriGuncelle(LocalDateTime.now());
                System.out.println("[OK] " + sayi + " etkinlik geçmiş kayıtlarına taşındı.");
                break;
            default:
                break;
        }
    }

    /** Etkinlik türüne göre ek alanları ister ve planı kaydeder. */
    private void yeniEtkinlikOlustur() throws EOFException {
        System.out.println("  Tür seçiniz:");
        System.out.println("   1. Açık Hava Etkinliği");
        System.out.println("   2. Piknik Etkinliği");
        System.out.println("   3. Kapalı Mekan Etkinliği");
        System.out.println("   4. Sinema Etkinliği");
        int tur = girdi.tamSayiOku("Tür (1-4): ", 1, 4);

        String id = etkinlikService.yeniEtkinlikIdUret();
        String ad = girdi.zorunluMetinOku("Etkinlik adı: ");
        String grupId = "";
        if (!grupService.tumGruplariGetir().isEmpty()) {
            gruplariListele();
            grupId = girdi.metinOku("Bağlı grup ID (tüm gruplar için boş bırakın): ");
        }
        LocalDateTime bas = girdi.tarihSaatOku("Başlangıç zamanı");
        LocalDateTime bit = girdi.tarihSaatOku("Bitiş zamanı");
        double maliyet = girdi.ondalikliOku("Kişi başı tahmini maliyet (TL): ", 0, 50000);
        String konum = girdi.zorunluMetinOku("Konum: ");
        byte kontenjan = (byte) girdi.tamSayiOku("Kontenjan (1-120): ", 1, 120);
        String aciklama = girdi.metinOku("Açıklama: ");

        try {
            Etkinlik yeni;
            if (tur == 1) {
                EtkinlikKategorisi kat = kategoriSec();
                String hava = girdi.metinOku("Uygun hava koşulu: ");
                boolean yedek = girdi.evetHayirOku("Yağmur yedek planı var mı?");
                yeni = new AcikHavaEtkinligi(id, ad, kat, bas, bit, maliyet, konum, kontenjan,
                        EtkinlikDurumu.PLANLANDI, false, grupId, aciklama, hava, yedek, "Standart", "Açık alan");
            } else if (tur == 2) {
                yeni = new PiknikEtkinligi(id, ad, bas, bit, maliyet, konum, kontenjan,
                        EtkinlikDurumu.PLANLANDI, false, grupId, aciklama);
            } else if (tur == 3) {
                EtkinlikKategorisi kat = kategoriSec();
                String mekan = girdi.metinOku("Mekan adı: ");
                boolean rez = girdi.evetHayirOku("Rezervasyon gerekli mi?");
                yeni = new KapaliMekanEtkinligi(id, ad, kat, bas, bit, maliyet, konum, kontenjan,
                        EtkinlikDurumu.PLANLANDI, false, grupId, aciklama, mekan, rez, true, "Toplu taşıma");
            } else {
                String film = girdi.zorunluMetinOku("Film adı: ");
                int salon = girdi.tamSayiOku("Salon no (1-50): ", 1, 50);
                short sure = (short) girdi.tamSayiOku("Film süresi (dk, 30-360): ", 30, 360);
                String format = girdi.metinOku("Format (2D/3D/IMAX): ");
                yeni = new SinemaEtkinligi(id, ad, bas, bit, maliyet, konum, kontenjan,
                        EtkinlikDurumu.PLANLANDI, false, grupId, aciklama,
                        konum, true, true, "Merkezi", film, salon, sure, format);
            }
            etkinlikService.etkinlikEkle(yeni);
            System.out.println("[OK] Etkinlik oluşturuldu: " + yeni);
        } catch (GecersizButceException | IllegalArgumentException e) {
            System.out.println("[HATA] " + e.getMessage());
        }
    }

    /** Seçilen şablonu koruyarak tarihli bir plan oluşturur. */
    private void sablondanEtkinlikPlanla() throws EOFException {
        sablondanEtkinlikPlanla(etkinlikService.varsayilanSablonlariGetir(), null);
    }

    /** Seçilen şablonu koruyarak tarihli bir plan oluşturur. */
    private void sablondanEtkinlikPlanla(List<Etkinlik> sablonlar, String grupId) throws EOFException {
        System.out.println("--- Varsayılan Öneri Şablonları ---");
        for (int i = 0; i < sablonlar.size(); i++) {
            Etkinlik s = sablonlar.get(i);
            System.out.printf("  %d. [%s] %s (%s | Tahmini: %.0f TL)%n",
                    i + 1, s.getId(), s.getAd(), s.getKategori().getGorunenAd(), s.getKisiBasiMaliyet());
        }
        int secim = girdi.tamSayiOku("Planlamak istediğiniz şablon no (0=iptal): ", 0, sablonlar.size());
        if (secim == 0) {
            return;
        }
        Etkinlik secilen = sablonlar.get(secim - 1);
        if (grupId == null && !grupService.tumGruplariGetir().isEmpty()) {
            gruplariListele();
            grupId = girdi.metinOku("Hangi grup için planlansın (grup ID, opsiyonel): ");
        }
        LocalDateTime bas = girdi.tarihSaatOku("Planlanan başlangıç");
        LocalDateTime bit = girdi.tarihSaatOku("Planlanan bitiş");
        double maliyet = girdi.ondalikliOku(
                String.format("Kişi başı maliyet (varsayılan %.0f TL): ", secilen.getKisiBasiMaliyet()), 0, 50000);
        String konum = girdi.metinOku("Konum (boş bırakılırsa: " + secilen.getKonum() + "): ");
        if (konum.isEmpty()) {
            konum = secilen.getKonum();
        }
        byte kontenjan = (byte) girdi.tamSayiOku("Kontenjan (1-120): ", 1, 120);

        try {
            Etkinlik yeni = etkinlikService.sablondanPlanliEtkinlikOlustur(
                    secilen.getId(), grupId, bas, bit, maliyet, konum, kontenjan);
            System.out.println("[OK] Varsayılan öneri gerçek planlanmış etkinliğe dönüştürüldü!");
            System.out.println("     " + yeni);
        } catch (IllegalArgumentException | GecersizButceException e) {
            System.out.println("[HATA] " + e.getMessage());
        }
    }

    /** Değişiklikleri bir kopyada toplar ve doğrulamadan sonra kaydeder. */
    private void etkinlikDuzenle() throws EOFException {
        List<Etkinlik> gercekler = etkinlikService.planlanmisVeGecmisEtkinlikleriGetir();
        if (gercekler.isEmpty()) {
            System.out.println("  (Düzenlenebilecek planlanmış etkinlik yok.)");
            return;
        }
        KoleksiyonAraclari.etkinlikOzetiYazdir(gercekler);
        String id = girdi.zorunluMetinOku("Düzenlenecek etkinlik ID: ");
        Etkinlik e = etkinlikService.etkinlikBul(id);
        if (e == null || e.isSablonMu()) {
            System.out.println("[!] Geçerli bir planlanmış etkinlik bulunamadı.");
            return;
        }
        try {
            e = etkinlikService.duzenlemeKopyasi(id);
            String yeniAd = girdi.metinOku("Yeni ad (boş=değişmez): ");
            if (!yeniAd.isEmpty()) {
                e.setAd(yeniAd);
            }
            if (girdi.evetHayirOku("Maliyet güncellensin mi?")) {
                e.setKisiBasiMaliyet(girdi.ondalikliOku("Yeni maliyet (TL): ", 0, 50000));
            }
            if (girdi.evetHayirOku("Tarih ve saat güncellensin mi?")) {
                e.setZamanAraligi(girdi.tarihSaatOku("Yeni başlangıç"), girdi.tarihSaatOku("Yeni bitiş"));
                e.setHatirlatildi(false);
            }
            String yeniKonum = girdi.metinOku("Yeni konum (boş=değişmez): ");
            if (!yeniKonum.isEmpty()) {
                e.setKonum(yeniKonum);
            }
            if (girdi.evetHayirOku("Kontenjan güncellensin mi?")) {
                e.setKontenjan((byte) girdi.tamSayiOku("Yeni kontenjan (1-120): ", 1, 120));
            }
            String yeniAciklama = girdi.metinOku("Yeni açıklama (boş=değişmez): ");
            if (!yeniAciklama.isEmpty()) {
                e.setAciklama(yeniAciklama);
            }
            if (girdi.evetHayirOku("Etkinlik durumu değiştirilsin mi? (PLANLANDI/TAMAMLANDI/IPTAL)")) {
                System.out.println("  1. PLANLANDI  2. TAMAMLANDI  3. IPTAL");
                int ds = girdi.tamSayiOku("Durum (1-3): ", 1, 3);
                e.setDurum(ds == 1 ? EtkinlikDurumu.PLANLANDI : (ds == 2 ? EtkinlikDurumu.TAMAMLANDI : EtkinlikDurumu.IPTAL));
            }
            // Alt sınıfa özel alanları güncelleme (instanceof + downcasting)
            if (e instanceof PiknikEtkinligi) {
                PiknikEtkinligi p = (PiknikEtkinligi) e;
                String yeniSepet = girdi.metinOku("Piknik sepeti notu (boş=değişmez): ");
                if (!yeniSepet.isEmpty()) {
                    p.setPiknikSepetiNotu(yeniSepet);
                }
            } else if (e instanceof SinemaEtkinligi) {
                SinemaEtkinligi s = (SinemaEtkinligi) e;
                String yeniFilm = girdi.metinOku("Yeni film adı (boş=değişmez): ");
                if (!yeniFilm.isEmpty()) {
                    s.setFilmAdi(yeniFilm);
                }
                if (girdi.evetHayirOku("Salon numarası değişsin mi?")) {
                    s.setSalonNo(girdi.tamSayiOku("Salon no (1-50): ", 1, 50));
                }
            } else if (e instanceof AcikHavaEtkinligi) {
                AcikHavaEtkinligi a = (AcikHavaEtkinligi) e;
                String yeniHava = girdi.metinOku("Hava koşulu notu (boş=değişmez): ");
                if (!yeniHava.isEmpty()) {
                    a.setHavaDurumuKosulu(yeniHava);
                }
            } else if (e instanceof KapaliMekanEtkinligi) {
                KapaliMekanEtkinligi k = (KapaliMekanEtkinligi) e;
                String yeniMekan = girdi.metinOku("Mekan adı (boş=değişmez): ");
                if (!yeniMekan.isEmpty()) {
                    k.setMekanAdi(yeniMekan);
                }
            }
            etkinlikService.etkinlikGuncelle(e);
            System.out.println("[OK] Etkinlik güncellendi: " + e);
        } catch (GecersizButceException | IllegalArgumentException ex) {
            System.out.println("[HATA] " + ex.getMessage());
        }
    }

    /** İlişkili kayıtları koruyarak silmeyi dener. */
    private void etkinlikSil() throws EOFException {
        List<Etkinlik> gercekler = etkinlikService.planlanmisVeGecmisEtkinlikleriGetir();
        if (gercekler.isEmpty()) {
            System.out.println("  (Silinecek planlanmış etkinlik yok.)");
            return;
        }
        KoleksiyonAraclari.etkinlikOzetiYazdir(gercekler);
        String id = girdi.zorunluMetinOku("Silinecek etkinlik ID: ");
        boolean ok = etkinlikService.etkinlikSil(id);
        System.out.println(ok ? "[OK] Etkinlik silindi." : "[!] Etkinlik bulunamadı, şablon veya katılım/oylama kaydı var.");
    }

    /** Numaralı listeden seçilen kategoriyi döndürür. */
    private EtkinlikKategorisi kategoriSec() throws EOFException {
        EtkinlikKategorisi[] liste = EtkinlikKategorisi.values();
        for (int i = 0; i < liste.length; i++) {
            System.out.printf("   %d. %s (%s)%n", i + 1, liste[i].name(), liste[i].getGorunenAd());
        }
        int no = girdi.tamSayiOku("Kategori no: ", 1, liste.length);
        return liste[no - 1];
    }

    // ==================== 6. AKILLI ÖNERİLER ====================
    /** Gruba uygun planları veya genel şablonları gösterir. */
    private void oneriEkrani() throws EOFException {
        System.out.println("=== GRUBA ÖZEL ETKİNLİK ÖNERİLERİ ===");
        String grupId = null;
        if (gruplariListele()) {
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
                oylamaAc(grupId, oneriler.stream().map(OneriSonucu::getEtkinlik).toList());
            } catch (OylamaException ex) {
                System.out.println("[!] " + ex.getMessage());
            }
        }
        if (!kisisellestirilmisVar && girdi.evetHayirOku("\nBu genel önerilerden birini seçip tarih/saat ile planlamak ister misiniz?")) {
            sablondanEtkinlikPlanla(oneriler.stream().map(OneriSonucu::getEtkinlik).toList(), grupId);
        }
    }

    /** İki ekrandan seçilen planları servis doğrulamasıyla oylamaya sunar. */
    private void oylamaAc(String grupId, List<Etkinlik> adaylar) throws EOFException, OylamaException {
        String baslik = girdi.zorunluMetinOku("Oylama başlığı: ");
        java.time.LocalDate onerilenBitis = TarihIslemleri.gunEkle(java.time.LocalDate.now(), 3);
        System.out.println("  (Önerilen bitiş tarihi: " + TarihIslemleri.tarihFormatla(onerilenBitis) + " 23:59)");
        LocalDateTime bitis = girdi.tarihSaatOku("Oylama bitiş tarihi");
        boolean oyDegistirme = girdi.evetHayirOku("Üyelerin sonradan oyunu değiştirmesine izin verilsin mi?");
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
        Oylama yeni = oylamaService.oylamaOlustur(grupId, baslik, bitis, secilenIdler, oyDegistirme);
        System.out.println("[OK] Oylama başlatıldı: " + yeni);
    }

    // ==================== 7. OYLAMA ====================
    /** Aday seçimi, oy verme ve sonuçlandırmayı yönetir. */
    private void oylamaYonet() throws EOFException {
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
                    if (!gruplariListele()) {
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
                    var oyVeren = oturumGerekli();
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

    // ==================== 8. KATILIM ====================
    /** Katılım durumunu günceller veya etkinliğin özetini gösterir. */
    private void katilimYonet() throws EOFException {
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
            String uId = oturumGerekli().getId();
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

    // ==================== 9. SIRALAMA ====================
    /** Seçilen karşılaştırma ölçütünü listeye uygular. */
    private void etkinlikSiralamaEkrani() throws EOFException {
        System.out.println("=== ETKİNLİKLERİ SIRALA ===");
        List<Etkinlik> liste = etkinlikService.planlanmisVeGecmisEtkinlikleriGetir();
        if (liste.isEmpty()) {
            System.out.println("  (Sıralanacak planlanmış etkinlik bulunmuyor.)");
            return;
        }
        System.out.println("  1. Başlangıç Tarihine Göre (Comparable - Doğal Sıralama)");
        System.out.println("  2. Kişi Başı Bütçeye Göre (ButceComparator)");
        System.out.println("  3. Grup Öneri Uyumuna Göre (UyumComparator)");
        System.out.println("  4. Etkinlik Adına Göre (Anonymous Inner Class Comparator)");
        int secim = girdi.tamSayiOku("Seçim (1-4): ", 1, 4);
        List<Etkinlik> sirali;
        if (secim == 1) {
            sirali = etkinlikService.tariheGoreSirala(liste);
        } else if (secim == 2) {
            sirali = etkinlikService.butceyeGoreSirala(liste);
        } else if (secim == 3) {
            String gId = gruplariListele() ? girdi.metinOku("Grup ID: ") : null;
            Map<String, Double> uyumHaritasi = etkinlikService.uyumHaritasiHesapla(gId, liste);
            sirali = etkinlikService.uyumaGoreSirala(gId, liste);
            for (int i = 0; i < sirali.size(); i++) {
                Etkinlik e = sirali.get(i);
                System.out.printf("  %2d. [Uyum: %%%.1f] %s%n",
                        i + 1, uyumHaritasi.getOrDefault(e.getId(), 0.0), e);
            }
            return;
        } else {
            sirali = etkinlikService.adaGoreSirala(liste);
        }
        KoleksiyonAraclari.etkinlikOzetiYazdir(sirali);
    }

    // ==================== 10. YAKLAŞAN ETKİNLİKLER ====================
    /** Gelecek planları ve yeni hatırlatmaları listeler. */
    private void yaklasanEtkinliklerEkrani() {
        System.out.println("=== YAKLAŞAN ETKİNLİKLER ===");
        List<Etkinlik> yaklasan = etkinlikService.yaklasanEtkinlikleriGetir(LocalDateTime.now());
        if (yaklasan.isEmpty()) {
            System.out.println("  (Şu anda yaklaşan planlanmış bir etkinlik yok.)");
        } else {
            KoleksiyonAraclari.etkinlikOzetiYazdir(yaklasan);
        }
        System.out.println("  Arka plan hatırlatma thread durumu: " + (hatirlatmaService.calisiyorMu() ? "Aktif" : "Pasif"));
        List<String> uyarilar = hatirlatmaService.yaklasanlariKontrolEt(LocalDateTime.now());
        for (String u : uyarilar) {
            System.out.println("  >> " + u);
        }
    }

    // ==================== 11. 52 HAFTALIK TAKİP ====================
    /** Hafta işaretleme ve grup ilerlemesi ekranını yönetir. */
    private void meydanOkumaEkrani() throws EOFException {
        System.out.println("=== 52 HAFTALIK ETKİNLİK VE MEYDAN OKUMA TAKİBİ ===");
        if (!gruplariListele()) {
            System.out.println("[!] Önce bir arkadaş grubu oluşturunuz.");
            return;
        }
        String grupId = girdi.zorunluMetinOku("Grup ID: ");
        if (grupService.grupBul(grupId) == null) {
            System.out.println("[!] Grup bulunamadı.");
            return;
        }
        System.out.println("  1. 52 Haftalık Durumu ve İlerlemeyi Gör");
        System.out.println("  2. Bir Haftayı Tamamlandı / Tamamlanmadı İşaretle");
        System.out.println("  3. Tüm Grupların 2B İlerleme Matrisini Gör");
        int secim = girdi.tamSayiOku("Seçim (1-3): ", 1, 3);
        if (secim == 1) {
            boolean[] durum = meydanOkumaService.grupDurumunuGetir(grupId);
            var haftalar = meydanOkumaService.getHaftalar();
            for (int i = 0; i < haftalar.length; i++) {
                char isaret = durum[i] ? 'X' : ' ';
                System.out.printf("  [%c] %s%n", isaret, haftalar[i]);
            }
            System.out.printf("%n  Tamamlanan: %d / 52 (%%%.1f)%n",
                    meydanOkumaService.tamamlananSayisi(grupId),
                    meydanOkumaService.ilerlemeYuzdesi(grupId));
        } else if (secim == 2) {
            int hafta = girdi.tamSayiOku("Hafta numarası (1-52): ", 1, 52);
            boolean tamam = girdi.evetHayirOku("Bu hafta tamamlandı olarak işaretlensin mi?");
            meydanOkumaService.haftaDurumuGuncelle(grupId, hafta, tamam);
            System.out.printf("[OK] Hafta %d güncellendi. Güncel ilerleme: %%%.1f%n",
                    hafta, meydanOkumaService.ilerlemeYuzdesi(grupId));
        } else {
            List<ArkadasGrubu> gruplar = grupService.tumGruplariGetir();
            boolean[][] matris = meydanOkumaService.tumGruplarMatrisiOlustur(gruplar);
            for (int g = 0; g < gruplar.size(); g++) {
                StringBuilder satir = new StringBuilder();
                for (int h = 0; h < 52; h++) {
                    satir.append(matris[g][h] ? '■' : '·');
                    if ((h + 1) % 13 == 0 && h < 51) {
                        satir.append(' ');
                    }
                }
                System.out.printf("  %-9s : %s (%%%.1f)%n",
                        gruplar.get(g).getGrupId(), satir,
                        meydanOkumaService.ilerlemeYuzdesi(gruplar.get(g).getGrupId()));
            }
        }
    }

    // ==================== 12. EŞZAMANLI TEST ====================
    /** İki iş parçacığının yarışını gerçek oylamalara dokunmadan gösterir. */
    private void eszamanliTestEkrani() {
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
