# HadiBiPlan – Proje Dokümantasyonu (BMT-209)

**Alt Başlık:** Arkadaş Grupları İçin Akıllı Etkinlik Planlama ve Takip Sistemi  
**Slogan:** Birlikte planla, birlikte keşfet, birlikte anı biriktir.  
**YouTube Liste Dışı Sunum Bağlantısı:** `[Liste dışı video bağlantısı henüz sağlanmadı]`

---

## 1. UML Sınıf Diyagramı

Diyagram temel sınıfları ve ilişkilerini gösterir. Menüden gelen istekleri servisler işler. Grup, üye, etkinlik, oylama ve katılım kimliklerini ilgili servisler `VeriYonetimi.yeniIdUret()` ile üretir.

```mermaid
classDiagram
    class Kimlikli {
        <<interface>>
        +getId() String
        +kimligiEslesir(String) boolean
        +kimlikHashKodu() int
    }
    class Depo~T~ {
        <<interface>>
        +idIleBul(String) T
        +tumunuGetir() List~T~
        +boyut() int
        +filtrele(Predicate) List~T~
    }
    Kimlikli <|.. Kullanici
    Kimlikli <|.. Etkinlik
    Kimlikli <|.. ArkadasGrubu
    Kimlikli <|.. KatilimKaydi
    Kimlikli <|.. Oylama
    Depo~T~ <|.. EtkinlikDeposu
    class Kullanici {
        <<abstract>>
        -final String id
        -String adSoyad
        -String eposta
        -String telefon
        -boolean aktif
        +getRolAdi()* String
        +yetkiOzetiOlustur()* String
        +temelBilgiGetir() String
        #iletisimBilgisiGecerliMi() boolean
    }

    class GrupUyesi {
        -String grupId
        -String parolaKaydi
        -String konumTercihi
        -Set~EtkinlikKategorisi~ ilgiAlanlari
        -Double maksButce
        -Set~DayOfWeek~ musaitGunler
        -LocalTime musaitBaslangic
        -LocalTime musaitBitis
        +tercihGirildiMi() boolean
        +ilgiAlaniEkle(EtkinlikKategorisi)
        +ilgiAlaniEkle(Set~EtkinlikKategorisi~)
    }

    class GrupYoneticisi {
        -LocalDate yoneticiAtamaTarihi
        -boolean uyeYonetimYetkisi
        -boolean etkinlikOlusturmaYetkisi
        -String yoneticiNotu
    }

    class StandartUye {
        -LocalDate katilimTarihi
        -boolean hatirlatmaIstiyorMu
        -String kisaNot
        -char bildirimTercihi
    }

    Comparable~GrupUyesi~ <|.. GrupUyesi
    Kullanici <|-- GrupUyesi
    GrupUyesi <|-- GrupYoneticisi
    GrupUyesi <|-- StandartUye

    class Hatirlatilabilir {
        <<interface>>
        +hatirlatmaZamaniGeldiMi(LocalDateTime) boolean
        +hatirlatmaMesajiOlustur() String
        +hatirlatildiOlarakIsaretle()
    }

    class Oylanabilir {
        <<interface>>
        +oylamayiBaslat()
        +oyKullan(String, String)
        +oySonuclariniGoster() String
    }

    class Comparable~Etkinlik~ {
        <<interface>>
        +compareTo(Etkinlik) int
    }

    class Etkinlik {
        <<abstract>>
        -final String id
        -String ad
        -EtkinlikKategorisi kategori
        -LocalDateTime baslangicZamani
        -LocalDateTime bitisZamani
        -double kisiBasiMaliyet
        -String konum
        -byte kontenjan
        -EtkinlikDurumu durum
        -final boolean sablonMu
        -String grupId
        -String aciklama
        -volatile boolean hatirlatildi
        +etkinlikTuruAdi()* String
        +ozelDetayOzeti()* String
        +planlanmisKopyaOlustur(...)* Etkinlik
    }

    class AcikHavaEtkinligi
    class PiknikEtkinligi
    class KapaliMekanEtkinligi
    class SinemaEtkinligi
    class Oylama

    Comparable~Etkinlik~ <|.. Etkinlik
    Hatirlatilabilir <|.. Etkinlik
    Etkinlik <|-- AcikHavaEtkinligi
    AcikHavaEtkinligi <|-- PiknikEtkinligi
    Etkinlik <|-- KapaliMekanEtkinligi
    KapaliMekanEtkinligi <|-- SinemaEtkinligi
    Oylanabilir <|.. Oylama
    ArkadasGrubu "1" o-- "*" GrupUyesi
    GrupService --> ArkadasGrubu
    EtkinlikService --> OneriService
    OneriService --> GrupService
    OneriService --> OneriSonucu
    OneriSonucu --> Etkinlik
    OylamaService --> Oylama
    KatilimService --> KatilimKaydi
    MeydanOkumaService --> HaftalikMeydanOkuma
    HatirlatmaService ..> Hatirlatilabilir
    VeriYonetimi *-- EtkinlikDeposu
    VeriYonetimi *-- EtkinlikDosyasi
    EtkinlikDosyasi --> EtkinlikDeposu
    VeriYonetimi *-- GrupDeposu
    GrupDeposu o-- ArkadasGrubu
    VeriYonetimi *-- UyeDeposu
    UyeDeposu --> GrupDeposu
    VeriYonetimi *-- OylamaDeposu
    OylamaDeposu o-- Oylama
    VeriYonetimi *-- KatilimDeposu
    KatilimDeposu o-- KatilimKaydi
    VeriYonetimi ..> TopluKayit
    EtkinlikDeposu o-- Etkinlik
    VeriYonetimi ..> DosyaIslemleri
    GrupService --> VeriYonetimi
    EtkinlikService --> VeriYonetimi
    OneriService --> VeriYonetimi
    KatilimService --> VeriYonetimi
    OylamaService --> VeriYonetimi
    HatirlatmaService --> VeriYonetimi
    MeydanOkumaService --> VeriYonetimi
```

---

## 2. Gereksinim karşılama tablosu

24 Aralık 2026 · BMT-209 · 2026–2027 Güz

Teknik ölçütler için Ö. Ayberk Şencan'ın *Minimum Gereksinimler, Puanlama ve Raporlama Kuralları* belgesinin 1–12. bölümleri esas alındı. Sunum ve teslimde ayrı *Dönem Projesi Teslim ve Sunum Kılavuzu* esas alındı. Bölüm 14 puanları ölçüt ağırlığıdır. Not tahmini yapılmadı.

JDK 17 ile `mvn -o test` çalıştırıldı. 74 test geçti, 0 başarısız, 0 hata, 0 atlanan. T01–T74 kodları aşağıdaki JUnit dizinine karşılık gelir. K, kaynak kod incelemesini, J ise JDK derleyici ağacında açıklama taramasını gösterir. Kod yapıları için K veya J doğrudan kanıttır. Yanındaki test ilgili davranışı kapsar. Sınıf adları aynı isimli .java dosyasını belirtir.

