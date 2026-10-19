package com.chatnotes.app.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.chatnotes.app.repository.NotesRepository
import com.chatnotes.app.ui.ChatListViewModelFactory
import com.chatnotes.app.ui.ChatViewModelFactory
import com.chatnotes.app.ui.chat.ChatScreen
import com.chatnotes.app.ui.chat.ChatViewModel
import com.chatnotes.app.ui.chatlist.ChatListScreen
import com.chatnotes.app.ui.chatlist.ChatListViewModel

private object Routes {
    const val CHAT_LIST = "chatList"
    const val CHAT = "chat/{chatId}"
    fun chat(chatId: Long) = "chat/$chatId"
}

@Composable
fun ChatNotesNavHost(repository: NotesRepository) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Routes.CHAT_LIST) {
        composable(Routes.CHAT_LIST) {
            val viewModel: ChatListViewModel = viewModel(factory = ChatListViewModelFactory(repository))
            ChatListScreen(
                viewModel = viewModel,
                onOpenChat = { chatId -> navController.navigate(Routes.chat(chatId)) }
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
                }
            )
        }
    }
}
