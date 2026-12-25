HadiBiPlan
==========
BMT-209 Nesne Yönelimli Programlama | 2026–2027 Güz

HadiBiPlan, arkadaş gruplarının ortak bir etkinliğe karar vermesini ve
katılımı takip etmesini sağlayan Türkçe bir Java konsol uygulamasıdır.
Örneğin hafta sonu için piknik ve kafe seçenekleri oluşturabilirsiniz.
Program grubun bütçesine, uygun saatlerine ve kontenjana göre seçenekleri
eler. Kalanları ilgi alanları, bütçe ve konuma göre puanlar. Üyeler aynı
konsolda sırayla oturum açarak oy verir ve katılım durumlarını bildirir.

Uygulama kayıtları çalıştırıldığı klasörün altındaki data/ dizininde tutar.
Veritabanı, web sunucusu veya tarayıcı kurulumu gerekmez. Hatırlatmalar
program açıkken konsolda görünür. Uygulamayı kapatmak için ana menüde 0 girin.

1. Hızlı başlangıç
------------------
JDK 17 ve Maven kuruluysa terminali pom.xml dosyasının bulunduğu HadiBiPlan
klasöründe açın. Windows'ta bu klasörü Dosya Gezgini'nde açıp adres çubuğuna
powershell yazabilir ve Enter'a basabilirsiniz. Komutları sırayla çalıştırın.

    java -version
    javac -version
    mvn -version
    mvn clean test
    java "-Dfile.encoding=UTF-8" -cp target/classes com.hadibiplan.app.Main

İlk üç komut kurulu araçları gösterir. Maven önce eski target/ çıktısını
temizler, kaynakları derler ve testleri çalıştırır. BUILD SUCCESS gördükten
sonra son komutu çalıştırın. Ana menü aynı terminalde açılır. Bir işlem
seçmek için numarasını yazıp Enter'a basın.

Kod değişmediyse sonraki açılışlarda yalnızca son komut yeterlidir.
Değişikliklerden sonra derleyip doğrudan açmak için şunu kullanabilirsiniz.

    mvn compile exec:java

2. Kurulum
----------
Proje Java 17 hedefiyle derlenir. Uygulama Java standart kütüphanelerini
kullanır. Maven, testlerde kullanılan JUnit Jupiter 5.10.2 bağımlılığını ve
derleme eklentilerini pom.xml üzerinden indirir. İlk derleme için internet
erişimi gerekebilir. JUnit'i ayrıca kurmanız gerekmez.

Windows'ta JDK 17

  1. https://adoptium.net/temurin/releases/?version=17 adresinden Windows
     ve işlemcinize uygun JDK 17 MSI paketini indirin. Derleyici (javac)
     gerektiği için paket türü olarak JDK seçin.
  2. Kurulumda PATH ve JAVA_HOME seçeneklerini etkinleştirin. Elle ayarlamak
     için Başlat menüsünde "Ortam değişkenleri" araması yapın ve kullanıcı
     değişkenlerini açın. JAVA_HOME değerine JDK'nın kurulduğu klasörün
     tam yolunu yazın. Bu yolun sonuna bin eklemeyin.
  3. Kullanıcı Path değişkenine yeni bir satır olarak %JAVA_HOME%\bin ekleyin.
     Önceden tanımlı diğer satırları koruyun.

Windows'ta Apache Maven

  1. https://maven.apache.org/download.cgi adresinden Maven 3.9.x sürümünün
     Binary zip archive paketini indirin. Bu projede 3.9.16 kullanıldı.
  2. ZIP'i örneğin C:\Tools altına çıkartın. mvn.cmd dosyasını içeren
     bin klasörünü bulun ve tam yolunu kullanıcı Path değişkenine ekleyin.
     Örnek yol C:\Tools\apache-maven-3.9.16\bin şeklindedir.
  3. Terminali yeniden açın. Bölüm 1'deki sürüm komutlarını çalıştırın.
     java ve javac için 17, mvn -version çıktısında Java version için 17
     görmelisiniz. Maven başka bir Java kullanıyorsa JAVA_HOME'u kontrol edin.

Ubuntu / Debian

    sudo apt update
    sudo apt install openjdk-17-jdk maven

macOS (Homebrew kuruluysa)

    brew install --cask temurin@17
    brew install maven
    export JAVA_HOME=$(/usr/libexec/java_home -v 17)
    export PATH="$JAVA_HOME/bin:$PATH"

