package com.hadibiplan.model;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Set;

/**
 * Grup oluşturma, üye ekleme/çıkarma ve oylama başlatma yetkilerine sahip yönetici üye.
 */
public class GrupYoneticisi extends GrupUyesi {

    private LocalDate yoneticiAtamaTarihi;
    private boolean uyeYonetimYetkisi;
    private boolean etkinlikOlusturmaYetkisi;
    private String yoneticiNotu;

    /**
     * Constructor overloading 1: Minimal bilgilerle yönetici oluşturur (this(...) kullanır).
     */
    public GrupYoneticisi(String id, String adSoyad, String grupId) {
        this(id, adSoyad, "yonetici@hadibiplan.local", "-", grupId,
                null, null, null, null, null,
                LocalDate.now(), "Grup kurucusu");
    }

    /**
     * Constructor overloading 2: Tam bilgilerle yönetici oluşturur (super(...) kullanır).
     */
    public GrupYoneticisi(String id, String adSoyad, String eposta, String telefon, String grupId,
                          Double maksButce, Set<EtkinlikKategorisi> ilgiAlanlari,
                          Set<DayOfWeek> musaitGunler, LocalTime musaitBaslangic, LocalTime musaitBitis,
                          LocalDate yoneticiAtamaTarihi, String yoneticiNotu) {
        super(id, adSoyad, eposta, telefon, grupId, maksButce, ilgiAlanlari, musaitGunler, musaitBaslangic, musaitBitis);
        this.yoneticiAtamaTarihi = (yoneticiAtamaTarihi == null) ? LocalDate.now() : yoneticiAtamaTarihi;
        this.uyeYonetimYetkisi = true;
        this.etkinlikOlusturmaYetkisi = true;
        this.yoneticiNotu = (yoneticiNotu == null || yoneticiNotu.trim().isEmpty()) ? "Grup yöneticisi" : yoneticiNotu.trim();
    }

    /** Üye listesinde kullanılacak rol adını verir. */
    @Override
    public String getRolAdi() {
        return "Grup Yöneticisi";
    }

    /** Rolün kullanabileceği işlemleri açıklar. */
    @Override
    public String yetkiOzetiOlustur() {
        // super.metotAdi() kullanım örneği
        if (!isAktif()) return "Yönetici pasif.";
        return super.yetkiOzetiOlustur()
                + " Üye yönetimi " + (uyeYonetimYetkisi ? "açık" : "kapalı")
                + ", etkinlik oluşturma " + (etkinlikOlusturmaYetkisi ? "açık" : "kapalı") + ".";
    }

    /** Yöneticinin göreve başladığı günü verir. */
    public LocalDate getYoneticiAtamaTarihi() {
        return yoneticiAtamaTarihi;
    }

    /** Atama gününün boş bırakılmasını engeller. */
    public void setYoneticiAtamaTarihi(LocalDate yoneticiAtamaTarihi) {
        if (yoneticiAtamaTarihi == null) {
            throw new IllegalArgumentException("Yönetici atama tarihi null olamaz.");
        }
        this.yoneticiAtamaTarihi = yoneticiAtamaTarihi;
    }

    /** Üye yönetimi yetkisinin tanımlı olup olmadığını bildirir. */
    public boolean isUyeYonetimYetkisi() {
        return uyeYonetimYetkisi;
    }

    /** Üye yönetimi yetki işaretini ayarlar. */
    public void setUyeYonetimYetkisi(boolean uyeYonetimYetkisi) {
        this.uyeYonetimYetkisi = uyeYonetimYetkisi;
    }

    /** Etkinlik oluşturma yetkisinin tanımlı olup olmadığını bildirir. */
    public boolean isEtkinlikOlusturmaYetkisi() {
        return etkinlikOlusturmaYetkisi;
    }

    /** Etkinlik oluşturma yetki işaretini ayarlar. */
    public void setEtkinlikOlusturmaYetkisi(boolean etkinlikOlusturmaYetkisi) {
        this.etkinlikOlusturmaYetkisi = etkinlikOlusturmaYetkisi;
    }

    /** Yöneticinin görevine ilişkin notu verir. */
    public String getYoneticiNotu() {
        return yoneticiNotu;
    }

    /** Yöneticiye ait isteğe bağlı notu saklar. */
    public void setYoneticiNotu(String yoneticiNotu) {
        this.yoneticiNotu = (yoneticiNotu == null) ? "" : yoneticiNotu.trim();
    }

    /** Konsolda gösterilecek okunabilir kayıt özetini üretir. */
    @Override
    public String toString() {
        return "[YÖNETİCİ] " + super.toString() + " | Atama: " + yoneticiAtamaTarihi;
    }
}
