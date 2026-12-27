
======================================================================
                              HadiBiPlan
     Arkadaş Grupları İçin Akıllı Etkinlik Planlama ve Takip Sistemi
        "Birlikte planla, birlikte keşfet, birlikte anı biriktir."
======================================================================

Ders      : BMT-209 Nesne Yönelimli Programlama (2026-2027 Güz)
Hazırlayan: Tuana Naz IŞIK   25181616066
            Zeynep SALTIK    25181616070
Teknoloji : Java 17, Maven, JUnit 5 (konsol uygulaması)

SUNUM VİDEOSU (YouTube, Liste Dışı)
>>> BAĞLANTIYI BURAYA YAPIŞTIRIN <<<


İÇİNDEKİLER
----------------------------------------------------------------------
   1. Proje hakkında
   2. Özellikler
   3. Kurulum (Windows, Linux, macOS)
   4. Projeyi çalıştırma
   5. Adım adım ilk kullanım
   6. Menü rehberi
   7. Kurallar ve çalışma mantığı
   8. Veri dosyaları ve güvenlik
   9. Proje yapısı ve nesne yönelimli tasarım
  10. Testler
  11. Sorun giderme
  12. Sunum provası ve teslim
  13. Proje katkıları


======================================================================
1. PROJE HAKKINDA
======================================================================
Arkadaş grupları buluşmak istediğinde genellikle aynı sorular çıkar:
Ne yapalım? Ne zaman? Herkesin bütçesi yeter mi? Kim gelecek?

HadiBiPlan bu süreci tek bir uygulamada toplar:

  1) Grup kurulur ve üyeler eklenir.
  2) Her üye bütçesini, uygun gün ve saatlerini, ilgi alanlarını ve
     konumunu girer.
  3) Etkinlikler hazır şablonlardan veya sıfırdan planlanır.
  4) Program bütçeye, saate veya kontenjana uymayanları eler,
     kalanları uyum puanına göre sıralar.
  5) Grup oy verir ve kazanan etkinlik belirlenir.
  6) Üyeler katılım durumlarını bildirir, yaklaşan planlar için
     hatırlatma alır.

Kayıtlar metin dosyalarında tutulur; program kapatılıp açıldığında
korunur. Veritabanı, web sunucusu veya tarayıcı gerekmez. Üyeler aynı
bilgisayarda sırayla oturum açarak uygulamayı kullanır.


======================================================================
2. ÖZELLİKLER
======================================================================
  * Grup ve üye yönetimi, yönetici yetkileri, parolalı oturum
  * Açık hava, piknik, kapalı mekân ve sinema etkinlikleri
  * Hazır şablonlar: kafe (120 TL), kampüs (0 TL),
    kutu oyunu (50 TL), piknik (80 TL)
  * Bütçe, ilgi ve konuma göre uyum puanlı öneriler
  * Oylama, eşitlikte kura, katılım ve çakışma denetimi
  * Tarihe, maliyete, grup uyumuna veya ada göre sıralama
  * 52 haftalık etkinlik takibi (meydan okuma)
  * Arka planda çalışan yaklaşan etkinlik hatırlatmaları
  * Eşzamanlı oy kullanımının güvenli olduğunu gösteren test menüsü


======================================================================
3. KURULUM
======================================================================
Gerekenler:
  * JDK 17 (yalnızca JRE yeterli değildir, "javac" gerekir)
  * Apache Maven 3.9.x (projede 3.9.16 kullanıldı)
  * İlk derlemede internet bağlantısı (JUnit ve eklentiler indirilir;
    ayrıca elle kurmanız gerekmez)

Önce ZIP dosyasını bir klasöre çıkartın. ZIP'in içinden doğrudan
çalıştırmayın.

3.1 WINDOWS - JDK 17
  1. https://adoptium.net/temurin/releases/?version=17 adresine girin.
  2. Windows ve işlemcinize uygun "JDK" MSI paketini indirin.
  3. Kurulum sırasında "Add to PATH" ve "Set JAVA_HOME" seçeneklerini
     etkinleştirin.
  4. Bu seçenekleri atladıysanız:
       - Başlat menüsünde "Ortam değişkenleri" araması yapın.
       - Kullanıcı değişkenlerine JAVA_HOME ekleyin. Değer, JDK
         klasörünün tam yoludur (sonuna \bin eklemeyin).
       - Kullanıcı "Path" değişkenine yeni satır olarak
         %JAVA_HOME%\bin ekleyin. Diğer satırları silmeyin.

