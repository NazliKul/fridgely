# Veri sözleşmesi

İlk sürümde sunucu yok: aşağıdaki şemalar repository girdi ve çıktılarıdır. Aynı şemalar ileride REST uçlarına birebir taşınabilir (`/api/v1`, `Authorization: Bearer <token>`).

| İşlem | İstek | Başarılı yanıt | Hatalar |
|---|---|---|---|
| POST /auth/register | `{fullName,email,password}` | `201 {token,user}` | VALIDATION, EMAIL_TAKEN |
| POST /auth/login | `{email,password}` | `200 {token,user}` | VALIDATION, INVALID_CREDENTIALS |
| POST /auth/logout | yok | `204` | UNAUTHORIZED |
| GET /me | yok | `200 user` | UNAUTHORIZED |
| GET /items?compartment=FRIDGE | yok | `200 [item]` | UNAUTHORIZED |
| POST /items | `itemInput` | `201 item` | VALIDATION |
| PUT /items/{id} | `itemInput` | `200 item` | VALIDATION, NOT_FOUND |
| DELETE /items/{id} | yok | `204` | NOT_FOUND |
| GET /suggestions | yok | `200 [{title,usedItemIds,missing}]` | UNAUTHORIZED |
| GET /admin/users | yok | `200 [user]` | FORBIDDEN |
| GET, PUT /admin/settings | `settings` | `200 settings` | FORBIDDEN, VALIDATION |

```json
user      {"id":"u1","fullName":"Ahmet Yılmaz","email":"a@x.com","role":"USER"}
itemInput {"name":"Maydanoz","category":"VEGETABLE","compartment":"FRIDGE",
           "purchasedAt":"2026-12-20","expiresAt":"2026-12-25",
           "usedPercent":30,"freshness":"GOOD"}
item      itemInput + {"id":"i1","ownerId":"u1"}
settings  {"expiryWarningDays":2,"registrationOpen":true}
error     {"code":"VALIDATION","message":"...","fields":{"email":"Geçerli bir e-posta yaz"}}
```

`freshness` (FRESH, GOOD, WILTING) yalnızca taze ürünlerde dolu, diğerlerinde `null`. Alınalı geçen gün saklanmaz, `purchasedAt` üzerinden hesaplanır.

## Doğrulama
- Ad soyad en az 2 karakter; e-posta geçerli ve benzersiz; parola en az 8 karakter, harf ve rakam.
- `usedPercent` 0-100; `expiresAt >= purchasedAt`; `expiryWarningDays` 0-14.

## Güvenlik
- Parola asla düz metin saklanmaz: kullanıcıya özel salt ile PBKDF2.
- `user` yanıtında parola veya hash bulunmaz; admin de göremez.
- Admin kayıt ekranından oluşturulamaz; hazır bir hesap olarak eklenir (bilgileri repoya yazılmaz).

## Hata durumları ve ekranda karşılığı
| Kod | Mesaj | Davranış |
|---|---|---|
| VALIDATION | alanın kendi mesajı | alanın altında göster |
| EMAIL_TAKEN | Bu e-posta zaten kayıtlı. Giriş yapmayı dene. | e-posta alanı |
| INVALID_CREDENTIALS | E-posta veya parola hatalı. | form üstü |
| UNAUTHORIZED | Oturumun kapandı. Tekrar giriş yap. | Login'e dön |
| FORBIDDEN | Bu sayfaya erişimin yok. | Home'a dön |
| NOT_FOUND | Bu ürün artık dolapta yok. | listeyi yenile |
| NETWORK | Bağlantı kurulamadı. | Tekrar dene düğmesi |
| UNKNOWN | İşlem tamamlanamadı. Tekrar dene. | snackbar |