| Bölüm | Zorunlu madde | Uygulama ve çalışan karşılık | Sonuç ve kanıt |
|---|---|---|---|
| 1.1 | En az 12 tür ve bir giriş noktası | 56 ana kaynak dosyasında 48 üst düzey sınıf, 4 arayüz ve 4 enum bulunur. 1.3 satırındaki sayım ayrıca test sınıfını ve adlandırılmış iç türleri kapsar. Main.main() verileri ve servisleri başlatır. | Geçti · K, T31, T32 |
| 1.1 | 2 soyut sınıf ve iki ailede 4 alt sınıf | Kullanici ve Etkinlik altında 3 kullanıcı ve 4 etkinlik alt sınıfı. GrupService.uyeEkle(), EtkinlikMenu.yeniEtkinlikOlustur(). | Geçti · T17, T30, T32 |
| 1.1 | En az 2 arayüz, 2 yardımcı ve 2 özel hata | Kimlikli, Depo, Hatirlatilabilir, Oylanabilir. DosyaIslemleri, GirdiYardimcisi, KoleksiyonAraclari ve TarihIslemleri. Dört özel hata §9'da. | Geçti · K, T12, T13, T18, T29 |
| 1.1 | Generic sınıf ve Singleton | EtkinlikDeposu&lt;T extends Etkinlik&gt;. VeriYonetimi.getInstance(). | Geçti · T19, T20 |
| 1.2 | 4+ anlamlı paket, ana sınıf app içinde ve import kullanımı | app.Main · app.menu, model, interfaces, service, repository, util, exception. Main sınıfı servisleri import eder. | Geçti · K, T31, T32 |
| 1.2 | private ve public | Etkinlik.id özel, getId() açık. VeriYonetimi yapıcısı özel, getInstance() açık. | Geçti · K, T19, T32 |
| 1.2 | protected ve paket içi erişim gerekçesi | Etkinlik.sureDakikaHesapla() alt türlerin süre hesabını paylaşır. AcikHavaEtkinligi.ozelDetayOzeti() çağırır. EtkinlikDeposu.degistir() yalnız repository içinde çağrılır. Servis bu sayede VeriYonetimi.etkinlikGuncelle() doğrulamasını atlayamaz. | Geçti · K, T23, T28, T30 |
| 1.3 | Dosya, adlandırma ve açıklamalar | Her dış tür kendi dosyasında. Örnekler GrupService, grupOlustur, TOPLAM_HAFTA. Ana ve test kaynaklarında iç türler dahil 62 adlandırılmış tür, 656 metot ve yapıcı tarandı. Eksik Javadoc sayısı 0. | Geçti · K, J |
| 1.3 | Derleme, çalışma ve README | pom.xml Java 17. README.txt Maven ve JDK komutlarını içerir. Main.main() iki ayrı JVM'de çalıştı. | Geçti · Temiz derleme, T31 |
| 2.1 | Sekiz primitive | Etkinlik.kontenjan byte, SinemaEtkinligi.filmSuresiDakika short, MeydanOkumaService.TOPLAM_HAFTA int, HatirlatmaService.VARSAYILAN_ARALIK_MS long, OneriService.AGIRLIK_ILGI float, Etkinlik.kisiBasiMaliyet double, StandartUye.bildirimTercihi char, Kullanici.aktif boolean. | Geçti · K, T22, T23, T31 |
| 2.1 | En az üç wrapper | GrupUyesi.getMaksButce() Double, Oylama.oySayilariniHesapla() Integer, EtkinlikDosyasi.etkinlikleriYukle() Boolean, Byte ve Short dönüşümleri. | Geçti · K, T22, T31 |
| 2.2 | Toplama, çıkarma, çarpma, bölme ve mod | OneriService.etkinlikDegerlendir() ağırlıklı toplam ve bütçe oranı. GrupMenu.meydanOkumaEkrani() her 13 haftada bir ayraç için % kullanır. | Geçti · K, T06, T31 |
| 2.2 | En az dört karşılaştırma ve mantık işleci | Etkinlik.setZamanAraligi(), OneriService.zamanUygunMu() ve Oylama.oyKullan() içinde &&, mantıksal veya, !, ==, !=, &lt; ve &gt;. | Geçti · K, T08, T15 |
| 2.2 | Yedi String metodu ve içerik eşitliği | VeriYonetimi.yeniIdUret() startsWith, substring. DosyaIslemleri.temizle() trim, replace. UyeDeposu.uyeleriYukle() split, isEmpty, charAt, equalsIgnoreCase. GirdiYardimcisi.evetHayirOku() equals ve toUpperCase. null denetimleri referans kontrolüdür. | Geçti · K, T22, T31 |
| 2.2 | Örtük ve açık tür dönüşümü | OneriService.etkinlikDegerlendir() içinde ilgiEslesen * 100.0 ifadesinde int double'a genişler. Math.round sonucu (int) ile daralır. Menü kontenjanı (byte) yapar. | Geçti · K, T06, T31 |
| 2.3 | Scanner ve hatalı girişten dönüş | Main.main(), GirdiYardimcisi.tamSayiOku(), tarihSaatOku(). abc, 99 ve 31 Şubat reddedildi, sonraki geçerli değerlerle işlem sürdü. | Geçti · T30, T31, T34 |
| 3 | Parametreli ve değer döndüren metotlar, ortak işlevler | GrupService.uyeBul(grupId, uyeId) ve KoleksiyonAraclari.filtrele() çağıranlarla ortak arama ve filtreleme davranışı paylaşır. | Geçti · T01, T03, T10 |
| 3 | for, while, do-while ve for-each | MeydanOkumaService.tumGruplarMatrisiOlustur(), GirdiYardimcisi.tamSayiOku(), MenuYonetimi.baslat(), HatirlatmaService.hatirlatmalariTopla(). | Geçti · K, T11, T23, T31 |
| 3 | break, continue, if-else, switch ve üçlü işleç | MenuYonetimi.baslat() 13 seçenek ve 0 çıkışıyla switch kullanır. GirisMenu.hesapDegistir() break ile döngüden çıkar. etkinlikSiralamaEkrani() if-else zinciri, meydanOkumaEkrani() ?:, HatirlatmaService.hatirlatmalariTopla() continue kullanır. | Geçti · K, T23, T31 |
| 3 | Döngüyle tek ve çok boyutlu dizi | MeydanOkumaService.tamamlananSayisi() boolean[] üzerinde sayım yapar. tumGruplarMatrisiOlustur() boolean[][] üzerinde grup ve hafta döngüleri kullanır. | Geçti · T11, T22, T31 |
| 4 | Özel alan ve varlık başına 4+ alan | 14 varlık sınıfının her birinde en az dört örnek alanı var. Enum sabitleri, arayüzler ve yardımcı sınıflar varlık sayımına dahil edilmedi. Alan erişimleri yansıma ile denetlendi. | Geçti · T32 |
| 4 | Getter, setter ve istisnaları | Etkinlik.getAd()/setAd(), GrupUyesi.getMaksButce()/setMaksButce(). Kimlikler, sabitler, haftalık öneriler ve sonuç alanları final. Zamanlar setZamanAraligi ve setMusaitSaatAraligi ile çift halinde atanır. Oy ve üyelikler toplu setter yerine oyKullan, adayEkle, uyeEkle, uyeSil ile korunur. Depo kopyaları ve özel servis bağımlılıkları için dışarıdan değişim açılmaz. | Geçti · K, T14, T19, T21, T26 |
| 4 | İki sınıfta aşırı yüklenmiş yapıcı ve this(...) | GrupUyesi üç yapıcı, Oylama ve KatilimKaydi ikişer yapıcı sunar. Kısa biçimler tam yapıcıya yönlendirir. | Geçti · K, T03, T08, T22 |
| 4 | Beş setter içinde null, aralık ve özel hata | Kullanici.setAdSoyad() 2–120, ArkadasGrubu.setGrupAdi() 2–120, Oylama.setBaslik() 2–150, Etkinlik.setAd() 2–150 ve setKonum() 1–250 karakter. GecersizAlanException fırlatılır. | Geçti · T29, 15 ret kontrolü |
| 4 | Tüm model sınıflarında toString | 14 varlıkta doğrudan toString() tanımı var. GrupYoneticisi ve PiknikEtkinligi üst sınıf davranışını kullanır. | Geçti · T31, T32 |
| 4 | equals, hashCode ve HashSet | Kullanici.equals()/hashCode() harf farkı gözetmeyen kimlik kullanır. ArkadasGrubu.uyeEkle() LinkedHashSet kullanır. Testte doğrudan HashSet iki rolü aynı kimlikte tek kayıt sayar. | Geçti · T03, T17 |
| 5 | İki sınıfta static alan ve en az iki static metot | VeriYonetimi.toplamKayitSayisi, TarihIslemleri.TARIH_FORMATI. VeriYonetimi.getToplamKayitSayisi(), TarihIslemleri.gunEkle(), gunCoz(). | Geçti · K, T19, T31 |
| 5 | static blok, iki final alan ve iki static final sabit | VeriYonetimi static bloğu başlığı, sloganı ve sayacı hazırlar. Kullanici.id ve Etkinlik.id yapıcıda atanır. MeydanOkumaService.TOPLAM_HAFTA ve Etkinlik.HATIRLATMA_ESIK_SAAT sabittir. | Geçti · K, T19, T23 |
| 5 | final gerekçesi, Singleton, this | VeriYonetimi final ve yapıcısı private. TekOrnek.INSTANCE ilk erişimde oluşturulur. getInstance() aynı nesneyi döndürür. final getId() alt türlerin kimlik kuralını bozmasını önler. this.id = id.trim() alanı parametreden ayırır. | Geçti · K, T17, T19 |
| 6.1 | İki ayrı kalıtım zinciri ve üç seviye | Kullanici → GrupUyesi → GrupYoneticisi veya StandartUye. Etkinlik → AcikHavaEtkinligi → PiknikEtkinligi ve Etkinlik → KapaliMekanEtkinligi → SinemaEtkinligi. | Geçti · K, T17, T30, T31 |
| 6.1 | super yapıcısı ve genişletilmiş üst davranış | GrupYoneticisi ve PiknikEtkinligi tam yapıcıları super(...) çağırır. yetkiOzetiOlustur() ve ozelDetayOzeti() üst davranışı genişletir. | Geçti · K, T30, T31 |
| 6.2 | Soyut sınıf başına en az iki soyut ve iki somut metot | Kullanici soyut getRolAdi, yetkiOzetiOlustur ve somut temelBilgiGetir, getId. Etkinlik soyut etkinlikTuruAdi, ozelDetayOzeti, planlanmisKopyaOlustur ve somut compareTo, hatirlatmaZamaniGeldiMi. | Geçti · K, T32 |
| 6.3 | En az iki arayüz ve her birinde en az üç metot | Kimlikli 3, Depo 4, Hatirlatilabilir 3, Oylanabilir 3. Kimlikli.kimligiEslesir() depo aramasında çağrılır. | Geçti · K, T18, T20, T32 |
| 6.3 | Aynı sınıfta extends ve implements, çoklu arayüz, arayüz referansları | GrupUyesi extends Kullanici implements Comparable&lt;GrupUyesi&gt;. Etkinlik üç, Oylama iki arayüz uygular. OylamaService.oyKullan() Oylanabilir, HatirlatmaService.hatirlatmalariTopla() Hatirlatilabilir referansı kullanır. | Geçti · K, T18, T23, T30 |
| 6.4 | En az beş @Override ve üç overload | Örnek override metotları getRolAdi, yetkiOzetiOlustur, etkinlikTuruAdi, ozelDetayOzeti, planlanmisKopyaOlustur. Overload örnekleri GrupUyesi.ilgiAlaniEkle, GrupService.uyeEkle, OylamaService.oylamaOlustur. | Geçti · K, T03, T22, T30 |
| 6.4 | Dinamik bağlama, ortak koleksiyon ve güvenli dönüşüm | UyeMenu.uyeleriListele() List&lt;GrupUyesi&gt; içinde iki alt türde getRolAdi() çağırır. UyeDeposu üye kaydını yazarken instanceof sonrasında alt türe dönüştürür. | Geçti · T17, T30, T31 |
| 6.5 | İç veya anonim sınıf | HatirlatmaService.HatirlatmaThread iç sınıf kullanır. | Geçti · T10, T23 |
| 7 | En az üç koleksiyon ve arayüz türüyle referans | EtkinlikDeposu.kayitlar List/ArrayList, GrupDeposu.gruplar Map/TreeMap, KatilimDeposu.katilimKayitlari List/LinkedList, GrupUyesi.ilgiAlanlari Set/HashSet, OneriService.uyumHaritasiHesapla() HashMap. | Geçti · K, T03, T11, T15 |
| 7 | Ekleme, silme, güncelleme, arama, sıralama | EtkinlikDeposu.ekle() add, sil() removeIf, degistir() indexOf ve set, GrupDeposu.sil() remove, KoleksiyonAraclari.dogalSirala() Collections.sort. | Geçti · T01, T10, T20, T28, T31 |
| 7 | İç içe koleksiyon ve Map dolaşımı | GrupDeposu.getGrupUyeleriMap() Map&lt;String, List&lt;GrupUyesi&gt;&gt; üretir. UyeDeposu.uyeleriKaydet() entrySet(), GrupService.yeniGrupIdUret() keySet() kullanır. | Geçti · K, T19, T22 |
| 8.1 | Generic sınıf ve sınırlı parametre | EtkinlikDeposu&lt;T extends Etkinlik&gt; ve Depo&lt;T extends Kimlikli&gt;. Piknik alt türünden depo kuruldu. | Geçti · T20 |
| 8.1 | İki generic metot ve wildcard | KoleksiyonAraclari.filtrele(), dogalSirala(), ortalama(List&lt;? extends Number&gt;). Depo.filtrele(Predicate&lt;? super T&gt;). | Geçti · T10, T20, T30 |
| 8.2 | Comparable ve doğal sıralama | Etkinlik.compareTo() tarih ve kimlik kullanır. KoleksiyonAraclari.dogalSirala() Collections.sort çağırır. | Geçti · T10, T31 |
| 8.2 | İki Comparator ve menü seçimi | KoleksiyonAraclari.ButceComparator, UyumComparator ve Comparator.comparing ile ad sıralaması. EtkinlikMenu.etkinlikSiralamaEkrani() seçenek 1–4. | Geçti · T10, T15, T31 |
| 9 | En az beş try-catch ve üç hata türü | GirdiYardimcisi.tamSayiOku ve ondalikliOku NumberFormatException, tarihSaatOku DateTimeParseException, DosyaIslemleri.satirlariYaz IOException yakalar. | Geçti · K, T12, T13, T31 |
| 9 | Checked ve unchecked özel hata | OylamaException checked, GecersizButceException, GecersizAlanException ve VeriKayitException unchecked. Oy tekrarı, negatif bütçe, geçersiz metin ve yazma hatası sınandı. | Geçti · T08, T12, T13, T29 |
| 9 | throws, finally, try-with-resources | OylamaService.oyKullan() throws OylamaException. Main.main() finally ile thread durdurur. DosyaIslemleri.satirlariYaz() yazıcıyı kapatıp geçici dosyayı temizler. | Geçti · K, T13, T23, T31 |
| 9 | İki yerde ayrı catch blokları, özelden genele | DosyaIslemleri.bufferedReaderIleOku ve scannerIleOku önce FileNotFoundException, sonra IOException, ardından SecurityException yakalar. Sıra derlemeyle kontrol edildi. T25 okuma hatasını sınar, tüm işletim sistemi hatalarını tetiklemez. | Geçti · K, T25 |
| 10 | Arka plan görevi ve iki thread oluşturma biçimi | HatirlatmaThread extends Thread ile 15 saniyelik tarama. OyKullanmaGorevi implements Runnable ve iki Thread nesnesi. | Geçti · T09, T23, T31 |
| 10 | Paylaşılan veri ve synchronized gerekçesi | Oylama.oyKullan() aynı kilit altında containsKey ve put yapar. Aksi halde iki görev aynı üyeyi eşzamanlı kabul edip bir oyu ezebilir. Bir başarılı işlem ve tek kalıcı oy doğrulandı. | Geçti · T09, T24 |
| 10 | join, sleep ve InterruptedException | HatirlatmaThread.run() uyur, durdur() keser, guvenliDurdur() join ile bekler. OylamaService.eszamanliOyTestiCalistir() iki görevi join ile bekler. | Geçti · K, T09, T23 |
| 11.1 | İki tarih türü, biçimlendirme, karşılaştırma ve hesap | TarihIslemleri LocalDate, LocalDateTime, DateTimeFormatter kullanır. tarihFormatla(), gunEkle() ile pozitif veya negatif gün sayısı, Etkinlik.setZamanAraligi() isAfter. | Geçti · T10, T15, T30, T31 |
| 11.2 | İki veya daha fazla dosya tekniği ve okuma kontrolü | DosyaIslemleri.scannerIleOku() Scanner(File, kodlama) ve hasNextLine, bufferedReaderIleOku() BufferedReader/FileReader ve null kontrolü, satirlariYaz() BufferedWriter/FileWriter. | Geçti · K, T22, T25, T31, T33 |
| 11.2 | Açılışta okuma, değişiklikleri saklama ve göreli yollar | Main.main() → VeriYonetimi.verileriYukle(). Modül kayıtları ve çıkışta tumVerileriKaydet(). DosyaIslemleri.yolOlustur() File.separator ile data dizinine ulaşır. İkinci açılışta altı dosya aynı kaldı. | Geçti · T22, T27, T31 |
| 12 | En az sekiz menü maddesi, döngü, seçim, yanlış giriş ve çıkış | MenuYonetimi.baslat() do-while içinde 1–13 seçimlerini app.menu paketindeki sekiz menü sınıfına yönlendirir. Hatalı seçimde tekrar sorar. 0 ile kaydedip çıkar. Kaynak senaryo src/test/resources/konsol-senaryosu.txt. | Geçti · T31 |

