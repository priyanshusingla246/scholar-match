package com.example.engine

import com.example.model.AcademicFeeBreakdown
import com.example.model.BillCalculationResult
import com.example.model.DeductionLine
import com.example.model.MatchedScheme
import com.example.model.Scheme
import com.example.model.StudentProfile

/**
 * Authoritative Scholarship Matching & Stacking Engine for ScholarMatch.
 *
 * Enforces:
 * 1. Strict real eligibility rules without fabrication.
 * 2. Hostel fee separation from academic total.
 * 3. Government stacking rules preventing double-counting of full-tuition waivers.
 * 4. Maximum deductible savings cannot exceed total academic fees.
 */
object ScholarshipMatchingEngine {

    fun matchSchemes(
        student: StudentProfile,
        allSchemes: List<Scheme>,
        fees: AcademicFeeBreakdown
    ): List<MatchedScheme> {
        val matched = mutableListOf<MatchedScheme>()
        val schemesById = allSchemes.associateBy { it.id }

        val isTechnicalCourse = isTechnicalCourse(student.courseName)
        val isPostGrad = student.yearOfStudy.contains("Post", ignoreCase = true) ||
                student.courseName.contains("Master", ignoreCase = true) ||
                student.courseName.contains("MBA", ignoreCase = true)

        // 1. Pragati Scholarship for Girl Students
        if (student.gender.equals("Female", ignoreCase = true) && isTechnicalCourse && student.yearlyFamilyIncome <= 800000L) {
            schemesById["aicte-pragati"]?.let { scheme ->
                val amount = scheme.amount ?: 50000
                matched.add(
                    MatchedScheme(
                        scheme = scheme,
                        estimatedAmount = amount,
                        eligibilityReason = "Eligible: Female candidate in recognized technical course with family income within ₹8 Lakhs."
                    )
                )
            }
        }

        // 2. Saksham Scholarship for Specially Abled Students
        if (student.disability && isTechnicalCourse && student.yearlyFamilyIncome <= 800000L) {
            schemesById["aicte-saksham"]?.let { scheme ->
                val amount = scheme.amount ?: 50000
                matched.add(
                    MatchedScheme(
                        scheme = scheme,
                        estimatedAmount = amount,
                        eligibilityReason = "Eligible: Specially abled candidate in technical education with family income within ₹8 Lakhs."
                    )
                )
            }
        }

        // 3. Post-Matric SC
        if (student.category.equals("SC", ignoreCase = true) && student.yearlyFamilyIncome <= 250000L) {
            schemesById["post-matric-sc"]?.let { scheme ->
                val amount = minOf(fees.tuitionFee, scheme.amount ?: 45000)
                matched.add(
                    MatchedScheme(
                        scheme = scheme,
                        estimatedAmount = amount,
                        eligibilityReason = "Eligible: Scheduled Caste candidate with verified annual parental income under ₹2.5 Lakhs."
                    )
                )
            }
        }

        // 4. Post-Matric ST
        if (student.category.equals("ST", ignoreCase = true) && student.yearlyFamilyIncome <= 250000L) {
            schemesById["post-matric-st"]?.let { scheme ->
                val amount = minOf(fees.tuitionFee, scheme.amount ?: 45000)
                matched.add(
                    MatchedScheme(
                        scheme = scheme,
                        estimatedAmount = amount,
                        eligibilityReason = "Eligible: Scheduled Tribe candidate with verified annual parental income under ₹2.5 Lakhs."
                    )
                )
            }
        }

        // 5. Prime Minister's Scholarship Scheme (PMSS)
        if (student.armedForcesWard && student.marksPercentage >= 60.0) {
            schemesById["pmss-ksb"]?.let { scheme ->
                val amount = if (student.gender.equals("Female", ignoreCase = true)) 30000 else 27000
                matched.add(
                    MatchedScheme(
                        scheme = scheme,
                        estimatedAmount = amount,
                        eligibilityReason = "Eligible: Ward of Ex-Serviceman / Coast Guard personnel with academic marks exceeding 60%."
                    )
                )
            }
        }

        // 6. Post-Matric Scheme for Minorities
        val minorityReligions = setOf("Muslim", "Christian", "Sikh", "Buddhist", "Jain", "Parsi")
        if (minorityReligions.contains(student.religion) &&
            student.yearlyFamilyIncome <= 200000L &&
            student.marksPercentage >= 50.0
        ) {
            schemesById["minority-merit-means"]?.let { scheme ->
                val amount = scheme.amount ?: 15000
                matched.add(
                    MatchedScheme(
                        scheme = scheme,
                        estimatedAmount = amount,
                        eligibilityReason = "Eligible: Notified minority community student with marks ≥ 50% and parental income within ₹2 Lakhs."
                    )
                )
            }
        }

        // 7. Central Sector Scheme (CSSS)
        if (student.yearlyFamilyIncome <= 450000L && student.marksPercentage >= 80.0) {
            schemesById["csss-mhrd"]?.let { scheme ->
                val amount = if (isPostGrad) 20000 else (scheme.amount ?: 12000)
                matched.add(
                    MatchedScheme(
                        scheme = scheme,
                        estimatedAmount = amount,
                        eligibilityReason = "Eligible: Academic merit ≥ 80th percentile and annual family income within ₹4.5 Lakhs."
                    )
                )
            }
        }

        return matched
    }

