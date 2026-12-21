package com.hadibiplan.model;

/**
 * Etkinlik öneri algoritmasının hesapladığı uyum sonucunu temsil eder.
 * Önemli: Bu uyum yüzdesi kullanıcılara verilmez; yalnızca etkinlik adaylarının
 * grup koşullarına uygunluğunu karşılaştırmak için kullanılır.
 */
public final class OneriSonucu {

    private final Etkinlik etkinlik;
    private final Integer ilgiUyumuYuzde;
    private final Integer butceUyumuYuzde;
    private final Integer zamanUyumuYuzde;
    private final Integer konumUyumuYuzde;
    private final double genelUyumYuzdesi;
    private final boolean kisisellestirilmisMi;
    private final boolean uygunMu;
    private final String aciklama;

    /** Adayın uyum yüzdelerini doğrular ve sonuç açıklamasını saklar. */
    public OneriSonucu(Etkinlik etkinlik, int ilgiUyumuYuzde, int butceUyumuYuzde, int zamanUyumuYuzde,
                       double genelUyumYuzdesi, boolean kisisellestirilmisMi, boolean uygunMu, String aciklama) {
        this(etkinlik, ilgiUyumuYuzde, butceUyumuYuzde, zamanUyumuYuzde, null,
                genelUyumYuzdesi, kisisellestirilmisMi, uygunMu, aciklama);
    }

    /** Eksik ölçütleri sıfırdan ayırmak için null olarak saklar. */
    public OneriSonucu(Etkinlik etkinlik, Integer ilgiUyumuYuzde, Integer butceUyumuYuzde,
                       Integer zamanUyumuYuzde, Integer konumUyumuYuzde, double genelUyumYuzdesi,
                       boolean kisisellestirilmisMi, boolean uygunMu, String aciklama) {
        this.konumUyumuYuzde = konumUyumuYuzde;
        if (etkinlik == null) {
            throw new IllegalArgumentException("Öneri sonucu için etkinlik null olamaz.");
        }
        for (Number deger : new Number[]{konumUyumuYuzde, ilgiUyumuYuzde, butceUyumuYuzde, zamanUyumuYuzde, genelUyumYuzdesi}) {
            if (deger == null) continue;
            double oran = deger.doubleValue();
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
        if (ilgiUyumuYuzde == null) return "Belirtilmedi";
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
    public Integer getIlgiUyumuYuzde() {
        return ilgiUyumuYuzde;
    }

    /** Maliyetin ortak bütçeyle uyumunu yüzde olarak verir. */
    public Integer getButceUyumuYuzde() {
        return butceUyumuYuzde;
    }

    /** Müsaitlik denetiminden gelen zaman puanını verir. */
    public Integer getZamanUyumuYuzde() {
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

    /** Konum tercihleriyle eşleşme yüzdesini verir. */
    public Integer getKonumUyumuYuzde() {
        return konumUyumuYuzde;
    }

    /** Eksik tercihi yüzde sıfırdan ayırır. */
    private static String oranMetni(Integer oran) {
        return oran == null ? "Belirtilmedi" : "%" + oran;
    }

    /** Konsolda gösterilecek okunabilir kayıt özetini üretir. */
    @Override
    public String toString() {
        if (!kisisellestirilmisMi) {
            return String.format("%s | GENEL ALTERNATİF (kişiselleştirilmiş değildir) | %.0f TL | %s",
                    etkinlik.getAd(), etkinlik.getKisiBasiMaliyet(), aciklama);
        }
        return String.format("%s | İlgi: %s | Bütçe: %s | Zaman: %s | Konum: %s | Genel uyum: %%%.1f",
                etkinlik.getAd(), oranMetni(ilgiUyumuYuzde), oranMetni(butceUyumuYuzde),
                zamanUyumuYuzde == null ? "Belirtilmedi" : zamanUyumuYuzde == 100 ? "Uygun" : "Uygun değil",
                oranMetni(konumUyumuYuzde), genelUyumYuzdesi);
    }
}
