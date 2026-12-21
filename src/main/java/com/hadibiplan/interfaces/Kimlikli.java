package com.hadibiplan.interfaces;

/** Kimliği nesnenin ömrü boyunca değişmeyen kayıt. */
public interface Kimlikli {
    /** Kalıcı kayıt kimliğini verir. */
    String getId();

    /** Konsoldan gelen kimliği boşluk ve harf farklarından bağımsız karşılaştırır. */
    default boolean kimligiEslesir(String id) {
        return id != null && getId().equalsIgnoreCase(id.trim());
    }

    /** String.equalsIgnoreCase ile aynı harf dönüşümünü kullanır. */
    default int kimlikHashKodu() {
        return getId().codePoints().map(Character::toUpperCase).map(Character::toLowerCase)
                .reduce(0, (h, c) -> 31 * h + c);
    }
}