### Erişim düzeylerinin seçimi (§1.2)

**protected** aynı paket içinden erişime ve diğer paketlerdeki alt sınıfların Java'nın kalıtım kurallarına uygun erişimine izin verir. `Etkinlik` ve `Kullanici` soyut sınıflarının yapıcıları bu nedenle `protected` tanımlandı. Alt sınıflar `super(...)` ile ortak kimlik, tarih ve iletişim doğrulamalarını kullanabilir. Bu yapıcılar uygulamanın dışarıya açtığı nesne oluşturma işlemleri arasında yer almaz.

`Etkinlik.sureDakikaHesapla()` başlangıç ve bitiş alanlarını özel tutarken alt türlerin aynı hesaplamayı paylaşmasını sağlar. `AcikHavaEtkinligi.ozelDetayOzeti()` bu süreyi gösterir. T30 iki saatlik piknikte 120 dakikayı doğrular. `Kullanici.iletisimBilgisiGecerliMi()` de rol sınıflarının e-posta biçimi kontrolünü paylaşabilmesi için aynı erişim düzeyindedir.

**Package-private (paket içi)** erişimde metot bildiriminde erişim anahtar sözcüğü bulunmaz. Başka paketteki alt sınıflar da bu metodu çağıramaz.

- `model` paketinde `ArkadasGrubu.uyeEkle()`, üyelik denetiminden sonra `GrupUyesi.setGrupId()` çağırır. Menü ve servisler üyeyi gruba eklemeden yalnız kimliğini değiştiremez.
- `app.menu` paketinde `OneriMenu`, oylama açmak için `OylamaMenu.oylamaAc()` ve plan oluşturmak için `EtkinlikMenu.sablondanEtkinlikPlanla()` yöntemlerini kullanır.
- `repository` paketinde `EtkinlikDeposu.degistir()`, listedeki kaydı aynı konumda değiştirir ve eski kaydı döndürür. `VeriYonetimi.etkinlikGuncelle()` önce grup, tür ve kontenjanı denetler. Yazma başarısız olursa eski kaydı geri koyar. Servislerin depo üzerinden bu denetimleri atlamaması için değiştirme işlemi paket içinde tutulur. `synchronized` aynı anda erişimi düzenler ve erişim düzeyini değiştirmez.

