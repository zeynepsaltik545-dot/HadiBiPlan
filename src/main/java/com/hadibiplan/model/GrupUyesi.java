package com.hadibiplan.model;

import com.hadibiplan.exception.GecersizButceException;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.Set;

/**
 * Bir arkadaş grubuna bağlı üyeyi ve etkinlik tercihlerini temsil eder.
 * equals() ve hashCode() id tabanlıdır; ArkadasGrubu içinde HashSet ile kullanılır.
 */
public class GrupUyesi extends Kullanici implements Comparable<GrupUyesi> {

    public static final double MINIMUM_BUTCE = 0.0;
    public static final double MAKSIMUM_BUTCE = 100_000.0;

    private String grupId;
    private Set<EtkinlikKategorisi> ilgiAlanlari;
    private String parolaKaydi = "";

    /** Yalnızca ilk atamada veya dosyadan yüklerken parola doğrulama kaydını alır. */
    public void ilkParolaKaydiniAta(String kayit) {
        if (!parolaKaydi.isEmpty()) throw new SecurityException("Üyenin parolası zaten tanımlı.");
        parolaKaydi = java.util.Objects.requireNonNull(kayit);
    }

    /** Kalıcılık ve oturum kontrolü için tuzlu doğrulama kaydını döndürür. */
    public String getParolaKaydi() {
        return parolaKaydi;
    }

    private String konumTercihi = "";
    private Double maksButce; // Wrapper Double: null = tercih henüz girilmedi
    private Set<DayOfWeek> musaitGunler;
    private LocalTime musaitBaslangic;
    private LocalTime musaitBitis;

    /**
     * Constructor overloading 1: Temel bilgilerle tercih girilmemiş üye oluşturur.
     */
    public GrupUyesi(String id, String adSoyad, String grupId) {
        this(id, adSoyad, "belirtilmedi@hadibiplan.local", "-", grupId, null, new HashSet<>(), new HashSet<>(), null, null);
    }

    /**
     * Constructor overloading 2: İletişim bilgileriyle üye oluşturur.
     */
    public GrupUyesi(String id, String adSoyad, String eposta, String telefon, String grupId) {
        this(id, adSoyad, eposta, telefon, grupId, null, new HashSet<>(), new HashSet<>(), null, null);
    }

    /**
     * Constructor overloading 3: Tüm tercih alanlarıyla tam üye oluşturur.
     */
    public GrupUyesi(String id, String adSoyad, String eposta, String telefon, String grupId,
                     Double maksButce, Set<EtkinlikKategorisi> ilgiAlanlari,
                     Set<DayOfWeek> musaitGunler, LocalTime musaitBaslangic, LocalTime musaitBitis) {
        super(id, adSoyad, eposta, telefon);
        this.grupId = (grupId == null || grupId.trim().isEmpty()) ? null : grupId.trim();
        this.ilgiAlanlari = (ilgiAlanlari == null) ? new HashSet<>() : new HashSet<>(Set.copyOf(ilgiAlanlari));
        this.musaitGunler = (musaitGunler == null) ? new HashSet<>() : new HashSet<>(Set.copyOf(musaitGunler));
        setMaksButce(maksButce);
        setMusaitSaatAraligi(musaitBaslangic, musaitBitis);
    }

    /** Üye listesinde kullanılacak rol adını verir. */
    @Override
    public String getRolAdi() {
        return "Grup Üyesi";
    }

    /** Rolün kullanabileceği işlemleri açıklar. */
    @Override
    public String yetkiOzetiOlustur() {
        return "Tercih düzenleme, etkinlik oylama ve katılım durumu bildirme.";
    }

    /** Boş değer konum tercihinin belirtilmediğini gösterir. */
    public String getKonumTercihi() {
        return konumTercihi;
    }

    /** Konum metnini tek satırda saklar ve kayıt ayıracını temizler. */
    public void setKonumTercihi(String konum) {
        konumTercihi = konum == null ? "" : konum.replace('|', ' ').strip().replaceAll("\\s+", " ");
    }

    /**
     * Kullanıcının herhangi bir kişiselleştirme tercihi girip girmediğini belirtir.
     */
    public boolean tercihGirildiMi() {
        return !konumTercihi.isBlank() || maksButce != null
                || !ilgiAlanlari.isEmpty()
                || !musaitGunler.isEmpty()
                || (musaitBaslangic != null && musaitBitis != null);
    }

    /**
     * Method overloading 1: Tek bir ilgi alanı ekler.
     */
    public void ilgiAlaniEkle(EtkinlikKategorisi kategori) {
        if (kategori != null) {
            this.ilgiAlanlari.add(kategori);
        }
    }

