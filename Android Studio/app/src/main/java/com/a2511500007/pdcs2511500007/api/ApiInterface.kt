package com.a2511500007.pdcs2511500007.api
import com.a2511500007.pdcs2511500007.model.MahasiswaResponse
import retrofit2.Response
import retrofit2.http.GET

interface ApiInterface {

    @GET("mahasiswa.php")
    suspend fun getDaftarMahasiswa():Response<MahasiswaResponse>
}