### Okuma güvenliği ve kod düzeni (§1.3, §2.3, §11.2)

`DosyaIslemleri.scannerIleOku()` her `nextLine()` çağrısından önce `hasNextLine()` denetler. Satırın içinde adlar boşluk içerebilir ve bazı sütunlar boş olabilir. Bu yüzden bir kayıt tam satır olarak okunur. Sayısal alanlar sütunlara ayrıldıktan sonra dönüştürülür. `hasNextInt()` ve `hasNextDouble()` doğrudan sayısal belirteç okuyan akışlara uygundur. `bufferedReaderIleOku()` ise `readLine()` null döndürdüğünde durur. İki okuyucu da boş satırları ve yorumları `kayitSatiriEkle()` ile atlar.

`GirdiYardimcisi.metinOku()` boş satır ile giriş akışının sonunu ayırır. Akış bittiyse yeni satır okumaz. `Main.main()` bu durumu `EOFException` ile karşılar ve `finally` içinde hatırlatma görevini durdurur. T33 dosya sonunu, T34 ise menü ve yarım kalan form girişlerini denetler.

JDK 17 derleyici ağacında sınıf adları için PascalCase, metot ve değişken adları için camelCase, uygulama sabitleri ve enum değerleri için BÜYÜK_HARF denetlendi. Java nesne serileştirmesinin özel alan adı `serialVersionUID` dört hata sınıfında aynen korundu. 62 adlandırılmış tür ve 656 metot veya yapıcıda Javadoc bulundu. Bu tarama yorumların varlığını ölçer.


