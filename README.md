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

---

## Authentication & Secure Session (Pertemuan 10)

Proyek ini tetap menggunakan aplikasi TruthMedia dari Pertemuan 9. Provider yang dipilih adalah `FakeAuthProvider`, sehingga tugas berfokus pada arsitektur sesi tanpa meminta kredensial OAuth atau backend baru. Provider menerima username yang tidak kosong dan password minimal empat karakter; ini hanya simulasi lokal, bukan verifikasi identitas.

### Batas Auth dan Navigasi

* `AuthState` mewakili `Loading`, `SignedOut`, `SignedIn`, dan `Error`.
* `AuthRepository` mengikuti pola repository yang sudah dipakai project dan menjadi boundary untuk pemulihan sesi, sign-in, sign-out, serta simulasi 401. Provider fake berada sebagai implementasi internal di file repository yang sama.
* `AuthViewModel` mengekspos `StateFlow<AuthState>` read-only dan menangani aksi UI.
* Saat cold launch tanpa sesi, state berubah dari `Loading` ke `SignedOut` dan hanya `AuthGraph` yang dibuat. `MainGraph` berisi daftar post, detail post, dan profil user, dan hanya dibuat ketika state `SignedIn`.
* Manifest tidak mendaftarkan deep link ke layar protected. Saat signed out, route protected juga tidak ada di graph aktif, sehingga navigasi internal tidak dapat membukanya.

### Perlakuan Sesi dan Token

Sesi dan nilai token simulasi hanya disimpan di memori proses. Session tidak `Parcelable`, tidak ditulis ke DataStore/Room, dan token tidak ditampilkan di UI atau dicetak ke Logcat. Sesi hilang setelah proses aplikasi dihentikan; aplikasi kembali meminta sign-in. Provider ini hanya untuk praktikum dan tidak membuktikan identitas pengguna seperti autentikasi backend/OAuth.

Menu **Session** pada header menyediakan simulasi 401. Setiap simulasi hanya menjalankan satu permintaan refresh. Refresh berhasil memperbarui sesi dan simulasi berikutnya tetap dapat berhasil; refresh yang ditolak menghapus sesi dan kembali ke sign-in. Tidak ada retry rekursif sehingga refresh tidak berulang dalam satu simulasi.

### Pemeriksaan Manual

1. Hapus data aplikasi atau lakukan cold launch tanpa sesi; layar sign-in harus tampil.
2. Masukkan password kurang dari empat karakter; sign-in harus gagal dan tetap di AuthGraph. Password empat karakter atau lebih menjalankan simulasi sign-in.
3. Setelah sign-in, daftar post dan detail protected dapat dibuka. Putar perangkat; state sesi tetap signed in.
4. Pilih **Session → Simulate 401 (refresh succeeds)**; sesi pulih dan MainGraph tetap terbuka. Ulangi simulasi sukses; sesi tetap signed in karena setiap simulasi mewakili 401 baru.
5. Sign in kembali, pilih **Session → Simulate 401 (refresh rejected)**; sesi dihapus dan AuthGraph tampil.
6. Sign in lalu pilih **Session → Logout**; sesi dihapus dan layar sign-in tampil. Tombol Back tidak mengembalikan protected screen.
7. Dengan cache post kosong dan internet mati, periksa pesan error dan tombol Retry pada layar post.

## Lokasi Saya — Catatan Belanja (Pertemuan 11)

Kartu **Lokasi Saya** bertema catatan belanja pada layar utama membuka halaman lokasi. Pengguna dapat menulis nama toko dan meminta estimasi koordinat perangkat. Fitur ini menggunakan `ACCESS_COARSE_LOCATION` saja, meminta izin setelah tombol ditekan, dan membaca lokasi satu kali melalui `FusedLocationProviderClient.getCurrentLocation()` dengan prioritas seimbang. Koordinat dibulatkan untuk tampilan dan tidak disimpan atau dikirim ke server.

Kode mengikuti struktur fitur yang sudah digunakan project:

* `data/repository/LocationRepository.kt` menjadi batas akses Google Play services, memeriksa izin, dan menangani hasil kosong atau exception.
* `ui/location/LocationViewModel.kt` mengekspos state melalui `StateFlow`; `LocationRoute.kt` menangani permission launcher dan sinkronisasi izin saat layar kembali aktif.
* `ui/location/LocationScreen.kt` menampilkan state idle, loading, sukses, izin ditolak, dan lokasi tidak tersedia.
* `navigation/AppNavigation.kt` mendaftarkan destination yang hanya tersedia di graph saat pengguna signed in.

Dependency lokasi sudah dideklarasikan melalui version catalog sebagai `com.google.android.gms:play-services-location:21.4.0`.

### Pemeriksaan manual lokasi

1. Buka kartu **Lokasi toko**, tekan **Lokasi Saya**, lalu izinkan lokasi perkiraan. Halaman harus menampilkan estimasi latitude dan longitude.
2. Tolak permintaan izin. Halaman harus menampilkan status izin ditolak dan tetap dapat digunakan tanpa crash.
3. Matikan layanan lokasi (atau kosongkan lokasi emulator), lalu coba lagi. Halaman harus menampilkan status lokasi tidak tersedia dan tombol dapat dicoba kembali.
4. Kembali ke halaman utama, ubah izin aplikasi lewat Settings, lalu buka **Lokasi Saya** lagi. Halaman membaca ulang izin ketika aktif; lokasi baru hanya diambil setelah tombol ditekan.
