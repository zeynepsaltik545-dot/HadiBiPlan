package com.hadibiplan.app.menu;

import com.hadibiplan.model.ArkadasGrubu;
import com.hadibiplan.model.GrupUyesi;
import com.hadibiplan.model.Kullanici;
import com.hadibiplan.service.GrupService;
import com.hadibiplan.util.GirdiYardimcisi;
import com.hadibiplan.util.TarihIslemleri;

import java.io.EOFException;
import java.util.List;

/** Üye listesi ve üye kayıt işlemlerini yönetir. */
public final class UyeMenu {
    private final GrupService grupService;
    private final GirdiYardimcisi girdi;
    private final GirisMenu girisMenu;
    private final GrupMenu grupMenu;

    /** Menünün kullanacağı bileşenleri alır. */
    public UyeMenu(GrupService grupService, GirdiYardimcisi girdi, GirisMenu girisMenu,
            GrupMenu grupMenu) {
        this.grupService = grupService;
        this.girdi = girdi;
        this.girisMenu = girisMenu;
        this.grupMenu = grupMenu;
    }

    /** Seçilen grupta üye işlemlerini yürütür. */
    public void uyeleriYonet() throws EOFException {
        System.out.println("=== GRUP ÜYELERİNİ YÖNET ===");
        if (!grupMenu.gruplariListele()) {
            System.out.println("[!] Önce 1. menüden bir arkadaş grubu oluşturun.");
            return;
        }
        String grupId = girdi.zorunluMetinOku("İşlem yapılacak grup ID: ");
        ArkadasGrubu grup = grupService.grupBul(grupId);
        if (grup == null) {
            System.out.println("[!] Grup bulunamadı.");
            return;
        }
        System.out.println("  1. Üyeleri Listele");
        System.out.println("  2. Üye Ekle");
        System.out.println("  3. Üye Bilgilerini Güncelle");
        System.out.println("  4. Üye Sil");
        System.out.println("  0. Geri");
        int secim = girdi.tamSayiOku("Seçim: ", 0, 4);
        switch (secim) {
            case 1:
                uyeleriListele(grup.getGrupId());
                break;
            case 2:
                try {
                    grupService.uyeEklemeIzniDogrula(grup.getGrupId());
                    String ad = girdi.zorunluMetinOku("Üye ad soyad: ");
                    String eposta = iletisimOku("E-posta (opsiyonel): ", Kullanici::epostaDogrula);
                    String tel = iletisimOku("Telefon (opsiyonel): ", Kullanici::telefonDogrula);
                    boolean yonetici = girdi.evetHayirOku("Yönetici yetkisi verilsin mi?");
                    char[] parola = girisMenu.parolaOku("Yeni üyenin parolası (en az 10 karakter): ");
                    GrupUyesi yeni;
                    try {
                        yeni = grupService.uyeEkle(grup.getGrupId(), ad, eposta, tel, yonetici, parola);
                    } finally {
                        java.util.Arrays.fill(parola, '\0');
                    }
                    System.out.println("[OK] Üye eklendi: " + yeni.temelBilgiGetir());
                } catch (IllegalArgumentException e) {
                    System.out.println("[HATA] " + e.getMessage());
                }
                break;
            case 3:
                if (uyeleriListele(grup.getGrupId())) {
                    String guncelId = girdi.zorunluMetinOku("Güncellenecek üye ID: ");
                    String yeniAd = girdi.metinOku("Yeni ad soyad (boş=değişmez): ");
                    String yeniEposta = iletisimOku("Yeni e-posta (boş=değişmez): ", Kullanici::epostaDogrula);
                    String yeniTel = iletisimOku("Yeni telefon (boş=değişmez): ", Kullanici::telefonDogrula);
                    try {
                        boolean ok = grupService.uyeBilgiGuncelle(grup.getGrupId(), guncelId,
                                yeniAd, yeniEposta, yeniTel);
                        System.out.println(ok ? "[OK] Üye bilgileri güncellendi." : "[!] Üye bulunamadı.");
                    } catch (IllegalArgumentException e) {
                        System.out.println("[HATA] " + e.getMessage());
                    }
                }
                break;
            case 4:
                if (uyeleriListele(grup.getGrupId())) {
                    String uyeId = girdi.zorunluMetinOku("Silinecek üye ID: ");
                    boolean ok = grupService.uyeSil(grup.getGrupId(), uyeId);
                    System.out.println(ok ? "[OK] Üye gruptan silindi." : "[!] Üye bulunamadı.");
                }
                break;
            default:
                break;
        }
    }

    /** Üyeleri ad sırasıyla rol ve tercih bilgileriyle gösterir. */
    private boolean uyeleriListele(String grupId) {
        List<GrupUyesi> uyeler = grupService.grupUyeleriniGetir(grupId);
        if (uyeler.isEmpty()) {
            System.out.println("  (Bu grupta henüz üye bulunmuyor.)");
            return false;
        }
        java.util.Collections.sort(uyeler);
        for (GrupUyesi u : uyeler) {
            String butce = (u.getMaksButce() == null) ? "Belirtilmedi" : String.format("%.2f TL", u.getMaksButce());
            System.out.printf("  - %-8s | %-18s | %-15s | Bütçe: %-12s | %s%n",
                    u.getId(), u.getAdSoyad(), u.getRolAdi(), butce, grupService.uyeDetayliRolMetni(u));
            System.out.printf("             İlgi: %s | Müsait Gün: %s | Saat: %s-%s%n",
                    u.getIlgiAlanlari().isEmpty() ? "Girilmedi" : u.getIlgiAlanlari(),
                    u.getMusaitGunler().isEmpty() ? "Girilmedi" : u.getMusaitGunler().stream().sorted()
                            .map(TarihIslemleri::gunTurkceAdi).toList(),
                    TarihIslemleri.saatFormatla(u.getMusaitBaslangic()),
                    TarihIslemleri.saatFormatla(u.getMusaitBitis()));
        }
        return true;
    }

    /** Geçersiz girişte yalnızca ilgili iletişim alanını tekrar sorar. */
    private String iletisimOku(String istem, java.util.function.UnaryOperator<String> dogrula) throws EOFException {
        while (true) {
            String deger = girdi.metinOku(istem);
            if (deger.isBlank()) return "";
            try {
                return dogrula.apply(deger);
            } catch (IllegalArgumentException ex) {
                System.out.println("[GİRİŞ HATASI] " + ex.getMessage());
            }
        }
    }
}
