package com.hadibiplan.model;

/**
 * Bir etkinliğin yaşam döngüsü durumunu belirtir.
 * SABLON durumu yalnızca varsayılan etkinlik öneri şablonları için kullanılır.
 */
public enum EtkinlikDurumu {
    SABLON("Varsayılan Şablon"),
    PLANLANDI("Planlandı"),
    TAMAMLANDI("Tamamlandı"),
    IPTAL("İptal Edildi");

    private final String gorunenAd;

    /** Sabitin menüde gösterilecek Türkçe adını saklar. */
    EtkinlikDurumu(String gorunenAd) {
        this.gorunenAd = gorunenAd;
    }

    /** Enum sabitinin konsolda gösterilen Türkçe karşılığını verir. */
    public String getGorunenAd() {
        return gorunenAd;
    }
}
