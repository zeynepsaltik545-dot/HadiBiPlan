package com.hadibiplan.service;

import com.hadibiplan.model.Etkinlik;
import com.hadibiplan.model.EtkinlikDurumu;
import com.hadibiplan.model.GrupUyesi;
import com.hadibiplan.model.OneriSonucu;
import com.hadibiplan.repository.VeriYonetimi;
import java.time.LocalTime;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Grup tercihlerini, kesin filtreleri ve öneri sırasını hesaplar. */
public final class OneriService {
    public static final float AGIRLIK_ILGI = 0.45f;
    public static final float AGIRLIK_BUTCE = 0.30f;
    public static final float AGIRLIK_KONUM = 0.25f;

    private final VeriYonetimi veri;
    private final GrupService grupService;

    /** Öneri hesabını grup ve kayıt kaynaklarına bağlar. */
    public OneriService(VeriYonetimi veri, GrupService grupService) {
        this.veri = veri;
        this.grupService = grupService;
    }

    /**
     * Grup üyelerinin tercihlerine göre akıllı etkinlik önerileri üretir.
     *
     * Kurallar:
     * 1. Hiç tercih girilmemişse -> kontenjanı yeterli genel önerileri döndürür.
     * 2. Tercih girilmişse -> Kesin bütçe/zaman/kontenjan filtreleriyle kişiselleştirilmiş önerileri döndürür.
     * 3. Kişiselleştirilmiş uygun etkinlik bulunamazsa -> Bütçe sınırını ihlal etmeyen genel alternatifleri döndürür.
     */
    public List<OneriSonucu> akilliOnerilerUret(String grupId) {
        if (grupId != null && grupService.grupBul(grupId) == null) throw new IllegalArgumentException("Grup bulunamadı.");
        List<GrupUyesi> uyeler = (grupId == null) ? new ArrayList<>() : grupService.grupUyeleriniGetir(grupId);
        boolean herhangiTercihVar = uyeler.stream().anyMatch(GrupUyesi::tercihGirildiMi);
        Double grupMaksOrtakButce = GrupService.ortakButceSiniri(uyeler);
        // Durum 1: Henüz hiç tercih girilmemişse 4 varsayılan öneriyi genel olarak göster
        if (!herhangiTercihVar) {
            return genelAlternatifleriOlustur(uyeler.size(), null, "Tercih girilmediği için genel öneri gösteriliyor.");
        }

        var kisisellestirilmis = uygunPlanlar(grupId, uyeler, grupMaksOrtakButce);
        // Kişiselleştirilmiş öneri bulunduysa öncelikle onları döndür
        if (!kisisellestirilmis.isEmpty()) {
            return kisisellestirilmis;
        }

        // Durum 3: Tercih girilmiş ancak eşleşen planlanmış etkinlik yoksa -> kesin bütçe sınırını aşmayan genel alternatifler
        return genelAlternatifleriOlustur(uyeler.size(), grupMaksOrtakButce,
                "Tercihlere uygun planlanmış etkinlik bulunamadı; bu genel alternatif kişiselleştirilmiş değildir.");
    }

    /** Oylamaya genel şablon eklemeden aynı uygunluk kurallarını uygular. */
    List<Etkinlik> oylanabilirPlanlar(String grupId) {
        var grup = grupService.grupBul(grupId);
        if (grup == null) return List.of();
        var uyeler = grupService.grupUyeleriniGetir(grup.getId());
        return uygunPlanlar(grup.getId(), uyeler, GrupService.ortakButceSiniri(uyeler)).stream()
                .map(OneriSonucu::getEtkinlik).toList();
    }

