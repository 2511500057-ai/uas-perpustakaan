package com.yangpentinglulus.perpustakaan

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.yangpentinglulus.perpustakaan.api.ApiConfig
import com.yangpentinglulus.perpustakaan.databinding.ActivityEditPerpustakaanBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.Response
import org.json.JSONObject
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException

class EditPerpustakaanActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_ID = "EXTRA_ID"
        const val EXTRA_KD_PEMINJAMAN = "EXTRA_KD_PEMINJAMAN"
        const val EXTRA_NAMA_ANGGOTA = "EXTRA_NAMA_ANGGOTA"
        const val EXTRA_JUDUL_BUKU = "EXTRA_JUDUL_BUKU"
        const val EXTRA_TANGGAL_PINJAM = "EXTRA_TANGGAL_PINJAM"
        const val EXTRA_TANGGAL_KEMBALI = "EXTRA_TANGGAL_KEMBALI"
        const val EXTRA_STATUS = "EXTRA_STATUS"
    }

    private lateinit var binding: ActivityEditPerpustakaanBinding
    private var perpustakaanId: String = ""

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
        binding = ActivityEditPerpustakaanBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.title = "Edit Peminjaman"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        // Pre-fill dari Intent (dikirim MainActivity saat klik Edit)
        perpustakaanId = intent.getStringExtra(EXTRA_ID).orEmpty()
        binding.tvIdInfo.text = "ID: $perpustakaanId"
        binding.etKdPeminjaman.setText(intent.getStringExtra(EXTRA_KD_PEMINJAMAN).orEmpty())
        binding.etTanggalPinjam.setText(intent.getStringExtra(EXTRA_TANGGAL_PINJAM).orEmpty())
        binding.etTanggalKembali.setText(intent.getStringExtra(EXTRA_TANGGAL_KEMBALI).orEmpty())
        binding.etStatus.setText(intent.getStringExtra(EXTRA_STATUS).orEmpty())
        // anggota_id dan buku_id tidak dikembalikan server (hanya nama), jadi dikosongkan
        // user isi manual sesuai tabel anggota dan buku; lihat catatan layout

        if (perpustakaanId.isEmpty()) {
            Toast.makeText(this, "ID tidak valid",Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        binding.btnSimpan.setOnClickListener {
            update()
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    private fun update() {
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

        binding.btnSimpan.isEnabled = false
        binding.btnSimpan.text = "Mengupdate..."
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
                    ApiConfig.getApiService().updatePerpustakaan(perpustakaanId, body)
                }
                if (response.isSuccessful && response.body()?.status == true) {
                    Toast.makeText(this@EditPerpustakaanActivity,"Diupdate", Toast.LENGTH_SHORT).show()
                    setResult(RESULT_OK)
                    finish()
                } else {
                    val code = response.code()
                    val msg = if (response.body() != null) {
                        response.body()?.message ?: response.message()
                    } else {
                        parseErrorMessage(response)
                    }
                    Toast.makeText(
                        this@EditPerpustakaanActivity,
                        "Gagal ($code): $msg",
                        Toast.LENGTH_LONG
                    ).show()
                }
            } catch (e: SocketTimeoutException) {
                Toast.makeText(this@EditPerpustakaanActivity, "Timeout — periksa IP & port",Toast.LENGTH_LONG).show()
            } catch (e: IOException) {
                Toast.makeText(this@EditPerpustakaanActivity, "Gagal terhubung (${e.localizedMessage})",Toast.LENGTH_LONG).show()
            } catch (e: HttpException) {
                Toast.makeText(this@EditPerpustakaanActivity, "Kesalahan HTTP (${e.code()})",Toast.LENGTH_LONG).show()
            } catch (e: Exception) {
                Toast.makeText(this@EditPerpustakaanActivity, "Terjadi kesalahan (${e.localizedMessage})",Toast.LENGTH_LONG).show()
            } finally {
                binding.btnSimpan.isEnabled = true
                binding.btnSimpan.text = "UPDATE"
                binding.progressBar.visibility = View.GONE
            }
        }
    }
}