package com.pointsindonesia.katalog

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.pointsindonesia.katalog.data.Klien

// Daftar logo yang tidak ada ujungnya (diulang terus) supaya bisa bergulir selamanya
class KlienAdapter(private val daftar: List<Klien>) :
    RecyclerView.Adapter<KlienAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val logo: ImageView = view.findViewById(R.id.imgLogoKlien)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_klien, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = daftar[position % daftar.size]
        Glide.with(holder.itemView).load(item.logoUrl).fitCenter().into(holder.logo)
    }

    override fun getItemCount() = if (daftar.isEmpty()) 0 else Int.MAX_VALUE
}