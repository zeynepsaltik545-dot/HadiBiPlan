# HadiBiPlan • Ek isteklerin doğrulanması

21 Aralık 2026 • Yetki düzeltmesi öncesindeki denetim

**Güncelleme** — Aşağıdaki yönetici izni bulguları düzeltildi. Uygulamada oturum açma yoktur. Grup işlemlerinde kayıtlı birincil yöneticinin aktif olması gerekir. Üye ekleme, silme ve bilgi güncelleme için üye yönetimi izni, gruba etkinlik ekleme ve şablondan planlama için etkinlik oluşturma izni aranır. Tek kalan yönetici üye olarak silinemez. Grupsuz ortak etkinlikler bu kontrollerin dışındadır. Temiz derlemede 37 test geçti. Konsolda iki izin kapalıyken iki işlem de reddedildi.

Projenin geçici kopyasında `mvn -o -q clean test` çalıştırıldı. 34 test geçti, başarısız, hatalı ve atlanan test sayıları sıfır. Ana kaynaklar ve gerçek veri dosyaları değiştirilmedi. T kodları [proje raporunun test dizinine](PROJE_DOKUMANTASYONU.md#test-kanıtları) aittir. “Ek deney” ifadesi geçici kopyada çalıştırılan, 34 teste dahil olmayan kontrolleri belirtir.

## İşlevler

| İstenen özellik | Mevcut karşılık ve kanıt | Java dosyası ve metot | Eksik veya hatalı kısım | Önerilen işlem |
|---|---|---|---|---|
| 1. Grup yönetimi | Oluşturma, düzenleme ve silme geçti. T03, T31 | GrupService.java · grupOlustur, grupGuncelle, grupSil | İşlemi yapan kullanıcı doğrulanmıyor. | Grup yönetiminde sorumlu üyeyi doğrula. |
| 2. Üye ekleme, silme ve listeleme | Temel işlemler geçti. T03, T26, T31 | GrupService.java · uyeEkle, uyeSil, grupUyeleriniGetir | Ek deneyde yönetim yetkisi kapalıyken üye eklenebildi. | Yetkisiz işlem için olumsuz test ekle. |
| 3–5. Tercihler | İlgi, bütçe, gün ve saat kaydı ve kullanımı geçti. T06, T22, T26, T31 | GrupService.java · uyeTercihGuncelle, VeriYonetimi.java · uyeleriKaydet ve uyeleriYukle | Bu senaryolarda engel görülmedi. | Mevcut testleri koru. |
| 6. Etkinlik işlemleri | Listeleme, planlama, düzenleme ve silme geçti. T05, T28, T31 | EtkinlikService.java · etkinlikEkle, duzenlemeKopyasi, etkinlikGuncelle, etkinlikSil | Oluşturma yetkisi işlemde denetlenmiyor. | İzin kontrolünü servis girişinde yap. |
| 7. Akıllı öneri | Bütçe, kapasite, kategori ve zaman filtreleri çalışıyor. T02, T06, T07, T15 | OneriService.java · akilliOnerilerUret ve etkinlikDegerlendir | Konum değerlendirmeye girmiyor. Tercih eksikse ilgi 60, bütçe 80. Zaman filtresini geçenlere 100 veriliyor. | Konum tercihi tanımla. Eksik ölçütlerin ağırlığını kalanlara dağıt ve zamanın kesin filtre olduğunu belirt. |
| 8. Önerilenler arasında oylama | Önerilen kimliklerle oylama açılabiliyor. T22 | OylamaService.java · uygunAdaylar, oylamaOlustur | 100 TL sınırını aşan 500 TL'lik plan öneriden elendiği halde oylamaya kabul edildi. | Öneri listesinden oylamaya doğrudan geçiş ekle. Bu akışta kimlikleri servis tarafında tekrar doğrula. |
| 9. Sonuç ve kazanan | Tek oy, değişiklik izni, eşitlik, kazanan ve iptal geçti. T08, T21, T22, T28. Ek deneyde geçmiş bitişli oylama reddedildi. | Oylama.java · oyKullan, liderAdaylariBul. OylamaService.java · oylamayiSonuclandir | Denenen akışlarda sorun görülmedi. | Değişiklik açıkken bir üyeye ait tek güncel kaydı koru. |
| 10. Katılım | Durum güncelleme, kapasite ve üyelik geçti. T01, T16, T22 | KatilimService.java · katilimKaydetVeyaGuncelle | Denenen akışlarda sorun görülmedi. | Mevcut kontrolleri koru. |
| 11. Geçmiş | Biten etkinliğin geçmişe taşınması geçti. T10 | EtkinlikService.java · gecmisEtkinlikleriGuncelle | Geçmiş kaydının yeniden açılışını özel olarak doğrulayan test saptanmadı. | T10'a yeniden yükleme doğrulaması ekle. |
| 12–13. Sıralama | Tarih, bütçe, uyum ve ad geçti. T10, T15, T31 | Etkinlik.java · compareTo. EtkinlikService.java · butceyeGoreSirala, uyumaGoreSirala, adaGoreSirala | Denenen akışlarda sorun görülmedi. | Menü seçeneklerini koru. |
| 14. Hatırlatma | Gerçek thread, tek bildirim ve yeniden planlama geçti. T23 | HatirlatmaService.java · HatirlatmaThread.run, yaklasanlariKontrolEt, guvenliDurdur | Bildirim ortak konsola gider. Üye tercihi dosyada tutulsa da kişisel filtre uygulanmıyor. | Bireysel bildirim iddiasında bulunma. |
| 15. Yıllık takip | T11, T22, T31. Ek deneyde 52 haftanın tamamı işaretlendi, yeniden yüklemede 52/52 ve %100 elde edildi. | MeydanOkumaService.java · haftaDurumuGuncelle, ilerlemeYuzdesi, tumGruplarMatrisiOlustur | Denenen akışlarda sorun görülmedi. | Mevcut yapıyı koru. |
| 16. Kalıcılık | T22 ve T31 altı dosya ile iki açılışı kapsıyor. T25, T27, T33, T34 okuma ve giriş hatalarını kapsıyor. | VeriYonetimi.java · verileriYukle, tumVerileriKaydet. DosyaIslemleri.java · scannerIleOku, bufferedReaderIleOku, satirlariYaz | Altı dosya birlikte tek işlem olarak yazılmıyor. | Çoklu dosya yazımının sınırını README'de koru. |

## İstenen 17 test senaryosu

| Senaryo | Yeniden çalıştırılan kanıt |
|---|---|
| 1–3 Grup, üyelik ve tercih güncellemesi | T03, T06, T22, T31 |
| 4–5 Öneri ve bütçeye göre eleme | T02, T06, T07, T15. Ek deneyde elenen aday oylamaya girebildi. |
| 6–7 Tekrar oy ve sonuç | T08, T21, T22, T28 |
| 8–9 Doğal sıralama ve iki karşılaştırıcı | T10, T15, T31 |
| 10–11 Hatırlatma ve eşzamanlı oy | T09, T23, T24 |
| 12–13 Haftalar ve yeniden açılış | T11, T22, T31 ve 52/52 ek deneyi |
| 14–15 Geçersiz sayı, tarih ve bütçe | T12, T30, T31. Ek deneyde 100.001 TL reddedildi. |
| 16–17 Eksik dosya, bozuk satır, boş liste ve bulunamayan kayıt | T25, T27, T31, T33, T34. Ek deneyde ilk grup listesi boştu ve bilinmeyen etkinlik araması null döndürdü. |

## Teknik kapsam ve teslim

- Hocanın 12 başlığına göre dosya, metot ve test eşlemesi PROJE_DOKUMANTASYONU.md bölüm 2'de. T32 yapısal alt sınırları denetliyor. Bu kontrol tek başına rol ve öneri iş kurallarını kanıtlamıyor.
- Model ve arayüzler 7 pakete dağıtılmış. Enum, lambda, Stream ve JUnit mevcut. Kişisel puan, liderlik tablosu veya grup içi görev paylaşımı görülmedi.
- Statik çağrı taramasında EtkinlikDeposu.siraliGetir, EtkinlikService.grubuGetir, GirdiYardimcisi.tarihOku ve TarihIslemleri.gunTurkceAdi için doğrudan çağrı saptanmadı. Silme öncesinde dış kullanım incelenmeli.
- README, Mermaid UML, paket açıklaması, test dizini, gereksinim tablosu ve görev taslağı mevcut. Çalışma klasörü Git deposu değil. Harici GitHub deposu doğrulanmadı.
- Proje klasöründe PDF rapor, PDF/PPTX sunum ve teslim ZIP'i yok. README ve rapor başında video adresi yerine yer tutucu var. Video kaydı, gerçek görev dağılımı, farklı bilgisayarda çalışma ve Classroom teslimi doğrulanamadı.
