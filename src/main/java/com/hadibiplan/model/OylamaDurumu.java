package com.hadibiplan.model;

/**
 * Grup oylama oturumunun durumunu temsil eder.
 */
public enum OylamaDurumu {
    HAZIR("Başlatılmadı"),
    ACIK("Oy Kullanımına Açık"),
    KAPALI("Sonuçlandı / Kapalı");

    private final String gorunenAd;

    /** Sabitin menüde gösterilecek Türkçe adını saklar. */
    OylamaDurumu(String gorunenAd) {
        this.gorunenAd = gorunenAd;
    }

    /** Enum sabitinin konsolda gösterilen Türkçe karşılığını verir. */
    public String getGorunenAd() {
        return gorunenAd;
    }
}
