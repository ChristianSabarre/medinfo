package com.example.medinfo.ui.theme

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.medinfo.DrugCard
import com.example.medinfo.R

// Custom colors matching the design
private val MedBlue = Color(0xFF4472C4)
private val MedGreen = Color(0xFF70AD47)
private val LightGray = Color(0xFFF8F9FA)
private val MedGray = Color(0xFF6C757D)
private val WarningOrange = Color(0xFFFF8C00)
private val DangerRed = Color(0xFFDC3545)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DrugSearchScreen( // main screen
    viewModel: DrugSearchViewModel = viewModel()
) {
    val keyboardController = LocalSoftwareKeyboardController.current // to hide keyboard after seaarch

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // Header
// Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(MedBlue)
                .padding(24.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {

                Image(
                    painter = painterResource(id = R.drawable.milogo),
                    contentDescription = "MedInfo Logo",
                    modifier = Modifier.size(200.dp) // adjust as needed
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Medicine Information & Safety Guide",
                    color = Color.White,
                    fontSize = 16.sp
                )
            }
        }


        // Content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // Search
            OutlinedTextField(
                value = viewModel.searchQuery,
                onValueChange = viewModel::updateSearchQuery,
                placeholder = {
                    Text(
                        "Enter medicine name (e.g., Aspirin)",
                        color = MedGray
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp)),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(
                    onSearch = {
                        keyboardController?.hide()
                        viewModel.searchDrugs()
                    }
                ),
                enabled = !viewModel.isLoading,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MedGreen,
                    unfocusedBorderColor = MedGray.copy(alpha = 0.3f)
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Search Button
            Button(
                onClick = {
                    keyboardController?.hide()
                    viewModel.searchDrugs()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                enabled = viewModel.canSearch,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MedGreen,
                    disabledContainerColor = MedGray.copy(alpha = 0.3f)
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                if (viewModel.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                    text = if (viewModel.isLoading) "Searching..." else "Search Medicine",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Error Message
            viewModel.errorMessage?.let { error ->
                ErrorCard(
                    message = error,
                    onDismiss = viewModel::clearError
                )
            }

            // Results Section
            if (viewModel.drugCards.isNotEmpty()) {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(viewModel.drugCards) { drugCard ->
                        MedicalDrugCard(drugCard = drugCard)
                    }
                }
            }
        }
    }
}

@Composable
fun MedicalDrugCard(drugCard: DrugCard) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(
            containerColor = LightGray
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Header with medicine icon and drug name
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.Star, // Better medical icon
                    contentDescription = "Medicine",
                    tint = MedBlue,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = drugCard.basicInfo.brandName.uppercase(),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MedBlue
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Generic name and manufacturer
            Text(
                text = "Generic: ${drugCard.basicInfo.genericName}",
                fontSize = 14.sp,
                color = MedGray
            )
            Text(
                text = "Manufacturer: ${drugCard.basicInfo.manufacturer}",
                fontSize = 14.sp,
                color = MedGray
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Purpose & Usage Section - FIXED TO USE API DATA
            MedicalSection(
                title = "Purpose & Usage",
                icon = Icons.Default.Edit, // More appropriate icon
                iconColor = Color(0xFF8E44AD)
            ) {
                if (drugCard.purposeAndUsage != "Not specified" && drugCard.purposeAndUsage.isNotBlank()) {
                    // Parse and display actual usage data from API
                    val usages = parseUsageText(drugCard.purposeAndUsage)
                    if (usages.isNotEmpty()) {
                        usages.forEach { usage ->
                            BulletPoint(usage)
                        }
                    } else {
                        Text(
                            text = drugCard.purposeAndUsage,
                            fontSize = 14.sp,
                            color = Color.Black
                        )
                    }
                } else {
                    Text(
                        text = "Usage information not available from manufacturer",
                        fontSize = 14.sp,
                        color = MedGray,
                        fontStyle = FontStyle.Italic
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Safety Warnings Section - FIXED TO USE API DATA
            if (drugCard.sideEffectsAndWarnings.isNotEmpty()) {
                MedicalSection(
                    title = "Safety Warnings",
                    icon = Icons.Default.Warning,
                    iconColor = WarningOrange
                ) {
                    // Display actual warnings from API (limit to first 2 to avoid overcrowding)
                    drugCard.sideEffectsAndWarnings.take(2).forEachIndexed { index, warning ->
                        WarningBox(
                            text = warning,
                            backgroundColor = WarningOrange.copy(alpha = 0.1f),
                            borderColor = WarningOrange
                        )
                        if (index < 1 && drugCard.sideEffectsAndWarnings.size > 1) {
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }
                    if (drugCard.sideEffectsAndWarnings.size > 2) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "... and ${drugCard.sideEffectsAndWarnings.size - 2} more warnings. Consult healthcare provider for complete information.",
                            fontSize = 12.sp,
                            color = MedGray,
                            fontStyle = FontStyle.Italic
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }

            // Dosage Information Section - IMPROVED FALLBACK
            MedicalSection(
                title = "Dosage Information",
                icon = Icons.Default.MailOutline, // More appropriate than MailOutline
                iconColor = Color(0xFF17A2B8)
            ) {
                Text(
                    text = if (drugCard.dosageInformation.dosageText != "Not specified" &&
                        drugCard.dosageInformation.dosageText.isNotBlank()) {
                        drugCard.dosageInformation.dosageText
                    } else {
                        "Dosage information not specified. Always consult your healthcare provider or pharmacist for proper dosing instructions."
                    },
                    fontSize = 14.sp,
                    color = Color.Black
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Adverse Reactions Section - ALREADY USES API DATA ✅
            if (drugCard.sideEffectsAndWarnings.isNotEmpty()) {
                MedicalSection(
                    title = "Adverse Reactions",
                    icon = Icons.Default.Warning, // Better than Warning (already used above)
                    iconColor = DangerRed
                ) {
                    drugCard.sideEffectsAndWarnings.take(3).forEach { reaction ->
                        BulletPoint(reaction)
                    }
                    if (drugCard.sideEffectsAndWarnings.size > 3) {
                        Text(
                            text = "... and ${drugCard.sideEffectsAndWarnings.size - 3} more reactions",
                            fontSize = 12.sp,
                            color = MedGray,
                            modifier = Modifier.padding(start = 16.dp, top = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

// Helper function to parse usage text from API
fun parseUsageText(usage: String): List<String> {
    return usage.split(";", "\n", ". ")
        .map { it.trim() }
        .filter { it.isNotBlank() && it.length > 2 }
        .take(4) // Limit to avoid overcrowding
}

@Composable
fun MedicalSection(
    title: String,
    icon: ImageVector,
    iconColor: Color,
    content: @Composable () -> Unit
) {
    Column {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = 8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = iconColor,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = title,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = iconColor
            )
        }
        content()
    }
}

@Composable
fun BulletPoint(text: String) {
    Row(
        modifier = Modifier.padding(start = 8.dp, bottom = 2.dp)
    ) {
        Text(
            text = "•",
            fontSize = 14.sp,
            color = Color.Black,
            modifier = Modifier.padding(end = 6.dp)
        )
        Text(
            text = text,
            fontSize = 14.sp,
            color = Color.Black
        )
    }
}

@Composable
fun WarningBox(
    text: String,
    backgroundColor: Color,
    borderColor: Color
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = backgroundColor,
                shape = RoundedCornerShape(6.dp)
            )
            .padding(12.dp)
    ) {
        Row {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = "Warning",
                tint = borderColor,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = text,
                fontSize = 13.sp,
                color = Color.Black,
                lineHeight = 16.sp
            )
        }
    }
}

@Composable
fun ErrorCard(
    message: String,
    onDismiss: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp),
        colors = CardDefaults.cardColors(
            containerColor = DangerRed.copy(alpha = 0.1f)
        ),
        shape = RoundedCornerShape(8.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = Icons.Default.Warning, // More appropriate for error
                contentDescription = "Error",
                tint = DangerRed,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = message,
                color = DangerRed,
                fontSize = 14.sp,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = onDismiss) {
                Text("Dismiss", color = DangerRed, fontSize = 12.sp)
            }
        }
    }
}