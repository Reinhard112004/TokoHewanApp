// Lokasi: app/src/main/java/com/nama_paket_anda/tokohewanapp/DatabaseHelper.kt
package com.example.tokohewanapp
import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.util.Log // Tambahkan untuk logging jika diperlukan

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_VERSION = 1
        private const val DATABASE_NAME = "hewan.db"
        private const val TABLE_HEWAN = "hewan"
        private const val KEY_ID = "id"
        private const val KEY_NAMA = "nama"
        private const val KEY_JENIS = "jenis"
        private const val KEY_HARGA = "harga"
        private const val TAG = "DatabaseHelper" // Untuk logging
    }

    override fun onCreate(db: SQLiteDatabase?) {
        Log.d(TAG, "onCreate: Creating table $TABLE_HEWAN")
        val createTableQuery = ("CREATE TABLE $TABLE_HEWAN(" +
                "$KEY_ID INTEGER PRIMARY KEY AUTOINCREMENT," + // Pastikan AUTOINCREMENT ada
                "$KEY_NAMA TEXT NOT NULL," +                 // Tambahkan NOT NULL jika diperlukan
                "$KEY_JENIS TEXT NOT NULL," +                // Tambahkan NOT NULL jika diperlukan
                "$KEY_HARGA INTEGER NOT NULL)")              // Tambahkan NOT NULL jika diperlukan
        db?.execSQL(createTableQuery)
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        Log.d(TAG, "onUpgrade: Upgrading database from version $oldVersion to $newVersion")
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_HEWAN")
        onCreate(db)
    }

    // CREATE: Fungsi untuk menambah hewan
    fun addHewan(hewan: Hewan): Long { // Ubah return type ke Long untuk mendapatkan ID baris baru
        val db = this.writableDatabase
        val values = ContentValues().apply {
            // ID tidak perlu dimasukkan karena AUTOINCREMENT
            put(KEY_NAMA, hewan.nama)
            put(KEY_JENIS, hewan.jenis)
            put(KEY_HARGA, hewan.harga)
        }
        val id = db.insert(TABLE_HEWAN, null, values)
        // db.close() // Dihapus: Biarkan SQLiteOpenHelper yang mengelola penutupan
        Log.d(TAG, "addHewan: Hewan added with id $id")
        return id // Mengembalikan ID dari baris yang baru dimasukkan, atau -1 jika error
    }

    // READ: Fungsi untuk membaca semua hewan
    fun getAllHewan(): List<Hewan> {
        val hewanList = ArrayList<Hewan>()
        val selectQuery = "SELECT * FROM $TABLE_HEWAN"
        val db = this.readableDatabase
        // Menggunakan try-with-resources (use) untuk memastikan cursor ditutup secara otomatis
        db.rawQuery(selectQuery, null)?.use { cursor ->
            Log.d(TAG, "getAllHewan: Found ${cursor.count} rows")
            if (cursor.moveToFirst()) {
                do {
                    try {
                        val hewan = Hewan(
                            id = cursor.getInt(cursor.getColumnIndexOrThrow(KEY_ID)),
                            nama = cursor.getString(cursor.getColumnIndexOrThrow(KEY_NAMA)),
                            jenis = cursor.getString(cursor.getColumnIndexOrThrow(KEY_JENIS)),
                            harga = cursor.getInt(cursor.getColumnIndexOrThrow(KEY_HARGA))
                        )
                        hewanList.add(hewan)
                    } catch (e: IllegalArgumentException) {
                        Log.e(TAG, "getAllHewan: Error reading cursor row", e)
                    }
                } while (cursor.moveToNext())
            }
        }
        // db.close() // Dihapus: Biarkan SQLiteOpenHelper yang mengelola penutupan
        return hewanList
    }

    // UPDATE: Fungsi untuk mengupdate hewan
    fun updateHewan(hewan: Hewan): Int {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(KEY_NAMA, hewan.nama)
            put(KEY_JENIS, hewan.jenis)
            put(KEY_HARGA, hewan.harga)
        }
        val rowsAffected = db.update(TABLE_HEWAN, values, "$KEY_ID = ?", arrayOf(hewan.id.toString()))
        // db.close() // Dihapus: Biarkan SQLiteOpenHelper yang mengelola penutupan
        Log.d(TAG, "updateHewan: Rows affected $rowsAffected for id ${hewan.id}")
        return rowsAffected // Mengembalikan jumlah baris yang terpengaruh
    }

    // DELETE: Fungsi untuk menghapus hewan
    fun deleteHewan(id: Int): Int {
        val db = this.writableDatabase
        val rowsAffected = db.delete(TABLE_HEWAN, "$KEY_ID = ?", arrayOf(id.toString()))
        // db.close() // Dihapus: Biarkan SQLiteOpenHelper yang mengelola penutupan
        Log.d(TAG, "deleteHewan: Rows affected $rowsAffected for id $id")
        return rowsAffected // Mengembalikan jumlah baris yang terpengaruh
    }
}
