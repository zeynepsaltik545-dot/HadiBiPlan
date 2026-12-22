package com.hadibiplan.service;

import com.hadibiplan.exception.GecersizButceException;
import com.hadibiplan.model.ArkadasGrubu;
import com.hadibiplan.model.EtkinlikKategorisi;
import com.hadibiplan.model.GrupUyesi;
import com.hadibiplan.model.GrupYoneticisi;
import com.hadibiplan.model.StandartUye;
import com.hadibiplan.repository.VeriYonetimi;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Arkadaş gruplarını, üyelerini ve üye tercihlerini yöneten servis sınıfı.
 */
public class GrupService {

    private final VeriYonetimi veri;

    /** İşlemlerde kullanılacak ortak servis ve veri bağımlılıklarını bağlar. */
    public GrupService(VeriYonetimi veri) {
        this.veri = veri;
    }

    /** En büyük mevcut sıra numarasından sonraki kayıt kimliğini üretir. */
    public String yeniGrupIdUret() {
        int maks = 0;
        for (String id : veri.getGruplar().keySet()) {
            if (id.startsWith("GRP-")) {
                try {
                    int n = Integer.parseInt(id.substring(4));
                    if (n > maks) {
                        maks = n;
                    }
                } catch (NumberFormatException ignored) {
                    // Özel formatlı ID varsa atla
                }
            }
        }
        return veri.yeniIdUret("GRP", maks + 1);
    }

    /** En büyük mevcut sıra numarasından sonraki kayıt kimliğini üretir. */
    public String yeniUyeIdUret() {
        int maks = 0;
        for (Collection<GrupUyesi> liste : veri.getGrupUyeleriMap().values()) {
            for (GrupUyesi u : liste) {
                if (u.getId().startsWith("UYE-")) {
                    try {
                        int n = Integer.parseInt(u.getId().substring(4));
                        if (n > maks) {
                            maks = n;
                        }
                    } catch (NumberFormatException ignored) {
                    }
                }
            }
        }
        return veri.yeniIdUret("UYE", maks + 1);
    }

    private volatile GrupUyesi oturum;

    /** Silinen, yeniden yüklenen veya pasifleşen hesapların oturumunu geçersiz kılar. */
    public GrupUyesi oturumSahibi() {
        var uye = oturum;
        return uye != null && uye.isAktif() && uyeBul(uye.getGrupId(), uye.getId()) == uye ? uye : null;
    }

    /** Yerel bakım komutu yalnızca henüz parolası olmayan eski hesapları etkinleştirir. */
    public void ilkParolaAta(String id, char[] parola) {
        var uye = herhangiGruptanUyeBul(id);
        if (uye == null || !uye.isAktif()) throw new IllegalArgumentException("Aktif üye bulunamadı.");
        if (!uye.getParolaKaydi().isEmpty()) throw new SecurityException("Üyenin parolası zaten tanımlı.");
        uye.ilkParolaKaydiniAta(Parola.olustur(parola));
        veri.tumVerileriKaydet();
    }

    /** Başarısız hesap değişiminde eski yetkileri de kaldırır. */
    public void girisYap(String id, char[] parola) {
        oturum = null;
        var uye = herhangiGruptanUyeBul(id);
        if (uye == null || !uye.isAktif() || !Parola.dogru(uye.getParolaKaydi(), parola)) {
            throw new SecurityException("Üye veya parola geçersiz. Eski kayıtlarda ilk parola ataması gerekir.");
        }
        oturum = uye;
    }

    /** Mevcut kullanıcının yetkilerini bırakır. */
    public void cikisYap() {
        oturum = null;
    }

    /** Tercih, oy ve katılım için doğrulanmış kullanıcıyı zorunlu tutar. */
    void kendisiOlmali(GrupUyesi uye) {
        if (uye == null || uye != oturumSahibi()) throw new SecurityException("Kendi hesabınızla giriş yapın (13).");
    }

    /** Grup kapsamındaki işlemi yapan yöneticinin güncel üyeliğini ve rolünü sınar. */
    GrupYoneticisi yoneticiDogrula(String grupId) {
        var grup = grupBul(grupId);
        if (grup == null) throw new IllegalArgumentException("Grup bulunamadı.");
        return aktifYonetici(grup);
    }

