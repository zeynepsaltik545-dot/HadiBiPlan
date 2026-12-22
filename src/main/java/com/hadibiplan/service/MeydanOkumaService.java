package com.hadibiplan.service;

import com.hadibiplan.model.ArkadasGrubu;
import com.hadibiplan.model.EtkinlikKategorisi;
import com.hadibiplan.model.HaftalikMeydanOkuma;
import com.hadibiplan.repository.VeriYonetimi;

import java.util.List;

/**
 * 52 haftalık etkinlik ve meydan okuma takip sistemi.
 *
 * - 1 boyutlu dizi (HaftalikMeydanOkuma[52]): 52 haftalık öneri listesi.
 * - 2 boyutlu dizi (boolean[grupSayisi][52]): Grupların haftalık tamamlanma matrisi.
 *
 * Kişisel puan, liderlik tablosu veya grup içi başarı sıralaması kesinlikle içermez.
 */
public class MeydanOkumaService {

    public static final int TOPLAM_HAFTA = 52;

    private final VeriYonetimi veri;
    private final GrupService grupService;
    private final HaftalikMeydanOkuma[] haftalar; // 1D dizi

    /** İşlemlerde kullanılacak ortak servis ve veri bağımlılıklarını bağlar. */
    public MeydanOkumaService(VeriYonetimi veri) {
        this(veri, new GrupService(veri));
    }

    /** Haftalık değişikliklerde uygulamanın ortak oturumunu kullanır. */
    public MeydanOkumaService(VeriYonetimi veri, GrupService grupService) {
        this.grupService = grupService;
        this.veri = veri;
        this.haftalar = new HaftalikMeydanOkuma[TOPLAM_HAFTA];
        varsayilanHaftalariDoldur();
    }

    /** Yıllık takvimin 52 önerisini kategori ve bütçeyle yükler. */
    private void varsayilanHaftalariDoldur() {
        hafta(1, "Kafede tanışma sohbeti", EtkinlikKategorisi.KAFE, 120);
        hafta(2, "Kampüste keşif yürüyüşü", EtkinlikKategorisi.KAMPUS, 0);
        hafta(3, "Kutu oyunu gecesi", EtkinlikKategorisi.OYUN, 50);
        hafta(4, "Parkta mini piknik", EtkinlikKategorisi.PIKNIK, 80);
        hafta(5, "Film seçip sinemaya gitme", EtkinlikKategorisi.SINEMA, 180);
        hafta(6, "Müze veya sergi ziyareti", EtkinlikKategorisi.KULTUR, 60);
        hafta(7, "Birlikte kahvaltı buluşması", EtkinlikKategorisi.YEMEK, 150);
        hafta(8, "Sahil yürüyüşü", EtkinlikKategorisi.SPOR, 0);
        hafta(9, "Kitap kafe molası", EtkinlikKategorisi.KAFE, 90);
        hafta(10, "Bowling veya dart etkinliği", EtkinlikKategorisi.SPOR, 180);
        hafta(11, "Yöresel lezzet deneme", EtkinlikKategorisi.YEMEK, 120);
        hafta(12, "Gün batımı izleme", EtkinlikKategorisi.KAMPUS, 0);
        hafta(13, "Masa tenisi veya voleybol", EtkinlikKategorisi.SPOR, 60);
        hafta(14, "Bilgi yarışması gecesi", EtkinlikKategorisi.OYUN, 0);
        hafta(15, "Fotoğraf yürüyüşü", EtkinlikKategorisi.KULTUR, 0);
        hafta(16, "Sıcak içecek turu", EtkinlikKategorisi.KAFE, 80);
        hafta(17, "Tiyatro veya gösteri", EtkinlikKategorisi.KULTUR, 200);
        hafta(18, "Evde pizza yapım günü", EtkinlikKategorisi.YEMEK, 130);
        hafta(19, "Bisiklet sürüşü", EtkinlikKategorisi.SPOR, 90);
        hafta(20, "Tarihi mekan gezisi", EtkinlikKategorisi.KAMPUS, 40);
        hafta(21, "Termosla açık hava çayı", EtkinlikKategorisi.PIKNIK, 40);
        hafta(22, "Puzzle tamamlama akşamı", EtkinlikKategorisi.OYUN, 0);
        hafta(23, "Yemek tarifi deneme", EtkinlikKategorisi.YEMEK, 120);
        hafta(24, "Kampüs çimlerinde sohbet", EtkinlikKategorisi.PIKNIK, 50);
        hafta(25, "Botanik park gezisi", EtkinlikKategorisi.KAMPUS, 40);
        hafta(26, "Yıldız gözlemi / gece yürüyüşü", EtkinlikKategorisi.KAMPUS, 0);
        hafta(27, "Klasik film maratonu", EtkinlikKategorisi.SINEMA, 50);
        hafta(28, "Açık hava konseri", EtkinlikKategorisi.KULTUR, 0);
        hafta(29, "Dondurma ve yürüyüş", EtkinlikKategorisi.YEMEK, 75);
        hafta(30, "Kısa doğa yürüyüşü", EtkinlikKategorisi.SPOR, 0);
        hafta(31, "Ücretsiz sergi keşfi", EtkinlikKategorisi.KULTUR, 0);
        hafta(32, "Masa oyunu turnuvasız eğlence", EtkinlikKategorisi.OYUN, 60);
        hafta(33, "Kütüphane sonrası kahve", EtkinlikKategorisi.KAFE, 90);
        hafta(34, "Sokak lezzeti tadımı", EtkinlikKategorisi.YEMEK, 100);
        hafta(35, "Sonbahar fotoğraf turu", EtkinlikKategorisi.KULTUR, 0);
        hafta(36, "Sanat galerisi gezisi", EtkinlikKategorisi.KULTUR, 40);
        hafta(37, "Satranç / kelime oyunu", EtkinlikKategorisi.OYUN, 0);
        hafta(38, "Kampüs kantine sürpriz buluşma", EtkinlikKategorisi.KAFE, 60);
        hafta(39, "Sinemada yerli yapım", EtkinlikKategorisi.SINEMA, 180);
        hafta(40, "Bölgesel park keşfi", EtkinlikKategorisi.SPOR, 0);
        hafta(41, "Çorba ve sohbet akşamı", EtkinlikKategorisi.YEMEK, 100);
        hafta(42, "Hobi atölyesi deneme", EtkinlikKategorisi.KULTUR, 150);
        hafta(43, "Birlikte müzik dinleme", EtkinlikKategorisi.SPOR, 0);
        hafta(44, "Kış çayı buluşması", EtkinlikKategorisi.KAFE, 80);
        hafta(45, "Yıl sonu anı fotoğrafı inceleme", EtkinlikKategorisi.KULTUR, 0);
        hafta(46, "Favori kitap öneri günü", EtkinlikKategorisi.KAFE, 120);
        hafta(47, "Bütçe dostu yemek günü", EtkinlikKategorisi.KAFE, 60);
        hafta(48, "Açık hava yürüyüşü", EtkinlikKategorisi.SPOR, 0);
        hafta(49, "Yeni mekan keşfi", EtkinlikKategorisi.KAMPUS, 0);
        hafta(50, "Kutu oyunu rövanşı", EtkinlikKategorisi.OYUN, 50);
        hafta(51, "Yıl boyunca yapılanları hatırlama", EtkinlikKategorisi.KULTUR, 0);
        hafta(52, "Yeni yıl planlama sohbeti", EtkinlikKategorisi.KAFE, 90);
    }

