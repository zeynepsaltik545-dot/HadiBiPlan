package com.hadibiplan.service;

import com.hadibiplan.model.Etkinlik;
import com.hadibiplan.model.EtkinlikDurumu;
import com.hadibiplan.model.OneriSonucu;
import com.hadibiplan.model.OylamaDurumu;
import com.hadibiplan.repository.VeriYonetimi;
import com.hadibiplan.util.KoleksiyonAraclari;
import com.hadibiplan.util.TarihIslemleri;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Etkinlik yönetimi, varsayılan öneri şablonları, akıllı öneri algoritması
 * ve sıralama işlemlerini yürüten servis sınıfı.
 *
 * Öneri uyum yüzdesi formülü (yalnızca etkinlik adaylarını karşılaştırmak içindir):
 *   Belirtilen ilgi, bütçe ve konum ölçütlerinin ağırlıklı ortalaması.
 * Kesin filtreleme: Bütçeyi, müsaitlik aralığını veya kontenjanı ihlal eden etkinlikler
 * kişiselleştirilmiş uygun öneri listesine alınmaz.
 */
public class EtkinlikService {


    private final VeriYonetimi veri;
    private final GrupService grupService;
    private final OneriService oneriler;

    /** İşlemlerde kullanılacak ortak servis ve veri bağımlılıklarını bağlar. */
    public EtkinlikService(VeriYonetimi veri, GrupService grupService) {
        this.veri = veri;
        this.grupService = grupService;
        this.oneriler = new OneriService(veri, grupService);
    }

    /** En büyük mevcut sıra numarasından sonraki kayıt kimliğini üretir. */
    public String yeniEtkinlikIdUret() {
        return veri.yeniIdUret("ETK", veri.getEtkinlikDeposu().tumunuGetir());
    }

    /** Gruba bağlı planlarda o grubun yöneticisini, ortak planlarda aktif yönetici arar. */
    private void planYetkisi(Etkinlik e) {
        if (e.getGrupId() != null) {
            grupService.planlamaIcinGrupBul(e.getGrupId());
        } else if (!veri.getGruplar().isEmpty()) {
            var uye = grupService.oturumSahibi();
            if (uye == null) throw new SecurityException("Ortak plan için yönetici girişi gerekir.");
            grupService.planlamaIcinGrupBul(uye.getGrupId());
        }
    }

    /** Yeni planı kimlik denetimiyle depoya ekler. */
    public Etkinlik etkinlikEkle(Etkinlik etkinlik) {
        if (etkinlik == null || etkinlik.isSablonMu()) throw new IllegalArgumentException("Planlı etkinlik gerekli.");
        if (etkinlik.getGrupId() != null) {
            var grup = grupService.planlamaIcinGrupBul(etkinlik.getGrupId());
            etkinlik.setGrupId(grup.getId());
        }
        if (etkinlik.getGrupId() == null) planYetkisi(etkinlik);
        baslangiciDogrula(etkinlik.getBaslangicZamani());
        boolean eklendi = veri.etkinlikEkle(etkinlik);
        if (!eklendi) {
            throw new IllegalArgumentException("Bu ID ile zaten bir etkinlik mevcut: " + etkinlik.getId());
        }
        return etkinlik;
    }

    /** Yeni planlarda ve yeniden planlamada uygulanır. Geçmiş kayıtlar yüklenebilir. */
    public static void baslangiciDogrula(LocalDateTime baslangic) {
        if (baslangic == null || !baslangic.isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("Etkinliğin başlangıcı şu andan sonra olmalıdır.");
        }
    }

    /** Asıl etkinlik değişmeden aynı alt türde taslak üretir. */
    public Etkinlik duzenlemeKopyasi(String id) {
        var eski = etkinlikBul(id);
        if (eski == null || eski.isSablonMu()) throw new IllegalArgumentException("Düzenlenecek etkinlik bulunamadı.");
        var kopya = eski.planlanmisKopyaOlustur(eski.getId(), eski.getGrupId(), eski.getBaslangicZamani(),
                eski.getBitisZamani(), eski.getKisiBasiMaliyet(), eski.getKonum(), eski.getKontenjan());
        kopya.setDurum(eski.getDurum());
        return kopya;
    }

