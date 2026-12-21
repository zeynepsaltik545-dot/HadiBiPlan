package com.hadibiplan.exception;

/**
 * Oylama kurallarına aykırı işlemler (tekrarlanan oy, kapalı oylama, süresi dolmuş
 * oylama veya geçersiz aday) için fırlatılan checked (Exception tabanlı) özel istisna sınıfı.
 */
public class OylamaException extends Exception {

    @java.io.Serial
    private static final long serialVersionUID = 1L;
    private final String oylamaId;

    /** Hata mesajını ve varsa ilgili kayıt bilgisini taşır. */
    public OylamaException(String mesaj) {
        this(mesaj, null);
    }

    /** Hata mesajını ve varsa ilgili kayıt bilgisini taşır. */
    public OylamaException(String mesaj, String oylamaId) {
        this(mesaj, oylamaId, null);
    }

    /** Hata mesajını ve varsa ilgili kayıt bilgisini taşır. */
    public OylamaException(String mesaj, String oylamaId, Throwable neden) {
        super(mesaj, neden);
        this.oylamaId = oylamaId;
    }

    /** İşlemle ilişkili oylamanın kimliğini verir. */
    public String getOylamaId() {
        return oylamaId;
    }
}
