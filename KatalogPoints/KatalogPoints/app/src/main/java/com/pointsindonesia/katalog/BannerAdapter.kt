package com.pointsindonesia.katalog

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.google.android.material.button.MaterialButton
import com.pointsindonesia.katalog.data.Banner

class BannerAdapter(
    private val daftar: List<Banner>,
    private val onPesan: (Banner) -> Unit
) : RecyclerView.Adapter<BannerAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val gambar: ImageView = view.findViewById(R.id.imgBanner)
        val judul: TextView = view.findViewById(R.id.tvBannerJudul)
        val subjudul: TextView = view.findViewById(R.id.tvBannerSub)
        val tombol: MaterialButton = view.findViewById(R.id.btnBannerPesan)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_banner, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = daftar[position]
        holder.judul.text = item.judul
        holder.subjudul.text = item.subjudul
        Glide.with(holder.itemView)
            .load(item.gambarUrl)
            .placeholder(R.color.points_placeholder)
            .centerCrop()
            .into(holder.gambar)
        holder.tombol.setOnClickListener { onPesan(item) }
    }

    override fun getItemCount() = daftar.size
}