    /** Düzenleme kopyasını doğrulayıp kalıcı kayda geçirir. */
    public void etkinlikGuncelle(Etkinlik kopya) {
        synchronized (veri) {
            var asil = etkinlikBul(kopya.getId());
            if (asil == null) throw new IllegalArgumentException("Etkinlik bulunamadı.");
            planYetkisi(asil);
            if (!java.util.Objects.equals(asil.getGrupId(), kopya.getGrupId()))
                throw new IllegalArgumentException("Plan başka bir gruba taşınamaz.");
            boolean zamanDegisti = !java.util.Objects.equals(asil.getBaslangicZamani(), kopya.getBaslangicZamani())
                    || !java.util.Objects.equals(asil.getBitisZamani(), kopya.getBitisZamani());
            boolean yenidenPlanlandi = kopya.getDurum() == EtkinlikDurumu.PLANLANDI
                    && asil.getDurum() != kopya.getDurum();
            if (zamanDegisti || yenidenPlanlandi) baslangiciDogrula(kopya.getBaslangicZamani());
            if (kopya.getDurum() == EtkinlikDurumu.PLANLANDI && (zamanDegisti || yenidenPlanlandi)) {
                for (var oylama : veri.getOylamalar().values()) {
                    if (oylama.getDurum() == OylamaDurumu.ACIK
                            && !kopya.getBaslangicZamani().isAfter(oylama.getBitisTarihi())
                            && oylama.getAdayEtkinlikIdleri().stream().anyMatch(kopya.getId()::equalsIgnoreCase)) {
                        throw new IllegalArgumentException("Etkinlik " + oylama.getId()
                                + " oylamasının bitişinden sonra başlamalıdır ("
                                + TarihIslemleri.tarihSaatFormatla(oylama.getBitisTarihi()) + ").");
                    }
                }
                KatilimService.planDegisikliginiDogrula(veri, kopya);
            }
            veri.etkinlikGuncelle(kopya);
        }
    }

    /** İlişkili kayıtları koruyarak silmeyi dener. */
    public boolean etkinlikSil(String etkinlikId) {
        var asil = etkinlikBul(etkinlikId);
        if (asil == null) return false;
        planYetkisi(asil);
        return veri.etkinlikSil(etkinlikId);
    }

    /** Şablonlar dahil kimliğe göre etkinlik arar. */
    public Etkinlik etkinlikBul(String etkinlikId) {
        return veri.getEtkinlikDeposu().idIleBul(etkinlikId);
    }

    /**
     * Sadece gerçek (şablon olmayan) etkinlikleri döndürür.
     */
    public List<Etkinlik> planlanmisVeGecmisEtkinlikleriGetir() {
        return KoleksiyonAraclari.filtrele(veri.getEtkinlikDeposu().tumunuGetir(), e -> !e.isSablonMu());
    }

    /**
     * Sadece varsayılan öneri şablonlarını döndürür (boş veri durumunda bile 4 şablon mevcuttur).
     */
    public List<Etkinlik> varsayilanSablonlariGetir() {
        return KoleksiyonAraclari.filtrele(veri.getEtkinlikDeposu().tumunuGetir(), Etkinlik::isSablonMu);
    }

    /**
     * Gerçekleşmiş (bitiş zamanı geçmiş) planlanmış etkinlikleri geçmişe (TAMAMLANDI) taşır.
     */
    public int gecmisEtkinlikleriGuncelle(LocalDateTime simdi) {
        synchronized (veri) {
            var gecmis = planlanmisVeGecmisEtkinlikleriGetir().stream()
                    .filter(e -> e.getDurum() == EtkinlikDurumu.PLANLANDI
                            && TarihIslemleri.gecmisMi(e.getBitisZamani(), simdi)).toList();
            if (gecmis.isEmpty()) return 0;
            veri.geriAlmaliKaydet(() -> {
                gecmis.forEach(e -> e.setDurum(EtkinlikDurumu.TAMAMLANDI));
                veri.etkinlikleriKaydet();
            }, () -> gecmis.forEach(e -> e.setDurum(EtkinlikDurumu.PLANLANDI)));
            return gecmis.size();
        }
    }

    /** Yalnızca planlandı durumundaki kayıtları verir. */
    public List<Etkinlik> planlanmisAktifEtkinlikleriGetir() {
        return KoleksiyonAraclari.filtrele(planlanmisVeGecmisEtkinlikleriGetir(),
                e -> e.getDurum() == EtkinlikDurumu.PLANLANDI);
    }

