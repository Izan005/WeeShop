package com.example.weeshop.ui.home

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weeshop.data.models.ListMembers
import com.example.weeshop.data.models.ShoppingListModel
import com.example.weeshop.data.models.User
import com.example.weeshop.data.services.listmembers.ListMembersService
import com.example.weeshop.data.services.shoppinglist.ShoppingListService
import com.example.weeshop.data.services.user.UserService
import com.example.weeshop.data.services.userlistmembers.UserListMembersService
import kotlinx.coroutines.launch

class CreateShoppingListViewModel(
    private val userService: UserService = UserService(),
    private val shoppingListService: ShoppingListService = ShoppingListService(),
    private val familyService: ListMembersService = ListMembersService(),
    private val userListMembersService: UserListMembersService = UserListMembersService()
) : ViewModel() {


    var user: User? by mutableStateOf(null)

    var listName: String by mutableStateOf("")
    var isRefreshing: Boolean by mutableStateOf(false)
    var myFamilies = mutableStateListOf<ListMembers>()

    var selectedFamily: ListMembers? by mutableStateOf(null)

    init {
        viewModelScope.launch {
            user = userService.getCurrentProfile()
            getMyFamilies()
        }
    }

    fun getMyFamilies() {

        val currentUserId = user?.id ?: return

        viewModelScope.launch {
            isRefreshing = true
            try {

                val listMembers = userListMembersService.getMembersByUser(currentUserId)

                val familyIds = listMembers.map { it.family }.distinct()

                val families = mutableStateListOf<ListMembers>()

                families.addAll(familyService.getByIds(familyIds) as MutableList)

                myFamilies.clear()

                if (families.isEmpty()) {
                    isRefreshing = false
                    return@launch
                }

                myFamilies.addAll(families)

            } catch (e: Exception) {
                e.printStackTrace()
                myFamilies.clear()
            }

            isRefreshing = false
        }
    }


    fun createShoppingList(onSuccess: () -> Unit) {
        viewModelScope.launch {
            try {
                if(selectedFamily == null || listName.isEmpty()) return@launch

                val newList = ShoppingListModel(
                    name = listName,
                    family = selectedFamily!!.id
                )

                shoppingListService.create(newList)

                onSuccess()

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

}