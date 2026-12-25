package com.hadibiplan;

import com.hadibiplan.exception.GecersizButceException;
import com.hadibiplan.exception.OylamaException;
import com.hadibiplan.model.ArkadasGrubu;
import com.hadibiplan.model.Etkinlik;
import com.hadibiplan.model.EtkinlikDurumu;
import com.hadibiplan.model.EtkinlikKategorisi;
import com.hadibiplan.model.GrupUyesi;
import com.hadibiplan.model.KatilimDurumu;
import com.hadibiplan.model.OneriSonucu;
import com.hadibiplan.model.Oylama;
import com.hadibiplan.model.PiknikEtkinligi;
import com.hadibiplan.model.SinemaEtkinligi;
import com.hadibiplan.repository.VeriYonetimi;
import com.hadibiplan.service.EtkinlikService;
import com.hadibiplan.service.GrupService;
import com.hadibiplan.service.HatirlatmaService;
import com.hadibiplan.service.KatilimService;
import com.hadibiplan.service.MeydanOkumaService;
import com.hadibiplan.service.OylamaService;
import com.hadibiplan.util.DosyaIslemleri;
import com.hadibiplan.util.TarihIslemleri;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * HadiBiPlan için temel iş kurallarını, varsayılan önerileri, OOP yapılarını,
 * kalıcılığı ve eşzamanlılığı doğrulayan JUnit 5 test sınıfı.
 */
public class HadiBiPlanTest {

    @TempDir
    private Path tempDir;

    private VeriYonetimi veri;
    private GrupService grupService;
    private EtkinlikService etkinlikService;
    private OylamaService oylamaService;
    private KatilimService katilimService;
    private HatirlatmaService hatirlatmaService;
    private MeydanOkumaService meydanOkumaService;

    /** Yalnızca konum belirtenlerin sıralamayı etkilediğini ve Türkçe eşleşmeyi sınar. */
    @Test
    void konumTercihiSiralamayiDegistirir() {
        var g = grupService.grupOlustur("Gezi", "", "Ada", "TestParola123".toCharArray());
        grupService.uyeEkle(g.getId(), "Ali", false);
        planla(g.getId());
        var bas = LocalDateTime.now().plusDays(5);
        var sahil = etkinlikService.sablondanPlanliEtkinlikOlustur("TPL-KAFE", g.getId(),
                bas, bas.plusHours(1), 50, "Kadıköy / Sahil", (byte) 8);
        grupService.uyeTercihGuncelle(g.getId(), g.getYoneticiId(), null, null, null, null, null, "KADIKÖY");
        var liste = etkinlikService.akilliOnerilerUret(g.getId());
        assertEquals(sahil.getId(), liste.get(0).getEtkinlik().getId());
        assertEquals(100.0, liste.get(0).getGenelUyumYuzdesi());
        assertEquals(0.0, liste.get(1).getGenelUyumYuzdesi());
        assertNull(liste.get(0).getButceUyumuYuzde());
        assertNull(liste.get(0).getIlgiUyumuYuzde());
        assertNull(liste.get(0).getZamanUyumuYuzde());
    }

    /** İki tercihten birinin eşleşmesini ve yalnızca dolu ölçütlerin ortalamasını sınar. */
    @Test
    void eksikTercihlerPuaniDusurmez() {
        var g = grupService.grupOlustur("Gezi", "", "Ada", "TestParola123".toCharArray());
        var u = grupService.uyeEkle(g.getId(), "Ali", false);
        planla(g.getId());
        grupService.uyeTercihGuncelle(g.getId(), g.getYoneticiId(), null,
                EnumSet.of(EtkinlikKategorisi.PIKNIK), null, null, null, "Park");
        u.setKonumTercihi("Sahil");
        var sonuc = etkinlikService.akilliOnerilerUret(g.getId()).get(0);
        assertEquals(50, sonuc.getKonumUyumuYuzde());
        assertEquals(82.1, sonuc.getGenelUyumYuzdesi());
    }

    /** Yeni konum alanını, eski kayıt biçimini ve tercih silmeyi doğrular. */
    @Test
    void konumKaydiGeriyeUyumludur() throws Exception {
        var g = grupService.grupOlustur("Gezi", "", "Ada", "TestParola123".toCharArray());
        var id = g.getYoneticiId();
        grupService.uyeTercihGuncelle(g.getId(), id, null, null, null, null, null, "Üsküdar");
        veri.verileriYukle();
        assertEquals("Üsküdar", grupService.uyeBul(g.getId(), id).getKonumTercihi());
        var dosya = tempDir.resolve("members.txt");
        String kayit = java.nio.file.Files.readString(dosya);
        java.nio.file.Files.writeString(dosya, kayit.substring(0, kayit.lastIndexOf("|Üsküdar")));
        veri.verileriYukle();
        assertFalse(grupService.uyeBul(g.getId(), id).tercihGirildiMi());
        assertThrows(SecurityException.class, () -> giris(id));
        java.nio.file.Files.writeString(dosya, kayit);
        veri.verileriYukle();
        giris(id);
        grupService.uyeTercihGuncelle(g.getId(), id, null, null, null, null, null, "Park");
        grupService.uyeTercihGuncelle(g.getId(), id, null, null, null, null, null, "");
        veri.verileriYukle();
        assertTrue(grupService.uyeBul(g.getId(), id).getKonumTercihi().isEmpty());
    }

    /** Ortak konsolda sadece ilgili grubun uygun alıcılarının yer aldığını doğrular. */
    @Test
    void hatirlatmaAlicilariTerciheGoreSuzulur() {
        var g = grupService.grupOlustur("Gezi", "", "Deniz", "TestParola123".toCharArray());
        grupService.grupOlustur("Diğer", "", "Bora", "TestParola123".toCharArray());
        giris(g.getYoneticiId());
        grupService.uyeEkle(g.getId(), "Ada", "", "", false, "TestParola123".toCharArray());
        var kapali = grupService.uyeEkle(g.getId(), "Ece", "", "", false, "TestParola123".toCharArray());
        var kritik = grupService.uyeEkle(g.getId(), "Oya", "", "", false, "TestParola123".toCharArray());
        grupService.uyeEkle(g.getId(), "Can", false).setAktif(false);
        giris(kapali.getId());
        grupService.uyeTercihGuncelle(g.getId(), kapali.getId(), null, null, null, null, null, null, "0");
        giris(kritik.getId());
        grupService.uyeTercihGuncelle(g.getId(), kritik.getId(), null, null, null, null, null, null, "s");
        giris(g.getYoneticiId());
        var e = planla(g.getId());
        veri.verileriYukle();
        var simdi = e.getBaslangicZamani().minusHours(1);
        var mesajlar = hatirlatmaService.yaklasanlariKontrolEt(simdi);
        assertEquals(1, mesajlar.size());
        String mesaj = mesajlar.get(0);
        assertTrue(mesaj.contains("Deniz (") && mesaj.contains("Ada ("));
        for (String ad : List.of("Bora", "Ece", "Oya", "Can")) assertFalse(mesaj.contains(ad + " ("));
        assertTrue(hatirlatmaService.yaklasanlariKontrolEt(simdi).isEmpty());
    }

    /** Alıcısız ortak planın tercih açılana kadar bildirildi sayılmadığını sınar. */
    @Test
    void alicisizPlanTercihAcilincaBildirilir() {
        var g = grupService.grupOlustur("Gezi", "", "Deniz", "TestParola123".toCharArray());
        var u = grupService.uyeEkle(g.getId(), "Ece", "", "", false, "TestParola123".toCharArray());
        var e = planla(null);
        katilimService.katilimKaydetVeyaGuncelle(e.getId(), g.getYoneticiId(), KatilimDurumu.KATILMIYOR, "");
        giris(u.getId());
        grupService.uyeTercihGuncelle(g.getId(), u.getId(), null, null, null, null, null, null, "0");
        var simdi = e.getBaslangicZamani().minusHours(1);
        assertTrue(hatirlatmaService.yaklasanlariKontrolEt(simdi).isEmpty());
        assertFalse(e.isHatirlatildi());
        grupService.uyeTercihGuncelle(g.getId(), u.getId(), null, null, null, null, null, null, "K");
        var mesaj = hatirlatmaService.yaklasanlariKontrolEt(simdi).get(0);
        assertTrue(mesaj.contains("Ece ("));
        assertFalse(mesaj.contains("Deniz ("));
    }

    /** Yarım kalan toplu kayıtta önceki altı dosyayı ve üyelikleri geri getirir. */
    @Test
    void kesilenTopluKayitGeriAlinir() throws Exception {
        var g = grupService.grupOlustur("Önceki", "", "Ada", "TestParola123".toCharArray());
        var once = new java.util.HashMap<Path, String>();
        for (String ad : List.of("groups.txt", "members.txt", "events.txt", "votes.txt",
                "attendance.txt", "challenge_progress.txt")) {
            var yol = tempDir.resolve(ad);
            once.put(yol, java.nio.file.Files.readString(yol));
        }
        grupService.grupOlustur("Yeni", "", "Can", "TestParola123".toCharArray());
        java.nio.file.Files.createFile(tempDir.resolve(".kayit-suruyor"));
        java.nio.file.Files.writeString(tempDir.resolve("members.txt"), "");
        veri.verileriYukle();
        assertEquals(1, grupService.tumGruplariGetir().size());
        assertNotNull(grupService.uyeBul(g.getId(), g.getYoneticiId()));
        for (var kayit : once.entrySet()) assertEquals(kayit.getValue(), java.nio.file.Files.readString(kayit.getKey()));
        assertFalse(java.nio.file.Files.exists(tempDir.resolve(".kayit-suruyor")));
    }

    /** Kapasite veya saat yüzünden elenen planların kimlikle eklenmesini sınar. */
    @Test
    void oylamaOneriFiltreleriniUygular() {
        var g = grupService.grupOlustur("Gezi", "", "Ada", "TestParola123".toCharArray());
        grupService.uyeEkle(g.getId(), "Ali", false);
        var bas = LocalDateTime.now().plusDays(2).toLocalDate().atTime(12, 0);
        var uygun = etkinlikService.sablondanPlanliEtkinlikOlustur("TPL-KAFE", g.getId(),
                bas, bas.plusHours(1), 50, "Park", (byte) 3);
        var dar = etkinlikService.sablondanPlanliEtkinlikOlustur("TPL-KAFE", null,
                bas, bas.plusHours(1), 50, "Park", (byte) 1);
        var gec = etkinlikService.sablondanPlanliEtkinlikOlustur("TPL-KAFE", g.getId(),
                bas.plusHours(1), bas.plusHours(3), 50, "Park", (byte) 3);
        grupService.uyeTercihGuncelle(g.getId(), g.getYoneticiId(), null, null, null,
                LocalTime.of(11, 0), LocalTime.of(14, 0));
        assertEquals(List.of(uygun), oylamaService.uygunAdaylar(g.getId()));
        for (var aday : List.of(dar, gec)) assertThrows(OylamaException.class, () ->
                oylamaService.oylamaOlustur(g.getId(), "Gezi", bas.minusHours(1), List.of(uygun.getId(), aday.getId())));
    }

    /** Testlerdeki farklı üyeler için ayrı doğrulanmış oturumlar açar. */
    private void giris(String id) {
        grupService.girisYap(id, "TestParola123".toCharArray());
    }

    /** Standart üye yönetim yapamaz ve başka üyenin oy, tercih veya katılımını değiştiremez. */
    @Test
    void oturumKimligiVeRolDogrulanir() throws Exception {
        var g = grupService.grupOlustur("Gezi", "", "Ada", "TestParola123".toCharArray());
        var u = grupService.uyeEkle(g.getId(), "Ali", "", "", false, "UyeParola123".toCharArray());
        var a = planla(g.getId());
        var b = planla(g.getId());
        var o = oylamaService.oylamaOlustur(g.getId(), "Gezi", LocalDateTime.now().plusDays(1),
                List.of(a.getId(), b.getId()));
        assertThrows(SecurityException.class, () -> grupService.girisYap(u.getId(), "yanlis".toCharArray()));
        assertNull(grupService.oturumSahibi());
        assertThrows(SecurityException.class, () -> grupService.uyeEkle(g.getId(), "Can", false));
        grupService.girisYap(u.getId(), "UyeParola123".toCharArray());
        assertThrows(SecurityException.class, () -> grupService.grupSil(g.getId()));
        assertThrows(SecurityException.class, () -> grupService.uyeEkle(g.getId(), "Can", false));
        assertThrows(SecurityException.class, () -> planla(g.getId()));
        assertThrows(SecurityException.class, () -> etkinlikService.etkinlikSil(a.getId()));
        assertThrows(SecurityException.class, () -> meydanOkumaService.haftaDurumuGuncelle(g.getId(), 1, true));
        assertThrows(SecurityException.class, () -> grupService.uyeTercihGuncelle(g.getId(),
                g.getYoneticiId(), 100.0, null, null, null, null));
        assertThrows(SecurityException.class, () -> katilimService.katilimKaydetVeyaGuncelle(
                a.getId(), g.getYoneticiId(), KatilimDurumu.KATILIYOR, ""));
        assertThrows(SecurityException.class, () -> oylamaService.oyKullan(o.getId(), g.getYoneticiId(), a.getId()));
        oylamaService.oyKullan(o.getId(), u.getId(), a.getId());
        assertThrows(SecurityException.class, () -> oylamaService.oylamayiSonuclandir(o.getId()));
        grupService.cikisYap();
        assertNull(grupService.oturumSahibi());
        giris(g.getYoneticiId());
        oylamaService.oylamayiSonuclandir(o.getId());
        assertEquals(a.getId(), o.getSecilenEtkinlikId());
    }

