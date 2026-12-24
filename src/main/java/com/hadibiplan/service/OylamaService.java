package com.hadibiplan.service;

import com.hadibiplan.exception.OylamaException;
import com.hadibiplan.model.Etkinlik;
import com.hadibiplan.model.Oylama;
import com.hadibiplan.model.OylamaDurumu;
import com.hadibiplan.interfaces.Oylanabilir;
import com.hadibiplan.repository.VeriYonetimi;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Grup oylamalarını ve Runnable tabanlı eşzamanlı oy kullanma testini yöneten servis sınıfı.
 */
public class OylamaService {

    private final VeriYonetimi veri;
    private final GrupService grupService;

    /** İşlemlerde kullanılacak ortak servis ve veri bağımlılıklarını bağlar. */
    public OylamaService(VeriYonetimi veri) {
        this(veri, new GrupService(veri));
    }

    /** İşlemlerde kullanılacak ortak servis ve veri bağımlılıklarını bağlar. */
    public OylamaService(VeriYonetimi veri, GrupService grupService) {
        this.veri = veri;
        this.grupService = grupService;
    }

    /** Grup bütçesine uyan gelecekteki ortak ve gruba ait planları oylamaya sunar. */
    public List<Etkinlik> uygunAdaylar(String grupId) {
        return new OneriService(veri, grupService).oylanabilirPlanlar(grupId);
    }

    /** Seçimi doğrular, adayların giriş sırasını korur. */
    private static List<Etkinlik> secilenAdaylar(List<Etkinlik> uygun, List<String> kimlikler) throws OylamaException {
        if (kimlikler == null) throw new OylamaException("Aday listesi eksik.");
        List<Etkinlik> secilen = new ArrayList<>();
        for (String aday : kimlikler) {
            var etkinlik = uygun.stream().filter(e -> e.getId().equalsIgnoreCase(aday))
                    .findFirst().orElseThrow(() -> new OylamaException("Grup bütçesine veya oylama koşullarına uymayan aday: " + aday));
            if (!secilen.contains(etkinlik)) secilen.add(etkinlik);
        }
        if (secilen.size() < 2) throw new OylamaException("En az iki farklı etkinlik seçin.");
        return secilen;
    }

    public static Etkinlik ilkAday(List<Etkinlik> uygun, List<String> kimlikler) throws OylamaException {
        return ilkAday(secilenAdaylar(uygun, kimlikler));
    }

    private static Etkinlik ilkAday(List<Etkinlik> secilen) {
        return java.util.Collections.min(secilen, java.util.Comparator.comparing(Etkinlik::getBaslangicZamani));
    }

    public static void bitisDogrula(LocalDateTime bitis, LocalDateTime ilkBaslangic) throws OylamaException {
        if (bitis == null || !bitis.isAfter(LocalDateTime.now()))
            throw new OylamaException("Oylama bitişi şu andan sonra olmalıdır.");
        if (!bitis.isBefore(ilkBaslangic))
            throw new OylamaException("Oylama ilk etkinlik başlamadan önce bitmelidir.");
    }

