package com.hadibiplan.model;

import com.hadibiplan.interfaces.Oylanabilir;
import com.hadibiplan.interfaces.Kimlikli;

import com.hadibiplan.exception.OylamaException;
import com.hadibiplan.util.TarihIslemleri;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Bir arkadaş grubu için oluşturulan etkinlik oylama oturumunu temsil eder.
 * Oy değiştirme politikası: Varsayılan olarak her üye aynı oylamada yalnızca 1 kez
 * oy kullanabilir ve sonradan oy değiştirme kapalıdır.
 */
public class Oylama implements Kimlikli, Oylanabilir {

    public static final boolean VARSAYILAN_OY_DEGISTIRME_IZNI = false;

    private final String oylamaId;
    private String grupId;
    private String baslik;
    private LocalDateTime bitisTarihi;
    private OylamaDurumu durum;
    private final List<String> adayEtkinlikIdleri;
    private final Map<String, String> uyeOylari; // uyeId -> etkinlikId
    private String secilenEtkinlikId;
    private boolean oyDegistirmeIzni;

    /** Aday ve oy koleksiyonları boş bir oylama oturumu oluşturur. */
    public Oylama(String oylamaId, String grupId, String baslik, LocalDateTime bitisTarihi) {
        this(oylamaId, grupId, baslik, bitisTarihi, OylamaDurumu.HAZIR, VARSAYILAN_OY_DEGISTIRME_IZNI);
    }

    /** Aday ve oy koleksiyonları boş bir oylama oturumu oluşturur. */
    public Oylama(String oylamaId, String grupId, String baslik, LocalDateTime bitisTarihi,
                  OylamaDurumu durum, boolean oyDegistirmeIzni) {
        if (oylamaId == null || oylamaId.trim().isEmpty()) {
            throw new IllegalArgumentException("Oylama kimliği (ID) boş olamaz.");
        }
        this.oylamaId = oylamaId.trim();
        setGrupId(grupId);
        setBaslik(baslik);
        setBitisTarihi(bitisTarihi);
        this.durum = (durum == null) ? OylamaDurumu.HAZIR : durum;
        this.adayEtkinlikIdleri = new ArrayList<>();
        this.uyeOylari = new java.util.TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        this.secilenEtkinlikId = null;
        this.oyDegistirmeIzni = oyDegistirmeIzni;
    }

    /** Boş ve yinelenen adayları atlayarak listeyi genişletir. */
    public synchronized void adayEkle(String etkinlikId) {
        if (etkinlikId != null && !etkinlikId.trim().isEmpty()) {
            String temiz = etkinlikId.trim();
            if (adayEtkinlikIdleri.stream().noneMatch(temiz::equalsIgnoreCase)) {
                adayEtkinlikIdleri.add(temiz);
            }
        }
    }

    /** Aday sayısı ve son tarihi doğrulayıp oylamayı açar. */
    @Override
    public synchronized void oylamayiBaslat() throws OylamaException {
        if (adayEtkinlikIdleri.size() < 2) {
            throw new OylamaException("Oylamayı başlatmak için en az 2 aday etkinlik eklenmelidir.", oylamaId);
        }
        if (bitisTarihi != null && TarihIslemleri.gecmisMi(bitisTarihi, LocalDateTime.now())) {
            throw new OylamaException("Bitiş tarihi geçmiş bir oylama başlatılamaz.", oylamaId);
        }
        this.durum = OylamaDurumu.ACIK;
    }

    /**
     * Thread-safe oy kullanma metodu.
     * synchronized kullanılmasaydı iki thread aynı anda containsKey() false görüp
     * aynı üye adına çift oy yazabilir (race condition / check-then-act hatası).
     */
    @Override
    public synchronized void oyKullan(String uyeId, String etkinlikId) throws OylamaException {
        if (uyeId == null || uyeId.trim().isEmpty()) {
            throw new OylamaException("Geçersiz üye kimliği.", oylamaId);
        }
        if (etkinlikId == null || etkinlikId.trim().isEmpty()) {
            throw new OylamaException("Geçersiz etkinlik kimliği.", oylamaId);
        }
        if (durum != OylamaDurumu.ACIK) {
            throw new OylamaException("Oylama şu anda oy kullanımına açık değildir (" + durum.getGorunenAd() + ").", oylamaId);
        }
        if (bitisTarihi != null && TarihIslemleri.gecmisMi(bitisTarihi, LocalDateTime.now())) {
            this.durum = OylamaDurumu.KAPALI;
            throw new OylamaException("Bu oylamanın süresi dolmuştur (" + TarihIslemleri.tarihSaatFormatla(bitisTarihi) + ").", oylamaId);
        }
        String temizUye = uyeId.trim();
        String temizEtkinlik = adayEtkinlikIdleri.stream()
                .filter(etkinlikId.trim()::equalsIgnoreCase)
                .findFirst().orElseThrow(() -> new OylamaException("Geçersiz aday: " + etkinlikId, oylamaId));
        if (uyeOylari.containsKey(temizUye) && !oyDegistirmeIzni) {
            throw new OylamaException("Bu üye bu oylamada daha önce oy kullanmıştır. Oy değiştirme politikası kapalıdır.", oylamaId);
        }
        uyeOylari.put(temizUye, temizEtkinlik);
    }