3.2 WINDOWS - MAVEN
  1. https://maven.apache.org/download.cgi adresinden 3.9.x sürümünün
     "Binary zip archive" paketini indirin.
  2. Örneğin C:\Tools klasörüne çıkartın.
  3. İçindeki "bin" klasörünün tam yolunu Path değişkenine ekleyin.
     Örnek: C:\Tools\apache-maven-3.9.16\bin

3.3 UBUNTU / DEBIAN
    sudo apt update
    sudo apt install openjdk-17-jdk maven

3.4 MACOS (Homebrew kuruluysa)
    brew install --cask temurin@17
    brew install maven
    export JAVA_HOME=$(/usr/libexec/java_home -v 17)
    export PATH="$JAVA_HOME/bin:$PATH"
  Kalıcı olması için son iki satırı ~/.zshrc dosyasına ekleyin.

3.5 KURULUMU KONTROL ETME
Terminali kapatıp yeniden açın ve sırayla yazın:
    java -version
    javac -version
    mvn -version
java ve javac 17 göstermelidir. mvn çıktısındaki "Java version" satırı
da 17 olmalıdır.


======================================================================
4. PROJEYİ ÇALIŞTIRMA
======================================================================
Tüm komutlar pom.xml dosyasının bulunduğu klasörde çalıştırılır.
Windows'ta klasörü Dosya Gezgini'nde açın, adres çubuğuna "powershell"
yazıp Enter'a basın.

4.1 MAVEN İLE (önerilen)
    mvn clean test
    java "-Dfile.encoding=UTF-8" -cp target/classes com.hadibiplan.app.Main

  İlk komut projeyi temizler, derler ve testleri çalıştırır.
  "BUILD SUCCESS" gördükten sonra ikinci komutla ana menüyü açın.
  Kod değişmediyse sonraki açılışlarda ikinci komut yeterlidir.

  Kod değiştiyse derleyip doğrudan açmak için:
    mvn compile exec:java

4.2 INTELLIJ IDEA İLE
  1. File > Open ile pom.xml dosyasını seçip proje olarak açın.
  2. File > Project Structure > Project > SDK alanında JDK 17 seçin.
  3. Maven penceresinden projeyi yenileyip (Reload) bekleyin.
  4. src/main/java/com/hadibiplan/app/Main.java dosyasını açın.
  5. main metodunun yanındaki yeşil üçgene basıp "Run" seçin.
  6. Menü numaralarını alttaki Run penceresine yazın.
  Terminalle aynı kayıtları görmek için Run > Edit Configurations >
  Working directory alanını pom.xml klasörü yapın.

4.3 MAVEN OLMADAN - WINDOWS POWERSHELL
    New-Item -ItemType Directory -Force out | Out-Null
    $files = (Get-ChildItem src/main/java -Recurse -Filter *.java).FullName
    javac --release 17 -encoding UTF-8 -d out $files
    java "-Dfile.encoding=UTF-8" -cp out com.hadibiplan.app.Main

4.4 MAVEN OLMADAN - LINUX / MACOS
    mkdir -p out
    find src/main/java -name '*.java' > out/sources.txt
    javac --release 17 -encoding UTF-8 -d out @out/sources.txt
    java -Dfile.encoding=UTF-8 -cp out com.hadibiplan.app.Main

  (Maven olmadan JUnit testleri çalıştırılmaz.)

Aynı anda yalnızca bir kopya çalıştırın. Çıkmak için ana menüde 0 girin.


