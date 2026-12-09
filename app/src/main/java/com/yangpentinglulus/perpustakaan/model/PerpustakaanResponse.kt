package com.yangpentinglulus.perpustakaan.model

import com.google.gson.annotations.SerializedName

data class PerpustakaanResponse (
    @SerializedName("status")
    val status: Boolean,

    @SerializedName("message")
    val message: String,

    @SerializedName("data")
    val data: List<Perpustakaan>
)

data class Perpustakaan(
    @SerializedName("id")
    val id: String,

    @SerializedName("kd_peminjaman")
    val kdPeminjaman: String,

    @SerializedName("nama_anggota")
    val namaAnggota: String,

    @SerializedName("judul_buku")
    val judulBuku: String,

    @SerializedName("tanggal_pinjam")
    val tanggalPinjam: String,

    @SerializedName("tanggal_kembali")
    val tanggalKembali: String,

    @SerializedName("status")
    val status: String
)

data class PerpustakaanDetailResponse(
    @SerializedName("status")
    val status: Boolean,

    @SerializedName("message")
    val message: String? = null,

    @SerializedName("data")
    val data: Perpustakaan? = null
)

data class PerpustakaanPostResponse(
    @SerializedName("status")
    val status: Boolean,

    @SerializedName("message")
    val message: String? = null,

    @SerializedName("data")
    val data: PostId? = null
)

data class PostId(
    @SerializedName("id")
    val id: String? = null
)