    /** Öneriyi ilgili haftanın sıfır tabanlı konumuna yerleştirir. */
    private void hafta(int no, String fikir, EtkinlikKategorisi kategori, double butce) {
        haftalar[no - 1] = new HaftalikMeydanOkuma(no, fikir, "Haftanın grup içi ortak etkinlik önerisi", kategori, butce);
    }

    /** Yıllık önerilerin sırasını koruyan bağımsız bir dizi verir. */
    public HaftalikMeydanOkuma[] getHaftalar() {
        return haftalar.clone();
    }

    /** Grubun tamamladığı haftaları dizi olarak verir. */
    public boolean[] grupDurumunuGetir(String grupId) {
        return veri.grupIlerlemesi(grupId);
    }

    /** Hafta sınırlarını doğrulayıp ilerlemeyi diske yazar. */
    public void haftaDurumuGuncelle(String grupId, int haftaNo, boolean tamamlandi) {
        if (haftaNo < 1 || haftaNo > TOPLAM_HAFTA) {
            throw new IllegalArgumentException("Hafta numarası 1 ile 52 arasında olmalıdır.");
        }
        grupService.yoneticiDogrula(grupId);
        veri.haftaGuncelle(grupId, haftaNo, tamamlandi);
        veri.meydanOkumalariKaydet();
    }

    /** Tamamlandı olarak işaretlenen haftaları sayar. */
    public int tamamlananSayisi(String grupId) {
        boolean[] durumlar = grupDurumunuGetir(grupId);
        int sayac = 0;
        for (boolean d : durumlar) {
            if (d) {
                sayac++;
            }
        }
        return sayac;
    }

    /** Tamamlanan haftaların yıl içindeki yüzdesini hesaplar. */
    public double ilerlemeYuzdesi(String grupId) {
        return (tamamlananSayisi(grupId) * 100.0) / TOPLAM_HAFTA;
    }

    /**
     * Tüm grupların 52 haftalık ilerlemesini 2 boyutlu dizi (boolean[grup][52]) olarak oluşturur.
     */
    public boolean[][] tumGruplarMatrisiOlustur(List<ArkadasGrubu> gruplar) {
        boolean[][] matris = new boolean[gruplar.size()][TOPLAM_HAFTA];
        for (int g = 0; g < gruplar.size(); g++) {
            boolean[] durum = grupDurumunuGetir(gruplar.get(g).getGrupId());
            for (int h = 0; h < TOPLAM_HAFTA; h++) {
                matris[g][h] = durum[h];
            }
        }
        return matris;
    }
}
