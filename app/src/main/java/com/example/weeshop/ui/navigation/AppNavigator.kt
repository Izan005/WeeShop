package com.example.weeshop.ui.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.weeshop.data.AuthState
import com.example.weeshop.ui.create_account.NewAccountScreen
import com.example.weeshop.ui.family.CreateFamilyScreen
import com.example.weeshop.ui.family.FamilyScreen
import com.example.weeshop.ui.home.HomeScreen
import com.example.weeshop.ui.login.LoginScreen
import com.example.weeshop.ui.products.CreateProductScreen
import com.example.weeshop.ui.products.EditProductScreen
import com.example.weeshop.ui.products.ProductScreen

@Composable
fun AppNavigator(
    navController: NavHostController = rememberNavController(),
    modifier: Modifier = Modifier,
    viewModel: AppNavViewModel = viewModel()
){
    NavHost(
        navController = navController,
        startDestination = if (viewModel.authState == AuthState.Authenticated) HomeScreen.route else LoginScreen.route,
        modifier = modifier
    ) {


        /**
         * Register package
         */
        composable(
            route = LoginScreen.route,
            exitTransition = {
                slideOutHorizontally(
                    targetOffsetX = { -1000 },
                    animationSpec = tween(1000)) + fadeOut(animationSpec = tween(1000))
            },

            popEnterTransition = {
                slideInHorizontally(
                    initialOffsetX = { -1000 },
                    animationSpec = tween(1000)) + fadeIn(animationSpec = tween(1000))
            }) {
            LoginScreen(
                onRegisterClick = { navController.navigate(NewAccountScreen.route) },
                onLoginSuccess = { navController.navigate(HomeScreen.route) },
            )
        }

        composable(
            route = NewAccountScreen.route,
            exitTransition = {
                slideOutHorizontally(
                    targetOffsetX = { -1000 },
                    animationSpec = tween(1000)) + fadeOut(animationSpec = tween(1000))
            },

            popEnterTransition = {
                slideInHorizontally(
                    initialOffsetX = { -1000 },
                    animationSpec = tween(1000)) + fadeIn(animationSpec = tween(1000))
            }
        ) {
            NewAccountScreen(
                onLoginClick = { navController.navigate(LoginScreen.route) },
                onCreateAccountSuccess = { navController.navigate(HomeScreen.route) },
            )
        }


        /**
         * Home screen package (MyLists)
         */
        composable(
            route = HomeScreen.route,
            exitTransition = {
                slideOutHorizontally(
                    targetOffsetX = { -1000 },
                    animationSpec = tween(1000)) + fadeOut(animationSpec = tween(1000))
            },

            popEnterTransition = {
                slideInHorizontally(
                    initialOffsetX = { -1000 },
                    animationSpec = tween(1000)) + fadeIn(animationSpec = tween(1000))
            }
        ) {
            HomeScreen(
                onLogOut = { navController.navigate(LoginScreen.route) }
            )
        }


        /**
         * Family package
         */
        composable(
            route = FamilyScreen.route,
            exitTransition = {
                slideOutHorizontally(
                    targetOffsetX = { -1000 },
                    animationSpec = tween(1000)) + fadeOut(animationSpec = tween(1000))
            },

            popEnterTransition = {
                slideInHorizontally(
                    initialOffsetX = { -1000 },
                    animationSpec = tween(1000)) + fadeIn(animationSpec = tween(1000))
            }
        ) {
            FamilyScreen(
                onCreateFamily = { navController.navigate(CreateFamilyScreen.route) },
                onSelectFamily = { },
            )
        }

        composable(
            route = CreateFamilyScreen.route,
            exitTransition = {
                slideOutHorizontally(
                    targetOffsetX = { -1000 },
                    animationSpec = tween(1000)) + fadeOut(animationSpec = tween(1000))
            },

            popEnterTransition = {
                slideInHorizontally(
                    initialOffsetX = { -1000 },
                    animationSpec = tween(1000)) + fadeIn(animationSpec = tween(1000))
            }
        ) {
            CreateFamilyScreen(
                onNavigateToNaming = { },
                onBackNavigation = { navController.popBackStack() }
            )
        }


        /**
         * Product package (items in DB)
         */
        composable(
            route = ProductScreen.route,
            exitTransition = {
                slideOutHorizontally(
                    targetOffsetX = { -1000 },
                    animationSpec = tween(1000)) + fadeOut(animationSpec = tween(1000))
            },

            popEnterTransition = {
                slideInHorizontally(
                    initialOffsetX = { -1000 },
                    animationSpec = tween(1000)) + fadeIn(animationSpec = tween(1000))
            }
        ) {
            ProductScreen(
                onCreateProduct = { navController.navigate(CreateProductScreen.route) },
                onEditProduct = { id ->
                    navController.navigate("${EditProductScreen.route}/$id")
                }
            )
        }

        composable(
            route = CreateProductScreen.route,
            exitTransition = {
                slideOutHorizontally(
                    targetOffsetX = { -1000 },
                    animationSpec = tween(1000)) + fadeOut(animationSpec = tween(1000))
            },

            popEnterTransition = {
                slideInHorizontally(
                    initialOffsetX = { -1000 },
                    animationSpec = tween(1000)) + fadeIn(animationSpec = tween(1000))
            }
        ) {
            CreateProductScreen(
                onCreateSuccess = { navController.navigate(ProductScreen.route) },
                onBackNavigation = { navController.popBackStack() }
            )
        }

        composable(
            route = EditProductScreen.routeWithArgs,
            arguments = listOf(
                navArgument(EditProductScreen.itemIdArg) {
                    type = NavType.LongType
                }
            )
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getLong(EditProductScreen.itemIdArg) ?: 0L
            EditProductScreen(
                productId = id,
                onEditSuccess = { navController.navigate(ProductScreen.route) },
                onBackNavigation = { navController.popBackStack() }
            )
        }
    }
}