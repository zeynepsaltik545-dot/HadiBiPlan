package com.hadibiplan.repository;

import com.hadibiplan.model.ArkadasGrubu;
import com.hadibiplan.model.EtkinlikKategorisi;
import com.hadibiplan.model.GrupUyesi;
import com.hadibiplan.model.GrupYoneticisi;
import com.hadibiplan.model.Kullanici;
import com.hadibiplan.model.StandartUye;
import com.hadibiplan.util.DosyaIslemleri;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Üyeleri ait oldukları grupta tutar, ikinci bir üyelik listesi oluşturmaz. */
final class UyeDeposu {
    private final GrupDeposu grupDeposu;

    /** Üye kayıtlarının bağlı olduğu depoyu hazırlar. */
    UyeDeposu(GrupDeposu grupDeposu) {
        this.grupDeposu = grupDeposu;
    }

    /** Üye kayıtlarını satır bazında doğrular ve belleğe alır. */
    void uyeleriYukle(List<String> satirlar, List<String> yuklemeUyarilari) {
        for (int i = 0; i < satirlar.size(); i++) {
            String satir = satirlar.get(i);
            try {
                String[] p = satir.split(DosyaIslemleri.AYIRAC_REGEX, -1);
                if (p.length < 11) {
                    throw new IllegalArgumentException("Eksik sütun");
                }
                String tip = p[0];
                String id = p[1];
                String adSoyad = p[2];
                String eposta = null;
                String telefon = null;
                try {
                    eposta = Kullanici.epostaDogrula(p[3]);
                } catch (IllegalArgumentException ex) {
                    yuklemeUyarilari.add(VeriYonetimi.DOSYA_UYELER + " satır " + (i + 1) + " geçersiz e-posta boş bırakıldı.");
                }
                if (!p[4].isBlank() && !p[4].equals("-")) {
                    try {
                        telefon = Kullanici.telefonDogrula(p[4]);
                    } catch (IllegalArgumentException ex) {
                        yuklemeUyarilari.add(VeriYonetimi.DOSYA_UYELER + " satır " + (i + 1) + " geçersiz telefon boş bırakıldı.");
                    }
                }
                String grupId = p[5].isEmpty() ? null : p[5];
                Double maksButce = p[6].isEmpty() ? null : Double.parseDouble(p[6]);

                Set<EtkinlikKategorisi> ilgiler = new HashSet<>();
                if (!p[7].isEmpty()) {
                    for (String k : p[7].split(",")) {
                        EtkinlikKategorisi kat = EtkinlikKategorisi.metindenBul(k);
                        if (kat != null) {
                            ilgiler.add(kat);
                        }
                    }
                }

                Set<DayOfWeek> gunler = new HashSet<>();
                if (!p[8].isEmpty()) {
                    for (String g : p[8].split(",")) {
                        if (!g.trim().isEmpty()) {
                            gunler.add(DayOfWeek.valueOf(g.trim()));
                        }
                    }
                }

                LocalTime bas = p[9].isEmpty() ? null : LocalTime.parse(p[9]);
                LocalTime bit = p[10].isEmpty() ? null : LocalTime.parse(p[10]);

                GrupUyesi uye;
                if ("YONETICI".equalsIgnoreCase(tip)) {
                    LocalDate atama = (p.length > 11 && !p[11].isEmpty()) ? LocalDate.parse(p[11]) : LocalDate.now();
                    String not = (p.length > 12) ? p[12] : "Grup yöneticisi";
                    uye = new GrupYoneticisi(id, adSoyad, eposta, telefon, grupId, maksButce, ilgiler, gunler, bas, bit, atama, not);
                } else {
                    LocalDate katilim = (p.length > 11 && !p[11].isEmpty()) ? LocalDate.parse(p[11]) : LocalDate.now();
                    String not = (p.length > 12) ? p[12] : "";
                    char tercih = (p.length > 13 && !p[13].isEmpty()) ? p[13].charAt(0) : 'K';
                    uye = new StandartUye(id, adSoyad, eposta, telefon, grupId, maksButce, ilgiler, gunler, bas, bit, katilim, true, not, tercih);
                }

                if (p.length > 19) uye.ilkParolaKaydiniAta(p[19]);
                if (p.length > 18) uye.setKonumTercihi(p[18]);
                if (p.length > 14) uye.setAktif(Boolean.parseBoolean(p[14]));
                if (uye instanceof StandartUye s && p.length > 15) s.setHatirlatmaIstiyorMu(Boolean.parseBoolean(p[15]));
                if (uye instanceof GrupYoneticisi y && p.length > 17) {
                    y.setUyeYonetimYetkisi(Boolean.parseBoolean(p[16]));
                    y.setEtkinlikOlusturmaYetkisi(Boolean.parseBoolean(p[17]));
                }
                ArkadasGrubu grup = grupId == null ? null : grupDeposu.bul(grupId);
                if (grup == null || !grup.uyeEkle(uye)) {
                    throw new IllegalArgumentException("Grup bulunamadı veya üye zaten kayıtlı.");
                }
            } catch (RuntimeException e) {
                yuklemeUyarilari.add(VeriYonetimi.DOSYA_UYELER + " satır " + (i + 1) + " atlandı: " + e.getMessage());
            }
        }
    }

