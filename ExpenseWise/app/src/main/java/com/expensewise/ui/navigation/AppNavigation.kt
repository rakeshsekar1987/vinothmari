package com.expensewise.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.expensewise.ui.screens.budget.BudgetScreen
import com.expensewise.ui.screens.categories.CategoriesScreen
import com.expensewise.ui.screens.dashboard.DashboardScreen
import com.expensewise.ui.screens.importdata.ImportScreen
import com.expensewise.ui.screens.insights.InsightsScreen
import com.expensewise.ui.screens.settings.SettingsScreen
import com.expensewise.ui.screens.transactions.AddTransactionScreen
import com.expensewise.ui.screens.transactions.TransactionListScreen

sealed class Screen(
    val route: String,
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    object Dashboard : Screen(
        route = "dashboard",
        title = "Home",
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home
    )
    
    object Transactions : Screen(
        route = "transactions",
        title = "Transactions",
        selectedIcon = Icons.Filled.Receipt,
        unselectedIcon = Icons.Outlined.Receipt
    )
    
    object AddTransaction : Screen(
        route = "add_transaction?transactionId={transactionId}",
        title = "Add",
        selectedIcon = Icons.Filled.AddCircle,
        unselectedIcon = Icons.Outlined.AddCircle
    ) {
        fun createRoute(transactionId: Long? = null) =
            if (transactionId != null) "add_transaction?transactionId=$transactionId"
            else "add_transaction"
    }
    
    object Insights : Screen(
        route = "insights",
        title = "Insights",
        selectedIcon = Icons.Filled.Analytics,
        unselectedIcon = Icons.Outlined.Analytics
    )
    
    object Budget : Screen(
        route = "budget",
        title = "Budget",
        selectedIcon = Icons.Filled.AccountBalanceWallet,
        unselectedIcon = Icons.Outlined.AccountBalanceWallet
    )
    
    object Categories : Screen(
        route = "categories",
        title = "Categories",
        selectedIcon = Icons.Filled.Category,
        unselectedIcon = Icons.Outlined.Category
    )
    
    object Import : Screen(
        route = "import",
        title = "Import",
        selectedIcon = Icons.Filled.CloudDownload,
        unselectedIcon = Icons.Outlined.CloudDownload
    )
    
    object Settings : Screen(
        route = "settings",
        title = "Settings",
        selectedIcon = Icons.Filled.Settings,
        unselectedIcon = Icons.Outlined.Settings
    )
}

val bottomNavItems = listOf(
    Screen.Dashboard,
    Screen.Transactions,
    Screen.AddTransaction,
    Screen.Insights,
    Screen.Settings
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseWiseNavHost(
    navController: NavHostController = rememberNavController()
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    
    val showBottomBar = currentDestination?.route in bottomNavItems.map { it.route.split("?")[0] }
    
    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    bottomNavItems.forEach { screen ->
                        val selected = currentDestination?.hierarchy?.any { 
                            it.route?.split("?")?.firstOrNull() == screen.route.split("?").firstOrNull()
                        } == true
                        
                        NavigationBarItem(
                            icon = {
                                Icon(
                                    imageVector = if (selected) screen.selectedIcon else screen.unselectedIcon,
                                    contentDescription = screen.title
                                )
                            },
                            label = { Text(screen.title) },
                            selected = selected,
                            onClick = {
                                if (screen == Screen.AddTransaction) {
                                    navController.navigate(Screen.AddTransaction.createRoute())
                                } else {
                                    navController.navigate(screen.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Dashboard.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Dashboard.route) {
                DashboardScreen(
                    onNavigateToTransactions = { navController.navigate(Screen.Transactions.route) },
                    onNavigateToAddTransaction = { navController.navigate(Screen.AddTransaction.createRoute()) },
                    onNavigateToInsights = { navController.navigate(Screen.Insights.route) },
                    onNavigateToImport = { navController.navigate(Screen.Import.route) }
                )
            }
            
            composable(Screen.Transactions.route) {
                TransactionListScreen(
                    onNavigateToAddTransaction = { navController.navigate(Screen.AddTransaction.createRoute()) },
                    onNavigateToEditTransaction = { transactionId ->
                        navController.navigate(Screen.AddTransaction.createRoute(transactionId))
                    }
                )
            }
            
            composable(
                route = Screen.AddTransaction.route,
                arguments = listOf(
                    navArgument("transactionId") {
                        type = NavType.LongType
                        defaultValue = -1L
                    }
                )
            ) { backStackEntry ->
                val transactionId = backStackEntry.arguments?.getLong("transactionId") ?: -1L
                AddTransactionScreen(
                    transactionId = if (transactionId > 0) transactionId else null,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            
            composable(Screen.Insights.route) {
                InsightsScreen(
                    onNavigateToCategory = { categoryId ->
                        // Navigate to category detail or filtered transactions
                    }
                )
            }
            
            composable(Screen.Budget.route) {
                BudgetScreen()
            }
            
            composable(Screen.Categories.route) {
                CategoriesScreen()
            }
            
            composable(Screen.Import.route) {
                ImportScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            
            composable(Screen.Settings.route) {
                SettingsScreen(
                    onNavigateToCategories = { navController.navigate(Screen.Categories.route) },
                    onNavigateToBudget = { navController.navigate(Screen.Budget.route) },
                    onNavigateToImport = { navController.navigate(Screen.Import.route) }
                )
            }
        }
    }
}
