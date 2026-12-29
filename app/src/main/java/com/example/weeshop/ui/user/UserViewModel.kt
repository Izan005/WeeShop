package com.example.weeshop.ui.user

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.weeshop.data.models.User
import com.example.weeshop.data.services.user.UserService
import com.example.weeshop.desktop_widgets.WidgetPreferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import androidx.glance.appwidget.updateAll
import com.example.weeshop.data.models.ShoppingListModel
import com.example.weeshop.data.services.shoppinglist.ShoppingListDto
import com.example.weeshop.data.services.shoppinglist.ShoppingListService
import com.example.weeshop.desktop_widgets.widget_engine.WidgetEngine

class UserViewModel @JvmOverloads constructor(
    application: Application,
    private val userService: UserService = UserService(),
    private val shoppingListService: ShoppingListService = ShoppingListService(),
    private val prefs: WidgetPreferences = WidgetPreferences(application),
) : AndroidViewModel(application) {


    var user: User? by mutableStateOf(null)

    var shoppingLists = mutableStateListOf<ShoppingListDto>()

    var isWidgetEnabled: StateFlow<Boolean> = prefs.isWidgetEnabledFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = false
        )

    var shoppingListId: StateFlow<Long> = prefs.shoppingListIdFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0L
        )

    init {
        viewModelScope.launch {
            user = userService.getCurrentProfile()
            getMyShoppingLists()
        }
    }

    fun getMyShoppingLists(){
        viewModelScope.launch {

            try {

                val currentUserId = user?.id ?: userService.getCurrentProfile()?.id

                shoppingLists.clear()

                val shoppingListsNew = shoppingListService.getByUser(currentUserId ?: "")

                shoppingLists.addAll(shoppingListsNew)

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun updateUser(userUpdated: User, onSuccess: () -> Unit, onFailure: () -> Unit) {
        viewModelScope.launch {
            try {

                userService.updateUser(userUpdated)
                user = userUpdated
                onSuccess()

            } catch (e: Exception) {
                onFailure()
            }
        }
    }

    fun saveWidgetSettings(isEnabled: Boolean, shoppingListId: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                prefs.saveWidgetSettings(isEnabled, shoppingListId)
                WidgetEngine().updateAll(getApplication())
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun toggleWidgetState(newState: Boolean) {
        saveWidgetSettings(newState, shoppingListId.value)
    }

    fun updateShoppingListWidget(newList: Long) {
        saveWidgetSettings(isWidgetEnabled.value, newList)
    }


    fun logOut(onSuccess: () -> Unit, onFailure: () -> Unit) {
        viewModelScope.launch {
            try {
                userService.logout()
                    onSuccess()
            } catch (e: Exception) {
                onFailure()
            }

        }
    }

}