### Yönetici izinleri

Grup oluştururken kurucu, üye eklerken yeni üye en az 10 karakterlik parolasını girer. Kurucunun oturumu otomatik açılır. Üye eklemek oturumu değiştirmez. Menü 13 ile üye kimliğini ve parolanızı girin. Kimliği boş bırakırsanız oturum kapanır. Hatalı parolada aynı hesap için yeniden deneyin veya Enter ile menüye dönün. Parola Scanner ile okunur ve yazarken ekranda görünür. Sunumda örnek parola kullanın. Parolalar ayrı tuzlarla PBKDF2-HMAC-SHA256 kullanılarak saklanır.

Eski parolasız hesaplara uygulama üzerinden ilk parola atanamaz. Veri dizinine erişimi ve yedekleri koruyun. Aynı bilgisayar hesabını kullanan kişilere karşı dosya erişimi yalıtılmaz. Listeleme ve bildirimler ortak konsoldadır.

Üye işlemleri için ilgili grubun aktif yöneticisinin üye yönetim izni, plan değişiklikleri için etkinlik izni gerekir. Grubu yalnızca birincil yönetici silebilir. Grup yöneticileri oylamayı açıp kapatır ve haftaları günceller. Tercih, oy ve katılım yalnızca oturum sahibine aittir. Grup varsa ortak planları etkinlik izni olan yöneticiler yönetebilir. Grup yoksa ortak plan oluşturulabilir.

Menü 6 en az iki uygun plan arasından oylama açmaya imkân verir. Menü 7 de aynı tarih, grup, kontenjan, zaman ve bütçe kurallarını uygular. Tercih yoksa uygun planlar kullanılabilir. İlgi ve konum sıralamayı etkiler. Sonuçlandırmada eşit liderlerden yalnızca uygun olanlar kalır. Hiçbiri uygun değilse kazanan seçilmez.

### Oylamada bütçe

Öneriler, uyum sıralaması ve oylama adayları yalnızca aktif üyelerin sayısına ve tercihlerine göre hesaplanır. Üye yeniden etkinleştirildiğinde kayıtlı tercihleri tekrar dikkate alınır.

E-posta ve telefon isteğe bağlıdır. Güncellemede boş bırakılan alan korunur. Hatalı alan tekrar sorulur. Türkiye cep ve sabit hat numaraları 05321234567 biçiminde saklanır. +90 (532) 123 45 67 ve 0212 123 45 67 gibi girişler kabul edilir. Yalnızca biçim kontrol edilir. Eski kayıtlardaki geçersiz iletişim alanları boş bırakılır ve özgün members.txt dosyası .bak olarak yedeklenir.

Öneri ve oylamada kişi başı sınır, aktif üyelerin bildirdiği en düşük bütçedir. Bütçe yoksa sınır uygulanmaz. Sınıra eşit maliyet kabul edilir. Aday listesi, oylama açılışı, oy kullanımı ve ilk kazanan seçimi güncel sınırı kullanır. Tek lider sınırı aşarsa oylama kazanan seçilmeden kapanır.

### Hatırlatma tercihleri

3. menüde standart üye için K rutin konsol hatırlatmalarını açar, 0 kapatır. S yalnız kritik bildirimlere ayrılmıştır. Yaklaşan planlar rutin sayılır. Boş giriş tercihi korur. Aktif yöneticiler varsayılan alıcıdır. Katılmayanlar hariç tutulur. Grup planları kendi grubuna, ortak planlar tüm uygun üyelere yöneliktir. Üye yoksa ortak plan için genel uyarı verilir. Etkinlik başına tek mesaj alıcı adlarıyla ortak konsolda görünür.

### Test kanıtları

Test dosyası `src/test/java/com/hadibiplan/HadiBiPlanTest.java`. Tek testi tekrarlamak için `mvn "-Dtest=HadiBiPlanTest#onIkiMenuVeIkinciAcilis" test` komutundaki metot adını değiştirin. T31 iki JVM başlatır. Menü 12 geçici oylama kullanır. T24 ise servis üzerinden diske yazılan oy sayısını kontrol eder.