    /**
     * Oy sayılarını hesaplar (etkinlikId -> oy adedi).
     */
    public synchronized Map<String, Integer> oySayilariniHesapla() {
        Map<String, Integer> sayilar = new HashMap<>();
        for (String adayId : adayEtkinlikIdleri) {
            sayilar.put(adayId, 0);
        }
        for (String secilen : uyeOylari.values()) {
            Integer mevcut = sayilar.getOrDefault(secilen, 0);
            sayilar.put(secilen, mevcut + 1);
        }
        return sayilar;
    }

    /**
     * En çok oy alan adayları döndürür. 1'den fazla aday varsa eşitlik söz konusudur.
     */
    public synchronized List<String> liderAdaylariBul() {
        Map<String, Integer> sayilar = oySayilariniHesapla();
        int enYuksek = -1;
        List<String> liderler = new ArrayList<>();
        for (Map.Entry<String, Integer> giris : sayilar.entrySet()) {
            int oy = giris.getValue();
            if (oy > enYuksek) {
                enYuksek = oy;
                liderler.clear();
                liderler.add(giris.getKey());
            } else if (oy == enYuksek && enYuksek > 0) {
                liderler.add(giris.getKey());
            }
        }
        if (enYuksek <= 0) {
            liderler.clear();
        }
        return liderler;
    }

