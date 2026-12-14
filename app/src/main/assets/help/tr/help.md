# Yardım

ShopList, Home Assistant’taki bir alışveriş listesini ya da yalnızca bu cihazda saklanan çevrimdışı bir listeyi gösterir. Değişiklikler Home Assistant ve diğer cihazlarla anında eşitlenir. Bağlantı yoksa uygulama değişiklikleri saklar ve daha sonra gönderir.

[toc] İçindekiler

## Ana ekran

![Ana ekran](main.webp)

- Yeni ürünleri “Yeni öge” alanına yazarsın. Öneriler ürün geçmişinden gelir. Alanın yanındaki simge mağaza reyonunu seçer (boş etiket “Kategori yok” demektir), “+” ürünü ekler. Alandaki tarayıcı simgesi barkod tarar.
- Bir ürünü işaretlemek için kutucuğa dokun. Ürün penceresini açmak için ada veya ürün resmine dokun: başlık, reyon ve taranan ürünlerde resim ile takma adlar.
- Listeyi sıralamak için bir ögeye basılı tutup sürükleyin. Tamamlanan ögeler aşağıda toplanır ve “Tamamlananları temizle” ile kaldırılır.
- Yeni ürünlerin üste mi alta mı ekleneceğini, kategori simgelerinin ve ürün resimlerinin görünüp görünmeyeceğini ve “Tamamlananları temizle”nin gösterilip gösterilmeyeceğini “Listeler” sekmesinde ayarlarsın.

### Listeyi değiştirme

![Liste menüsü](list_menu.webp)

Sol üstteki liste adına dokunun. Home Assistant’taki tüm yapılacaklar listeleri sunulur; geçerli liste işaretlidir.

## Ürün tarama

Ürünleri kamerayla da ekleyebilirsin. İşlev başta kapalıdır; “Listeler” sekmesinde “Barkod tarama” altında açarsın.

- “Yeni öge” alanındaki tarayıcı simgesi kamerayı açar. Barkodu çerçevenin içinde tut; kendiliğinden tanınır.
- Uygulama, açık bir gıda veritabanı olan Open Food Facts'e ad, resim ve kategoriyi sorar. Bunun için onayın gerekir: ilk açılışta veya “Listeler” sekmesinde verirsin ve orada istediğin zaman geri alabilirsin. Bir kez bulunan ürünler cihazda kalır ve yeniden sorgulanmaz.
- Ürün listede zaten işaretlenmemiş olarak duruyorsa uygulama bunu bildirir ve ikinci bir öge eklemez.
- Uygulama barkodu Home Assistant'taki ögeye kaydeder. Böylece ShopList kullanan diğer cihazlar da ürünü resmiyle gösterir.

### Ürün penceresi

![Ürün penceresi](product.webp)

- Ürün penceresi bir taramadan sonra ve bir ürüne dokunduğunda açılır. Başlığı ve reyonu burada değiştirirsin.
- Öneri olarak Open Food Facts'teki ad, markasıyla birlikte de, ve takma adların sunulur. Takma ad, bir ürüne verdiğin başlıktır, örneğin “12 x Süt”. Sonraki taramada en son kullanılan önceden seçilidir; ✕ bir takma adı siler.
- Uygulama ürün için seçilen reyonu hatırlar.
- Resmi büyük görmek için ona dokun. Dairesel ok ürün verilerini Open Food Facts'ten yeniden yükler ve orada bulunan reyonu ayarlar.
- “Sonrakini tara” ürünü ekler ve kamerayı hemen yeniden açar.
- “Diğer işlemler” altında “Barkod ata” ürünü tarayarak bir ürünle bağlar, “Open Food Facts'te ara” onu adıyla bulur. İkisi de önceden atanmış bir ürünü değiştirebilir.
- Alttaki not ürün sayfasını açar. Gıda olmayan ürünler kardeş veritabanlarından (Open Beauty Facts, Open Pet Food Facts, Open Products Facts) gelir.

## Mağazalar: her dükkân için bir sıra

Her dükkânın düzeni farklıdır. Bir mağaza, bölümleri hangi sırayla dolaştığınızı ve hangi bölümlerin bulunduğunu saklar.

