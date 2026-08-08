package com.example.weeshop.ui.products

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weeshop.data.models.ItemModel
import com.example.weeshop.data.services.item.ItemService
import com.example.weeshop.data.services.user.UserService
import com.example.weeshop.data.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.status.SessionStatus
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch


class ProductViewModel(
    private val itemService: ItemService = ItemService(),
    private val userService: UserService = UserService(),
): ViewModel() {

    var itemList by mutableStateOf<List<ItemModel>>(emptyList())

    var itemsFiltered by mutableStateOf("")
    var isAdmin by mutableStateOf(false)

    // Estado para la creación de productos
    var newProductName by mutableStateOf("")
    var newProductPrice by mutableStateOf("")
    var isCreating by mutableStateOf(false)

    var isRefreshing by mutableStateOf(false)


    // Item que recibe la pantalla de edición de producto
    var editingItem: ItemModel? by mutableStateOf(null)

    init {
        getAllItems()
        observeSession()
    }

    private fun observeSession() {
        viewModelScope.launch {
            SupabaseClient.supabase.auth.sessionStatus.collectLatest { status ->
                if (status is SessionStatus.Authenticated) {
                    isAdminCheck()
                }
            }
        }
    }

    fun getAllItems() {
        viewModelScope.launch {
            isRefreshing = true

            val allItems = itemService.getAllItems()
            itemList = if (itemsFiltered.isEmpty()) {
                allItems
            } else {
                allItems.filter { it.name.contains(itemsFiltered, ignoreCase = true) }
            }
            isRefreshing = false
        }
    }


    fun isAdminCheck(){
        viewModelScope.launch {
            try {
                val profile = userService.getCurrentProfile()
                if (profile != null) {
                    isAdmin = profile.role
                }
            } catch (e: Exception) {
                // Manejar error de perfil
            }
        }
    }

    fun createProduct(onSuccess: () -> Unit) {
        val price = newProductPrice.replace(",", ".").toFloatOrNull() ?: 0f
        if (newProductName.isBlank()) return

        isCreating = true
        viewModelScope.launch {
            try {
                val newItem = ItemModel(
                    name = newProductName,
                    price = price,
                    image = null
                )
                itemService.create(newItem)
                // Limpiar campos
                newProductName = ""
                newProductPrice = ""
                getAllItems()
                onSuccess()
            } catch (e: Exception) {
                // Manejar error
            } finally {
                isCreating = false
            }
        }
    }

    fun deleteProduct(item: ItemModel) {
        viewModelScope.launch {
            try {
                itemService.delete(item.id)
                getAllItems()
            } catch (e: Exception) {
                // Manejar error
            }

        }
    }

    fun getEditingProduct(id: Long) {
        viewModelScope.launch {
            try {
                val item = itemService.getItemById(id)
                editingItem = item
                if (item != null) {
                    newProductName = item.name
                    newProductPrice = item.price.toString()
                }
            } catch (e: Exception) {
                // Manejar error
            }
        }
    }

    fun editProduct(onEditSuccess: () -> Unit) {
        val item = editingItem ?: return
        val price = newProductPrice.replace(",", ".").toFloatOrNull() ?: 0f
        if (newProductName.isBlank()) return

        isCreating = true
        viewModelScope.launch {
            try {
                val updatedItem = item.copy(
                    name = newProductName,
                    price = price
                )
                itemService.update(updatedItem)
                // Limpiar campos
                newProductName = ""
                newProductPrice = ""
                editingItem = null
                getAllItems()
                onEditSuccess()
            } catch (e: Exception) {
                // Manejar Error
            } finally {
                isCreating = false
            }
        }
    }
}