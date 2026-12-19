package com.example.mobile_apps_s00273433.ui.theme.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.mobile_apps_s00273433.ui.theme.camera.CameraScreen
import com.example.mobile_apps_s00273433.ui.theme.detail.ProjectDetailScreen
import com.example.mobile_apps_s00273433.ui.theme.edit.ProjectEditScreen
import com.example.mobile_apps_s00273433.ui.theme.list.ProjectListScreen
import com.example.mobile_apps_s00273433.ui.theme.tools.ToolsScreen

@Composable
fun AppNavHost(navController: NavHostController = rememberNavController()) {
    val idArgument = listOf(navArgument(ARG_PROJECT_ID) { type =
        NavType.LongType })
    NavHost(navController = navController, startDestination = Routes.LIST) {
        composable(Routes.LIST) {
            ProjectListScreen(
                onAddProject = { navController.navigate(Routes.edit()) },
                onOpenProject = { id ->
                    navController.navigate(Routes.detail(id)) },
            )
        }
        composable(
            Routes.EDIT,
            arguments = listOf(navArgument(ARG_PROJECT_ID) { type =
                NavType.LongType; defaultValue = NO_ID }),
        ) {
            ProjectEditScreen(
                onCancel = { navController.popBackStack() },
                onSaved = { id, wasNew ->
                    if (wasNew) {
                        navController.navigate(Routes.detail(id)) {
                            popUpTo(Routes.LIST) }
                    } else {
                        navController.popBackStack()
                    }
                },
            )
        }
        composable(Routes.DETAIL, arguments = idArgument) {
            ProjectDetailScreen(
                onBack = { navController.popBackStack() },
                onEdit = { id -> navController.navigate(Routes.edit(id)) },
                onOpenTools = { id ->
                    navController.navigate(Routes.tools(id)) },
                onTakePhoto = { id ->
                    navController.navigate(Routes.camera(id)) },
                onDeleted = { navController.popBackStack() },
            )
        }
        composable(Routes.TOOLS, arguments = idArgument) {
            ToolsScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.CAMERA, arguments = idArgument) {
            CameraScreen(onDone = { navController.popBackStack() })
        }
    }
}
