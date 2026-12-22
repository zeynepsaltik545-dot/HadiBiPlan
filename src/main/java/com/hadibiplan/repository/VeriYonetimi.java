package com.hadibiplan.repository;

import com.hadibiplan.model.AcikHavaEtkinligi;
import com.hadibiplan.model.ArkadasGrubu;
import com.hadibiplan.model.Etkinlik;
import com.hadibiplan.model.EtkinlikDurumu;
import com.hadibiplan.model.EtkinlikKategorisi;
import com.hadibiplan.model.GrupUyesi;
import com.hadibiplan.model.Kullanici;
import com.hadibiplan.model.GrupYoneticisi;
import com.hadibiplan.model.KapaliMekanEtkinligi;
import com.hadibiplan.model.KatilimDurumu;
import com.hadibiplan.model.KatilimKaydi;
import com.hadibiplan.model.Oylama;
import com.hadibiplan.model.OylamaDurumu;
import com.hadibiplan.model.PiknikEtkinligi;
import com.hadibiplan.model.SinemaEtkinligi;
import com.hadibiplan.model.StandartUye;
import com.hadibiplan.util.DosyaIslemleri;
import com.hadibiplan.util.TarihIslemleri;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * Uygulamanın tek merkezi veri yönetim noktası (Singleton tasarım deseni).
 *
 * Neden Singleton?
 * - Tüm servislerin ve arka planda çalışan HatirlatmaThread'in aynı güncel veri
 *   havuzu üzerinde çalışmasını garanti eder.
 * - Dosya yazma/okuma işlemlerinin tek noktadan tutarlı biçimde yürütülmesini sağlar.
 */
public final class VeriYonetimi {

    public static final String DOSYA_GRUPLAR = "groups.txt";
    public static final String DOSYA_UYELER = "members.txt";
    public static final String DOSYA_ETKINLIKLER = "events.txt";
    public static final String DOSYA_OYLAMALAR = "votes.txt";
    public static final String DOSYA_KATILIM = "attendance.txt";
    public static final String DOSYA_MEYDAN_OKUMA = "challenge_progress.txt";

    public static final String UYGULAMA_BASLIGI;
    public static final String SLOGAN;
    private static int toplamKayitSayisi;
    /** İlk erişimde JVM sınıf başlatma güvencesiyle tek veri deposunu oluşturur. */
    private static final class TekOrnek {
        private static final VeriYonetimi INSTANCE = new VeriYonetimi();
    }

    // static blok gereksinimi: uygulama sabitleri ve başlangıç sayacı hazırlanır
    static {
        UYGULAMA_BASLIGI = "HadiBiPlan - Arkadaş Grupları İçin Akıllı Etkinlik Planlama ve Takip Sistemi";
        SLOGAN = "Birlikte planla, birlikte keşfet, birlikte anı biriktir.";
        toplamKayitSayisi = 0;
    }

    private String veriDizini;
    private final Map<String, ArkadasGrubu> gruplar;
    private final EtkinlikDeposu<Etkinlik> etkinlikDeposu;
    private final Map<String, Oylama> oylamalar;
    private final List<KatilimKaydi> katilimKayitlari;
    private final Map<String, boolean[]> haftalikIlerleme;
    private final List<String> yuklemeUyarilari;

    /** Yalnızca tek örneğin kullanacağı kayıt koleksiyonlarını hazırlar. */
    private VeriYonetimi() {
        this.veriDizini = DosyaIslemleri.VARSAYILAN_VERI_DIZINI;
        this.gruplar = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        this.etkinlikDeposu = new EtkinlikDeposu<>();
        this.oylamalar = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        this.katilimKayitlari = new LinkedList<>();
        this.haftalikIlerleme = new HashMap<>();
        this.yuklemeUyarilari = new ArrayList<>();
    }

    /** Tüm servislerin paylaştığı tek veri yöneticisini verir. */
    public static VeriYonetimi getInstance() {
        return TekOrnek.INSTANCE;
    }

    /** Ortak depodaki kayıtları yeniden sayarak güncel toplamı verir. */
    public static int getToplamKayitSayisi() {
        VeriYonetimi veri = getInstance();
        synchronized (veri) {
            veri.sayaciGuncelle();
            return toplamKayitSayisi;
        }
    }

    /**
     * Test veya özel klasör kullanımı için veri dizinini değiştirir.
     */
    public synchronized void veriDizininiAyarla(String yeniDizin) {
        if (yeniDizin != null && !yeniDizin.trim().isEmpty()) {
            this.veriDizini = yeniDizin.trim();
        }
    }

    /** Öneki ve sıra numarasını ETK-001 gibi sabit biçimli kayıt kimliğine dönüştürür. */
    public String yeniIdUret(String onek, int siraNo) {
        return String.format(java.util.Locale.ROOT, "%s-%03d", onek, siraNo);
    }

    /** Diskteki dosyaları değiştirmeden bellek durumunu sıfırlar. */
    public synchronized void bellegiTemizle() {
        gruplar.clear();
        etkinlikDeposu.temizle();
        oylamalar.clear();
        katilimKayitlari.clear();
        haftalikIlerleme.clear();
        yuklemeUyarilari.clear();
        toplamKayitSayisi = 0;
    }