Terminali her açtığınızda aynı JDK'yı seçmek için macOS'ta son iki satırı
kullandığınız kabuğun başlangıç dosyasına (zsh için ~/.zshrc) ekleyebilirsiniz.
Kurulumdan sonra proje klasöründe bölüm 1'deki komutları uygulayın.

IntelliJ IDEA ile çalıştırma

  1. File > Open üzerinden pom.xml dosyasını seçip proje olarak açın.
  2. File > Project Structure > Project altında SDK olarak JDK 17'yi seçin.
     Maven araç penceresinden projeyi yeniden yükleyip eşitlemeyi bekleyin.
     IDE'nin paketli Maven sürümünü kullanıyorsanız ayrıca sistem Maven'i
     kurmadan IDE içinden derleme yapabilirsiniz.
  3. src/main/java/com/hadibiplan/app/Main.java dosyasını açın. main
     metodunun yanındaki yeşil üçgenden Run seçeneğini çalıştırın.
  4. Run penceresine tıklayıp menü numarasını girin. Terminalle aynı verileri
     görmek için Run > Edit Configurations altında Working directory alanını
     pom.xml'in bulunduğu klasöre ayarlayın. Aynı anda tek kopya çalıştırın.

Maven olmadan çalıştırma
------------------------
Bu yöntem ana uygulamayı çalıştırır. JUnit testleri için bölüm 1'i kullanın.

Windows PowerShell

    New-Item -ItemType Directory -Force out | Out-Null
    $files = (Get-ChildItem src/main/java -Recurse -Filter *.java).FullName
    javac --release 17 -encoding UTF-8 -d out $files
    java "-Dfile.encoding=UTF-8" -cp out com.hadibiplan.app.Main

Linux ve macOS

    mkdir -p out
    find src/main/java -name '*.java' > out/sources.txt
    javac --release 17 -encoding UTF-8 -d out @out/sources.txt
    java -Dfile.encoding=UTF-8 -cp out com.hadibiplan.app.Main

3. İlk kullanım
---------------
Boş çalışma klasöründe data/ ve altı UTF-8 dosyası oluşturulur. İlk açılışta
kafe (120 TL), kampüs (0 TL), kutu oyunu (50 TL) ve piknik (80 TL) tarihsiz
şablonları yüklenir. Şablonlar hatırlatma üretmez. Program yeni kayıtları otomatik numaralandırır.

İlk grup için ana menüde 1, ardından grup oluşturmak için 2 seçin.
Grup adı olarak Gezginler, açıklama olarak Hafta sonu, kurucu adı olarak
Ece girin. En az 10 karakterlik bir deneme parolası belirleyin. Parola
yazarken ekranda görünür. Kurucunun oturumu otomatik açılır. Ekrandaki
grup ve üye kimliklerini not edin. Mevcut hesapla giriş için menü 13'ü seçin.

İlk denemede menü 2 ile bir arkadaş ekleyin. Menü 5 üzerinden iki farklı
şablonu gelecek hafta için planlayın. Menü 6 ile uygun seçenekleri inceleyin.
Menü 7 ile oylamayı açıp ilk oyunuzu verin. Arkadaşınız menü 13 ile kendi
hesabına geçip oy verebilir. Sonucu gördükten sonra menü 8 ile katılımınızı
bildirin. Menü 0 ile çıkıp tekrar açarak kayıtlarınızı kontrol edin.

Ana menü numaraları
-------------------

 1  Kurucu için parola belirleyin. Eski hesaplar için bölüm 4'e bakın.
    Grup oluşturun. Yönetici otomatik eklenir. Grubu listeleyip düzenleyin.
 2  Üye ekleyin. Ad, e-posta ve telefon bilgilerini güncelleyin.
 3  Bütçe, ilgi alanları, konum, uygun günler ve saatleri girin.
    Kategorileri numarayla (1,3), günleri adlarıyla (Cuma,Pazar) seçin.
    Hatalı bir seçimde listenin tamamı tekrar sorulur. Kategori, gün ve
    konum için boş giriş mevcut tercihi korur, tek başına - tercihi siler.
 4  Planları, geçmişi, ortalama maliyeti ve şablonları görüntüleyin.
 5  İleri tarihe iki etkinlik ekleyin. Alt menüde 2 bir şablonu planlar.
 6  Grubu seçip önerileri alın. Genel öneriden doğrudan plan oluşturabilirsiniz.
 7  En az iki uygun etkinliğin kimliğini virgülle ayırarak seçin.
    Oylama bitişi şu andan sonra ve seçilen adaylar arasında en erken
    başlayacak etkinlikten önce olmalıdır. Hatalı bitiş zamanı tekrar sorulur.
    Önce oylamayı açın, sonra oylama ve aday kimliğiyle oy verin. Eşitlikte
    en yüksek oyu paylaşan uygun adaylar arasından kura ile bir kazanan
    seçilir ve kaydedilir. Hiç oy yoksa kura çekilmez. Oy değiştirme
    tercihi açılışta belirlenir.
 8  Etkinlik için katılımı girin. Aynı üyenin sonraki girişi kaydı günceller.
    Saatleri çakışan iki plana aynı anda “Katılıyorum” yanıtı verilemez.
    İlk plan bittiği anda ikincisi başlayabilir. Menü 6 kişisel çakışmaları gösterir.
 9  Tarih, maliyet, grup uyumu veya ad sırasını seçin.
