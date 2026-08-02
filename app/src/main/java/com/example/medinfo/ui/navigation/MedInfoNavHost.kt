package com.example.medinfo.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.medinfo.ui.detail.DrugDetailScreen
import com.example.medinfo.ui.search.DrugSearchScreen

object MedInfoDestinations {
    const val SEARCH_ROUTE = "search"

    const val DRUG_ID_ARG = "drugId"
    const val DETAIL_ROUTE = "drug/{$DRUG_ID_ARG}"

    /**
     * Ids are slugs produced by `DrugCardMapper`, so they are already route-safe and need no
     * URL encoding here.
     */
    fun detailRoute(drugId: String) = "drug/$drugId"
}

@Composable
fun MedInfoNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
) {
    NavHost(
        navController = navController,
        startDestination = MedInfoDestinations.SEARCH_ROUTE,
        modifier = modifier,
    ) {
        composable(MedInfoDestinations.SEARCH_ROUTE) {
            DrugSearchScreen(
                onDrugClick = { drugId ->
                    navController.navigate(MedInfoDestinations.detailRoute(drugId))
                }
            )
        }

        composable(
            route = MedInfoDestinations.DETAIL_ROUTE,
            arguments = listOf(navArgument(MedInfoDestinations.DRUG_ID_ARG) { type = NavType.StringType }),
        ) {
            DrugDetailScreen(onBack = navController::popBackStack)
        }
    }
}