- Dükkânda liste rotanızı izler – boşuna gidip gelmezsiniz.
- Dükkânda olmayan bölümleri (ör. indirim marketindeki şarküteri) gizleyebilirsiniz. Artık yeni ögeler için önerilmezler.
- Örnek: girişte fırını olan “Süpermarket”, içecekleri önde olan “İndirim marketi”, yalnızca taze gıda olan “Pazar”.

## Listeleri ve mağazaları bağlama

Her listenin bir mağazası vardır. Hangi mağazanın hangi listeye ait olduğu “Listeler” sekmesinde belirlenir; mağazası olmayan listeler ilk mağazayı kullanır. Listeyi değiştirdiğinizde – uygulamada veya saatte – ögeler hemen o mağazanın sırasına göre dizilir.

- Örnek: “Kozmetik” listesi ile “İndirim marketi” mağazası, “Pazar” listesi ile “Pazar” mağazası. Listeye dokunmanız yeterli, sıra doğru olur.

## Ayarlar

Ayarlarda beş sekme vardır. Bir simgeye dokunarak veya yana kaydırarak geçiş yaparsınız. Bağlantı, liste görünümü ve mağaza değişiklikleri “Kaydet” ile uygulanır; anahtarlar hemen etkili olur. Birçok ayarın yanındaki (i) ayrıntılı açıklama gösterir.

### Bağlantı

![Bağlantı sekmesi](settings_connection.webp)

- Çevrimdışı liste: liste Home Assistant olmadan yalnızca bu cihazda tutulur.
- Home Assistant URL’si ve uzun ömürlü erişim anahtarı: sunucunuzla bağlantı. Token’ı Home Assistant’ta profilinizde “Güvenlik” altında oluşturursunuz.

### Listeler

![Listeler sekmesi](settings_lists.webp)

- Liste görünümü: “Basit” tek bir düz liste gösterir, “Kategorize” ögeleri etkin mağazanın sırasına göre bölümlere ayırır.
- “Ürünün yanında kategori simgesini göster”: kapalıyken ürünlerin yanındaki simgeler kaybolur. “Basit” modunda giriş alanının yanındaki kategori simgesi de kaybolur ve yeni ürünler reyon almaz.
- “Yeni ögeler”: “En üstte” veya “En altta”. “En üstte”, liste yeniden sıralamayı destekliyorsa yeni ögeleri Home Assistant’ta da başa koyar; çevrimdışı eklenenler de dahil. “Kategorize” görünümde bölümlerinin başında veya sonunda yer alırlar.
- “Tamamlananları temizle” anahtarı bu düğmeyi uygulamada ve widget’larda gösterir veya gizler. Bu ayarlar da “Kaydet” ile uygulanır.
- Listeleriniz: Home Assistant’taki tüm yapılacaklar listeleri ve her birinin mağazası.
- Liste oluşturmak ve silmek bir yöneticinin token’ını gerektirir. Yalnızca “Yerel Yapılacaklar” entegrasyonunun listeleri silinebilir – diğer entegrasyonlarda Home Assistant tüm entegrasyonu kaldırırdı.
- “Barkod tarama”: “Tarama düğmesini göster” tarayıcıyı giriş alanında gösterir. “Ürünleri Open Food Facts'te ara” onayını verir veya geri alır. “Listede ürün resimlerini göster” taranan ürünlerin resimlerini ürünlerin yanında gösterir.

### Mağazalar

![Mağazalar sekmesi](settings_markets.webp)

- Seçim alanı hangi mağazayı düzenleyeceğinizi belirler. Kalem yeniden adlandırır, çöp kutusu siler – son mağaza her zaman kalır.
- Bölümleri tutamaktan rotanızın sırasına sürükleyin; anahtar bir bölümü gizler.

![Mağaza ekle](market_add.webp)

“+” bir mağaza ekler: varsayılan sırayla yeni ya da yalnızca uyarlayacağınız mevcut bir mağazanın kopyası olarak.

### Veriler

![Veriler sekmesi](settings_data.webp)

