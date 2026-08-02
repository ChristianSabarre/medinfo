package com.example.medinfo.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.medinfo.R
import com.example.medinfo.domain.model.DrugError

/**
 * Maps a repository error onto user-facing copy.
 *
 * Keeping this in the UI layer means the strings stay in `strings.xml` and can be localised;
 * the old code built English sentences inside the ViewModel by matching on exception text.
 */
@Composable
fun DrugError.asMessage(): String = when (this) {
    DrugError.Network -> stringResource(R.string.error_network)
    DrugError.NotFound -> stringResource(R.string.error_not_found)
    DrugError.RateLimited -> stringResource(R.string.error_rate_limited)
    is DrugError.Server -> stringResource(R.string.error_server, code)
    is DrugError.Unexpected -> if (cause != null) {
        stringResource(R.string.error_unexpected, cause)
    } else {
        stringResource(R.string.error_unexpected_generic)
    }
}
