package io.github.peredaniel.mathexpression.sample

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import io.github.peredaniel.mathexpression.sample.calculator.CalculatorScreen
import io.github.peredaniel.mathexpression.sample.evaluator.EvaluatorScreen
import io.github.peredaniel.mathexpression.sample.menu.MenuScreen
import kotlinx.serialization.Serializable

/** The screens of the app, as type-safe navigation destinations. */
sealed interface Destination {
    @Serializable
    data object Menu : Destination

    @Serializable
    data object Calculator : Destination

    @Serializable
    data object Evaluator : Destination
}

@Composable
fun SampleApp() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = Destination.Menu) {
        composable<Destination.Menu> {
            MenuScreen(onOpen = { navController.navigate(it) })
        }
        composable<Destination.Calculator> {
            CalculatorScreen(onBack = { navController.popBackStack() })
        }
        composable<Destination.Evaluator> {
            EvaluatorScreen(onBack = { navController.popBackStack() })
        }
    }
}