    /**
     * Method overloading 2: Birden fazla ilgi alanını toplu ekler.
     */
    public void ilgiAlaniEkle(Set<EtkinlikKategorisi> kategoriler) {
        if (kategoriler != null) {
            for (EtkinlikKategorisi kategori : kategoriler) {
                if (kategori != null) {
                    this.ilgiAlanlari.add(kategori);
                }
            }
        }
    }

    /** İlişkili grubun kimliğini verir. */
    public String getGrupId() {
        return grupId;
    }

    /** Kaydı belirtilen grupla ilişkilendirir. */
    void setGrupId(String grupId) {
        this.grupId = (grupId == null || grupId.trim().isEmpty()) ? null : grupId.trim();
    }

    /** Öneride kullanılan ilgi kategorilerinin değiştirilemez kopyasını verir. */
    public Set<EtkinlikKategorisi> getIlgiAlanlari() {
        return Set.copyOf(ilgiAlanlari);
    }

    /** İlgi alanlarını bağımsız bir kümeye kopyalar. */
    public void setIlgiAlanlari(Set<EtkinlikKategorisi> ilgiAlanlari) {
        this.ilgiAlanlari = (ilgiAlanlari == null) ? new HashSet<>() : new HashSet<>(Set.copyOf(ilgiAlanlari));
    }

    /** Üyenin kişi başı bütçe sınırını, belirtilmemişse null değerini verir. */
    public Double getMaksButce() {
        return maksButce;
    }

    /**
     * Negatif veya üst sınırı aşan bütçe için özel GecersizButceException fırlatır.
     * null değeri "henüz bütçe belirtilmedi" anlamına gelir.
     */
    public void setMaksButce(Double maksButce) {
        if (maksButce != null) {
            if (Double.isNaN(maksButce) || Double.isInfinite(maksButce)) {
                throw new GecersizButceException("Bütçe geçerli bir sayı olmalıdır.", maksButce);
            }
            if (maksButce < MINIMUM_BUTCE || maksButce > MAKSIMUM_BUTCE) {
                throw new GecersizButceException(
                        String.format("Kişi başı bütçe %.0f TL ile %.0f TL arasında olmalıdır.", MINIMUM_BUTCE, MAKSIMUM_BUTCE),
                        maksButce);
            }
        }
        this.maksButce = maksButce;
    }

    /** Haftalık müsait günlerin değiştirilemez kopyasını verir. */
    public Set<DayOfWeek> getMusaitGunler() {
        return Set.copyOf(musaitGunler);
    }

    /** Müsait günleri dışarıdaki değişikliklerden bağımsız bir kümeye alır. */
    public void setMusaitGunler(Set<DayOfWeek> musaitGunler) {
        this.musaitGunler = (musaitGunler == null) ? new HashSet<>() : new HashSet<>(Set.copyOf(musaitGunler));
    }

    /** Günlük müsaitlik aralığının alt sınırını verir. */
    public LocalTime getMusaitBaslangic() {
        return musaitBaslangic;
    }

    /** Günlük müsaitlik aralığının üst sınırını verir. */
    public LocalTime getMusaitBitis() {
        return musaitBitis;
    }

    /** Saatlerin birlikte girilmesini ve bitişin daha geç olmasını denetler. */
    public void setMusaitSaatAraligi(LocalTime baslangic, LocalTime bitis) {
        if ((baslangic == null) != (bitis == null) || (bitis != null && !bitis.isAfter(baslangic))) {
            throw new IllegalArgumentException("Müsaitlik bitiş saati, başlangıç saatinden sonra olmalıdır.");
        }
        this.musaitBaslangic = baslangic;
        this.musaitBitis = bitis;
    }

    /** Üye listesini Türkçe ad sırasına, eşit adları kimliğe göre sıralar. */
    @Override
    public int compareTo(GrupUyesi diger) {
        var siralayici = java.text.Collator.getInstance(java.util.Locale.forLanguageTag("tr"));
        int fark = siralayici.compare(getAdSoyad(), diger.getAdSoyad());
        return fark == 0 ? getId().compareToIgnoreCase(diger.getId()) : fark;
    }

    /** Konsolda gösterilecek okunabilir kayıt özetini üretir. */
    @Override
    public String toString() {
        String butceText = (maksButce == null) ? "Belirtilmedi" : String.format("%.2f TL", maksButce);
        String ilgiText = ilgiAlanlari.isEmpty() ? "Belirtilmedi" : ilgiAlanlari.toString();
        return super.toString() + " | Bütçe: " + butceText + " | İlgi: " + ilgiText;
    }
}