======================================================================
5. ADIM ADIM İLK KULLANIM
======================================================================
Her seçimde numarayı yazıp Enter'a basın.

  Adım 1  Grup kurma
          Ana menü 1, ardından 2 (grup oluştur).
          Örnek: grup "Gezginler", açıklama "Hafta sonu", kurucu "Ece".
          En az 10 karakterlik bir parola belirleyin. Kurucunun oturumu
          otomatik açılır. Grup ve üye kimliklerini NOT EDİN.

  Adım 2  Arkadaş ekleme
          Ana menü 2. Yeni üyeye ad ve parola girin.

  Adım 3  Tercihler
          Ana menü 3. Bütçe (ör. 200), ilgi alanları (numarayla: 1,3),
          konum (ör. Kadıköy), uygun gün (ör. Cumartesi) ve saat
          aralığı (ör. 11:00 - 18:00) girin.

  Adım 4  Etkinlik planlama
          Ana menü 5, alt menüde 2 (şablondan planla). İki farklı
          şablonu ileri tarihe planlayın (ör. 16.01.2027 13:00).
          ÖNEMLİ: Tarih ve saat, tercihlerde girdiğiniz gün ve saat
          aralığına uymalıdır; yoksa öneri listesinde görünmez.

  Adım 5  Öneriler
          Ana menü 6. Uyum puanlarını inceleyin.

  Adım 6  Oylama
          Ana menü 7. En az iki etkinlik kimliğini virgülle ayırarak
          girin (ör. ETK-001,ETK-002) ve oylamayı açın. Bitiş zamanı
          şu andan sonra, ilk etkinlikten önce olmalıdır. Oy verin.

  Adım 7  İkinci üyenin oyu
          Ana menü 13 ile arkadaşın hesabına geçin, menü 7 ile oy verin.

  Adım 8  Katılım
          Ana menü 8 ile katılım durumunuzu bildirin.

  Adım 9  Kalıcılık
          Ana menü 0 ile çıkın, programı yeniden açın ve kayıtların
          durduğunu kontrol edin.


======================================================================
6. MENÜ REHBERİ
======================================================================
   1  Grupları yönet (oluştur, listele, düzenle, sil)
   2  Grup üyelerini yönet (ekle, ad/e-posta/telefon güncelle)
   3  Üye tercihlerini düzenle (bütçe, ilgi, konum, gün, saat)
   4  Planlar, geçmiş, ortalama maliyet ve şablonlar
   5  Etkinlik yönetimi ve şablondan planlama
   6  Gruba özel etkinlik önerileri
   7  Etkinlik oylaması ve sonuçları
   8  Etkinlik katılım takibi
   9  Etkinlikleri sırala
  10  Yaklaşan etkinlikler ve hatırlatma durumu
  11  52 haftalık takip
  12  Eşzamanlı oy testi (gerçek oy kayıtlarını değiştirmez)
  13  Giriş / hesap değiştirme (boş kimlik: çıkış)
   0  Kaydet ve çık

Girdi biçimleri:
  Tarih ve saat : GG.AA.YYYY SS:DD   (ör. 16.01.2027 13:00)
  Saat          : SS:DD              (ör. 18:00)
  Evet / hayır  : E veya H
  Bütçe         : virgül veya nokta kullanılabilir
  Tercihlerde boş giriş mevcut değeri korur; kategori, gün ve konum
  için tek başına "-" tercihi siler.


======================================================================
7. KURALLAR VE ÇALIŞMA MANTIĞI
======================================================================
ETKİNLİK
  * Başlangıç şu andan sonra, bitiş başlangıçtan sonra olmalıdır.
  * Kontenjan 1-120 kişi, maliyet 0-50.000 TL arasındadır.
  * Şablonlar tarihsizdir ve hatırlatma üretmez.

ÖNERİ
  * Bütçe, uygun zaman ve kontenjan kesin filtredir.
  * Uyum puanı: ilgi %45, bütçe %30, konum %25. Yalnızca belirtilen
    ölçütlerin ağırlıkları hesaba katılır.
  * Grubun bütçe sınırı, aktif üyelerin bildirdiği EN DÜŞÜK bütçedir.
  * Konumda yer adı eşleşmesine bakılır (mesafe hesaplanmaz).
    Ör. "Kadıköy" tercihi "Kadıköy Sahil" ile eşleşir.
  * Uygun plan yoksa bütçe ve kontenjana uyan genel fikirler gösterilir.
  * Yalnızca aktif üyeler hesaba katılır.

OYLAMA VE KATILIM
  * Her üyenin bir oyu vardır; oy değiştirme izni oylama açılırken
    belirlenir.
  * Eşitlikte en çok oyu alan uygun adaylar arasında kura çekilir.
    Hiç oy yoksa kazanan seçilmez.
  * Saatleri çakışan iki etkinliğe birden "Katılıyorum" denemez.

YETKİLER
  * Üye yönetimi ve plan değişiklikleri ilgili yönetici iznini ister.
  * Grubu yalnızca birincil yönetici silebilir.
  * Tercih, oy ve katılım yalnızca oturum sahibine aittir.

HATIRLATMA
  * Program açıkken arka plan görevi 15 saniyede bir tarama yapar ve
    48 saat içinde başlayacak planlar için bir kez bildirim yazar.
  * Program kapalıyken bildirim gönderilmez.