    /**
     * Tüm dosyalardan verileri yükler; bozuk satırları program çökmeden atlar.
     * Varsayılan 4 etkinlik öneri şablonunu idempotent biçimde ekler.
     */
    public synchronized void verileriYukle() {
        topluKayit().kurtar();
        var grupSatirlari = DosyaIslemleri.scannerIleOku(veriDizini, DOSYA_GRUPLAR);
        var uyeSatirlari = DosyaIslemleri.bufferedReaderIleOku(veriDizini, DOSYA_UYELER);
        var etkinlikSatirlari = DosyaIslemleri.bufferedReaderIleOku(veriDizini, DOSYA_ETKINLIKLER);
        var oySatirlari = DosyaIslemleri.bufferedReaderIleOku(veriDizini, DOSYA_OYLAMALAR);
        var katilimSatirlari = DosyaIslemleri.bufferedReaderIleOku(veriDizini, DOSYA_KATILIM);
        var haftaSatirlari = DosyaIslemleri.scannerIleOku(veriDizini, DOSYA_MEYDAN_OKUMA);
        bellegiTemizle();
        gruplariYukle(grupSatirlari);
        uyeleriYukle(uyeSatirlari);
        etkinlikleriYukle(etkinlikSatirlari);
        int once = etkinlikDeposu.boyut();
        varsayilanSablonlariHazirla();
        if (once != etkinlikDeposu.boyut() && yuklemeUyarilari.isEmpty()) etkinlikleriKaydet();
        oylamalariYukle(oySatirlari);
        katilimlariYukle(katilimSatirlari);
        meydanOkumalariYukle(haftaSatirlari);
        if (!yuklemeUyarilari.isEmpty()) bozukDosyalariYedekle();
        sayaciGuncelle();
    }

    /**
     * Tüm verileri data klasöründeki ilgili metin dosyalarına kaydeder.
     */
    public synchronized void tumVerileriKaydet() {
        geriAlmaliKaydet(() -> {
            topluKayit().kaydet(() -> {
                gruplariKaydet();
                uyeleriKaydet();
                etkinlikleriKaydet();
                oylamalariKaydet();
                katilimlariKaydet();
                meydanOkumalariKaydet();
            });
            sayaciGuncelle();
        }, this::verileriYukle);
    }

    /** Yazma başarısızsa kilidi bırakmadan işlemi geri alır ve asıl hatayı korur. */
    public synchronized void geriAlmaliKaydet(Runnable islem, Runnable geriAl) {
        try {
            islem.run();
        } catch (RuntimeException hata) {
            try {
                geriAl.run();
            } catch (RuntimeException kurtarma) {
                hata.addSuppressed(kurtarma);
                throw new IllegalStateException("Kurtarma tamamlanamadı. Veri dizinini kontrol edin.", hata);
            }
            throw hata;
        }
    }

    /** Yedek içindeki dosya sırasını yükleme ve yazma için sabit tutar. */
    private TopluKayit topluKayit() {
        return new TopluKayit(veriDizini, List.of(DOSYA_GRUPLAR, DOSYA_UYELER, DOSYA_ETKINLIKLER,
                DOSYA_OYLAMALAR, DOSYA_KATILIM, DOSYA_MEYDAN_OKUMA));
    }

    /** Satır hatası görülen dosyaların özgün kopyalarını saklar. */
    private void bozukDosyalariYedekle() {
        var dizin = java.nio.file.Path.of(veriDizini);
        for (String ad : List.of(DOSYA_GRUPLAR, DOSYA_UYELER, DOSYA_ETKINLIKLER,
                DOSYA_OYLAMALAR, DOSYA_KATILIM, DOSYA_MEYDAN_OKUMA)) {
            if (yuklemeUyarilari.stream().noneMatch(u -> u.startsWith(ad + " "))) continue;
            try {
                var yedek = dizin.resolve(ad + "." + java.util.UUID.randomUUID() + ".bak");
                java.nio.file.Files.copy(dizin.resolve(ad), yedek);
                yuklemeUyarilari.add("Özgün dosya yedeklendi: " + yedek.getFileName());
            } catch (java.io.IOException ex) {
                throw new java.io.UncheckedIOException("Yedek oluşturulamadı: " + ad, ex);
            }
        }
    }

    /** Grup, üye, etkinlik, oy oturumu ve katılım sayılarını toplar. */
    private void sayaciGuncelle() {
        int uyeToplam = 0;
        for (List<GrupUyesi> liste : getGrupUyeleriMap().values()) {
            uyeToplam += liste.size();
        }
        toplamKayitSayisi = gruplar.size() + uyeToplam + etkinlikDeposu.boyut()
                + oylamalar.size() + katilimKayitlari.size();
    }

    /**
     * 4 zorunlu varsayılan etkinlik öneri şablonunu yalnızca eksikse ekler.
     * Program her açıldığında tekrarlanan kayıt oluşturmaz.
     */
    private void varsayilanSablonlariHazirla() {
        sablonYoksaEkle(new KapaliMekanEtkinligi(
                "TPL-KAFE", "Kafeye çıkmak", EtkinlikKategorisi.KAFE,
                null, null, 120.0, "Şehir merkezi / kampüs çevresi kafe", (byte) 10,
                EtkinlikDurumu.SABLON, true, null,
                "Kahve eşliğinde sohbet edip haftayı değerlendirmek için genel öneri.",
                "Tercih Edilen Kafe", false, true, "Yürüyüş veya toplu taşıma"));

        sablonYoksaEkle(new AcikHavaEtkinligi(
                "TPL-KAMPUS", "Kampüste dolaşmak", EtkinlikKategorisi.KAMPUS,
                null, null, 0.0, "Üniversite kampüsü", (byte) 15,
                EtkinlikDurumu.SABLON, true, null,
                "Ücretsiz, rahat ve spontane bir yürüyüş ve kampüs keşif önerisi.",
                "Açık / Hafif Serin", true, "Rahat yürüyüş ayakkabısı", "Yürüyüş yolu"));

        sablonYoksaEkle(new KapaliMekanEtkinligi(
                "TPL-OYUN", "Birlikte kutu oyunu oynamak", EtkinlikKategorisi.OYUN,
                null, null, 50.0, "Oyun kafesi veya ev ortamı", (byte) 8,
                EtkinlikDurumu.SABLON, true, null,
                "Ekipçe eğlenceli masa/kutu oyunları oynayarak sosyalleşme önerisi.",
                "Oyun Alanı / Masa", false, true, "Merkezi ulaşım"));

        sablonYoksaEkle(new PiknikEtkinligi(
                "TPL-PIKNIK", "Parkta piknik yapmak", null, null, 80.0,
                "Şehir parkı / yeşil alan", (byte) 20, EtkinlikDurumu.SABLON, true, null,
                "Açık havada hafif atıştırmalıklarla keyifli bir park buluşması önerisi.",
                "Güneşli / Parçalı Bulutlu", true, "Piknik örtüsü, termos, su", "Çim alan",
                true, false, "Sandviç, meyve, kuruyemiş", (short) 180));
    }

