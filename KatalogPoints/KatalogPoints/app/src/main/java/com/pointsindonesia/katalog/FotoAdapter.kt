package com.pointsindonesia.katalog

import android.graphics.drawable.Drawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.DataSource
import com.bumptech.glide.load.engine.GlideException
import com.bumptech.glide.request.RequestListener
import com.bumptech.glide.request.target.Target
import com.pointsindonesia.katalog.data.FotoPortofolio
import com.pointsindonesia.katalog.data.KatalogRepository

class FotoAdapter(
    private var daftar: MutableList<FotoPortofolio>,
    private val onKlik: (FotoPortofolio) -> Unit,
    private val onGagal: (FotoPortofolio) -> Unit
) : RecyclerView.Adapter<FotoAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val gambar: ImageView = view.findViewById(R.id.imgFoto)
        val label: TextView = view.findViewById(R.id.tvFotoKategori)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_foto, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = daftar[position]
        holder.label.text = item.kategori

        Glide.with(holder.itemView)
            .load(KatalogRepository.urlFoto(item.path, 500))
            .centerCrop()
            .listener(object : RequestListener<Drawable> {
                override fun onLoadFailed(
                    e: GlideException?,
                    model: Any?,
                    target: Target<Drawable>,
                    isFirstResource: Boolean
                ): Boolean {
                    // Foto tidak ada di server: laporkan supaya dihapus dari galeri
                    holder.itemView.post { onGagal(item) }
                    return false
                }

                override fun onResourceReady(
                    resource: Drawable,
                    model: Any,
                    target: Target<Drawable>,
                    dataSource: DataSource,
                    isFirstResource: Boolean
                ): Boolean = false
            })
            .into(holder.gambar)

        holder.itemView.setOnClickListener { onKlik(item) }
    }

    override fun getItemCount() = daftar.size

    fun ganti(baru: List<FotoPortofolio>) {
        daftar = baru.toMutableList()
        notifyDataSetChanged()
    }

    fun hapus(item: FotoPortofolio) {
        val i = daftar.indexOfFirst { it.path == item.path }
        if (i >= 0) {
            daftar.removeAt(i)
            notifyItemRemoved(i)
        }
    }
}