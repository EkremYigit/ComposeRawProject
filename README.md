<h1 align="center">Compose Shop</h1>

<p align="center">
  <b>Sahte (mock) veriyle çalışan, tek modüllü bir Jetpack Compose e-ticaret demosu.</b><br/>
  <i>A single-module Jetpack Compose e-commerce demo, powered entirely by mock data.</i>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Kotlin-7F52FF?style=flat-square&logo=kotlin&logoColor=white"/>
  <img src="https://img.shields.io/badge/Jetpack_Compose-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white"/>
  <img src="https://img.shields.io/badge/Material_3-757575?style=flat-square&logo=materialdesign&logoColor=white"/>
  <img src="https://img.shields.io/badge/Hilt-2196F3?style=flat-square&logo=android&logoColor=white"/>
  <img src="https://img.shields.io/badge/Coil-FF6F3C?style=flat-square&logo=coil&logoColor=white"/>
  <img src="https://img.shields.io/badge/Coroutines-7F52FF?style=flat-square&logo=kotlin&logoColor=white"/>
  <img src="https://img.shields.io/badge/Android-3DDC84?style=flat-square&logo=android&logoColor=white"/>
  <img src="https://img.shields.io/badge/Claude_Code-CC785C?style=flat-square&logo=anthropic&logoColor=white"/>
</p>

---

> Bu proje, herhangi bir özel skill veya konfigürasyon kullanılmadan, **tek bir prompt** ile Claude Code (Opus 4.8) tarafından sıfırdan üretilmiştir.
> _Built from scratch by Claude Code (Opus 4.8) in a **single prompt**, with no custom skills or configuration._

---

<details open>
<summary><b>🇹🇷 Türkçe</b></summary>

## Özellikler

| | |
|---|---|
| 🏠 | Tek dikey kaydırmada daralan (collapsing) başlık — banner küçülür, arama çubuğu sabitlenir |
| ↔️ | Yatay listeler: Sana Özel, Flaş İndirim, Kategoriler, Çok Satanlar |
| ⏱️ | Her flaş indirim kartında saniye saniye güncellenen geri sayım |
| ♾️ | "Tüm Ürünler" için sayfalı ızgara — sona yaklaşınca sonraki sayfayı yükler |
| 🔄 | Aşağı çekince yenileme (pull-to-refresh) |
| 🔎 | Yazmayı bırakınca tetiklenen aramada (300 ms debounce) — sonuç yoksa boş-durum |
| 🎛️ | Alttan açılan filtre & sıralama paneli (fiyat aralığı, kategori, sıralama) |
| 🖼️ | Ürün detayı: yatay görsel galerisi + özellikler + dikey yorumlar |
| ❤️ | Animasyonlu favori butonu — tüm uygulamada tutarlı |
| 🛒 | Canlı sepet: adet +/−, çıkar, anlık toplam + üst bardaki rozet |

---

## 🤖 Geliştirmede Kullanılan AI Araçları

