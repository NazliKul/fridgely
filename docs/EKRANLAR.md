# Ekran akışları

    Splash -> oturum yok      -> Login <-> Register
           -> oturum, USER    -> Home
           -> oturum, ADMIN   -> Admin (yalnızca kullanıcılar + ayarlar + çıkış)

    Home -> buzdolabı gözünü kaydır -> Buzdolabı içeriği
         -> buzluğu kaydır          -> Buzluk içeriği
         -> üst bar: Öneriler, Hesap
    Hesap -> çıkış -> Login (geri tuşu Home'a dönmez)

## Home
    [ Ahmet'in Buzdolabı        (öneri) (hesap) ]
    |  BUZLUK görseli      (sola kaydır)  |
    |-------------------------------------|
    |  BUZDOLABI görseli   (sola kaydır)  |
Dokunmak da aynı ekranı açar (kaydıramayanlar için).

## İçerik ekranları
Kategoriler başlık olarak sıralanır: Sebze, Meyve, Süt ürünleri, Et ve balık, Tahıl, Diğer.
Satır: ad, "3 gün önce alındı", son tüketim tarihi, kullanım çubuğu, tazelik (varsa).
Kırmızı: tarihi geçmiş, `expiryWarningDays` içinde veya WILTING. Renge ek olarak "Bugün tüket" gibi yazı da gösterilir.
Buzlukta ek olarak dondurulma tarihi (`purchasedAt`) ve buzlukta geçen süre yazılır; tazelik gösterilmez.
Boş durum: "Burada henüz ürün yok. İlk ürününü ekle." Ekleme: sağ altta + düğmesi.

## Tasarım
| Ad | Renk | Kullanım |
|---|---|---|
| Butter | #FFFBCC | ana zemin (resimden alındı) |
| Cream | #FFFEF3 | kartlar |
| Olive | #46512F | düğme, üst bar yazısı |
| Honey | #A87B22 | vurgu |
| Ink | #25261F | metin |
| Tomato | #B3261E | yalnızca uyarı |
| Frost | #F1F7F2 | buzluk zemini |

Başlıklar serif, metinler sans. Gölge yerine ince çizgi, bol boşluk, 8dp ızgara. Cesur tek öğe: dolap görseli; kalan her şey sade.
