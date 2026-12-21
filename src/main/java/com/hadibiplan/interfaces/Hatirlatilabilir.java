package com.hadibiplan.interfaces;

import java.time.LocalDateTime;

/**
 * Arka plandaki hatırlatma servisi tarafından kontrol edilebilen nesneleri tanımlayan arayüz.
 */
public interface Hatirlatilabilir {

    /**
     * Verilen an itibarıyla hatırlatma zamanının gelip gelmediğini denetler.
     */
    boolean hatirlatmaZamaniGeldiMi(LocalDateTime simdi);

    /**
     * Kullanıcıya konsolda gösterilecek hatırlatma mesajını oluşturur.
     */
    String hatirlatmaMesajiOlustur();

    /**
     * Hatırlatmanın işlendiğini işaretler; aynı hatırlatmanın tekrarını önler.
     */
    void hatirlatildiOlarakIsaretle();
}