| | |
|---|---|
| ![Claude Code](https://img.shields.io/badge/Claude_Code-CC785C?style=flat-square&logo=anthropic&logoColor=white) | Uygulamanın tamamı — mimari, ekranlar, mock veri ve build yapılandırması (tek prompt) |

---

## Mimari

Kod tabanı MVVM ve tek-yönlü veri akışı (UDF) üzerine kuruludur — her ekranın bir `ViewModel`'i ve değişmez bir `UiState`'i vardır; paylaşılan durum (sepet, favoriler) tekil (singleton) repository'lerde tutulur, böylece tüm ekranlarda tek bir doğruluk kaynağı olur.

| Örüntü | Sınıf / Yer | Ne sağlıyor |
|---|---|---|
| **MVVM + UDF** | `*ViewModel` + `*UiState` + `StateFlow` | Durum tek yönde akar; ekran yalnızca state'i çizer |
| **Repository** | `ProductRepository` / `CartRepository` / `FavoritesRepository` | ViewModel'ler veri kaynağını (mock) bilmez |
| **Single Source of Truth** | Singleton repository'lerdeki `StateFlow` | Sepet ve favoriler tüm ekranlarda anında tutarlı |
| **Dependency Inversion** | Hilt — `@HiltViewModel`, `@Singleton`, constructor injection | Bağımlılıklar enjekte edilir; sınıf kendi bağımlılığını kurmaz |
| **State Hoisting** | `ProductCard` / `FavoriteButton` | Bileşenler durumsuz; favori durumu yukarı taşınır |
| **Immutability** | `@Immutable data class`'lar | Güvenli recomposition; value equality |

```
MainActivity (@AndroidEntryPoint)
└── AppNavigation — NavHost
    ├── home              →  HomeScreen           ── HomeViewModel
    ├── product/{id}      →  ProductDetailScreen  ── ProductDetailViewModel
    └── cart              →  CartScreen           ── CartViewModel
                                                        │
                ┌───────────────────────┬───────────────┴───────────────┐
                ▼                       ▼                               ▼
        ProductRepository        CartRepository                FavoritesRepository
        (sayfalama, arama,       (StateFlow<List<CartItem>>)   (StateFlow<Set<Int>>)
         filtre/sıralama)                                            @Singleton
                │
                └──────────  MockProductData  ──────────────────────────────┐
                             120 ürün / 6 kategori / çoklu görsel & yorum    │
                             yapay delay'ler  →  gerçek loading durumları    │
                                                                            ─┘
```

### Klasör Yapısı

```
app/src/main/java/com/example/composerawproject/
├── App.kt                 # @HiltAndroidApp
├── MainActivity.kt        # @AndroidEntryPoint — NavHost'u barındırır
├── data/
│   ├── model/             # Product, Category, Review, CartItem, Filter
│   ├── mock/              # MockProductData — seed'li, tekrarlanabilir katalog
│   └── repository/        # Product / Cart / Favorites (@Singleton)
├── ui/
│   ├── navigation/        # AppNavigation — rota tanımları
│   ├── components/        # ProductCard, AppTopBar, CountdownTimer, RemoteImage…
│   ├── home/              # HomeScreen + HomeViewModel + FilterSortSheet
│   ├── detail/            # ProductDetailScreen + ViewModel
│   ├── cart/              # CartScreen + ViewModel
│   └── theme/             # Material 3 sabit marka paleti
└── util/                  # Fiyat / geri sayım biçimlendirme yardımcıları
```

---

## Teknoloji Yığını

| Katman | Teknoloji |
|---|---|
| UI | Jetpack Compose, Material 3 |
| State | ViewModel + `StateFlow` (UDF), `collectAsStateWithLifecycle` |
| DI | Hilt — `@HiltViewModel`, `@Singleton`, constructor injection (KSP) |
| Navigation | Navigation Compose — `Int` tipli rota argümanı |
| Görseller | Coil — `AsyncImage` + crossfade placeholder |
| Async | Kotlin Coroutines + Flow — `debounce`, `collectLatest`, `stateIn` |
| Veri | Bellek içi mock kaynak + yapay gecikmeler (gerçek backend yok) |
| Build | Gradle KTS + Version Catalog, AGP 8.13, Kotlin 2.0.21, minSdk 24 |

### Öne Çıkan Kararlar

**Tek doğruluk kaynağı — sepet & favoriler**
Sepet ve favoriler tekil repository'lerdeki tek bir `StateFlow`'da yaşar.
Bir ekranda favoriye eklenen ürün, anasayfada ve detayda da anında favori görünür — manuel senkronizasyon yoktur.

**Her ekran için tek kök kaydırma**
Dikey kaydırılan bir `LazyColumn` içine, dikey kaydırılan bir `LazyVerticalGrid` gömülemez (eksen çakışması).
Bu yüzden anasayfa tek bir `LazyColumn`'dur; yatay bölümler `LazyRow` öğeleridir, "Tüm Ürünler" ızgarası ise aynı listede 2'li satırlar olarak çizilir. Detay ekranı da aynı yaklaşımı kullanır (galeri + özellikler + yorumlar tek listede).

**Yapay gecikmeler — görünür yükleme durumları**
Repository metodları 100–900 ms `delay` uygular; böylece placeholder'lar, ilerleme göstergeleri ve sayfa-ekleme spinner'ı gerçekçi şekilde görünür.

**Zengin mock katalog**
~120 ürün, 6 kategori, ürün başına 3–4 görsel ve 5–15 yorum (seed'li ve tekrarlanabilir). Görseller [picsum.photos](https://picsum.photos) üzerinden gerçek uzaktan URL'lerle yüklenir.

---

## Çalıştırma

**Android Studio:** Projeyi aç → Gradle sync → bir emülatör veya cihazda (API 24+) çalıştır. Ürün görselleri için internet bağlantısı gerekir.

**Komut satırı** (cihaz/emülatör bağlıyken):
```bash
./gradlew installDebug
```
Yalnızca derlemek için: `./gradlew :app:assembleDebug`

</details>

---

<details open>
<summary><b>🇬🇧 English</b></summary>

## Features

| | |
|---|---|
| 🏠 | Collapsing header in a single vertical scroll — banner shrinks, search bar pins |
| ↔️ | Horizontal rows: For You, Flash Sale, Categories, Best Sellers |
| ⏱️ | Per-card flash-sale countdown, ticking every second |
| ♾️ | Paginated "All Products" grid — loads the next page near the end |
| 🔄 | Pull-to-refresh |
| 🔎 | Debounced search (300 ms, fires when you stop typing) with empty-state |
| 🎛️ | Filter & sort bottom sheet (price range, category, sort) |
| 🖼️ | Product detail: horizontal image gallery + specs + vertical reviews |
| ❤️ | Animated favorite toggle, consistent across the whole app |
| 🛒 | Live cart: qty +/−, remove, running total + top-bar badge |

---

## 🤖 AI Tools Used in Development

| | |
|---|---|
| ![Claude Code](https://img.shields.io/badge/Claude_Code-CC785C?style=flat-square&logo=anthropic&logoColor=white) | The entire app — architecture, screens, mock data and build setup (single prompt) |

---

## Architecture

The codebase is built on MVVM and unidirectional data flow (UDF) — each screen owns a `ViewModel` and an immutable `UiState`, while shared state (cart, favorites) lives in singleton repositories, giving the whole app one source of truth.

| Pattern | Class / Where | Benefit |
|---|---|---|
| **MVVM + UDF** | `*ViewModel` + `*UiState` + `StateFlow` | State flows one way; the screen only renders it |
| **Repository** | `ProductRepository` / `CartRepository` / `FavoritesRepository` | ViewModels are agnostic of the (mock) data source |
| **Single Source of Truth** | `StateFlow` in singleton repositories | Cart & favorites stay consistent across all screens instantly |
| **Dependency Inversion** | Hilt — `@HiltViewModel`, `@Singleton`, constructor injection | Dependencies are injected, never self-instantiated |
| **State Hoisting** | `ProductCard` / `FavoriteButton` | Components are stateless; favorite state is hoisted up |
| **Immutability** | `@Immutable` data classes | Safe recomposition; value equality |

```
MainActivity (@AndroidEntryPoint)
└── AppNavigation — NavHost
    ├── home              →  HomeScreen           ── HomeViewModel
    ├── product/{id}      →  ProductDetailScreen  ── ProductDetailViewModel
    └── cart              →  CartScreen           ── CartViewModel
                                                        │
                ┌───────────────────────┬───────────────┴───────────────┐
                ▼                       ▼                               ▼
        ProductRepository        CartRepository                FavoritesRepository
        (pagination, search,     (StateFlow<List<CartItem>>)   (StateFlow<Set<Int>>)
         filter/sort)                                                @Singleton
                │
                └──────────  MockProductData  ──────────────────────────────┐
                             120 products / 6 categories / multi image+review│
                             artificial delays  →  real loading states       │
                                                                            ─┘
```

### Folder Structure

```
app/src/main/java/com/example/composerawproject/
├── App.kt                 # @HiltAndroidApp
├── MainActivity.kt        # @AndroidEntryPoint — hosts the NavHost
├── data/
│   ├── model/             # Product, Category, Review, CartItem, Filter
│   ├── mock/              # MockProductData — seeded, reproducible catalog
│   └── repository/        # Product / Cart / Favorites (@Singleton)
├── ui/
│   ├── navigation/        # AppNavigation — route definitions
│   ├── components/        # ProductCard, AppTopBar, CountdownTimer, RemoteImage…
│   ├── home/              # HomeScreen + HomeViewModel + FilterSortSheet
│   ├── detail/            # ProductDetailScreen + ViewModel
│   ├── cart/              # CartScreen + ViewModel
│   └── theme/             # Material 3 fixed brand palette
└── util/                  # Price / countdown formatting helpers
```

---

## Tech Stack

| Layer | Technology |
|---|---|
| UI | Jetpack Compose, Material 3 |
| State | ViewModel + `StateFlow` (UDF), `collectAsStateWithLifecycle` |
| DI | Hilt — `@HiltViewModel`, `@Singleton`, constructor injection (KSP) |
| Navigation | Navigation Compose — typed `Int` route argument |
| Images | Coil — `AsyncImage` + crossfade placeholder |
| Async | Kotlin Coroutines + Flow — `debounce`, `collectLatest`, `stateIn` |
| Data | In-memory mock source with artificial delays (no real backend) |
| Build | Gradle KTS + Version Catalog, AGP 8.13, Kotlin 2.0.21, minSdk 24 |

### Design Highlights

**Single source of truth — cart & favorites**
Cart and favorites live in a single `StateFlow` inside singleton repositories.
A product favorited on one screen instantly appears favorited on home and detail — no manual syncing.

**One root scroll per screen**
A vertically scrolling `LazyVerticalGrid` cannot nest inside a vertically scrolling `LazyColumn` (axis conflict).
So home is a single `LazyColumn`; horizontal sections are `LazyRow` items, and the "All Products" grid is rendered as 2-wide rows in the same list. The detail screen uses the same approach (gallery + specs + reviews in one list).

**Artificial delays — visible loading states**
Repository methods apply a 100–900 ms `delay`, so placeholders, progress indicators and the page-append spinner show up realistically.

**Rich mock catalog**
~120 products, 6 categories, 3–4 images and 5–15 reviews per product (seeded and reproducible). Images load from real remote URLs via [picsum.photos](https://picsum.photos).

---

## Running

**Android Studio:** Open the project → Gradle sync → run on an emulator or device (API 24+). Internet is required for product images.

**Command line** (with a device/emulator connected):
```bash
./gradlew installDebug
```
To build only: `./gradlew :app:assembleDebug`

</details>
