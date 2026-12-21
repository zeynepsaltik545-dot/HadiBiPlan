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

 1  Grup oluşturun. Yönetici otomatik eklenir. Grubu listeleyip düzenleyin.
 2  Üye ekleyin. Ad, e-posta ve telefon bilgilerini güncelleyin.
 3  Bütçe, ilgi alanları, uygun günler ve saatleri girin.
 4  Planları, geçmişi, ortalama maliyeti ve şablonları görüntüleyin.
 5  İleri tarihe iki etkinlik ekleyin. Alt menüde 2 bir şablonu planlar.
 6  Grubu seçip önerileri alın. Genel öneriden doğrudan plan oluşturabilirsiniz.
 7  Aynı gruba açık iki gelecek etkinliğini virgülle ayırarak oylayın.
    Önce oylamayı açın, sonra üye ve aday kimliğiyle oy verin. Eşitlikte
    otomatik kazanan seçilmez. Oy değiştirme tercihi açılışta belirlenir.
 8  Etkinlik için katılımı girin. Aynı üyenin sonraki girişi kaydı günceller.
 9  Tarih, maliyet, grup uyumu veya ad sırasını seçin.
10  Yaklaşan planları ve hatırlatma hizmetinin durumunu kontrol edin.
    3. menüde standart üye için K rutin konsol hatırlatmalarını açar, 0 kapatır. S yalnız kritik bildirimlere ayrılmıştır. Yaklaşan planlar rutin sayılır. Boş giriş tercihi korur. Aktif yöneticiler varsayılan alıcıdır. Katılmayanlar hariç tutulur. Grup planları kendi grubuna, ortak planlar tüm uygun üyelere yöneliktir. Üye yoksa ortak plan için genel uyarı verilir. Etkinlik başına tek mesaj alıcı adlarıyla ortak konsolda görünür.
11  1–52 arasındaki bir haftayı işaretleyin ve grup ilerlemesini inceleyin.
12  Aynı üyenin iki eşzamanlı oy girişimini deneyin. Beklenen sonuç tek oydur.
    Bu gösterim gerçek oy kayıtlarına yazılmaz.
 0  Dosyaları kaydedin ve hatırlatma görevini kapatarak çıkın.

Tarih ve saat örneği 25.12.2030 14:30. Saat örneği 18:00. E/H sorularında
E veya H girin. Bütçede virgül veya nokta kullanılabilir. Başlangıç bitişten
önce olmalıdır. Kontenjan 1–120, etkinlik maliyeti 0–50.000 TL aralığındadır.

4. Öneriler, kayıtlar ve sınırlar

Öneri ve oylamada kişi başı sınır, üyelerin bildirdiği en düşük bütçedir. Bütçe yoksa sınır uygulanmaz. Sınıra eşit maliyet kabul edilir. Aday listesi, oylama açılışı, oy kullanımı ve ilk kazanan seçimi güncel sınırı kullanır. Tek lider sınırı aşarsa oylama kazanan seçilmeden kapanır.

Uygulamada oturum açma yoktur. Grup işlemlerinde kayıtlı birincil yöneticinin aktif olması gerekir. Üye ekleme, silme ve bilgi güncelleme için üye yönetimi izni, gruba etkinlik ekleme ve şablondan planlama için etkinlik oluşturma izni aranır. Tek kalan yönetici üye olarak silinemez. Grupsuz ortak etkinlikler bu kontrollerin dışındadır.
---------------------------------
Grup bütçesi, tanımlı kişi başı üst sınırların en küçüğüdür. Tarihli öneriler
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

Dosya yolları çalışma klasörüne göredir. Aynı veri klasörünü eşzamanlı iki
uygulama sürecinde açmayın. Her dosya geçici dosya üzerinden ayrı yazılır.
Altı dosyayı birlikte kapsayan bir işlem garantisi yoktur. Yazma hatasında
izinleri ve disk alanını kontrol ederek kaydı tekrarlayın. Okuma hatası
açılışı durdurur. Bozuk satırlar atlanır ve özgün dosya .bak olarak yedeklenir.
Metinlerde | ve satır sonları dosya biçimini korumak için dönüştürülür.

Program açıkken arka plan görevi 15 saniyede bir tarama yapar. Gelecek
48 saatte başlayacak planlar için ortak konsola bir kez bildirim yazar.
Başlangıcın değiştirilmesi yeni bir bildirime izin verir. Uygulama kapalıyken
bildirim gönderilmez. Üye ve etkinlik silme işlemleri bağlı kayıtlar nedeniyle
engellenebilir. Grup silme ilişkili kayıtları da kaldırır.

5. Proje ve testler
-------------------
src/main/java/com/hadibiplan/ altında 7 paket ve 41 Java kaynağı bulunur.
app giriş ve menü, model varlıklar ve enum'lar, interfaces sözleşmeler,
service iş kuralları, repository veri deposu, util yardımcı işlemler,
exception özel hatalar içindir.

21.12.2026 temiz derleme sonucu 44 test geçti, hata ve atlanan test yok.
Testler geçici veri klasörleri kullanır. Konsol testi iki JVM çalıştırır.
Senaryo girdisi src/test/resources/konsol-senaryosu.txt içindedir.
Yalnızca bu testi çalıştırmak için

    mvn "-Dtest=HadiBiPlanTest#onIkiMenuVeIkinciAcilis" test

Test sınıfı src/test/java/com/hadibiplan/HadiBiPlanTest.java
Sonuçlar target/surefire-reports/ altında üretilir.
PROJE_DOKUMANTASYONU.md bölüm 2 her maddeyi sınıf, metot ve testle eşleştirir.

6. Teslim
---------
Teslim ve Sunum Kılavuzu uyarınca video 10–15 dakika, YouTube Liste Dışı
olmalıdır. Bağlantı oturum açmadan kontrol edilmelidir. ZIP içine src/
(test kaynakları dahil), data/, pom.xml, README.txt, PDF rapor ve PDF/PPTX
sunum eklenir. target/, out/, .class, özel yedekler ve video eklenmez.
Tam puan teslimi 28 Aralık 2026 saat 23.59'a kadardır.

