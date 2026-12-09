package com.yangpentinglulus.perpustakaan.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.yangpentinglulus.perpustakaan.databinding.ItemPerpustakaanBinding
import com.yangpentinglulus.perpustakaan.model.Perpustakaan

class PerpustakaanAdapter (
    private var items: List<Perpustakaan> = emptyList(),
    private val onItemClick: (Perpustakaan) -> Unit = {},
    private val onEdit: (Perpustakaan) -> Unit = {},
    private val onHapus: (Perpustakaan) -> Unit = {}
) : RecyclerView.Adapter<PerpustakaanAdapter.ViewHolder>() {

    inner class ViewHolder(
        private val binding: ItemPerpustakaanBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(m: Perpustakaan) {
            binding.tvKodePeminjaman.text = "Kode Peminjaman: ${m.kdPeminjaman}"
            binding.tvNamaAnggota.text = m.namaAnggota
            binding.tvJudulBuku.text = m.judulBuku
            binding.tvTanggalPinjam.text = m.tanggalPinjam
            binding.tvTanggalKembali.text = m.tanggalKembali
            binding.tvStatus.text = m.status
            binding.root.setOnClickListener { onItemClick(m) }
            binding.btnEdit.setOnClickListener { onEdit(m) }
            binding.btnHapus.setOnClickListener { onHapus(m) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemPerpustakaanBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    fun updateData(newData: List<Perpustakaan>) {
        items = newData
        notifyDataSetChanged()
    }
}