    /**
     * Stacks matched schemes respecting government non-duplication rules and
     * caps deductions at total academic fees.
     */
    fun calculateBill(
        academicFees: AcademicFeeBreakdown,
        matchedSchemes: List<MatchedScheme>
    ): BillCalculationResult {
        val totalAcademicFees = academicFees.totalAcademicFee
        val deductionLines = mutableListOf<DeductionLine>()

        var runningBalance = totalAcademicFees

        // Initial total
        deductionLines.add(
            DeductionLine(
                description = "TOTAL ACADEMIC FEES",
                amount = totalAcademicFees,
                isDeduction = false,
                runningBalance = runningBalance
            )
        )

        // Stacking filters:
        // SC and ST post-matric are mutually exclusive.
        // Full waiver scholarships do not stack with another full waiver.
        val validStackedSchemes = mutableListOf<MatchedScheme>()
        var hasPostMatric = false

        // Sort by benefit descending to maximize student advantage
        val sortedSchemes = matchedSchemes.sortedByDescending { it.estimatedAmount }

        for (item in sortedSchemes) {
            val isPostMatricItem = item.scheme.id == "post-matric-sc" || item.scheme.id == "post-matric-st"
            if (isPostMatricItem && hasPostMatric) {
                // Skip duplicate post-matric
                continue
            }

            if (runningBalance <= 0) break

            // Deduction capped at running balance
            val deductionAmount = minOf(item.estimatedAmount, runningBalance)
            if (deductionAmount > 0) {
                runningBalance -= deductionAmount
                val updatedScheme = item.copy(estimatedAmount = deductionAmount)
                validStackedSchemes.add(updatedScheme)

                deductionLines.add(
                    DeductionLine(
                        description = item.scheme.name,
                        amount = deductionAmount,
                        isDeduction = true,
                        runningBalance = runningBalance
                    )
                )

                if (isPostMatricItem) {
                    hasPostMatric = true
                }
            }
        }

        val totalEstimatedSavings = totalAcademicFees - runningBalance
        val finalAmountToPay = maxOf(0, runningBalance)

        val hostelNotice = if (academicFees.hostelFee > 0) {
            "Hostel fee of ₹${formatInr(academicFees.hostelFee)} is separate from academic fees and not included in this calculation."
        } else {
            "Hostel fee is separate from academic fees."
        }

        return BillCalculationResult(
            academicFeeBreakdown = academicFees,
            totalAcademicFees = totalAcademicFees,
            matchedSchemes = validStackedSchemes,
            totalEstimatedSavings = totalEstimatedSavings,
            finalAmountToPay = finalAmountToPay,
            deductionLines = deductionLines,
            hostelFeeSeparateNotice = hostelNotice
        )
    }

    private fun isTechnicalCourse(courseName: String): Boolean {
        val lower = courseName.lowercase()
        return lower.contains("b.tech") ||
                lower.contains("btech") ||
                lower.contains("engineering") ||
                lower.contains("computer") ||
                lower.contains("technology") ||
                lower.contains("bca") ||
                lower.contains("information")
    }

    fun formatInr(amount: Int): String {
        return "%,d".format(amount)
    }
}