10  Yaklaşan planları ve hatırlatma hizmetinin durumunu kontrol edin.
    3. menüde standart üye için K rutin konsol hatırlatmalarını açar, 0 kapatır. S yalnız kritik bildirimlere ayrılmıştır. Yaklaşan planlar rutin sayılır. Boş giriş tercihi korur. Aktif yöneticiler varsayılan alıcıdır. Katılmayanlar hariç tutulur. Grup planları kendi grubuna, ortak planlar tüm uygun üyelere yöneliktir. Üye yoksa ortak plan için genel uyarı verilir. Etkinlik başına tek mesaj alıcı adlarıyla ortak konsolda görünür.
11  1–52 arasındaki bir haftayı işaretleyin ve grup ilerlemesini inceleyin.
12  Aynı üyenin iki eşzamanlı oy girişimini deneyin. Beklenen sonuç tek oydur.
    Bu gösterim gerçek oy kayıtlarına yazılmaz.
13  Oturum açın, hesap değiştirin veya üye kimliğini boş bırakarak çıkış yapın.

Girişten sonra ana menüde kişisel özet görünür. Tercihler (3), oy (7) ve katılım (8) işlemlerinde açık hesap kullanılır. Grup planları ve ortak planlar arasından katılmayacağınızı bildirdikleriniz özetten çıkarılır. Belirsiz veya yanıtsız planlar yanıt bekleyenlere dahildir.
 0  Dosyaları kaydedin ve hatırlatma görevini kapatarak çıkın.

Tarih ve saat örneği 25.12.2030 14:30. Saat örneği 18:00. E/H sorularında
E veya H girin. Bütçede virgül veya nokta kullanılabilir. Başlangıç bitişten
önce olmalıdır. Kontenjan 1–120, etkinlik maliyeti 0–50.000 TL aralığındadır.

4. Öneriler, kayıtlar ve sınırlar
---------------------------------

Öneriler, uyum sıralaması ve oylama adayları yalnızca aktif üyelerin sayısına ve tercihlerine göre hesaplanır. Üye yeniden etkinleştirildiğinde kayıtlı tercihleri tekrar dikkate alınır.

E-posta ve telefon isteğe bağlıdır. Güncellemede boş bırakılan alan korunur. Hatalı alan tekrar sorulur. Türkiye cep ve sabit hat numaraları 05321234567 biçiminde saklanır. +90 (532) 123 45 67 ve 0212 123 45 67 gibi girişler kabul edilir. Yalnızca biçim kontrol edilir. Eski kayıtlardaki geçersiz iletişim alanları boş bırakılır ve özgün members.txt dosyası .bak olarak yedeklenir.

Öneri ve oylamada kişi başı sınır, aktif üyelerin bildirdiği en düşük bütçedir. Bütçe yoksa sınır uygulanmaz. Sınıra eşit maliyet kabul edilir. Aday listesi, oylama açılışı, oy kullanımı ve ilk kazanan seçimi güncel sınırı kullanır. Tek lider sınırı aşarsa oylama kazanan seçilmeden kapanır.

Grup oluştururken kurucu, üye eklerken yeni üye en az 10 karakterlik parolasını girer. Kurucunun oturumu otomatik açılır. Üye eklemek oturumu değiştirmez. Menü 13 ile üye kimliğini ve parolanızı girin. Kimliği boş bırakırsanız oturum kapanır. Hatalı parolada aynı hesap için yeniden deneyin veya Enter ile menüye dönün. Parola Scanner ile okunur ve yazarken ekranda görünür. Sunumda örnek parola kullanın. Parolalar ayrı tuzlarla PBKDF2-HMAC-SHA256 kullanılarak saklanır.