| Kod | JUnit metodu | Denetlenen davranış | Sonuç |
|---|---|---|---|
| T01 | `gruplarArasiKayitVeIliskiliSilmeEngellenir()` | Yabancı grup kayıtlarını ve bağlı etkinliğin silinmesini engeller | Geçti |
| T02 | `genelOneriKontenjaniDikkateAlir()` | Dokuz üyeli gruba sekiz kişilik şablon sunulmadığını sınar | Geçti |
| T03 | `grupVeUyeYonetimiCalismali()` | Üye ekleme, tekrar denetimi ve silmeyi sınar | Geçti |
| T04 | `varsayilanDortOneriTekrarlanmamaliVeHatirlatmaUretmemeli()` | İki yüklemede dört şablonun korunduğunu ve bildirim üretmediğini sınar | Geçti |
| T05 | `sablondanPlanliEtkinlikOlusturulabilmeli()` | Şablonun yerinde kaldığını ve yeni planın yalnızca bir kez bildirildiğini doğrular | Geçti |
| T06 | `akilliOneriButceVeMusaitlikFiltresiUygulanmali()` | Bütçe ve zaman süzgeçleriyle piknik seçimini sınar | Geçti |
| T07 | `eslesenEtkinlikYoksaButceyiAsmayanGenelAlternatifDonmeli()` | Sıfır bütçede ücretsiz kampüs önerisini doğrular | Geçti |
| T08 | `oylamaTekrarliOyEngeliVeEsitlikCalismali()` | İkinci oy reddini ve iki farklı oyla eşitliği sınar | Geçti |
| T09 | `eszamanliOyKullanmaTekOyKaydetmeli()` | Yarışan görevlerden yalnız birinin başarılı olduğunu doğrular | Geçti |
| T10 | `siralamaVeGecmisTasimaCalismali()` | Tarih, ad, maliyet sırasını ve geçmişe taşımayı sınar | Geçti |
| T11 | `elliIkiHaftaVeKalicilikCalismali()` | Hafta ve katılım bilgilerinin tekrar yüklendiğini doğrular | Geçti |
| T12 | `hataliGirdiVeBozukDosyaSatirlariYonetilmeli()` | Geçersiz bütçe, tarih ve eksik sütun davranışını sınar | Geçti |
| T13 | `yazmaHatasiBildirilmeli()` | Yazma hatasında özgün nedenin korunduğunu doğrular | Geçti |
| T14 | `haftalarVeUyelerDisaridanDegistirilemez()` | Hafta dizisinin ve üye kümesinin dışarıdan bozulmasını sınar | Geçti |
| T15 | `uyumSiralamasiVeGeceYarisiKontrolu()` | Gece yarısını aşan planın elenmesini ve uyum sırasını sınar | Geçti |
| T16 | `ortakEtkinlikteKontenjanVeGrupSilme()` | Kontenjan sınırını ve grup silinince ortak planın korunmasını doğrular | Geçti |
| T17 | `kimlikVeKalitimSozlesmesi()` | Farklı rollerde aynı kimliğin eşit sayıldığını doğrular | Geçti |
| T18 | `arayuzlerUzerindenIslemYapilabilir()` | Kimlik ve bildirim arayüzlerini aynı nesnede sınar | Geçti |
| T19 | `singletonVeDepoKopyalari()` | Tek örnek ve koleksiyon kopyalarının bağımsızlığını denetler | Geçti |
| T20 | `generikDepoAltTurVeTekrarKontrolu()` | Alt türlerle oluşturulan depoda yinelenen kimliği sınar | Geçti |
| T21 | `adayVeOyKimliklerindeHarfFarkiTekrarOlusturmaz()` | Büyük ve küçük harfle aynı aday ve üyenin tekrarını denetler | Geçti |
| T22 | `planOylamaKatilimVeYilSonuYenidenAcilistaKorunur()` | Altı dosyadaki ilişkileri ve son haftayı yeniden yükleyerek doğrular | Geçti |
| T23 | `gercekHatirlatmaThreadiTekMesajVeYenidenPlanlama()` | Gerçek iş parçacığında bildirim, kapanış ve yeniden planlamayı sınar | Geçti |
| T24 | `eszamanliGercekOyTekKayitBirakir()` | İki eşzamanlı istekten tek oyun diske ulaştığını doğrular | Geçti |
| T25 | `okumaHatasindaBellekKorunur()` | Okuma hatasının mevcut grubu bellekten silmediğini doğrular | Geçti |
| T26 | `yoneticiDevriVeGecersizTercih()` | Geçersiz tercih sonrası rol devrinin kalıcı olduğunu sınar | Geçti |
| T27 | `hataliSatirUzerineYazilmadanOnceYedeklenir()` | Bozuk içeriğin yedek dosyada kaldığını doğrular | Geçti |
| T28 | `iptalEdilenEtkinlikSecilemezVeKatilimAlamaz()` | İptal edilen adayın seçilemediğini ve katılıma kapandığını doğrular | Geçti |
| T29 | `besSetterBosVeSinirDisiMetinleriReddeder()` | Beş alanda null, boş ve aşırı uzun girdileri sınar | Geçti |
| T30 | `turlerArayuzlerVeSayisalOrtalama()` | Üye sırasını, süreyi, farklı sayı tiplerini ve geçersiz tarihi sınar | Geçti |
| T31 | `onIkiMenuVeIkinciAcilis()` | Boş klasörde 13 menü, hatalı giriş, çıkış ve altı dosyanın ikinci açılışta birebir korunması | Geçti |
| T32 | `yapiVeKapsullemeKurallari()` | Paketler, varlık alanları, erişim, soyut metotlar, arayüzler ve toString taraması | Geçti |
| T33 | `dosyaSonuVeBosSatirlar()` | İki okuyucuyla boş dosya, yorumlar, boş alanlar ve satır sonu olmayan son kayıt | Geçti |
| T34 | `konsolGirdisiBitinceGuvenliKapanir()` | Boş giriş, sayı hatasından sonra kapanış ve yarım grup formunda güvenli sonlandırma | Geçti |
| T35 | uyeYonetimIzniKapaliykenKayitDegismez() | Üye yönetimi kapalıyken kayıtlar korunur | Geçti |
| T36 | etkinlikIzniKapaliykenIkiYolDaEngellenir() | Doğrudan ve şablondan oluşturma engellenir | Geçti |
| T37 | gecersizYoneticiIkiIslemiDeEngeller() | Geçersiz yöneticiyle iki işlem de reddedilir | Geçti |
| T38 | butceDisiAdayOylamayaGiremez() | Ortak plan, en düşük bütçe, sınır eşitliği ve doğrudan kimlik kontrolü | Geçti |
| T39 | oylamaSirasindaButceDuserseOyVeSecimEngellenir() | Sıfır bütçe, ücretsiz plan ve eski oyla seçim kontrolü | Geçti |
| T40 | konumTercihiSiralamayiDegistirir() | Türkçe konum eşleşmesi ve sıralama | Geçti |
| T41 | eksikTercihlerPuaniDusurmez() | Kısmi eşleşme ve ağırlık hesabı | Geçti |
| T42 | konumKaydiGeriyeUyumludur() | Eski kayıt, yeniden açılış ve silme | Geçti |
| T43 | hatirlatmaAlicilariTerciheGoreSuzulur() | Grup, aktiflik ve kaydedilmiş tercihler | Geçti |
| T44 | alicisizPlanTercihAcilincaBildirilir() | Katılmayanlar ve yeniden açılan tercih | Geçti |
| T45 | kesilenTopluKayitGeriAlinir() | Kesinti sonrasında altı dosya geri geldi | Geçti |
| T46 | oylamaOneriFiltreleriniUygular() | Saat ve kapasiteyle elenen kimlikler reddedildi | Geçti |
| T47 | oturumKimligiVeRolDogrulanir() | Hatalı parola, rol ve başkası adına işlem reddedildi | Geçti |
| T48 | eskiHesapVeGrupSiniriKorunur() | İlk parola, yeniden açılış ve grup sınırı | Geçti |
| T49 | ikinciUygulamaVeriDizininiAcamaz() | İkinci JVM engellendi | Geçti |
| T50 | topluKayitYazmaHatasindaGeriAlinir() | Yazma hatasında disk ve bellek geri alındı | Geçti |
| T51 | esitlikteGuncelUygunlukDogrulanir() | Eşitlikte uygun lider seçildi | Geçti |
| T52 | yanlisParolaSonrasiTekrarVeIptal() | Yanlış paroladan sonra tekrar giriş ve iptal | Geçti |
| T53 | gecersizEpostaUyeBilgileriniKismenDegistirmez() | Geçersiz e-postada eski bilgilerin korunması | Geçti |
| T54 | gecerliUyeGuncellemesiBosAlanlariKorur() | Boş bırakılan alanların korunması | Geçti |
| T55 | basarisizOyVeSonuclandirmaGeriAlinir() | Oylama oluşturma, oy verme, değiştirme ve sonuçlandırma hataları | Geçti |
| T56 | katilimVeHaftaYazmaHatasindaGeriAlinir() | Katılım ve haftalık ilerlemenin geri alınması | Geçti |
| T57 | grupUyeVeTercihlerYazmaHatasindaKorunur() | Grup, üye, oturum ve tercihlerin korunması | Geçti |
| T58 | etkinlikYazmaHatasindaKayitlarVeSiraKorunur() | Etkinliklerin ve liste sırasının korunması | Geçti |
| T59 | pasifUyePlanVeOylamaAdaylariniElemez() | Aktif üyelere göre bütçe, kontenjan ve müsaitlik kontrolü | Geçti |
| T60 | pasifUyeKisisellestirmeyiVeUyumPuaniniEtkilemez() | Pasif üyelerin tercihleri ve yeniden etkinleştirme | Geçti |
| T61 | iletisimBicimleriVeGecersizTelefonGuncellemesi() | İletişim biçimleri ve hatalı güncelleme | Geçti |
| T62 | konsoldaHataliIletisimAlaniTekrarSorulur() | Üye ekleme ve güncellemede tekrar giriş | Geçti |
| T63 | eskiGecersizIletisimUyeKaydiniSilmez() | Eski üyelerin korunması ve yedekleme | Geçti |
| T64 | kisiselAnaEkranOturumVeYanitlarlaYenilenir() | Kişisel özet, oy, katılım, hesap değişimi ve çıkış | Geçti |
| T65 | geceYarisiCakismasiEskiYanitiKorur() | Gece yarısında çakışma süresi ve önceki yanıtın korunması | Geçti |
| T66 | bitisikPlanlarSerbestSaatDegisikligiVeYenidenAcmaDenetlenir() | Bitişik saatler, plan değişikliği ve yeniden etkinleştirme | Geçti |
| T67 | cakismaKisiyeOzeldirVeIptalEdilenPlanEngellemez() | Üyeye özel kontrol ve iptal | Geçti |
| T68 | kuraYalnizcaOyAlanLiderlerArasindaCekilir() | Eşit liderler arasında kura ve oysuz kapanış | Geçti |
| T69 | gecmisBaslangicElleVeSablondanReddedilir() | Elle ve şablondan planlamada geçmiş başlangıç reddi | Geçti |
| T70 | gecmiseTasinanPlanEskiTarihiniKorur() | Geçersiz tarih değişikliğinde kayıt korunur | Geçti |
| T71 | konsoldaGecmisBaslangicVeErkenBitisTekrarSorulur() | Hatalı başlangıç ve bitiş için yeniden giriş | Geçti |
| T72 | oylamaYalnizSecilenEnErkenAdaydanOnceBiter() | Bitiş zamanı, seçilen adayların en erken başlangıcından önce olmalıdır | Geçti |
| T73 | acikOylamadakiEtkinlikBitisSaatineAlinamaz() | Açık oylama adayının başlangıcı oylama bitişine veya öncesine taşınamaz | Geçti |
| T74 | tercihListeleriEksiksizOkunur() | Hatalı kategori ve gün listeleri yeniden sorulur. Boş giriş önceki tercihleri korur. | Geçti |