======================================================================
8. VERİ DOSYALARI VE GÜVENLİK
======================================================================
Kayıtlar, programın çalıştırıldığı klasördeki data/ dizininde tutulur:

  groups.txt               Gruplar ve yöneticiler
  members.txt              Üyeler, roller, iletişim ve tercihler
  events.txt               Şablonlar ve planlar
  votes.txt                Oylamalar, oylar ve kazanan
  attendance.txt           Katılım durumları ve notlar
  challenge_progress.txt   52 haftalık ilerleme

  * Dosyalar önce geçici dosyaya yazılır; toplu kayıtta önceki durum
    onceki-kayit.zip içinde saklanır ve yarım kalan kayıt açılışta geri
    yüklenir.
  * .uygulama.lock dosyası ikinci bir kopyanın aynı verileri
    değiştirmesini engeller.
  * Bozuk satırlar atlanır, özgün dosya .bak olarak yedeklenir.
  * Parolalar düz metin olarak değil, ayrı tuzlarla
    PBKDF2-HMAC-SHA256 özeti olarak saklanır.
  * Parola yazarken ekranda görünebilir; gösterimde örnek parola
    kullanın.
  * Dosyalar şifrelenmez; aynı bilgisayar hesabını kullananlar
    dosyalara erişebilir.


======================================================================
9. PROJE YAPISI VE NESNE YÖNELİMLİ TASARIM
======================================================================
src/main/java/com/hadibiplan/ altında 8 paket ve 56 Java dosyası vardır.

  app          Giriş noktası (Main) ve ana menü (MenuYonetimi)
  app.menu     Menü ekranları (GirisMenu, GrupMenu, EtkinlikMenu vb.)
  model        Kullanıcı, etkinlik, grup, oylama sınıfları ve enum'lar
  interfaces   Kimlikli, Depo<T>, Hatirlatilabilir, Oylanabilir
  service      İş kuralları (öneri, oylama, katılım, hatırlatma)
  repository   Veri depoları ve dosyaya kayıt
  util         Dosya, tarih, girdi ve koleksiyon yardımcıları
  exception    Özel hata sınıfları

Bir işlemin akışı:
  Menü (girdi alır) -> Service (kuralları denetler)
  -> VeriYonetimi / Depo (kaydeder) -> data/ dosyaları

Kullanılan kavramlar ve örnekleri:
  Soyutlama        Kullanici ve Etkinlik soyut sınıfları
  Kalıtım          Etkinlik -> AcikHavaEtkinligi -> PiknikEtkinligi
                   Etkinlik -> KapaliMekanEtkinligi -> SinemaEtkinligi
                   Kullanici -> GrupUyesi -> GrupYoneticisi, StandartUye
  Çok biçimlilik   ozelDetayOzeti() metodunun alt sınıflarda ezilmesi
  Kapsülleme       private alanlar ve doğrulama yapan metotlar
  Arayüz, generic  Depo<T> ve diğer arayüzler
  Singleton        VeriYonetimi
  Sıralama         Comparator
  Thread           HatirlatmaThread (Thread), OyKullanmaGorevi (Runnable)
  Eşzamanlılık     synchronized Oylama.oyKullan
  Hata yönetimi    Özel istisna sınıfları
  Dosya ve zaman   Metin dosyası okuma/yazma, tarih-saat işlemleri


======================================================================
10. TESTLER
======================================================================
Tüm testler:
    mvn clean test

İki ayrı açılışlı konsol senaryosu testi:
    mvn "-Dtest=HadiBiPlanTest#onIkiMenuVeIkinciAcilis" test

  * Test sınıfı : src/test/java/com/hadibiplan/HadiBiPlanTest.java
  * Senaryo     : src/test/resources/konsol-senaryosu.txt
  * Raporlar    : target/surefire-reports/
  * Testler geçici klasör kullanır.


======================================================================
11. SORUN GİDERME
======================================================================
"java", "javac" veya "mvn" tanınmıyor
  Path ayarını kontrol edin (PowerShell: Get-Command java,javac,mvn),
  terminali kapatıp yeniden açın.

"release version 17 not supported"
  Maven eski bir Java kullanıyor. JAVA_HOME değerini JDK 17 yapın.

"MissingProjectException" veya pom.xml bulunamadı
  Yanlış klasördesiniz. src/ ve pom.xml'in olduğu klasöre geçin.

