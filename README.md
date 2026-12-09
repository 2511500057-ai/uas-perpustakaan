# 📚 TEMA: Perpustakaan

## 1. Deskripsi Project

Aplikasi Perpustakaan merupakan aplikasi Android berbasis Kotlin yang digunakan untuk mengelola data peminjaman buku melalui REST API. Aplikasi ini memiliki fitur menampilkan, mencari, melihat detail, menambahkan, mengubah, dan menghapus data peminjaman.

## 2. Anggota

| No. | NIM | Nama Anggota | Tugas / Kontribusi |
|:---:|---|---|---|
| 1 | 2511500061 | Muhammad Azka Nazhan | Membuat ApiConfig dan ApiInterface, PerpustakaanResponse, item_perpustakaan.xml  |
| 2 | 2511500063 | Galang Nurhafizd | Membuat PerpustakaanAdapter, Membuat GET list/search/detail pada MainActivity, activity_main.xml |
| 3 | 2511500041 | Argya Zahran Dwiputra Sodikin | Membuat EditPerpustakaanActivity, activity_edit_perpustakaan.xml, PUT dan DELETE pada MainActivity |
| 4 | 2511500057 | Steven Marcelino |  Membuat TambahPerpustakaanActivity, activity_tambah_perpustakaan.xml, Menambahkan screenshot, POST pada MainActivity ,Membuat readme |

## 3. Link repo REST API dan nama endpoint utama yang dipakai

Link repo REST API : https://github.com/2511500057-ai/uts-perpustakaan

Nama ENDPOINT : api/peminjaman.php

## 4. Tabel mapping field 

| Jenis | Field API | Keterangan |
|---|---|---|
| Field utama | `kd_peminjaman` | Kode peminjaman yang ditampilkan pada daftar |
| Field unik | `kd_peminjaman` | Kode peminjaman harus unik |
| Field FK | `anggota_id` | ID anggota yang dikirim ke API |
| Field FK | `buku_id` | ID buku yang dikirim ke API |
| Field relasi | `nama_anggota` | Nama anggota dari JOIN |
| Field relasi | `judul_buku` | Judul buku dari JOIN |

Pada form Tambah dan Edit, pengguna mengirimkan ID anggota dan ID buku. Pada daftar peminjaman, aplikasi menampilkan nama anggota dan judul buku dari hasil JOIN.

## 5. BASE_URL yang dipakai dan Perangkat yang digunakan

BASE_URL : http://10.0.2.2/uts-perpustakaan/api/

Perangkat yang digunakan : Emulator (Pixel 6)

## 6. Cara Menjalankan Aplikasi

1. Jalankan Laragon.
2. Aktifkan Apache dan MySQL.
3. Pastikan database `perpustakaan` sudah diimpor menggunakan `database/schema.sql` dari repository REST API.
4. Pastikan REST API dapat diakses melalui browser atau Postman.
5. Buka project Android menggunakan Android Studio.
6. Pastikan BASE_URL sudah sesuai dengan alamat server.
7. Jalankan aplikasi menggunakan Android Emulator.

## 7. Daftar Screenshot

Screenshot pengujian aplikasi terdapat pada folder `screenshots/`.

| Nama File |
|---|
| `01-koneksi.png` |
| `02-list.png` |
| `03-detail.png` |
| `04-form-tambah.png` |
| `05a-post-201.png` |
| `05b-post-201.png` |
| `06a-put-form.png` |
| `06b-put-toast.png` |
| `06c-put-200.png` |
| `07a-delete-dialog.png` |
| `07b-delete-200.png` |
| `07c-delete-list.png` |
| `08-gagal-409.png` | 

## 8. Penjelasan kasus gagal 409

Terjadi error 409 Conflict karena kode peminjaman yang dimasukkan sudah terdaftar di database sehingga tidak dapat ditambahkan kembali dan kode peminjaman merupakan unique key.