    /** Grup sorumlusunu ve oturum açan yöneticiyi ayrı ayrı denetler. */
    private GrupYoneticisi aktifYonetici(ArkadasGrubu grup) {
        var sorumlu = uyeBul(grup.getId(), grup.getYoneticiId());
        if (!(sorumlu instanceof GrupYoneticisi yonetici) || !yonetici.isAktif()) {
            throw new SecurityException("Grubun aktif bir yöneticisi bulunamadı.");
        }
        if (!(oturumSahibi() instanceof GrupYoneticisi islemYapan)
                || uyeBul(grup.getId(), islemYapan.getId()) != islemYapan) {
            throw new SecurityException("Bu grubun yöneticisi olarak giriş yapın (13).");
        }
        return islemYapan;
    }

    /** Yetkisiz kullanıcıya yeni üyeden parola istemeden önce uyarı verir. */
    public void uyeEklemeIzniDogrula(String grupId) {
        var grup = grupBul(grupId);
        if (grup == null) throw new IllegalArgumentException("Grup bulunamadı.");
        uyeYonetiminiDogrula(grup);
    }

    /** Üye kayıtlarını değiştirmeden önce oturumdaki yöneticinin iznini denetler. */
    private void uyeYonetiminiDogrula(ArkadasGrubu grup) {
        if (!aktifYonetici(grup).isUyeYonetimYetkisi()) {
            throw new SecurityException("Grup yöneticisinin üye yönetimi yetkisi kapalı.");
        }
    }

    /** Grup planı oluşturacak servise yalnızca izin verilmiş grubu döndürür. */
    ArkadasGrubu planlamaIcinGrupBul(String grupId) {
        var grup = grupBul(grupId);
        if (grup == null) throw new IllegalArgumentException("Grup bulunamadı.");
        if (!aktifYonetici(grup).isEtkinlikOlusturmaYetkisi()) {
            throw new SecurityException("Grup yöneticisinin etkinlik oluşturma yetkisi kapalı.");
        }
        return grup;
    }

    /** Grubu ilk yöneticiyle birlikte kaydeder. */
    public ArkadasGrubu grupOlustur(String ad, String aciklama, String yoneticiAd) {
        return grupOlustur(ad, aciklama, yoneticiAd, null);
    }

    /** Kurucunun parolasını ilk kayıtta saklar ve başarılı kayıttan sonra oturumunu açar. */
    public ArkadasGrubu grupOlustur(String ad, String aciklama, String yoneticiAd, char[] parola) {
        String grupId = yeniGrupIdUret();
        String yoneticiId = yeniUyeIdUret();
        ArkadasGrubu grup = new ArkadasGrubu(grupId, ad, aciklama, yoneticiId, java.time.LocalDate.now());
        GrupYoneticisi yonetici = new GrupYoneticisi(yoneticiId, yoneticiAd, grupId);
        if (parola != null) yonetici.ilkParolaKaydiniAta(Parola.olustur(parola));
        grup.uyeEkle(yonetici);

        veri.grupEkle(grup);
        veri.tumVerileriKaydet();
        oturum = yonetici;
        return grup;
    }

    /** Girilen ad ve açıklama değişikliklerini kaydeder. */
    public boolean grupGuncelle(String grupId, String yeniAd, String yeniAciklama) {
        ArkadasGrubu grup = grupBul(grupId);
        if (grup == null) {
            return false;
        }
        aktifYonetici(grup);
        synchronized (veri) {
            String ad = grup.getGrupAdi();
            String aciklama = grup.getAciklama();
            veri.geriAlmaliKaydet(() -> {
                if (yeniAd != null && !yeniAd.trim().isEmpty()) {
                    grup.setGrupAdi(yeniAd);
                }
                if (yeniAciklama != null) {
                    grup.setAciklama(yeniAciklama);
                }
                veri.gruplariKaydet();
            }, () -> {
                grup.setGrupAdi(ad);
                grup.setAciklama(aciklama);
            });
        }
        return true;
    }

    /** Grup ve bağlı kayıtların silinmesini kalıcı hale getirir. */
    public boolean grupSil(String grupId) {
        ArkadasGrubu silinen = grupBul(grupId);
        if (silinen == null) {
            return false;
        }
        if (!aktifYonetici(silinen).getId().equals(silinen.getYoneticiId()))
            throw new SecurityException("Grubu yalnızca birincil yönetici silebilir.");
        veri.grupKaydiniSil(silinen.getGrupId());
        veri.tumVerileriKaydet();
        return true;
    }

