package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AcademicFeeBreakdown
import com.example.model.College
import com.example.model.CourseFee
import com.example.model.StudentProfile
import com.example.ui.theme.CobaltBlue
import com.example.ui.theme.MoneyGreen
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftBlack

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentFormScreen(
    colleges: List<College>,
    initialProfile: StudentProfile,
    onBack: () -> Unit,
    onSubmit: (StudentProfile, AcademicFeeBreakdown) -> Unit
) {
    BackHandler { onBack() }

    // Form states initialized with existing values so backwards navigation does NOT lose input (PRD Section 5)
    var fullName by remember { mutableStateOf(initialProfile.fullName) }

    // College & Course Selection
    val selectedCollege = remember(initialProfile.collegeId, colleges) {
        colleges.firstOrNull { it.id == initialProfile.collegeId } ?: colleges.firstOrNull()
    }
    var currentCollege by remember { mutableStateOf(selectedCollege) }
    var currentCourse by remember {
        mutableStateOf(
            currentCollege?.courses?.firstOrNull { it.name == initialProfile.courseName }
                ?: currentCollege?.courses?.firstOrNull()
        )
    }

    var collegeDropdownExpanded by remember { mutableStateOf(false) }
    var collegeSearchQuery by remember { mutableStateOf("") }
    var courseDropdownExpanded by remember { mutableStateOf(false) }

    // Dropdown fields
    val yearOptions = listOf("1st Year", "2nd Year", "3rd Year", "4th Year", "Post Graduate")
    var selectedYear by remember { mutableStateOf(initialProfile.yearOfStudy) }
    var yearDropdownExpanded by remember { mutableStateOf(false) }

    val categoryOptions = listOf("General", "OBC", "SC", "ST", "EWS")
    var selectedCategory by remember { mutableStateOf(initialProfile.category) }
    var categoryDropdownExpanded by remember { mutableStateOf(false) }

    val genderOptions = listOf("Male", "Female", "Transgender / Other")
    var selectedGender by remember { mutableStateOf(initialProfile.gender) }
    var genderDropdownExpanded by remember { mutableStateOf(false) }

    val religionOptions = listOf("Hindu", "Muslim", "Christian", "Sikh", "Buddhist", "Jain", "Parsi", "Other")
    var selectedReligion by remember { mutableStateOf(initialProfile.religion) }
    var religionDropdownExpanded by remember { mutableStateOf(false) }

    val stateOptions = listOf(
        "Punjab", "Delhi", "Maharashtra", "Haryana", "Karnataka", "Tamil Nadu",
        "Uttar Pradesh", "Rajasthan", "Gujarat", "West Bengal", "Kerala", "Bihar",
        "Madhya Pradesh", "Andhra Pradesh", "Telangana", "Other State"
    )
    var selectedState by remember { mutableStateOf(initialProfile.state) }
    var stateDropdownExpanded by remember { mutableStateOf(false) }

    // Numeric inputs with validation
    var familyIncomeStr by remember {
        mutableStateOf(if (initialProfile.yearlyFamilyIncome > 0) initialProfile.yearlyFamilyIncome.toString() else "300000")
    }
    var marksPercentageStr by remember {
        mutableStateOf(if (initialProfile.marksPercentage > 0) initialProfile.marksPercentage.toString() else "82.5")
    }

    // Boolean toggles
    var disability by remember { mutableStateOf(initialProfile.disability) }
    var armedForcesWard by remember { mutableStateOf(initialProfile.armedForcesWard) }
    var onlyGirlChild by remember { mutableStateOf(initialProfile.onlyGirlChild) }

    // Validation checks
    val incomeVal = familyIncomeStr.toLongOrNull() ?: -1L
    val isIncomeValid = incomeVal >= 0L

    val marksVal = marksPercentageStr.toDoubleOrNull() ?: -1.0
    val isMarksValid = marksVal in 0.0..100.0

    val isFormValid = fullName.isNotBlank() && currentCollege != null && currentCourse != null && isIncomeValid && isMarksValid

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Scholarship Search & Profile",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to Home"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PureWhite)
            )
        },
        containerColor = Color(0xFFF8FAFC)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .testTag("student_form_screen")
        ) {
            // Contextual Information Banner explaining sensitive requests (PRD Section 5)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFEFF6FF))
                    .border(1.dp, Color(0xFFBFDBFE), RoundedCornerShape(12.dp))
                    .padding(14.dp)
            ) {
                Row(verticalAlignment = Alignment.Top) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Why we ask",
                        tint = CobaltBlue,
                        modifier = Modifier
                            .size(20.dp)
                            .padding(top = 2.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Why we collect eligibility details",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = CobaltBlue
                            )
                        )
                        Text(
                            text = "Government and institutional scholarships in India require specific criteria (such as income ceilings, category reservations, or armed forces status). Your details are processed safely to match verified schemes.",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = Color(0xFF1E3A8A),
                                lineHeight = 16.sp
                            ),
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // SECTION 1: Personal Details
            FormSectionTitle(title = "1. Student Particulars")
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    // Full Name
                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it },
                        label = { Text("Student Full Name") },
                        placeholder = { Text("e.g. Priya Sharma") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("student_fullname_input"),
                        singleLine = true
                    )

                    // Gender Dropdown
                    FormDropdownSelector(
                        label = "Gender",
                        selected = selectedGender,
                        options = genderOptions,
                        expanded = genderDropdownExpanded,
                        onExpandedChange = { genderDropdownExpanded = it },
                        onSelect = { selectedGender = it }
                    )

                    // Category Dropdown
                    FormDropdownSelector(
                        label = "Category / Caste Group",
                        selected = selectedCategory,
                        options = categoryOptions,
                        expanded = categoryDropdownExpanded,
                        onExpandedChange = { categoryDropdownExpanded = it },
                        onSelect = { selectedCategory = it }
                    )

                    // Religion Dropdown
                    FormDropdownSelector(
                        label = "Religion (for Minority Welfare Schemes)",
                        selected = selectedReligion,
                        options = religionOptions,
                        expanded = religionDropdownExpanded,
                        onExpandedChange = { religionDropdownExpanded = it },
                        onSelect = { selectedReligion = it }
                    )

                    // State Dropdown
                    FormDropdownSelector(
                        label = "Home / Domicile State",
                        selected = selectedState,
                        options = stateOptions,
                        expanded = stateDropdownExpanded,
                        onExpandedChange = { stateDropdownExpanded = it },
                        onSelect = { selectedState = it }
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // SECTION 2: College & Course
            FormSectionTitle(title = "2. College & Academic Fees")
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    // College Dropdown populated from local college dictionary
                    Column {
                        Text(
                            text = "College / Institution (from College Dictionary)",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .border(1.dp, Color(0xFFCBD5E1), RoundedCornerShape(10.dp))
                                .clickable { collegeDropdownExpanded = true }
                                .padding(14.dp)
                                .testTag("college_select_dropdown")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = currentCollege?.name ?: "Select College",
                                    style = MaterialTheme.typography.bodyMedium.copy(color = SoftBlack)
                                )
                                Icon(imageVector = Icons.Default.KeyboardArrowDown, contentDescription = "Expand")
                            }

                            DropdownMenu(
                                expanded = collegeDropdownExpanded,
                                onDismissRequest = { collegeDropdownExpanded = false },
                                modifier = Modifier.fillMaxWidth(0.85f)
                            ) {
                                colleges.forEach { college ->
                                    DropdownMenuItem(
                                        text = {
                                            Column {
                                                Text(college.name, fontWeight = FontWeight.Bold)
                                                Text("State: ${college.state}", style = MaterialTheme.typography.bodySmall)
                                            }
                                        },
                                        onClick = {
                                            currentCollege = college
                                            currentCourse = college.courses.firstOrNull()
                                            collegeDropdownExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // Course Dropdown populated based on selected college
                    Column {
                        Text(
                            text = "Course / Program",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .border(1.dp, Color(0xFFCBD5E1), RoundedCornerShape(10.dp))
                                .clickable { courseDropdownExpanded = true }
                                .padding(14.dp)
                                .testTag("course_select_dropdown")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = currentCourse?.name ?: "Select Course",
                                    style = MaterialTheme.typography.bodyMedium.copy(color = SoftBlack)
                                )
                                Icon(imageVector = Icons.Default.KeyboardArrowDown, contentDescription = "Expand")
                            }

                            DropdownMenu(
                                expanded = courseDropdownExpanded,
                                onDismissRequest = { courseDropdownExpanded = false },
                                modifier = Modifier.fillMaxWidth(0.85f)
                            ) {
                                currentCollege?.courses?.forEach { course ->
                                    DropdownMenuItem(
                                        text = {
                                            Column {
                                                Text(course.name, fontWeight = FontWeight.SemiBold)
                                                Text(
                                                    "Tuition: ₹${course.tuitionFee} • Exam: ₹${course.examFee} • Other: ₹${course.otherFees}",
                                                    style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF64748B))
                                                )
                                            }
                                        },
                                        onClick = {
                                            currentCourse = course
                                            courseDropdownExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // Year of study
                    FormDropdownSelector(
                        label = "Year of Study",
                        selected = selectedYear,
                        options = yearOptions,
                        expanded = yearDropdownExpanded,
                        onExpandedChange = { yearDropdownExpanded = it },
                        onSelect = { selectedYear = it }
                    )

                    // Academic Marks percentage
                    OutlinedTextField(
                        value = marksPercentageStr,
                        onValueChange = { marksPercentageStr = it },
                        label = { Text("Previous Examination Marks Percentage (0 - 100)") },
                        placeholder = { Text("e.g. 85.5") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        isError = !isMarksValid,
                        supportingText = {
                            if (!isMarksValid) {
                                Text("Please enter a valid percentage between 0 and 100", color = MaterialTheme.colorScheme.error)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("marks_percentage_input"),
                        singleLine = true
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // SECTION 3: Financial & Special Criteria
            FormSectionTitle(title = "3. Financial & Special Quotas")
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    // Yearly family income
                    OutlinedTextField(
                        value = familyIncomeStr,
                        onValueChange = { familyIncomeStr = it },
                        label = { Text("Yearly Gross Family Income (in INR)") },
                        placeholder = { Text("e.g. 250000") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        isError = !isIncomeValid,
                        supportingText = {
                            if (!isIncomeValid) {
                                Text("Income cannot be negative", color = MaterialTheme.colorScheme.error)
                            } else {
                                Text("Gross parental income as per official Income Certificate")
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("family_income_input"),
                        singleLine = true
                    )

                    // Toggle 1: Disability
                    QuotaToggle(
                        title = "Specially Abled / Disability (≥ 40%)",
                        subtitle = "Qualifies for AICTE Saksham and special assistance schemes",
                        checked = disability,
                        onCheckedChange = { disability = it },
                        testTag = "disability_toggle"
                    )

                    // Toggle 2: Armed forces ward
                    QuotaToggle(
                        title = "Ward of Ex-Servicemen / Armed Forces",
                        subtitle = "Qualifies for Prime Minister's Scholarship Scheme (PMSS)",
                        checked = armedForcesWard,
                        onCheckedChange = { armedForcesWard = it },
                        testTag = "armed_forces_toggle"
                    )

                    // Toggle 3: Only girl child
                    QuotaToggle(
                        title = "Only Girl Child / Single Girl in Family",
                        subtitle = "Qualifies for dedicated AICTE Pragati and girl child schemes",
                        checked = onlyGirlChild,
                        onCheckedChange = { onlyGirlChild = it },
                        testTag = "only_girl_child_toggle"
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Submit Button
            Button(
                onClick = {
                    if (isFormValid && currentCollege != null && currentCourse != null) {
                        val profile = StudentProfile(
                            fullName = fullName.trim(),
                            collegeId = currentCollege!!.id,
                            collegeName = currentCollege!!.name,
                            courseName = currentCourse!!.name,
                            yearOfStudy = selectedYear,
                            category = selectedCategory,
                            gender = selectedGender,
                            religion = selectedReligion,
                            state = selectedState,
                            yearlyFamilyIncome = incomeVal,
                            marksPercentage = marksVal,
                            disability = disability,
                            armedForcesWard = armedForcesWard,
                            onlyGirlChild = onlyGirlChild
                        )

                        val feeBreakdown = AcademicFeeBreakdown(
                            collegeName = currentCollege!!.name,
                            courseName = currentCourse!!.name,
                            tuitionFee = currentCourse!!.tuitionFee,
                            examFee = currentCourse!!.examFee,
                            otherFees = currentCourse!!.otherFees,
                            hostelFee = currentCourse!!.hostelFee,
                            lastVerifiedDate = currentCourse!!.lastVerified
                        )

                        onSubmit(profile, feeBreakdown)
                    }
                },
                enabled = isFormValid,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("submit_student_form_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CobaltBlue)
            ) {
                Text(
                    text = "Match Eligible Scholarships & Bill",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = PureWhite
                    )
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun FormSectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge.copy(
            color = CobaltBlue,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.5.sp
        ),
        modifier = Modifier.padding(bottom = 8.dp)
    )
}

@Composable
private fun FormDropdownSelector(
    label: String,
    selected: String,
    options: List<String>,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    onSelect: (String) -> Unit
) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .border(1.dp, Color(0xFFCBD5E1), RoundedCornerShape(10.dp))
                .clickable { onExpandedChange(true) }
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = selected, style = MaterialTheme.typography.bodyMedium.copy(color = SoftBlack))
                Icon(imageVector = Icons.Default.KeyboardArrowDown, contentDescription = "Expand $label")
            }

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { onExpandedChange(false) },
                modifier = Modifier.fillMaxWidth(0.85f)
            ) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option) },
                        onClick = {
                            onSelect(option)
                            onExpandedChange(false)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun QuotaToggle(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFFF8FAFC))
            .padding(12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = SoftBlack
                )
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = Color(0xFF64748B),
                    lineHeight = 14.sp
                )
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = PureWhite,
                checkedTrackColor = MoneyGreen
            ),
            modifier = Modifier.testTag(testTag)
        )
    }
}
