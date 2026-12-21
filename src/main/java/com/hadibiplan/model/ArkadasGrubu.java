package com.hadibiplan.model;

import com.hadibiplan.interfaces.Kimlikli;

import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Bir arkadaş grubunu ve grup üyelerini (LinkedHashSet<GrupUyesi>) yöneten model sınıfı.
 */
public class ArkadasGrubu implements Kimlikli {

    private final String grupId;
    private String grupAdi;
    private String aciklama;
    private String yoneticiId;
    private LocalDate olusturmaTarihi;
    private final Set<GrupUyesi> uyeler;

    /** Grup kimliği ve sorumlusu ile yeni bir üyelik kümesi oluşturur. */
    public ArkadasGrubu(String grupId, String grupAdi, String yoneticiId) {
        this(grupId, grupAdi, "HadiBiPlan arkadaş grubu", yoneticiId, LocalDate.now());
    }

    /** Grup kimliği ve sorumlusu ile yeni bir üyelik kümesi oluşturur. */
    public ArkadasGrubu(String grupId, String grupAdi, String aciklama, String yoneticiId, LocalDate olusturmaTarihi) {
        if (grupId == null || grupId.trim().isEmpty()) {
            throw new IllegalArgumentException("Grup kimliği (ID) boş olamaz.");
        }
        this.grupId = grupId.trim();
        setGrupAdi(grupAdi);
        setAciklama(aciklama);
        this.yoneticiId = (yoneticiId == null || yoneticiId.trim().isEmpty()) ? null : yoneticiId.trim();
        this.olusturmaTarihi = (olusturmaTarihi == null) ? LocalDate.now() : olusturmaTarihi;
        this.uyeler = new LinkedHashSet<>();
    }

    /**
     * LinkedHashSet kullanarak aynı ID'li üyenin gruba tekrar eklenmesini önler.
     */
    public boolean uyeEkle(GrupUyesi uye) {
        if (uye == null || uyeler.contains(uye)
                || (uye.getGrupId() != null && !grupId.equalsIgnoreCase(uye.getGrupId()))) {
            return false;
        }
        uye.setGrupId(this.grupId);
        return uyeler.add(uye);
    }

    /** Kimliği eşleşen üyeyi çıkarır ve sonucu bildirir. */
    public boolean uyeSil(String uyeId) {
        if (uyeId == null || uyeId.trim().isEmpty()) {
            return false;
        }
        return uyeler.removeIf(u -> u.getId().equalsIgnoreCase(uyeId.trim()));
    }

    /** İlişkili grubun kimliğini verir. */
    public final String getGrupId() {
        return grupId;
    }

    /** Listelerde gösterilen grup adını verir. */
    public String getGrupAdi() {
        return grupAdi;
    }

    /** Çevre boşluklarını atar ve 2–120 karakterlik grup adını kabul eder. */
    public void setGrupAdi(String grupAdi) {
        if (grupAdi == null || grupAdi.trim().length() < 2 || grupAdi.trim().length() > 120) {
            throw new com.hadibiplan.exception.GecersizAlanException("Grup adı", 2, 120);
        }
        this.grupAdi = grupAdi.trim();
    }

    /** Kayıtla birlikte gösterilecek açıklamayı verir. */
    public String getAciklama() {
        return aciklama;
    }

    /** Açıklamanın çevresindeki boşlukları kaldırır ve eksik metni boş tutar. */
    public void setAciklama(String aciklama) {
        this.aciklama = (aciklama == null) ? "" : aciklama.trim();
    }

    /** Grubun birincil yöneticisinin üye kimliğini verir. */
    public String getYoneticiId() {
        return yoneticiId;
    }

    /** Yönetici devrinde yeni sorumlu üyenin kimliğini kaydeder. */
    public void setYoneticiId(String yoneticiId) {
        this.yoneticiId = (yoneticiId == null || yoneticiId.trim().isEmpty()) ? null : yoneticiId.trim();
    }

    /** Arkadaş grubunun kurulduğu günü verir. */
    public LocalDate getOlusturmaTarihi() {
        return olusturmaTarihi;
    }

    /** Kuruluş tarihinin boş bırakılmasını engeller. */
    public void setOlusturmaTarihi(LocalDate olusturmaTarihi) {
        if (olusturmaTarihi == null) {
            throw new IllegalArgumentException("Oluşturma tarihi null olamaz.");
        }
        this.olusturmaTarihi = olusturmaTarihi;
    }

    /** Üyeleri ekleme sırasını koruyan değiştirilemez bir kopyada sunar. */
    public Set<GrupUyesi> getUyeler() {
        return java.util.Collections.unmodifiableSet(new LinkedHashSet<>(uyeler));
    }

    /** Eşitlik ve depo aramasında kullanılan değişmez kimliği verir. */
    @Override
    public final String getId() {
        return grupId;
    }

    /** Değişebilir açıklamalar yerine kalıcı kimliği karşılaştırır. */
    @Override
    public final boolean equals(Object obj) {
        return obj instanceof ArkadasGrubu diger && grupId.equalsIgnoreCase(diger.grupId);
    }

    /** Eşit kayıtlar için aynı küme anahtarını üretir. */
    @Override
    public final int hashCode() {
        return kimlikHashKodu();
    }

    /** Konsolda gösterilecek okunabilir kayıt özetini üretir. */
    @Override
    public String toString() {
        return String.format("[%s] %s | Açıklama: %s | Üye Sayısı: %d | Oluşturulma: %s",
                grupId, grupAdi, aciklama, uyeler.size(), olusturmaTarihi);
    }
}
