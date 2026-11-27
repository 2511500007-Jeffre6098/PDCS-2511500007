package com.a2511500007.pdcs2511500007

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.a2511500007.pdcs2511500007.adapter.MahasiswaAdapter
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
    private lateinit var adapter: MahasiswaAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate((layoutInflater))
        setContentView(binding.root)

        setupRecyclerView()
        setupActions()
        loadData()

    }
    private fun setupRecyclerView() {
        adapter = MahasiswaAdapter { mahasiswa -> showDetail(mahasiswa.id)
        }
        binding.rvMahasiswa.layoutManager = LinearLayoutManager(this)
        binding.rvMahasiswa.adapter = adapter
    }


    private fun setupActions() {
        binding.btnTambah.setOnClickListener {
            Toast.makeText(this, "Soon", Toast.LENGTH_SHORT).show()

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

    private fun loadData(keyword: String? = null) {
        binding.progressBar.visibility = View.VISIBLE
        binding.tvEmpty.visibility = View.GONE

        lifecycleScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    if (keyword.isNullOrEmpty()) {
                        ApiConfig.getApiService().getDaftarMahasiswa()
                    } else {
                        ApiConfig.getApiService().searchMahasiswa(keyword)
                    }
                }
                if (response.isSuccessful) {
                    val list = response.body()?.data.orEmpty()
                    adapter.updateData(list)
                    if (list.isEmpty()) {
                        binding.tvEmpty.visibility = View.VISIBLE
                        binding.tvEmpty.text =
                            if (keyword.isNullOrEmpty()) "Data Unavailable"
                            else "Not Found For \"$keyword\" "
                    } else {
                        binding.tvEmpty.visibility = View.GONE
                    }
                } else {
                    Toast.makeText(
                        this@MainActivity,
                        "Loading Failed (HTTP ${response.code()})",
                        Toast.LENGTH_SHORT
                    ).show()
                    binding.tvEmpty.visibility = View.VISIBLE
                    binding.tvEmpty.text = "Loading Failed (HTTP ${response.code()}"
                }
            } catch (e: SocketTimeoutException) {
                binding.tvEmpty.visibility = View.VISIBLE
                binding.tvEmpty.text = "Timeout - Check IP & Port Server"
            } catch (e: IOException) {
                binding.tvEmpty.visibility = View.VISIBLE
                binding.tvEmpty.text = "Connection Failed (${e.localizedMessage})"
            } catch (e: HttpException) {
                binding.tvEmpty.visibility = View.VISIBLE
                binding.tvEmpty.text = "Error HTTP (${e.code()})"
            } catch (e: Exception) {
                binding.tvEmpty.visibility = View.VISIBLE
                binding.tvEmpty.text = "Error Occured (${e.localizedMessage})"
            } finally {
                binding.progressBar.visibility = View.GONE
            }
        }
    }
    private fun showDetail(id: String){
    lifecycleScope.launch {
        try {
            val response = withContext(Dispatchers.IO) {
                ApiConfig.getApiService().getDetailMahasiswa(id)
            }
            if (response.isSuccessful){
                val m = response.body()?.data
                if (m != null) {
                    AlertDialog.Builder(this@MainActivity)
                     .setTitle(m.nama)
                     .setMessage("ID: ${m.id}\nNIM: ${m.nim}\nJurusan:${m.jurusan}")
                     .setPositiveButton("Tutup", null)
                     .show()
                     } else {
                     Toast.makeText(this@MainActivity, "Data tidak ditemukan", Toast.LENGTH_SHORT).show()
                     }
                 } else {
                 Toast.makeText(this@MainActivity, "Detail gagal (HTTP ${response.code()})", Toast.LENGTH_SHORT).show()
                 }
             } catch (e: Exception) {
             Toast.makeText(this@MainActivity, "Gagal memuat detail (${e.localizedMessage})", Toast.LENGTH_SHORT).show()
             }
         }
         }

}
