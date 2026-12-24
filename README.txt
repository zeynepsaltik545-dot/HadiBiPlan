HadiBiPlan
BMT-209 Nesne Yönelimli Programlama • 2026–2027 Güz
Arkadaş grupları için etkinlik planlama ve takip sistemi

YouTube Liste Dışı sunum bağlantısı
[Bağlantı henüz sağlanmadı. Teslimden önce bu satıra ve PDF raporun ilk sayfasına eklenmeli.]

1. Gereksinimler ve hızlı başlangıç
----------------------------------
JDK 17, Apache Maven 3.9.16 ve UTF-8 destekli bir terminal kullanıldı.
Uygulama yalnızca Java standart kütüphanelerini kullanır. Testler JUnit Jupiter
5.10.2 ile çalışır. İlk Maven çalıştırmasında bağımlılıklar için internet
gerekebilir. Komutları pom.xml dosyasının bulunduğu klasörde çalıştırın.

    java -version
    javac -version
    mvn -version
    mvn clean test
    java -Dfile.encoding=UTF-8 -cp target/classes com.hadibiplan.app.Main

PowerShell'de JVM seçeneğini tırnak içinde verin.

    java "-Dfile.encoding=UTF-8" -cp target/classes com.hadibiplan.app.Main

Maven PATH üzerinde değilse PowerShell'de kurulum yolunu kullanın. Test edilen
bilgisayarda aşağıdaki komut çalıştı.

    & "C:\Tools\apache-maven-3.9.16\bin\mvn.cmd" -U clean test

Alternatif başlatma komutu

    mvn compile exec:java

2. Maven olmadan derleme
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
şablonları yüklenir. Şablonlar hatırlatma üretmez. Program yeni kayıtları
otomatik numaralandırır. Aşağıdaki akışta ekranda verilen kimlikleri kullanın.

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

24.12.2026 tarihinde mvn -o test ile 74 test geçti, hata ve atlanan test yok.
Testler geçici veri klasörleri kullanır. T31, programı iki ayrı JVM’de başlatır.
T31 senaryo girdisi src/test/resources/konsol-senaryosu.txt içindedir.
Yalnızca bu testi çalıştırmak için

    mvn "-Dtest=HadiBiPlanTest#onIkiMenuVeIkinciAcilis" test

Test sınıfı src/test/java/com/hadibiplan/HadiBiPlanTest.java
Sonuçlar target/surefire-reports/ altında üretilir.
PROJE_DOKUMANTASYONU.md bölüm 2 her maddeyi sınıf, metot ve testle eşleştirir.

Sunum provası
-------------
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

6. Teslim
---------
Teslim ve Sunum Kılavuzu uyarınca video 10–15 dakika, YouTube Liste Dışı
olmalıdır. Bağlantı oturum açmadan kontrol edilmelidir. ZIP içine src/
(test kaynakları dahil), data/, pom.xml, README.txt, PDF rapor ve PDF/PPTX
sunum eklenir. target/, out/, .class, özel yedekler ve video eklenmez.
Tam puan teslimi 28 Aralık 2026 saat 23.59'a kadardır.
30 Aralık 2026 saat 23.59’a kadar geç teslimler %75 üzerinden değerlendirilir.