    /** Kimliği veya adı kayıtlı şablonların tekrarını önler. */
    private void sablonYoksaEkle(Etkinlik aday) {
        if (etkinlikDeposu.idIleBul(aday.getId()) != null) {
            return;
        }
        boolean ayniAdVar = false;
        for (Etkinlik mevcut : etkinlikDeposu.tumunuGetir()) {
            if (mevcut.isSablonMu() && mevcut.getAd().equalsIgnoreCase(aday.getAd())) {
                ayniAdVar = true;
                break;
            }
        }
        if (!ayniAdVar) {
            etkinlikDeposu.ekle(aday);
        }
    }

    // ==================== GRUPLAR ====================
    /** Grup kayıtlarını satır bazında doğrular ve belleğe alır. */
    private void gruplariYukle(List<String> satirlar) {
        for (int i = 0; i < satirlar.size(); i++) {
            String satir = satirlar.get(i);
            try {
                String[] parca = satir.split(DosyaIslemleri.AYIRAC_REGEX, -1);
                if (parca.length < 5) {
                    throw new IllegalArgumentException("Eksik sütun");
                }
                LocalDate tarih = LocalDate.parse(parca[4], TarihIslemleri.DOSYA_TARIH);
                ArkadasGrubu grup = new ArkadasGrubu(parca[0], parca[1], parca[2], parca[3], tarih);
                grupEkle(grup);
            } catch (RuntimeException e) {
                yuklemeUyarilari.add(DOSYA_GRUPLAR + " satır " + (i + 1) + " atlandı: " + e.getMessage());
            }
        }
    }

    /** Grup kayıtlarını göreli veri dizinine UTF-8 olarak yazar. */
    public synchronized void gruplariKaydet() {
        List<String> satirlar = new ArrayList<>();
        for (ArkadasGrubu g : gruplar.values()) {
            satirlar.add(String.join(DosyaIslemleri.AYIRAC,
                    DosyaIslemleri.temizle(g.getGrupId()),
                    DosyaIslemleri.temizle(g.getGrupAdi()),
                    DosyaIslemleri.temizle(g.getAciklama()),
                    DosyaIslemleri.temizle(g.getYoneticiId() == null ? "" : g.getYoneticiId()),
                    g.getOlusturmaTarihi().format(TarihIslemleri.DOSYA_TARIH)));
        }
        DosyaIslemleri.satirlariYaz(veriDizini, DOSYA_GRUPLAR, satirlar);
    }

    // ==================== ÜYELER ====================
    /** Üye kayıtlarını satır bazında doğrular ve belleğe alır. */
    private void uyeleriYukle(List<String> satirlar) {
        for (int i = 0; i < satirlar.size(); i++) {
            String satir = satirlar.get(i);
            try {
                String[] p = satir.split(DosyaIslemleri.AYIRAC_REGEX, -1);
                if (p.length < 11) {
                    throw new IllegalArgumentException("Eksik sütun");
                }
                String tip = p[0];
                String id = p[1];
                String adSoyad = p[2];
                String eposta = null;
                String telefon = null;
                try {
                    eposta = Kullanici.epostaDogrula(p[3]);
                } catch (IllegalArgumentException ex) {
                    yuklemeUyarilari.add(DOSYA_UYELER + " satır " + (i + 1) + " geçersiz e-posta boş bırakıldı.");
                }
                if (!p[4].isBlank() && !p[4].equals("-")) {
                    try {
                        telefon = Kullanici.telefonDogrula(p[4]);
                    } catch (IllegalArgumentException ex) {
                        yuklemeUyarilari.add(DOSYA_UYELER + " satır " + (i + 1) + " geçersiz telefon boş bırakıldı.");
                    }
                }
                String grupId = p[5].isEmpty() ? null : p[5];
                Double maksButce = p[6].isEmpty() ? null : Double.parseDouble(p[6]);

                Set<EtkinlikKategorisi> ilgiler = new HashSet<>();
                if (!p[7].isEmpty()) {
                    for (String k : p[7].split(",")) {
                        EtkinlikKategorisi kat = EtkinlikKategorisi.metindenBul(k);
                        if (kat != null) {
                            ilgiler.add(kat);
                        }
                    }
                }

                Set<DayOfWeek> gunler = new HashSet<>();
                if (!p[8].isEmpty()) {
                    for (String g : p[8].split(",")) {
                        if (!g.trim().isEmpty()) {
                            gunler.add(DayOfWeek.valueOf(g.trim()));
                        }
                    }
                }

                LocalTime bas = p[9].isEmpty() ? null : LocalTime.parse(p[9]);
                LocalTime bit = p[10].isEmpty() ? null : LocalTime.parse(p[10]);

                GrupUyesi uye;
                if ("YONETICI".equalsIgnoreCase(tip)) {
                    LocalDate atama = (p.length > 11 && !p[11].isEmpty()) ? LocalDate.parse(p[11]) : LocalDate.now();
                    String not = (p.length > 12) ? p[12] : "Grup yöneticisi";
                    uye = new GrupYoneticisi(id, adSoyad, eposta, telefon, grupId, maksButce, ilgiler, gunler, bas, bit, atama, not);
                } else {
                    LocalDate katilim = (p.length > 11 && !p[11].isEmpty()) ? LocalDate.parse(p[11]) : LocalDate.now();
                    String not = (p.length > 12) ? p[12] : "";
                    char tercih = (p.length > 13 && !p[13].isEmpty()) ? p[13].charAt(0) : 'K';
                    uye = new StandartUye(id, adSoyad, eposta, telefon, grupId, maksButce, ilgiler, gunler, bas, bit, katilim, true, not, tercih);
                }

                if (p.length > 19) uye.ilkParolaKaydiniAta(p[19]);
                if (p.length > 18) uye.setKonumTercihi(p[18]);
                if (p.length > 14) uye.setAktif(Boolean.parseBoolean(p[14]));
                if (uye instanceof StandartUye s && p.length > 15) s.setHatirlatmaIstiyorMu(Boolean.parseBoolean(p[15]));
                if (uye instanceof GrupYoneticisi y && p.length > 17) {
                    y.setUyeYonetimYetkisi(Boolean.parseBoolean(p[16]));
                    y.setEtkinlikOlusturmaYetkisi(Boolean.parseBoolean(p[17]));
                }
                ArkadasGrubu grup = grupId == null ? null : gruplar.get(grupId);
                if (grup == null || !grup.uyeEkle(uye)) {
                    throw new IllegalArgumentException("Grup bulunamadı veya üye zaten kayıtlı.");
                }
            } catch (RuntimeException e) {
                yuklemeUyarilari.add(DOSYA_UYELER + " satır " + (i + 1) + " atlandı: " + e.getMessage());
            }
        }
    }

