package com.veritasbio.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.NavType
import com.veritasbio.app.ui.screens.*
import com.veritasbio.app.viewmodel.MediBotViewModel
import com.veritasbio.app.viewmodel.MediScanViewModel

object Routes {
    const val HOME = "home"
    const val SCAN = "scan"
    const val MEDICINE_DETAIL = "medicine_detail/{medicineId}"
    const val ADD_REMINDER = "add_reminder/{medicineId}"
    const val REMINDERS = "reminders"
    const val CHAT = "chat"

    fun medicineDetail(id: Long) = "medicine_detail/$id"
    fun addReminder(id: Long) = "add_reminder/$id"
}

@Composable
fun VeritasBioNavGraph(navController: NavHostController = rememberNavController()) {
    val viewModel: MediScanViewModel = viewModel()
    val mediBotViewModel: MediBotViewModel = viewModel()

    NavHost(navController = navController, startDestination = Routes.HOME) {

        composable(Routes.HOME) {
            HomeScreen(
                viewModel = viewModel,
                onScanClick = { navController.navigate(Routes.SCAN) },
                onRemindersClick = { navController.navigate(Routes.REMINDERS) },
                onMedicineClick = { id -> navController.navigate(Routes.medicineDetail(id)) },
                onChatClick = { navController.navigate(Routes.CHAT) }
            )
        }

        composable(Routes.SCAN) {
            ScanScreen(
                viewModel = viewModel,
                onMatched = { medicineId ->
                    navController.navigate(Routes.medicineDetail(medicineId)) {
                        popUpTo(Routes.HOME)
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.MEDICINE_DETAIL,
            arguments = listOf(navArgument("medicineId") { type = NavType.LongType })
        ) { backStackEntry ->
            val medicineId = backStackEntry.arguments?.getLong("medicineId") ?: -1L
            MedicineDetailScreen(
                medicineId = medicineId,
                viewModel = viewModel,
                onAddReminder = { navController.navigate(Routes.addReminder(medicineId)) },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.ADD_REMINDER,
            arguments = listOf(navArgument("medicineId") { type = NavType.LongType })
        ) { backStackEntry ->
            val medicineId = backStackEntry.arguments?.getLong("medicineId") ?: -1L
            AddReminderScreen(
                medicineId = medicineId,
                viewModel = viewModel,
                onDone = { navController.popBackStack() }
            )
        }

        composable(Routes.REMINDERS) {
            RemindersScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.CHAT) {
            ChatScreen(
                viewModel = mediBotViewModel,
                onBack = { navController.popBackStack() }
            )
        }
    }
}