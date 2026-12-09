package com.yangpentinglulus.perpustakaan

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.yangpentinglulus.perpustakaan.api.ApiConfig
import com.yangpentinglulus.perpustakaan.databinding.ActivityTambahPerpustakaanBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException
import java.net.SocketTimeoutException

class TambahPerpustakaanActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTambahPerpustakaanBinding

    private fun parseErrorMessage(response: Response<*>): String {
        return try {
            val raw = response.errorBody()?.string()
            if (raw.isNullOrEmpty()) return response.message()
            JSONObject(raw).optString("message", response.message())
        } catch (_: Exception) {
            response.message()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTambahPerpustakaanBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.title = "Tambah Peminjaman"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        binding.btnSimpan.setOnClickListener {
            simpan()
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    private fun simpan() {
        val kd = binding.etKdPeminjaman.text.toString().trim()
        val anggotaId = binding.etAnggotaId.text.toString().trim()
        val bukuId = binding.etBukuId.text.toString().trim()
        val tglPinjam = binding.etTanggalPinjam.text.toString().trim()
        val tglKembali = binding.etTanggalKembali.text.toString().trim()
        val status = binding.etStatus.text.toString().trim()

        if (kd.isEmpty() || anggotaId.isEmpty() || bukuId.isEmpty() || tglPinjam.isEmpty() || tglKembali.isEmpty() || status.isEmpty()) {
            Toast.makeText(this, "Lengkapi KD, Aggota ID, Buku Id, Tggl Pinjam, Tggl Kembali, dan Status",Toast.LENGTH_SHORT).show()
            return
        }
        if (kd.length < 6 || kd.length > 10) {
            binding.etKdPeminjaman.error = "Kd peminjaman minimal 6-10 karakter"
            return
        }
        if (anggotaId.toIntOrNull() == null) {
            binding.etAnggotaId.error = "Anggota ID harus angka"
            return
        }
        if (bukuId.toIntOrNull() == null) {
            binding.etBukuId.error = "Buku ID harus angka"
            return
        }
        if (tglKembali < tglPinjam) {
            Toast.makeText(this,"Tanggal kembali tidak boleh sebelum tanggal pinjam",Toast.LENGTH_SHORT).show()
            return
        }

        // Kunci tombol agar tidak double-click
        binding.btnSimpan.isEnabled = false
        binding.btnSimpan.text = "Menyimpan..."
        binding.progressBar.visibility = View.VISIBLE

        lifecycleScope.launch {
            try {
                val body = mapOf(
                    "kd_peminjaman" to kd,
                    "anggota_id" to anggotaId,
                    "buku_id" to bukuId,
                    "tanggal_pinjam" to tglPinjam,
                    "tanggal_kembali" to tglKembali,
                    "status" to status
                )

                val response = withContext(Dispatchers.IO) {
                    ApiConfig.getApiService().addPerpustakaan(body)
                }

                // Kalau sukses
                if (response.isSuccessful && response.body()?.status == true) {
                    Toast.makeText(this@TambahPerpustakaanActivity, "Tersimpan", Toast.LENGTH_SHORT).show()
                    setResult(RESULT_OK) // pemicu refresh di MainActivity
                    finish()
                } else {
                    // Gagal, kembalikan code dan pesan dari server
                    val code = response.code()
                    val msg = if (response.body() != null) {
                        response.body()?.message ?: response.message()
                    } else {
                        parseErrorMessage(response)
                    }
                    Toast.makeText(
                        this@TambahPerpustakaanActivity,
                        "Gagal ($code): $msg",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } catch (e: SocketTimeoutException) {
                Toast.makeText(this@TambahPerpustakaanActivity, "Timeout — periksa IP & port server", Toast.LENGTH_LONG).show()
            } catch (e: IOException) {
                Toast.makeText(this@TambahPerpustakaanActivity, "Gagal terhubung (${e.localizedMessage})", Toast.LENGTH_LONG).show()
            } catch (e: HttpException) {
                Toast.makeText(this@TambahPerpustakaanActivity, "Kesalahan HTTP (${e.code()})", Toast.LENGTH_LONG).show()
            } catch (e: Exception) {
                Toast.makeText(this@TambahPerpustakaanActivity, "Terjadi kesalahan (${e.localizedMessage})", Toast.LENGTH_LONG).show()
            } finally {
                binding.btnSimpan.isEnabled = true
                binding.btnSimpan.text = "SIMPAN"
                binding.progressBar.visibility = View.GONE
            }
        }
    }
}