    /** Üye kayıtlarını göreli veri dizinine UTF-8 olarak yazar. */
    public synchronized void uyeleriKaydet() {
        List<String> satirlar = new ArrayList<>();
        for (Map.Entry<String, List<GrupUyesi>> entry : getGrupUyeleriMap().entrySet()) {
            for (GrupUyesi u : entry.getValue()) {
                String tip = (u instanceof GrupYoneticisi) ? "YONETICI" : "STANDART";
                String butceStr = (u.getMaksButce() == null) ? "" : String.valueOf(u.getMaksButce());

                List<String> ilgiList = new ArrayList<>();
                for (EtkinlikKategorisi kat : u.getIlgiAlanlari()) {
                    ilgiList.add(kat.name());
                }
                List<String> gunList = new ArrayList<>();
                for (DayOfWeek gun : u.getMusaitGunler()) {
                    gunList.add(gun.name());
                }

                ilgiList.sort(String::compareTo);
                gunList.sort(String::compareTo);
                String ekTarih = "";
                String ekNot = "";
                String ekChar = "";
                if (u instanceof GrupYoneticisi) {
                    GrupYoneticisi y = (GrupYoneticisi) u;
                    ekTarih = y.getYoneticiAtamaTarihi().toString();
                    ekNot = y.getYoneticiNotu();
                } else if (u instanceof StandartUye) {
                    StandartUye s = (StandartUye) u;
                    ekTarih = s.getKatilimTarihi().toString();
                    ekNot = s.getKisaNot();
                    ekChar = String.valueOf(s.getBildirimTercihi());
                }

                satirlar.add(String.join(DosyaIslemleri.AYIRAC,
                        tip,
                        DosyaIslemleri.temizle(u.getId()),
                        DosyaIslemleri.temizle(u.getAdSoyad()),
                        DosyaIslemleri.temizle(u.getEposta()),
                        DosyaIslemleri.temizle(u.getTelefon()),
                        DosyaIslemleri.temizle(u.getGrupId() == null ? "" : u.getGrupId()),
                        butceStr,
                        String.join(",", ilgiList),
                        String.join(",", gunList),
                        u.getMusaitBaslangic() == null ? "" : u.getMusaitBaslangic().toString(),
                        u.getMusaitBitis() == null ? "" : u.getMusaitBitis().toString(),
                        ekTarih,
                        DosyaIslemleri.temizle(ekNot),
                        ekChar, String.valueOf(u.isAktif()),
                        String.valueOf(u instanceof StandartUye s && s.isHatirlatmaIstiyorMu()),
                        String.valueOf(u instanceof GrupYoneticisi y && y.isUyeYonetimYetkisi()),
                        String.valueOf(u instanceof GrupYoneticisi y && y.isEtkinlikOlusturmaYetkisi()),
                        DosyaIslemleri.temizle(u.getKonumTercihi()), u.getParolaKaydi()));
            }
        }
        DosyaIslemleri.satirlariYaz(veriDizini, DOSYA_UYELER, satirlar);
    }

