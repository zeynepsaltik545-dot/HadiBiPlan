package com.hadibiplan.repository;

import com.hadibiplan.interfaces.Kimlikli;
import com.hadibiplan.model.ArkadasGrubu;
import com.hadibiplan.model.Etkinlik;
import com.hadibiplan.model.GrupUyesi;
import com.hadibiplan.model.KatilimKaydi;
import com.hadibiplan.model.Oylama;
import com.hadibiplan.util.DosyaIslemleri;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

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

    private String veriDizini = DosyaIslemleri.VARSAYILAN_VERI_DIZINI;
    private final GrupDeposu grupDeposu = new GrupDeposu();
    private final UyeDeposu uyeDeposu = new UyeDeposu(grupDeposu);
    private final EtkinlikDeposu<Etkinlik> etkinlikDeposu = new EtkinlikDeposu<>();
    private final EtkinlikDosyasi etkinlikDosyasi = new EtkinlikDosyasi(etkinlikDeposu);
    private final OylamaDeposu oylamaDeposu = new OylamaDeposu();
    private final KatilimDeposu katilimDeposu = new KatilimDeposu();
    private final List<String> yuklemeUyarilari = new ArrayList<>();

    /** Tek örnek oluşturulmasını sağlamak için dışarıdan çağrılamaz. */
    private VeriYonetimi() {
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

    /** GRP-001 gibi kimliklerde en büyük numarayı bulur. Şablonlar sayılmaz. */
    public String yeniIdUret(String onek, Iterable<? extends Kimlikli> kayitlar) {
        String baslangic = onek + "-";
        int enBuyuk = 0;
        for (Kimlikli kayit : kayitlar) {
            String id = kayit.getId();
            if (!id.startsWith(baslangic)) continue;
            try {
                int numara = Integer.parseInt(id.substring(baslangic.length()));
                enBuyuk = Math.max(enBuyuk, numara);
            } catch (NumberFormatException e) {
                // Sayı ile bitmeyen özel kimlikler sıraya katılmaz.
            }
        }
        return String.format(java.util.Locale.ROOT, "%s%03d", baslangic, enBuyuk + 1);
    }

    /** Diskteki dosyaları değiştirmeden bellek durumunu sıfırlar. */
    public synchronized void bellegiTemizle() {
        grupDeposu.temizle();
        etkinlikDeposu.temizle();
        oylamaDeposu.temizle();
        katilimDeposu.temizle();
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
        grupDeposu.gruplariYukle(grupSatirlari, yuklemeUyarilari);
        uyeDeposu.uyeleriYukle(uyeSatirlari, yuklemeUyarilari);
        etkinlikDosyasi.etkinlikleriYukle(etkinlikSatirlari, yuklemeUyarilari);
        int once = etkinlikDeposu.boyut();
        etkinlikDosyasi.varsayilanSablonlariHazirla();
        if (once != etkinlikDeposu.boyut() && yuklemeUyarilari.isEmpty()) etkinlikleriKaydet();
        oylamaDeposu.oylamalariYukle(oySatirlari, yuklemeUyarilari);
        katilimDeposu.katilimlariYukle(katilimSatirlari, yuklemeUyarilari);
        grupDeposu.meydanOkumalariYukle(haftaSatirlari, yuklemeUyarilari);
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
        toplamKayitSayisi = grupDeposu.boyut() + uyeToplam + etkinlikDeposu.boyut()
                + oylamaDeposu.boyut() + katilimDeposu.boyut();
    }

    /** Grup kayıtlarını göreli veri dizinine UTF-8 olarak yazar. */
    public synchronized void gruplariKaydet() {
        grupDeposu.gruplariKaydet(veriDizini);
    }

    /** Üye kayıtlarını göreli veri dizinine UTF-8 olarak yazar. */
    public synchronized void uyeleriKaydet() {
        uyeDeposu.uyeleriKaydet(veriDizini);
    }

    /** Etkinlik kayıtlarını göreli veri dizinine UTF-8 olarak yazar. */
    public synchronized void etkinlikleriKaydet() {
        etkinlikDosyasi.etkinlikleriKaydet(veriDizini);
    }

    /** Oylama kayıtlarını göreli veri dizinine UTF-8 olarak yazar. */
    public synchronized void oylamalariKaydet() {
        oylamaDeposu.oylamalariKaydet(veriDizini);
    }

    /** Katılım kayıtlarını göreli veri dizinine UTF-8 olarak yazar. */
    public synchronized void katilimlariKaydet() {
        katilimDeposu.katilimlariKaydet(veriDizini);
    }

    /** Haftalık ilerleme kayıtlarını göreli veri dizinine UTF-8 olarak yazar. */
    public synchronized void meydanOkumalariKaydet() {
        grupDeposu.meydanOkumalariKaydet(veriDizini);
    }

    /** Yeni grubun kaydını ve boş ilerleme dizisini birlikte oluşturur. */
    public synchronized void grupEkle(ArkadasGrubu grup) {
        grupDeposu.grupEkle(grup);
    }

    /** Grubu, bağlı etkinlikleri, oylamaları ve katılımları kaldırır. */
    public synchronized void grupKaydiniSil(String id) {
        var grup = grupDeposu.sil(id);
        if (grup == null) return;
        var uyeIdleri = new HashSet<String>();
        for (var uye : grup.getUyeler()) uyeIdleri.add(uye.getId());
        oylamaDeposu.grupOylamalariniSil(grup.getId());
        var silinenEtkinlikIdleri = new HashSet<String>();
        for (var e : etkinlikDeposu.tumunuGetir()) {
            if (!e.isSablonMu() && grup.getId().equalsIgnoreCase(e.getGrupId())) {
                silinenEtkinlikIdleri.add(e.getId());
                etkinlikDeposu.sil(e.getId());
            }
        }
        katilimDeposu.iliskiliKayitlariSil(silinenEtkinlikIdleri, uyeIdleri);
    }

    /** Benzersiz kimlikli oylamayı kaydeder. */
    public synchronized void oylamaEkle(Oylama oylama) {
        oylamaDeposu.oylamaEkle(oylama);
    }

    /** Yeni oylamayı ekler ve kayıt hatasında geri alır. */
    public synchronized void oylamaEkleVeKaydet(Oylama oylama) {
        oylamaEkle(oylama);
        geriAlmaliKaydet(this::oylamalariKaydet, () -> oylamaDeposu.sil(oylama.getId()));
    }

    /** Aynı kayıt kimliğinin ikinci kez eklenmesini önler. */
    public synchronized void katilimEkle(KatilimKaydi kayit) {
        katilimDeposu.katilimEkle(kayit);
    }

    /** Katılımı ekler ve kayıt hatasında geri alır. */
    public synchronized void katilimEkleVeKaydet(KatilimKaydi kayit) {
        katilimEkle(kayit);
        geriAlmaliKaydet(this::katilimlariKaydet, () -> katilimDeposu.sil(kayit));
    }

    /** Hafta durumlarını bağımsız bir dizi olarak verir. */
    public synchronized boolean[] grupIlerlemesi(String id) {
        return grupDeposu.grupIlerlemesi(id);
    }

    /** Birden başlayan hafta numarasını dizi indisine dönüştürür. */
    public synchronized void haftaGuncelle(String id, int haftaNo, boolean tamamlandi) {
        boolean onceki = grupDeposu.haftaGuncelle(id, haftaNo, tamamlandi);
        geriAlmaliKaydet(this::meydanOkumalariKaydet, () -> grupDeposu.haftaGuncelle(id, haftaNo, onceki));
    }

    /** Grupları kimliğe göre sıralı ve değiştirilemez bir haritada sunar. */
    public synchronized Map<String, ArkadasGrubu> getGruplar() {
        return grupDeposu.getGruplar();
    }

    /** Her grup için güncel üyelik kümesinden liste kopyası üretir. */
    public synchronized Map<String, List<GrupUyesi>> getGrupUyeleriMap() {
        return grupDeposu.getGrupUyeleriMap();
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
        long katilan = katilimDeposu.katilanSayisi(eski.getId());
        if (katilan > yeni.getKontenjan()) throw new IllegalArgumentException("Kontenjan katılımcı sayısından az olamaz.");
        yeni.setHatirlatildi(eski.isHatirlatildi() && eski.getBaslangicZamani().equals(yeni.getBaslangicZamani()));
        etkinlikDeposu.degistir(yeni);
        geriAlmaliKaydet(this::etkinlikleriKaydet, () -> etkinlikDeposu.degistir(eski));
    }

    /** İlişkili kayıtları koruyarak silmeyi dener. */
    public synchronized boolean etkinlikSil(String id) {
        Etkinlik e = etkinlikDeposu.idIleBul(id);
        if (e == null || e.isSablonMu()) return false;
        if (katilimDeposu.kayitVarMi(e.getId()) || oylamaDeposu.adayMi(e.getId())) return false;
        int sira = etkinlikDeposu.tumunuGetir().indexOf(e);
        if (!etkinlikDeposu.sil(id)) return false;
        geriAlmaliKaydet(this::etkinlikleriKaydet, () -> etkinlikDeposu.geriEkle(sira, e));
        return true;
    }

    /** Oylamaları kimlikleriyle eşleyen haritanın değiştirilemez kopyasını verir. */
    public synchronized Map<String, Oylama> getOylamalar() {
        return oylamaDeposu.getOylamalar();
    }

    /** Katılım listesinin yapısal değişikliklere kapalı kopyasını verir. */
    public synchronized List<KatilimKaydi> getKatilimKayitlari() {
        return katilimDeposu.getKatilimKayitlari();
    }

    /** Grup haritasını ve her gruba ait hafta dizisini ayrı ayrı kopyalar. */
    public synchronized Map<String, boolean[]> getHaftalikIlerleme() {
        return grupDeposu.getHaftalikIlerleme();
    }

    /** Son yüklemede atlanan kayıtları ve yedekleme bildirimlerini verir. */
    public synchronized List<String> getYuklemeUyarilari() {
        return List.copyOf(yuklemeUyarilari);
    }
}
