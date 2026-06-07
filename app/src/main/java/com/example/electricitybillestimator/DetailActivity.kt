package com.example.electricitybillestimator

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.SeekBar
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.electricitybillestimator.databinding.ActivityDetailBinding
import java.util.Locale

class DetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetailBinding
    private lateinit var dbHelper: DatabaseHelper
    private var billId: Long = -1
    private var currentBill: BillRecord? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.title = getString(R.string.title_detail)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        dbHelper = DatabaseHelper(this)
        billId = intent.getLongExtra("BILL_ID", -1)

        if (billId == -1L) {
            Toast.makeText(this, "Error: Record not found.", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        setupMonthSpinner()
        setupRebateSeekBar()
        loadBillDetails()
        setupButtons()
    }

    private fun setupMonthSpinner() {
        val months = resources.getStringArray(R.array.months_array)
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, months)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerDetailMonth.adapter = adapter
    }

    private fun setupRebateSeekBar() {
        binding.seekBarDetailRebate.max = 5
        binding.tvDetailRebateValue.text = "Rebate: 0%"

        binding.seekBarDetailRebate.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                binding.tvDetailRebateValue.text = "Rebate: $progress%"
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })
    }

    private fun loadBillDetails() {
        currentBill = dbHelper.getBillById(billId)
        currentBill?.let { bill ->
            // Set month spinner
            val months = resources.getStringArray(R.array.months_array)
            val monthIndex = months.indexOf(bill.month)
            if (monthIndex >= 0) {
                binding.spinnerDetailMonth.setSelection(monthIndex)
            }

            // Set units
            binding.etDetailUnits.setText(
                if (bill.units == bill.units.toLong().toDouble())
                    bill.units.toLong().toString()
                else
                    bill.units.toString()
            )

            // Set rebate
            binding.seekBarDetailRebate.progress = bill.rebate.toInt()
            binding.tvDetailRebateValue.text = "Rebate: ${bill.rebate.toInt()}%"

            // Display saved results
            binding.tvDetailTotalCharges.text =
                String.format(Locale.getDefault(), "RM %.2f", bill.totalCharges)
            binding.tvDetailFinalCost.text =
                String.format(Locale.getDefault(), "RM %.2f", bill.finalCost)
        } ?: run {
            Toast.makeText(this, "Record not found.", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun setupButtons() {
        // Update button
        binding.btnUpdate.setOnClickListener {
            performUpdate()
        }

        // Delete button
        binding.btnDelete.setOnClickListener {
            confirmDelete()
        }
    }

    private fun performUpdate() {
        // Clear previous errors
        binding.tilDetailUnits.error = null

        val unitsInput = binding.etDetailUnits.text.toString().trim()
        val selectedMonth = binding.spinnerDetailMonth.selectedItem.toString()
        val rebatePercent = binding.seekBarDetailRebate.progress

        // Validate input
        val validationError = BillCalculator.validateUnits(unitsInput)
        if (validationError != null) {
            binding.tilDetailUnits.error = validationError
            binding.etDetailUnits.requestFocus()
            return
        }

        val units = unitsInput.toDouble()

        // Recalculate
        val totalCharges = BillCalculator.calculateTotalCharges(units)
        val finalCost = BillCalculator.calculateFinalCost(totalCharges, rebatePercent)

        // Update record
        val updatedRecord = BillRecord(
            id = billId,
            month = selectedMonth,
            units = units,
            rebate = rebatePercent.toDouble(),
            totalCharges = totalCharges,
            finalCost = finalCost
        )

        val rowsAffected = dbHelper.updateBill(updatedRecord)

        if (rowsAffected > 0) {
            // Refresh displayed results
            binding.tvDetailTotalCharges.text =
                String.format(Locale.getDefault(), "RM %.2f", totalCharges)
            binding.tvDetailFinalCost.text =
                String.format(Locale.getDefault(), "RM %.2f", finalCost)
            Toast.makeText(this, getString(R.string.record_updated), Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "Update failed. Please try again.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun confirmDelete() {
        AlertDialog.Builder(this)
            .setTitle("Delete Record")
            .setMessage(getString(R.string.confirm_delete))
            .setPositiveButton(getString(R.string.yes)) { _, _ ->
                val rowsDeleted = dbHelper.deleteBill(billId)
                if (rowsDeleted > 0) {
                    Toast.makeText(this, getString(R.string.record_deleted), Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this, "Delete failed. Please try again.", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton(getString(R.string.no), null)
            .show()
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}