    // ==================== ETKİNLİKLER ====================
    /** Etkinlik kayıtlarını satır bazında doğrular ve belleğe alır. */
    private void etkinlikleriYukle(List<String> satirlar) {
        for (int i = 0; i < satirlar.size(); i++) {
            String satir = satirlar.get(i);
            try {
                String[] p = satir.split(DosyaIslemleri.AYIRAC_REGEX, -1);
                if (p.length < 13) {
                    throw new IllegalArgumentException("Eksik sütun");
                }
                String tip = p[0];
                String id = p[1];
                String ad = p[2];
                EtkinlikKategorisi kat = EtkinlikKategorisi.valueOf(p[3]);
                LocalDateTime bas = p[4].isEmpty() ? null : LocalDateTime.parse(p[4], TarihIslemleri.DOSYA_TARIH_SAAT);
                LocalDateTime bit = p[5].isEmpty() ? null : LocalDateTime.parse(p[5], TarihIslemleri.DOSYA_TARIH_SAAT);
                double maliyet = Double.parseDouble(p[6]);
                String konum = p[7];
                byte kontenjan = Byte.parseByte(p[8]);
                EtkinlikDurumu durum = EtkinlikDurumu.valueOf(p[9]);
                boolean sablonMu = Boolean.parseBoolean(p[10]);
                boolean hatirlatildi = Boolean.parseBoolean(p[11]);
                String grupId = p[12].isEmpty() ? null : p[12];
                String aciklama = (p.length > 13) ? p[13] : "";

                Etkinlik e;
                switch (tip) {
                    case "PIKNIK":
                        String havaP = (p.length > 14 && !p[14].isEmpty()) ? p[14] : "Güneşli / Ilık";
                        boolean yedekP = p.length > 15 && Boolean.parseBoolean(p[15]);
                        String ekP = (p.length > 16) ? p[16] : "Örtü";
                        String zeminP = (p.length > 17) ? p[17] : "Çim alan";
                        boolean golge = p.length > 18 && Boolean.parseBoolean(p[18]);
                        boolean mangal = p.length > 19 && Boolean.parseBoolean(p[19]);
                        String sepet = (p.length > 20) ? p[20] : "Atıştırmalık";
                        short sureP = (p.length > 21 && !p[21].isEmpty()) ? Short.parseShort(p[21]) : (short) 180;
                        e = new PiknikEtkinligi(id, ad, bas, bit, maliyet, konum, kontenjan, durum, sablonMu, grupId, aciklama,
                                havaP, yedekP, ekP, zeminP, golge, mangal, sepet, sureP);
                        break;
                    case "SINEMA":
                        String mekanS = (p.length > 14 && !p[14].isEmpty()) ? p[14] : konum;
                        boolean rezS = p.length > 15 && Boolean.parseBoolean(p[15]);
                        boolean klimaS = p.length > 16 && Boolean.parseBoolean(p[16]);
                        String ulasimS = (p.length > 17) ? p[17] : "Merkezi";
                        String film = (p.length > 18 && !p[18].isEmpty()) ? p[18] : "Film";
                        int salon = (p.length > 19 && !p[19].isEmpty()) ? Integer.parseInt(p[19]) : 1;
                        short sureS = (p.length > 20 && !p[20].isEmpty()) ? Short.parseShort(p[20]) : (short) 120;
                        String format = (p.length > 21 && !p[21].isEmpty()) ? p[21] : "2D";
                        e = new SinemaEtkinligi(id, ad, bas, bit, maliyet, konum, kontenjan, durum, sablonMu, grupId, aciklama,
                                mekanS, rezS, klimaS, ulasimS, film, salon, sureS, format);
                        break;
                    case "ACIK_HAVA":
                        String havaA = (p.length > 14 && !p[14].isEmpty()) ? p[14] : "Açık";
                        boolean yedekA = p.length > 15 && Boolean.parseBoolean(p[15]);
                        String ekA = (p.length > 16) ? p[16] : "Standart";
                        String zeminA = (p.length > 17) ? p[17] : "Karma";
                        e = new AcikHavaEtkinligi(id, ad, kat, bas, bit, maliyet, konum, kontenjan, durum, sablonMu, grupId, aciklama,
                                havaA, yedekA, ekA, zeminA);
                        break;
                    case "KAPALI_MEKAN":
                        String mekanK = (p.length > 14 && !p[14].isEmpty()) ? p[14] : konum;
                        boolean rezK = p.length > 15 && Boolean.parseBoolean(p[15]);
                        boolean klimaK = p.length > 16 && Boolean.parseBoolean(p[16]);
                        String ulasimK = (p.length > 17) ? p[17] : "Merkezi";
                        e = new KapaliMekanEtkinligi(id, ad, kat, bas, bit, maliyet, konum, kontenjan, durum, sablonMu, grupId, aciklama,
                                mekanK, rezK, klimaK, ulasimK);
                        break;
                    default:
                        throw new IllegalArgumentException("Bilinmeyen etkinlik türü: " + tip);
                }
                e.setHatirlatildi(hatirlatildi);
                if (!etkinlikDeposu.ekle(e)) throw new IllegalArgumentException("Tekrarlı etkinlik kimliği.");
            } catch (RuntimeException e) {
                yuklemeUyarilari.add(DOSYA_ETKINLIKLER + " satır " + (i + 1) + " atlandı: " + e.getMessage());
            }
        }
    }

