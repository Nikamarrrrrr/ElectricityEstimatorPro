package com.example.electricitybillestimator

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.electricitybillestimator.databinding.ActivityHistoryBinding
import java.util.Locale

class HistoryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHistoryBinding
    private lateinit var dbHelper: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHistoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.title = getString(R.string.title_history)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        dbHelper = DatabaseHelper(this)
        loadBills()
    }

    override fun onResume() {
        super.onResume()
        loadBills()
    }

    private fun loadBills() {
        val bills = dbHelper.getAllBills()

        if (bills.isEmpty()) {
            binding.tvEmptyState.visibility = View.VISIBLE
            binding.listViewBills.visibility = View.GONE
            Toast.makeText(this, getString(R.string.error_no_records), Toast.LENGTH_SHORT).show()
        } else {
            binding.tvEmptyState.visibility = View.GONE
            binding.listViewBills.visibility = View.VISIBLE

            val adapter = BillListAdapter(this, bills)
            binding.listViewBills.adapter = adapter

            binding.listViewBills.setOnItemClickListener { _, _, position, _ ->
                val selectedBill = bills[position]
                val intent = Intent(this, DetailActivity::class.java)
                intent.putExtra("BILL_ID", selectedBill.id)
                startActivity(intent)
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}

/**
 * Custom ArrayAdapter for displaying bill records in the ListView.
 */
class BillListAdapter(
    context: Context,
    private val bills: List<BillRecord>
) : ArrayAdapter<BillRecord>(context, R.layout.list_item_bill, bills) {

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.list_item_bill, parent, false)

        val bill = bills[position]

        val tvMonth = view.findViewById<TextView>(R.id.tvItemMonth)
        val tvFinalCost = view.findViewById<TextView>(R.id.tvItemFinalCost)
        val tvId = view.findViewById<TextView>(R.id.tvItemId)

        tvMonth.text = bill.month
        tvFinalCost.text = String.format(Locale.getDefault(), "RM %.2f", bill.finalCost)
        tvId.text = "Record #${bill.id}"

        return view
    }
}