### Konsol deneyi

| Girdi ve işlem | Beklenen | Gözlenen |
|---|---|---|
| Boş dizin, ardından abc, 99 ve 31 Şubat | Hatalarda tekrar sorulması | Üç uyarıdan sonra menü ve planlama sürdü |
| 1–3 ile grup, üye, güncelleme ve tercihler | Grup ve üyenin kaydı | Gezginler, Ada Kaya, 100 TL sınırı ve piknik tercihi |
| 4–6 ile kafe, piknik ve sinema planları, düzenleme ve öneri | Tarihli planlar, türe göre ayrıntı, bütçe filtresi | Yaz piknigi, 240 dk ve kişiselleştirilmiş liste. Bütçe dışı adayın elenmesi T06 ile ayrıca doğrulandı |
| 9 ve 10 ile dört sıralama ve yaklaşanlar | Tüm seçeneklerin çalışması | Akış kesilmedi. Sıralama değerleri T10 ve T15 ile sınandı |
| 7 ve 13 ile hesap değiştirme ve aynı üyeyle tekrar oy verme | İkinci oyun reddedilmesi | ETK-002 bir oyla kazandı |
| 8 ile belirsizden katılıyor durumuna geçiş | Tek kayıt | KTL-001, Geliyorum |
| 11 ve 12 | 52. haftanın işaretlenmesi ve tek oy | 1 / 52, %1,9 ve eşzamanlı testte 1 oy |
| Geçici etkinlik, üye ve grubu silme, 0 ile çıkış | Bağlı olmayan kayıtların kalkması | 1 grup, 2 üye, 4 şablon + 2 plan, 1 oylama, 1 katılım, 1 ilerleme satırı |
| İkinci JVM ile açılış, 11, 7, 8, 0 | Kayıtların korunması | Altı UTF-8 dosyanın içeriği değişmedi |

### Teknik olmayan bölümler ve teslim durumu

| Bölüm | Kanıt ve durum |
|---|---|
| 13–14 | Enum, lambda, Stream ve JUnit kullanılıyor. ExecutorService, T24 testinde kullanılıyor. İsteğe bağlı teknolojiler ve puanlama öğretim elemanının değerlendirmesine bağlı. |
| 15 | Görev dağılımı bölüm 5'te taslak. Gerçek adlar, öğrenci numaraları, aynı şube, form bildirimi ve bireysel katkı teyidi proje kaynaklarından doğrulanamadı. |
| 16 | UML, teknik eşleme ve test sonuçları burada. Bu Markdown dosyası nihai PDF rapor değildir. Kapak, içindekiler, sayfa numaraları, örnek ekranlar, kaynakça ve diğer zorunlu rapor bölümleri PDF'de tamamlanmalı. |
| 17 | README, kaynaklar ve veriler mevcut. Sunuma özel kılavuza göre iki üyenin kameraları açık, canlı gösterimli 10–15 dakikalık liste dışı YouTube videosu gerekir. ZIP'e video konmaz. PDF rapor, PDF/PPTX slayt, erişilebilir video adresi, ZIP ve Classroom teslimi bekliyor. Tam puan son tarih 28 Aralık 2026 23.59, %75 üzerinden geç teslim sonu 30 Aralık 2026 23.59. |
| 18 | Örnek konular isteğe bağlıdır. HadiBiPlan arkadaş gruplarının bütçe, zaman ve etkinlik tercihlerinin birlikte değerlendirilmesi sorununu ele alır. |

---


## 3. Öneri Uyum Formülü ve Eşzamanlılık Açıklaması

- **Akıllı Öneri Formülü:**
  İlgi %45, bütçe %30 ve konum %25 ağırlık taşır. Yalnızca belirtilen ölçütlerin ağırlıklı toplamı kullanılan ağırlıkların toplamına bölünür. Konum puanı, yer adı eşleşenlerin konum belirten üyelere oranıdır. Zaman kesin filtredir. Yalnızca zaman girilmişse uygun planlar %100 alır.
  Bütçe, müsait gün/saat ve kontenjan kesin filtre olarak uygulanır; bu koşulları ihlal eden etkinlikler uygun öneri olarak gösterilmez.
- **Neden Singleton (`VeriYonetimi`)?** Tüm servisler ve arka planda çalışan `HatirlatmaThread` aynı güncel veri havuzuna erişmeli ve dosya yazma/okuma işlemleri tek merkezden tutarlı biçimde yönetilmelidir.
- **Neden `synchronized`?** `Oylama.oyKullan()` içinde `containsKey` kontrolü ile `put` işlemi atomiktir. `synchronized` olmasaydı iki thread aynı anda `containsKey() == false` görüp (check-then-act race condition) aynı üye adına çift oy yazabilir veya önceki oyu ezebilirdi.