    /** Başlamamış planları tarih sırasıyla döndürür. */
    public List<Etkinlik> yaklasanEtkinlikleriGetir(LocalDateTime simdi) {
        return veri.getEtkinlikDeposu().tumunuGetir().stream()
                .filter(e -> !e.isSablonMu())
                .filter(e -> e.getDurum() == EtkinlikDurumu.PLANLANDI)
                .filter(e -> e.getBaslangicZamani() != null && !e.getBaslangicZamani().isBefore(simdi))
                .sorted()
                .collect(Collectors.toList());
    }

    /** Tamamlanan etkinlikleri en yeniden başlayarak gösterir. */
    public List<Etkinlik> gecmisEtkinlikleriGetir() {
        return veri.getEtkinlikDeposu().tumunuGetir().stream()
                .filter(e -> !e.isSablonMu() && e.getDurum() == EtkinlikDurumu.TAMAMLANDI)
                .sorted(Comparator.reverseOrder())
                .collect(Collectors.toList());
    }

    /**
     * Varsayılan bir öneri şablonunu gerçek bir planlanmış etkinliğe dönüştürür.
     */
    public Etkinlik sablondanPlanliEtkinlikOlustur(String sablonId, String grupId,
                                                    LocalDateTime baslangic, LocalDateTime bitis,
                                                    double guncelMaliyet, String guncelKonum, byte guncelKontenjan) {
        Etkinlik sablon = etkinlikBul(sablonId);
        if (sablon == null || !sablon.isSablonMu()) {
            throw new IllegalArgumentException("Geçerli bir varsayılan etkinlik şablonu bulunamadı: " + sablonId);
        }
        if (grupId != null && !grupId.isBlank()) {
            var grup = grupService.planlamaIcinGrupBul(grupId);
            grupId = grup.getGrupId();
            var uyeler = grupService.aktifUyeler(grupId);
            if (uyeler.size() > guncelKontenjan) throw new IllegalArgumentException("Grup için kontenjan yetersiz.");
            if (uyeler.stream().anyMatch(u -> u.getMaksButce() != null && guncelMaliyet > u.getMaksButce()))
                throw new IllegalArgumentException("Grup bütçesi aşılıyor.");
        }
        String yeniId = yeniEtkinlikIdUret();
        Etkinlik planli = sablon.planlanmisKopyaOlustur(yeniId, grupId, baslangic, bitis,
                guncelMaliyet, guncelKonum, guncelKontenjan);
        return etkinlikEkle(planli);
    }

    /** Grup tercihlerini ve kapasite sınırlarını önerilere uygular. */
    public List<OneriSonucu> akilliOnerilerUret(String grupId) {
        return oneriler.akilliOnerilerUret(grupId);
    }

    /** Her etkinlik kimliğini grup uyum yüzdesiyle eşler. */
    public Map<String, Double> uyumHaritasiHesapla(String grupId, List<Etkinlik> kaynak) {
        return oneriler.uyumHaritasiHesapla(grupId, kaynak);
    }

    /** Başlangıç zamanına göre sıralanmış kopya verir. */
    public List<Etkinlik> tariheGoreSirala(List<Etkinlik> kaynak) {
        return KoleksiyonAraclari.dogalSirala(kaynak);
    }

    /** En düşük maliyetli etkinliği başa alır. */
    public List<Etkinlik> butceyeGoreSirala(List<Etkinlik> kaynak) {
        return sirala(kaynak, new KoleksiyonAraclari.ButceComparator());
    }

    /** En yüksek grup uyumuna sahip etkinlikleri öne alır. */
    public List<Etkinlik> uyumaGoreSirala(String grupId, List<Etkinlik> kaynak) {
        Map<String, Double> harita = uyumHaritasiHesapla(grupId, kaynak);
        return sirala(kaynak, new KoleksiyonAraclari.UyumComparator(harita));
    }

    /** Ad sıralaması da diğer sıralamalar gibi bir kopya üzerinde çalışır. */
    public List<Etkinlik> adaGoreSirala(List<Etkinlik> kaynak) {
        return sirala(kaynak, Comparator.comparing(Etkinlik::getAd, String.CASE_INSENSITIVE_ORDER));
    }

    /** Asıl listedeki sırayı değiştirmeden verilen ölçüte göre sıralar. */
    private List<Etkinlik> sirala(List<Etkinlik> kaynak, Comparator<Etkinlik> olcut) {
        List<Etkinlik> kopya = new ArrayList<>(kaynak);
        kopya.sort(olcut);
        return kopya;
    }

}
