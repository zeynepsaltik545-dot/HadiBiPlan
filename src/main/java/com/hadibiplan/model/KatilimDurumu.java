package com.hadibiplan.model;

/**
 * Üyenin planlanmış bir etkinliğe katılım durumunu belirtir.
 */
public enum KatilimDurumu {
    KATILIYOR("Katılıyor"),
    KATILMIYOR("Katılmıyor"),
    BELIRSIZ("Belirsiz");

    private final String gorunenAd;

    /** Sabitin menüde gösterilecek Türkçe adını saklar. */
    KatilimDurumu(String gorunenAd) {
        this.gorunenAd = gorunenAd;
    }

    /** Enum sabitinin konsolda gösterilen Türkçe karşılığını verir. */
    public String getGorunenAd() {
        return gorunenAd;
    }
}
