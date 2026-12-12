package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class CourseFee(
    val name: String = "",
    val tuitionFee: Int = 0,
    val examFee: Int = 0,
    val otherFees: Int = 0,
    val hostelFee: Int = 0,
    val lastVerified: String = ""
) {
    val totalAcademicFee: Int
        get() = tuitionFee + examFee + otherFees
}

@JsonClass(generateAdapter = true)
data class College(
    val id: String = "",
    val name: String = "",
    val state: String = "",
    val courses: List<CourseFee> = emptyList()
)

@JsonClass(generateAdapter = true)
data class CollegesData(
    val colleges: List<College> = emptyList()
)

@JsonClass(generateAdapter = true)
data class Scheme(
    val id: String = "",
    val name: String = "",
    val provider: String = "",
    val description: String = "",
    val youtubeId: String = "",
    val officialUrl: String = "",
    val applicationSteps: List<String> = emptyList(),
    val amount: Int? = null
)

@JsonClass(generateAdapter = true)
data class SchemesData(
    val schemes: List<Scheme> = emptyList()
)

data class StudentProfile(
    val fullName: String = "",
    val collegeId: String = "",
    val collegeName: String = "",
    val courseName: String = "",
    val yearOfStudy: String = "1st Year",
    val category: String = "General",
    val gender: String = "Male",
    val religion: String = "Hindu",
    val state: String = "Punjab",
    val yearlyFamilyIncome: Long = 0L,
    val marksPercentage: Double = 0.0,
    val disability: Boolean = false,
    val armedForcesWard: Boolean = false,
    val onlyGirlChild: Boolean = false
)

data class AcademicFeeBreakdown(
    val collegeName: String,
    val courseName: String,
    val tuitionFee: Int,
    val examFee: Int,
    val otherFees: Int,
    val hostelFee: Int,
    val lastVerifiedDate: String
) {
    val totalAcademicFee: Int
        get() = tuitionFee + examFee + otherFees
}

data class MatchedScheme(
    val scheme: Scheme,
    val estimatedAmount: Int,
    val eligibilityReason: String
)

data class DeductionLine(
    val description: String,
    val amount: Int,
    val isDeduction: Boolean,
    val runningBalance: Int
)

data class BillCalculationResult(
    val academicFeeBreakdown: AcademicFeeBreakdown,
    val totalAcademicFees: Int,
    val matchedSchemes: List<MatchedScheme>,
    val totalEstimatedSavings: Int,
    val finalAmountToPay: Int,
    val deductionLines: List<DeductionLine>,
    val hostelFeeSeparateNotice: String
)

@Keep
@IgnoreExtraProperties
data class SchemeHistoryItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val schemeId: String = "",
    val schemeName: String = "",
    val provider: String = "",
    val estimatedSavings: Int = 0,
    @ServerTimestamp val openedAt: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserProfile(
    val userId: String = "",
    val email: String = "",
    val displayName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
