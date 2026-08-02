package com.example.medinfo.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.example.medinfo.domain.model.DrugCard
import com.example.medinfo.domain.repository.DrugRepository
import com.example.medinfo.ui.navigation.MedInfoDestinations
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class DrugDetailViewModel @Inject constructor(
    repository: DrugRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val drugId: String =
        checkNotNull(savedStateHandle[MedInfoDestinations.DRUG_ID_ARG]) {
            "${MedInfoDestinations.DRUG_ID_ARG} is a required navigation argument"
        }

    private val _uiState = MutableStateFlow(
        DrugDetailUiState(
            drug = repository.cachedDrug(drugId),
            disclaimer = repository.lastDisclaimer(),
        )
    )
    val uiState: StateFlow<DrugDetailUiState> = _uiState.asStateFlow()
}

data class DrugDetailUiState(
    val drug: DrugCard?,
    val disclaimer: String?,
)
