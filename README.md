# TruthMedia Application

Aplikasi Android berbasis **Jetpack Compose**, **Navigation Compose (Type-Safe Navigation)**, **Retrofit & Kotlinx Serialization**, **Architecture Components (ViewModel & StateFlow)**, dan **Material 3** untuk menampilkan dan mengelola postingan serta detail profil pengguna yang bersumber dari API **JSONPlaceholder**.

Aplikasi ini menerapkan arsitektur Android modern (**UI Layer + ViewModel + StateFlow + Repository**) dengan prinsip *Unidirectional Data Flow* (UDF), pemisahan antara *Stateful Route* dan *Stateless Screen*, serta penanganan *UI State* yang komprehensif (*Loading*, *Success*, *Empty*, *Error*).

---

## 1. Tentang Aplikasi

**TruthMedia** adalah aplikasi pembaca artikel/postingan berita sederhana yang mengambil data dari REST API publik [JSONPlaceholder](https://jsonplaceholder.typicode.com/).

### Fitur Utama
* 📜 **Daftar Postingan (Posts List)**: Menampilkan daftar postingan secara vertikal (`LazyColumn`) beserta judul, nama pembuat, dan ringkasan isi di `PostScreen`.
* 📖 **Detail Postingan (Post Detail)**: Menampilkan postingan lengkap beserta informasi penulis pada `PostDetailScreen`. Pengguna dapat mengeklik nama penulis untuk melihat profil lengkapnya.
* 👤 **Detail Pengguna (User Detail)**: Menampilkan profil pengguna mencakup Informasi Kontak (Email, Phone, Website), Perusahaan (Company Name, Catch Phrase, BS), dan Alamat Lengkap (Street, Suite, City, Zipcode, Geo Location) pada `UserDetailScreen`.
* 🌐 **Integrasi REST API (Retrofit & Kotlinx Serialization)**: Mengambil data dari REST API (`/posts`, `/posts/{id}`, `/users`, `/users/{id}`) menggunakan client HTTP Retrofit2 dan konverter `kotlinx.serialization`.
* 🧭 **Type-Safe Navigation**: Navigasi antar layar yang aman tipe data menggunakan rute `@Serializable` (`Post`, `PostDetailRoute(id: Int)`, `UserDetailRoute(id: Int)`).
* ⚡ **ViewModel & StateFlow Architecture**: State UI dikelola oleh ViewModel masing-masing layar (`PostViewModel`, `PostDetailViewModel`, `UserDetailViewModel`) dan diekspos sebagai `StateFlow` yang *lifecycle-aware* (`collectAsStateWithLifecycle()`).
* 🔄 **UI State & Error Handling**: Penanganan state UI yang tangguh menggunakan *sealed interface* (`Loading`, `Success`, `Empty`, `Error`) lengkap dengan tombol *Retry* jika terjadi gangguan jaringan.

---

## 2. Arsitektur & Struktur Kode

Struktur kode proyek terorganisasi ke dalam beberapa package utama di [app/src/main/java/com/example/myapplication](app/src/main/java/com/example/myapplication):

```
com.example.myapplication/
├── MainActivity.kt               # Activity Utama (Edge-to-Edge & Theme setup)
├── MyApplication.kt              # Application Class (Inisialisasi Lazy Repositories)
├── data/
│   ├── remote/
│   │   └── JsonPlaceholderApiService.kt # Service Interface & Builder Retrofit
│   └── repository/
│       ├── PostRepository.kt     # Repository mengambil daftar dan detail post
│       ├── SettingRepository.kt  # Repository pengaturan aplikasi
│       └── UserRepository.kt     # Repository mengambil data user/pengguna
├── model/
│   ├── Post.kt                   # Model data Post
│   ├── PostDetail.kt             # Model data PostDetail (dengan relasi User)
│   └── User.kt                   # Model data User, Address, Company, Geo
├── navigation/
│   └── AppNavigation.kt          # Setup NavHost & Type-Safe Routes
└── ui/
    ├── App.kt                    # Container utama aplikasi (AppHeader + AppNavigation)
    ├── components/
    │   ├── AppHeader.kt          # Top App Bar / Header ("TruthMedia")
    │   └── PostCard.kt           # Card komponen item post di daftar
    ├── post/                     # Fitur Daftar Post (Post List)
    │   ├── PostRoute.kt          # Stateful Route: ViewModel & Lifecycle state collection
    │   ├── PostScreen.kt         # Stateless Screen: Tampilan UI (LazyColumn & State handling)
    │   ├── PostUiState.kt        # UI State (Loading, Success, Empty, Error)
    │   └── PostViewModel.kt      # State Holder: Memuat post dan user terkait
    ├── postdetail/               # Fitur Detail Post
    │   ├── PostDetailRoute.kt    # Stateful Route
    │   ├── PostDetailScreen.kt   # Stateless Screen
    │   ├── PostDetailUiState.kt  # UI State
    │   └── PostDetailViewModel.kt# State Holder: Memuat detail post & info user
    └── userdetail/               # Fitur Detail Profil User
        ├── UserDetailRoute.kt    # Stateful Route
        ├── UserDetailScreen.kt   # Stateless Screen
        ├── UserDetailUiState.kt  # UI State
        └── UserDetailViewModel.kt# State Holder: Memuat data profil user
```

### Data Layer & Repository
* **`JsonPlaceholderApiService`** ([JsonPlaceholderApiService.kt](app/src/main/java/com/example/myapplication/data/remote/JsonPlaceholderApiService.kt)): Mengonfigurasi Retrofit2 dengan `kotlinx-serialization-json` converter untuk berkomunikasi dengan API JSONPlaceholder.
* **`PostRepository`** ([PostRepository.kt](app/src/main/java/com/example/myapplication/data/repository/PostRepository.kt)): Menyediakan fungsi asynchronous `getPosts()` dan `getPostDetail(postId)` yang menggabungkan data post dengan data pembuatnya.
* **`UserRepository`** ([UserRepository.kt](app/src/main/java/com/example/myapplication/data/repository/UserRepository.kt)): Menyediakan fungsi `getUsers()` dan `getUserById(userId)`.

### Navigasi (Type-Safe Navigation)
* **`AppNavigation()`** ([AppNavigation.kt](app/src/main/java/com/example/myapplication/navigation/AppNavigation.kt)): Mengatur `NavHost` dengan rute type-safe:
  - `Post`: Layar utama daftar postingan.
  - `PostDetailRoute(id)`: Layar detail postingan berdasarkan ID post.
  - `UserDetailRoute(id)`: Layar detail profil pengguna berdasarkan ID user.

### Pola Arsitektur UI Layer & ViewModel

Setiap layar UI mengikuti pola arsitektur Android modern:

1. **`UiState` (Immutable State)**: `sealed interface` yang mewakili kondisi UI (`Loading`, `Success`, `Empty`, `Error`).
2. **`ViewModel` (State Holder)**: Memproses pengambilan data dari Repository via Kotlin Coroutines (`viewModelScope`) dan mempublikasikan hasilnya melalui `MutableStateFlow` / `StateFlow`.
3. **`Route` (Stateful Composable)**: Menghubungkan ViewModel dengan Compose, mengonsumsi state dengan `collectAsStateWithLifecycle()`, serta meneruskan callback event dan navigasi.
4. **`Screen` (Stateless Composable)**: Bertanggung jawab murni pada tampilan UI sesuai `UiState` yang diterima.

---

## 3. Cara Menjalankan

### Prasyarat
* **Android Studio**: Android Studio Ladybug (2024.2.1) atau versi yang lebih baru.
* **JDK**: Java Development Kit (JDK) 11 atau lebih baru.
* **Min SDK**: Level 24 (Android 7.0 Nougat).
* **Target / Compile SDK**: Level 35/37 (Android 15).
* **Koneksi Internet**: Diperlukan untuk melakukan HTTP request ke API JSONPlaceholder.

### Langkah-Langkah

1. **Buka Project**  
   Buka Android Studio, pilih **Open**, lalu arahkan ke direktori project ini.

2. **Sinkronisasi Gradle**  
   Tunggu hingga proses *Gradle Sync* selesai (atau pilih **File > Sync Project with Gradle Files**).

3. **Jalankan Aplikasi**  
   * Hubungkan perangkat Android fisik (dengan *USB Debugging* aktif) atau jalankan **Android Virtual Device (AVD)**.
   * Pastikan konfigurasi *Run* mengarah pada modul **`app`**.
   * Klik tombol **Run** (▶️) atau tekan `Shift + F10`.

4. **Menjalankan via Command Line (CLI)**  
   ```bash
   # Build APK Debug
   ./gradlew assembleDebug

   # Install APK ke perangkat/emulator
   ./gradlew installDebug
   ```
