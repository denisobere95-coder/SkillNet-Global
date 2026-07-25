package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Star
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.SkillNetViewModel
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.IndigoHighlight
import com.example.ui.theme.TealSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InterviewCoachScreen(
    viewModel: SkillNetViewModel,
    modifier: Modifier = Modifier
) {
    val interviewState by viewModel.interviewUiState.collectAsState()
    val interviewRecords by viewModel.interviewRecordsState.collectAsState()

    val roles = listOf(
        "Senior Android Developer",
        "Remote Executive Assistant",
        "Digital Marketing Specialist",
        "Solar Grid Technician"
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .testTag("interview_coach_screen"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Coach Banner Header
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_ai_coach_1784662609763),
                        contentDescription = "AI Interview Coach Avatar",
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )

                    Spacer(modifier = Modifier.width(16.dp))

                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = IndigoHighlight, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "GEMINI AI INTERVIEW COACH",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = IndigoHighlight,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                        Text(
                            text = "Practice & Master Global Role Interviews",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold)
                        )
                        Text(
                            text = "Get real-time feedback, clarity score & model answers",
                            style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                        )
                    }
                }
            }
        }

        // Target Role Selection
        item {
            Column {
                Text(
                    text = "Select Target Role:",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(roles) { role ->
                        val isSelected = interviewState.selectedRole == role
                        FilterChip(
                            selected = isSelected,
                            onClick = { viewModel.updateInterviewRole(role) },
                            label = { Text(role) },
                            modifier = Modifier.testTag("role_chip_$role"),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = TealSecondary,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
            }
        }

        // Active Question Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "SIMULATED INTERVIEW QUESTION",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = TealSecondary,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                        )

                        IconButton(
                            onClick = { viewModel.generateNextInterviewQuestion() },
                            enabled = !interviewState.isGeneratingQuestion,
                            modifier = Modifier.testTag("refresh_question_button")
                        ) {
                            if (interviewState.isGeneratingQuestion) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), color = TealSecondary)
                            } else {
                                Icon(Icons.Default.Refresh, contentDescription = "New Question", tint = TealSecondary)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = interviewState.currentQuestion,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            lineHeight = 22.sp
                        )
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Practice Answer Box & Voice Mic Simulation
                    OutlinedTextField(
                        value = interviewState.userAnswer,
                        onValueChange = { viewModel.updateInterviewAnswerText(it) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("interview_answer_input"),
                        placeholder = { Text("Type or dictate your structured answer here...") },
                        minLines = 3,
                        maxLines = 6,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = TealSecondary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Mic Button
                        Button(
                            onClick = { viewModel.toggleMicRecording() },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (interviewState.isRecordingMic) EmeraldAccent else MaterialTheme.colorScheme.primaryContainer,
                                contentColor = if (interviewState.isRecordingMic) Color.White else MaterialTheme.colorScheme.onPrimaryContainer
                            ),
                            modifier = Modifier.testTag("mic_dictation_button")
                        ) {
                            Icon(
                                imageVector = if (interviewState.isRecordingMic) Icons.Default.Mic else Icons.Default.MicOff,
                                contentDescription = "Dictate Answer",
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (interviewState.isRecordingMic) "Listening..." else "Voice Dictation")
                        }

                        // Evaluate Button
                        Button(
                            onClick = { viewModel.evaluateInterviewAnswer() },
                            enabled = interviewState.userAnswer.isNotBlank() && !interviewState.isEvaluatingAnswer,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = IndigoHighlight),
                            modifier = Modifier.testTag("evaluate_answer_button")
                        ) {
                            if (interviewState.isEvaluatingAnswer) {
                                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(18.dp))
                            } else {
                                Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Evaluate")
                            }
                        }
                    }
                }
            }
        }

        // Evaluation Results Card
        if (interviewState.lastEvaluationResult != null) {
            val res = interviewState.lastEvaluationResult!!
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("evaluation_result_card"),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = IndigoHighlight)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "AI FEEDBACK REPORT",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                )
                            }

                            // Score Badge
                            Surface(
                                shape = CircleShape,
                                color = if (res.score >= 80) EmeraldAccent.copy(alpha = 0.15f) else IndigoHighlight.copy(alpha = 0.15f),
                                border = androidx.compose.foundation.BorderStroke(
                                    2.dp,
                                    if (res.score >= 80) EmeraldAccent else IndigoHighlight
                                )
                            ) {
                                Text(
                                    text = "${res.score}/100",
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        color = if (res.score >= 80) EmeraldAccent else IndigoHighlight,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                )
                            }
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                        Text(
                            text = "Analysis & Feedback:",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        )
                        Text(
                            text = res.feedback,
                            style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                            modifier = Modifier.padding(top = 4.dp)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = TealSecondary.copy(alpha = 0.1f)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Lightbulb, contentDescription = null, tint = TealSecondary, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "MODEL 95+ SCORE RESPONSE",
                                        style = MaterialTheme.typography.labelSmall.copy(color = TealSecondary, fontWeight = FontWeight.Bold)
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = res.sampleAnswer,
                                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Historic Practice Sessions
        if (interviewRecords.isNotEmpty()) {
            item {
                Text(
                    text = "Recent Practice Session History",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            items(interviewRecords) { rec ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = rec.roleTitle,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, color = TealSecondary)
                            )
                            Text(
                                text = rec.question,
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 1
                            )
                        }
                        Text(
                            text = "${rec.score}/100",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = EmeraldAccent)
                        )
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