    /** Eski hesap ilk parola sonrasında açılır, bakım komutu mevcut parolayı değiştiremez. */
    @Test
    void eskiHesapVeGrupSiniriKorunur() throws Exception {
        var g = grupService.grupOlustur("Bir", "", "Ada");
        var id = g.getYoneticiId();
        grupService.cikisYap();
        assertThrows(SecurityException.class, () -> giris(id));
        grupService.ilkParolaAta(id, "TestParola123".toCharArray());
        assertThrows(SecurityException.class, () -> grupService.ilkParolaAta(id, "BaskaParola123".toCharArray()));
        assertFalse(java.nio.file.Files.readString(tempDir.resolve("members.txt")).contains("TestParola123"));
        veri.verileriYukle();
        giris(id);
        var diger = grupService.grupOlustur("İki", "", "Ece");
        assertThrows(SecurityException.class, () -> grupService.uyeEkle(g.getId(), "Can", false));
        giris(id);
        assertThrows(SecurityException.class, () -> planla(diger.getId()));
        grupService.uyeBul(g.getId(), id).setAktif(false);
        assertNull(grupService.oturumSahibi());
        assertThrows(SecurityException.class, () -> giris(id));
    }

    /** İkinci JVM aynı veri dizininde yükleme ve yazma yapamaz. */
    @Test
    void ikinciUygulamaVeriDizininiAcamaz() throws Exception {
        var dizin = java.nio.file.Files.createDirectories(tempDir.resolve("data"));
        try (var kanal = java.nio.channels.FileChannel.open(dizin.resolve(".uygulama.lock"),
                java.nio.file.StandardOpenOption.CREATE, java.nio.file.StandardOpenOption.WRITE);
             var kilit = kanal.lock()) {
            assertTrue(kilit.isValid());
            konsol("", "başka bir uygulama");
            assertFalse(java.nio.file.Files.exists(dizin.resolve("groups.txt")));
        }
    }

    /** İlk dosya yazıldıktan sonra ikinci dosyada G/Ç hatası oluşturup disk ve belleği denetler. */
    @Test
    void topluKayitYazmaHatasindaGeriAlinir() throws Exception {
        var g = grupService.grupOlustur("Eski", "", "Ada");
        var hedef = tempDir.resolve("groups.txt");
        String once = java.nio.file.Files.readString(hedef);
        var engel = java.nio.file.Files.createFile(tempDir.resolve("klasor-degil"));
        g.setGrupAdi("Yeni");
        g.uyeEkle(new com.hadibiplan.model.StandartUye("UYE-099", "Can", g.getId()) {
            /** Üye satırı üretilirken normal dosyayı dizin gibi kullanarak yazmayı durdurur. */
            @Override
            public String getKisaNot() {
                try {
                    assertTrue(java.nio.file.Files.readString(hedef).contains("Yeni"));
                } catch (java.io.IOException ex) {
                    throw new AssertionError(ex);
                }
                com.hadibiplan.util.DosyaIslemleri.satirlariYaz(engel.toString(), "members.txt", List.of("test"));
                throw new AssertionError("Yazma engellenmeliydi.");
            }
        });
        assertThrows(java.io.UncheckedIOException.class, veri::tumVerileriKaydet);
        assertEquals(once, java.nio.file.Files.readString(hedef));
        assertEquals("Eski", grupService.grupBul(g.getId()).getGrupAdi());
        assertEquals(1, grupService.grupUyeleriniGetir(g.getId()).size());
        assertFalse(java.nio.file.Files.exists(tempDir.resolve(".kayit-suruyor")));
    }

    /** Eşit oy alanlardan biri bütçe dışı kalırsa yalnızca uygun lider seçilebilir. */
    @Test
    void esitlikteGuncelUygunlukDogrulanir() throws Exception {
        var g = grupService.grupOlustur("Gezi", "", "Ada", "TestParola123".toCharArray());
        var u = grupService.uyeEkle(g.getId(), "Can", "", "", false, "TestParola123".toCharArray());
        var ucuz = planla(g.getId());
        var bas = LocalDateTime.now().plusDays(3);
        var pahali = etkinlikService.sablondanPlanliEtkinlikOlustur("TPL-KAFE", g.getId(),
                bas, bas.plusHours(2), 150, "Sahil", (byte) 4);
        var o = oylamaService.oylamaOlustur(g.getId(), "Gezi", bas.minusHours(1), List.of(ucuz.getId(), pahali.getId()));
        oylamaService.oyKullan(o.getId(), g.getYoneticiId(), ucuz.getId());
        giris(u.getId());
        oylamaService.oyKullan(o.getId(), u.getId(), pahali.getId());
        grupService.uyeTercihGuncelle(g.getId(), u.getId(), 100.0, null, null, null, null);
        giris(g.getYoneticiId());
        oylamaService.oylamayiSonuclandir(o.getId());
        assertEquals(ucuz.getId(), o.getSecilenEtkinlikId());
    }

    /** Hatalı paroladan sonra aynı kullanıcıyla tekrar giriş ve iptal yollarını sınar. */
    @Test
    void yanlisParolaSonrasiTekrarVeIptal() throws Exception {
        String cikti = konsol("1\n2\nGezi\nTest\nAda\nTestParola123\n"
                + "13\nUYE-001\nyanlis\nyineYanlis\nTestParola123\n13\nUYE-001\nyanlis\n\n0\n");
        assertEquals(3, cikti.split("Üye kimliği veya parola hatalı", -1).length - 1);
        assertEquals(3, cikti.split("Parolayı tekrar girin", -1).length - 1);
        assertEquals(1, cikti.split("Giriş başarılı", -1).length - 1);
        assertTrue(cikti.indexOf("Giriş başarılı") > cikti.indexOf("Parolayı tekrar girin"));
        assertTrue(cikti.lastIndexOf("Misafir") > cikti.lastIndexOf("Parolayı tekrar girin"));
        assertFalse(cikti.contains("TestParola123"));
    }

    /** Geçersiz e-posta girildiğinde üyenin diğer bilgilerinin de değişmediğini doğrular. */
    @Test
    void gecersizEpostaUyeBilgileriniKismenDegistirmez() {
        var grup = grupService.grupOlustur("Gezi", "", "Ada", "TestParola123".toCharArray());
        String id = grup.getYoneticiId();
        var uye = grupService.uyeBul(grup.getId(), id);
        String eposta = uye.getEposta();
        String telefon = uye.getTelefon();
        assertThrows(IllegalArgumentException.class, () ->
                grupService.uyeBilgiGuncelle(grup.getId(), id, "Deniz", "gecersiz", "05321234565"));
        assertEquals("Ada", uye.getAdSoyad());
        assertEquals(eposta, uye.getEposta());
        assertEquals(telefon, uye.getTelefon());

        veri.tumVerileriKaydet();
        veri.verileriYukle();
        var kayit = grupService.uyeBul(grup.getId(), id);
        assertEquals("Ada", kayit.getAdSoyad());
        assertEquals(eposta, kayit.getEposta());
        assertEquals(telefon, kayit.getTelefon());
    }

    /** Üye güncellenirken boş bırakılan alanların eski değerlerini koruduğunu denetler. */
    @Test
    void gecerliUyeGuncellemesiBosAlanlariKorur() {
        var grup = grupService.grupOlustur("Gezi", "", "Ada", "TestParola123".toCharArray());
        String id = grup.getYoneticiId();
        assertTrue(grupService.uyeBilgiGuncelle(grup.getId(), id, " Deniz ", "Deniz@example.com", "05321234565"));
        assertTrue(grupService.uyeBilgiGuncelle(grup.getId(), id, " ", null, "05321234566"));
        veri.verileriYukle();
        var kayit = grupService.uyeBul(grup.getId(), id);
        assertEquals("Deniz", kayit.getAdSoyad());
        assertEquals("deniz@example.com", kayit.getEposta());
        assertEquals("05321234566", kayit.getTelefon());
    }

    /** Her test için boş geçici dizin ve ortak servisleri hazırlar. */
    @BeforeEach
    void setup() {
        veri = VeriYonetimi.getInstance();
        veri.veriDizininiAyarla(tempDir.toString());
        veri.verileriYukle();

        grupService = new GrupService(veri);
        etkinlikService = new EtkinlikService(veri, grupService);
        oylamaService = new OylamaService(veri, grupService);
        katilimService = new KatilimService(veri, grupService);
        hatirlatmaService = new HatirlatmaService(veri);
        meydanOkumaService = new MeydanOkumaService(veri, grupService);
    }
    /** Test grubuna dört gün sonrası için iki saatlik piknik ekler. */
    private Etkinlik planla(String grupId) {
        var bas = LocalDateTime.now().plusDays(4);
        return etkinlikService.sablondanPlanliEtkinlikOlustur("TPL-PIKNIK", grupId,
                bas, bas.plusHours(2), 50, "Park", (byte) 10);
    }

    /** Yabancı grup kayıtlarını ve bağlı etkinliğin silinmesini engeller. */
    @Test
    void gruplarArasiKayitVeIliskiliSilmeEngellenir() {
        var a = grupService.grupOlustur("Ekip A", "", "Ada", "TestParola123".toCharArray());
        var b = grupService.grupOlustur("Ekip B", "", "Ece", "TestParola123".toCharArray());
        giris(a.getYoneticiId());
        var e = planla(a.getGrupId());
        giris(b.getYoneticiId());
        var diger = planla(b.getGrupId());
        giris(a.getYoneticiId());
        assertThrows(OylamaException.class, () -> oylamaService.oylamaOlustur(a.getGrupId(),
                "Seçim", LocalDateTime.now().plusDays(1), List.of(e.getId(), diger.getId())));
        assertThrows(IllegalArgumentException.class, () -> katilimService.katilimKaydetVeyaGuncelle(
                e.getId(), b.getYoneticiId(), KatilimDurumu.KATILIYOR, ""));
        giris(a.getYoneticiId());
        katilimService.katilimKaydetVeyaGuncelle(e.getId(), a.getYoneticiId(), KatilimDurumu.KATILIYOR, "");
        assertFalse(etkinlikService.etkinlikSil(e.getId()));
        giris(b.getYoneticiId());
        assertTrue(etkinlikService.etkinlikSil(diger.getId()));
    }

    /** Dokuz üyeli gruba sekiz kişilik şablon sunulmadığını sınar. */
    @Test
    void genelOneriKontenjaniDikkateAlir() {
        var grup = grupService.grupOlustur("Kalabalık", "", "Ece", "TestParola123".toCharArray());
        for (int i = 0; i < 8; i++) grupService.uyeEkle(grup.getGrupId(), "Üye " + i, false);
        var sonuc = etkinlikService.akilliOnerilerUret(grup.getGrupId());
        assertEquals(3, sonuc.size());
        assertTrue(sonuc.stream().allMatch(o -> o.getEtkinlik().getKontenjan() >= 9));
    }


    /** Üye ekleme, tekrar denetimi ve silmeyi sınar. */
    @Test
    void grupVeUyeYonetimiCalismali() {
        ArkadasGrubu grup = grupService.grupOlustur("Kampüs Ekibi", "BMT-209 arkadaş grubu", "Zeynep", "TestParola123".toCharArray());
        assertEquals(1, grup.getUyeler().size());

        GrupUyesi yeni = grupService.uyeEkle(grup.getGrupId(), "Deniz", "deniz@mail.com", "05321234565", false);
        assertEquals(2, grupService.grupUyeleriniGetir(grup.getGrupId()).size());

        // HashSet aynı ID'li üyenin tekrar eklenmesini engellemelidir
        assertFalse(grup.uyeEkle(yeni));

        assertTrue(grupService.uyeSil(grup.getGrupId(), yeni.getId()));
        assertEquals(1, grupService.grupUyeleriniGetir(grup.getGrupId()).size());
    }

