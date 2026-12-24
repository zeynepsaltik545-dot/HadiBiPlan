package com.hadibiplan.app.menu;

import com.hadibiplan.exception.GecersizButceException;
import com.hadibiplan.model.AcikHavaEtkinligi;
import com.hadibiplan.model.Etkinlik;
import com.hadibiplan.model.EtkinlikDurumu;
import com.hadibiplan.model.EtkinlikKategorisi;
import com.hadibiplan.model.KapaliMekanEtkinligi;
import com.hadibiplan.model.PiknikEtkinligi;
import com.hadibiplan.model.SinemaEtkinligi;
import com.hadibiplan.service.EtkinlikService;
import com.hadibiplan.service.GrupService;
import com.hadibiplan.service.HatirlatmaService;
import com.hadibiplan.util.GirdiYardimcisi;
import com.hadibiplan.util.KoleksiyonAraclari;
import com.hadibiplan.util.TarihIslemleri;

import java.io.EOFException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/** Etkinlik planlama, düzenleme, listeleme ve sıralama ekranlarını yönetir. */
public final class EtkinlikMenu {
    private final GrupService grupService;
    private final EtkinlikService etkinlikService;
    private final HatirlatmaService hatirlatmaService;
    private final GirdiYardimcisi girdi;
    private final GrupMenu grupMenu;

    public EtkinlikMenu(GrupService grupService, EtkinlikService etkinlikService,
            HatirlatmaService hatirlatmaService, GirdiYardimcisi girdi,
            GrupMenu grupMenu) {
        this.grupService = grupService;
        this.etkinlikService = etkinlikService;
        this.hatirlatmaService = hatirlatmaService;
        this.girdi = girdi;
        this.grupMenu = grupMenu;
    }

    /** Planları, geçmişi ve tarihsiz fikirleri ayrı listeler. */
    public void etkinlikleriGoruntule() throws EOFException {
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
    public void etkinlikIslemleri() throws EOFException {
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
            grupMenu.gruplariListele();
            grupId = girdi.metinOku("Bağlı grup ID (tüm gruplar için boş bırakın): ");
        }
        LocalDateTime bas = baslangicOku("Başlangıç zamanı");
        LocalDateTime bit = bitisOku("Bitiş zamanı", bas);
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
    void sablondanEtkinlikPlanla(List<Etkinlik> sablonlar, String grupId) throws EOFException {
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
            grupMenu.gruplariListele();
            grupId = girdi.metinOku("Hangi grup için planlansın (grup ID, opsiyonel): ");
        }
        LocalDateTime bas = baslangicOku("Planlanan başlangıç");
        LocalDateTime bit = bitisOku("Planlanan bitiş", bas);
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
                var bas = baslangicOku("Yeni başlangıç");
                e.setZamanAraligi(bas, bitisOku("Yeni bitiş", bas));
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
                if (ds == 1 && e.getDurum() != EtkinlikDurumu.PLANLANDI
                        && !e.getBaslangicZamani().isAfter(LocalDateTime.now())) {
                    System.out.println("[UYARI] Yeniden planlamak için ileri bir tarih giriniz.");
                    var bas = baslangicOku("Yeni başlangıç");
                    e.setZamanAraligi(bas, bitisOku("Yeni bitiş", bas));
                }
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

    private LocalDateTime baslangicOku(String istem) throws EOFException {
        while (true) {
            var bas = girdi.tarihSaatOku(istem);
            try {
                EtkinlikService.baslangiciDogrula(bas);
                return bas;
            } catch (IllegalArgumentException ex) {
                System.out.println("[UYARI] " + ex.getMessage() + " Lütfen tekrar giriniz.");
            }
        }
    }

    private LocalDateTime bitisOku(String istem, LocalDateTime bas) throws EOFException {
        while (true) {
            var bit = girdi.tarihSaatOku(istem);
            if (bit.isAfter(bas)) return bit;
            System.out.println("[UYARI] Bitiş zamanı başlangıçtan sonra olmalıdır. Lütfen tekrar giriniz.");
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

    /** Seçilen karşılaştırma ölçütünü listeye uygular. */
    public void etkinlikSiralamaEkrani() throws EOFException {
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
            String gId = grupMenu.gruplariListele() ? girdi.metinOku("Grup ID: ") : null;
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
    public void yaklasanEtkinliklerEkrani() {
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
}
