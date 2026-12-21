package com.hadibiplan.model;

import com.hadibiplan.interfaces.Hatirlatilabilir;
import com.hadibiplan.interfaces.Kimlikli;

import com.hadibiplan.exception.GecersizButceException;
import com.hadibiplan.util.TarihIslemleri;

import java.time.Duration;
import java.time.LocalDateTime;

/**
 * Tüm etkinliklerin ve varsayılan öneri şablonlarının ortak soyut üst sınıfı.
 * Kalıtım hiyerarşisi 2: Etkinlik -> (AcikHavaEtkinligi -> PiknikEtkinligi),
 *                                   (KapaliMekanEtkinligi -> SinemaEtkinligi).
 * Kimlikli, Comparable<Etkinlik> ve Hatirlatilabilir arayüzlerini uygular.
 */
public abstract class Etkinlik implements Kimlikli, Comparable<Etkinlik>, Hatirlatilabilir {

    public static final double MAKSIMUM_MALIYET = 50_000.0;
    public static final long HATIRLATMA_ESIK_SAAT = 48L;

    private final String id;
    private String ad;
    private EtkinlikKategorisi kategori;
    private LocalDateTime baslangicZamani;
    private LocalDateTime bitisZamani;
    private double kisiBasiMaliyet;
    private String konum;
    private byte kontenjan; // primitive byte (1..120)
    private EtkinlikDurumu durum;
    private final boolean sablonMu;
    private volatile boolean hatirlatildi;
    private String grupId;
    private String aciklama;