    /** Adayların oy sayılarını ve eşitlik durumunu özetler. */
    @Override
    public synchronized String oySonuclariniGoster() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Oylama [%s] - %s (%s)%n", oylamaId, baslik, durum.getGorunenAd()));
        sb.append("Bitiş Tarihi: ").append(TarihIslemleri.tarihSaatFormatla(bitisTarihi)).append(System.lineSeparator());
        sb.append("Oy Değiştirme Politikası: ").append(oyDegistirmeIzni ? "Açık" : "Kapalı (her üye en fazla 1 oy)").append(System.lineSeparator());
        sb.append("Toplam Kullanılan Oy: ").append(uyeOylari.size()).append(System.lineSeparator());
        Map<String, Integer> sayilar = oySayilariniHesapla();
        for (Map.Entry<String, Integer> entry : sayilar.entrySet()) {
            sb.append(String.format("  - Etkinlik %s: %d oy%n", entry.getKey(), entry.getValue()));
        }
        List<String> liderler = liderAdaylariBul();
        if (secilenEtkinlikId != null) {
            sb.append("Kazanan etkinlik: ").append(secilenEtkinlikId);
        } else if (liderler.isEmpty()) {
            sb.append("Durum: Henüz oy kullanılmadı.");
        } else if (liderler.size() > 1) {
            sb.append("Durum: EŞİTLİK VAR -> ").append(String.join(", ", liderler));
        } else {
            if (durum == OylamaDurumu.KAPALI && secilenEtkinlikId == null) {
                sb.append("En çok oy alan aday: ").append(liderler.get(0)).append(" (seçilmedi)");
            } else {
                sb.append("Önde / Kazanan Etkinlik: ").append(liderler.get(0));
            }
        }
        return sb.toString();
    }

    /**
     * Sadece test/geri yükleme için kayıtlı oyu doğrudan yerleştirir.
     */
    public synchronized void kayitliOyYukle(String uyeId, String etkinlikId) {
        if (uyeId != null && etkinlikId != null) {
            uyeOylari.put(uyeId.trim(), etkinlikId.trim());
        }
    }

    /** İşlemle ilişkili oylamanın kimliğini verir. */
    public final String getOylamaId() {
        return oylamaId;
    }

    /** İlişkili grubun kimliğini verir. */
    public String getGrupId() {
        return grupId;
    }

    /** Kaydı belirtilen grupla ilişkilendirir. */
    public void setGrupId(String grupId) {
        if (grupId == null || grupId.trim().isEmpty()) {
            throw new IllegalArgumentException("Oylama için grup ID boş olamaz.");
        }
        this.grupId = grupId.trim();
    }

    /** Listede gösterilecek başlığı verir. */
    public String getBaslik() {
        return baslik;
    }

    /** Oylama başlığını 2–150 karakter aralığında doğrular. */
    public void setBaslik(String baslik) {
        if (baslik == null || baslik.trim().length() < 2 || baslik.trim().length() > 150) {
            throw new com.hadibiplan.exception.GecersizAlanException("Oylama başlığı", 2, 150);
        }
        this.baslik = baslik.trim();
    }

    /** Oylamanın son oy kabul zamanını verir. */
    public LocalDateTime getBitisTarihi() {
        return bitisTarihi;
    }

    /** Oylamanın bitiş zamanının boş kalmasını engeller. */
    public void setBitisTarihi(LocalDateTime bitisTarihi) {
        if (bitisTarihi == null) {
            throw new IllegalArgumentException("Oylama bitiş tarihi null olamaz.");
        }
        this.bitisTarihi = bitisTarihi;
    }

    /** Kaydın geçerli durumunu bildirir. */
    public OylamaDurumu getDurum() {
        return durum;
    }

    /** Kaydın durumunu izin verilen değerlerden biriyle günceller. */
    public void setDurum(OylamaDurumu durum) {
        if (durum != null) {
            this.durum = durum;
        }
    }

    /** Oy verilebilecek etkinlik kimliklerinin değiştirilemez listesini verir. */
    public synchronized List<String> getAdayEtkinlikIdleri() {
        return List.copyOf(adayEtkinlikIdleri);
    }

    /** Üye kimliklerini seçilen adaylara bağlayan haritanın kopyasını verir. */
    public synchronized Map<String, String> getUyeOylari() {
        return new HashMap<>(uyeOylari);
    }

    /** Oy ekleme ve değiştirme işlemleri için önceki oyları saklar. */
    public synchronized Runnable oyGeriAlmaIslemi() {
        var onceki = getUyeOylari();
        return () -> {
            synchronized (this) {
                uyeOylari.clear();
                uyeOylari.putAll(onceki);
            }
        };
    }

    /** Seçilen adayın kimliğini, seçim yoksa null değerini verir. */
    public String getSecilenEtkinlikId() {
        return secilenEtkinlikId;
    }

    /** Sonuçlandırılan oylamanın kazananını kaydeder. */
    public void setSecilenEtkinlikId(String secilenEtkinlikId) {
        this.secilenEtkinlikId = (secilenEtkinlikId == null || secilenEtkinlikId.trim().isEmpty()) ? null : secilenEtkinlikId.trim();
    }

    /** Üyenin önceki oyunu değiştirme iznini bildirir. */
    public boolean isOyDegistirmeIzni() {
        return oyDegistirmeIzni;
    }

    /** Sonraki oy girişimlerinin önceki seçimi değiştirebilmesini ayarlar. */
    public void setOyDegistirmeIzni(boolean oyDegistirmeIzni) {
        this.oyDegistirmeIzni = oyDegistirmeIzni;
    }

    /** Eşitlik ve depo aramasında kullanılan değişmez kimliği verir. */
    @Override
    public final String getId() {
        return oylamaId;
    }

    /** Değişebilir açıklamalar yerine kalıcı kimliği karşılaştırır. */
    @Override
    public final boolean equals(Object obj) {
        return obj instanceof Oylama diger && oylamaId.equalsIgnoreCase(diger.oylamaId);
    }

    /** Eşit kayıtlar için aynı küme anahtarını üretir. */
    @Override
    public final int hashCode() {
        return kimlikHashKodu();
    }

    /** Konsolda gösterilecek okunabilir kayıt özetini üretir. */
    @Override
    public String toString() {
        return String.format("[%s] %s | Grup: %s | Durum: %s | Aday: %d | Oy: %d | Seçilen: %s",
                oylamaId, baslik, grupId, durum.getGorunenAd(), adayEtkinlikIdleri.size(),
                uyeOylari.size(), (secilenEtkinlikId == null ? "Henüz seçilmedi" : secilenEtkinlikId));
    }
}
