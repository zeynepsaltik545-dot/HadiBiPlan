package com.hadibiplan.model;

/**
 * Etkinlik öneri algoritmasının hesapladığı uyum sonucunu temsil eder.
 * Önemli: Bu uyum yüzdesi kullanıcılara verilmez; yalnızca etkinlik adaylarının
 * grup koşullarına uygunluğunu karşılaştırmak için kullanılır.
 */
public final class OneriSonucu {

    private final Etkinlik etkinlik;
    private final int ilgiUyumuYuzde;
    private final int butceUyumuYuzde;
    private final int zamanUyumuYuzde;
    private final double genelUyumYuzdesi;
    private final boolean kisisellestirilmisMi;
    private final boolean uygunMu;
    private final String aciklama;

    /** Adayın uyum yüzdelerini doğrular ve sonuç açıklamasını saklar. */
    public OneriSonucu(Etkinlik etkinlik, int ilgiUyumuYuzde, int butceUyumuYuzde, int zamanUyumuYuzde,
                       double genelUyumYuzdesi, boolean kisisellestirilmisMi, boolean uygunMu, String aciklama) {
        if (etkinlik == null) {
            throw new IllegalArgumentException("Öneri sonucu için etkinlik null olamaz.");
        }
        for (double oran : new double[]{ilgiUyumuYuzde, butceUyumuYuzde, zamanUyumuYuzde, genelUyumYuzdesi}) {
            if (!Double.isFinite(oran) || oran < 0 || oran > 100) {
                throw new IllegalArgumentException("Uyum yüzdesi 0 ile 100 arasında olmalıdır.");
            }
        }
        this.etkinlik = etkinlik;
        this.ilgiUyumuYuzde = ilgiUyumuYuzde;
        this.butceUyumuYuzde = butceUyumuYuzde;
        this.zamanUyumuYuzde = zamanUyumuYuzde;
        this.genelUyumYuzdesi = genelUyumYuzdesi;
        this.kisisellestirilmisMi = kisisellestirilmisMi;
        this.uygunMu = uygunMu;
        this.aciklama = (aciklama == null) ? "" : aciklama.trim();
    }

    /** İlgi yüzdesini sözel düzeye çevirir ve genel önerileri ayırır. */
    public String getIlgiSeviyesi() {
        if (!kisisellestirilmisMi) {
            return "Genel Öneri";
        }
        if (ilgiUyumuYuzde >= 75) {
            return "Yüksek";
        } else if (ilgiUyumuYuzde >= 40) {
            return "Orta";
        }
        return "Düşük";
    }

    /** Uyum hesabının ait olduğu etkinliği verir. */
    public Etkinlik getEtkinlik() {
        return etkinlik;
    }

    /** İlgi alanı eşleşmesinin yüzde değerini verir. */
    public int getIlgiUyumuYuzde() {
        return ilgiUyumuYuzde;
    }

    /** Maliyetin ortak bütçeyle uyumunu yüzde olarak verir. */
    public int getButceUyumuYuzde() {
        return butceUyumuYuzde;
    }

    /** Müsaitlik denetiminden gelen zaman puanını verir. */
    public int getZamanUyumuYuzde() {
        return zamanUyumuYuzde;
    }

    /** Adayları sıralamak için kullanılan ağırlıklı uyum yüzdesini verir. */
    public double getGenelUyumYuzdesi() {
        return genelUyumYuzdesi;
    }

    /** Sonucun grup tercihlerine göre hesaplanıp hesaplanmadığını bildirir. */
    public boolean isKisisellestirilmisMi() {
        return kisisellestirilmisMi;
    }

    /** Adayın zorunlu öneri koşullarını karşılayıp karşılamadığını bildirir. */
    public boolean isUygunMu() {
        return uygunMu;
    }

    /** Kayıtla birlikte gösterilecek açıklamayı verir. */
    public String getAciklama() {
        return aciklama;
    }

    /** Konsolda gösterilecek okunabilir kayıt özetini üretir. */
    @Override
    public String toString() {
        if (!kisisellestirilmisMi) {
            return String.format("%s | GENEL ALTERNATİF (kişiselleştirilmiş değildir) | %.0f TL | %s",
                    etkinlik.getAd(), etkinlik.getKisiBasiMaliyet(), aciklama);
        }
        return String.format("%s | İlgi: %s (%%%d) | Bütçe: %%%d | Zaman: %%%d | Genel Uyum: %%%.0f",
                etkinlik.getAd(), getIlgiSeviyesi(), ilgiUyumuYuzde, butceUyumuYuzde, zamanUyumuYuzde, genelUyumYuzdesi);
    }
}