    /** Kimliği eşleşen grubu bulur. */
    public ArkadasGrubu grupBul(String grupId) {
        if (grupId == null) {
            return null;
        }
        for (Map.Entry<String, ArkadasGrubu> entry : veri.getGruplar().entrySet()) {
            if (entry.getKey().equalsIgnoreCase(grupId.trim())) {
                return entry.getValue();
            }
        }
        return null;
    }

    /** Grup listesinin bağımsız bir kopyasını verir. */
    public List<ArkadasGrubu> tumGruplariGetir() {
        return new ArrayList<>(veri.getGruplar().values());
    }

    /**
     * Method overloading 1: Minimal bilgilerle standart üye ekler.
     */
    public GrupUyesi uyeEkle(String grupId, String adSoyad, boolean yoneticiMi) {
        return uyeEkle(grupId, adSoyad, "belirtilmedi@hadibiplan.local", "-", yoneticiMi);
    }

    /**
     * Method overloading 2: İletişim bilgileriyle üye ekler.
     */
    public GrupUyesi uyeEkle(String grupId, String adSoyad, String eposta, String telefon, boolean yoneticiMi) {
        return uyeEkle(grupId, adSoyad, eposta, telefon, yoneticiMi, null);
    }

    /** Üyeyi ilk parola kaydıyla birlikte ekler. */
    public GrupUyesi uyeEkle(String grupId, String adSoyad, String eposta, String telefon,
                             boolean yoneticiMi, char[] parola) {
        ArkadasGrubu grup = grupBul(grupId);
        if (grup == null) {
            throw new IllegalArgumentException("Grup bulunamadı: " + grupId);
        }
        uyeYonetiminiDogrula(grup);
        String uyeId = yeniUyeIdUret();
        GrupUyesi yeniUye = yoneticiMi
                ? new GrupYoneticisi(uyeId, adSoyad, grup.getGrupId())
                : new StandartUye(uyeId, adSoyad, grup.getGrupId());
        if (eposta != null && !eposta.trim().isEmpty()) {
            yeniUye.setEposta(eposta);
        }
        if (telefon != null && !telefon.trim().isEmpty()) {
            yeniUye.setTelefon(telefon);
        }
        if (parola != null) yeniUye.ilkParolaKaydiniAta(Parola.olustur(parola));
        synchronized (veri) {
            if (!grup.uyeEkle(yeniUye)) throw new IllegalArgumentException("Üye eklenemedi.");
            veri.geriAlmaliKaydet(veri::uyeleriKaydet, () -> grup.uyeSil(uyeId));
        }
        return yeniUye;
    }

    /** Kimliği eşleşen üyeyi çıkarır ve sonucu bildirir. */
    public boolean uyeSil(String grupId, String uyeId) {
        ArkadasGrubu grup = grupBul(grupId);
        if (grup == null) {
            return false;
        }
        uyeYonetiminiDogrula(grup);
        String temizUyeId = uyeId == null ? "" : uyeId.trim();
        if (temizUyeId.equalsIgnoreCase(grup.getYoneticiId()) && oturumSahibi() != uyeBul(grupId, temizUyeId))
            throw new SecurityException("Birincil yönetici başka bir yönetici tarafından silinemez.");
        if (veri.getKatilimKayitlari().stream().anyMatch(k -> k.getUyeId().equalsIgnoreCase(temizUyeId))
                || veri.getOylamalar().values().stream().anyMatch(o -> o.getUyeOylari().keySet().stream()
                        .anyMatch(temizUyeId::equalsIgnoreCase))) {
            throw new IllegalArgumentException("Oy veya katılım kaydı olan üye silinemez.");
        }
        if (temizUyeId.equalsIgnoreCase(grup.getYoneticiId()) && grup.getUyeler().size() == 1) {
            throw new IllegalArgumentException("Tek yöneticiyi kaldırmadan önce gruba bir üye ekleyin.");
        }
        if (grup.uyeSil(temizUyeId)) {
            if (temizUyeId.equalsIgnoreCase(grup.getYoneticiId())) {
                var kalanlar = grup.getUyeler();
                var aday = kalanlar.stream().filter(GrupYoneticisi.class::isInstance).findFirst()
                        .orElseGet(() -> kalanlar.stream().findFirst().orElse(null));
                if (aday != null && !(aday instanceof GrupYoneticisi)) {
                    var yonetici = new GrupYoneticisi(aday.getId(), aday.getAdSoyad(), aday.getEposta(),
                            aday.getTelefon(), grup.getId(), aday.getMaksButce(), aday.getIlgiAlanlari(),
                            aday.getMusaitGunler(), aday.getMusaitBaslangic(), aday.getMusaitBitis(),
                            java.time.LocalDate.now(), "Yönetici değişikliği");
                    yonetici.ilkParolaKaydiniAta(aday.getParolaKaydi());
                    yonetici.setAktif(aday.isAktif());
                    yonetici.setKonumTercihi(aday.getKonumTercihi());
                    grup.uyeSil(aday.getId());
                    grup.uyeEkle(yonetici);
                }
                grup.setYoneticiId(aday == null ? null : aday.getId());
            }
            veri.tumVerileriKaydet();
            return true;
        }
        return false;
    }