---

### Doğrulama ve veri kuralları

- T01–T74 sonuçları bölüm 2’de yer alır. T31, iki ayrı çalıştırmada altı veri dosyasının korunduğunu denetler.
- Zaman kesin filtredir. Uygun adayların zaman puanı 100 olur. Gün kısıtında etkinliğin kapsadığı günler kontrol edilir. Günlük saat sınırı varsa ertesi güne taşan planlar elenir.
- Genel öneriler grup büyüklüğü ve bilinen bütçeyle sınırlıdır. Şablondan grup planı oluştururken güncel maliyet ve kontenjan yeniden kontrol edilir.
- Oylama adayları gelecekteki planlanmış ortak etkinliklerden ve grubun kendi etkinliklerinden seçilir. Tercih, oy ve katılım işlemlerinde açık hesap kullanılır. Oylama, seçilen adaylar arasında en erken başlayacak etkinlikten önce kapanmalıdır. Açık oylamadaki bir etkinlik, oylama bitişine veya daha erkene alınamaz (T72–T73).
- En yüksek oyu paylaşan uygun adaylar arasından eşit olasılıkla bir kazanan seçilir. Sonuç kaydedilir ve tekrar sonuçlandırmada kura yenilenmez. Hiç oy yoksa veya uygun lider kalmamışsa kazanan seçilmez.
- Katılım onayında aynı üyenin henüz bitmemiş, planlı ve kesin katılımlı etkinlikleri kontrol edilir. Bitiş ve başlangıcın eşit olması serbesttir. Çakışmada önceki yanıt korunur. Önerilerde kişisel uyarı gösterilir. Saat değişikliği ve yeniden planlama tüm kesin katılımcılar için denetlenir.
- Kişisel ana ekran her menü dönüşünde yenilenir. Üyenin grubu, rolü, bütçesi, grup ilerlemesi, yaklaşan planları ve henüz oy vermediği, uygun adayı bulunan açık oylamalar gösterilir. Katılmayacağı planlar sayılmaz. Belirsiz veya eksik yanıtlar bekleyenlere dahildir.
- İlişkili oy veya katılım verilerini korumak için tekil silme işlemleri kısıtlanır. Grup silindiğinde gruba ait kayıtlar ve üyelerin ortak etkinliklerdeki katılımları da silinir.
Toplu kayıt başlamadan önce altı dosyanın son durumu data/onceki-kayit.zip içinde saklanır. data/.kayit-suruyor işareti varsa açılışta geri yükleme yapılır. Bu iki dosyayı kurtarma sırasında silmeyin. Toplu yazma hatasında uygulama diskten önceki durumu yükler. Tek dosya güncellemeleri önce geçici dosyaya yazılır. Yazma başarısız olursa ortak geri alma mekanizması değiştirilen nesneleri eski durumuna döndürür. Yazma sorunu giderildikten sonra başarısız işlem yeniden yapılmalıdır. data/.uygulama.lock ile ikinci uygulama engellenir. Bu düzenek uygulama kesintilerine yöneliktir. Disk arızasına karşı ayrı yedek alın.

### Modüllerin birlikte çalışması

- Menü 6 ile seçilen grubun uygun şablonları doğrudan planlamaya aktarılır. Menü 5 üzerinden düzenleme bir kopyada yapılır. Başlangıç saati değiştiğinde hatırlatma yeniden etkinleşir.
- Oylama sonucunda tek lider varsa etkinliğin hâlâ planlı ve ileri tarihli olduğu kontrol edilir. İptal edilen etkinlik yeni katılım alamaz.
- Menü 11 ilerlemeyi grup başına 52 hafta için saklar. Menü 12 geçici bir oylamada iki iş parçacığını yarıştırır ve tek başarılı işlem ile tek kayıt bekler. JUnit ayrıca gerçek servis üzerinden yarışan oyların yeniden yüklenmesini doğrular.
- Hatırlatma servisi uygulama açıkken 15 saniyede bir çalışır. Bildirimler ortak konsola yazılır. Kayıt başarısız olursa sonraki taramada yeniden denenir.
- Altı dosya bellekteki kayıtlar temizlenmeden önce okunur. Hatalı satır içeren dosyanın özgün kopyası aynı klasörde .bak uzantısıyla saklanır. Üye satırlarında eski biçim desteklenir. Yeni alanlar aktiflik, hatırlatma tercihi ve iki yönetici yetkisidir.

## 4. Kapsam Dışı Tutulan Özellikler

- Kullanıcılara kişisel puan verme: **Yok**
- Grup içi başarı sıralaması / liderlik tablosu: **Yok**
- Seçilen etkinlik için üyeler arasında görev paylaşımı: **Yok**

---

## 5. İki Öğrenci İçin Görev Dağılımı Taslağı

| Öğrenci | Sorumlu Modüller |
| --- | --- |
| Öğrenci 1 | `model/` (Kullanici ve Etkinlik hiyerarşileri, enum'lar), `interfaces/`, `exception/`, `util/TarihIslemleri`, `util/GirdiYardimcisi`, `app/Main`, `MenuYonetimi` ve `app/menu/` |
| Öğrenci 2 | `repository/` (`VeriYonetimi` Singleton, `EtkinlikDeposu<T>`), `service/` (Öneri, Oylama, Katılım, Hatırlatma Thread, 52 Hafta), `util/DosyaIslemleri`, `util/KoleksiyonAraclari`, `HadiBiPlanTest` |

---

## 6. Teslim Paketi Kontrol Listesi

ZIP adı: `BMT209_Proje_<OgrenciNo1>_<OgrenciNo2>.zip`

- [x] `src/` (tüm Java kaynak ve test dosyaları)
- [x] `data/` (6 veri dosyası; 4 varsayılan şablon içeren `events.txt`)
- [x] `pom.xml`
- [x] `README.txt` (JDK 17, Maven ve saf `javac`/`java` komutları, YouTube bağlantısı alanı)
- [x] `PROJE_DOKUMANTASYONU.md` (PDF raporuna aktarılacak gereksinim tablosu, UML ve görev dağılımı)
- [ ] `target/` ve `.class` dosyaları ZIP içine **konulmayacak**
- [ ] İki öğrencinin gerçek görevlerini ve bilgilerini rapora yazın.
- [ ] `BMT209_Proje_Raporu_<OgrenciNo1>_<OgrenciNo2>.pdf` dosyasına gereksinim ve görev dağılımı tablolarını ekleyin.
- [ ] Sunumda kullanılan PDF veya PPTX dosyasını ZIP’e ekleyin.
- [ ] 10–15 dakikalık canlı gösterimde her iki öğrenci de kamerası açık şekilde kendi bölümünü anlatsın.
- [ ] YouTube Liste Dışı bağlantısını README’ye ve raporun ilk sayfasına ekleyin. Oturum açmadan erişimi kontrol edin.
- [ ] Video dosyasını ZIP dışında tutun. Gruptan bir öğrenci arşivi Classroom’a yüklesin.
