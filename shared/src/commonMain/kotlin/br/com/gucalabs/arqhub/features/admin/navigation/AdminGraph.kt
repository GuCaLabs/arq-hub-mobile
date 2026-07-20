package br.com.gucalabs.arqhub.features.admin.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import androidx.navigation.toRoute
import br.com.gucalabs.arqhub.features.admin.constants.AdminGraph
import br.com.gucalabs.arqhub.features.admin.constants.AdminRoute
import br.com.gucalabs.arqhub.features.admin.constants.UserDetailRoute
import br.com.gucalabs.arqhub.features.admin.constants.UserFormRoute
import br.com.gucalabs.arqhub.features.admin.constants.UserListRoute
import br.com.gucalabs.arqhub.features.admin.presentation.screen.AdminScreen
import br.com.gucalabs.arqhub.features.admin.subfeatures.users.presentation.screen.UserDetailScreen
import br.com.gucalabs.arqhub.features.admin.subfeatures.users.presentation.screen.UserFormScreen
import br.com.gucalabs.arqhub.features.admin.subfeatures.users.presentation.screen.UserListScreen

fun NavGraphBuilder.adminGraph(navController: NavController) {
    navigation<AdminGraph>(startDestination = AdminRoute) {
        composable<AdminRoute> {
            AdminScreen(
                onBack = { navController.popBackStack() },
                onNavigateToUsers = { navController.navigate(UserListRoute) },
                onNavigateToAddUser = { navController.navigate(UserFormRoute) }
            )
        }

        composable<UserListRoute> {
            UserListScreen(
                onBack = { navController.popBackStack() },
                onNavigateToAddUser = { navController.navigate(UserFormRoute) },
                onNavigateToUserDetail = { userId ->
                    navController.navigate(UserDetailRoute(userId))
                }
            )
        }

        composable<UserDetailRoute> { backStackEntry ->
            val route = backStackEntry.toRoute<UserDetailRoute>()
            UserDetailScreen(
                userId = route.userId,
                onBack = { navController.popBackStack() }
            )
        }

        composable<UserFormRoute> {
            UserFormScreen(
                onBack = { navController.popBackStack() }
            )
        }
    }
}