"Could not find or load main class"
  Önce "mvn compile" çalıştırın. javac ile derlediyseniz "-cp out"
  kullanın.

Türkçe karakterler bozuk
  Windows terminalinde "chcp 65001" yazın ve programı UTF-8 seçeneğiyle
  açın. IDE'de konsol kodlamasını UTF-8 yapın.

Kayıtlar görünmüyor veya veri dizini kullanımda
  Doğru klasörden çalıştırdığınızı kontrol edin, açık kalan diğer
  kopyayı 0 ile kapatın. Yedek almadan veri dosyalarını silmeyin.

Öneri listesi boş veya oylama için yeterli aday yok
  En az iki ileri tarihli plan olmalı; tarihleri üyelerin uygun gün ve
  saatlerine, maliyetleri en düşük bütçeye uymalıdır. Tarihsiz
  şablonları önce menü 5 ile planlayın.

"Geçersiz sayı formatı"
  Sorulan şey bir sıra numarasıdır; etkinlik kimliği değil, yalnızca
  sayı girin.


======================================================================
12. SUNUM PROVASI VE TESLİM
======================================================================
YouTube Liste Dışı sunum bağlantısı:
[Bağlantı henüz sağlanmadı. Teslimden önce bu satıra ve PDF raporun
ilk sayfasına eklenmeli.]

Bir arkadaş grubunun hafta sonu için plan yaptığını düşünün.

1. Menü 1 ile grup oluşturun. Ekranda verilen grup ve üye kodlarını not alın.
2. Menü 2 ile arkadaş ekleyin. Menü 3 ile kendi bütçenizi, ilgi alanlarınızı
   ve uygun günlerinizi girin. Hatalı gün yazıp tekrar sorulduğunu gösterin.
3. Menü 5 ile iki farklı gelecek tarihe şablondan etkinlik planlayın.
   Menü 6 ile önerileri karşılaştırın. OneriService içinde ilgi, bütçe
   ve konumun puana nasıl katkı yaptığını anlatın.
4. Menü 7 ile oylama açın. Kapanış ilk etkinlikten önce olsun. Oy verin,
   menü 13 ile hesap değiştirip diğer üyeyle de oy kullanın.
5. Menü 8 ile katılım bildirin. Menü 0 ile çıkıp programı yeniden açın.
   Katılım kaydını tekrar göstererek dosyaya yazma işlemini açıklayın.

Kod anlatımı için tek bir işlemi takip edin. ProfilMenu kullanıcıdan
tercihleri alır. GrupService değişikliği denetler. VeriYonetimi kayıt
işlemini yürütür. Yazma başarısız olursa eski tercihler geri yüklenir.
Kalıtımı göstermek için PiknikEtkinligi ve SinemaEtkinligi sınıflarının
ozelDetayOzeti metodunu karşılaştırın.

Teslim ve Sunum Kılavuzu uyarınca video 10–15 dakika, YouTube Liste Dışı
olmalıdır. Bağlantı oturum açmadan kontrol edilmelidir. ZIP içine src/
(test kaynakları dahil), data/, pom.xml, README.txt, PDF rapor ve PDF/PPTX
sunum eklenir. target/, out/, .class, özel yedekler ve video eklenmez.
Tam puan teslimi 28 Aralık 2026 saat 23.59'a kadardır.
30 Aralık 2026 saat 23.59’a kadar geç teslimler %75 üzerinden değerlendirilir.



======================================================================
13. PROJE KATKILARI
======================================================================

Tuana Naz Işık:
- Paket yapısının tasarlanması ve düzenlenmesi
- Sınıf diyagramının hazırlanması
- Interface yapılarının oluşturulması
- Özel Exception sınıflarının geliştirilmesi
- Kullanici abstract sınıfının tasarlanması
- Private ve protected erişim belirleyicilerinin uygulanması
- Kalıtım (Inheritance) ve çok biçimlilik (Polymorphism)

Zeynep Saltık:
- Generic yapılar ve koleksiyonların geliştirilmesi
- Thread ve Runnable kullanılarak çoklu iş parçacığı işlemleri
- Dosya işlemleri ve tarih-saat yönetimi
- Menü yapısının ve menü yönetiminin geliştirilmesi
- VeriYonetimi sınıfının geliştirilmesi
- Singleton tasarım deseni, static ve final kullanımları

======================================================================

