package com.bancodemo.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.bancodemo.app.AppContainer
import com.bancodemo.app.ui.home.HomeScreen
import com.bancodemo.app.ui.home.HomeSection
import com.bancodemo.app.ui.home.HomeSectionScreen
import com.bancodemo.app.ui.home.HomeSectionViewModel
import com.bancodemo.app.ui.home.HomeViewModel
import com.bancodemo.app.ui.login.LoginScreen
import com.bancodemo.app.ui.login.LoginViewModel
import com.bancodemo.app.ui.movements.MovementDetailScreen
import com.bancodemo.app.ui.movements.MovementDetailViewModel
import com.bancodemo.app.ui.movements.MovementsScreenHost
import com.bancodemo.app.ui.movements.MovementsViewModel
import com.bancodemo.app.ui.transfers.CreateTransferScreenHost
import com.bancodemo.app.ui.transfers.CreateTransferViewModel
import com.bancodemo.app.ui.transfers.ScheduledTransfersScreenHost
import com.bancodemo.app.ui.transfers.ScheduledTransfersViewModel
import com.bancodemo.app.ui.transfers.TransferDetailScreenHost
import com.bancodemo.app.ui.transfers.TransferDetailViewModel
import kotlinx.serialization.Serializable

@Serializable
data object LoginRoute

@Serializable
data object HomeRoute

@Serializable
data class HomeSectionRoute(val section: String)

@Serializable
data object MovementsRoute

@Serializable
data class MovementDetailRoute(val movementId: String)

@Serializable
data object ScheduledTransfersRoute

@Serializable
data class ScheduledTransferDetailRoute(val transferId: String)

@Serializable
data object CreateScheduledTransferRoute

// Resultados que las pantallas de detalle/creación dejan a la lista (entrada anterior de la pila).
private const val KEY_TRANSFERS_REFRESH = "transfers_refresh"
private const val KEY_TRANSFERS_MESSAGE = "transfers_message"

@Composable
fun BancoDemoApp(container: AppContainer) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = LoginRoute) {
        composable<LoginRoute> {
            val viewModel: LoginViewModel = viewModel(factory = LoginViewModel.factory(container.sessionRepository))
            LoginScreen(
                viewModel = viewModel,
                onLoggedIn = {
                    navController.navigate(HomeRoute) {
                        popUpTo(LoginRoute) { inclusive = true }
                    }
                },
            )
        }
        composable<HomeRoute> {
            val viewModel: HomeViewModel = viewModel(factory = HomeViewModel.factory(container.homeRepository))
            HomeScreen(
                viewModel = viewModel,
                onOpenMovements = { navController.navigate(MovementsRoute) },
                onOpenTransfers = { navController.navigate(ScheduledTransfersRoute) },
                onOpenSection = { section -> navController.navigate(HomeSectionRoute(section.name)) },
            )
        }
        composable<HomeSectionRoute> { entry ->
            val section = HomeSection.valueOf(entry.toRoute<HomeSectionRoute>().section)
            val viewModel: HomeSectionViewModel = viewModel(
                factory = HomeSectionViewModel.factory(section, container.homeRepository),
            )
            HomeSectionScreen(section = section, viewModel = viewModel, onBack = { navController.popBackStack() })
        }
        composable<MovementsRoute> {
            val viewModel: MovementsViewModel =
                viewModel(factory = MovementsViewModel.factory(container.movementsRepository))
            MovementsScreenHost(
                viewModel = viewModel,
                onOpenDetail = { id -> navController.navigate(MovementDetailRoute(id)) },
                onBack = { navController.popBackStack() },
            )
        }
        composable<MovementDetailRoute> { entry ->
            val route: MovementDetailRoute = entry.toRoute()
            val viewModel: MovementDetailViewModel = viewModel(
                factory = MovementDetailViewModel.factory(route.movementId, container.movementsRepository),
            )
            MovementDetailScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
        }
        composable<ScheduledTransfersRoute> { entry ->
            val viewModel: ScheduledTransfersViewModel =
                viewModel(factory = ScheduledTransfersViewModel.factory(container.scheduledTransfersRepository))
            val handle = entry.savedStateHandle
            val refreshNeeded by handle.getStateFlow(KEY_TRANSFERS_REFRESH, false).collectAsStateWithLifecycle()
            val message by handle.getStateFlow<String?>(KEY_TRANSFERS_MESSAGE, null).collectAsStateWithLifecycle()

            LaunchedEffect(refreshNeeded) {
                if (refreshNeeded) {
                    viewModel.refresh()
                    handle[KEY_TRANSFERS_REFRESH] = false
                }
            }
            ScheduledTransfersScreenHost(
                viewModel = viewModel,
                message = message,
                onMessageShown = { handle[KEY_TRANSFERS_MESSAGE] = null },
                onOpenDetail = { id -> navController.navigate(ScheduledTransferDetailRoute(id)) },
                onCreate = { navController.navigate(CreateScheduledTransferRoute) },
                onBack = { navController.popBackStack() },
            )
        }
        composable<ScheduledTransferDetailRoute> { entry ->
            val route: ScheduledTransferDetailRoute = entry.toRoute()
            val viewModel: TransferDetailViewModel = viewModel(
                factory = TransferDetailViewModel.factory(route.transferId, container.scheduledTransfersRepository),
            )
            TransferDetailScreenHost(
                viewModel = viewModel,
                onChanged = {
                    navController.previousBackStackEntry?.savedStateHandle?.apply {
                        set(KEY_TRANSFERS_REFRESH, true)
                        set(KEY_TRANSFERS_MESSAGE, "Transferencia cancelada.")
                    }
                },
                onBack = { navController.popBackStack() },
            )
        }
        composable<CreateScheduledTransferRoute> {
            val viewModel: CreateTransferViewModel =
                viewModel(factory = CreateTransferViewModel.factory(container.scheduledTransfersRepository))
            CreateTransferScreenHost(
                viewModel = viewModel,
                onCreated = {
                    navController.previousBackStackEntry?.savedStateHandle?.apply {
                        set(KEY_TRANSFERS_REFRESH, true)
                        set(KEY_TRANSFERS_MESSAGE, "Transferencia programada creada.")
                    }
                    navController.popBackStack()
                },
                onBack = { navController.popBackStack() },
            )
        }
    }
}