    /** Girilen iletişim ve ad değişikliklerini kaydeder. */
    public boolean uyeBilgiGuncelle(String grupId, String uyeId, String yeniAd, String yeniEposta, String yeniTelefon) {
        GrupUyesi uye = uyeBul(grupId, uyeId);
        if (uye == null) {
            return false;
        }
        uyeYonetiminiDogrula(grupBul(grupId));
        synchronized (veri) {
            String ad = uye.getAdSoyad();
            String eposta = uye.getEposta();
            String telefon = uye.getTelefon();
            uye.bilgileriGuncelle(yeniAd, yeniEposta, yeniTelefon);
            veri.geriAlmaliKaydet(veri::uyeleriKaydet, () -> uye.bilgileriGuncelle(ad, eposta, telefon));
        }
        return true;
    }

    /** Üyelik kümesini değiştirmeden listeleme için kopyalar. */
    public List<GrupUyesi> grupUyeleriniGetir(String grupId) {
        ArkadasGrubu grup = grupBul(grupId);
        if (grup == null) {
            return new ArrayList<>();
        }
        return new ArrayList<>(grup.getUyeler());
    }

    /** Öneri, oylama ve planlamada yalnızca aktif üyeler hesaba katılır. */
    List<GrupUyesi> aktifUyeler(String grupId) {
        if (grupId == null) return List.of();
        return grupUyeleriniGetir(grupId).stream().filter(GrupUyesi::isAktif).toList();
    }

    /** Üye kimliğini yalnızca belirtilen grup içinde arar. */
    public GrupUyesi uyeBul(String grupId, String uyeId) {
        if (uyeId == null) return null;
        for (GrupUyesi u : grupUyeleriniGetir(grupId)) {
            if (u.getId().equalsIgnoreCase(uyeId.trim())) {
                return u;
            }
        }
        return null;
    }

    /** Ortak etkinlikler için tüm gruplarda üyeyi arar. */
    public GrupUyesi herhangiGruptanUyeBul(String uyeId) {
        if (uyeId == null) {
            return null;
        }
        for (List<GrupUyesi> liste : veri.getGrupUyeleriMap().values()) {
            for (GrupUyesi u : liste) {
                if (u.getId().equalsIgnoreCase(uyeId.trim())) {
                    return u;
                }
            }
        }
        return null;
    }

    /** Müsaitlik aralığını doğrular, tercihleri kaydeder. */
    public void uyeTercihGuncelle(String grupId, String uyeId, Double maksButce,
                                   Set<EtkinlikKategorisi> ilgiAlanlari,
                                   Set<DayOfWeek> musaitGunler,
                                   LocalTime baslangic, LocalTime bitis) throws GecersizButceException {
        uyeTercihGuncelle(grupId, uyeId, maksButce, ilgiAlanlari, musaitGunler, baslangic, bitis, null);
    }

    /** Konum null ise önceki tercihi korur, boş metinse tercihi kaldırır. */
    public void uyeTercihGuncelle(String grupId, String uyeId, Double maksButce,
                                   Set<EtkinlikKategorisi> ilgiAlanlari,
                                   Set<DayOfWeek> musaitGunler,
                                   LocalTime baslangic, LocalTime bitis, String konum) throws GecersizButceException {
        uyeTercihGuncelle(grupId, uyeId, maksButce, ilgiAlanlari, musaitGunler, baslangic, bitis, konum, null);
    }

