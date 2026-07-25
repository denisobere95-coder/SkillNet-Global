package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.ProfileEntity
import com.example.ui.SkillNetViewModel
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.IndigoHighlight
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.TealSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CvBuilderScreen(
    viewModel: SkillNetViewModel,
    modifier: Modifier = Modifier
) {
    val profile by viewModel.profileState.collectAsState()
    val cvUiState by viewModel.cvUiState.collectAsState()
    val context = LocalContext.current

    val p = profile ?: ProfileEntity()

    var isEditMode by remember { mutableStateOf(false) }

    var nameInput by remember(p) { mutableStateOf(p.name) }
    var headlineInput by remember(p) { mutableStateOf(p.headline) }
    var emailInput by remember(p) { mutableStateOf(p.email) }
    var locationInput by remember(p) { mutableStateOf(p.location) }
    var educationInput by remember(p) { mutableStateOf(p.education) }
    var experienceInput by remember(p) { mutableStateOf(p.experienceSummary) }
    var skillsInput by remember(p) { mutableStateOf(p.topSkills) }
    var bioInput by remember(p) { mutableStateOf(p.bio) }

    val templates = listOf("Modern Tech", "Executive Minimal", "Creative Spark")

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .testTag("cv_builder_screen"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "AI CV BUILDER",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = TealSecondary,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = "Verified Professional Profile",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold)
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(top = 2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Verified,
                            contentDescription = "Cloud Firestore Synced",
                            tint = EmeraldAccent,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Cloud Firestore Database Synced",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = EmeraldAccent,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                }

                IconButton(
                    onClick = {
                        if (isEditMode) {
                            viewModel.updateProfileData(
                                name = nameInput,
                                headline = headlineInput,
                                location = locationInput,
                                bio = bioInput,
                                skills = skillsInput,
                                experience = experienceInput,
                                education = educationInput
                            )
                            isEditMode = false
                        } else {
                            isEditMode = true
                        }
                    },
                    modifier = Modifier.testTag("toggle_cv_edit_mode")
                ) {
                    Icon(
                        imageVector = if (isEditMode) Icons.Default.Save else Icons.Default.Edit,
                        contentDescription = "Edit or Save Profile",
                        tint = TealSecondary
                    )
                }
            }
        }

        // Action Toolbar & Mode Switcher
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = {
                                viewModel.generateAiCvSummary(
                                    name = nameInput,
                                    headline = headlineInput,
                                    skills = skillsInput,
                                    experience = experienceInput,
                                    education = educationInput
                                )
                            },
                            enabled = !cvUiState.isGeneratingSummary,
                            colors = ButtonDefaults.buttonColors(containerColor = IndigoHighlight),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("generate_with_ai_button")
                        ) {
                            if (cvUiState.isGeneratingSummary) {
                                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Gemini AI Generating...")
                            } else {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Generate with AI")
                            }
                        }

                        OutlinedButton(
                            onClick = { isEditMode = !isEditMode },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(if (isEditMode) "Preview CV" else "Edit Fields")
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Select Template Aesthetic:",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(templates) { tmpl ->
                            FilterChip(
                                selected = cvUiState.selectedTemplate == tmpl,
                                onClick = { viewModel.selectCvTemplate(tmpl) },
                                label = { Text(tmpl) },
                                modifier = Modifier.testTag("template_chip_$tmpl"),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = TealSecondary,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                }
            }
        }

        // Editable Form or Formatted Live CV
        if (isEditMode) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Section 1: Personal Information
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Person, contentDescription = null, tint = TealSecondary, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Personal Information",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }

                        OutlinedTextField(
                            value = nameInput,
                            onValueChange = { nameInput = it },
                            label = { Text("Full Name") },
                            placeholder = { Text("e.g. Denis Obere") },
                            modifier = Modifier.fillMaxWidth().testTag("cv_input_name"),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp)
                        )

                        OutlinedTextField(
                            value = headlineInput,
                            onValueChange = { headlineInput = it },
                            label = { Text("Professional Headline / Target Role") },
                            placeholder = { Text("e.g. Senior Mobile & Cloud Architect") },
                            modifier = Modifier.fillMaxWidth().testTag("cv_input_headline"),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp)
                        )

                        OutlinedTextField(
                            value = emailInput,
                            onValueChange = { emailInput = it },
                            label = { Text("Email Address / Contact") },
                            placeholder = { Text("e.g. denis@skillnet.global") },
                            modifier = Modifier.fillMaxWidth().testTag("cv_input_email"),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp)
                        )

                        OutlinedTextField(
                            value = locationInput,
                            onValueChange = { locationInput = it },
                            label = { Text("Location") },
                            placeholder = { Text("e.g. Nairobi, Kenya / Remote") },
                            modifier = Modifier.fillMaxWidth().testTag("cv_input_location"),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp)
                        )

                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                        // Section 2: Education & Credentials
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.School, contentDescription = null, tint = TealSecondary, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Education & Academic Credentials",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }

                        OutlinedTextField(
                            value = educationInput,
                            onValueChange = { educationInput = it },
                            label = { Text("Education Details") },
                            placeholder = { Text("e.g. B.Sc. Computer Science - University of Nairobi (2018 - 2022)") },
                            modifier = Modifier.fillMaxWidth().testTag("cv_input_education"),
                            minLines = 2,
                            shape = RoundedCornerShape(12.dp)
                        )

                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                        // Section 3: Work Experience
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Work, contentDescription = null, tint = TealSecondary, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Work Experience & History",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }

                        OutlinedTextField(
                            value = experienceInput,
                            onValueChange = { experienceInput = it },
                            label = { Text("Work Experience Summary") },
                            placeholder = { Text("e.g. Senior Mobile Architect at FinTech Global (2022 - Present)...") },
                            modifier = Modifier.fillMaxWidth().testTag("cv_input_experience"),
                            minLines = 3,
                            shape = RoundedCornerShape(12.dp)
                        )

                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                        // Section 4: Core Skills
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Check, contentDescription = null, tint = EmeraldAccent, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Top Skills & Competencies",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }

                        OutlinedTextField(
                            value = skillsInput,
                            onValueChange = { skillsInput = it },
                            label = { Text("Top Skills (comma separated)") },
                            placeholder = { Text("e.g. Kotlin, Jetpack Compose, Room, Firebase, REST APIs") },
                            modifier = Modifier.fillMaxWidth().testTag("cv_input_skills"),
                            shape = RoundedCornerShape(12.dp)
                        )

                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                        // Section 5: AI Executive Summary
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = IndigoHighlight, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Professional Executive Summary",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                )
                            }

                            Button(
                                onClick = {
                                    viewModel.generateAiCvSummary(
                                        name = nameInput,
                                        headline = headlineInput,
                                        skills = skillsInput,
                                        experience = experienceInput,
                                        education = educationInput
                                    )
                                },
                                enabled = !cvUiState.isGeneratingSummary,
                                colors = ButtonDefaults.buttonColors(containerColor = IndigoHighlight),
                                shape = RoundedCornerShape(20.dp),
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier.testTag("generate_with_ai_field_button")
                            ) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Generate with AI", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                            }
                        }

                        OutlinedTextField(
                            value = bioInput,
                            onValueChange = { bioInput = it },
                            label = { Text("Bio / Summary") },
                            placeholder = { Text("Tap 'Generate with AI' to automatically write a high-impact summary...") },
                            modifier = Modifier.fillMaxWidth().testTag("cv_input_bio"),
                            minLines = 3,
                            shape = RoundedCornerShape(12.dp)
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Save Button
                        Button(
                            onClick = {
                                viewModel.updateProfileData(
                                    name = nameInput,
                                    headline = headlineInput,
                                    location = locationInput,
                                    bio = bioInput,
                                    skills = skillsInput,
                                    experience = experienceInput,
                                    education = educationInput
                                )
                                isEditMode = false
                                Toast.makeText(context, "CV & Profile saved to Room & Cloud Firestore!", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("save_cv_button"),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = TealSecondary)
                        ) {
                            Icon(Icons.Default.Save, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Save Profile & Build CV",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            }
        } else {
            // Live Rendered CV Document
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("formatted_cv_document"),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {

                        // CV Header
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = TealSecondary.copy(alpha = 0.15f),
                                modifier = Modifier.size(56.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Person,
                                        contentDescription = null,
                                        tint = TealSecondary,
                                        modifier = Modifier.size(32.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(16.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = p.name,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(
                                        imageVector = Icons.Default.Verified,
                                        contentDescription = "Verified Profile",
                                        tint = EmeraldAccent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Text(
                                    text = p.headline,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = TealSecondary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(12.dp))
                                    Spacer(modifier = Modifier.width(2.dp))
                                    Text(
                                        text = p.location,
                                        style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    )
                                    if (p.email.isNotBlank()) {
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "• ${p.email}",
                                            style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        )
                                    }
                                }
                            }
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))

                        // Professional Summary
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "PROFESSIONAL SUMMARY",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                )
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(Icons.Default.AutoAwesome, contentDescription = "Gemini AI Synthesized", tint = IndigoHighlight, modifier = Modifier.size(14.dp))
                        }
                        Text(
                            text = p.bio,
                            style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                            modifier = Modifier.padding(top = 4.dp)
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Top Skills Tags
                        Text(
                            text = "VERIFIED CORE COMPETENCIES",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(modifier = Modifier.fillMaxWidth()) {
                            val skillsList = p.topSkills.split(",").map { it.trim() }
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(skillsList) { skill ->
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = EmeraldAccent.copy(alpha = 0.12f)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Default.Check, contentDescription = null, tint = EmeraldAccent, modifier = Modifier.size(12.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = skill,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    color = EmeraldAccent,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Experience Section
                        Text(
                            text = "WORK EXPERIENCE",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                        )
                        Text(
                            text = p.experienceSummary,
                            style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                            modifier = Modifier.padding(top = 4.dp)
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Education & Credentials
                        Text(
                            text = "EDUCATION & CERTIFICATIONS",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                        )
                        Text(
                            text = p.education,
                            style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                            modifier = Modifier.padding(top = 4.dp)
                        )

                        HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))

                        // Share / Copy buttons
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    val clip = ClipData.newPlainText("SkillNet CV", "${p.name}\n${p.headline}\n${p.bio}\n\nEducation:\n${p.education}\n\nExperience:\n${p.experienceSummary}")
                                    clipboard.setPrimaryClip(clip)
                                    Toast.makeText(context, "CV text copied to clipboard!", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("copy_cv_button")
                            ) {
                                Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Copy Text")
                            }

                            Button(
                                onClick = {
                                    Toast.makeText(context, "SkillNet Verified CV Link: https://skillnet.global/cv/${p.name.lowercase().replace(" ", "-")}", Toast.LENGTH_LONG).show()
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("share_cv_button"),
                                colors = ButtonDefaults.buttonColors(containerColor = TealSecondary)
                            ) {
                                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Share Link")
                            }
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
