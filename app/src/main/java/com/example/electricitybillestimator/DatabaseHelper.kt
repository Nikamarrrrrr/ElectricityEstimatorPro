package com.example.electricitybillestimator

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

data class BillRecord(
    val id: Long = 0,
    val month: String,
    val units: Double,
    val rebate: Double,
    val totalCharges: Double,
    val finalCost: Double
)

class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        const val DATABASE_NAME = "electricity_bills.db"
        const val DATABASE_VERSION = 1

        const val TABLE_BILLS = "bills"
        const val COL_ID = "id"
        const val COL_MONTH = "month"
        const val COL_UNITS = "units"
        const val COL_REBATE = "rebate"
        const val COL_TOTAL_CHARGES = "total_charges"
        const val COL_FINAL_COST = "final_cost"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTable = """
            CREATE TABLE $TABLE_BILLS (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_MONTH TEXT NOT NULL,
                $COL_UNITS REAL NOT NULL,
                $COL_REBATE REAL NOT NULL,
                $COL_TOTAL_CHARGES REAL NOT NULL,
                $COL_FINAL_COST REAL NOT NULL
            )
        """.trimIndent()
        db.execSQL(createTable)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_BILLS")
        onCreate(db)
    }

    // INSERT a new bill record
    fun insertBill(record: BillRecord): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_MONTH, record.month)
            put(COL_UNITS, record.units)
            put(COL_REBATE, record.rebate)
            put(COL_TOTAL_CHARGES, record.totalCharges)
            put(COL_FINAL_COST, record.finalCost)
        }
        val id = db.insert(TABLE_BILLS, null, values)
        db.close()
        return id
    }

    // GET all bill records
    fun getAllBills(): List<BillRecord> {
        val bills = mutableListOf<BillRecord>()
        val db = readableDatabase
        val cursor = db.query(
            TABLE_BILLS, null, null, null, null, null,
            "$COL_ID DESC"
        )
        cursor.use {
            while (it.moveToNext()) {
                bills.add(
                    BillRecord(
                        id = it.getLong(it.getColumnIndexOrThrow(COL_ID)),
                        month = it.getString(it.getColumnIndexOrThrow(COL_MONTH)),
                        units = it.getDouble(it.getColumnIndexOrThrow(COL_UNITS)),
                        rebate = it.getDouble(it.getColumnIndexOrThrow(COL_REBATE)),
                        totalCharges = it.getDouble(it.getColumnIndexOrThrow(COL_TOTAL_CHARGES)),
                        finalCost = it.getDouble(it.getColumnIndexOrThrow(COL_FINAL_COST))
                    )
                )
            }
        }
        db.close()
        return bills
    }

    // GET a single bill record by ID
    fun getBillById(id: Long): BillRecord? {
        val db = readableDatabase
        val cursor = db.query(
            TABLE_BILLS, null,
            "$COL_ID = ?", arrayOf(id.toString()),
            null, null, null
        )
        var record: BillRecord? = null
        cursor.use {
            if (it.moveToFirst()) {
                record = BillRecord(
                    id = it.getLong(it.getColumnIndexOrThrow(COL_ID)),
                    month = it.getString(it.getColumnIndexOrThrow(COL_MONTH)),
                    units = it.getDouble(it.getColumnIndexOrThrow(COL_UNITS)),
                    rebate = it.getDouble(it.getColumnIndexOrThrow(COL_REBATE)),
                    totalCharges = it.getDouble(it.getColumnIndexOrThrow(COL_TOTAL_CHARGES)),
                    finalCost = it.getDouble(it.getColumnIndexOrThrow(COL_FINAL_COST))
                )
            }
        }
        db.close()
        return record
    }

    // UPDATE a bill record
    fun updateBill(record: BillRecord): Int {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_MONTH, record.month)
            put(COL_UNITS, record.units)
            put(COL_REBATE, record.rebate)
            put(COL_TOTAL_CHARGES, record.totalCharges)
            put(COL_FINAL_COST, record.finalCost)
        }
        val rowsAffected = db.update(TABLE_BILLS, values, "$COL_ID = ?", arrayOf(record.id.toString()))
        db.close()
        return rowsAffected
    }

    // DELETE a bill record
    fun deleteBill(id: Long): Int {
        val db = writableDatabase
        val rowsDeleted = db.delete(TABLE_BILLS, "$COL_ID = ?", arrayOf(id.toString()))
        db.close()
        return rowsDeleted
    }
}