Eski parolasız hesaplara uygulama üzerinden ilk parola atanamaz. Veri dizinine erişimi ve yedekleri koruyun. Aynı bilgisayar hesabını kullanan kişilere karşı dosya erişimi yalıtılmaz. Listeleme ve bildirimler ortak konsoldadır.

Üye işlemleri için ilgili grubun aktif yöneticisinin üye yönetim izni, plan değişiklikleri için etkinlik izni gerekir. Grubu yalnızca birincil yönetici silebilir. Grup yöneticileri oylamayı açıp kapatır ve haftaları günceller. Tercih, oy ve katılım yalnızca oturum sahibine aittir. Grup varsa ortak planları etkinlik izni olan yöneticiler yönetebilir. Grup yoksa ortak plan oluşturulabilir.

Menü 6 en az iki uygun plan arasından oylama açmaya imkân verir. Menü 7 de aynı tarih, grup, kontenjan, zaman ve bütçe kurallarını uygular. Tercih yoksa uygun planlar kullanılabilir. İlgi ve konum sıralamayı etkiler. Sonuçlandırmada eşit liderlerden yalnızca uygun olanlar kalır. Hiçbiri uygun değilse kazanan seçilmez.
Açık oylamada yer alan bir etkinliğin başlangıcı oylama bitiş anına veya daha erken bir saate taşınamaz.

Yeni etkinlik oluştururken veya tarih değiştirirken başlangıç şu andan sonra,
bitiş ise başlangıçtan sonra olmalıdır. Hatalı tarih tekrar sorulur.
Önceden kaydedilmiş geçmiş etkinlikler yüklenmeye devam eder.

Şablondan plan oluştururken bütçe ve kontenjan yalnızca aktif üyelere göre kontrol edilir. Tarihli öneriler
bütçe, müsaitlik ve kapasite denetiminden geçer. İlgi %45, bütçe %30 ve konum %25 ağırlık taşır. Yalnızca belirtilen ölçütlerin ağırlıklı toplamı kullanılan ağırlıkların toplamına bölünür. Konum puanı, yer adı eşleşenlerin konum belirten üyelere oranıdır. Zaman kesin filtredir. Yalnızca zaman girilmişse uygun planlar %100 alır.
Üye tercihleri ekranında semt veya mekân adı girin. Boş giriş mevcut tercihi korur, - siler.
Kadıköy tercihi Kadıköy Sahil ile eşleşir. Mesafe hesaplanmaz.
Tercih veya eşleşme yoksa bütçe ve kontenjana
uyan genel fikirler gösterilir. Uyum puanı etkinliğe aittir.

data/groups.txt              Gruplar, yönetici ve kuruluş tarihi
data/members.txt             Üyeler, roller, iletişim ve tercihler
data/events.txt              Şablonlar, planlar ve bildirim işareti
data/votes.txt               Oylama adayları, oylar ve seçilen etkinlik
data/attendance.txt          Katılım durumu ve notlar
data/challenge_progress.txt  Her grup için 52 haftalık durum

Toplu kayıt başlamadan önce altı dosyanın son durumu data/onceki-kayit.zip içinde saklanır. data/.kayit-suruyor işareti varsa açılışta geri yükleme yapılır. Bu iki dosyayı kurtarma sırasında silmeyin. Toplu yazma hatasında uygulama diskten önceki durumu yükler. Tek dosya güncellemeleri önce geçici dosyaya yazılır. Yazma başarısız olursa ortak geri alma mekanizması değiştirilen nesneleri eski durumuna döndürür. Yazma sorunu giderildikten sonra başarısız işlem yeniden yapılmalıdır. data/.uygulama.lock ile ikinci uygulama engellenir. Bu düzenek uygulama kesintilerine yöneliktir. Disk arızasına karşı ayrı yedek alın.
Okuma hatası
açılışı durdurur. Bozuk satırlar atlanır ve özgün dosya .bak olarak yedeklenir.
Metinlerde | ve satır sonları dosya biçimini korumak için dönüştürülür.

Program açıkken arka plan görevi 15 saniyede bir tarama yapar. Gelecek
48 saatte başlayacak planlar için ortak konsola bir kez bildirim yazar.
Başlangıcın değiştirilmesi yeni bir bildirime izin verir. Uygulama kapalıyken
bildirim gönderilmez. Üye ve etkinlik silme işlemleri bağlı kayıtlar nedeniyle
engellenebilir. Grup silme ilişkili kayıtları da kaldırır.

