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
    |  çizgi film buzdolabı                |
    |  üst kapak: buzluk   (sola kaydır)   |
    |  alt kapak: dolap    (sola kaydır)   |
Kapaklara dokunmak da aynı ekranı açar. Öneriler ve hesap üst bardan açılır.

## İçerik ekranları
Kategoriler başlık olarak sıralanır: Sebze, Meyve, Süt ürünleri, Et ve balık, Tahıl, Diğer.
Satır: ad, "3 gün önce alındı", son tüketim tarihi, kullanım çubuğu, tazelik (varsa).
Kırmızı: tarihi geçmiş, `expiryWarningDays` içinde veya WILTING. Renge ek olarak "Bugün tüket" gibi yazı da gösterilir.
Buzlukta ek olarak dondurulma tarihi (`purchasedAt`) ve buzlukta geçen süre yazılır; tazelik gösterilmez.
Boş durum: "Burada henüz ürün yok. İlk ürününü ekle." Ekleme: sağ altta + düğmesi.

## Tasarım
| Ad | Renk | Kullanım |
|---|---|---|
| Butter | #FDFBD4 | ana zemin |
| Cream | #FFFBEA | kartlar |
| Olive | #654321 | düğme, metin, üst bar |
| FridgeOlive | #636B2F | çizgi film buzdolabı |
| ProductFormSurface | #BAC095 | ürün formu |
| Honey | #8A6337 | vurgu |
| Ink | #654321 | metin |
| Tomato | #B3261E | yalnızca uyarı |
| Frost | #F4F1D7 | buzluk zemini |

Tüm metinlerde Caprasimo yazı tipi kullanılır. Gölge yerine ince çizgi, bol boşluk, 8dp ızgara. Cesur tek öğe: çizgi film buzdolabı; kalan her şey sade.