    /** Bildirim seçimini diğer tercihlerle birlikte kaydeder. Boş seçim eski ayarı korur. */
    public void uyeTercihGuncelle(String grupId, String uyeId, Double maksButce,
                                  Set<EtkinlikKategorisi> ilgiAlanlari, Set<DayOfWeek> musaitGunler,
                                  LocalTime baslangic, LocalTime bitis, String konum, String bildirim) {
        if (bildirim != null && !bildirim.isBlank() && !bildirim.matches("[KkSs0]")) {
            throw new IllegalArgumentException("Bildirim seçimi K, S veya 0 olmalıdır.");
        }
        GrupUyesi uye = uyeBul(grupId, uyeId);
        if (uye == null) {
            throw new IllegalArgumentException("Üye bulunamadı: " + uyeId);
        }
        if ((baslangic == null) != (bitis == null) || (bitis != null && !bitis.isAfter(baslangic))) {
            throw new IllegalArgumentException("Müsaitlik aralığı geçersiz.");
        }
        kendisiOlmali(uye);
        synchronized (veri) {
            var eskiButce = uye.getMaksButce();
            var eskiKonum = uye.getKonumTercihi();
            var eskiIlgi = uye.getIlgiAlanlari();
            var eskiGunler = uye.getMusaitGunler();
            var eskiBaslangic = uye.getMusaitBaslangic();
            var eskiBitis = uye.getMusaitBitis();
            boolean hatirlat = uye instanceof StandartUye s && s.isHatirlatmaIstiyorMu();
            char tercih = uye instanceof StandartUye s ? s.getBildirimTercihi() : 'K';
            veri.geriAlmaliKaydet(() -> {
                uye.setMaksButce(maksButce);
                if (konum != null) uye.setKonumTercihi(konum);
                if (ilgiAlanlari != null) {
                    uye.setIlgiAlanlari(ilgiAlanlari);
                }
                if (musaitGunler != null) {
                    uye.setMusaitGunler(musaitGunler);
                }
                if (baslangic != null && bitis != null) {
                    uye.setMusaitSaatAraligi(baslangic, bitis);
                }
                if (uye instanceof StandartUye s && bildirim != null && !bildirim.isBlank()) {
                    s.setHatirlatmaIstiyorMu(!bildirim.equals("0"));
                    if (s.isHatirlatmaIstiyorMu()) s.setBildirimTercihi(bildirim.charAt(0));
                }
                veri.uyeleriKaydet();
            }, () -> {
                uye.setMaksButce(eskiButce);
                uye.setKonumTercihi(eskiKonum);
                uye.setIlgiAlanlari(eskiIlgi);
                uye.setMusaitGunler(eskiGunler);
                uye.setMusaitSaatAraligi(eskiBaslangic, eskiBitis);
                if (uye instanceof StandartUye s) {
                    s.setHatirlatmaIstiyorMu(hatirlat);
                    s.setBildirimTercihi(tercih);
                }
            });
        }
    }

    /**
     * instanceof ile güvenli downcasting örneği: üyenin alt sınıfına özel rol notunu döndürür.
     */
    public String uyeDetayliRolMetni(GrupUyesi uye) {
        if (uye instanceof GrupYoneticisi) {
            GrupYoneticisi yonetici = (GrupYoneticisi) uye;
            return "Yönetici | Atama: " + yonetici.getYoneticiAtamaTarihi()
                    + " | " + yonetici.yetkiOzetiOlustur() + " | Not: " + yonetici.getYoneticiNotu();
        } else if (uye instanceof StandartUye) {
            StandartUye standart = (StandartUye) uye;
            return "Standart Üye | Katılım: " + standart.getKatilimTarihi()
                    + " | Bildirim: " + (standart.isHatirlatmaIstiyorMu() ? standart.getBildirimTercihi() : "Kapalı");
        }
        return uye.getRolAdi();
    }

    /** Öneri ve oylama için bildirilen en düşük kişi başı sınırı, bütçe yoksa null döndürür. */
    static Double ortakButceSiniri(List<GrupUyesi> uyeler) {
        return uyeler.stream().map(GrupUyesi::getMaksButce)
                .filter(java.util.Objects::nonNull).min(Double::compare).orElse(null);
    }
}
