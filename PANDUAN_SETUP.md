# FinMates - Panduan Setup Database (Firebase)

Aplikasi ini memakai **offline-first**: SQLite lokal adalah sumber data utama, lalu disinkronkan
otomatis ke **Firebase Firestore** lewat **WorkManager** begitu internet tersedia.

## 1. Siapkan Firebase (sekali saja)
1. Buka https://console.firebase.google.com -> **Add project**.
2. **Add app -> Android**, package name: `com.example.utsmobileaplikasion`.
3. Unduh `google-services.json`, taruh di folder **`app/`** (sejajar `app/build.gradle.kts`).
4. **Build -> Authentication -> Get started -> Sign-in method -> Email/Password -> Enable.**
5. **Build -> Firestore Database -> Create database** (pilih lokasi terdekat, mulai dengan *production mode*).
6. Tab **Rules**, tempel aturan ini lalu **Publish** (tiap user hanya bisa akses datanya sendiri):

```
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /users/{userId}/{document=**} {
      allow read, write: if request.auth != null && request.auth.uid == userId;
    }
  }
}
```
7. (Opsional) **Authentication -> Templates -> Password reset**: ubah bahasa ke Indonesia.
8. Di Android Studio: **File -> Sync Project with Gradle Files**, lalu Run.

Tanpa `google-services.json`, aplikasi tetap bisa dibuka tapi login menampilkan pesan
"Firebase belum disiapkan" (tidak crash).

## 2. Alur uji (sekaligus alur video demo)
1. **Daftar 3 akun** (user1, user2, user3) dengan email asli, password minimal 6 karakter.
2. Login, tambah transaksi / budget / mates / split bill / tagihan -> cek di Firestore Console:
   `users/{uid}/records/...` terisi.
3. **Lupa password**: isi email di layar Login, ketuk "Lupa password?" -> cek email (juga folder spam).
4. **Sidik jari**: Profil -> aktifkan *Kunci Biometrik* (butuh sidik jari terdaftar di HP/emulator).
   Tutup aplikasi sepenuhnya, buka lagi -> layar Login -> "Masuk dengan sidik jari".
5. **Kamera & galeri**: Profil -> ketuk avatar -> "Ambil Foto dari Kamera" (izin kamera diminta) /
   "Pilih dari Galeri Foto".
6. **Offline -> online**: nyalakan mode pesawat, tambah/ubah/hapus data (indikator di atas berubah
   jadi "Offline - N menunggu sinkron"), matikan mode pesawat -> indikator berubah ke "Tersinkron"
   otomatis dan data muncul di Firestore.
7. **Banyak perangkat**: login akun yang sama di HP lain -> data ikut muncul (pull dari Firestore).

## 3. Arsitektur singkat (untuk dijelaskan ke dosen)
- `ui/screens` (Compose) -> `FinMatesViewModel` -> `FinRepository` -> `LocalDb` (SQLite) + `RemoteDataSource` (Firestore).
- UI hanya membaca state dari ViewModel, yang selalu dimuat dari SQLite lokal.
- Penulisan: simpan ke SQLite dengan status *pending* -> `SyncWorker` (constraint: ada internet) mengirim
  ke Firestore -> tandai *synced*. Hapus memakai penanda *pending delete* dulu.
- **Strategi konflik**: *last-write-wins* berdasarkan `updated_at`. Id data = UUID dan id dokumen
  Firestore = `kind__uuid`, jadi sync berulang tidak membuat data ganda.
- Sesi login disimpan otomatis oleh Firebase Auth.

## 4. Perbaikan bug yang dilakukan
- Login/Register/Sidik jari/Kamera/Galeri/Lupa password sebelumnya hanya simulasi -> kini sungguhan.
- ID `size + 1` (bisa kembar setelah hapus) -> UUID.
- Pembagian dengan limit budget 0 (progress bar bisa error) -> dijaga.
- Menghapus transaksi pengeluaran tidak mengembalikan angka "terpakai" di budget -> kini dikembalikan.
- Menambah tagihan rutin langsung mencatat pengeluaran, lalu mencatat lagi saat dibayar (terhitung dua kali) -> hanya saat dibayar.
- Label "Hari ini/Kemarin" yang tersimpan tidak pernah berubah -> dihitung ulang dari waktu pembuatan.
- Logout tidak menghapus data di layar -> data direset, tiap akun punya data sendiri.
- Toggle notifikasi tidak berpengaruh ke peringatan budget -> kini dihormati.
- Data dummy dihapus; akun baru mendapat 4 kategori budget awal.

## 5. Sebelum dikumpulkan
- Hapus folder `build/` dan `.gradle/`; jangan sertakan `local.properties`.
- Build APK: **Build -> Build Bundle(s)/APK(s) -> Build APK(s)**.
- Ganti nama zip sesuai format soal: `[NamaKelompok]_[NamaApp].zip`.