    /** Maliyet ve kapasiteyi doğrular, tarihsiz şablonları planlardan ayırır. */
    protected Etkinlik(String id, String ad, EtkinlikKategorisi kategori,
                       LocalDateTime baslangicZamani, LocalDateTime bitisZamani,
                       double kisiBasiMaliyet, String konum, byte kontenjan,
                       EtkinlikDurumu durum, boolean sablonMu, String grupId, String aciklama) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Etkinlik kimliği (ID) boş olamaz.");
        }
        this.id = id.trim();
        setAd(ad);
        setKategori(kategori);
        this.sablonMu = sablonMu;
        setKisiBasiMaliyet(kisiBasiMaliyet);
        setKonum(konum);
        setKontenjan(kontenjan);
        setDurum(durum == null ? (sablonMu ? EtkinlikDurumu.SABLON : EtkinlikDurumu.PLANLANDI) : durum);
        if (sablonMu) {
            this.baslangicZamani = null;
            this.bitisZamani = null;
            this.durum = EtkinlikDurumu.SABLON;
        } else {
            setZamanAraligi(baslangicZamani, bitisZamani);
        }
        this.hatirlatildi = false;
        this.grupId = (grupId == null || grupId.trim().isEmpty()) ? null : grupId.trim();
        this.aciklama = (aciklama == null) ? "" : aciklama.trim();
    }

    /**
     * Alt sınıfın etkinlik türünü döndürür (polimorfik davranış).
     */
    public abstract String etkinlikTuruAdi();

    /**
     * Alt sınıfa özgü detayları özetler (polimorfik davranış).
     */
    public abstract String ozelDetayOzeti();

    /**
     * Alt sınıfların kopya oluşturarak varsayılan bir şablonu planlanmış etkinliğe
     * dönüştürmesini destekleyen soyut metot.
     */
    public abstract Etkinlik planlanmisKopyaOlustur(String yeniId, String yeniGrupId,
                                                    LocalDateTime baslangic, LocalDateTime bitis,
                                                    double guncelMaliyet, String guncelKonum, byte guncelKontenjan);

    /**
     * Alt sınıflar için ortak süre hesabı (dakika cinsinden, protected).
     */
    protected long sureDakikaHesapla() {
        if (baslangicZamani == null || bitisZamani == null) {
            return 0L;
        }
        return Duration.between(baslangicZamani, bitisZamani).toMinutes();
    }

    /**
     * Başlangıç tarihine göre doğal sıralama.
     * Tarihsiz varsayılan şablonlar her zaman listenin sonuna yerleşir.
     */
    @Override
    public int compareTo(Etkinlik diger) {
        if (diger == null) {
            return -1;
        }
        if (this.baslangicZamani == null && diger.baslangicZamani == null) {
            return id.compareToIgnoreCase(diger.id);
        }
        if (this.baslangicZamani == null) {
            return 1;
        }
        if (diger.baslangicZamani == null) {
            return -1;
        }
        int tarihFarki = this.baslangicZamani.compareTo(diger.baslangicZamani);
        return (tarihFarki != 0) ? tarihFarki : this.id.compareToIgnoreCase(diger.id);
    }

    /**
     * Varsayılan şablonlar veya tarih/saati olmayan etkinlikler için kesinlikle hatırlatma üretilmez.
     */
    @Override
    public boolean hatirlatmaZamaniGeldiMi(LocalDateTime simdi) {
        if (sablonMu || hatirlatildi || baslangicZamani == null || simdi == null) {
            return false;
        }
        if (durum != EtkinlikDurumu.PLANLANDI) {
            return false;
        }
        if (baslangicZamani.isBefore(simdi)) {
            return false;
        }
        LocalDateTime esik = simdi.plusHours(HATIRLATMA_ESIK_SAAT);
        return !baslangicZamani.isAfter(esik);
    }

    /** Yaklaşan planın tarih ve konum bilgilerini bildirim metnine dönüştürür. */
    @Override
    public String hatirlatmaMesajiOlustur() {
        String tarihMetni = TarihIslemleri.tarihSaatFormatla(baslangicZamani);
        return String.format("[HATIRLATMA] \"%s\" (%s) etkinliği yaklaşıyor! Tarih: %s | Konum: %s | Maliyet: %.2f TL",
                ad, etkinlikTuruAdi(), tarihMetni, konum, kisiBasiMaliyet);
    }

    /** Sonraki taramalarda aynı bildirimin verilmesini önler. */
    @Override
    public void hatirlatildiOlarakIsaretle() {
        this.hatirlatildi = true;
    }

    /** Eşitlik ve depo aramasında kullanılan değişmez kimliği verir. */
    public final String getId() {
        return id;
    }

    /** Etkinliğin listelerde görünecek adını verir. */
    public String getAd() {
        return ad;
    }

    /** Etkinlik adını 2–150 karakter aralığında doğrular. */
    public void setAd(String ad) {
        if (ad == null || ad.trim().length() < 2 || ad.trim().length() > 150) {
            throw new com.hadibiplan.exception.GecersizAlanException("Etkinlik adı", 2, 150);
        }
        this.ad = ad.trim();
    }

    /** Etkinliği ilgi alanlarıyla eşleştirmede kullanılan kategoriyi verir. */
    public EtkinlikKategorisi getKategori() {
        return kategori;
    }

    /** Etkinliği boş olmayan bir kategoriye bağlar. */
    public void setKategori(EtkinlikKategorisi kategori) {
        if (kategori == null) {
            throw new IllegalArgumentException("Etkinlik kategorisi boş olamaz.");
        }
        this.kategori = kategori;
    }

    /** Planın başlangıcını, tarihsiz şablonlarda null değerini verir. */
    public LocalDateTime getBaslangicZamani() {
        return baslangicZamani;
    }

    /** Planın bitişini, tarihsiz şablonlarda null değerini verir. */
    public LocalDateTime getBitisZamani() {
        return bitisZamani;
    }

    /** Başlangıç ve bitişi birlikte doğrulayarak tek adımda değiştirir. */
    public void setZamanAraligi(LocalDateTime baslangicZamani, LocalDateTime bitisZamani) {
        if (sablonMu) {
            this.baslangicZamani = null;
            this.bitisZamani = null;
            return;
        }
        if (baslangicZamani == null || bitisZamani == null) {
            throw new IllegalArgumentException("Planlanmış etkinlik için başlangıç ve bitiş zamanı zorunludur.");
        }
        if (!bitisZamani.isAfter(baslangicZamani)) {
            throw new IllegalArgumentException("Bitiş zamanı, başlangıç zamanından sonra olmalıdır.");
        }
        this.baslangicZamani = baslangicZamani;
        this.bitisZamani = bitisZamani;
    }

    /** Bütçe filtresinin kullandığı kişi başı TL tutarını verir. */
    public double getKisiBasiMaliyet() {
        return kisiBasiMaliyet;
    }

    /** Sonlu ve 0–50.000 TL arasında bir kişi başı tutar kabul eder. */
    public void setKisiBasiMaliyet(double kisiBasiMaliyet) {
        if (Double.isNaN(kisiBasiMaliyet) || Double.isInfinite(kisiBasiMaliyet)
                || kisiBasiMaliyet < 0.0 || kisiBasiMaliyet > MAKSIMUM_MALIYET) {
            throw new GecersizButceException(
                    String.format("Etkinlik kişi başı maliyeti 0 TL ile %.0f TL arasında olmalıdır.", MAKSIMUM_MALIYET),
                    kisiBasiMaliyet);
        }
        this.kisiBasiMaliyet = kisiBasiMaliyet;
    }

    /** Planın buluşma yerini verir. */
    public String getKonum() {
        return konum;
    }

    /** Buluşma yerini 1–250 karakter aralığında doğrular. */
    public void setKonum(String konum) {
        if (konum == null || konum.trim().length() < 1 || konum.trim().length() > 250) {
            throw new com.hadibiplan.exception.GecersizAlanException("Konum", 1, 250);
        }
        this.konum = konum.trim();
    }

    /** En fazla kaç kişinin katılabileceğini bildirir. */
    public byte getKontenjan() {
        return kontenjan;
    }

    /** Katılımcı sınırını 1–120 kişi arasında tutar. */
    public void setKontenjan(byte kontenjan) {
        if (kontenjan < 1 || kontenjan > 120) {
            throw new IllegalArgumentException("Etkinlik kontenjanı 1 ile 120 arasında olmalıdır.");
        }
        this.kontenjan = kontenjan;
    }

    /** Kaydın geçerli durumunu bildirir. */
    public EtkinlikDurumu getDurum() {
        return durum;
    }

    /** Kaydın durumunu izin verilen değerlerden biriyle günceller. */
    public void setDurum(EtkinlikDurumu durum) {
        if (durum == null) {
            throw new IllegalArgumentException("Etkinlik durumu null olamaz.");
        }
        if (sablonMu != (durum == EtkinlikDurumu.SABLON)) {
            throw new IllegalArgumentException("Şablon ve planlı etkinlik durumları karıştırılamaz.");
        }
        this.durum = durum;
    }

    /** Kaydın tarih atanmamış bir etkinlik fikri olup olmadığını bildirir. */
    public boolean isSablonMu() {
        return sablonMu;
    }

    /** Bu plan için bildirimin daha önce işlendiğini belirtir. */
    public boolean isHatirlatildi() {
        return hatirlatildi;
    }

    /** Yükleme veya yeniden planlama sırasında bildirim işaretini ayarlar. */
    public void setHatirlatildi(boolean hatirlatildi) {
        this.hatirlatildi = hatirlatildi;
    }

    /** İlişkili grubun kimliğini verir. */
    public String getGrupId() {
        return grupId;
    }

    /** Kaydı belirtilen grupla ilişkilendirir. */
    public void setGrupId(String grupId) {
        this.grupId = (grupId == null || grupId.trim().isEmpty()) ? null : grupId.trim();
    }

    /** Kayıtla birlikte gösterilecek açıklamayı verir. */
    public String getAciklama() {
        return aciklama;
    }

    /** Açıklamanın çevresindeki boşlukları kaldırır ve eksik metni boş tutar. */
    public void setAciklama(String aciklama) {
        this.aciklama = (aciklama == null) ? "" : aciklama.trim();
    }

    /** Değişebilir açıklamalar yerine kalıcı kimliği karşılaştırır. */
    @Override
    public final boolean equals(Object obj) {
        return obj instanceof Etkinlik diger && id.equalsIgnoreCase(diger.id);
    }

    /** Eşit kayıtlar için aynı küme anahtarını üretir. */
    @Override
    public final int hashCode() {
        return kimlikHashKodu();
    }

    /** Konsolda gösterilecek okunabilir kayıt özetini üretir. */
    @Override
    public String toString() {
        String tarihMetni = (baslangicZamani == null)
                ? "Tarih belirlenmedi (Şablon)"
                : TarihIslemleri.tarihSaatFormatla(baslangicZamani);
        return String.format("[%s] %s (%s) | %s | %.2f TL | Konum: %s | Durum: %s",
                id, ad, etkinlikTuruAdi(), tarihMetni, kisiBasiMaliyet, konum, durum.getGorunenAd());
    }
}