    /** Etkinlik kayıtlarını göreli veri dizinine UTF-8 olarak yazar. */
    public synchronized void etkinlikleriKaydet() {
        List<String> satirlar = new ArrayList<>();
        for (Etkinlik e : etkinlikDeposu.tumunuGetir()) {
            String tip;
            String ozel;
            if (e instanceof PiknikEtkinligi) {
                PiknikEtkinligi p = (PiknikEtkinligi) e;
                tip = "PIKNIK";
                ozel = String.join(DosyaIslemleri.AYIRAC,
                        DosyaIslemleri.temizle(p.getHavaDurumuKosulu()),
                        String.valueOf(p.isYagmurYedekPlaniVar()),
                        DosyaIslemleri.temizle(p.getEkipmanListesi()),
                        DosyaIslemleri.temizle(p.getZeminTuru()),
                        String.valueOf(p.isGolgelikAlanVar()),
                        String.valueOf(p.isMangalIzinliMi()),
                        DosyaIslemleri.temizle(p.getPiknikSepetiNotu()),
                        String.valueOf(p.getOnerilenSureDakika()));
            } else if (e instanceof SinemaEtkinligi) {
                SinemaEtkinligi s = (SinemaEtkinligi) e;
                tip = "SINEMA";
                ozel = String.join(DosyaIslemleri.AYIRAC,
                        DosyaIslemleri.temizle(s.getMekanAdi()),
                        String.valueOf(s.isRezervasyonGerekliMi()),
                        String.valueOf(s.isKlimaVarMi()),
                        DosyaIslemleri.temizle(s.getUlasimNotu()),
                        DosyaIslemleri.temizle(s.getFilmAdi()),
                        String.valueOf(s.getSalonNo()),
                        String.valueOf(s.getFilmSuresiDakika()),
                        DosyaIslemleri.temizle(s.getGosterimFormati()));
            } else if (e instanceof AcikHavaEtkinligi) {
                AcikHavaEtkinligi a = (AcikHavaEtkinligi) e;
                tip = "ACIK_HAVA";
                ozel = String.join(DosyaIslemleri.AYIRAC,
                        DosyaIslemleri.temizle(a.getHavaDurumuKosulu()),
                        String.valueOf(a.isYagmurYedekPlaniVar()),
                        DosyaIslemleri.temizle(a.getEkipmanListesi()),
                        DosyaIslemleri.temizle(a.getZeminTuru()));
            } else {
                KapaliMekanEtkinligi k = (KapaliMekanEtkinligi) e;
                tip = "KAPALI_MEKAN";
                ozel = String.join(DosyaIslemleri.AYIRAC,
                        DosyaIslemleri.temizle(k.getMekanAdi()),
                        String.valueOf(k.isRezervasyonGerekliMi()),
                        String.valueOf(k.isKlimaVarMi()),
                        DosyaIslemleri.temizle(k.getUlasimNotu()));
            }

            satirlar.add(String.join(DosyaIslemleri.AYIRAC,
                    tip,
                    DosyaIslemleri.temizle(e.getId()),
                    DosyaIslemleri.temizle(e.getAd()),
                    e.getKategori().name(),
                    e.getBaslangicZamani() == null ? "" : e.getBaslangicZamani().format(TarihIslemleri.DOSYA_TARIH_SAAT),
                    e.getBitisZamani() == null ? "" : e.getBitisZamani().format(TarihIslemleri.DOSYA_TARIH_SAAT),
                    String.valueOf(e.getKisiBasiMaliyet()),
                    DosyaIslemleri.temizle(e.getKonum()),
                    String.valueOf(e.getKontenjan()),
                    e.getDurum().name(),
                    String.valueOf(e.isSablonMu()),
                    String.valueOf(e.isHatirlatildi()),
                    DosyaIslemleri.temizle(e.getGrupId() == null ? "" : e.getGrupId()),
                    DosyaIslemleri.temizle(e.getAciklama()),
                    ozel));
        }
        DosyaIslemleri.satirlariYaz(veriDizini, DOSYA_ETKINLIKLER, satirlar);
    }

    // ==================== OYLAMALAR ====================
    /** Oylama kayıtlarını satır bazında doğrular ve belleğe alır. */
    private void oylamalariYukle(List<String> satirlar) {
        for (int i = 0; i < satirlar.size(); i++) {
            String satir = satirlar.get(i);
            try {
                String[] p = satir.split(DosyaIslemleri.AYIRAC_REGEX, -1);
                if (p.length < 8) {
                    throw new IllegalArgumentException("Eksik sütun");
                }
                LocalDateTime bitis = LocalDateTime.parse(p[3], TarihIslemleri.DOSYA_TARIH_SAAT);
                OylamaDurumu durum = OylamaDurumu.valueOf(p[4]);
                boolean degistirme = Boolean.parseBoolean(p[5]);
                Oylama oylama = new Oylama(p[0], p[1], p[2], bitis, durum, degistirme);
                if (!p[6].isEmpty()) {
                    for (String aday : p[6].split(",")) {
                        oylama.adayEkle(aday);
                    }
                }
                if (!p[7].isEmpty()) {
                    for (String cift : p[7].split(",")) {
                        String[] kv = cift.split("=", 2);
                        if (kv.length == 2) {
                            oylama.kayitliOyYukle(kv[0], kv[1]);
                        }
                    }
                }
                if (p.length > 8 && !p[8].isEmpty()) {
                    oylama.setSecilenEtkinlikId(p[8]);
                }
                oylamaEkle(oylama);
            } catch (RuntimeException e) {
                yuklemeUyarilari.add(DOSYA_OYLAMALAR + " satır " + (i + 1) + " atlandı: " + e.getMessage());
            }
        }
    }

    /** Oylama kayıtlarını göreli veri dizinine UTF-8 olarak yazar. */
    public synchronized void oylamalariKaydet() {
        List<String> satirlar = new ArrayList<>();
        for (Oylama o : oylamalar.values()) {
            List<String> oyCiftleri = new ArrayList<>();
            for (Map.Entry<String, String> entry : o.getUyeOylari().entrySet()) {
                oyCiftleri.add(DosyaIslemleri.temizle(entry.getKey()) + "=" + DosyaIslemleri.temizle(entry.getValue()));
            }
            oyCiftleri.sort(String::compareTo);
            satirlar.add(String.join(DosyaIslemleri.AYIRAC,
                    DosyaIslemleri.temizle(o.getOylamaId()),
                    DosyaIslemleri.temizle(o.getGrupId()),
                    DosyaIslemleri.temizle(o.getBaslik()),
                    o.getBitisTarihi().format(TarihIslemleri.DOSYA_TARIH_SAAT),
                    o.getDurum().name(),
                    String.valueOf(o.isOyDegistirmeIzni()),
                    String.join(",", o.getAdayEtkinlikIdleri()),
                    String.join(",", oyCiftleri),
                    DosyaIslemleri.temizle(o.getSecilenEtkinlikId() == null ? "" : o.getSecilenEtkinlikId())));
        }
        DosyaIslemleri.satirlariYaz(veriDizini, DOSYA_OYLAMALAR, satirlar);
    }

    // ==================== KATILIM ====================
    /** Katılım kayıtlarını satır bazında doğrular ve belleğe alır. */
    private void katilimlariYukle(List<String> satirlar) {
        for (int i = 0; i < satirlar.size(); i++) {
            String satir = satirlar.get(i);
            try {
                String[] p = satir.split(DosyaIslemleri.AYIRAC_REGEX, -1);
                if (p.length < 6) {
                    throw new IllegalArgumentException("Eksik sütun");
                }
                KatilimDurumu durum = KatilimDurumu.valueOf(p[3]);
                LocalDateTime zaman = LocalDateTime.parse(p[5], TarihIslemleri.DOSYA_TARIH_SAAT);
                katilimEkle(new KatilimKaydi(p[0], p[1], p[2], durum, p[4], zaman));
            } catch (RuntimeException e) {
                yuklemeUyarilari.add(DOSYA_KATILIM + " satır " + (i + 1) + " atlandı: " + e.getMessage());
            }
        }
    }

