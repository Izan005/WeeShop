package com.example.weeshop.ui.family

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weeshop.data.models.ListMembers
import com.example.weeshop.data.models.User
import com.example.weeshop.data.models.UserListMembers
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
    
    var myFamilies = mutableStateListOf<ListMembers>()

    var isRefreshing by mutableStateOf(false)

    var userList by mutableStateOf<List<User>>(emptyList())
    var usersSelected = mutableStateListOf<User>()

    var userFilter by mutableStateOf("")

    var familyName by mutableStateOf("")
    
    var familiesFilter by mutableStateOf("")

    init {
        viewModelScope.launch {
            user = userService.getCurrentProfile()
            getMyFamilies()
            getAllUsers()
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
                if (familiesFilter.isBlank()) {
                    myFamilies.addAll(families)
                } else {
                    myFamilies.addAll(
                        families.filter { it.name.contains(familiesFilter, ignoreCase = true) }
                    )
                }
                

            } catch (e: Exception) {
                e.printStackTrace()
                myFamilies.clear()
            }

            isRefreshing = false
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

    fun createFamily(onSuccess: () -> Unit) {
        if (familyName.isBlank()) return

        viewModelScope.launch {
            try {
                val newFamily = familyService.create(ListMembers(
                    name = familyName
                ))

                val memberIds = usersSelected.map { it.id }.toMutableList()
                user?.id?.let { memberIds.add(it) }

                val members = memberIds.distinct().map {
                    UserListMembers(
                        family = newFamily.id,
                        user = it
                    )
                }

                userListMembersService.createMembers(members)

                familyName = ""
                usersSelected.clear()
                getMyFamilies()
                onSuccess()

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

}