# Fridgely

Buzdolabı takip uygulaması. Kotlin + Jetpack Compose.

## Kurulum
1. Android Studio'da **Empty Activity** (Compose) projesi aç: ad `Fridgely`, paket `com.fridgely.app`, minSdk 26.
2. Bu klasördeki dosyaları projenin üzerine kopyala (MainActivity değişecek).
3. Sürüm kataloğuna Navigation Compose ekle. Room, KSP ve DataStore veri katmanı yazılırken eklenecek.
4. Projeyi derle, sonra VS Code'da aç. Derleme: `./gradlew assembleDebug`.

## Belgeler
- `docs/MIMARI.md`: katmanlar, klasörler, isimlendirme, iş bölümü
- `docs/API.md`: istek/yanıt şemaları ve hata durumları
- `docs/EKRANLAR.md`: ekran akışları ve tasarım
