package com.example

import com.example.engine.ScholarshipMatchingEngine
import com.example.model.AcademicFeeBreakdown
import com.example.model.Scheme
import com.example.model.StudentProfile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ScholarMatchEngineTest {

    private val sampleSchemes = listOf(
        Scheme(
            id = "csss-mhrd",
            name = "Central Sector Scheme (CSSS)",
            provider = "Ministry of Education",
            amount = 12000
        ),
        Scheme(
            id = "aicte-pragati",
            name = "AICTE Pragati Scheme for Girls",
            provider = "AICTE",
            amount = 50000
        ),
        Scheme(
            id = "post-matric-sc",
            name = "Post-Matric Scholarship for SC",
            provider = "Ministry of Social Justice",
            amount = 45000
        ),
        Scheme(
            id = "pmss-ksb",
            name = "Prime Minister's Scholarship Scheme (PMSS)",
            provider = "Kendriya Sainik Board",
            amount = 30000
        )
    )

    private val sampleFees = AcademicFeeBreakdown(
        collegeName = "SAMPLE College 1",
        courseName = "B.Tech Computer Science",
        tuitionFee = 100000,
        examFee = 5000,
        otherFees = 10000,
        hostelFee = 60000,
        lastVerifiedDate = "2026-12-01"
    )

    @Test
    fun testAcademicFeeCalculationExcludesHostelFee() {
        // PRD Principle 3 & Section 6:
        // TOTAL FEES = Tuition Fee + Exam Fee + Other Fees
        // Hostel fees must NEVER be included in TOTAL FEES
        assertEquals(115000, sampleFees.totalAcademicFee)
        // Verify hostel fee of 60,000 is separate
        assertEquals(60000, sampleFees.hostelFee)
    }

    @Test
    fun testPragatiEligibilityForFemaleTechnicalStudents() {
        val student = StudentProfile(
            fullName = "Ananya Roy",
            courseName = "B.Tech Computer Science",
            gender = "Female",
            yearlyFamilyIncome = 500000L,
            marksPercentage = 75.0
        )

        val matches = ScholarshipMatchingEngine.matchSchemes(student, sampleSchemes, sampleFees)
        val hasPragati = matches.any { it.scheme.id == "aicte-pragati" }
        assertTrue("Female technical student with income <= 8L should match Pragati", hasPragati)
    }

    @Test
    fun testPostMatricSCEligibility() {
        val scStudent = StudentProfile(
            fullName = "Ramesh Kumar",
            courseName = "B.Tech Computer Science",
            category = "SC",
            yearlyFamilyIncome = 200000L,
            marksPercentage = 68.0
        )

        val matches = ScholarshipMatchingEngine.matchSchemes(scStudent, sampleSchemes, sampleFees)
        val hasSCPostMatric = matches.any { it.scheme.id == "post-matric-sc" }
        assertTrue("SC candidate with income <= 2.5L should qualify for Post-Matric SC", hasSCPostMatric)

        // Income above 2.5 Lakhs should NOT qualify
        val richStudent = scStudent.copy(yearlyFamilyIncome = 350000L)
        val richMatches = ScholarshipMatchingEngine.matchSchemes(richStudent, sampleSchemes, sampleFees)
        assertFalse("SC candidate with income > 2.5L should not qualify", richMatches.any { it.scheme.id == "post-matric-sc" })
    }

    @Test
    fun testBillCalculationAndStackingCap() {
        val eligibleStudent = StudentProfile(
            fullName = "Priya Sharma",
            courseName = "B.Tech Computer Science",
            gender = "Female",
            category = "SC",
            yearlyFamilyIncome = 200000L,
            marksPercentage = 85.0
        )

        val matchedSchemes = ScholarshipMatchingEngine.matchSchemes(eligibleStudent, sampleSchemes, sampleFees)
        val billResult = ScholarshipMatchingEngine.calculateBill(sampleFees, matchedSchemes)

        // Total fees must be academic fees (115,000), NOT including 60,000 hostel fee
        assertEquals(115000, billResult.totalAcademicFees)

        // Savings must not exceed total academic fees
        assertTrue(billResult.totalEstimatedSavings <= billResult.totalAcademicFees)

        // Final amount to pay = Total fees - Total savings
        assertEquals(
            billResult.totalAcademicFees - billResult.totalEstimatedSavings,
            billResult.finalAmountToPay
        )

        // Verify deductions lines exist
        assertTrue(billResult.deductionLines.isNotEmpty())
    }
}
