package com.yangpentinglulus.perpustakaan

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.yangpentinglulus.perpustakaan.adapter.PerpustakaanAdapter
import com.yangpentinglulus.perpustakaan.api.ApiConfig
import com.yangpentinglulus.perpustakaan.databinding.ActivityMainBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException
import java.net.SocketTimeoutException
import android.app.Activity
import android.content.Intent
import androidx.activity.result.contract.ActivityResultContracts
import org.json.JSONObject

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: PerpustakaanAdapter

    // buka form, refresh jika form mengembalikan RESULT_OK
    private val tambahLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            loadData()
        }
    }

    // launcher edit, pola sama seperti tambah
    private val editLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) loadData()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupActions()
        loadData()
    }

    private fun setupRecyclerView() {
        adapter = PerpustakaanAdapter(
            onItemClick = { perpustakaan -> showDetail(perpustakaan.id) },
            onEdit = { perpustakaan -> bukaEdit(perpustakaan) },
            onHapus = { perpustakaan -> konfirmasiHapus(perpustakaan) }
        )
        binding.rvPerpustakaan.layoutManager = LinearLayoutManager(this)
        binding.rvPerpustakaan.adapter = adapter
    }

    private fun setupActions() {
        // ganti dari Toast ke pindah activity dengan intent
        binding.btnTambah.setOnClickListener {
            tambahLauncher.launch(
                Intent(this, TambahPerpustakaanActivity::class.java)
            )
        }
        binding.btnCari.setOnClickListener {
            val keyword = binding.etSearch.text.toString().trim()
            loadData(keyword.ifEmpty { null })
        }
        binding.btnReset.setOnClickListener {
            binding.etSearch.text?.clear()
            loadData()
        }
    }

    // kirim data awal ke EditPerpustakaanActivity
    private fun bukaEdit(m: com.yangpentinglulus.perpustakaan.model.Perpustakaan) {
        val intent = Intent(this,
            EditPerpustakaanActivity::class.java).apply {
            putExtra(EditPerpustakaanActivity.EXTRA_ID, m.id)
            putExtra(EditPerpustakaanActivity.EXTRA_KD_PEMINJAMAN, m.kdPeminjaman)
            putExtra(EditPerpustakaanActivity.EXTRA_NAMA_ANGGOTA, m.namaAnggota)
            putExtra(EditPerpustakaanActivity.EXTRA_JUDUL_BUKU, m.judulBuku)
            putExtra(EditPerpustakaanActivity.EXTRA_TANGGAL_PINJAM, m.tanggalPinjam)
            putExtra(EditPerpustakaanActivity.EXTRA_TANGGAL_KEMBALI, m.tanggalKembali)
            putExtra(EditPerpustakaanActivity.EXTRA_STATUS, m.status)
        }
        editLauncher.launch(intent)
    }

    // DELETE dengan konfirmasi
    private fun konfirmasiHapus(m: com.yangpentinglulus.perpustakaan.model.Perpustakaan) {
        AlertDialog.Builder(this)
            .setTitle("Hapus?")
            .setMessage("Yakin hapus ${m.namaAnggota} (${m.kdPeminjaman})? Tindakan tidak bisa dibatalkan.")
            .setPositiveButton("Hapus") { _, _ -> hapus(m.id) }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun hapus(id: String) {
        lifecycleScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    ApiConfig.getApiService().deletePerpustakaan(id)
                }
                if (response.isSuccessful && response.body()?.status == true) {
                    Toast.makeText(this@MainActivity, "Dihapus",
                        Toast.LENGTH_SHORT).show()
                    loadData()
                } else {
                    val code = response.code()
                    val msg = if (response.body() != null) {
                        response.body()?.message ?: response.message()
                    } else {
                        parseErrorMessage(response)
                    }
                    Toast.makeText(
                        this@MainActivity,
                        "Gagal hapus ($code): $msg",
                        Toast.LENGTH_LONG
                    ).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@MainActivity, "Gagal hapus (${e.localizedMessage})",Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun parseErrorMessage(response: Response<*>): String {
        return try {
            val raw = response.errorBody()?.string()
            if (raw.isNullOrEmpty()) return response.message()
            JSONObject(raw).optString("message", response.message())
        } catch (_: Exception) {
            response.message()
        }
    }

    private fun loadData(keyword: String? = null) {
        binding.progressBar.visibility = View.VISIBLE
        binding.tvEmpty.visibility = View.GONE

        lifecycleScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    if (keyword.isNullOrEmpty()) {
                        ApiConfig.getApiService().getDaftarPerpustakaan()
                    } else {
                        ApiConfig.getApiService().searchPerpustakaan(keyword)
                    }
                }

                if (response.isSuccessful) {
                    val list = response.body()?.data.orEmpty()
                    adapter.updateData(list)
                    binding.tvHeader.text = "Data Peminjaman (${list.size})"
                    if (list.isEmpty()) {
                        binding.tvEmpty.visibility = View.VISIBLE
                        binding.tvEmpty.text =
                            if (keyword.isNullOrEmpty()) "Belum ada data"
                            else "Tidak ditemukan \"$keyword\""
                    } else {
                        binding.tvEmpty.visibility = View.GONE
                    }
                } else {
                    Toast.makeText(
                        this@MainActivity,
                        "Gagal memuat (HTTP ${response.code()})",
                        Toast.LENGTH_SHORT
                    ).show()
                    binding.tvEmpty.visibility = View.VISIBLE
                    binding.tvEmpty.text =
                        "Gagal memuat (HTTP ${response.code()})"
                }
            } catch (e: SocketTimeoutException) {
                binding.tvEmpty.visibility = View.VISIBLE
                binding.tvEmpty.text = "Timeout - periksa IP & port server."
            } catch (e: IOException) {
                binding.tvEmpty.visibility = View.VISIBLE
                binding.tvEmpty.text = "Gagal terhubung\n(${e.localizedMessage})"
            } catch (e: HttpException) {
                binding.tvEmpty.visibility = View.VISIBLE
                binding.tvEmpty.text = "Kesalahan HTTP (${e.code()})"
            } catch (e: Exception) {
                binding.tvEmpty.visibility = View.VISIBLE
                binding.tvEmpty.text = "Terjadi kesalahan\n(${e.localizedMessage})"
            } finally {
                binding.progressBar.visibility = View.GONE
            }
        }
    }

    // GET by ID: dipanggil saat item diklik.
    private fun showDetail(id: String) {
        lifecycleScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    ApiConfig.getApiService().getDetailPerpustakaan(id)
                }
                if (response.isSuccessful) {
                    val m = response.body()?.data
                    if (m != null) {
                        AlertDialog.Builder(this@MainActivity)
                            .setTitle(m.kdPeminjaman)
                            .setMessage("ID: ${m.id}\nNama Anggota: ${m.namaAnggota}\nJudul Buku: ${m.judulBuku}\nTanggal Pinjam: ${m.tanggalPinjam}\nTanggal Kembali: ${m.tanggalKembali}\nStatus: ${m.status}")
                            .setPositiveButton("Tutup", null)
                            .show()
                    } else {
                        Toast.makeText(
                            this@MainActivity,
                            "Data tidak ditemukan",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                } else {
                    Toast.makeText(
                        this@MainActivity,
                        "Detail gagal (HTTP ${response.code()})",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } catch (e: Exception) {
                Toast.makeText(
                    this@MainActivity,
                    "Gagal memuat detail (${e.localizedMessage})",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
}