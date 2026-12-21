package com.hadibiplan.interfaces;

import java.util.List;
import java.util.function.Predicate;

/** Kimlikli nesneler için salt okunur sorgu arayüzü. */
public interface Depo<T extends Kimlikli> {
    /** Kimliği eşleşen kaydı veya bulunamazsa null döndürür. */
    T idIleBul(String id);
    /** Dışarıdan değiştirilebilen bağımsız bir liste kopyası verir. */
    List<T> tumunuGetir();
    /** Depodaki toplam kayıt sayısını verir. */
    int boyut();

    /** Koşulu sağlayan kayıtları bağımsız bir listede toplar. */
    default List<T> filtrele(Predicate<? super T> kosul) {
        return tumunuGetir().stream().filter(kosul).toList();
    }
}