    /** İki yüklemede dört şablonun korunduğunu ve bildirim üretmediğini sınar. */
    @Test
    void varsayilanDortOneriTekrarlanmamaliVeHatirlatmaUretmemeli() {
        assertEquals(4, etkinlikService.varsayilanSablonlariGetir().size());
        veri.tumVerileriKaydet();

        // Yeniden yükle (program kapanıp açılma simülasyonu)
        veri.verileriYukle();
        assertEquals(4, etkinlikService.varsayilanSablonlariGetir().size());

        // Hiç grup/tercih yokken bile 4 genel öneri dönmeli ve kişiselleştirilmiş=false olmalı
        List<OneriSonucu> oneriler = etkinlikService.akilliOnerilerUret(null);
        assertEquals(4, oneriler.size());
        assertTrue(oneriler.stream().noneMatch(OneriSonucu::isKisisellestirilmisMi));

        // Tarihsiz şablonlar için hatırlatma üretilmemeli
        assertTrue(hatirlatmaService.yaklasanlariKontrolEt(LocalDateTime.now()).isEmpty());
    }

    /** Şablonun yerinde kaldığını ve yeni planın yalnızca bir kez bildirildiğini doğrular. */
    @Test
    void sablondanPlanliEtkinlikOlusturulabilmeli() {
        ArkadasGrubu grup = grupService.grupOlustur("Plan Ekibi", "Hafta sonu", "Zeynep", "TestParola123".toCharArray());
        LocalDateTime bas = LocalDateTime.now().plusHours(12);
        LocalDateTime bit = bas.plusHours(2);

        Etkinlik planli = etkinlikService.sablondanPlanliEtkinlikOlustur(
                "TPL-PIKNIK", grup.getGrupId(), bas, bit, 75.0, "Gölpark", (byte) 10);
        assertFalse(planli.isSablonMu());
        assertEquals(EtkinlikDurumu.PLANLANDI, planli.getDurum());
        assertEquals(4, etkinlikService.varsayilanSablonlariGetir().size());
        assertEquals(1, etkinlikService.planlanmisVeGecmisEtkinlikleriGetir().size());

        // Planlanmış yaklaşan etkinlik için tek seferlik hatırlatma üretilmeli
        assertEquals(1, hatirlatmaService.yaklasanlariKontrolEt(LocalDateTime.now()).size());
        assertTrue(hatirlatmaService.yaklasanlariKontrolEt(LocalDateTime.now()).isEmpty());
    }

    /** Bütçe ve zaman süzgeçleriyle piknik seçimini sınar. */
    @Test
    void akilliOneriButceVeMusaitlikFiltresiUygulanmali() {
        ArkadasGrubu grup = grupService.grupOlustur("Bütçe Dostu", "Tasarruf", "Zeynep", "TestParola123".toCharArray());
        GrupUyesi uye = grupService.grupUyeleriniGetir(grup.getGrupId()).get(0);

        // Tercih: sadece Cumartesi 12:00-18:00, maks 100 TL, ilgi: PIKNIK
        grupService.uyeTercihGuncelle(
                grup.getGrupId(), uye.getId(), 100.0,
                EnumSet.of(EtkinlikKategorisi.PIKNIK),
                EnumSet.of(DayOfWeek.SATURDAY),
                LocalTime.of(12, 0), LocalTime.of(18, 0));

        // Cumartesi 13:00-15:00 bulalım
        LocalDateTime cumartesi = LocalDateTime.now().with(java.time.temporal.TemporalAdjusters.next(DayOfWeek.SATURDAY))
                .toLocalDate().atTime(13, 0);
        Etkinlik uygunPiknik = new PiknikEtkinligi(
                etkinlikService.yeniEtkinlikIdUret(), "Uygun Piknik",
                cumartesi, cumartesi.plusHours(2), 60.0, "Park", (byte) 10,
                EtkinlikDurumu.PLANLANDI, false, grup.getGrupId(), "Keyifli");
        etkinlikService.etkinlikEkle(uygunPiknik);

        Etkinlik pahaliSinema = new SinemaEtkinligi(
                etkinlikService.yeniEtkinlikIdUret(), "Pahalı Sinema",
                cumartesi, cumartesi.plusHours(2), 250.0, "AVM", (byte) 10,
                EtkinlikDurumu.PLANLANDI, false, grup.getGrupId(), "Lüks", "Film", 3);
        etkinlikService.etkinlikEkle(pahaliSinema);

        List<OneriSonucu> oneriler = etkinlikService.akilliOnerilerUret(grup.getGrupId());
        assertEquals(1, oneriler.size());
        assertTrue(oneriler.get(0).isKisisellestirilmisMi());
        assertEquals("Uygun Piknik", oneriler.get(0).getEtkinlik().getAd());
        assertTrue(oneriler.get(0).getGenelUyumYuzdesi() > 75.0);
    }

    /** Sıfır bütçede ücretsiz kampüs önerisini doğrular. */
    @Test
    void eslesenEtkinlikYoksaButceyiAsmayanGenelAlternatifDonmeli() {
        ArkadasGrubu grup = grupService.grupOlustur("Sıfır Bütçe", "Ücretsiz", "Ali", "TestParola123".toCharArray());
        GrupUyesi uye = grupService.grupUyeleriniGetir(grup.getGrupId()).get(0);
        grupService.uyeTercihGuncelle(grup.getGrupId(), uye.getId(), 0.0,
                EnumSet.of(EtkinlikKategorisi.KULTUR), null, null, null);

        List<OneriSonucu> oneriler = etkinlikService.akilliOnerilerUret(grup.getGrupId());
        assertFalse(oneriler.isEmpty());
        assertTrue(oneriler.stream().noneMatch(OneriSonucu::isKisisellestirilmisMi));
        assertTrue(oneriler.stream().allMatch(o -> o.getEtkinlik().getKisiBasiMaliyet() <= 0.0));
        assertEquals("Kampüste dolaşmak", oneriler.get(0).getEtkinlik().getAd());
    }

    /** İkinci oy reddini ve iki farklı oyla eşitliği sınar. */
    @Test
    void oylamaTekrarliOyEngeliVeEsitlikCalismali() throws OylamaException {
        var grup = grupService.grupOlustur("Oylama", "", "Ece", "TestParola123".toCharArray());
        grupService.uyeEkle(grup.getGrupId(), "Ada", "", "", false, "TestParola123".toCharArray());
        planla(grup.getGrupId());
        planla(grup.getGrupId());
        Oylama oylama = oylamaService.oylamaOlustur(
                "GRP-001", "Hafta Sonu Seçimi", LocalDateTime.now().plusDays(2),
                Arrays.asList("ETK-001", "ETK-002"));

        oylamaService.oyKullan(oylama.getOylamaId(), "UYE-001", "ETK-001");
        assertThrows(OylamaException.class,
                () -> oylamaService.oyKullan(oylama.getOylamaId(), "uye-001", "ETK-002"));

        giris("UYE-002");
        oylamaService.oyKullan(oylama.getOylamaId(), "UYE-002", "ETK-002");
        giris("UYE-001");
        String esitlikMesaji = oylamaService.oylamayiSonuclandir(oylama.getOylamaId());
        assertTrue(esitlikMesaji.toUpperCase(new java.util.Locale("tr", "TR")).contains("EŞİT"));
        String kazanan = oylama.getSecilenEtkinlikId();
        assertTrue(List.of("ETK-001", "ETK-002").contains(kazanan));
        assertTrue(esitlikMesaji.contains("kura çekildi"));
        assertTrue(esitlikMesaji.contains(etkinlikService.etkinlikBul(kazanan).getAd()));
        assertTrue(oylama.oySonuclariniGoster().contains("Kazanan etkinlik: " + kazanan));
        veri.verileriYukle();
        giris("UYE-001");
        var tekrar = oylamaService.oylamayiSonuclandir(oylama.getId());
        assertFalse(tekrar.contains("kura çekildi"));
        assertTrue(tekrar.contains("Kazanan etkinlik seçildi: " + kazanan));
        assertEquals(kazanan, oylamaService.oylamaBul(oylama.getId()).getSecilenEtkinlikId());
    }

    /** Kurada yalnızca en yüksek oyu paylaşan adayların seçilebildiğini doğrular. */
    @Test
    void kuraYalnizcaOyAlanLiderlerArasindaCekilir() throws OylamaException {
        var g = grupService.grupOlustur("Gezi", "", "Ada", "TestParola123".toCharArray());
        var u = grupService.uyeEkle(g.getId(), "Ali", "", "", false, "TestParola123".toCharArray());
        var a = planla(g.getId());
        var b = planla(g.getId());
        var c = planla(g.getId());
        var adaylar = List.of(a.getId(), b.getId(), c.getId());
        var son = LocalDateTime.now().plusDays(1);
        var bos = oylamaService.oylamaOlustur(g.getId(), "Oy yok", son, adaylar);
        oylamaService.oylamayiSonuclandir(bos.getId());
        assertNull(bos.getSecilenEtkinlikId());
        var o = oylamaService.oylamaOlustur(g.getId(), "Gezi", son, adaylar);
        oylamaService.oyKullan(o.getId(), g.getYoneticiId(), a.getId());
        giris(u.getId());
        oylamaService.oyKullan(o.getId(), u.getId(), b.getId());
        giris(g.getYoneticiId());
        String mesaj = oylamaService.oylamayiSonuclandir(o.getId());
        assertFalse(mesaj.contains(c.getId()));
        assertTrue(List.of(a.getId(), b.getId()).contains(o.getSecilenEtkinlikId()));
    }

    /** Yarışan görevlerden yalnız birinin başarılı olduğunu doğrular. */
    @Test
    void eszamanliOyKullanmaTekOyKaydetmeli() {
        List<String> rapor = oylamaService.eszamanliOyTestiCalistir("GRP-T", "UYE-T", "ETK-1", "ETK-2");
        assertEquals(3, rapor.size());
        assertEquals("Oylamada kaydedilen toplam oy sayısı: 1 (beklenen: 1)", rapor.get(2));
        assertEquals(1, rapor.stream().filter(s -> s.contains("BAŞARILI")).count());
    }

    /** Tarih, ad, maliyet sırasını ve geçmişe taşımayı sınar. */
    @Test
    void siralamaVeGecmisTasimaCalismali() {
        LocalDateTime gecmis = LocalDateTime.now().minusDays(2);
        LocalDateTime erken = LocalDateTime.now().plusDays(1);
        LocalDateTime gec = LocalDateTime.now().plusDays(5);

        Etkinlik e1 = new PiknikEtkinligi("ETK-001", "Geç Piknik", gec, gec.plusHours(2),
                90.0, "Park", (byte) 10, EtkinlikDurumu.PLANLANDI, false, null, "");
        Etkinlik e2 = new SinemaEtkinligi("ETK-002", "Erken Sinema", erken, erken.plusHours(2),
                180.0, "Salon", (byte) 10, EtkinlikDurumu.PLANLANDI, false, null, "", "Film", 1);
        Etkinlik e3 = new PiknikEtkinligi("ETK-003", "Eski Piknik", gecmis, gecmis.plusHours(2),
                40.0, "Park", (byte) 10, EtkinlikDurumu.PLANLANDI, false, null, "");

        etkinlikService.etkinlikEkle(e1);
        etkinlikService.etkinlikEkle(e2);
        // Önceden kaydedilmiş ve uygulama kapalıyken süresi dolmuş planı temsil eder.
        assertTrue(veri.etkinlikEkle(e3));
        veri.verileriYukle();

        List<Etkinlik> liste = etkinlikService.planlanmisVeGecmisEtkinlikleriGetir();
        assertEquals("ETK-003", etkinlikService.tariheGoreSirala(liste).get(0).getId());
        assertEquals("ETK-003", etkinlikService.butceyeGoreSirala(liste).get(0).getId());
        assertEquals("ETK-002", etkinlikService.adaGoreSirala(liste).get(0).getId());

        assertEquals(1, etkinlikService.gecmisEtkinlikleriGuncelle(LocalDateTime.now()));
        assertEquals(1, etkinlikService.gecmisEtkinlikleriGetir().size());
        var eski = etkinlikService.duzenlemeKopyasi(e3.getId());
        eski.setDurum(EtkinlikDurumu.PLANLANDI);
        assertThrows(IllegalArgumentException.class, () -> etkinlikService.etkinlikGuncelle(eski));
    }

    /** Hem elle hem şablondan oluşturulan etkinliklerde geçmiş başlangıç tarihini sınar. */
    @Test
    void gecmisBaslangicElleVeSablondanReddedilir() {
        var bas = LocalDateTime.now().minusHours(1);
        var aday = new PiknikEtkinligi("ETK-001", "Piknik", bas, bas.plusHours(2),
                40, "Park", (byte) 10, EtkinlikDurumu.PLANLANDI, false, null, "");
        assertThrows(IllegalArgumentException.class, () -> etkinlikService.etkinlikEkle(aday));
        assertThrows(IllegalArgumentException.class, () -> saatliPlan(null, bas, 120));
        assertTrue(etkinlikService.planlanmisVeGecmisEtkinlikleriGetir().isEmpty());
    }

