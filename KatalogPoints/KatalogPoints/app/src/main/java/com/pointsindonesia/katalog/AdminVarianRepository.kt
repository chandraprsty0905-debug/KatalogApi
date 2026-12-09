
package com.pointsindonesia.katalog.data

import android.util.Log
import com.google.gson.Gson
import retrofit2.Response

/**
 * Repository khusus perubahan bahan dan harga bertingkat.
 * Token tetap diambil dari AdminSesi, sama seperti API admin lainnya.
 */
object AdminVarianRepository {

    suspend fun tambah(
        produkId: Int,
        request: SimpanVarianRequest
    ): HasilAdminApi<VarianAdmin> {
        return panggilAdmin { token ->
            ApiClient.service.adminTambahVarian(
                otorisasi = token,
                id = produkId,
                body = request
            )
        }
    }

    suspend fun ubah(
        varianId: Int,
        request: SimpanVarianRequest
    ): HasilAdminApi<VarianAdmin> {
        return panggilAdmin { token ->
            ApiClient.service.adminUbahVarian(
                otorisasi = token,
                id = varianId,
                body = request
            )
        }
    }

    private suspend fun <T> panggilAdmin(
        blok: suspend (String) -> Response<ApiRespons<T>>
    ): HasilAdminApi<T> {
        val token = AdminSesi.ambilToken(false)
            ?: return HasilAdminApi.SesiBerakhir

        return try {
            val response = blok("Bearer $token")
            val body = response.body()
            val data = body?.data

            if (response.isSuccessful && body?.status == "ok" && data != null) {
                HasilAdminApi.Berhasil(data)
            } else {
                val galat = try {
                    Gson().fromJson(
                        response.errorBody()?.string(),
                        ApiGalat::class.java
                    )
                } catch (_: Exception) {
                    null
                }

                Log.d(
                    "AdminVarianAPI",
                    "Permintaan ditolak: HTTP ${response.code()}, kode=${galat?.kode}"
                )

                when {
                    response.code() == 401 || response.code() == 403 ->
                        HasilAdminApi.SesiBerakhir

                    response.code() == 429 ->
                        HasilAdminApi.Ditolak(
                            "Terlalu banyak permintaan. Tunggu sebentar lalu coba lagi."
                        )

                    response.code() in 400..499 ->
                        HasilAdminApi.Ditolak(
                            galat?.pesan ?: body?.pesan
                            ?: "Permintaan ditolak server."
                        )

                    else -> HasilAdminApi.TidakTerhubung
                }
            }
        } catch (e: kotlin.coroutines.cancellation.CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.d("AdminVarianAPI", "Gagal menghubungi server: ${e.message}")
            HasilAdminApi.TidakTerhubung
        }
    }
}
