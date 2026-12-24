package com.hadibiplan.app.menu;

import com.hadibiplan.model.ArkadasGrubu;
import com.hadibiplan.service.GrupService;
import com.hadibiplan.service.MeydanOkumaService;
import com.hadibiplan.util.GirdiYardimcisi;
import com.hadibiplan.util.TarihIslemleri;

import java.io.EOFException;
import java.util.List;

/** Grup işlemlerini ve haftalık grup ilerlemesini yönetir. */
public final class GrupMenu {
    private final GrupService grupService;
    private final MeydanOkumaService meydanOkumaService;
    private final GirdiYardimcisi girdi;
    private final GirisMenu girisMenu;

    /** Menünün kullanacağı bileşenleri alır. */
    public GrupMenu(GrupService grupService, MeydanOkumaService meydanOkumaService,
            GirdiYardimcisi girdi, GirisMenu girisMenu) {
        this.grupService = grupService;
        this.meydanOkumaService = meydanOkumaService;
        this.girdi = girdi;
        this.girisMenu = girisMenu;
    }

    /** Grup oluşturma, değiştirme ve silme komutlarını yönlendirir. */
    public void gruplariYonet() throws EOFException {
        System.out.println("=== ARKADAŞ GRUPLARINI YÖNET ===");
        System.out.println("  1. Grupları Listele");
        System.out.println("  2. Yeni Grup Oluştur");
        System.out.println("  3. Grup Düzenle");
        System.out.println("  4. Grup Sil");
        System.out.println("  0. Geri");
        int secim = girdi.tamSayiOku("Seçim: ", 0, 4);
        switch (secim) {
            case 1:
                gruplariListele();
                break;
            case 2:
                String ad = girdi.zorunluMetinOku("Grup adı: ");
                String aciklama = girdi.metinOku("Grup açıklaması: ");
                String yoneticiAd = girdi.zorunluMetinOku("Grup yöneticisi ad soyad: ");
                char[] parola = girisMenu.parolaOku("Kurucu parolası (en az 10 karakter): ");
                ArkadasGrubu yeni;
                try {
                    yeni = grupService.grupOlustur(ad, aciklama, yoneticiAd, parola);
                } finally {
                    java.util.Arrays.fill(parola, '\0');
                }
                System.out.println("[OK] Grup oluşturuldu: " + yeni);
                break;
            case 3:
                if (gruplariListele()) {
                    String gId = girdi.zorunluMetinOku("Düzenlenecek grup ID: ");
                    String yeniAd = girdi.metinOku("Yeni ad (boş bırakılırsa değişmez): ");
                    String yeniAcik = girdi.metinOku("Yeni açıklama (boş bırakılırsa değişmez): ");
                    boolean ok = grupService.grupGuncelle(gId, yeniAd, yeniAcik.isEmpty() ? null : yeniAcik);
                    System.out.println(ok ? "[OK] Grup güncellendi." : "[!] Grup bulunamadı.");
                }
                break;
            case 4:
                if (gruplariListele()) {
                    String gId = girdi.zorunluMetinOku("Silinecek grup ID: ");
                    boolean ok = grupService.grupSil(gId);
                    System.out.println(ok ? "[OK] Grup silindi." : "[!] Grup bulunamadı.");
                }
                break;
            default:
                break;
        }
    }

    /** Grupları listeler ve seçim yapılabilecek kayıt olup olmadığını bildirir. */
    boolean gruplariListele() {
        List<ArkadasGrubu> gruplar = grupService.tumGruplariGetir();
        if (gruplar.isEmpty()) {
            System.out.println("  (Henüz kayıtlı arkadaş grubu bulunmuyor.)");
            return false;
        }
        System.out.printf("  %-9s | %-22s | %-10s | %-12s | %s%n",
                "GRUP ID", "GRUP ADI", "ÜYE SAYISI", "OLUŞTURMA", "AÇIKLAMA");
        System.out.println("  -----------------------------------------------------------------------");
        for (ArkadasGrubu g : gruplar) {
            System.out.printf("  %-9s | %-22s | %-10d | %-12s | %s%n",
                    g.getGrupId(), g.getGrupAdi(), g.getUyeler().size(),
                    TarihIslemleri.tarihFormatla(g.getOlusturmaTarihi()), g.getAciklama());
        }
        return true;
    }

    /** Hafta işaretleme ve grup ilerlemesi ekranını yönetir. */
    public void meydanOkumaEkrani() throws EOFException {
        System.out.println("=== 52 HAFTALIK ETKİNLİK VE MEYDAN OKUMA TAKİBİ ===");
        if (!gruplariListele()) {
            System.out.println("[!] Önce bir arkadaş grubu oluşturunuz.");
            return;
        }
        String grupId = girdi.zorunluMetinOku("Grup ID: ");
        if (grupService.grupBul(grupId) == null) {
            System.out.println("[!] Grup bulunamadı.");
            return;
        }
        System.out.println("  1. 52 Haftalık Durumu ve İlerlemeyi Gör");
        System.out.println("  2. Bir Haftayı Tamamlandı / Tamamlanmadı İşaretle");
        System.out.println("  3. Tüm Grupların 2B İlerleme Matrisini Gör");
        int secim = girdi.tamSayiOku("Seçim (1-3): ", 1, 3);
        if (secim == 1) {
            boolean[] durum = meydanOkumaService.grupDurumunuGetir(grupId);
            var haftalar = meydanOkumaService.getHaftalar();
            for (int i = 0; i < haftalar.length; i++) {
                char isaret = durum[i] ? 'X' : ' ';
                System.out.printf("  [%c] %s%n", isaret, haftalar[i]);
            }
            System.out.printf("%n  Tamamlanan: %d / 52 (%%%.1f)%n",
                    meydanOkumaService.tamamlananSayisi(grupId),
                    meydanOkumaService.ilerlemeYuzdesi(grupId));
        } else if (secim == 2) {
            int hafta = girdi.tamSayiOku("Hafta numarası (1-52): ", 1, 52);
            boolean tamam = girdi.evetHayirOku("Bu hafta tamamlandı olarak işaretlensin mi?");
            meydanOkumaService.haftaDurumuGuncelle(grupId, hafta, tamam);
            System.out.printf("[OK] Hafta %d güncellendi. Güncel ilerleme: %%%.1f%n",
                    hafta, meydanOkumaService.ilerlemeYuzdesi(grupId));
        } else {
            List<ArkadasGrubu> gruplar = grupService.tumGruplariGetir();
            boolean[][] matris = meydanOkumaService.tumGruplarMatrisiOlustur(gruplar);
            for (int g = 0; g < gruplar.size(); g++) {
                StringBuilder satir = new StringBuilder();
                for (int h = 0; h < 52; h++) {
                    satir.append(matris[g][h] ? '■' : '·');
                    if ((h + 1) % 13 == 0 && h < 51) {
                        satir.append(' ');
                    }
                }
                System.out.printf("  %-9s : %s (%%%.1f)%n",
                        gruplar.get(g).getGrupId(), satir,
                        meydanOkumaService.ilerlemeYuzdesi(gruplar.get(g).getGrupId()));
            }
        }
    }
}
