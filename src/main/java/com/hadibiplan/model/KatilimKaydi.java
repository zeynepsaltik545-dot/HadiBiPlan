package com.hadibiplan.model;

import com.hadibiplan.interfaces.Kimlikli;

import com.hadibiplan.util.TarihIslemleri;

import java.time.LocalDateTime;

/**
 * Bir üyenin planlanmış bir etkinliğe katılım durumunu saklayan kayıt sınıfı.
 */
public class KatilimKaydi implements Kimlikli {

    private final String kayitId;
    private final String etkinlikId;
    private final String uyeId;
    private KatilimDurumu durum;
    private String not;
    private LocalDateTime guncellemeZamani;

    /** Katılımı değişmez üye ve etkinlik kimliklerine bağlar. */
    public KatilimKaydi(String kayitId, String etkinlikId, String uyeId, KatilimDurumu durum, String not) {
        this(kayitId, etkinlikId, uyeId, durum, not, LocalDateTime.now());
    }

    /** Katılımı değişmez üye ve etkinlik kimliklerine bağlar. */
    public KatilimKaydi(String kayitId, String etkinlikId, String uyeId,
                        KatilimDurumu durum, String not, LocalDateTime guncellemeZamani) {
        if (kayitId == null || kayitId.trim().isEmpty()) {
            throw new IllegalArgumentException("Katılım kaydı ID boş olamaz.");
        }
        this.kayitId = kayitId.trim();
        if (etkinlikId == null || etkinlikId.isBlank() || uyeId == null || uyeId.isBlank()) {
            throw new IllegalArgumentException("Etkinlik ve üye kimlikleri zorunludur.");
        }
        this.etkinlikId = etkinlikId.trim();
        this.uyeId = uyeId.trim();
        setDurum(durum);
        this.not = (not == null) ? "" : not.trim();
        this.guncellemeZamani = (guncellemeZamani == null) ? LocalDateTime.now() : guncellemeZamani;
    }

    /** Katılım kaydının değişmez kimliğini verir. */
    public final String getKayitId() {
        return kayitId;
    }

    /** Katılımın bağlı olduğu etkinliği kimliğiyle belirtir. */
    public String getEtkinlikId() {
        return etkinlikId;
    }

    /** Katılımı bildirilen üyenin kimliğini verir. */
    public String getUyeId() {
        return uyeId;
    }

    /** Kaydın geçerli durumunu bildirir. */
    public KatilimDurumu getDurum() {
        return durum;
    }

    /** Kaydın durumunu izin verilen değerlerden biriyle günceller. */
    public void setDurum(KatilimDurumu durum) {
        if (durum == null) {
            throw new IllegalArgumentException("Katılım durumu null olamaz.");
        }
        this.durum = durum;
    }

    /** Üyenin katılım yanıtına eklediği notu verir. */
    public String getNot() {
        return not;
    }

    /** Katılım notunu temizler ve eksikse boş metin saklar. */
    public void setNot(String not) {
        this.not = (not == null) ? "" : not.trim();
    }

    /** Katılım yanıtının son değişiklik anını verir. */
    public LocalDateTime getGuncellemeZamani() {
        return guncellemeZamani;
    }

    /** Tarih verilmediğinde güncelleme anı olarak şimdiki zamanı alır. */
    public void setGuncellemeZamani(LocalDateTime guncellemeZamani) {
        this.guncellemeZamani = (guncellemeZamani == null) ? LocalDateTime.now() : guncellemeZamani;
    }

    /** Eşitlik ve depo aramasında kullanılan değişmez kimliği verir. */
    @Override
    public final String getId() {
        return kayitId;
    }

    /** Değişebilir açıklamalar yerine kalıcı kimliği karşılaştırır. */
    @Override
    public final boolean equals(Object obj) {
        return obj instanceof KatilimKaydi diger && kayitId.equalsIgnoreCase(diger.kayitId);
    }

    /** Eşit kayıtlar için aynı küme anahtarını üretir. */
    @Override
    public final int hashCode() {
        return kimlikHashKodu();
    }

    /** Konsolda gösterilecek okunabilir kayıt özetini üretir. */
    @Override
    public String toString() {
        return String.format("[%s] Etkinlik: %s | Üye: %s | Durum: %s | Güncelleme: %s%s",
                kayitId, etkinlikId, uyeId, durum.getGorunenAd(),
                TarihIslemleri.tarihSaatFormatla(guncellemeZamani),
                not.isEmpty() ? "" : " | Not: " + not);
    }
}
