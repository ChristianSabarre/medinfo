package com.example.medinfo.ui.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.LocalPharmacy
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.medinfo.R
import com.example.medinfo.domain.model.DrugCard
import com.example.medinfo.ui.components.BulletPoint
import com.example.medinfo.ui.components.DisclaimerCard
import com.example.medinfo.ui.components.MedicalSection
import com.example.medinfo.ui.components.ReactionRow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DrugDetailScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DrugDetailViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = uiState.drug?.displayName.orEmpty(),
                        style = MaterialTheme.typography.titleLarge,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.detail_back),
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
                ),
            )
        },
    ) { innerPadding ->
        val drug = uiState.drug

        if (drug == null) {
            // The cache only holds the last search, so a process death mid-detail lands here.
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(32.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(R.string.detail_not_found),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        } else {
            DrugDetailContent(
                drug = drug,
                disclaimer = uiState.disclaimer,
                contentPadding = innerPadding,
            )
        }
    }
}

@Composable
private fun DrugDetailContent(
    drug: DrugCard,
    disclaimer: String?,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            top = contentPadding.calculateTopPadding() + 16.dp,
            bottom = contentPadding.calculateBottomPadding() + 24.dp,
            start = 16.dp,
            end = 16.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                ),
                shape = RoundedCornerShape(12.dp),
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(
                        text = stringResource(R.string.label_generic, drug.basicInfo.genericName),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                    Text(
                        text = stringResource(
                            R.string.label_manufacturer,
                            drug.basicInfo.manufacturer,
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = pluralStringResource(
                            R.plurals.report_count,
                            drug.reportCount,
                            drug.reportCount,
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                }
            }
        }

        item {
            MedicalSection(
                title = stringResource(R.string.section_purpose),
                icon = Icons.Default.Description,
                accent = MaterialTheme.colorScheme.primary,
            ) {
                val indications = drug.purposeAndUsage?.splitIntoIndications().orEmpty()
                when {
                    indications.isNotEmpty() -> indications.forEach { BulletPoint(it) }
                    else -> Text(
                        text = stringResource(R.string.purpose_unavailable),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        item {
            MedicalSection(
                title = stringResource(R.string.section_dosage),
                icon = Icons.Default.LocalPharmacy,
                accent = MaterialTheme.colorScheme.secondary,
            ) {
                Text(
                    text = drug.dosageInformation.dosageText
                        ?: stringResource(R.string.dosage_unavailable),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                drug.dosageInformation.route?.let { route ->
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.route_label, route),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        val serious = drug.seriousReactions
        if (serious.isNotEmpty()) {
            item {
                MedicalSection(
                    title = stringResource(R.string.section_warnings),
                    icon = Icons.Default.WarningAmber,
                    accent = MaterialTheme.colorScheme.error,
                ) {}
            }
            items(serious, key = { "serious-${it.term}" }) { reaction ->
                ReactionRow(reaction)
            }
        }

        item {
            MedicalSection(
                title = stringResource(R.string.section_reactions),
                icon = Icons.Default.MonitorHeart,
                accent = MaterialTheme.colorScheme.tertiary,
            ) {
                if (drug.reportedReactions.isEmpty()) {
                    Text(
                        text = stringResource(R.string.no_reactions),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
        items(drug.reportedReactions, key = { "all-${it.term}" }) { reaction ->
            ReactionRow(reaction)
        }

        item {
            DisclaimerCard(
                text = disclaimer ?: stringResource(R.string.disclaimer_fallback),
            )
        }
    }
}

/**
 * FAERS indication text is free-form and often crams several indications into one string.
 * Split on separators the reports actually use, and drop fragments too short to be meaningful.
 */
private fun String.splitIntoIndications(): List<String> =
    split(";", "\n", "|")
        .map { it.trim() }
        .filter { it.length > 2 }