    /** Tarihli planları kesin koşullara göre süzer ve uyum puanına göre sıralar. */
    private List<OneriSonucu> uygunPlanlar(String grupId, List<GrupUyesi> uyeler, Double grupMaksOrtakButce) {
        // Durum 2: Planlanmış aday etkinlikleri kesin filtre ve ağırlıklı uyum hesabından geçir
        List<Etkinlik> adaylar = veri.getEtkinlikDeposu().tumunuGetir().stream()
                .filter(e -> !e.isSablonMu() && e.getDurum() == EtkinlikDurumu.PLANLANDI)
                .filter(e -> e.getBaslangicZamani() != null && e.getBaslangicZamani().isAfter(LocalDateTime.now()))
                .filter(e -> e.getGrupId() == null || grupId == null || e.getGrupId().equalsIgnoreCase(grupId))
                .collect(Collectors.toList());

        List<OneriSonucu> kisisellestirilmis = new ArrayList<>();
        for (Etkinlik aday : adaylar) {
            OneriSonucu sonuc = etkinlikDegerlendir(aday, uyeler, grupMaksOrtakButce);
            if (sonuc.isUygunMu()) {
                kisisellestirilmis.add(sonuc);
            }
        }

        kisisellestirilmis.sort((a, b) -> Double.compare(b.getGenelUyumYuzdesi(), a.getGenelUyumYuzdesi()));

        return kisisellestirilmis;
    }

    /**
     * Genel alternatif şablonlarını oluşturur. Açık bir maksimum bütçe varsa onu aşan şablonu
     * uygunmuş gibi göstermez (kesin bütçe kuralı).
     */
    public List<OneriSonucu> genelAlternatifleriOlustur(Double grupMaksButce, String aciklama) {
        return genelAlternatifleriOlustur(0, grupMaksButce, aciklama);
    }

    /** Kişiselleştirilmemiş şablonları belirtilen sınırlara göre süzer. */
    private List<OneriSonucu> genelAlternatifleriOlustur(int kisi, Double grupMaksButce, String aciklama) {
        List<OneriSonucu> liste = new ArrayList<>();
        for (Etkinlik sablon : veri.getEtkinlikDeposu().filtrele(Etkinlik::isSablonMu)) {
            if (sablon.getKontenjan() < kisi) continue;
            if (grupMaksButce != null && sablon.getKisiBasiMaliyet() > grupMaksButce) {
                continue;
            }
            liste.add(new OneriSonucu(sablon, 0, 0, 0, 0.0, false, true, aciklama));
        }
        return liste;
    }

    /** Kesin koşulları sağlayan planın ağırlıklı uyumunu hesaplar. */
    private OneriSonucu etkinlikDegerlendir(Etkinlik etkinlik, List<GrupUyesi> uyeler, Double grupMaksButce) {
        // Kesin filtre 1: Kontenjan
        if (!uyeler.isEmpty() && etkinlik.getKontenjan() < uyeler.size()) {
            return new OneriSonucu(etkinlik, 0, 0, 0, 0.0, true, false, "Kontenjan grup için yetersiz.");
        }

        // Kesin filtre 2: Bütçe
        if (grupMaksButce != null && etkinlik.getKisiBasiMaliyet() > grupMaksButce) {
            return new OneriSonucu(etkinlik, 0, 0, 0, 0.0, true, false, "Kişi başı maliyet grup bütçe sınırını aşıyor.");
        }

        // Kesin filtre 3 + zaman uyumu
        boolean zamanVar = false;
        for (GrupUyesi u : uyeler) {
            boolean gun = !u.getMusaitGunler().isEmpty();
            boolean saat = u.getMusaitBaslangic() != null && u.getMusaitBitis() != null;
            zamanVar |= gun || saat;
            if ((gun || saat) && !zamanUygunMu(etkinlik, u, gun, saat)) {
                return new OneriSonucu(etkinlik, 0, 0, 0, 0.0, true, false,
                        u.getAdSoyad() + " için müsait zaman aralığı dışında.");
            }
        }
        int konumSayisi = 0;
        int konumEslesen = 0;
        String yer = konumAnahtari(etkinlik.getKonum());
        int ilgiTercihli = 0;
        int ilgiEslesen = 0;
        for (GrupUyesi u : uyeler) {
            if (!u.getKonumTercihi().isBlank()) {
                konumSayisi++;
                String tercih = konumAnahtari(u.getKonumTercihi());
                if (!tercih.isEmpty() && yer.contains(tercih)) konumEslesen++;
            }
            if (!u.getIlgiAlanlari().isEmpty()) {
                ilgiTercihli++;
                if (u.getIlgiAlanlari().contains(etkinlik.getKategori())) {
                    ilgiEslesen++;
                }
            }
        }
        Integer ilgi = ilgiTercihli == 0 ? null : (int) Math.round(100.0 * ilgiEslesen / ilgiTercihli);
        Integer konum = konumSayisi == 0 ? null : (int) Math.round(100.0 * konumEslesen / konumSayisi);
        Integer butce = null;
        if (grupMaksButce != null) {
            butce = grupMaksButce == 0 ? 100
                    : (int) Math.round(100 - 50 * etkinlik.getKisiBasiMaliyet() / grupMaksButce);
        }

        // Yalnızca bildirilen ölçütlerin ağırlıklarını kullan. Tek koşul zamansa uygunluk tamdır.
        double agirlik = (ilgi == null ? 0 : AGIRLIK_ILGI) + (butce == null ? 0 : AGIRLIK_BUTCE)
                + (konum == null ? 0 : AGIRLIK_KONUM);
        double toplam = (ilgi == null ? 0 : ilgi * AGIRLIK_ILGI) + (butce == null ? 0 : butce * AGIRLIK_BUTCE)
                + (konum == null ? 0 : konum * AGIRLIK_KONUM);
        double puan = agirlik > 0 ? Math.round(toplam / agirlik * 10) / 10.0 : (zamanVar ? 100 : 0);
        return new OneriSonucu(etkinlik, ilgi, butce, zamanVar ? 100 : null, konum, puan,
                true, true, "Grup koşullarıyla uyumlu.");
    }

