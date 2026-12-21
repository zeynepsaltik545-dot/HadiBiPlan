package com.hadibiplan.model;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Set;

/**
 * Tercihlerini güncelleyebilen, etkinlik oylayabilen ve katılım durumu bildirebilen standart grup üyesi.
 */
public class StandartUye extends GrupUyesi {

    private LocalDate katilimTarihi;
    private boolean hatirlatmaIstiyorMu;
    private String kisaNot;
    private char bildirimTercihi; // 'K' = konsol özet, 'S' = sadece kritik

    /** Ortak üye bilgilerine katılım tarihi ve bildirim tercihini ekler. */
    public StandartUye(String id, String adSoyad, String grupId) {
        this(id, adSoyad, "uye@hadibiplan.local", "-", grupId,
                null, null, null, null, null,
                LocalDate.now(), true, "", 'K');
    }

    /** Ortak üye bilgilerine katılım tarihi ve bildirim tercihini ekler. */
    public StandartUye(String id, String adSoyad, String eposta, String telefon, String grupId,
                       Double maksButce, Set<EtkinlikKategorisi> ilgiAlanlari,
                       Set<DayOfWeek> musaitGunler, LocalTime musaitBaslangic, LocalTime musaitBitis,
                       LocalDate katilimTarihi, boolean hatirlatmaIstiyorMu, String kisaNot, char bildirimTercihi) {
        super(id, adSoyad, eposta, telefon, grupId, maksButce, ilgiAlanlari, musaitGunler, musaitBaslangic, musaitBitis);
        this.katilimTarihi = (katilimTarihi == null) ? LocalDate.now() : katilimTarihi;
        this.hatirlatmaIstiyorMu = hatirlatmaIstiyorMu;
        this.kisaNot = (kisaNot == null) ? "" : kisaNot.trim();
        setBildirimTercihi(bildirimTercihi);
    }

    /** Üye listesinde kullanılacak rol adını verir. */
    @Override
    public String getRolAdi() {
        return "Standart Üye";
    }

    /** Rolün kullanabileceği işlemleri açıklar. */
    @Override
    public String yetkiOzetiOlustur() {
        return super.yetkiOzetiOlustur() + " (Yönetici işlemleri yalnızca grup yöneticisindedir.)";
    }

    /** Üyenin gruba katıldığı günü verir. */
    public LocalDate getKatilimTarihi() {
        return katilimTarihi;
    }

    /** Gruba katılım tarihinin boş kalmasını engeller. */
    public void setKatilimTarihi(LocalDate katilimTarihi) {
        if (katilimTarihi == null) {
            throw new IllegalArgumentException("Katılım tarihi null olamaz.");
        }
        this.katilimTarihi = katilimTarihi;
    }

    /** Üyenin kayıtlı hatırlatma tercihini bildirir. */
    public boolean isHatirlatmaIstiyorMu() {
        return hatirlatmaIstiyorMu;
    }

    /** Üyenin hatırlatma isteğini kaydeder. */
    public void setHatirlatmaIstiyorMu(boolean hatirlatmaIstiyorMu) {
        this.hatirlatmaIstiyorMu = hatirlatmaIstiyorMu;
    }

    /** Standart üyenin kısa profil notunu verir. */
    public String getKisaNot() {
        return kisaNot;
    }

    /** Üyenin isteğe bağlı profil notunu saklar. */
    public void setKisaNot(String kisaNot) {
        this.kisaNot = (kisaNot == null) ? "" : kisaNot.trim();
    }

    /** Üyenin bildirim tercihini tek karakterle verir. */
    public char getBildirimTercihi() {
        return bildirimTercihi;
    }

    /** Bildirim kodunu K veya S değerleriyle sınırlar. */
    public void setBildirimTercihi(char bildirimTercihi) {
        char buyuk = Character.toUpperCase(bildirimTercihi);
        if (buyuk != 'K' && buyuk != 'S') {
            throw new IllegalArgumentException("Bildirim tercihi yalnızca 'K' veya 'S' olabilir.");
        }
        this.bildirimTercihi = buyuk;
    }

    /** Konsolda gösterilecek okunabilir kayıt özetini üretir. */
    @Override
    public String toString() {
        return "[ÜYE] " + super.toString() + " | Katılım: " + katilimTarihi;
    }
}
