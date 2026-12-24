# HadiBiPlan • Ek isteklerin doğrulanması

24 Aralık 2026 • HadiBiPlan işlevleri ve ilgili testler

**24 Aralık 2026** • Geçici kopyada `mvn -o test` ile 74 test geçti. Güncel test dizini PROJE_DOKUMANTASYONU.md dosyasındadır.

T kodları [JUnit test dizinine](PROJE_DOKUMANTASYONU.md#test-kanıtları) karşılık gelir. Önceki elle yapılan denemeler 74 testin dışında tutulmuştur.

## İşlevler

| İşlev | Uygulamadaki davranış | İlgili sınıflar | Testler |
|---|---|---|---|
| 1. Grup yönetimi | Kurucu oturumu, yönetici yetkileri ve hatalı paroladan sonra tekrar giriş | GrupService, GirisMenu | T47, T48, T52 |
| 2. Üye yönetimi | Üye ekleme yetkisi, iletişim bilgisi kontrolü ve hatalı güncellemede eski kaydın korunması | UyeMenu, GrupService, Kullanici | T35, T47, T53–T54, T61–T63 |
| 3–5. Tercihler | Bütçe, konum, ilgi ve uygunluk kaydı. Gün ve kategori listeleri hatalıysa yeniden sorulur, boşsa korunur. | ProfilMenu, GrupService, UyeDeposu | T06, T22, T42, T64, T74 |
| 6. Etkinlik işlemleri | Yetki denetimi, geçmiş tarihli planların engellenmesi ve yazma hatasında geri alma | EtkinlikMenu, EtkinlikService | T36, T47, T58, T69–T71 |
| 7. Öneri | Aktif üyelerin tercihleri, bütçe, kontenjan ve müsaitlik dikkate alınır. | OneriService | T02, T06, T07, T15, T40–T42, T59–T60 |
| 8. Oylama açma | Menü 6 ve 7 aynı uygunluk kurallarını kullanır. Bitiş, seçilen adaylardan en erken başlayanın başlangıcından önce olmalıdır. | OneriService, OylamaMenu, OylamaService | T31, T38–T39, T46, T72–T73 |
| 9. Oy ve sonuç | Üye başına tek güncel oy tutulur. Eşitlikte uygun liderler arasında kura çekilir. Oy yoksa kazanan seçilmez. | Oylama, OylamaService | T08, T21, T28, T51, T68 |
| 10. Katılım | Üyelik, kapasite ve aynı üyenin çakışan planları kontrol edilir. | KatilimService | T01, T16, T22, T65–T67 |
| 11. Geçmiş | Biten planlar geçmişe taşınır. | EtkinlikService | T10 |
| 12–13. Sıralama | Tarih, bütçe, uyum ve ad seçenekleri sunulur. | Etkinlik, EtkinlikService, KoleksiyonAraclari | T10, T15, T31 |
| 14. Hatırlatma | Arka planda çalışan görev, uygun alıcıları ortak konsolda gösterir. | HatirlatmaService | T23, T43–T44 |
| 15. Yıllık takip | 52 haftalık ilerleme grup bazında kaydedilir. | MeydanOkumaService, GrupDeposu | T11, T22, T31, T56 |
| 16. Kalıcılık | Kesintiye uğrayan toplu kayıt kurtarılır. Yazma hatasında değişiklikler geri alınır. | VeriYonetimi, TopluKayit | T45, T49–T50, T55–T58 |

T10 geçmişe taşıma işlemini sınar. Geçmişe taşınmış bir kaydın program yeniden açıldığında korunduğunu ayrıca denetleyen bir test bulunmuyor.

## İstenen 17 test senaryosu

| Senaryo | İlgili testler ve önceki ek denemeler |
|---|---|
| 1–3 Grup, üyelik ve tercih güncellemesi | T03, T06, T22, T31, T74 |
| 4–5 Öneri ve bütçeye göre eleme | T02, T06, T07, T15. T38, T39, T59 ve T60. |
| 6–7 Tekrar oy ve sonuç | T08, T21, T22, T28, T51, T68 |
| 8–9 Doğal sıralama ve iki karşılaştırıcı | T10, T15, T31 |
| 10–11 Hatırlatma ve eşzamanlı oy | T09, T23, T24 |
| 12–13 Haftalar ve yeniden açılış | T11, T22, T31 ve 52/52 ek deneyi |
| 14–15 Geçersiz sayı, tarih ve bütçe | T12, T30, T31, T69–T73. Ek deneyde 100.001 TL reddedildi. |
| 16–17 Eksik dosya, bozuk satır, boş liste ve bulunamayan kayıt | T25, T27, T31, T33, T34. Ek deneyde ilk grup listesi boştu ve bilinmeyen etkinlik araması null döndürdü. |

## Teknik kapsam ve teslim

- Hocanın 12 başlığına göre dosya, metot ve test eşlemesi PROJE_DOKUMANTASYONU.md bölüm 2'de. T32 yapısal alt sınırları denetliyor. Bu kontrol tek başına rol ve öneri iş kurallarını kanıtlamıyor.
- Uygulama 8 pakete ayrılmış. Enum, lambda, Stream ve JUnit mevcut. Kişisel puan, liderlik tablosu veya grup içi görev paylaşımı görülmedi.
- Kullanılmayan sıralama, grup arama ve tarih okuma yardımcıları kaldırıldı. Üye ekranında günler gunTurkceAdi ile Türkçe gösteriliyor.
- README, Mermaid UML, paket açıklaması, test dizini, gereksinim tablosu ve görev taslağı mevcut. Çalışma klasöründe Git kullanılıyor. Harici GitHub deposu doğrulanmadı.
- Proje klasöründe PDF rapor, PDF/PPTX sunum ve teslim ZIP'i yok. README ve rapor başında video adresi yerine yer tutucu var. Video kaydı, gerçek görev dağılımı, farklı bilgisayarda çalışma ve Classroom teslimi doğrulanamadı.
