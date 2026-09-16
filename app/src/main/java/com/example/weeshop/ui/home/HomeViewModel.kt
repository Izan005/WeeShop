package com.example.weeshop.ui.home

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weeshop.data.models.ShoppingListModel
import com.example.weeshop.data.models.User
import com.example.weeshop.data.services.shoppinglist.ShoppingListService
import com.example.weeshop.data.services.user.UserService
import com.example.weeshop.data.services.userlistmembers.UserListMembersService
import kotlinx.coroutines.launch


class HomeViewModel(
    private val userService: UserService = UserService(),
    private val shoppingListService: ShoppingListService = ShoppingListService(),
    private val userListMembersService: UserListMembersService = UserListMembersService()
): ViewModel() {

    var user: User? by mutableStateOf(null)
    var shoppingLists = mutableStateListOf<ShoppingListModel>()

    var shoppingListFilter: String by mutableStateOf("")

    var isRefreshing: Boolean by mutableStateOf(false)

    init {
        viewModelScope.launch {
            user = userService.getCurrentProfile()
            getMyShoppingLists()
        }

    }

    fun getMyShoppingLists(){
        viewModelScope.launch {

            try {
                isRefreshing = true

                val currentUserId = user?.id ?: userService.getCurrentProfile()?.id
                
                if (currentUserId != null) {
                    val shoppingListsNew = if (shoppingListFilter.isBlank()) {
                         shoppingListService.getByUser(currentUserId)
                    } else {
                        shoppingListService.getByUser(currentUserId).filter {
                            it.name.contains(shoppingListFilter, ignoreCase = true) }.distinct()
                    }

                    shoppingLists.clear()
                    shoppingLists.addAll(shoppingListsNew)
                }

            } catch (e: Exception) {
                e.printStackTrace()
            }

            isRefreshing = false

        }
    }

    fun logOut(onSuccess: () -> Unit) {
        viewModelScope.launch {
            try {
                userService.logout()
                onSuccess()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}