    /** Plan geçmişe alınmak istendiğinde değişikliğin reddedildiğini ve ilk tarihin korunduğunu doğrular. */
    @Test
    void gecmiseTasinanPlanEskiTarihiniKorur() {
        var plan = planla(null);
        var kopya = etkinlikService.duzenlemeKopyasi(plan.getId());
        var bas = LocalDateTime.now().minusDays(1);
        kopya.setZamanAraligi(bas, bas.plusHours(1));
        assertThrows(IllegalArgumentException.class, () -> etkinlikService.etkinlikGuncelle(kopya));
        assertSame(plan, etkinlikService.etkinlikBul(plan.getId()));
        veri.verileriYukle();
        assertEquals(plan.getBaslangicZamani(), etkinlikService.etkinlikBul(plan.getId()).getBaslangicZamani());
    }

    /** Konsolun geçmiş başlangıç ve erken bitiş için yeniden tarih istediğini denetler. */
    @Test
    void konsoldaGecmisBaslangicVeErkenBitisTekrarSorulur() throws Exception {
        var bas = LocalDateTime.now().plusDays(3).toLocalDate().atTime(12, 0);
        String tarih = TarihIslemleri.tarihSaatFormatla(bas);
        String cikti = konsol("5\n2\n1\n01.01.2000 12:00\n" + tarih + "\n" + tarih + "\n"
                + TarihIslemleri.tarihSaatFormatla(bas.plusHours(2)) + "\n50\nPark\n10\n0\n");
        assertTrue(cikti.contains("başlangıcı şu andan sonra"));
        assertTrue(cikti.contains("Bitiş zamanı başlangıçtan sonra"));
        assertTrue(cikti.contains("gerçek planlanmış etkinliğe dönüştürüldü"));
    }

    /** Hafta ve katılım bilgilerinin tekrar yüklendiğini doğrular. */
    @Test
    void elliIkiHaftaVeKalicilikCalismali() {
        ArkadasGrubu grup = grupService.grupOlustur("Yıllık Plan", "52 hafta", "Ece", "TestParola123".toCharArray());
        meydanOkumaService.haftaDurumuGuncelle(grup.getGrupId(), 1, true);
        meydanOkumaService.haftaDurumuGuncelle(grup.getGrupId(), 26, true);
        planla(grup.getGrupId());
        katilimService.katilimKaydetVeyaGuncelle("ETK-001", "UYE-001", KatilimDurumu.KATILIYOR, "Geliyorum");

        veri.tumVerileriKaydet();
        veri.verileriYukle();

        assertNotNull(grupService.grupBul(grup.getGrupId()));
        assertEquals(2, meydanOkumaService.tamamlananSayisi(grup.getGrupId()));
        assertEquals(1, katilimService.etkinligeGoreGetir("ETK-001").size());
        assertTrue(meydanOkumaService.tumGruplarMatrisiOlustur(grupService.tumGruplariGetir())[0][25]);
    }

    /** Geçersiz bütçe, tarih ve eksik sütun davranışını sınar. */
    @Test
    void hataliGirdiVeBozukDosyaSatirlariYonetilmeli() {
        assertThrows(GecersizButceException.class, () -> {
            GrupUyesi u = new GrupUyesi("U1", "Test", "G1");
            u.setMaksButce(-50.0);
        });
        assertThrows(DateTimeParseException.class, () -> TarihIslemleri.tarihCoz("bozuk-tarih"));

        // Bozuk veri satırı programı çökertmeden atlanmalı
        DosyaIslemleri.satirlariYaz(tempDir.toString(), VeriYonetimi.DOSYA_GRUPLAR,
                Collections.singletonList("BOZUK|SATIR"));
        veri.verileriYukle();
        assertFalse(veri.getYuklemeUyarilari().isEmpty());
        assertEquals(4, etkinlikService.varsayilanSablonlariGetir().size());
    }

    /** Veri dizini yerine geçici bir dosya vererek gerçek bir yazma hatası oluşturur. */
    private void yazmayiEngelle() throws java.io.IOException {
        veri.veriDizininiAyarla(java.nio.file.Files.createTempFile(tempDir, "engel", ".tmp").toString());
    }

    /** Uygulamanın yeniden açılmasını sınamak için verileri geçici dizine kaydedip tekrar yükler. */
    private void cikisVeAcilis() {
        veri.veriDizininiAyarla(tempDir.toString());
        veri.tumVerileriKaydet();
        veri.verileriYukle();
    }

    /** Dosyaya yazılamayan oy ve oylama sonucu değişikliklerinin geri alındığını doğrular. */
    @Test
    void basarisizOyVeSonuclandirmaGeriAlinir() throws Exception {
        var g = grupService.grupOlustur("Gezi", "", "Ada");
        var a = planla(g.getId());
        var b = planla(g.getId());
        var adaylar = List.of(a.getId(), b.getId());
        var bitis = LocalDateTime.now().plusDays(1);
        var o = oylamaService.oylamaOlustur(g.getId(), "Gezi", bitis, adaylar, true);
        var hata = java.io.UncheckedIOException.class;
        yazmayiEngelle();
        assertThrows(hata, () -> oylamaService.oylamaOlustur(g.getId(), "Yeni", bitis, adaylar));
        assertEquals(1, veri.getOylamalar().size());
        assertThrows(hata, () -> oylamaService.oyKullan(o.getId(), g.getYoneticiId(), a.getId()));
        assertTrue(o.getUyeOylari().isEmpty());
        veri.veriDizininiAyarla(tempDir.toString());
        oylamaService.oyKullan(o.getId(), g.getYoneticiId(), a.getId());
        yazmayiEngelle();
        assertThrows(hata, () -> oylamaService.oyKullan(o.getId(), g.getYoneticiId(), b.getId()));
        assertEquals(a.getId(), o.getUyeOylari().get(g.getYoneticiId()));
        assertThrows(hata, () -> oylamaService.oylamayiSonuclandir(o.getId()));
        assertNull(o.getSecilenEtkinlikId());
        assertEquals(com.hadibiplan.model.OylamaDurumu.ACIK, o.getDurum());
        cikisVeAcilis();
        var kayit = oylamaService.oylamaBul(o.getId());
        assertEquals(o.getUyeOylari(), kayit.getUyeOylari());
        assertEquals(o.getDurum(), kayit.getDurum());
    }

    /** Kayıt hatasında katılım yanıtının ve haftalık ilerlemenin eski hâline döndüğünü denetler. */
    @Test
    void katilimVeHaftaYazmaHatasindaGeriAlinir() throws Exception {
        var g = grupService.grupOlustur("Gezi", "", "Ada");
        var a = planla(g.getId());
        var b = planla(g.getId());
        var id = g.getYoneticiId();
        var k = katilimService.katilimKaydetVeyaGuncelle(a.getId(), id, KatilimDurumu.BELIRSIZ, "Eski");
        var zaman = k.getGuncellemeZamani();
        yazmayiEngelle();
        var hata = java.io.UncheckedIOException.class;
        assertThrows(hata, () -> katilimService.katilimKaydetVeyaGuncelle(a.getId(), id, KatilimDurumu.KATILIYOR, "Yeni"));
        assertThrows(hata, () -> katilimService.katilimKaydetVeyaGuncelle(b.getId(), id, KatilimDurumu.KATILIYOR, ""));
        assertEquals(zaman, k.getGuncellemeZamani());
        assertEquals(KatilimDurumu.BELIRSIZ, k.getDurum());
        assertEquals("Eski", k.getNot());
        assertEquals(1, veri.getKatilimKayitlari().size());
        assertThrows(hata, () -> meydanOkumaService.haftaDurumuGuncelle(g.getId(), 1, true));
        assertFalse(veri.grupIlerlemesi(g.getId())[0]);
        cikisVeAcilis();
        assertEquals(1, veri.getKatilimKayitlari().size());
        assertEquals("Eski", veri.getKatilimKayitlari().get(0).getNot());
        assertFalse(veri.grupIlerlemesi(g.getId())[0]);
    }

    /** Yazma hatasında grup, üye ve tercih bilgilerinin korunduğunu doğrular. */
    @Test
    void grupUyeVeTercihlerYazmaHatasindaKorunur() throws Exception {
        var g = grupService.grupOlustur("Gezi", "Eski", "Ada");
        var u = grupService.oturumSahibi();
        yazmayiEngelle();
        var hata = java.io.UncheckedIOException.class;
        assertThrows(hata, () -> grupService.grupGuncelle(g.getId(), "Yeni", "Yeni"));
        assertThrows(hata, () -> grupService.uyeEkle(g.getId(), "Can", "", "", false, null));
        assertThrows(hata, () -> grupService.uyeBilgiGuncelle(g.getId(), u.getId(), "Deniz", "a@b.com", "05321234565"));
        assertThrows(hata, () -> grupService.uyeTercihGuncelle(g.getId(), u.getId(), 50.0, null, null, null, null, "Park"));
        assertSame(u, grupService.oturumSahibi());
        assertEquals("Ada", u.getAdSoyad());
        assertNull(u.getMaksButce());
        assertTrue(u.getKonumTercihi().isEmpty());
        assertEquals("Eski", g.getAciklama());
        assertEquals(1, g.getUyeler().size());
        cikisVeAcilis();
        assertEquals("Gezi", grupService.grupBul(g.getId()).getGrupAdi());
        assertEquals("Ada", grupService.uyeBul(g.getId(), u.getId()).getAdSoyad());
    }

    /** Etkinlik kaydedilemediğinde hem kayıtların hem liste sırasının korunduğunu sınar. */
    @Test
    void etkinlikYazmaHatasindaKayitlarVeSiraKorunur() throws Exception {
        var a = planla(null);
        var b = planla(null);
        var once = veri.getEtkinlikDeposu().tumunuGetir();
        var kopya = etkinlikService.duzenlemeKopyasi(a.getId());
        kopya.setAd("Yeni");
        yazmayiEngelle();
        var hata = java.io.UncheckedIOException.class;
        assertThrows(hata, () -> planla(null));
        assertThrows(hata, () -> etkinlikService.etkinlikSil(a.getId()));
        assertThrows(hata, () -> etkinlikService.etkinlikGuncelle(kopya));
        assertThrows(hata, () -> etkinlikService.gecmisEtkinlikleriGuncelle(LocalDateTime.now().plusDays(6)));
        assertSame(a, etkinlikService.etkinlikBul(a.getId()));
        assertEquals(once, veri.getEtkinlikDeposu().tumunuGetir());
        assertEquals(com.hadibiplan.model.EtkinlikDurumu.PLANLANDI, b.getDurum());
        cikisVeAcilis();
        assertEquals(a.getAd(), etkinlikService.etkinlikBul(a.getId()).getAd());
        assertEquals(2, etkinlikService.planlanmisVeGecmisEtkinlikleriGetir().size());
    }

    /** Pasif üyenin tercihlerinin planları ve oylama adaylarını elemediğini doğrular. */
    @Test
    void pasifUyePlanVeOylamaAdaylariniElemez() {
        var g = grupService.grupOlustur("Gezi", "", "Ada");
        var u = grupService.uyeEkle(g.getId(), "Ali", false);
        var bas = LocalDateTime.now().plusDays(3);
        grupService.oturumSahibi().setMaksButce(100.0);
        u.setMaksButce(10.0);
        u.setMusaitGunler(EnumSet.of(bas.getDayOfWeek().plus(2)));
        u.setAktif(false);
        var plan = etkinlikService.sablondanPlanliEtkinlikOlustur("TPL-KAFE", g.getId(),
                bas, bas.plusHours(1), 50, "Park", (byte) 1);
        var sonuc = etkinlikService.akilliOnerilerUret(g.getId()).get(0);
        assertEquals(plan, sonuc.getEtkinlik());
        assertEquals(75, sonuc.getButceUyumuYuzde());
        assertNull(sonuc.getZamanUyumuYuzde());
        assertEquals(List.of(plan), oylamaService.uygunAdaylar(g.getId()));
        assertSame(u, grupService.uyeBul(g.getId(), u.getId()));
        u.setAktif(true);
        assertTrue(oylamaService.uygunAdaylar(g.getId()).isEmpty());
    }

    /** Pasif üyelerin kişiselleştirilmiş önerileri ve uyum puanlarını etkilemediğini denetler. */
    @Test
    void pasifUyeKisisellestirmeyiVeUyumPuaniniEtkilemez() {
        var g = grupService.grupOlustur("Gezi", "", "Ada");
        var u = grupService.uyeEkle(g.getId(), "Ali", false);
        var plan = planla(g.getId());
        u.setKonumTercihi("Sahil");
        u.ilgiAlaniEkle(EtkinlikKategorisi.KAFE);
        u.setAktif(false);
        var genel = etkinlikService.akilliOnerilerUret(g.getId());
        assertFalse(genel.isEmpty());
        assertTrue(genel.stream().allMatch(s -> s.getEtkinlik().isSablonMu()));
        grupService.uyeTercihGuncelle(g.getId(), g.getYoneticiId(), null,
                EnumSet.of(EtkinlikKategorisi.PIKNIK), null, null, null, "Park");
        var sonuc = etkinlikService.akilliOnerilerUret(g.getId()).get(0);
        assertEquals(100, sonuc.getIlgiUyumuYuzde());
        assertEquals(100, sonuc.getKonumUyumuYuzde());
        assertEquals(100.0, etkinlikService.uyumHaritasiHesapla(g.getId(), List.of(plan)).get(plan.getId()));
        u.setAktif(true);
        assertEquals(50.0, etkinlikService.uyumHaritasiHesapla(g.getId(), List.of(plan)).get(plan.getId()));
    }

