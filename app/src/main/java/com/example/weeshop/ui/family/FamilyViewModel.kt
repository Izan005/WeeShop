package com.example.weeshop.ui.family

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weeshop.data.models.ListMembers
import com.example.weeshop.data.models.User
import com.example.weeshop.data.services.listmembers.ListMembersService
import com.example.weeshop.data.services.user.UserService
import com.example.weeshop.data.services.userlistmembers.UserListMembersService
import kotlinx.coroutines.launch
import kotlin.collections.emptyList


class FamilyViewModel(
    private val userService: UserService = UserService(),
    private val userListMembersService: UserListMembersService = UserListMembersService(),
    private val familyService: ListMembersService = ListMembersService(),
    
): ViewModel() {

    var user: User? by mutableStateOf(null)
    
    var myFamilies = mutableListOf<ListMembers>()

    var isRefreshing by mutableStateOf(false)

    var userList by mutableStateOf<List<User>>(emptyList())
    var usersSelected = mutableStateListOf<User>()

    var userFilter by mutableStateOf("")



    init {
        viewModelScope.launch {
            user = userService.getCurrentProfile()
            getMyFamilies()
            getAllUsers()
        }
    }

    fun getMyFamilies() {
        viewModelScope.launch {
            try {
                val listMembers = userListMembersService.getMembersByUser(user?.id.toString())

                val familyIds = listMembers.map { it.family }

                familyIds.forEach { id ->
                    familyService.getById(id)?.let { myFamilies.add(it) }
                }

                println(myFamilies)



            } catch (e: Exception) {

            }
        }
    }

    fun toggleUserSelection(user: User) {
        if (usersSelected.contains(user)) {
            usersSelected.remove(user)
        } else {
            usersSelected.add(user)
        }
    }

    fun getAllUsers() {
        viewModelScope.launch {
            isRefreshing = true

            val allUsers = userService.getAllUsers().filter { it.id != user?.id }
            userList = if (userFilter.isEmpty()){
                allUsers
            } else {
                allUsers.filter {
                    it.name.contains(userFilter, ignoreCase = true) ||
                            it.email!!.contains(userFilter, ignoreCase = true)
                }
            }

            isRefreshing = false
        }

    }


}