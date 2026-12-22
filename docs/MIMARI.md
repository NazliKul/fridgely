# Mimari

MVVM + Clean Architecture, tek modül, özellik bazlı paketler.

    UI (Screen) -> ViewModel -> Repository arayüzü (domain) <- RepositoryImpl (data) -> Room / DataStore

- `domain` saf Kotlin'dir; Android, Compose veya Room import etmez.
- `ui` yalnızca `domain` görür, `data` katmanını görmez.
- Bağımlılıklar elle kurulur (`di/AppContainer`). Hilt yok.
- Veriler ilk sürümde cihazda tutulur. Sunucuya geçilirse yalnızca `data` katmanı değişir.

## Klasörler (com.fridgely.app)

    core/theme, core/components     ortak tema ve bileşenler
    domain/model, domain/repository, domain/rules
    data/local, data/repository     Room, DataStore, uygulamalar
    di/                             AppContainer
    navigation/                     Routes, AppNavHost
    feature/splash, home, fridge, freezer          (ben)
    feature/auth, admin, account, suggestions      (arkadaşım)

Her özellik klasöründe: `XScreen.kt`, `XViewModel.kt`, `XUiState.kt`, gerekirse `components/`.

## İsimlendirme
- Kod İngilizce, kullanıcıya görünen metinler Türkçe ve `strings.xml` içinde.
- Sınıf ve composable: `PascalCase`. Fonksiyon ve değişken: `camelCase`. Sabit: `UPPER_SNAKE`.
- `FridgeScreen`, `FridgeViewModel`, `FridgeUiState`, `FridgeItemRepository`, `RoomFridgeItemRepository`, `FoodItemEntity`, `LoginRequest`.
- Kaynaklar: `ic_account`, `img_fridge`, metin anahtarı `fridge_empty_title`.

## Ekran kalıbı
- ViewModel tek bir `StateFlow<XUiState>` yayınlar.
- `XRoute` ViewModel'i bağlar, `XScreen(state, onAction)` durumsuzdur ve Preview içerir.
- Her liste ekranında dört durum: yükleniyor, boş, dolu, hata.

## Git ve iş bölümü
- `main` her zaman derlenir. Dallar: `feature/fridge`, `feature/auth` gibi. PR ile birleştir.
- Ortak dosyalar (`core`, `domain`, `navigation`, `di`, Gradle) benim sorumluluğumda; değişiklik önce konuşulur.
- Arkadaşım ekranını `feature/...` içinde yazar; `AppNavHost` hazır çağrıları kullanır, imzaları değiştirmez.
- Commit: `feat(auth): giriş ekranı`, `fix(fridge): ...`
