package com.rupibook.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.rupibook.app.RupiBookApplication
import com.rupibook.app.ui.screens.accounts.AccountListItem
import com.rupibook.app.ui.screens.accounts.AccountsScreen
import com.rupibook.app.ui.screens.auth.AuthScreen
import com.rupibook.app.ui.screens.budget.BudgetScreen
import com.rupibook.app.ui.screens.capturereview.CaptureReviewScreen
import com.rupibook.app.ui.screens.categories.CategoriesScreen
import com.rupibook.app.ui.screens.dashboard.DashboardScreen
import com.rupibook.app.ui.screens.expense.ExpenseEditScreen
import com.rupibook.app.ui.screens.expense.ExpenseLogScreen
import com.rupibook.app.ui.screens.income.IncomeScreen
import com.rupibook.app.domain.model.SyncStatus
import com.rupibook.app.ui.screens.paymentmodes.PaymentModesScreen
import com.rupibook.app.ui.screens.settings.SettingsScreen
import com.rupibook.app.ui.screens.sources.SourcesScreen
import com.rupibook.app.ui.components.BudgetListItem
import com.rupibook.app.ui.components.CategoryListItem
import kotlinx.coroutines.launch
import java.util.UUID

sealed class Screen(val route: String) {
  object Auth : Screen("auth")
  object Dashboard : Screen("dashboard")
  object ExpenseLog : Screen("expense_log")
  object ExpenseEdit : Screen("expense_edit")
  object IncomeLog : Screen("income_log")
  object Accounts : Screen("accounts")
  object Categories : Screen("categories")
  object Sources : Screen("sources")
  object PaymentModes : Screen("payment_modes")
  object Settings : Screen("settings")
  object CaptureReview : Screen("capture_review")
  object Budget : Screen("budget")
}