    /** İletişim bilgisi biçimlerini ve geçersiz telefonla yapılan güncellemenin reddini sınar. */
    @Test
    void iletisimBicimleriVeGecersizTelefonGuncellemesi() {
        var g = grupService.grupOlustur("Gezi", "", "Ada");
        var u = grupService.uyeEkle(g.getId(), "Ali", "Ali.Kaya+1@posta.example.org", "05321234567", false);
        for (String adres : List.of("@", "abc@", "@deneme", "abc@@gmail", "a@b", "a..b@c.com",
                "ad soyad@a.com", "a@-b.com", "a@b..com", "a@b.c")) {
            assertThrows(IllegalArgumentException.class, () -> u.setEposta(adres));
        }
        for (String tel : List.of("123", "053212345678", "0532abc4567", "+49 532 123 45 67", "0532)1234567")) {
            assertThrows(IllegalArgumentException.class, () ->
                    grupService.uyeBilgiGuncelle(g.getId(), u.getId(), "Deniz", "d@example.org", tel));
        }
        assertEquals("Ali", u.getAdSoyad());
        assertEquals("ali.kaya+1@posta.example.org", u.getEposta());
        for (String tel : List.of("5321234567", "0 (532) 123-45-67", "+90 532 123 45 67", "00905321234567")) {
            u.setTelefon(tel);
            assertEquals("05321234567", u.getTelefon());
        }
        u.setTelefon("+90 (212) 123 45 67");
        assertEquals("02121234567", u.getTelefon());
    }

    /** Konsolun hatalı e-posta veya telefon girişinden sonra aynı alanı yeniden sorduğunu doğrular. */
    @Test
    void konsoldaHataliIletisimAlaniTekrarSorulur() throws Exception {
        String cikti = konsol("1\n2\nGezi\nTest\nAda\nTestParola123\n"
                + "2\nGRP-001\n2\nAli\nabc@\nali@example.org\n123\n05321234567\nH\nUyeParola123\n"
                + "2\nGRP-001\n3\nUYE-002\nDeniz\na@@b.com\n\nabc\n+90 212 123 45 67\n0\n");
        assertEquals(2, cikti.split("Geçerli bir e-posta", -1).length - 1);
        assertEquals(2, cikti.split("Geçerli bir telefon", -1).length - 1);
        String dosya = java.nio.file.Files.readString(tempDir.resolve("data/members.txt"));
        assertTrue(dosya.contains("Deniz|ali@example.org|02121234567"));
    }

    /** Eski dosyadaki hatalı iletişim bilgisinin üye kaybına yol açmadığını denetler. */
    @Test
    void eskiGecersizIletisimUyeKaydiniSilmez() throws Exception {
        var g = grupService.grupOlustur("Gezi", "", "Ada");
        var u = grupService.uyeEkle(g.getId(), "Ali", "ali@example.org", "05321234567", false);
        var dosya = tempDir.resolve("members.txt");
        String eski = java.nio.file.Files.readString(dosya).replace("ali@example.org", "ali@").replace("05321234567", "555");
        java.nio.file.Files.writeString(dosya, eski);
        veri.verileriYukle();
        var kayit = grupService.uyeBul(g.getId(), u.getId());
        assertEquals("Ali", kayit.getAdSoyad());
        assertEquals("-", kayit.getTelefon());
        assertEquals("belirtilmedi@hadibiplan.local", kayit.getEposta());
        try (var yedekler = java.nio.file.Files.newDirectoryStream(tempDir, "members.txt.*.bak")) {
            assertEquals(eski, java.nio.file.Files.readString(yedekler.iterator().next()));
        }
    }

    /** Hesap ve katılım yanıtları değiştiğinde kişisel ana ekranın yenilendiğini doğrular. */
    @Test
    void kisiselAnaEkranOturumVeYanitlarlaYenilenir() throws Exception {
        veri.veriDizininiAyarla(tempDir.resolve("data").toString());
        var g = grupService.grupOlustur("Kampüs", "", "Ada", "TestParola123".toCharArray());
        var u = grupService.uyeEkle(g.getId(), "Ece", "", "", false, "TestParola123".toCharArray());
        var a = planla(g.getId());
        var b = planla(null);
        meydanOkumaService.haftaDurumuGuncelle(g.getId(), 1, true);
        var o = oylamaService.oylamaOlustur(g.getId(), "Gezi", LocalDateTime.now().plusDays(1),
                List.of(a.getId(), b.getId()));
        grupService.uyeTercihGuncelle(g.getId(), g.getYoneticiId(), 100.0, null, null, null, null);
        var diger = grupService.grupOlustur("Diğer", "", "Can", "TestParola123".toCharArray());
        planla(diger.getId());
        veri.tumVerileriKaydet();
        String cikti = konsol("13\n" + g.getYoneticiId() + "\nTestParola123\n7\n3\n" + o.getId()
                + "\n" + a.getId() + "\n8\n" + a.getId() + "\n1\n1\n\n8\n" + b.getId()
                + "\n1\n2\n\n13\n" + u.getId() + "\nTestParola123\n13\n\n0\n");
        assertFalse(cikti.substring(0, cikti.indexOf("Giriş başarılı")).contains("Hoş geldin"));
        String ada = cikti.substring(cikti.indexOf("Hoş geldin, Ada"), cikti.indexOf("Hoş geldin, Ece"));
        assertTrue(ada.contains("Grubun: Kampüs") && ada.contains("Bütçen: 100"));
        assertTrue(ada.contains("Grup ilerlemesi: 1/52"));
        assertTrue(ada.contains("Oy bekleyen oylamalar: 1") && ada.contains("Oy bekleyen oylamalar: 0"));
        assertTrue(ada.contains("Yaklaşan etkinlikler: 2  |  Yanıt bekleyenler: 2"));
        assertTrue(ada.contains("Yaklaşan etkinlikler: 1  |  Yanıt bekleyenler: 0"));
        assertTrue(ada.contains("En yakın etkinlik: " + a.getAd()));
        String ece = cikti.substring(cikti.indexOf("Hoş geldin, Ece"));
        assertTrue(ece.contains("Bütçen: Belirtilmedi") && ece.contains("Oy bekleyen oylamalar: 1"));
        assertTrue(ece.contains("Yaklaşan etkinlikler: 2  |  Yanıt bekleyenler: 2"));
        assertFalse(ece.substring(ece.lastIndexOf("Üye ID (boş")).contains("Hoş geldin"));
    }

    /** Oylama bitiş sınırını yalnızca seçilen adaylar arasındaki ilk başlangıcın belirlediğini sınar. */
    @Test
    void oylamaYalnizSecilenEnErkenAdaydanOnceBiter() throws OylamaException {
        var g = grupService.grupOlustur("Gezi", "", "Ada");
        var bas = LocalDateTime.now().plusDays(4).withSecond(0).withNano(0);
        saatliPlan(g.getId(), bas.minusDays(1), 60);
        var ilk = saatliPlan(g.getId(), bas, 60);
        var son = saatliPlan(g.getId(), bas.plusDays(1), 60);
        var adaylar = List.of(son.getId(), ilk.getId());
        for (var bitis : List.of(LocalDateTime.now().minusMinutes(1), bas, bas.plusMinutes(1), bas.plusDays(2))) {
            assertThrows(OylamaException.class, () ->
                    oylamaService.oylamaOlustur(g.getId(), "Gezi", bitis, adaylar));
        }
        assertTrue(veri.getOylamalar().isEmpty());
        var o = oylamaService.oylamaOlustur(g.getId(), "Gezi", bas.minusMinutes(1), adaylar);
        assertEquals(adaylar, o.getAdayEtkinlikIdleri());
        assertEquals(bas.minusMinutes(1), o.getBitisTarihi());
    }

    /** Açık oylamadaki etkinliğin oylama bitiş saatine taşınamadığını doğrular. */
    @Test
    void acikOylamadakiEtkinlikBitisSaatineAlinamaz() throws OylamaException {
        var g = grupService.grupOlustur("Gezi", "", "Ada");
        var a = planla(g.getId());
        var b = planla(g.getId());
        var bitis = LocalDateTime.now().plusDays(2);
        oylamaService.oylamaOlustur(g.getId(), "Gezi", bitis, List.of(a.getId(), b.getId()));
        var kopya = etkinlikService.duzenlemeKopyasi(a.getId());
        kopya.setZamanAraligi(bitis, bitis.plusHours(1));
        assertThrows(IllegalArgumentException.class, () -> etkinlikService.etkinlikGuncelle(kopya));
        assertSame(a, etkinlikService.etkinlikBul(a.getId()));
        kopya.setZamanAraligi(bitis.plusMinutes(1), bitis.plusHours(1));
        etkinlikService.etkinlikGuncelle(kopya);
    }

    /** Çakışma testleri için belirtilen saatte başlayan ve verilen dakika kadar süren bir kafe planı oluşturur. */
    private Etkinlik saatliPlan(String grupId, LocalDateTime bas, int dakika) {
        return etkinlikService.sablondanPlanliEtkinlikOlustur("TPL-KAFE", grupId,
                bas, bas.plusMinutes(dakika), 50, "Park", (byte) 10);
    }

    /** Gece yarısını aşan planla çakışma olduğunda önceki katılım yanıtının korunduğunu doğrular. */
    @Test
    void geceYarisiCakismasiEskiYanitiKorur() throws Exception {
        var g = grupService.grupOlustur("Gezi", "", "Ada");
        var id = g.getYoneticiId();
        var bas = LocalDateTime.now().plusDays(3).toLocalDate().atTime(23, 0);
        var a = saatliPlan(g.getId(), bas, 120);
        var b = saatliPlan(null, bas.plusHours(1), 120);
        katilimService.katilimKaydetVeyaGuncelle(a.getId(), id, KatilimDurumu.KATILIYOR, "");
        var eski = katilimService.katilimKaydetVeyaGuncelle(b.getId(), id, KatilimDurumu.BELIRSIZ, "Belki");
        var yol = tempDir.resolve("attendance.txt");
        var once = java.nio.file.Files.readString(yol);
        var hata = assertThrows(IllegalArgumentException.class, () ->
                katilimService.katilimKaydetVeyaGuncelle(b.getId(), id, KatilimDurumu.KATILIYOR, "Yeni"));
        assertTrue(hata.getMessage().contains("60 dakika"));
        assertTrue(hata.getMessage().contains(a.getId()) && hata.getMessage().contains(b.getId()));
        assertEquals(KatilimDurumu.BELIRSIZ, eski.getDurum());
        assertEquals("Belki", eski.getNot());
        assertEquals(once, java.nio.file.Files.readString(yol));
        katilimService.katilimKaydetVeyaGuncelle(a.getId(), id, KatilimDurumu.KATILMIYOR, "");
        katilimService.katilimKaydetVeyaGuncelle(b.getId(), id, KatilimDurumu.KATILIYOR, "");
    }

    /** Bitişik planlara izin verildiğini, saat değişikliği ve yeniden açma sırasında çakışmaların denetlendiğini sınar. */
    @Test
    void bitisikPlanlarSerbestSaatDegisikligiVeYenidenAcmaDenetlenir() {
        var g = grupService.grupOlustur("Gezi", "", "Ada");
        var id = g.getYoneticiId();
        var bas = LocalDateTime.now().plusDays(3).toLocalDate().atTime(12, 0);
        var a = saatliPlan(g.getId(), bas, 120);
        var b = saatliPlan(g.getId(), bas.plusHours(2), 60);
        for (var e : List.of(a, b, a)) {
            katilimService.katilimKaydetVeyaGuncelle(e.getId(), id, KatilimDurumu.KATILIYOR, "Geliyorum");
        }
        assertEquals(2, veri.getKatilimKayitlari().size());
        var yeni = etkinlikService.duzenlemeKopyasi(b.getId());
        yeni.setZamanAraligi(bas.plusMinutes(30), bas.plusMinutes(90));
        assertThrows(IllegalArgumentException.class, () -> etkinlikService.etkinlikGuncelle(yeni));
        assertSame(b, etkinlikService.etkinlikBul(b.getId()));
        yeni.setDurum(EtkinlikDurumu.IPTAL);
        etkinlikService.etkinlikGuncelle(yeni);
        var tekrar = etkinlikService.duzenlemeKopyasi(b.getId());
        tekrar.setDurum(EtkinlikDurumu.PLANLANDI);
        assertThrows(IllegalArgumentException.class, () -> etkinlikService.etkinlikGuncelle(tekrar));
        assertEquals(EtkinlikDurumu.IPTAL, etkinlikService.etkinlikBul(b.getId()).getDurum());
    }