    /** Türkçe harfleri ve sözcük sınırlarını koruyarak yer adlarını karşılaştırır. */
    private static String konumAnahtari(String metin) {
        String ad = metin == null ? "" : metin.toLowerCase(java.util.Locale.forLanguageTag("tr"))
                .replaceAll("[^\\p{L}\\p{N}]+", " ").strip();
        return ad.isEmpty() ? "" : " " + ad + " ";
    }

    /** Etkinliğin kapsadığı gün ve saatleri üyenin aralığıyla karşılaştırır. */
    private boolean zamanUygunMu(Etkinlik etkinlik, GrupUyesi uye, boolean gunTercihi, boolean saatTercihi) {
        if (etkinlik.getBaslangicZamani() == null || etkinlik.getBitisZamani() == null) {
            return false;
        }
        var ilk = etkinlik.getBaslangicZamani().toLocalDate();
        var son = etkinlik.getBitisZamani().minusNanos(1).toLocalDate();
        if (saatTercihi && !ilk.equals(etkinlik.getBitisZamani().toLocalDate())) return false;
        if (gunTercihi && ilk.datesUntil(son.plusDays(1)).limit(7)
                .anyMatch(g -> !uye.getMusaitGunler().contains(g.getDayOfWeek()))) return false;
        if (saatTercihi) {
            LocalTime eBas = etkinlik.getBaslangicZamani().toLocalTime();
            LocalTime eBit = etkinlik.getBitisZamani().toLocalTime();
            if (eBas.isBefore(uye.getMusaitBaslangic()) || eBit.isAfter(uye.getMusaitBitis())) {
                return false;
            }
        }
        return true;
    }

    // ==================== SIRALAMA ====================
    /** Her etkinlik kimliğini grup uyum yüzdesiyle eşler. */
    public Map<String, Double> uyumHaritasiHesapla(String grupId, List<Etkinlik> kaynak) {
        Map<String, Double> harita = new HashMap<>();
        List<GrupUyesi> uyeler = (grupId == null) ? new ArrayList<>() : grupService.grupUyeleriniGetir(grupId);
        Double grupMaks = GrupService.ortakButceSiniri(uyeler);
        for (Etkinlik e : kaynak) {
            if (grupId != null && e.getGrupId() != null && !grupId.equalsIgnoreCase(e.getGrupId())) {
                harita.put(e.getId(), 0.0);
                continue;
            }
            OneriSonucu sonuc = etkinlikDegerlendir(e, uyeler, grupMaks);
            harita.put(e.getId(), sonuc.isUygunMu() ? sonuc.getGenelUyumYuzdesi() : 0.0);
        }
        return harita;
    }

}
