package com.hadibiplan.interfaces;

import com.hadibiplan.exception.OylamaException;

/**
 * Grup içi etkinlik oylama süreçlerini tanımlayan arayüz.
 */
public interface Oylanabilir {

    /**
     * Oylama oturumunu oy kullanımına açar.
     */
    void oylamayiBaslat() throws OylamaException;

    /**
     * Belirtilen üyenin seçtiği aday etkinlik için oy kaydeder.
     */
    void oyKullan(String uyeId, String etkinlikId) throws OylamaException;

    /**
     * Güncel oy dağılımını okunabilir metin olarak döndürür.
     */
    String oySonuclariniGoster();
}