    /** Çakışmanın üyeye göre değerlendirildiğini ve iptal edilen planın katılımı engellemediğini doğrular. */
    @Test
    void cakismaKisiyeOzeldirVeIptalEdilenPlanEngellemez() {
        var g = grupService.grupOlustur("Gezi", "", "Ada", "TestParola123".toCharArray());
        var u = grupService.uyeEkle(g.getId(), "Ali", "", "", false, "TestParola123".toCharArray());
        var bas = LocalDateTime.now().plusDays(2);
        var a = saatliPlan(g.getId(), bas, 60);
        var b = saatliPlan(g.getId(), bas, 60);
        katilimService.katilimKaydetVeyaGuncelle(a.getId(), g.getYoneticiId(), KatilimDurumu.KATILIYOR, "");
        assertThrows(IllegalArgumentException.class, () -> katilimService.katilimKaydetVeyaGuncelle(
                b.getId(), g.getYoneticiId(), KatilimDurumu.KATILIYOR, ""));
        assertTrue(katilimService.etkinligeGoreGetir(b.getId()).isEmpty());
        giris(u.getId());
        assertTrue(katilimService.oturumCakismasi(b).isEmpty());
        katilimService.katilimKaydetVeyaGuncelle(b.getId(), u.getId(), KatilimDurumu.KATILIYOR, "");
        giris(g.getYoneticiId());
        var iptal = etkinlikService.duzenlemeKopyasi(a.getId());
        iptal.setDurum(EtkinlikDurumu.IPTAL);
        etkinlikService.etkinlikGuncelle(iptal);
        katilimService.katilimKaydetVeyaGuncelle(b.getId(), g.getYoneticiId(), KatilimDurumu.KATILIYOR, "");
    }

    /** Yazma hatasında özgün nedenin korunduğunu doğrular. */
    @Test
    void yazmaHatasiBildirilmeli() throws java.io.IOException {
        var engel = java.nio.file.Files.createFile(tempDir.resolve("dosya"));
        veri.veriDizininiAyarla(engel.toString());
        var hata = assertThrows(com.hadibiplan.exception.VeriKayitException.class, veri::gruplariKaydet);
        assertEquals(VeriYonetimi.DOSYA_GRUPLAR, hata.getDosyaAdi());
        assertNotNull(hata.getCause());
        assertEquals(0, java.nio.file.Files.size(engel));
    }

    /** Hafta dizisinin ve üye kümesinin dışarıdan bozulmasını sınar. */
    @Test
    void haftalarVeUyelerDisaridanDegistirilemez() {
        var g = grupService.grupOlustur("Test ekibi", "", "Deniz", "TestParola123".toCharArray());
        assertThrows(UnsupportedOperationException.class, () -> g.getUyeler().clear());
        var haftalar = meydanOkumaService.getHaftalar();
        assertEquals(52, haftalar.length);
        assertEquals(EtkinlikKategorisi.KULTUR, haftalar[5].getKategori());
        assertEquals(EtkinlikKategorisi.YEMEK, haftalar[6].getKategori());
        haftalar[0] = null;
        assertNotNull(meydanOkumaService.getHaftalar()[0]);
        meydanOkumaService.grupDurumunuGetir(g.getGrupId())[0] = true;
        assertEquals(0, meydanOkumaService.tamamlananSayisi(g.getGrupId()));
    }

    /** Gece yarısını aşan planın elenmesini ve uyum sırasını sınar. */
    @Test
    void uyumSiralamasiVeGeceYarisiKontrolu() {
        var g = grupService.grupOlustur("Akşam ekibi", "", "Deniz", "TestParola123".toCharArray());
        grupService.uyeTercihGuncelle(g.getGrupId(), g.getYoneticiId(), 100.0,
                EnumSet.of(EtkinlikKategorisi.PIKNIK), null, LocalTime.of(18, 0), LocalTime.of(23, 0));
        var bas = LocalDateTime.now().plusDays(3).toLocalDate().atTime(21, 0);
        var iyi = etkinlikService.sablondanPlanliEtkinlikOlustur("TPL-PIKNIK", g.getGrupId(),
                bas, bas.plusHours(1), 60, "Park", (byte) 5);
        var gece = etkinlikService.sablondanPlanliEtkinlikOlustur("TPL-KAFE", g.getGrupId(),
                bas, bas.plusHours(4), 60, "Kafe", (byte) 5);
        assertEquals(iyi, etkinlikService.uyumaGoreSirala(g.getGrupId(), List.of(gece, iyi)).get(0));
        assertEquals(1, etkinlikService.akilliOnerilerUret(g.getGrupId()).size());
    }

    /** Kontenjan sınırını ve grup silinince ortak planın korunmasını doğrular. */
    @Test
    void ortakEtkinlikteKontenjanVeGrupSilme() {
        var a = grupService.grupOlustur("Grup A", "", "Ada", "TestParola123".toCharArray());
        var b = grupService.grupOlustur("Grup B", "", "Bora", "TestParola123".toCharArray());
        var bas = LocalDateTime.now().plusDays(2);
        var e = etkinlikService.sablondanPlanliEtkinlikOlustur("TPL-KAFE", null, bas, bas.plusHours(1),
                50, "Kafe", (byte) 1);
        giris(a.getYoneticiId());
        katilimService.katilimKaydetVeyaGuncelle(e.getId(), a.getYoneticiId(), KatilimDurumu.KATILIYOR, "");
        giris(b.getYoneticiId());
        assertThrows(IllegalArgumentException.class, () -> katilimService.katilimKaydetVeyaGuncelle(
                e.getId(), b.getYoneticiId(), KatilimDurumu.KATILIYOR, ""));
        giris(a.getYoneticiId());
        assertThrows(IllegalArgumentException.class, () -> grupService.uyeSil(a.getGrupId(), a.getYoneticiId()));
        assertTrue(grupService.grupSil(a.getGrupId()));
        veri.verileriYukle();
        assertTrue(katilimService.etkinligeGoreGetir(e.getId()).isEmpty());
        assertNotNull(etkinlikService.etkinlikBul(e.getId()));
    }

    /** Farklı rollerde aynı kimliğin eşit sayıldığını doğrular. */
    @Test
    void kimlikVeKalitimSozlesmesi() {
        GrupUyesi a = new com.hadibiplan.model.StandartUye("UYE-01", "Ada", "G1");
        GrupUyesi b = new com.hadibiplan.model.GrupYoneticisi("uye-01", "Ece", "G1");
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        assertNotEquals(a.getRolAdi(), b.getRolAdi());
        assertEquals(1, new java.util.HashSet<>(List.of(a, b)).size());
        assertThrows(IllegalArgumentException.class, () -> new OneriSonucu(
                planla(null), 101, 50, 100, 70, true, true, ""));
    }

    /** Kimlik ve bildirim arayüzlerini aynı nesnede sınar. */
    @Test
    void arayuzlerUzerindenIslemYapilabilir() {
        Etkinlik plan = planla(null);
        com.hadibiplan.interfaces.Kimlikli kayit = plan;
        com.hadibiplan.interfaces.Hatirlatilabilir hedef = plan;
        assertEquals(plan.getId(), kayit.getId());
        assertEquals(plan.hashCode(), kayit.kimlikHashKodu());
        assertFalse(hedef.hatirlatmaZamaniGeldiMi(LocalDateTime.now()));
    }

    /** Tek örnek ve koleksiyon kopyalarının bağımsızlığını denetler. */
    @Test
    void singletonVeDepoKopyalari() {
        assertSame(veri, VeriYonetimi.getInstance());
        var grup = grupService.grupOlustur("Takım", "", "Ada", "TestParola123".toCharArray());
        assertThrows(UnsupportedOperationException.class, () -> veri.getGruplar().clear());
        assertThrows(UnsupportedOperationException.class, () -> veri.getGrupUyeleriMap().get(grup.getId()).clear());
        veri.getHaftalikIlerleme().get(grup.getId())[0] = true;
        assertFalse(veri.grupIlerlemesi(grup.getId())[0]);
        int once = VeriYonetimi.getToplamKayitSayisi();
        planla(grup.getId());
        assertEquals(once + 1, VeriYonetimi.getToplamKayitSayisi());
    }

    /** Alt türlerle oluşturulan depoda yinelenen kimliği sınar. */
    @Test
    void generikDepoAltTurVeTekrarKontrolu() {
        PiknikEtkinligi piknik = (PiknikEtkinligi) planla(null);
        var depo = new com.hadibiplan.repository.EtkinlikDeposu<Etkinlik>(List.of(piknik));
        assertFalse(depo.ekle(piknik));
        assertSame(piknik, depo.idIleBul(piknik.getId().toLowerCase(java.util.Locale.ROOT)));
        depo.tumunuGetir().clear();
        assertEquals(1, depo.boyut());
        assertEquals(List.of(piknik), depo.filtrele(java.util.Objects::nonNull));
    }

    /** Büyük ve küçük harfle aynı aday ve üyenin tekrarını denetler. */
    @Test
    void adayVeOyKimliklerindeHarfFarkiTekrarOlusturmaz() throws OylamaException {
        var o = new Oylama("OY-1", "GRP-1", "Gezi", LocalDateTime.now().plusDays(1));
        o.adayEkle("ETK-1");
        o.adayEkle("etk-1");
        assertThrows(OylamaException.class, o::oylamayiBaslat);
        o.adayEkle("ETK-2");
        o.oylamayiBaslat();
        o.oyKullan("UYE-1", "etk-1");
        assertEquals("ETK-1", o.getUyeOylari().get("UYE-1"));
        assertThrows(OylamaException.class, () -> o.oyKullan("uye-1", "ETK-2"));
    }

    /** Altı dosyadaki ilişkileri ve son haftayı yeniden yükleyerek doğrular. */
    @Test
    void planOylamaKatilimVeYilSonuYenidenAcilistaKorunur() throws Exception {
        var grup = grupService.grupOlustur("İzmir ekibi", "Kıyı", "Çağla", "TestParola123".toCharArray());
        var uye = (com.hadibiplan.model.StandartUye) grupService.uyeEkle(grup.getId(), "Öykü", "", "", false, "TestParola123".toCharArray());
        uye.setHatirlatmaIstiyorMu(false);
        giris(uye.getId());
        grupService.uyeTercihGuncelle(grup.getId(), uye.getId(), 100.0,
                EnumSet.of(EtkinlikKategorisi.PIKNIK), null, null, null);
        giris(grup.getYoneticiId());
        var piknik = planla(grup.getId());
        var bas = LocalDateTime.now().plusDays(3);
        var kafe = etkinlikService.sablondanPlanliEtkinlikOlustur("TPL-KAFE", grup.getId(),
                bas, bas.plusHours(2), 90, "Çarşı", (byte) 5);
        var adaylar = etkinlikService.akilliOnerilerUret(grup.getId()).stream()
                .map(o -> o.getEtkinlik().getId()).toList();
        assertEquals(List.of(piknik.getId(), kafe.getId()), adaylar);
        var o = oylamaService.oylamaOlustur(grup.getId(), "Hafta sonu", bas.minusDays(1), adaylar, true);
        giris(uye.getId());
        oylamaService.oyKullan(o.getId(), uye.getId(), kafe.getId());
        oylamaService.oyKullan(o.getId(), uye.getId(), piknik.getId());
        giris(grup.getYoneticiId());
        oylamaService.oylamayiSonuclandir(o.getId());
        giris(uye.getId());
        katilimService.katilimKaydetVeyaGuncelle(piknik.getId(), uye.getId(), KatilimDurumu.BELIRSIZ, "");
        katilimService.katilimKaydetVeyaGuncelle(piknik.getId(), uye.getId(), KatilimDurumu.KATILIYOR, "Çay");
        giris(grup.getYoneticiId());
        meydanOkumaService.haftaDurumuGuncelle(grup.getId(), 52, true);
        veri.verileriYukle();
        assertTrue(veri.getYuklemeUyarilari().isEmpty(), veri.getYuklemeUyarilari().toString());
        var yuklenen = oylamaService.oylamaBul(o.getId());
        assertEquals(piknik.getId(), yuklenen.getSecilenEtkinlikId());
        assertEquals(1, yuklenen.getUyeOylari().size());
        giris(uye.getId());
        assertThrows(OylamaException.class, () -> oylamaService.oyKullan(o.getId(), uye.getId(), kafe.getId()));
        var kayitlar = katilimService.etkinligeGoreGetir(piknik.getId());
        assertEquals(1, kayitlar.size());
        assertEquals(KatilimDurumu.KATILIYOR, kayitlar.get(0).getDurum());
        assertEquals("Çay", kayitlar.get(0).getNot());
        var okunan = (com.hadibiplan.model.StandartUye) grupService.uyeBul(grup.getId(), uye.getId());
        assertFalse(okunan.isHatirlatmaIstiyorMu());
        assertEquals("Öykü", okunan.getAdSoyad());
        assertTrue(meydanOkumaService.grupDurumunuGetir(grup.getId())[51]);
        assertEquals(100.0 / 52, meydanOkumaService.ilerlemeYuzdesi(grup.getId()), 0.0001);
        assertEquals(piknik.getId(), etkinlikService.akilliOnerilerUret(grup.getId()).get(0).getEtkinlik().getId());
    }