    /** En büyük mevcut sıra numarasından sonraki kayıt kimliğini üretir. */
    public String yeniOylamaIdUret() {
        int maks = 0;
        for (String id : veri.getOylamalar().keySet()) {
            if (id.startsWith("OYL-")) {
                try {
                    int n = Integer.parseInt(id.substring(4));
                    if (n > maks) {
                        maks = n;
                    }
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return veri.yeniIdUret("OYL", maks + 1);
    }

    /** Grubu ve adayları doğruladıktan sonra oylamayı açar. */
    public Oylama oylamaOlustur(String grupId, String baslik, LocalDateTime bitisTarihi,
                                List<String> adayEtkinlikIdleri) throws OylamaException {
        return oylamaOlustur(grupId, baslik, bitisTarihi, adayEtkinlikIdleri, Oylama.VARSAYILAN_OY_DEGISTIRME_IZNI);
    }

    /** Grubu ve adayları doğruladıktan sonra oylamayı açar. */
    public Oylama oylamaOlustur(String grupId, String baslik, LocalDateTime bitisTarihi,
                                List<String> adayEtkinlikIdleri, boolean oyDegistirmeIzni) throws OylamaException {
        if (grupService.grupBul(grupId) == null) {
            throw new OylamaException("Oylama oluşturmak için geçerli bir grup bulunamadı: " + grupId);
        }
        grupService.yoneticiDogrula(grupId);
        String id = yeniOylamaIdUret();
        var secilen = secilenAdaylar(uygunAdaylar(grupId), adayEtkinlikIdleri);
        bitisDogrula(bitisTarihi, ilkAday(secilen).getBaslangicZamani());
        Oylama oylama = new Oylama(id, grupId, baslik, bitisTarihi, OylamaDurumu.HAZIR, oyDegistirmeIzni);
        for (var etkinlik : secilen) {
            oylama.adayEkle(etkinlik.getId());
        }
        // Interface referansı (Oylanabilir) kullanımı
        Oylanabilir oylanabilirRef = oylama;
        oylanabilirRef.oylamayiBaslat();
        veri.oylamaEkleVeKaydet(oylama);
        return oylama;
    }

    /** Üyelik ve aday koşullarını doğrulayıp kabul edilen oyu kaydeder. */
    public void oyKullan(String oylamaId, String uyeId, String etkinlikId) throws OylamaException {
        Oylama oylama = oylamaBul(oylamaId);
        if (oylama == null) {
            throw new OylamaException("Oylama bulunamadı: " + oylamaId, oylamaId);
        }
        var uye = grupService.uyeBul(oylama.getGrupId(), uyeId);
        if (uye == null || !uye.isAktif()) {
            throw new OylamaException(
                    String.format("'%s' kimlikli kullanıcı '%s' grubunun üyesi değildir.", uyeId, oylama.getGrupId()),
                    oylamaId);
        }
        if (etkinlikId == null || uygunAdaylar(oylama.getGrupId()).stream()
                .noneMatch(e -> e.getId().equalsIgnoreCase(etkinlikId.trim()))) {
            throw new OylamaException("Etkinlik artık oylamaya uygun değil.", oylamaId);
        }
        grupService.kendisiOlmali(uye);
        synchronized (veri) {
            var geriAl = oylama.oyGeriAlmaIslemi();
            Oylanabilir ref = oylama;
            ref.oyKullan(uye.getId(), etkinlikId);
            veri.geriAlmaliKaydet(veri::oylamalariKaydet, geriAl);
        }
    }

    /** Uygun liderler eşitse bir kez kura çeker ve kazananı kaydeder. */
    public String oylamayiSonuclandir(String oylamaId) throws OylamaException {
        Oylama oylama = oylamaBul(oylamaId);
        if (oylama == null) {
            throw new OylamaException("Oylama bulunamadı: " + oylamaId, oylamaId);
        }
        grupService.yoneticiDogrula(oylama.getGrupId());
        synchronized (veri) {
            if (oylama.getSecilenEtkinlikId() != null) {
                return kazananMesaji(oylama.getSecilenEtkinlikId());
            }
            var eskiDurum = oylama.getDurum();
            List<String> liderler = oylama.liderAdaylariBul();
            boolean oyVar = !liderler.isEmpty();
            var uygun = uygunAdaylar(oylama.getGrupId());
            liderler = liderler.stream().filter(id -> uygun.stream()
                    .anyMatch(e -> e.getId().equalsIgnoreCase(id))).toList();
            String mesaj;
            String secim;
            if (liderler.isEmpty() && oyVar) {
                secim = null;
                mesaj = "Oylama kapatıldı. En çok oy alan adaylar artık uygun değil.";
            } else if (liderler.isEmpty()) {
                secim = null;
                mesaj = "Oylama kapatıldı ancak hiç oy kullanılmadığı için etkinlik seçilemedi.";
            } else if (liderler.size() > 1) {
                secim = liderler.get(ThreadLocalRandom.current().nextInt(liderler.size()));
                mesaj = "Eşit oy alan etkinlikler arasında kura çekildi (" + String.join(", ", liderler)
                        + "). " + kazananMesaji(secim);
            } else {
                secim = liderler.get(0);
                mesaj = kazananMesaji(secim);
            }
            veri.geriAlmaliKaydet(() -> {
                oylama.setDurum(OylamaDurumu.KAPALI);
                oylama.setSecilenEtkinlikId(secim);
                veri.oylamalariKaydet();
            }, () -> {
                oylama.setDurum(eskiDurum);
                oylama.setSecilenEtkinlikId(null);
            });
            return mesaj;
        }
    }

    private String kazananMesaji(String id) {
        var etkinlik = veri.getEtkinlikDeposu().idIleBul(id);
        return "Kazanan etkinlik seçildi: " + id + (etkinlik == null ? "" : " (" + etkinlik.getAd() + ")");
    }

    /** Kimlik karşılaştırmasıyla ilgili oturumu bulur. */
    public Oylama oylamaBul(String oylamaId) {
        if (oylamaId == null) {
            return null;
        }
        for (Oylama o : veri.getOylamalar().values()) {
            if (o.getOylamaId().equalsIgnoreCase(oylamaId.trim())) {
                return o;
            }
        }
        return null;
    }

    /** Oylama oturumlarını ayrı bir listeyle verir. */
    public List<Oylama> tumOylamalariGetir() {
        return new ArrayList<>(veri.getOylamalar().values());
    }

    /**
     * Runnable arayüzünü uygulayan eşzamanlı oy kullanma görevi.
     */
    public static class OyKullanmaGorevi implements Runnable {
        private final Oylama oylama;
        private final String uyeId;
        private final String etkinlikId;
        private final String gorevAdi;
        private final CountDownLatch baslamaBariyeri;
        private volatile String sonucMesaji;
        private volatile boolean basarili;

        /** Yarışacak göreve üye, aday ve oylama bilgilerini bağlar. */
        public OyKullanmaGorevi(Oylama oylama, String uyeId, String etkinlikId, String gorevAdi) {
            this(oylama, uyeId, etkinlikId, gorevAdi, null);
        }

        /** Yarışacak göreve üye, aday ve oylama bilgilerini bağlar. */
        public OyKullanmaGorevi(Oylama oylama, String uyeId, String etkinlikId, String gorevAdi,
                                CountDownLatch baslamaBariyeri) {
            this.oylama = oylama;
            this.uyeId = uyeId;
            this.etkinlikId = etkinlikId;
            this.gorevAdi = gorevAdi;
            this.baslamaBariyeri = baslamaBariyeri;
        }

        /** Başlama işaretini bekler ve tek bir oy girişiminin sonucunu saklar. */
        @Override
        public void run() {
            try {
                if (baslamaBariyeri != null) {
                    baslamaBariyeri.await();
                }
                // Oylama.oyKullan() synchronized olduğu için check-then-act yarışı engellenir
                oylama.oyKullan(uyeId, etkinlikId);
                basarili = true;
                sonucMesaji = String.format("[%s] BAŞARILI: %s -> %s oyu kaydedildi.", gorevAdi, uyeId, etkinlikId);
            } catch (OylamaException e) {
                basarili = false;
                sonucMesaji = String.format("[%s] ENGELLENDİ: %s", gorevAdi, e.getMessage());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                basarili = false;
                sonucMesaji = String.format("[%s] KESİLDİ.", gorevAdi);
            }
        }

        /** Görev tamamlandığında konsolda gösterilecek oy sonucunu verir. */
        public String getSonucMesaji() {
            return sonucMesaji;
        }

        /** Bu görevin oyunun kabul edilip edilmediğini bildirir. */
        public boolean isBasarili() {
            return basarili;
        }
    }

    /**
     * İki farklı Thread ile aynı üyenin aynı oylamada eşzamanlı oy kullanmasını test eder.
     * CountDownLatch ile iki thread aynı anda yarışa sokulur, bitişler join() ile beklenir.
     */
    public List<String> eszamanliOyTestiCalistir(String grupId, String uyeId, String aday1, String aday2) {
        List<String> rapor = new ArrayList<>();
        Oylama testOylama = new Oylama("TEST-OYL", grupId, "Eşzamanlılık Test Oylaması",
                LocalDateTime.now().plusDays(1));
        testOylama.adayEkle(aday1);
        testOylama.adayEkle(aday2);
        try {
            testOylama.oylamayiBaslat();
        } catch (OylamaException e) {
            rapor.add("Test başlatılamadı: " + e.getMessage());
            return rapor;
        }

        CountDownLatch bariyer = new CountDownLatch(1);
        OyKullanmaGorevi gorev1 = new OyKullanmaGorevi(testOylama, uyeId, aday1, "Thread-1", bariyer);
        OyKullanmaGorevi gorev2 = new OyKullanmaGorevi(testOylama, uyeId, aday2, "Thread-2", bariyer);

        Thread t1 = new Thread(gorev1, "OyThread-1");
        Thread t2 = new Thread(gorev2, "OyThread-2");

        t1.start();
        t2.start();
        bariyer.countDown();

        try {
            t1.join();
            t2.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            t1.interrupt();
            t2.interrupt();
            return List.of("Test bekleme sırasında kesildi.");
        }

        if (gorev1.isBasarili() == gorev2.isBasarili() || testOylama.getUyeOylari().size() != 1) {
            return List.of("Test başarısız. Tam olarak bir oy kabul edilmeliydi.");
        }
        rapor.add(gorev1.getSonucMesaji());
        rapor.add(gorev2.getSonucMesaji());
        rapor.add("Oylamada kaydedilen toplam oy sayısı: " + testOylama.getUyeOylari().size() + " (beklenen: 1)");
        return rapor;
    }
}