- Bildirimler: uygulama arka planda da Home Assistant’taki değişikliklere tepki verir.
- Ürün geçmişi: önerilerin temeli ile taranan ürünler ve resimleri. Düğme bunların ne kadar yer kapladığını gösterir ve hepsini tek seferde siler.
- Yedekleme ve geri yükleme: bağlantı, mağazalar, ürün geçmişi ve taranan ürünleri içeren şifreli bir dosya. Ürün resimleri istenirse eklenir; onay kutusu boyutlarını gösterir.

## Ana ekran widget'ları

Dört widget listeyi ana ekrana getirir: ana ekrana uzun basın → Widget'lar → HomeShopList. Hepsi uygulamanın geçerli listesini gösterir ve boyutları değiştirilebilir.

- "Alışveriş listesi": giriş alanı, kategori seçimi ve liste değiştirme içeren liste.
- "Liste": yalnızca alışveriş listesi.
- "Hızlı ekle": yalnızca kategori seçimli giriş alanı.
- "Liste seçimi": geçerli listeyi açık öge sayısıyla gösterir ve değiştirir.

### Kullanım

- Kutuya dokunmak bir ögeyi tamamlandı olarak işaretler veya işareti kaldırır. Tamamlanan ögelerin altındaki "Tamamlananları temizle" onaydan sonra onları siler.
- Giriş alanına dokunmak, girişi doğrudan widget'ın üzerinde, ürün geçmişinden önerilerle açar. Açık kalır, böylece art arda birkaç öge ekleyebilirsiniz.
- Alanın yanındaki simge yeni ögelerin kategorisini seçer.
- Liste adına dokunmak listeyi değiştirir. Değişiklik uygulama ve tüm widget'lar için geçerlidir.
- Sağ üstteki ev ve ok uygulamayı açar.
- „Tamamlananlar“ başlığına dokunmak tamamlanan ögeleri açar ve yeniden daraltır.
- Her widget’ın renklerini ve opaklığını eklerken ayarlayın; launcher destekliyorsa daha sonra widget menüsünden de değiştirebilirsiniz.
- Uygulama çalışırken widget'lar hemen güncellenir. Aksi halde kullandığınızda ve yaklaşık her 30 dakikada bir.
- Değişiklikleri daha hızlı görmek için listeyi gösteren iki widget’ın ayarlarında „Canlı güncelleme“ seçeneği vardır: telefonun kilidi açıkken değişiklikler saniyeler içinde görünür. Kapalıysa widget’ın üstündeki yenileme düğmesi listeyi yeniden yükler.
- “Listeler” sekmesindeki ayarlar widget’lar için de geçerlidir: kategori simgeleri ve kategori seçimi, yeni ögelerin konumu ve “Tamamlananları temizle”.

## Çevrimdışı

- Bağlantı olmadan da işaretlemeye ve eklemeye devam edebilirsiniz. Değişiklikler kendi listelerine bağlı kalır ve bağlantı gelir gelmez gönderilir.

## Saat (Wear OS)

![Saat](wear.webp)

- Saat bağlantıyı, listeleri ve mağazaları telefondan otomatik alır.
- Sol üstte listeyi değiştirirsiniz; telefon da birlikte değişir. Ortada açık öge sayısı görünür, „+“ bir öge ekler.
- Bir ögeye dokunarak işaretleyin. Listenin sonundaki „Tamamlananları temizle“ işaretli ögeleri kaldırır. Tamamlanan ögeler daraltılmıştır. Göstermek için „Tamamlananlar“ başlığına dokunun.
- Bağlantı yokken saat son yüklenen listeyle çalışmaya devam eder; sayının etrafındaki daire turuncu olur. Değişiklikler bağlantı gelir gelmez gönderilir.
- Kutucuk geçerli listenin açık öge sayısını gösterir.

### Öge ekleme

- „+“ saatin metin girişini açar – saate göre klavye veya ses – ve en çok kullandığınız ürünleri öneri olarak gösterir.
- Bilinen ürünler kategorisini otomatik alır.
- Yeni ürünlerde kategoriyi simgesiyle seçersiniz. Geçerli listenin mağazasında etkin olan kategoriler, o mağazanın sırasıyla gösterilir. ✕ ögeyi kategorisiz ekler, „Geri“ iptal eder.