    /** Gerçek iş parçacığında bildirim, kapanış ve yeniden planlamayı sınar. */
    @Test
    void gercekHatirlatmaThreadiTekMesajVeYenidenPlanlama() throws Exception {
        var bas = LocalDateTime.now().plusHours(2);
        var e = etkinlikService.sablondanPlanliEtkinlikOlustur("TPL-KAFE", null,
                bas, bas.plusHours(1), 90, "Kafe", (byte) 4);
        var mesajlar = new java.util.concurrent.LinkedBlockingQueue<String>();
        var servis = new HatirlatmaService(veri, mesajlar::add);
        try {
            servis.baslat();
            servis.baslat();
            assertNotNull(mesajlar.poll(5, java.util.concurrent.TimeUnit.SECONDS));
            assertTrue(servis.calisiyorMu());
        } finally {
            servis.guvenliDurdur();
        }
        assertFalse(servis.calisiyorMu());
        assertTrue(mesajlar.isEmpty());
        veri.verileriYukle();
        assertTrue(hatirlatmaService.yaklasanlariKontrolEt(LocalDateTime.now()).isEmpty());
        var kopya = etkinlikService.duzenlemeKopyasi(e.getId());
        kopya.setZamanAraligi(bas.plusHours(1), bas.plusHours(2));
        etkinlikService.etkinlikGuncelle(kopya);
        assertEquals(1, servis.yaklasanlariKontrolEt(LocalDateTime.now()).size());
        assertTrue(servis.yaklasanlariKontrolEt(LocalDateTime.now()).isEmpty());
    }

    /** İki eşzamanlı istekten tek oyun diske ulaştığını doğrular. */
    @Test
    void eszamanliGercekOyTekKayitBirakir() throws Exception {
        var g = grupService.grupOlustur("Arkadaşlar", "", "Bora", "TestParola123".toCharArray());
        var a = planla(g.getId());
        var b = planla(g.getId());
        var o = oylamaService.oylamaOlustur(g.getId(), "Hafta sonu", LocalDateTime.now().plusDays(1),
                List.of(a.getId(), b.getId()));
        var bariyer = new java.util.concurrent.CyclicBarrier(2);
        var havuz = java.util.concurrent.Executors.newFixedThreadPool(2);
        try {
            var sonuclar = new java.util.ArrayList<java.util.concurrent.Future<Boolean>>();
            for (var aday : List.of(a, b)) {
                sonuclar.add(havuz.submit(() -> {
                    bariyer.await(5, java.util.concurrent.TimeUnit.SECONDS);
                    try {
                        oylamaService.oyKullan(o.getId(), g.getYoneticiId(), aday.getId());
                        return true;
                    } catch (OylamaException ex) {
                        return false;
                    }
                }));
            }
            assertNotEquals(sonuclar.get(0).get(6, java.util.concurrent.TimeUnit.SECONDS),
                    sonuclar.get(1).get(6, java.util.concurrent.TimeUnit.SECONDS));
        } finally {
            havuz.shutdownNow();
        }
        veri.verileriYukle();
        assertEquals(1, oylamaService.oylamaBul(o.getId()).getUyeOylari().size());
    }

    /** Okuma hatasının mevcut grubu bellekten silmediğini doğrular. */
    @Test
    void okumaHatasindaBellekKorunur() throws Exception {
        var g = grupService.grupOlustur("Dostlar", "", "Can", "TestParola123".toCharArray());
        var engel = java.nio.file.Files.createFile(tempDir.resolve("engel"));
        veri.veriDizininiAyarla(engel.toString());
        assertThrows(java.io.UncheckedIOException.class, veri::verileriYukle);
        assertSame(g, grupService.grupBul(g.getId()));
    }

    /** Geçersiz tercih sonrası rol devrinin kalıcı olduğunu sınar. */
    @Test
    void yoneticiDevriVeGecersizTercih() {
        var g = grupService.grupOlustur("Dostlar", "", "Can", "TestParola123".toCharArray());
        var u = grupService.uyeEkle(g.getId(), "Deniz", "", "", false, "TestParola123".toCharArray());
        assertThrows(IllegalArgumentException.class, () -> grupService.uyeTercihGuncelle(
                g.getId(), u.getId(), 120.0, null, null, LocalTime.NOON, LocalTime.MIN));
        assertNull(u.getMaksButce());
        assertTrue(grupService.uyeSil(g.getId(), g.getYoneticiId()));
        veri.verileriYukle();
        assertEquals(u.getId(), grupService.grupBul(g.getId()).getYoneticiId());
        assertInstanceOf(com.hadibiplan.model.GrupYoneticisi.class, grupService.uyeBul(g.getId(), u.getId()));
    }

    /** Bozuk içeriğin yedek dosyada kaldığını doğrular. */
    @Test
    void hataliSatirUzerineYazilmadanOnceYedeklenir() throws Exception {
        var dosya = tempDir.resolve(VeriYonetimi.DOSYA_GRUPLAR);
        java.nio.file.Files.writeString(dosya, "BOZUK|SATIR");
        veri.verileriYukle();
        veri.tumVerileriKaydet();
        try (var dosyalar = java.nio.file.Files.list(tempDir)) {
            var yedek = dosyalar.filter(p -> p.toString().endsWith(".bak")).findFirst().orElseThrow();
            assertEquals("BOZUK|SATIR", java.nio.file.Files.readString(yedek));
        }
    }

    /** İptal edilen adayın seçilemediğini ve katılıma kapandığını doğrular. */
    @Test
    void iptalEdilenEtkinlikSecilemezVeKatilimAlamaz() throws Exception {
        var g = grupService.grupOlustur("Gezi", "", "Ece", "TestParola123".toCharArray());
        var a = planla(g.getId());
        var b = planla(g.getId());
        var o = oylamaService.oylamaOlustur(g.getId(), "Seçim", LocalDateTime.now().plusDays(1),
                List.of(a.getId(), b.getId()));
        oylamaService.oyKullan(o.getId(), g.getYoneticiId(), a.getId());
        var taslak = etkinlikService.duzenlemeKopyasi(a.getId());
        taslak.setDurum(EtkinlikDurumu.IPTAL);
        assertEquals(EtkinlikDurumu.PLANLANDI, etkinlikService.etkinlikBul(a.getId()).getDurum());
        etkinlikService.etkinlikGuncelle(taslak);
        oylamaService.oylamayiSonuclandir(o.getId());
        veri.verileriYukle();
        assertNull(oylamaService.oylamaBul(o.getId()).getSecilenEtkinlikId());
        assertThrows(IllegalArgumentException.class, () -> katilimService.katilimKaydetVeyaGuncelle(
                a.getId(), g.getYoneticiId(), KatilimDurumu.KATILIYOR, ""));
    }

    /** Beş alanda null, boş ve aşırı uzun girdileri sınar. */
    @Test
    void besSetterBosVeSinirDisiMetinleriReddeder() {
        var grup = grupService.grupOlustur("Grup", "", "Ada", "TestParola123".toCharArray());
        var uye = grupService.uyeBul(grup.getId(), grup.getYoneticiId());
        var etkinlik = planla(grup.getId());
        var oylama = new Oylama("OY", grup.getId(), "Test", LocalDateTime.now().plusDays(1));
        List<java.util.function.Consumer<String>> alanlar = List.of(
                grup::setGrupAdi, uye::setAdSoyad, etkinlik::setAd, etkinlik::setKonum, oylama::setBaslik);
        for (var ayarla : alanlar) {
            for (String hatali : new String[]{null, " ", "a".repeat(251)}) {
                assertThrows(com.hadibiplan.exception.GecersizAlanException.class, () -> ayarla.accept(hatali));
            }
        }
    }

    /** Üye sırasını, süreyi, farklı sayı tiplerini ve geçersiz tarihi sınar. */
    @Test
    void turlerArayuzlerVeSayisalOrtalama() {
        var grup = grupService.grupOlustur("Gezi", "", "Zeynep", "TestParola123".toCharArray());
        var uye = grupService.uyeEkle(grup.getId(), "Ada", "", "", false, "TestParola123".toCharArray());
        uye.ilgiAlaniEkle(EtkinlikKategorisi.KAFE);
        uye.ilgiAlaniEkle(EnumSet.of(EtkinlikKategorisi.OYUN));
        assertEquals(2, uye.getIlgiAlanlari().size());
        var liste = grupService.grupUyeleriniGetir(grup.getId());
        java.util.Collections.sort(liste);
        assertEquals(uye, liste.get(0));
        assertNotEquals(liste.get(0).getRolAdi(), liste.get(1).getRolAdi());
        assertTrue(planla(null).ozelDetayOzeti().contains("120 dk"));
        assertEquals(2.5, com.hadibiplan.util.KoleksiyonAraclari.ortalama(List.of(2, 3)));
        assertEquals(2.5, com.hadibiplan.util.KoleksiyonAraclari.ortalama(List.of(2.0, 3.0)));
        assertThrows(DateTimeParseException.class, () -> TarihIslemleri.tarihCoz("31.02.2027"));
    }

    /** Uygulamayı ayrı bir JVM ve yalnızca teste ait veri diziniyle çalıştırır. */
    private String konsol(String girdi) throws Exception {
        return konsol(girdi, "Tüm kayıtlar güvenle saklandı");
    }

    /** Normal çıkış komutunu ve girdi akışının kapanmasını ayrı ayrı doğrular. */
    private String konsol(String girdi, String beklenenKapanis) throws Exception {
        var siniflar = Path.of(com.hadibiplan.app.Main.class.getProtectionDomain().getCodeSource().getLocation().toURI());
        var javaYolu = Path.of(System.getProperty("java.home"), "bin",
                System.getProperty("os.name").startsWith("Windows") ? "java.exe" : "java");
        var cikti = tempDir.resolve("konsol.txt");
        var utf8 = java.nio.charset.StandardCharsets.UTF_8;
        // JDK 17 ve daha yeni sürümlerde iki akış da aynı dosyaya yönlendiriliyor.
        var islem = new ProcessBuilder(javaYolu.toString(), "-Dfile.encoding=UTF-8",
                "-Dsun.stdout.encoding=UTF-8", "-Dsun.stderr.encoding=UTF-8",
                "-Dstdout.encoding=UTF-8", "-Dstderr.encoding=UTF-8", "-cp",
                siniflar.toString(), "com.hadibiplan.app.Main").directory(tempDir.toFile())
                .redirectErrorStream(true).redirectOutput(cikti.toFile()).start();
        try {
            try (var giris = islem.getOutputStream()) {
                giris.write(girdi.getBytes(utf8));
            }
            assertTrue(islem.waitFor(30, java.util.concurrent.TimeUnit.SECONDS));
            var metin = java.nio.file.Files.readString(cikti, utf8);
            assertEquals(0, islem.exitValue(), metin);
            assertFalse(metin.contains("[HATA]"), metin);
            assertTrue(metin.contains(beklenenKapanis), metin);
            return metin;
        } finally {
            if (islem.isAlive()) islem.destroyForcibly();
        }
    }

