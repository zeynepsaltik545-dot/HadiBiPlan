package com.hadibiplan.model;

/**
 * Etkinlik ve üye ilgi alanlarını temsil eden kategori enum'u.
 */
public enum EtkinlikKategorisi {
    KAFE("Kafe ve Sohbet"),
    KAMPUS("Kampüs ve Gezi"),
    OYUN("Oyun ve Masa Oyunu"),
    PIKNIK("Piknik ve Doğa"),
    SINEMA("Sinema ve Film"),
    SPOR("Spor ve Aktif Yaşam"),
    KULTUR("Kültür ve Sanat"),
    YEMEK("Yemek ve Lezzet");

    private final String gorunenAd;

    /** Sabitin menüde gösterilecek Türkçe adını saklar. */
    EtkinlikKategorisi(String gorunenAd) {
        this.gorunenAd = gorunenAd;
    }

    /** Enum sabitinin konsolda gösterilen Türkçe karşılığını verir. */
    public String getGorunenAd() {
        return gorunenAd;
    }

    /**
     * Kullanıcı girdisinden veya dosyadan güvenli kategori çözümleme.
     */
    public static EtkinlikKategorisi metindenBul(String metin) {
        if (metin == null || metin.trim().isEmpty()) {
            return null;
        }
        String temiz = metin.trim().toUpperCase(java.util.Locale.ROOT);
        for (EtkinlikKategorisi kat : values()) {
            if (kat.name().equals(temiz) || kat.gorunenAd.toUpperCase(java.util.Locale.ROOT).equals(temiz)) {
                return kat;
            }
        }
        return null;
    }
}