    /** Katılım kayıtlarını göreli veri dizinine UTF-8 olarak yazar. */
    public synchronized void katilimlariKaydet() {
        List<String> satirlar = new ArrayList<>();
        for (KatilimKaydi k : katilimKayitlari) {
            satirlar.add(String.join(DosyaIslemleri.AYIRAC,
                    DosyaIslemleri.temizle(k.getKayitId()),
                    DosyaIslemleri.temizle(k.getEtkinlikId()),
                    DosyaIslemleri.temizle(k.getUyeId()),
                    k.getDurum().name(),
                    DosyaIslemleri.temizle(k.getNot()),
                    k.getGuncellemeZamani().format(TarihIslemleri.DOSYA_TARIH_SAAT)));
        }
        DosyaIslemleri.satirlariYaz(veriDizini, DOSYA_KATILIM, satirlar);
    }

    // ==================== 52 HAFTALIK MEYDAN OKUMA ====================
    /** Haftalık ilerleme kayıtlarını satır bazında doğrular ve belleğe alır. */
    private void meydanOkumalariYukle(List<String> satirlar) {
        for (int i = 0; i < satirlar.size(); i++) {
            String satir = satirlar.get(i);
            try {
                String[] p = satir.split(DosyaIslemleri.AYIRAC_REGEX, -1);
                if (p.length < 2) {
                    throw new IllegalArgumentException("Eksik sütun");
                }
                String grupId = p[0];
                boolean[] haftalar = new boolean[52];
                String[] bitler = p[1].split(",");
                for (int h = 0; h < Math.min(52, bitler.length); h++) {
                    if (!bitler[h].trim().matches("(?i)0|1|true|false")) throw new IllegalArgumentException("Geçersiz hafta değeri.");
                    haftalar[h] = "1".equals(bitler[h].trim()) || Boolean.parseBoolean(bitler[h].trim());
                }
                var grup = gruplar.get(grupId);
                if (grup == null || bitler.length != 52) throw new IllegalArgumentException("Grup veya hafta sayısı geçersiz.");
                haftalikIlerleme.put(grup.getId(), haftalar);
            } catch (RuntimeException e) {
                yuklemeUyarilari.add(DOSYA_MEYDAN_OKUMA + " satır " + (i + 1) + " atlandı: " + e.getMessage());
            }
        }
    }

    /** Haftalık ilerleme kayıtlarını göreli veri dizinine UTF-8 olarak yazar. */
    public synchronized void meydanOkumalariKaydet() {
        List<String> satirlar = new ArrayList<>();
        for (Map.Entry<String, boolean[]> entry : haftalikIlerleme.entrySet()) {
            boolean[] durumlar = entry.getValue();
            StringBuilder sb = new StringBuilder();
            for (int h = 0; h < durumlar.length; h++) {
                sb.append(durumlar[h] ? "1" : "0");
                if (h < durumlar.length - 1) {
                    sb.append(",");
                }
            }
            satirlar.add(DosyaIslemleri.temizle(entry.getKey()) + DosyaIslemleri.AYIRAC + sb);
        }
        DosyaIslemleri.satirlariYaz(veriDizini, DOSYA_MEYDAN_OKUMA, satirlar);
    }

    /** Yeni grubun kaydını ve boş ilerleme dizisini birlikte oluşturur. */
    public synchronized void grupEkle(ArkadasGrubu grup) {
        if (gruplar.putIfAbsent(grup.getId(), grup) != null) {
            throw new IllegalArgumentException("Grup zaten kayıtlı.");
        }
        haftalikIlerleme.put(grup.getId(), new boolean[52]);
    }

    /** Grubu, bağlı etkinlikleri, oylamaları ve katılımları kaldırır. */
    public synchronized void grupKaydiniSil(String id) {
        if (!gruplar.containsKey(id)) return;
        String temizId = gruplar.get(id).getId();
        var uyeIdleri = new java.util.HashSet<String>();
        for (var uye : gruplar.get(temizId).getUyeler()) uyeIdleri.add(uye.getId());
        gruplar.remove(temizId);
        haftalikIlerleme.remove(temizId);

        // İlişkili yetim oylama, etkinlik ve katılım kayıtlarını temizle
        oylamalar.entrySet().removeIf(e -> temizId.equalsIgnoreCase(e.getValue().getGrupId()));

        List<String> silinenEtkinlikIdleri = new ArrayList<>();
        for (com.hadibiplan.model.Etkinlik e : etkinlikDeposu.tumunuGetir()) {
            if (!e.isSablonMu() && temizId.equalsIgnoreCase(e.getGrupId())) {
                silinenEtkinlikIdleri.add(e.getId());
                etkinlikDeposu.sil(e.getId());
            }
        }
        katilimKayitlari.removeIf(k -> silinenEtkinlikIdleri.contains(k.getEtkinlikId())
                || uyeIdleri.contains(k.getUyeId()));
    }

    /** Benzersiz kimlikli oylamayı kaydeder. */
    public synchronized void oylamaEkle(Oylama oylama) {
        if (oylamalar.putIfAbsent(oylama.getId(), oylama) != null) {
            throw new IllegalArgumentException("Oylama zaten kayıtlı.");
        }
    }

    public synchronized void oylamaEkleVeKaydet(Oylama oylama) {
        oylamaEkle(oylama);
        geriAlmaliKaydet(this::oylamalariKaydet, () -> oylamalar.remove(oylama.getId()));
    }

    /** Aynı kayıt kimliğinin ikinci kez eklenmesini önler. */
    public synchronized void katilimEkle(KatilimKaydi kayit) {
        if (katilimKayitlari.contains(kayit)) throw new IllegalArgumentException("Katılım zaten kayıtlı.");
        katilimKayitlari.add(kayit);
    }