    /** Boş veri dizininde 12 ana seçeneği çalıştırır ve ikinci açılışta dosyaları karşılaştırır. */
    @Test
    void onIkiMenuVeIkinciAcilis() throws Exception {
        var dizin = tempDir.resolve("data");
        assertFalse(java.nio.file.Files.exists(dizin));
        String girdi;
        try (var kaynak = getClass().getResourceAsStream("/konsol-senaryosu.txt")) {
            assertNotNull(kaynak);
            girdi = new String(kaynak.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
        }
        var ilk = konsol(girdi.replace("2035", String.valueOf(LocalDateTime.now().getYear() + 2)));
        for (String beklenen : List.of("Geçersiz sayı", "0 ile 13", "Geçersiz tarih/saat", "Grup güncellendi",
                "Üye bilgileri güncellendi", "Yaz piknigi", "Süre: 240 dk", "KİŞİSELLEŞTİRİLMİŞ",
                "Oylama ilk etkinlik başlamadan önce bitmelidir.",
                "daha önce oy kullanmıştır", "Kazanan etkinlik seçildi: ETK-002", "Hafta 52",
                "toplam oy sayısı: 1 (beklenen: 1)", "Etkinlik silindi", "Üye gruptan silindi", "Grup silindi")) {
            assertTrue(ilk.contains(beklenen), beklenen);
        }
        var sayilar = java.util.Map.of("groups.txt", 1, "members.txt", 2, "events.txt", 6,
                "votes.txt", 1, "attendance.txt", 1, "challenge_progress.txt", 1);
        var once = new java.util.HashMap<Path, String>();
        for (var entry : sayilar.entrySet()) {
            var yol = dizin.resolve(entry.getKey());
            assertEquals(entry.getValue().intValue(), java.nio.file.Files.readAllLines(yol).size());
            once.put(yol, java.nio.file.Files.readString(yol));
        }
        var satir = once.get(dizin.resolve("members.txt")).lines()
                .filter(s -> s.startsWith("STANDART|UYE-002|")).findFirst().orElseThrow();
        assertEquals("false", satir.split("[|]", -1)[15]);
        String ikinci = konsol("11\nGRP-001\n1\n7\n2\n8\nETK-002\n2\n0\n");
        assertTrue(ikinci.contains("1 / 52") && ikinci.contains("ETK-002: 1 oy") && ikinci.contains("Geliyorum"));
        for (var entry : once.entrySet()) assertEquals(entry.getValue(), java.nio.file.Files.readString(entry.getKey()));
    }

    /** Paket, alan, soyut metot ve arayüz alt sınırlarını derlenmiş sınıflardan doğrular. */
    @Test
    void yapiVeKapsullemeKurallari() throws Exception {
        var kok = Path.of(com.hadibiplan.app.Main.class.getProtectionDomain().getCodeSource().getLocation().toURI());
        var paketler = new java.util.HashSet<String>();
        int varlik = 0, arayuz = 0, soyut = 0, sinif = 0;
        try (var yollar = java.nio.file.Files.walk(kok.resolve("com/hadibiplan"))) {
            for (var yol : yollar.filter(p -> p.toString().endsWith(".class")).toList()) {
                var ad = kok.relativize(yol).toString().replace(java.io.File.separatorChar, '.');
                var tur = Class.forName(ad.substring(0, ad.length() - 6));
                for (var alan : tur.getDeclaredFields()) {
                    if (alan.isSynthetic() || alan.isEnumConstant()) continue;
                    int m = alan.getModifiers();
                    assertTrue(java.lang.reflect.Modifier.isPrivate(m) ||
                            (java.lang.reflect.Modifier.isStatic(m) && java.lang.reflect.Modifier.isFinal(m)), alan.toString());
                }
                if (tur.getEnclosingClass() != null) continue;
                paketler.add(tur.getPackageName());
                sinif++;
                if (tur.isInterface()) {
                    arayuz++;
                    assertTrue(tur.getDeclaredMethods().length >= 3, ad);
                } else if (!tur.isEnum() && tur.getPackageName().endsWith(".model")) {
                    varlik++;
                    assertTrue(Arrays.stream(tur.getDeclaredFields())
                            .filter(a -> !java.lang.reflect.Modifier.isStatic(a.getModifiers())).count() >= 4, ad);
                    assertNotNull(tur.getDeclaredMethod("toString"));
                    if (java.lang.reflect.Modifier.isAbstract(tur.getModifiers())) {
                        soyut++;
                        long sayi = Arrays.stream(tur.getDeclaredMethods())
                                .filter(m -> java.lang.reflect.Modifier.isAbstract(m.getModifiers())).count();
                        assertTrue(sayi >= 2 && tur.getDeclaredMethods().length - sayi >= 2);
                    }
                }
            }
        }
        assertTrue(sinif >= 12 && paketler.size() >= 4 && varlik >= 6 && soyut >= 2 && arayuz >= 2);
    }

    /** İki okuyucu da boş dosyada durmalı ve satır sonu olmayan son kaydı bir kez okumalıdır. */
    @Test
    void dosyaSonuVeBosSatirlar() throws Exception {
        String ad = "satirlar.txt";
        String dizin = tempDir.toString();
        var dosya = java.nio.file.Files.createFile(tempDir.resolve(ad));
        assertTrue(DosyaIslemleri.scannerIleOku(dizin, ad).isEmpty());
        assertTrue(DosyaIslemleri.bufferedReaderIleOku(dizin, ad).isEmpty());
        java.nio.file.Files.writeString(dosya, "\n  # açıklama\r\n  1|Ada Kaya|| \r\n \n2|İpek|42|");
        var beklenen = List.of("1|Ada Kaya||", "2|İpek|42|");
        assertEquals(beklenen, DosyaIslemleri.scannerIleOku(dizin, ad));
        assertEquals(beklenen, DosyaIslemleri.bufferedReaderIleOku(dizin, ad));
    }

    /** Akış başta veya grup oluşturma sırasında biterse yarım kayıt oluşmamalıdır. */
    @Test
    void konsolGirdisiBitinceGuvenliKapanir() throws Exception {
        for (String girdi : List.of("", "abc\n", "1\n2\nYarım grup\n")) {
            var metin = konsol(girdi, "Giriş akışı kapandı.");
            assertFalse(metin.contains("NoSuchElementException"));
            assertEquals(0L, java.nio.file.Files.size(tempDir.resolve("data/groups.txt")));
        }
    }

    /** İki üye ekleme yolunun ve mevcut üye değişikliklerinin aynı izinle korunduğunu sınar. */
    @Test
    void uyeYonetimIzniKapaliykenKayitDegismez() throws Exception {
        var g = grupService.grupOlustur("Gezi", "", "Ece", "TestParola123".toCharArray());
        var uye = grupService.uyeEkle(g.getId(), "Ada", "", "", false, "TestParola123".toCharArray());
        var yonetici = (com.hadibiplan.model.GrupYoneticisi) grupService.uyeBul(g.getId(), g.getYoneticiId());
        yonetici.setUyeYonetimYetkisi(false);
        veri.uyeleriKaydet();
        var dosya = tempDir.resolve(VeriYonetimi.DOSYA_UYELER);
        String once = java.nio.file.Files.readString(dosya);
        assertThrows(SecurityException.class, () -> grupService.uyeEkle(g.getId(), "Can", false));
        assertThrows(SecurityException.class, () -> grupService.uyeEkle(g.getId(), "Can", "", "", true));
        assertThrows(SecurityException.class, () -> grupService.uyeSil(g.getId(), uye.getId()));
        assertThrows(SecurityException.class, () -> grupService.uyeBilgiGuncelle(g.getId(), uye.getId(), "Deniz", "", ""));
        assertEquals(2, g.getUyeler().size());
        assertEquals("Ada", uye.getAdSoyad());
        assertEquals(once, java.nio.file.Files.readString(dosya));
        assertNotNull(planla(g.getId()));
        yonetici.setUyeYonetimYetkisi(true);
        assertNotNull(grupService.uyeEkle(g.getId(), "Can", false));
    }

    /** Yeniden açılışta doğrudan ekleme ve şablondan planlama izninin korunduğunu sınar. */
    @Test
    void etkinlikIzniKapaliykenIkiYolDaEngellenir() throws Exception {
        var g = grupService.grupOlustur("Gezi", "", "Ece", "TestParola123".toCharArray());
        var yonetici = (com.hadibiplan.model.GrupYoneticisi) grupService.uyeBul(g.getId(), g.getYoneticiId());
        yonetici.setEtkinlikOlusturmaYetkisi(false);
        veri.uyeleriKaydet();
        veri.verileriYukle();
        var bas = LocalDateTime.now().plusDays(2);
        giris(g.getYoneticiId());
        var aday = new PiknikEtkinligi("ETK-001", "Piknik", bas, bas.plusHours(2), 50, "Park",
                (byte) 10, EtkinlikDurumu.PLANLANDI, false, g.getId(), "");
        var dosya = tempDir.resolve(VeriYonetimi.DOSYA_ETKINLIKLER);
        String once = java.nio.file.Files.readString(dosya);
        assertThrows(SecurityException.class, () -> etkinlikService.etkinlikEkle(aday));
        assertThrows(SecurityException.class, () -> planla(g.getId()));
        assertNull(etkinlikService.etkinlikBul(aday.getId()));
        assertEquals(once, java.nio.file.Files.readString(dosya));
        assertNotNull(grupService.uyeEkle(g.getId(), "Can", false));
        assertThrows(SecurityException.class, () -> planla(null));
    }

    /** Pasif, eksik veya standart üye rolündeki sorumluya yönetici izni verilmez. */
    @Test
    void gecersizYoneticiIkiIslemiDeEngeller() {
        var g = grupService.grupOlustur("Gezi", "", "Ece", "TestParola123".toCharArray());
        var uye = grupService.uyeEkle(g.getId(), "Ada", "", "", false, "TestParola123".toCharArray());
        grupService.uyeBul(g.getId(), g.getYoneticiId()).setAktif(false);
        for (String id : new String[]{g.getYoneticiId(), uye.getId(), "UYE-999", null}) {
            g.setYoneticiId(id);
            assertThrows(SecurityException.class, () -> grupService.uyeEkle(g.getId(), "Can", false));
            assertThrows(SecurityException.class, () -> planla(g.getId()));
        }
    }

    /** En düşük bütçeyi aşan ortak planın kimlikle de oylamaya alınamadığını doğrular. */
    @Test
    void butceDisiAdayOylamayaGiremez() throws OylamaException {
        var g = grupService.grupOlustur("Gezi", "", "Ece", "TestParola123".toCharArray());
        var uye = grupService.uyeEkle(g.getId(), "Ada", "", "", false, "TestParola123".toCharArray());
        var bas = LocalDateTime.now().plusDays(3);
        var ucuz = planla(g.getId());
        var sinir = etkinlikService.sablondanPlanliEtkinlikOlustur("TPL-KAFE", g.getId(),
                bas, bas.plusHours(2), 100, "Park", (byte) 5);
        var pahali = etkinlikService.sablondanPlanliEtkinlikOlustur("TPL-KAFE", null,
                bas, bas.plusHours(2), 500, "Park", (byte) 5);
        assertTrue(oylamaService.uygunAdaylar(g.getId()).contains(pahali));
        grupService.uyeBul(g.getId(), g.getYoneticiId()).setMaksButce(600.0);
        uye.setMaksButce(100.0);
        var adaylar = oylamaService.uygunAdaylar(g.getId());
        assertTrue(adaylar.containsAll(List.of(ucuz, sinir)));
        assertFalse(adaylar.contains(pahali));
        assertThrows(OylamaException.class, () -> oylamaService.oylamaOlustur(g.getId(),
                "Gezi", bas.minusDays(1), List.of(ucuz.getId(), sinir.getId(), pahali.getId())));
        oylamaService.oylamaOlustur(g.getId(), "Gezi", bas.minusDays(1), List.of(ucuz.getId(), sinir.getId()));
    }

    /** Bütçe sıfıra düştüğünde eski oyların ücretli planı kazandırmasını önler. */
    @Test
    void oylamaSirasindaButceDuserseOyVeSecimEngellenir() throws OylamaException {
        var g = grupService.grupOlustur("Park", "", "Ece", "TestParola123".toCharArray());
        var uye = grupService.uyeEkle(g.getId(), "Ada", "", "", false, "TestParola123".toCharArray());
        var a = planla(g.getId());
        var bas = LocalDateTime.now().plusDays(3);
        var b = etkinlikService.sablondanPlanliEtkinlikOlustur("TPL-PIKNIK", g.getId(),
                bas, bas.plusHours(2), 0, "Park", (byte) 5);
        var o = oylamaService.oylamaOlustur(g.getId(), "Park", bas.minusDays(1), List.of(a.getId(), b.getId()));
        oylamaService.oyKullan(o.getId(), g.getYoneticiId(), a.getId());
        uye.setMaksButce(0.0);
        assertEquals(List.of(b), oylamaService.uygunAdaylar(g.getId()));
        assertThrows(OylamaException.class, () -> oylamaService.oyKullan(o.getId(), uye.getId(), a.getId()));
        oylamaService.oylamayiSonuclandir(o.getId());
        assertNull(o.getSecilenEtkinlikId());
    }

    /** Geçersiz seçimlerden sonra düzeltmeyi ve boş girişle korumayı sınar. */
    @Test
    void tercihListeleriEksiksizOkunur() throws Exception {
        String cikti = konsol("1\n2\nGezi\nTest\nAda\nTestParola123\n"
                + "3\nH\nE\n2,999\n1\nE\nPazar,Cumabc\nCuma\nH\n\n"
                + "3\nH\nE\n\nE\n\nH\n\n0\n");
        assertTrue(cikti.contains("geçerli kategori") && cikti.contains("Geçersiz gün"));
        String kayit = java.nio.file.Files.readString(tempDir.resolve("data/members.txt"));
        assertTrue(kayit.contains("|KAFE|") && kayit.contains("|FRIDAY|"));
    }
}
