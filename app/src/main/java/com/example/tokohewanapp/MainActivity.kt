// Lokasi: app/src/main/java/com/example/tokohewanapp/MainActivity.kt
package com.example.tokohewanapp // Pastikan ini adalah nama paket Anda yang benar

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

// Import kelas R dari paket aplikasi Anda yang benar
// import com.example.tokohewanapp.R // Baris ini biasanya tidak perlu ditulis eksplisit jika package declaration sudah benar

// Import kelas Hewan dan DatabaseHelper dari paket aplikasi Anda
import com.example.tokohewanapp.DatabaseHelper
import com.example.tokohewanapp.Hewan


class MainActivity : AppCompatActivity() {

    private lateinit var editTextId: EditText
    private lateinit var editTextNama: EditText
    private lateinit var editTextJenis: EditText
    private lateinit var editTextHarga: EditText
    private lateinit var buttonTambah: Button
    private lateinit var buttonUpdate: Button
    private lateinit var buttonHapus: Button
    private lateinit var listViewHewan: ListView

    private lateinit var dbHelper: DatabaseHelper
    private var listHewan = mutableListOf<Hewan>()
    private lateinit var adapter: ArrayAdapter<String>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main) // Menggunakan R yang diimpor dengan benar

        // Inisialisasi semua komponen UI
        editTextId = findViewById(R.id.editTextId)
        editTextNama = findViewById(R.id.editTextNama)
        editTextJenis = findViewById(R.id.editTextJenis)
        editTextHarga = findViewById(R.id.editTextHarga)
        buttonTambah = findViewById(R.id.buttonTambah)
        buttonUpdate = findViewById(R.id.buttonUpdate)
        buttonHapus = findViewById(R.id.buttonHapus)
        listViewHewan = findViewById(R.id.listViewHewan)

        // Inisialisasi Database Helper
        dbHelper = DatabaseHelper(this)

        // Muat data saat aplikasi pertama kali dibuka
        refreshDataListView()

        // CREATE
        buttonTambah.setOnClickListener {
            val nama = editTextNama.text.toString().trim()
            val jenis = editTextJenis.text.toString().trim()
            val hargaString = editTextHarga.text.toString()

            if (nama.isNotEmpty() && jenis.isNotEmpty() && hargaString.isNotEmpty()) {
                try {
                    val harga = hargaString.toInt()
                    // ID diabaikan (0) karena akan di-generate oleh AUTOINCREMENT di database
                    val hewanBaru = Hewan(0, nama, jenis, harga)
                    val idBaru = dbHelper.addHewan(hewanBaru) // addHewan dari DatabaseHelper yang diperbaiki akan mengembalikan Long
                    if (idBaru > -1) { // -1 menunjukkan error pada insert
                        Toast.makeText(this, "Hewan berhasil ditambahkan!", Toast.LENGTH_SHORT).show()
                        clearInput()
                        refreshDataListView()
                    } else {
                        Toast.makeText(this, "Gagal menambahkan hewan ke database.", Toast.LENGTH_SHORT).show()
                    }
                } catch (e: NumberFormatException) {
                    Toast.makeText(this, "Harga harus berupa angka yang valid!", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(this, "Harap isi semua kolom!", Toast.LENGTH_SHORT).show()
            }
        }

        // Menangani klik pada item di ListView untuk UPDATE dan DELETE
        listViewHewan.setOnItemClickListener { _, _, position, _ ->
            if (position >= 0 && position < listHewan.size) {
                val hewan = listHewan[position]
                editTextId.setText(hewan.id.toString())
                editTextNama.setText(hewan.nama)
                editTextJenis.setText(hewan.jenis)
                editTextHarga.setText(hewan.harga.toString())
            }
        }

        // UPDATE
        buttonUpdate.setOnClickListener {
            val idString = editTextId.text.toString()
            val nama = editTextNama.text.toString().trim()
            val jenis = editTextJenis.text.toString().trim()
            val hargaString = editTextHarga.text.toString()

            if (idString.isNotEmpty() && nama.isNotEmpty() && jenis.isNotEmpty() && hargaString.isNotEmpty()) {
                try {
                    val id = idString.toInt()
                    val harga = hargaString.toInt()
                    val hewanUpdate = Hewan(id, nama, jenis, harga)
                    val rowsAffected = dbHelper.updateHewan(hewanUpdate) // updateHewan dari DatabaseHelper yang diperbaiki
                    if (rowsAffected > 0) {
                        Toast.makeText(this, "Data berhasil diupdate!", Toast.LENGTH_SHORT).show()
                        clearInput()
                        refreshDataListView()
                    } else {
                        Toast.makeText(this, "Gagal mengupdate data atau data tidak ditemukan.", Toast.LENGTH_SHORT).show()
                    }
                } catch (e: NumberFormatException) {
                    Toast.makeText(this, "ID atau Harga harus berupa angka yang valid!", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(this, "Pilih item dari daftar dan pastikan semua kolom terisi!", Toast.LENGTH_SHORT).show()
            }
        }

        // DELETE
        buttonHapus.setOnClickListener {
            val idString = editTextId.text.toString()
            if (idString.isNotEmpty()) {
                try {
                    val id = idString.toInt()
                    val rowsAffected = dbHelper.deleteHewan(id) // deleteHewan dari DatabaseHelper yang diperbaiki
                    if (rowsAffected > 0) {
                        Toast.makeText(this, "Data berhasil dihapus!", Toast.LENGTH_SHORT).show()
                        clearInput()
                        refreshDataListView()
                    } else {
                        Toast.makeText(this, "Gagal menghapus data atau data tidak ditemukan.", Toast.LENGTH_SHORT).show()
                    }
                } catch (e: NumberFormatException) {
                    Toast.makeText(this, "ID harus berupa angka yang valid!", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(this, "Pilih item dari daftar untuk dihapus!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun refreshDataListView() {
        listHewan.clear()
        listHewan.addAll(dbHelper.getAllHewan())
        // Kita hanya akan menampilkan representasi string dari hewan di ListView
        val listHewanString = listHewan.map { "ID: ${it.id} - ${it.nama} (Rp ${it.harga})" }
        adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, listHewanString)
        listViewHewan.adapter = adapter
        // adapter.notifyDataSetChanged() // Tidak selalu diperlukan jika Anda membuat adapter baru setiap kali
    }

    private fun clearInput() {
        editTextId.text.clear()
        editTextNama.text.clear()
        editTextJenis.text.clear()
        editTextHarga.text.clear()
        editTextNama.requestFocus() // Fokuskan kembali ke input nama
    }
}