    public synchronized void katilimEkleVeKaydet(KatilimKaydi kayit) {
        katilimEkle(kayit);
        geriAlmaliKaydet(this::katilimlariKaydet, () -> katilimKayitlari.remove(kayit));
    }

    /** Doğrulanan grubun iç ilerleme dizisine erişir. */
    private boolean[] ilerleme(String id) {
        var grup = gruplar.get(id);
        if (grup == null) throw new IllegalArgumentException("Grup bulunamadı.");
        return haftalikIlerleme.get(grup.getId());
    }

    /** Hafta durumlarını bağımsız bir dizi olarak verir. */
    public synchronized boolean[] grupIlerlemesi(String id) {
        return ilerleme(id).clone();
    }

    /** Birden başlayan hafta numarasını dizi indisine dönüştürür. */
    public synchronized void haftaGuncelle(String id, int haftaNo, boolean tamamlandi) {
        boolean[] haftalar = ilerleme(id);
        if (haftaNo < 1 || haftaNo > haftalar.length) throw new IllegalArgumentException("Geçersiz hafta.");
        boolean onceki = haftalar[haftaNo - 1];
        haftalar[haftaNo - 1] = tamamlandi;
        geriAlmaliKaydet(this::meydanOkumalariKaydet, () -> haftalar[haftaNo - 1] = onceki);
    }

    /** Grupları kimliğe göre sıralı ve değiştirilemez bir haritada sunar. */
    public synchronized Map<String, ArkadasGrubu> getGruplar() {
        return java.util.Collections.unmodifiableMap(new TreeMap<>(gruplar));
    }

    /** Her grup için güncel üyelik kümesinden liste kopyası üretir. */
    public synchronized Map<String, List<GrupUyesi>> getGrupUyeleriMap() {
        Map<String, List<GrupUyesi>> sonuc = new TreeMap<>();
        gruplar.forEach((id, grup) -> sonuc.put(id, List.copyOf(grup.getUyeler())));
        return java.util.Collections.unmodifiableMap(sonuc);
    }

    /** Etkinliklere yalnızca sorgu arayüzü üzerinden erişim sağlar. */
    public com.hadibiplan.interfaces.Depo<Etkinlik> getEtkinlikDeposu() {
        return etkinlikDeposu;
    }

    /** Yeni planı kimlik denetimiyle depoya ekler. */
    public synchronized boolean etkinlikEkle(Etkinlik etkinlik) {
        if (!etkinlikDeposu.ekle(etkinlik)) return false;
        geriAlmaliKaydet(this::etkinlikleriKaydet, () -> etkinlikDeposu.sil(etkinlik.getId()));
        return true;
    }

    /** Düzenleme kopyasını doğrulayıp kalıcı kayda geçirir. */
    public synchronized void etkinlikGuncelle(Etkinlik yeni) {
        var eski = etkinlikDeposu.idIleBul(yeni.getId());
        if (eski == null || eski.isSablonMu() || yeni.isSablonMu() || eski.getClass() != yeni.getClass()
                || !java.util.Objects.equals(eski.getGrupId(), yeni.getGrupId())) {
            throw new IllegalArgumentException("Geçersiz etkinlik düzenlemesi.");
        }
        long katilan = katilimKayitlari.stream().filter(k -> k.getEtkinlikId().equalsIgnoreCase(eski.getId())
                && k.getDurum() == KatilimDurumu.KATILIYOR).count();
        if (katilan > yeni.getKontenjan()) throw new IllegalArgumentException("Kontenjan katılımcı sayısından az olamaz.");
        yeni.setHatirlatildi(eski.isHatirlatildi() && eski.getBaslangicZamani().equals(yeni.getBaslangicZamani()));
        etkinlikDeposu.degistir(yeni);
        geriAlmaliKaydet(this::etkinlikleriKaydet, () -> etkinlikDeposu.degistir(eski));
    }

    /** İlişkili kayıtları koruyarak silmeyi dener. */
    public synchronized boolean etkinlikSil(String id) {
        Etkinlik e = etkinlikDeposu.idIleBul(id);
        if (e == null || e.isSablonMu()) return false;
        if (katilimKayitlari.stream().anyMatch(k -> e.getId().equalsIgnoreCase(k.getEtkinlikId()))
                || oylamalar.values().stream().anyMatch(o -> o.getAdayEtkinlikIdleri()
                        .stream().anyMatch(e.getId()::equalsIgnoreCase))) return false;
        int sira = etkinlikDeposu.tumunuGetir().indexOf(e);
        if (!etkinlikDeposu.sil(id)) return false;
        geriAlmaliKaydet(this::etkinlikleriKaydet, () -> etkinlikDeposu.geriEkle(sira, e));
        return true;
    }

    /** Oylamaları kimlikleriyle eşleyen haritanın değiştirilemez kopyasını verir. */
    public synchronized Map<String, Oylama> getOylamalar() {
        return Map.copyOf(oylamalar);
    }

    /** Katılım listesinin yapısal değişikliklere kapalı kopyasını verir. */
    public synchronized List<KatilimKaydi> getKatilimKayitlari() {
        return List.copyOf(katilimKayitlari);
    }

    /** Grup haritasını ve her gruba ait hafta dizisini ayrı ayrı kopyalar. */
    public synchronized Map<String, boolean[]> getHaftalikIlerleme() {
        Map<String, boolean[]> kopya = new HashMap<>();
        haftalikIlerleme.forEach((id, haftalar) -> kopya.put(id, haftalar.clone()));
        return Map.copyOf(kopya);
    }

    /** Son yüklemede atlanan kayıtları ve yedekleme bildirimlerini verir. */
    public synchronized List<String> getYuklemeUyarilari() {
        return List.copyOf(yuklemeUyarilari);
    }
}
