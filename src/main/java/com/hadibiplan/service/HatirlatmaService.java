package com.hadibiplan.service;

import com.hadibiplan.model.Etkinlik;
import com.hadibiplan.interfaces.Hatirlatilabilir;
import com.hadibiplan.repository.VeriYonetimi;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Yaklaşan planlanmış etkinlikleri arka planda kontrol eden servis sınıfı.
 * Varsayılan şablonlar (tarihsiz öneriler) için asla hatırlatma oluşturulmaz.
 */
public class HatirlatmaService {

    public static final long VARSAYILAN_ARALIK_MS = 15_000L;

    private final VeriYonetimi veri;
    private final java.util.function.Consumer<String> bildir;
    private volatile HatirlatmaThread arkaPlanThread;

    /** İşlemlerde kullanılacak ortak servis ve veri bağımlılıklarını bağlar. */
    public HatirlatmaService(VeriYonetimi veri) {
        this(veri, mesaj -> System.out.println("\n  >> " + mesaj));
    }

    /** İşlemlerde kullanılacak ortak servis ve veri bağımlılıklarını bağlar. */
    public HatirlatmaService(VeriYonetimi veri, java.util.function.Consumer<String> bildir) {
        this.veri = veri;
        this.bildir = java.util.Objects.requireNonNull(bildir);
    }

    /**
     * Thread sınıfını extend ederek arka planda yaklaşan etkinlikleri tarar.
     */
    public class HatirlatmaThread extends Thread {

        private volatile boolean calisiyor;
        private final long kontrolAraligiMs;

        /** Arka plan taramasının bekleme süresini belirler. */
        public HatirlatmaThread(long kontrolAraligiMs) {
            super("HadiBiPlan-HatirlatmaThread");
            this.kontrolAraligiMs = kontrolAraligiMs;
            this.calisiyor = true;
            setDaemon(true);
        }

        /** Çalışma bayrağını indirir ve uyuyan görevi uyandırır. */
        public void durdur() {
            this.calisiyor = false;
            this.interrupt();
        }

        /** Durdurulana kadar yaklaşan planları aralıklı olarak denetler. */
        @Override
        public void run() {
            while (calisiyor) {
                List<String> mesajlar = yaklasanlariKontrolEt(LocalDateTime.now());
                mesajlar.forEach(bildir);
                try {
                    Thread.sleep(kontrolAraligiMs);
                } catch (InterruptedException e) {
                    if (!calisiyor) {
                        break;
                    }
                }
            }
        }
    }

    /** Zaten çalışmıyorsa tek bir hatırlatma görevi başlatır. */
    public synchronized void baslat() {
        if (arkaPlanThread == null || !arkaPlanThread.isAlive()) {
            arkaPlanThread = new HatirlatmaThread(VARSAYILAN_ARALIK_MS);
            arkaPlanThread.start();
        }
    }

    /** Arka plan görevine durma isteği gönderip bitmesini bekler. */
    public synchronized void guvenliDurdur() {
        if (arkaPlanThread != null && arkaPlanThread.isAlive()) {
            arkaPlanThread.durdur();
            try {
                arkaPlanThread.join(2000L);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /**
     * Tek bir tarama gerçekleştirir; interface referansı (Hatirlatilabilir) kullanır.
     */
    public List<String> yaklasanlariKontrolEt(LocalDateTime simdi) {
        synchronized (veri) {
            return hatirlatmalariTopla(simdi);
        }
    }

    /** Süresi gelen kayıtları işaretler, yazma başarısızsa işareti geri alır. */
    private List<String> hatirlatmalariTopla(LocalDateTime simdi) {
        List<String> mesajlar = new ArrayList<>();
        List<Etkinlik> isaretlenen = new ArrayList<>();
        List<Etkinlik> tumu = veri.getEtkinlikDeposu().tumunuGetir();
        for (Etkinlik e : tumu) {
            if (e.isSablonMu() || e.getBaslangicZamani() == null) {
                continue; // Tarihsiz varsayılan şablonlar asla hatırlatılmaz
            }

            Hatirlatilabilir hedef = e;
            if (hedef.hatirlatmaZamaniGeldiMi(simdi)) {
                mesajlar.add(hedef.hatirlatmaMesajiOlustur());
                hedef.hatirlatildiOlarakIsaretle();
                isaretlenen.add(e);
            }
        }
        if (!isaretlenen.isEmpty()) {
            try {
                veri.etkinlikleriKaydet();
            } catch (java.io.UncheckedIOException ex) {
                isaretlenen.forEach(e -> e.setHatirlatildi(false));
                mesajlar.clear();
                System.err.println("[UYARI] " + ex.getMessage() + " Hatırlatma tekrar denenecek.");
            }
        }
        return mesajlar;
    }

    /** Hatırlatma iş parçacığının canlı olup olmadığını bildirir. */
    public boolean calisiyorMu() {
        return arkaPlanThread != null && arkaPlanThread.isAlive();
    }
}