    /** Üye kayıtlarını göreli veri dizinine UTF-8 olarak yazar. */
    void uyeleriKaydet(String veriDizini) {
        List<String> satirlar = new ArrayList<>();
        for (Map.Entry<String, List<GrupUyesi>> entry : grupDeposu.getGrupUyeleriMap().entrySet()) {
            for (GrupUyesi u : entry.getValue()) {
                String tip = (u instanceof GrupYoneticisi) ? "YONETICI" : "STANDART";
                String butceStr = (u.getMaksButce() == null) ? "" : String.valueOf(u.getMaksButce());

                List<String> ilgiList = new ArrayList<>();
                for (EtkinlikKategorisi kat : u.getIlgiAlanlari()) {
                    ilgiList.add(kat.name());
                }
                List<String> gunList = new ArrayList<>();
                for (DayOfWeek gun : u.getMusaitGunler()) {
                    gunList.add(gun.name());
                }

                ilgiList.sort(String::compareTo);
                gunList.sort(String::compareTo);
                String ekTarih = "";
                String ekNot = "";
                String ekChar = "";
                if (u instanceof GrupYoneticisi) {
                    GrupYoneticisi y = (GrupYoneticisi) u;
                    ekTarih = y.getYoneticiAtamaTarihi().toString();
                    ekNot = y.getYoneticiNotu();
                } else if (u instanceof StandartUye) {
                    StandartUye s = (StandartUye) u;
                    ekTarih = s.getKatilimTarihi().toString();
                    ekNot = s.getKisaNot();
                    ekChar = String.valueOf(s.getBildirimTercihi());
                }

                satirlar.add(String.join(DosyaIslemleri.AYIRAC,
                        tip,
                        DosyaIslemleri.temizle(u.getId()),
                        DosyaIslemleri.temizle(u.getAdSoyad()),
                        DosyaIslemleri.temizle(u.getEposta()),
                        DosyaIslemleri.temizle(u.getTelefon()),
                        DosyaIslemleri.temizle(u.getGrupId() == null ? "" : u.getGrupId()),
                        butceStr,
                        String.join(",", ilgiList),
                        String.join(",", gunList),
                        u.getMusaitBaslangic() == null ? "" : u.getMusaitBaslangic().toString(),
                        u.getMusaitBitis() == null ? "" : u.getMusaitBitis().toString(),
                        ekTarih,
                        DosyaIslemleri.temizle(ekNot),
                        ekChar, String.valueOf(u.isAktif()),
                        String.valueOf(u instanceof StandartUye s && s.isHatirlatmaIstiyorMu()),
                        String.valueOf(u instanceof GrupYoneticisi y && y.isUyeYonetimYetkisi()),
                        String.valueOf(u instanceof GrupYoneticisi y && y.isEtkinlikOlusturmaYetkisi()),
                        DosyaIslemleri.temizle(u.getKonumTercihi()), u.getParolaKaydi()));
            }
        }
        DosyaIslemleri.satirlariYaz(veriDizini, VeriYonetimi.DOSYA_UYELER, satirlar);
    }
}
