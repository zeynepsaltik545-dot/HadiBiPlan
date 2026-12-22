package com.hadibiplan.service;

import com.hadibiplan.model.Etkinlik;
import com.hadibiplan.model.KatilimDurumu;
import com.hadibiplan.model.KatilimKaydi;
import com.hadibiplan.repository.VeriYonetimi;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Etkinlik katılım durumlarını (KATILIYOR, KATILMIYOR, BELIRSIZ) yöneten servis sınıfı.
 */
public class KatilimService {

    private final VeriYonetimi veri;
    private final GrupService grupService;

    /** İşlemlerde kullanılacak ortak servis ve veri bağımlılıklarını bağlar. */
    public KatilimService(VeriYonetimi veri) {
        this(veri, new GrupService(veri));
    }

    /** İşlemlerde kullanılacak ortak servis ve veri bağımlılıklarını bağlar. */
    public KatilimService(VeriYonetimi veri, GrupService grupService) {
        this.veri = veri;
        this.grupService = grupService;
    }

    /** En büyük mevcut sıra numarasından sonraki kayıt kimliğini üretir. */
    private String yeniKayitIdUret() {
        int maks = 0;
        for (KatilimKaydi k : veri.getKatilimKayitlari()) {
            if (k.getKayitId().startsWith("KTL-")) {
                try {
                    int n = Integer.parseInt(k.getKayitId().substring(4));
                    if (n > maks) {
                        maks = n;
                    }
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return veri.yeniIdUret("KTL", maks + 1);
    }

    /** Kontenjanı denetler ve üye başına tek katılım kaydı tutar. */
    public KatilimKaydi katilimKaydetVeyaGuncelle(String etkinlikId, String uyeId,
                                                  KatilimDurumu durum, String not) {
        synchronized (veri) {
            Etkinlik etkinlik = veri.getEtkinlikDeposu().idIleBul(etkinlikId);
            if (etkinlik == null || etkinlik.isSablonMu()
                    || etkinlik.getDurum() != com.hadibiplan.model.EtkinlikDurumu.PLANLANDI
                    || !etkinlik.getBitisZamani().isAfter(LocalDateTime.now())) {
                throw new IllegalArgumentException("Katılım için geçerli bir planlanmış etkinlik bulunamadı: " + etkinlikId);
            }
            var uye = etkinlik.getGrupId() == null ? grupService.herhangiGruptanUyeBul(uyeId)
                    : grupService.uyeBul(etkinlik.getGrupId(), uyeId);
            if (uye == null || !uye.isAktif()) throw new IllegalArgumentException("Üye bu etkinliğe katılamaz.");
            grupService.kendisiOlmali(uye);
            etkinlikId = etkinlik.getId();
            uyeId = uye.getId();
            if (durum == KatilimDurumu.KATILIYOR) {
                int dolu = 0;
                for (KatilimKaydi k : etkinligeGoreGetir(etkinlikId)) {
                    if (k.getDurum() == durum && !k.getUyeId().equalsIgnoreCase(uyeId)) dolu++;
                }
                if (dolu >= etkinlik.getKontenjan()) throw new IllegalArgumentException("Kontenjan dolu.");
            }
            for (KatilimKaydi mevcut : veri.getKatilimKayitlari()) {
                if (mevcut.getEtkinlikId().equalsIgnoreCase(etkinlikId)
                        && mevcut.getUyeId().equalsIgnoreCase(uyeId)) {
                    var eskiDurum = mevcut.getDurum();
                    var eskiNot = mevcut.getNot();
                    var eskiZaman = mevcut.getGuncellemeZamani();
                    veri.geriAlmaliKaydet(() -> {
                        mevcut.setDurum(durum);
                        mevcut.setNot(not);
                        mevcut.setGuncellemeZamani(LocalDateTime.now());
                        veri.katilimlariKaydet();
                    }, () -> {
                        mevcut.setDurum(eskiDurum);
                        mevcut.setNot(eskiNot);
                        mevcut.setGuncellemeZamani(eskiZaman);
                    });
                    return mevcut;
                }
            }
            KatilimKaydi yeni = new KatilimKaydi(yeniKayitIdUret(), etkinlikId, uyeId, durum, not);
            veri.katilimEkleVeKaydet(yeni);
            return yeni;
        }
    }

    /** Seçilen etkinliğin katılım kayıtlarını süzer. */
    public List<KatilimKaydi> etkinligeGoreGetir(String etkinlikId) {
        List<KatilimKaydi> sonuc = new ArrayList<>();
        for (KatilimKaydi k : veri.getKatilimKayitlari()) {
            if (k.getEtkinlikId().equalsIgnoreCase(etkinlikId)) {
                sonuc.add(k);
            }
        }
        return sonuc;
    }

    /** Katılım durumlarına göre üye sayılarını verir. */
    public Map<KatilimDurumu, Integer> durumOzetiGetir(String etkinlikId) {
        Map<KatilimDurumu, Integer> ozet = new EnumMap<>(KatilimDurumu.class);
        for (KatilimDurumu d : KatilimDurumu.values()) {
            ozet.put(d, 0);
        }
        for (KatilimKaydi k : etkinligeGoreGetir(etkinlikId)) {
            ozet.put(k.getDurum(), ozet.get(k.getDurum()) + 1);
        }
        return ozet;
    }
}
