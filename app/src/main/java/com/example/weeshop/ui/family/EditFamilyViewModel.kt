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

class EditFamilyViewModel(
    private val userService: UserService = UserService(),
    private val userListMembersService: UserListMembersService = UserListMembersService(),
    private val familyService: ListMembersService = ListMembersService(),
) : ViewModel() {

    var user: User? by mutableStateOf(null)

    var family: ListMembers? by mutableStateOf(null)

    var familyName: String by mutableStateOf("")

    var familyMembers = mutableStateListOf<User>()

    var originalMembers = mutableStateListOf<User>()

    var userList by mutableStateOf<List<User>>(emptyList())

    var isRefreshing: Boolean by mutableStateOf(false)

    var userFilter: String by mutableStateOf("")

    var usersToDelete = mutableListOf<User>()

    private var isDataLoaded: Boolean = false


    init {
        viewModelScope.launch {
            user = userService.getCurrentProfile()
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
    fun getCurrentFamily(id: Long) {
        if (family?.id == id) return

        viewModelScope.launch {
            val currentFamily = familyService.getById(id)
            family = currentFamily
            if (familyName.isEmpty()) familyName = currentFamily?.name ?: ""
        }
    }

     fun getFamilyMembers(familyId: Long) {
        if (isDataLoaded && family?.id == familyId) return

        viewModelScope.launch {
            isRefreshing = true

            familyMembers.clear()

            val usersListMembers: List<String> = userListMembersService.getMembersByFamily(familyId).map { it.user.toString() }

            val users = userService.getUsersById(usersListMembers)

            if (users.isNotEmpty()) {
                familyMembers.addAll(users)
                originalMembers.addAll(users)
            }

            isDataLoaded = true
            isRefreshing = false
        }
    }

//    suspend fun getFamilyMembersLeft(memberIds: List<String>) {
//        try {
//            familyMembersLeft.clear()
//
//            val familyLeft = userService.getUsersLeft(memberIds)
//
//            if (familyLeft.isNotEmpty()) familyMembersLeft.addAll(familyLeft)
//
//        } catch (e: Exception) {
//            e.printStackTrace()
//            familyMembersLeft.clear()
//        }
//    }



    fun editFamily(onSuccess: () -> Unit) {
        viewModelScope.launch {
            try {
                val currentFamily = family ?: return@launch
                // Update family name if changed
                if (familyName != currentFamily.name) {
                    familyService.update(currentFamily.copy(name = familyName))
                }

                // Delete the users removed from a family
                if (usersToDelete.isNotEmpty()) {
                    userListMembersService.deleteMembers(usersToDelete.map { it.id }, currentFamily.id)
                }

                // Create only new family members (those not in originalMembers)
                val newFamilyMembers = familyMembers
                    .filter { member -> originalMembers.none { it.id == member.id } }
                    .map {
                        UserListMembers(
                            family = currentFamily.id,
                            user = it.id.toString()
                        )
                    }

                if (newFamilyMembers.isNotEmpty()) {
                    userListMembersService.createMembers(newFamilyMembers)
                }

                onSuccess()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun leaveCurrentFamily(onSuccess: () -> Unit) {
        viewModelScope.launch {
            try {
                val currentUserId = user?.id ?: return@launch
                val currentFamilyId = family?.id ?: return@launch
                userListMembersService.deleteMember(currentUserId, currentFamilyId)
                onSuccess()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun toggleUserSelection(user: User) {
        if (familyMembers.contains(user)) {
            familyMembers.remove(user)

            if (originalMembers.contains(user) && !usersToDelete.contains(user)) {
                usersToDelete.add(user)
            }

        } else {
            familyMembers.add(user)

            if (originalMembers.contains(user) && usersToDelete.contains(user)) {
                usersToDelete.remove(user)
            }

        }
    }
}