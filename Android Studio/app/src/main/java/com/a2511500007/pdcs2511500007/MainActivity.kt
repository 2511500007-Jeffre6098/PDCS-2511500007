package com.a2511500007.pdcs2511500007

import android.graphics.Color
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.a2511500007.pdcs2511500007.databinding.ActivityMainBinding
import com.a2511500007.pdcs2511500007.api.ApiConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException


class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate((layoutInflater))
        setContentView(binding.root)

        binding.btnTestConnection.setOnClickListener {
            cekKoneksiApi()
        }
    }

    private fun cekKoneksiApi() {
        binding.progressBar.visibility = View.VISIBLE
        binding.btnTestConnection.isEnabled = false
        updateStatus("Status: Connecting to server...", Color.DKGRAY)

    lifecycleScope.launch {
        try {
            val response = withContext(Dispatchers.IO) {
                ApiConfig.getApiService().getDaftarMahasiswa()
            }

            if (response.isSuccessful){
                val body = response.body()
                val totalData = body?.data?.size ?: 0
                updateStatus(
                    "Status: Terhubung (HTTP ${response.code()})\n" +
                            "Pesan: ${body?.message?: "OK"} ($totalData is found)", Color.parseColor("#2E7D32")
                )
                } else {
                    updateStatus(
                         "Status: Failed to response (HTTP ${response.code()} - ${response.message()})", Color.parseColor("#C62828")
                 )
                     }

            } catch (e: SocketTimeoutException) {
             updateStatus(
                    "Status: Timeout — Server took response too long. Check the IP & server port.", Color.parseColor("#C62828")
             )
             } catch (e: IOException) {
                    updateStatus(
                    "Status: Failed connection to Network(${e.localizedMessage})", Color.parseColor("#C62828")
                    )
            } catch (e: HttpException) {
            updateStatus(
                    "Status: Error HTTP (${e.code()})", Color.parseColor("#C62828")
            )
             } catch (e: Exception) {
            updateStatus(
                "Status: Error Occure (${e.localizedMessage})", Color.parseColor("#C62828")
                 )
             } finally {
            binding.progressBar.visibility = View.GONE
                    binding.btnTestConnection.isEnabled = true
            }
    }
    }

    private fun updateStatus(pesan: String, warna: Int) { binding.tvConnectionStatus.text = pesan
        binding.tvConnectionStatus.setTextColor(warna)
    }
}

