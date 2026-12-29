package com.example.weeshop.ui.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.weeshop.data.AuthState
import com.example.weeshop.ui.components.alerts.toast.LocalToastManager
import com.example.weeshop.ui.create_account.NewAccountScreen
import com.example.weeshop.ui.family.CreateFamilyScreen
import com.example.weeshop.ui.family.EditFamilyMembersScreen
import com.example.weeshop.ui.family.EditFamilyScreen
import com.example.weeshop.ui.family.EditFamilyViewModel
import com.example.weeshop.ui.family.FamilyScreen
import com.example.weeshop.ui.family.FamilyViewModel
import com.example.weeshop.ui.family.NamingFamilyScreen
import com.example.weeshop.ui.home.CreateShoppingListScreen
import com.example.weeshop.ui.home.EditShoppingListScreen
import com.example.weeshop.ui.home.HomeScreen
import com.example.weeshop.ui.login.LoginScreen
import com.example.weeshop.ui.products.CreateProductScreen
import com.example.weeshop.ui.products.EditProductScreen
import com.example.weeshop.ui.products.ProductScreen
import com.example.weeshop.ui.user.UserScreen

@Composable
fun AppNavigator(
    navController: NavHostController = rememberNavController(),
    modifier: Modifier = Modifier,
    viewModel: AppNavViewModel = viewModel()
){
    val scope = rememberCoroutineScope()
    val toast = LocalToastManager.current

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
                scope = scope,
                toast = toast,
            )
        }

        /**
         * User package
         */
        composable(
            route = UserScreen.route,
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
            UserScreen(
                onLogOut = { navController.navigate(LoginScreen.route) },
                toast = toast,
                scope = scope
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
                onCreateShoppingList = { navController.navigate(CreateShoppingListScreen.route) },
                onLogOut = { navController.navigate(LoginScreen.route) },
                onEditShoppingList = { navController.navigate("${EditShoppingListScreen.route}/$it") },
                onNavigateToFamily = { navController.navigate(FamilyScreen.route) },
                onNavigateToProducts = { navController.navigate(ProductScreen.route) }
            )
        }

        composable(
            route = CreateShoppingListScreen.route,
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
            CreateShoppingListScreen(
                onCreateList = { navController.navigate(HomeScreen.route) },
                onBackNavigation = { navController.popBackStack() }
            )
        }

        composable(
            route = EditShoppingListScreen.routeWithArgs,
            arguments = listOf(
                navArgument(EditShoppingListScreen.shoppingListIdArg) {
                        type = NavType.LongType
                    }
            )
        ) { backStackEntry ->

            val id = backStackEntry.arguments?.getLong(EditShoppingListScreen.shoppingListIdArg) ?: 0L

            EditShoppingListScreen(
                shoppingListId = id,
                toast = toast,
                scope = scope,
                onBackNavigation = { navController.popBackStack() },
                onEditShoppingList = { navController.popBackStack() },
                onDeleteShoppingList = { navController.navigate(HomeScreen.route) }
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
                onSelectFamily = { id -> navController.navigate("edit_family_graph/$id") },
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
        ) { backStackEntry ->

            // Guardamos estado del ViewModel para usarlo en NamingFamilyScreen
            val viewModel: FamilyViewModel = viewModel(backStackEntry)
            CreateFamilyScreen(
                viewModel = viewModel,
                onNavigateToNaming = { navController.navigate(NamingFamilyScreen.route) },
                onBackNavigation = { navController.popBackStack() }
            )
        }

        composable(
            route = NamingFamilyScreen.route,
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
        ) { backStackEntry ->

            // Recibimos el estado del ViewModel desde CreateFamilyScreen para conservar los valores de
            // sus variables sin resetearlo
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(CreateFamilyScreen.route)
            }

            val viewModel: FamilyViewModel = viewModel(parentEntry)

            NamingFamilyScreen(
                viewModel = viewModel,
                onCreateFamily = { navController.navigate(FamilyScreen.route) },
                onBackNavigation = { navController.popBackStack() }
            )
        }

        /**
         * Nav graph to share a viewModel between 2 screens bidirectionally
         */
        navigation(
            route = "edit_family_graph/{${EditFamilyScreen.familyIdArg}}",
            startDestination = EditFamilyScreen.routeWithArgs,
            arguments = listOf(
                navArgument(EditFamilyScreen.familyIdArg) {
                    type = NavType.LongType
                }
            )
        ) {
            composable(
                route = EditFamilyScreen.routeWithArgs,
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
            ) { backStackEntry ->
                val id = backStackEntry.arguments?.getLong(EditFamilyScreen.familyIdArg) ?: 0L

                val parentEntry = remember(backStackEntry) {
                    navController.getBackStackEntry("edit_family_graph/{${EditFamilyScreen.familyIdArg}}")
                }

                val viewModel: EditFamilyViewModel = viewModel(parentEntry)

                EditFamilyScreen(
                    familyId = id,
                    viewModel = viewModel,
                    onBackNavigation = { navController.popBackStack() },
                    onEditFamily = { navController.navigate(FamilyScreen.route) },
                    onLeaveFamily = { navController.navigate(FamilyScreen.route) },
                    onEditMembers = { navController.navigate(EditFamilyMembersScreen.route) },
                )
            }

            composable(
                route = EditFamilyMembersScreen.route,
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
            ) { backStackEntry ->
                val parentEntry = remember(backStackEntry) {
                    navController.getBackStackEntry("edit_family_graph/{${EditFamilyScreen.familyIdArg}}")
                }

                val viewModel: EditFamilyViewModel = viewModel(parentEntry)

                EditFamilyMembersScreen(
                    viewModel = viewModel,
                    onBackNavigation = { navController.popBackStack() }
                )
            }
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
                onEditProduct = {
                    navController.navigate("${EditProductScreen.route}/$it")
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
                scope = scope,
                toast = toast,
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
                scope = scope,
                toast = toast,
                onEditSuccess = { navController.navigate(ProductScreen.route) },
                onBackNavigation = { navController.popBackStack() }
            )
        }
    }
}