package com.hadibiplan.app.menu;

import com.hadibiplan.model.GrupUyesi;
import com.hadibiplan.service.GrupService;
import com.hadibiplan.util.GirdiYardimcisi;

import java.io.EOFException;

/** Giriş, hesap değişikliği ve oturum denetimini yönetir. */
public final class GirisMenu {
    private final GrupService grupService;
    private final GirdiYardimcisi girdi;

    /** Menünün kullanacağı bileşenleri alır. */
    public GirisMenu(GrupService grupService, GirdiYardimcisi girdi) {
        this.grupService = grupService;
        this.girdi = girdi;
    }

    /** Boş kimlikle oturumu kapatır, hatalı parolada yeniden dener. */
    public void hesapDegistir() throws EOFException {
        String hesap = girdi.metinOku("Üye ID (boş giriş oturumu kapatır): ");
        grupService.cikisYap();
        while (!hesap.isBlank()) {
            char[] parola = parolaOku("Parola (boş giriş iptal): ");
            try {
                if (parola.length == 0) break;
                grupService.girisYap(hesap, parola);
                System.out.println("[OK] Giriş başarılı.");
                break;
            } catch (SecurityException ex) {
                System.out.println("[GİRİŞ HATASI] Üye kimliği veya parola hatalı. "
                        + "Parolayı tekrar girin ya da menüye dönmek için Enter'a basın.");
            } finally {
                java.util.Arrays.fill(parola, '\0');
            }
        }
    }

    /** Parolayı Scanner üzerinden okur ve girişin görünür olduğunu belirtir. */
    char[] parolaOku(String istem) throws EOFException {
        return girdi.metinOku(istem + "(girdi görünür) ").toCharArray();
    }

    /** Açık oturumu kontrol edip üyeyi döndürür. */
    GrupUyesi oturumGerekli() {
        var uye = grupService.oturumSahibi();
        if (uye == null) throw new SecurityException("Önce 13. menüden giriş yapın.");
        return uye;
    }
}
