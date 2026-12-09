package com.example.ternakku.uicontroller

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ternakku.repositori.AplikasiTernakKU
import com.example.ternakku.uicontroller.route.DestinasiDetail
import com.example.ternakku.uicontroller.route.DestinasiEdit
import com.example.ternakku.uicontroller.route.DestinasiEntry
import com.example.ternakku.uicontroller.route.DestinasiHome
import com.example.ternakku.uicontroller.route.DestinasiLogin
import com.example.ternakku.uicontroller.route.DestinasiRegister
import com.example.ternakku.view.DetailHewanScreen
import com.example.ternakku.view.EditHewanScreen
import com.example.ternakku.view.EntryHewanScreen
import com.example.ternakku.view.HomeScreen
import com.example.ternakku.view.LoginScreen
import com.example.ternakku.view.RegisterScreen

@Composable
fun TernakApp(
    navController: NavHostController = rememberNavController(),
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val startDestination = remember {
        val aplikasi = context.applicationContext as AplikasiTernakKU
        if (aplikasi.container.repositoryTernak.isSudahLogin()) {
            DestinasiHome.route
        } else {
            DestinasiLogin.route
        }
    }

    HostNavigasi(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    )
}

@Composable
fun HostNavigasi(
    navController: NavHostController,
    startDestination: String,
    modifier: Modifier = Modifier
) {
    val navigasiKeLoginBersih: () -> Unit = {
        navController.navigate(DestinasiLogin.route) {
            popUpTo(navController.graph.id) { inclusive = true }
            launchSingleTop = true
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(DestinasiLogin.route) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(DestinasiHome.route) {
                        popUpTo(DestinasiLogin.route) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onNavigateToRegister = {
                    navController.navigate(DestinasiRegister.route)
                }
            )
        }

        composable(DestinasiRegister.route) {
            RegisterScreen(
                onRegisterSuccess = {
                    navController.popBackStack()
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(DestinasiHome.route) {
            HomeScreen(
                navigateToItemEntry = {
                    navController.navigate(DestinasiEntry.route)
                },
                navigateToItemDetail = { idHewan ->
                    navController.navigate("${DestinasiDetail.route}/$idHewan")
                },
                onLogoutSuccess = navigasiKeLoginBersih
            )
        }

        composable(DestinasiEntry.route) {
            EntryHewanScreen(
                navigateBack = {
                    navController.popBackStack()
                },
                onSessionExpired = navigasiKeLoginBersih
            )
        }

        composable(
            route = DestinasiDetail.routeWithArgs,
            arguments = listOf(
                navArgument(DestinasiDetail.itemIdArg) {
                    type = NavType.IntType
                }
            )
        ) {
            DetailHewanScreen(
                navigateToEditItem = { idHewan ->
                    navController.navigate("${DestinasiEdit.route}/$idHewan")
                },
                navigateBack = {
                    navController.popBackStack()
                },
                onSessionExpired = navigasiKeLoginBersih
            )
        }

        composable(
            route = DestinasiEdit.routeWithArgs,
            arguments = listOf(
                navArgument(DestinasiEdit.itemIdArg) {
                    type = NavType.IntType
                }
            )
        ) {
            EditHewanScreen(
                navigateBack = {
                    navController.popBackStack()
                },
                onNavigateUp = {
                    navController.navigateUp()
                },
                onSessionExpired = navigasiKeLoginBersih
            )
        }
    }
}