package com.hadibiplan.model;

/**
 * 52 haftalık etkinlik ve meydan okuma takibindeki tek bir haftalık öneriyi temsil eder.
 * Kişisel puan, liderlik tablosu veya başarı sıralaması kesinlikle tutulmaz.
 */
public final class HaftalikMeydanOkuma {

    private final int haftaNo;
    private final String baslik;
    private final String aciklama;
    private final EtkinlikKategorisi kategori;
    private final double tahminiButce;

    /** Hafta numarası ve tahmini bütçeyi doğrulayarak sabit bir öneri oluşturur. */
    public HaftalikMeydanOkuma(int haftaNo, String baslik, String aciklama,
                               EtkinlikKategorisi kategori, double tahminiButce) {
        if (haftaNo < 1 || haftaNo > 52) {
            throw new IllegalArgumentException("Hafta numarası 1 ile 52 arasında olmalıdır.");
        }
        this.haftaNo = haftaNo;
        if (baslik == null || baslik.isBlank()) throw new IllegalArgumentException("Başlık boş olamaz.");
        if (!Double.isFinite(tahminiButce) || tahminiButce < 0) {
            throw new com.hadibiplan.exception.GecersizButceException("Geçersiz hafta bütçesi.", tahminiButce);
        }
        this.baslik = baslik.trim();
        this.aciklama = aciklama == null ? "" : aciklama.trim();
        this.kategori = java.util.Objects.requireNonNull(kategori);
        this.tahminiButce = tahminiButce;
    }

    /** Önerinin yıllık plandaki 1–52 arasındaki sıra numarasını verir. */
    public final int getHaftaNo() {
        return haftaNo;
    }

    /** Listede gösterilecek başlığı verir. */
    public String getBaslik() {
        return baslik;
    }

    /** Kayıtla birlikte gösterilecek açıklamayı verir. */
    public String getAciklama() {
        return aciklama;
    }

    /** Etkinliği ilgi alanlarıyla eşleştirmede kullanılan kategoriyi verir. */
    public EtkinlikKategorisi getKategori() {
        return kategori;
    }

    /** Haftalık önerinin kişi başı tahmini maliyetini verir. */
    public double getTahminiButce() {
        return tahminiButce;
    }

    /** Değişebilir açıklamalar yerine kalıcı kimliği karşılaştırır. */
    @Override
    public final boolean equals(Object obj) {
        return obj instanceof HaftalikMeydanOkuma diger && haftaNo == diger.haftaNo;
    }

    /** Eşit kayıtlar için aynı küme anahtarını üretir. */
    @Override
    public final int hashCode() {
        return Integer.hashCode(haftaNo);
    }

    /** Konsolda gösterilecek okunabilir kayıt özetini üretir. */
    @Override
    public String toString() {
        return String.format("Hafta %02d: %s (%s) | Tahmini: %.0f TL - %s",
                haftaNo, baslik, kategori.getGorunenAd(), tahminiButce, aciklama);
    }
}