5. Proje ve testler
-------------------
src/main/java/com/hadibiplan/ altında 8 paket ve 56 Java kaynağı bulunur.
VeriYonetimi kayıt sırasını, ilişkili işlemleri ve geri almayı yönetir.
GrupDeposu grupları ve haftalık ilerlemeyi, UyeDeposu üyelikleri,
OylamaDeposu oyları ve sonuçları, KatilimDeposu yanıtları işler.
EtkinlikDosyasi dosya dönüşümleri ve şablonlar için EtkinlikDeposu ile çalışır.
MenuYonetimi ana döngüyü ve yönlendirmeyi yönetir. app/menu altında
GirisMenu, GrupMenu, UyeMenu, ProfilMenu, EtkinlikMenu, OneriMenu,
OylamaMenu ve KatilimMenu bulunur.
app giriş ve ana menü, app.menu işlem ekranları, model varlıklar ve enum’lar,
interfaces sözleşmeler, service iş kuralları, repository veri deposu,
util yardımcı işlemler, exception özel hatalar içindir.

Testler geçici veri klasörleri kullanır. T31, programı iki ayrı JVM’de başlatır.
T31 senaryo girdisi src/test/resources/konsol-senaryosu.txt içindedir.
Yalnızca bu testi çalıştırmak için

    mvn "-Dtest=HadiBiPlanTest#onIkiMenuVeIkinciAcilis" test


Test sınıfı src/test/java/com/hadibiplan/HadiBiPlanTest.java dosyasındadır.
Test raporları target/surefire-reports/ klasöründe oluşturulur.

6. Sorun giderme
----------------
"java", "javac" veya "mvn" komutu tanınmıyor
    PowerShell'de Get-Command java,javac,mvn ile bulunan yolları inceleyin.
    Eksik aracın bin klasörünü Path'e ekleyip terminali yeniden açın.

"release version 17 not supported"
    mvn -version ile Maven'in kullandığı JDK'yı kontrol edin. JAVA_HOME'u
    JDK 17 klasörüne yönlendirin ve projeyi yeniden derleyin.

"MissingProjectException" veya pom.xml bulunamadı
    Terminalde bulunduğunuz dizini kontrol edin. Projenin src/ ve pom.xml
    içeren ana klasörüne geçin.

"Could not find or load main class"
    mvn compile çalıştırın. Derleme başarılıysa bölüm 1'deki java komutunu
    aynı klasörde tekrar deneyin. javac ile derlediyseniz -cp out kullanın.

Türkçe karakterler bozuk görünüyor
    Windows terminalinde chcp 65001 çalıştırıp programı bölüm 1'deki
    UTF-8 seçeneğiyle açın. IDE'de konsol kodlamasını UTF-8 seçin.

Kayıtlar görünmüyor veya veri dizini kilitli
    Çalışma klasörünün doğru olduğunu ve data/ dizinine yazma izniniz
    bulunduğunu kontrol edin. IDE'de veya başka bir terminalde açık olan
    kopyayı menü 0 ile kapatın. Yedek almadan veri dosyalarını silmeyin.

Oylama için yeterli aday çıkmıyor
    En az iki gelecek tarihli plan oluşturun. Grubu, aktif üye sayısını,
    kontenjanı, en düşük bütçeyi ve üyelerin uygun saatlerini kontrol edin.
    Tarihsiz şablonları önce menü 5 üzerinden planlayın.

7. Sunum provası
----------------
YouTube Liste Dışı sunum bağlantısı
[Bağlantı henüz sağlanmadı. Teslimden önce bu satıra ve PDF raporun ilk sayfasına eklenmeli.]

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

8. Teslim
---------
Teslim ve Sunum Kılavuzu uyarınca video 10–15 dakika, YouTube Liste Dışı
olmalıdır. Bağlantı oturum açmadan kontrol edilmelidir. ZIP içine src/
(test kaynakları dahil), data/, pom.xml, README.txt, PDF rapor ve PDF/PPTX
sunum eklenir. target/, out/, .class, özel yedekler ve video eklenmez.
Tam puan teslimi 28 Aralık 2026 saat 23.59'a kadardır.
30 Aralık 2026 saat 23.59’a kadar geç teslimler %75 üzerinden değerlendirilir.