@Composable
fun AppNavHost(navController: NavHostController, startRoute: String = Screen.Auth.route) {
  val container = RupiBookApplication.instance.container
  val scope = remember { container.scope }

  NavHost(navController, startDestination = startRoute) {
    composable(Screen.Auth.route) {
      AuthScreen(
        onLogin = { _, _ -> navController.navigate(Screen.Dashboard.route) { popUpTo(Screen.Auth.route) { inclusive = true } } },
        onGoogleLogin = { navController.navigate(Screen.Dashboard.route) { popUpTo(Screen.Auth.route) { inclusive = true } } },
        onSkip = { navController.navigate(Screen.Dashboard.route) { popUpTo(Screen.Auth.route) { inclusive = true } } },
        onForgotPassword = { /* TODO: Navigate to forgot password */ },
        onSignUp = { /* TODO: Navigate to sign up */ }
      )
    }
    composable(Screen.Dashboard.route) {
      DashboardScreen(
        balance = 0L,
        onExpenseClick = { navController.navigate(Screen.ExpenseLog.route) },
        onIncomeClick = { navController.navigate(Screen.IncomeLog.route) },
        onSettingsClick = { navController.navigate(Screen.Settings.route) },
        onCaptureClick = { navController.navigate(Screen.CaptureReview.route) }
      )
    }
    composable(Screen.ExpenseLog.route) {
      ExpenseLogScreen(
        onAddClick = { navController.navigate(Screen.ExpenseEdit.route) },
        onEditClick = { amount, category, account, notes, type, spentAt ->
          navController.navigate("${Screen.ExpenseEdit.route}/$amount/$category/$account/$notes/$type/$spentAt")
        },
        onCancel = { navController.popBackStack() }
      )
    }
    composable(
      route = Screen.ExpenseEdit.route,
      arguments = listOf(
        androidx.navigation.navArgument("amount") { type = androidx.navigation.NavType.LongType; defaultValue = 0 },
        androidx.navigation.navArgument("category") { type = androidx.navigation.NavType.StringType; defaultValue = "Food" },
        androidx.navigation.navArgument("account") { type = androidx.navigation.NavType.StringType; defaultValue = "" },
        androidx.navigation.navArgument("notes") { type = androidx.navigation.NavType.StringType; defaultValue = "" },
        androidx.navigation.navArgument("type") { type = androidx.navigation.NavType.StringType; defaultValue = "expense" },
        androidx.navigation.navArgument("spentAt") { type = androidx.navigation.NavType.LongType; defaultValue = 0 }
      )
    ) { backStackEntry ->
      val args = backStackEntry.arguments
      val amount = args?.getLong("amount") ?: 0L
      val category = args?.getString("category") ?: "Food"
      val account = args?.getString("account") ?: ""
      val notes = args?.getString("notes") ?: ""
      val type = args?.getString("type") ?: "expense"
      val spentAt = args?.getLong("spentAt") ?: 0L
      ExpenseEditScreen(
        onSave = { amountPaise, cat, acc, n, t, spent ->
          navController.popBackStack()
        },
        onCancel = { navController.popBackStack() },
        initialAmount = amount,
        initialCategory = category,
        initialAccount = if (account.isBlank()) null else account,
        initialNotes = notes,
        initialType = type,
        initialSpentAt = if (spentAt == 0L) System.currentTimeMillis() else spentAt
      )
    }
    composable(Screen.IncomeLog.route) {
      IncomeScreen(
        onSave = { amountPaise, categoryId, accountId, notes, type, spentAt ->
          navController.popBackStack()
        },
        onCancel = { navController.popBackStack() }
      )
    }
    composable(Screen.Accounts.route) {
      AccountsScreen(
        accounts = emptyList(),
        isLoading = false,
        onAddClick = { /* TODO */ },
        onEditClick = { /* TODO */ },
        onDeleteClick = { /* TODO */ },
        onBack = { navController.popBackStack() }
      )
    }
    composable(Screen.Categories.route) {
      CategoriesScreen(
        categories = emptyList(),
        isLoading = false,
        onAddClick = { name, icon ->
          scope.launch {
            container.categoryRepository.create(UUID.fromString("00000000-0000-0000-0000-000000000001"), name, icon, 0)
          }
        },
        onEditClick = { category, name, icon ->
          scope.launch {
            val updated = com.rupibook.app.data.local.entity.CategoryEntity(
              id = category.id,
              bookId = UUID.fromString("00000000-0000-0000-0000-000000000001"),
              name = name,
              icon = icon,
              sort = 0,
              createdAt = kotlinx.datetime.Clock.System.now(),
              updatedAt = kotlinx.datetime.Clock.System.now(),
              deletedAt = null,
              syncStatus = SyncStatus.LOCAL
            )
            container.categoryRepository.update(updated)
          }
        },
        onDeleteClick = { id ->
          scope.launch {
            container.categoryRepository.softDelete(id)
          }
        },
        onBack = { navController.popBackStack() }
      )
    }
    composable(Screen.Sources.route) {
      SourcesScreen(
        sources = emptyList(),
        isLoading = false,
        onAddClick = { name ->
          scope.launch {
            container.sourceRepository.create(UUID.fromString("00000000-0000-0000-0000-000000000001"), null, name, 0)
          }
        },
        onEditClick = { source, name ->
          scope.launch {
            val updated = com.rupibook.app.data.local.entity.SourceEntity(
              id = source.id,
              bookId = UUID.fromString("00000000-0000-0000-0000-000000000001"),
              categoryId = null,
              name = name,
              sort = 0,
              createdAt = kotlinx.datetime.Clock.System.now(),
              updatedAt = kotlinx.datetime.Clock.System.now(),
              deletedAt = null
            )
            container.sourceRepository.update(updated)
          }
        },
        onDeleteClick = { id ->
          scope.launch {
            container.sourceRepository.softDelete(id)
          }
        },
        onBack = { navController.popBackStack() }
      )
    }
    composable(Screen.PaymentModes.route) {
      PaymentModesScreen(
        paymentModes = emptyList(),
        isLoading = false,
        onAddClick = { name ->
          scope.launch {
            container.paymentModeRepository.create(UUID.fromString("00000000-0000-0000-0000-000000000001"), name, 0)
          }
        },
        onEditClick = { mode, name ->
          scope.launch {
            val updated = com.rupibook.app.data.local.entity.PaymentModeEntity(
              id = mode.id,
              bookId = UUID.fromString("00000000-0000-0000-0000-000000000001"),
              name = name,
              sort = 0,
              createdAt = kotlinx.datetime.Clock.System.now(),
              updatedAt = kotlinx.datetime.Clock.System.now(),
              deletedAt = null
            )
            container.paymentModeRepository.update(updated)
          }
        },
        onDeleteClick = { id ->
          scope.launch {
            container.paymentModeRepository.softDelete(id)
          }
        },
        onBack = { navController.popBackStack() }
      )
    }
    composable(Screen.Settings.route) {
      SettingsScreen(
        onLogout = { navController.navigate(Screen.Auth.route) { popUpTo(Screen.Auth.route) { inclusive = true } } },
        onSyncNow = { /* TODO */ },
        onBackupDb = { /* TODO */ }
      )
    }
    composable(Screen.CaptureReview.route) {
      CaptureReviewScreen(
        captures = emptyList(),
        categories = emptyList(),
        sources = emptyList(),
        paymentModes = emptyList(),
        accounts = emptyList(),
        onConvert = { capture, amount, categoryId, merchant, notes, type, sourceId, paymentModeId, accountId ->
          scope.launch {
            container.captureRepository.convertToExpense(capture.id, amount, categoryId, merchant, notes, type, sourceId, paymentModeId, accountId)
          }
          navController.popBackStack()
        },
        onDismiss = { capture ->
          scope.launch {
            container.captureRepository.markReviewed(capture.id)
          }
        },
        onMarkDuplicate = { capture ->
          scope.launch {
            container.captureRepository.markAsDuplicate(capture.id, capture.dedupHash)
          }
        },
        onBack = { navController.popBackStack() }
      )
    }
    composable(Screen.Budget.route) {
      BudgetScreen(
        budgets = emptyList(),
        overallBudget = 0L,
        overallSpent = 0L,
        isLoading = false,
        onAddClick = { categoryId: UUID?, monthlyLimit: Long, alertThreshold: Int ->
          scope.launch {
            container.budgetRepository.create(UUID.fromString("00000000-0000-0000-0000-000000000001"), categoryId, monthlyLimit, alertThreshold)
          }
        },
        onEditClick = { budget: BudgetListItem, categoryId: UUID?, monthlyLimit: Long, alertThreshold: Int ->
          scope.launch {
            val updated = com.rupibook.app.data.local.entity.BudgetEntity(
              id = budget.id,
              bookId = UUID.fromString("00000000-0000-0000-0000-000000000001"),
              categoryId = categoryId,
              monthlyLimit = monthlyLimit,
              alertThresholdPct = alertThreshold,
              createdAt = kotlinx.datetime.Clock.System.now(),
              updatedAt = kotlinx.datetime.Clock.System.now(),
              deletedAt = null
            )
            container.budgetRepository.update(updated)
          }
        },
        onDeleteClick = { id: UUID ->
          scope.launch {
            container.budgetRepository.softDelete(id)
          }
        },
        onBack = { navController.popBackStack() },
        categories = emptyList()
      )
    }
  }
}

@Composable
fun RememberNavController(): NavHostController = rememberNavController()