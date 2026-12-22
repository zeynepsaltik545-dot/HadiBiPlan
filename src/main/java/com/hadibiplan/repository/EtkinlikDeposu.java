package com.hadibiplan.repository;

import com.hadibiplan.model.Etkinlik;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import com.hadibiplan.interfaces.Depo;
import java.util.Collection;

/**
 * Bounded type parametreli (<T extends Etkinlik>) generic depo sınıfı.
 * Etkinlik ve alt sınıf nesnelerinin ekleme, silme, arama ve sıralama işlemlerini yönetir.
 */
public final class EtkinlikDeposu<T extends Etkinlik> implements Depo<T> {

    private final List<T> kayitlar;

    /** Boş veya verilen etkinliklerden oluşan bir depo başlatır. */
    public EtkinlikDeposu() {
        this.kayitlar = new ArrayList<>();
    }

    /** Kimliği benzersiz olan etkinliği depoya ekler. */
    public synchronized boolean ekle(T etkinlik) {
        if (etkinlik == null || idIleBul(etkinlik.getId()) != null) {
            return false;
        }
        return kayitlar.add(etkinlik);
    }

    /** Mevcut konumu koruyarak kaydı değiştirir ve eski kaydı döndürür. */
    synchronized T degistir(T yeni) {
        int i = kayitlar.indexOf(yeni);
        if (i < 0) throw new IllegalArgumentException("Etkinlik bulunamadı.");
        return kayitlar.set(i, yeni);
    }

    synchronized void geriEkle(int sira, T etkinlik) {
        kayitlar.add(sira, etkinlik);
    }

    /** Kimliğe göre siler ve bir kaydın kaldırılıp kaldırılmadığını bildirir. */
    public synchronized boolean sil(String etkinlikId) {
        if (etkinlikId == null) {
            return false;
        }
        return kayitlar.removeIf(e -> e.kimligiEslesir(etkinlikId));
    }

    /** Kimliği eşleşen kaydı veya bulunamazsa null döndürür. */
    @Override
    public synchronized T idIleBul(String etkinlikId) {
        if (etkinlikId == null || etkinlikId.trim().isEmpty()) {
            return null;
        }
        for (T e : kayitlar) {
            if (e.kimligiEslesir(etkinlikId)) {
                return e;
            }
        }
        return null;
    }

    /** Dışarıdan değiştirilebilen bağımsız bir liste kopyası verir. */
    @Override
    public synchronized List<T> tumunuGetir() {
        return new ArrayList<>(kayitlar);
    }

    /** Boş veya verilen etkinliklerden oluşan bir depo başlatır. */
    public EtkinlikDeposu(Collection<? extends T> kaynak) {
        this();
        for (T etkinlik : kaynak) {
            if (!ekle(etkinlik)) throw new IllegalArgumentException("Boş veya tekrarlı etkinlik.");
        }
    }

    /** Depodaki sırayı değiştirmeden karşılaştırıcıya göre sıralar. */
    public List<T> siraliGetir(Comparator<? super T> karsilastirici) {
        List<T> kopya = tumunuGetir();
        kopya.sort(karsilastirici);
        return kopya;
    }

    /** Yeniden yükleme öncesi bellekteki etkinlikleri kaldırır. */
    public synchronized void temizle() {
        kayitlar.clear();
    }

    /** Depodaki toplam kayıt sayısını verir. */
    @Override
    public synchronized int boyut() {
        return kayitlar.size();
    }
}
