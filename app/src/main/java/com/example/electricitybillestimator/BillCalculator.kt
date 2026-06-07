package com.example.electricitybillestimator

/**
 * Utility object for calculating electricity bills based on TNB block tariff rates.
 *
 * Block Rates (sen/kWh):
 *  - Block 1: First 200 kWh (1–200)     → 21.8 sen/kWh
 *  - Block 2: Next 100 kWh (201–300)    → 33.4 sen/kWh
 *  - Block 3: Next 300 kWh (301–600)    → 51.6 sen/kWh
 *  - Block 4: Next 300 kWh (601–1000)   → 54.6 sen/kWh
 */
object BillCalculator {

    private const val RATE_BLOCK1 = 0.218  // RM per kWh (21.8 sen)
    private const val RATE_BLOCK2 = 0.334  // RM per kWh (33.4 sen)
    private const val RATE_BLOCK3 = 0.516  // RM per kWh (51.6 sen)
    private const val RATE_BLOCK4 = 0.546  // RM per kWh (54.6 sen)

    private const val BLOCK1_LIMIT = 200.0
    private const val BLOCK2_LIMIT = 300.0
    private const val BLOCK3_LIMIT = 600.0
    private const val BLOCK4_LIMIT = 1000.0

    /**
     * Calculates the total electricity charges based on units used.
     * @param units Number of kWh used (must be between 1 and 1000)
     * @return Total charges in RM
     */
    fun calculateTotalCharges(units: Double): Double {
        var total = 0.0

        if (units <= 0) return 0.0

        // Block 1: 1 – 200 kWh
        val block1Units = minOf(units, BLOCK1_LIMIT)
        total += block1Units * RATE_BLOCK1

        if (units > BLOCK1_LIMIT) {
            // Block 2: 201 – 300 kWh
            val block2Units = minOf(units - BLOCK1_LIMIT, BLOCK2_LIMIT - BLOCK1_LIMIT)
            total += block2Units * RATE_BLOCK2
        }

        if (units > BLOCK2_LIMIT) {
            // Block 3: 301 – 600 kWh
            val block3Units = minOf(units - BLOCK2_LIMIT, BLOCK3_LIMIT - BLOCK2_LIMIT)
            total += block3Units * RATE_BLOCK3
        }

        if (units > BLOCK3_LIMIT) {
            // Block 4: 601 – 1000 kWh
            val block4Units = minOf(units - BLOCK3_LIMIT, BLOCK4_LIMIT - BLOCK3_LIMIT)
            total += block4Units * RATE_BLOCK4
        }

        return total
    }

    /**
     * Calculates the final cost after applying the rebate.
     * @param totalCharges Total charges in RM
     * @param rebatePercent Rebate percentage (0–5)
     * @return Final cost in RM after rebate deduction
     */
    fun calculateFinalCost(totalCharges: Double, rebatePercent: Int): Double {
        val rebateFraction = rebatePercent / 100.0
        return totalCharges - (totalCharges * rebateFraction)
    }

    /**
     * Validates the units input.
     * @param units String input from user
     * @return Validation result: null if valid, error message string if invalid
     */
    fun validateUnits(units: String): String? {
        if (units.isBlank()) return "Please enter the number of units used."
        val value = units.toDoubleOrNull() ?: return "Please enter a valid number."
        if (value < 1) return "Units must be at least 1 kWh."
        if (value > 1000) return "Units cannot exceed 1000 kWh."
        return null // Valid
    }
}
