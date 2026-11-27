package com.a2511500007.pdcs2511500007.api
import android.R
import com.a2511500007.pdcs2511500007.model.MahasiswaDetailResponse
import com.a2511500007.pdcs2511500007.model.MahasiswaResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface ApiInterface {

    @GET("mahasiswa.php")
    suspend fun getDaftarMahasiswa():Response<MahasiswaResponse>

    @GET("mahasiswa.php")
    suspend fun searchMahasiswa (
        @Query("search") keyword: String
    ): Response<MahasiswaResponse>

    @GET("mahasiswa.php")
    suspend fun getDetailMahasiswa(
        @Query("id") id: String
    ): Response<MahasiswaDetailResponse>
}