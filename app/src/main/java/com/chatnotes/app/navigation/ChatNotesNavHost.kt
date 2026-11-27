package com.chatnotes.app.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.chatnotes.app.data.ChatType
import com.chatnotes.app.repository.NotesRepository
import com.chatnotes.app.ui.ChatListViewModelFactory
import com.chatnotes.app.ui.ChatViewModelFactory
import com.chatnotes.app.ui.chat.ChatScreen
import com.chatnotes.app.ui.chat.ChatViewModel
import com.chatnotes.app.ui.chatlist.ChatListScreen
import com.chatnotes.app.ui.chatlist.ChatListViewModel
import com.chatnotes.app.ui.about.AboutScreen
import com.chatnotes.app.ui.about.LicenseScreen
import com.chatnotes.app.ui.about.LicensesScreen
import com.chatnotes.app.ui.ManageTagsViewModelFactory
import com.chatnotes.app.ui.tags.ManageTagsScreen
import com.chatnotes.app.ui.tags.ManageTagsViewModel

private object Routes {
    const val CHAT_LIST = "chatList"
    const val CHAT = "chat/{chatId}"
    const val ABOUT = "about"
    const val LICENSE = "license"
    const val LIBRARIES = "libraries"
    const val MANAGE_TAGS = "manageTags"
    const val FOLDER = "folder/{folderId}"
    const val ARCHIVED = "archived?type={type}"
    fun chat(chatId: Long) = "chat/$chatId"
    fun folder(folderId: Long) = "folder/$folderId"
    fun archived(type: String?) = "archived?type=${type ?: ""}"
}

@Composable
fun ChatNotesNavHost(
    repository: NotesRepository,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onShowIntro: () -> Unit = {}
) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Routes.CHAT_LIST) {
        composable(Routes.CHAT_LIST) {
            val viewModel: ChatListViewModel = viewModel(
                factory = ChatListViewModelFactory(repository, initialTypeFilter = ChatType.NOTE)
            )
            ChatListScreen(
                viewModel = viewModel,
                onOpenChat = { chatId -> navController.navigate(Routes.chat(chatId)) },
                onOpenFolder = { folderId -> navController.navigate(Routes.folder(folderId)) },
                onOpenAbout = { navController.navigate(Routes.ABOUT) },
                onOpenManageTags = { navController.navigate(Routes.MANAGE_TAGS) },
                isDarkTheme = isDarkTheme,
                onToggleTheme = onToggleTheme,
                onOpenArchived = { type -> navController.navigate(Routes.archived(type)) }
            )
        }
        composable(
            route = Routes.ARCHIVED,
            arguments = listOf(navArgument("type") { type = NavType.StringType; defaultValue = "" })
        ) { backStackEntry ->
            val typeArg = backStackEntry.arguments?.getString("type")?.takeIf { it.isNotEmpty() }
            val viewModel: ChatListViewModel = viewModel(
                factory = ChatListViewModelFactory(repository, archived = true, initialTypeFilter = typeArg),
                key = "archived_${typeArg ?: "all"}"
            )
            ChatListScreen(
                viewModel = viewModel,
                onOpenChat = { chatId -> navController.navigate(Routes.chat(chatId)) },
                onOpenAbout = {},
                onOpenManageTags = { navController.navigate(Routes.MANAGE_TAGS) },
                isDarkTheme = isDarkTheme,
                onToggleTheme = onToggleTheme,
                archived = true,
                onBack = { navController.popBackStack() }
            )
        }
        composable(
            route = Routes.FOLDER,
            arguments = listOf(navArgument("folderId") { type = NavType.LongType })
        ) { backStackEntry ->
            val folderId = backStackEntry.arguments?.getLong("folderId") ?: return@composable
            val viewModel: ChatListViewModel = viewModel(
                factory = ChatListViewModelFactory(repository, initialTypeFilter = ChatType.NOTE, folderId = folderId),
                key = "folder_$folderId"
            )
            ChatListScreen(
                viewModel = viewModel,
                onOpenChat = { chatId -> navController.navigate(Routes.chat(chatId)) },
                onOpenAbout = {},
                onOpenManageTags = { navController.navigate(Routes.MANAGE_TAGS) },
                isDarkTheme = isDarkTheme,
                onToggleTheme = onToggleTheme,
                onBack = { navController.popBackStack() }
            )
        }
        composable(
            route = Routes.CHAT,
            arguments = listOf(navArgument("chatId") { type = NavType.LongType })
        ) { backStackEntry ->
            val chatId = backStackEntry.arguments?.getLong("chatId") ?: return@composable
            val viewModel: ChatViewModel = viewModel(
                factory = ChatViewModelFactory(repository, chatId),
                key = "chat_$chatId"
            )
            ChatScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onChatDeleted = {
                    navController.popBackStack(Routes.CHAT_LIST, inclusive = false)
                },
                onOpenThread = { threadId -> navController.navigate(Routes.chat(threadId)) },
                onGoBackHome = { navController.popBackStack(Routes.CHAT_LIST, inclusive = false) }

            )
        }
        composable(Routes.MANAGE_TAGS) {
            val viewModel: ManageTagsViewModel = viewModel(factory = ManageTagsViewModelFactory(repository))
            ManageTagsScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
        }
        composable(Routes.ABOUT) {
            AboutScreen(
                onBack = { navController.popBackStack() },
                onShowIntro = onShowIntro,
                onOpenLicense = { navController.navigate(Routes.LICENSE) },
                onOpenLibraries = { navController.navigate(Routes.LIBRARIES) }
            )
        }
        composable(Routes.LICENSE) {
            LicenseScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.LIBRARIES) {
            LicensesScreen(onBack = { navController.popBackStack() })
        }
    }
}
