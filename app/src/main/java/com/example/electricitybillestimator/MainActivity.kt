package com.example.electricitybillestimator

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.SeekBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.electricitybillestimator.databinding.ActivityMainBinding
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var dbHelper: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Set the action bar title
        supportActionBar?.title = getString(R.string.app_name)

        dbHelper = DatabaseHelper(this)

        setupMonthSpinner()
        setupRebateSeekBar()
        setupButtons()
    }

    private fun setupMonthSpinner() {
        val months = resources.getStringArray(R.array.months_array)
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, months)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerMonth.adapter = adapter
    }

    private fun setupRebateSeekBar() {
        binding.seekBarRebate.max = 5
        binding.seekBarRebate.progress = 0
        binding.tvRebateValue.text = "Rebate: 0%"

        binding.seekBarRebate.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                binding.tvRebateValue.text = "Rebate: $progress%"
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })
    }

    private fun setupButtons() {
        // Calculate & Save button
        binding.btnCalculate.setOnClickListener {
            performCalculation()
        }

        // View History button
        binding.btnHistory.setOnClickListener {
            val intent = Intent(this, HistoryActivity::class.java)
            startActivity(intent)
        }

        // About button
        binding.btnAbout.setOnClickListener {
            val intent = Intent(this, AboutActivity::class.java)
            startActivity(intent)
        }
    }

    private fun performCalculation() {
        // Clear previous errors
        binding.tilUnits.error = null

        val unitsInput = binding.etUnits.text.toString().trim()
        val selectedMonth = binding.spinnerMonth.selectedItem.toString()
        val rebatePercent = binding.seekBarRebate.progress

        // Validate input
        val validationError = BillCalculator.validateUnits(unitsInput)
        if (validationError != null) {
            binding.tilUnits.error = validationError
            binding.etUnits.requestFocus()
            return
        }

        val units = unitsInput.toDouble()

        // Calculate
        val totalCharges = BillCalculator.calculateTotalCharges(units)
        val finalCost = BillCalculator.calculateFinalCost(totalCharges, rebatePercent)

        // Display results
        binding.tvTotalCharges.text = String.format(Locale.getDefault(), "RM %.2f", totalCharges)
        binding.tvFinalCost.text = String.format(Locale.getDefault(), "RM %.2f", finalCost)
        binding.cardResult.visibility = View.VISIBLE

        // Save to database
        val record = BillRecord(
            month = selectedMonth,
            units = units,
            rebate = rebatePercent.toDouble(),
            totalCharges = totalCharges,
            finalCost = finalCost
        )
        val insertedId = dbHelper.insertBill(record)

        if (insertedId > 0) {
            Toast.makeText(this, getString(R.string.saved_successfully), Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "Failed to save record. Please try again.", Toast.LENGTH_SHORT).show()
        }
    }
}
