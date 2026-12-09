
package com.pointsindonesia.katalog.data

import okhttp3.OkHttpClient
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

// Bentuk respons standar dari Laravel
data class ApiRespons<T>(
    val status: String = "",
    val data: T? = null,
    val pesan: String? = null
)

// Bentuk respons error dari Laravel
data class ApiGalat(
    val pesan: String? = null,
    val kode: String? = null
)

// ===== Admin =====
data class AdminInfo(
    val email: String,
    val nama: String
)

data class UbahStatusRequest(
    val status: String
)

// ===== Admin: produk, bahan, dan harga bertingkat =====
data class ProdukAdmin(
    val id: Int,
    val layananId: String,
    val layananNama: String,
    val nama: String,
    val custom: Boolean,
    val aktif: Boolean,
    val jumlahVarian: Int,
    val jumlahVarianAktif: Int
)

data class VarianAdmin(
    val id: Int,
    val kode: String?,
    val nama: String,
    val aktif: Boolean,
    val tingkat: List<TingkatHarga>
)

data class UbahAktifRequest(
    val aktif: Boolean
)

// Request untuk menambah atau mengubah bahan dan harga bertingkat
data class TingkatHargaRequest(
    val min: Int,
    val max: Int?,
    val harga: Long?
)

data class SimpanVarianRequest(
    val nama: String,
    val tingkat: List<TingkatHargaRequest>
)

// ===== Pesanan =====
data class UkuranJumlah(
    val ukuran: String,
    val jumlah: Int
)

data class PilihanSpesifikasi(
    val grup: String,
    val pilihan: String
)

data class PesananRequest(
    val namaPemesan: String,
    val produkId: Int,
    val varianId: Int,
    val warnaNama: String?,
    val warnaHex: String,
    val ukuran: List<UkuranJumlah>,
    val spesifikasi: List<PilihanSpesifikasi>,
    val catatan: String?
)

data class PesananDetail(
    val kode: String,
    val status: String,
    val namaPemesan: String,
    val layanan: String,
    val produk: String,
    val varian: String,
    val tipe: String,
    val warnaNama: String?,
    val warnaHex: String,
    val jumlahTotal: Int,
    val hargaSatuan: Long?,
    val totalEstimasi: Long?,
    val keteranganHarga: String,
    val catatan: String?,
    val ukuran: List<UkuranJumlah>,
    val spesifikasi: List<PilihanSpesifikasi>,
    val dibuat: String?
)

interface ApiService {

    @GET("layanan")
    suspend fun ambilLayanan(): ApiRespons<List<Kategori>>

    @GET("layanan/{id}/produk")
    suspend fun ambilProdukLayanan(
        @Path("id") id: String
    ): ApiRespons<List<ProdukKatalog>>

    @GET("ukuran")
    suspend fun ambilUkuran(): ApiRespons<List<String>>

    @GET("portofolio")
    suspend fun ambilPortofolio(): ApiRespons<List<FotoPortofolio>>

    @POST("pesanan")
    suspend fun kirimPesanan(
        @Body body: PesananRequest
    ): Response<ApiRespons<PesananDetail>>

    @GET("riwayat-pesanan")
    suspend fun ambilRiwayat(
        @Query("kode") kode: String
    ): ApiRespons<List<PesananDetail>>

    @GET("admin/saya")
    suspend fun adminSaya(
        @Header("Authorization") otorisasi: String
    ): Response<ApiRespons<AdminInfo>>

    @GET("admin/pesanan")
    suspend fun adminPesanan(
        @Header("Authorization") otorisasi: String
    ): Response<ApiRespons<List<PesananDetail>>>

    @PATCH("admin/pesanan/{kode}/status")
    suspend fun adminUbahStatus(
        @Header("Authorization") otorisasi: String,
        @Path("kode") kode: String,
        @Body body: UbahStatusRequest
    ): Response<ApiRespons<PesananDetail>>

    @GET("admin/produk")
    suspend fun adminProduk(
        @Header("Authorization") otorisasi: String
    ): Response<ApiRespons<List<ProdukAdmin>>>

    @GET("admin/produk/{id}/varian")
    suspend fun adminVarian(
        @Header("Authorization") otorisasi: String,
        @Path("id") id: Int
    ): Response<ApiRespons<List<VarianAdmin>>>

    @PATCH("admin/varian/{id}/aktif")
    suspend fun adminUbahAktifVarian(
        @Header("Authorization") otorisasi: String,
        @Path("id") id: Int,
        @Body body: UbahAktifRequest
    ): Response<ApiRespons<VarianAdmin>>

    // Tambah bahan / varian
    @POST("admin/produk/{id}/varian")
    suspend fun adminTambahVarian(
        @Header("Authorization") otorisasi: String,
        @Path("id") id: Int,
        @Body body: SimpanVarianRequest
    ): Response<ApiRespons<VarianAdmin>>

    // Ubah nama bahan dan seluruh tingkat harganya
    @PUT("admin/varian/{id}")
    suspend fun adminUbahVarian(
        @Header("Authorization") otorisasi: String,
        @Path("id") id: Int,
        @Body body: SimpanVarianRequest
    ): Response<ApiRespons<VarianAdmin>>
}

object ApiClient {

    // Pengembangan: HP lewat USB dengan adb reverse tcp:8000 tcp:8000
    const val BASE_URL = "http://127.0.0.1:8000/api/"

    private val klien = OkHttpClient.Builder()
        .connectTimeout(5, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .addInterceptor { chain ->
            chain.proceed(
                chain.request().newBuilder()
                    .header("Accept", "application/json")
                    .build()
            )
        }
        .build()

    val service: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(klien)
            .addConverterFactory(
                GsonConverterFactory.create(
                    com.google.gson.GsonBuilder()
                        .serializeNulls()
                        .create()
                )
            )
            .build()
            .create(ApiService::class.java)
    }
}
