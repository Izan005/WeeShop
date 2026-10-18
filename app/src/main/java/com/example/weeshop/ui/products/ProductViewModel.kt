package com.example.weeshop.ui.products

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weeshop.data.models.ItemModel
import com.example.weeshop.data.models.ListItems
import com.example.weeshop.data.models.ShoppingListModel
import com.example.weeshop.data.models.User
import com.example.weeshop.data.services.item.ItemService
import com.example.weeshop.data.services.listitems.ListItemsService
import com.example.weeshop.data.services.shoppinglist.ShoppingListService
import com.example.weeshop.data.services.user.UserService
import com.example.weeshop.data.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.status.SessionStatus
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch


class ProductViewModel(
    private val itemService: ItemService = ItemService(),
    private val userService: UserService = UserService(),
    private val shoppingListService: ShoppingListService = ShoppingListService(),
    private val listItemsService: ListItemsService = ListItemsService(),
): ViewModel() {

    var user: User? by mutableStateOf(null)
    var itemList by mutableStateOf<List<ItemModel>>(emptyList())

    var itemsFiltered by mutableStateOf("")
    var isAdmin by mutableStateOf(false)
    var newProductName by mutableStateOf("")
    var newProductPrice by mutableStateOf("")
    var isCreating by mutableStateOf(false)

    var isRefreshing by mutableStateOf(false)


    // Item que recibe la pantalla de edición de producto
    var editingItem: ItemModel? by mutableStateOf(null)

    var shoppingLists = mutableStateListOf<ShoppingListModel>()


    init {
        viewModelScope.launch {
            user = userService.getCurrentProfile()
            getAllItems()
            getMyShoppingLists()
            observeSession()
        }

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

    fun createProduct(
        newProductName: String,
        newProductPrice: String,
        onSuccess: () -> Unit) {
        val price = newProductPrice.replace(",", ".").toFloatOrNull() ?: 0f

        if (newProductName.isBlank()) return

        isCreating = true
        viewModelScope.launch {
            try {
                val newItem = ItemModel(
                    name = newProductName,
                    price = price,
                    image = null                )
                itemService.create(newItem)

                getAllItems()
                onSuccess()
            } catch (e: Exception) {
                // Manejar error
            } finally {
                isCreating = false
            }
        }
    }

    fun deleteProduct(item: ItemModel, onSuccess: () -> Unit) {
        viewModelScope.launch {
            try {
                itemService.delete(item.id)
                getAllItems()
                onSuccess()
            } catch (e: Exception) {
                // Manejar error
            }

        }
    }

    fun getEditingProduct(id: Long) {
        viewModelScope.launch {
            try {
                val item = itemService.getItemById(id)
                if (item != null) {
                    newProductName = item.name
                    newProductPrice = item.price.toString()
                }
                editingItem = item
            } catch (e: Exception) {
                // Manejar error
            }
        }
    }

    fun editProduct(
        newProductName: String,
        newProductPrice: String,
        onEditSuccess: () -> Unit,
        onToastSuccess: () -> Unit,
    ) {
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

                editingItem = null
                getAllItems()
                onEditSuccess()
                onToastSuccess()
            } catch (e: Exception) {
                // Manejar Error
            } finally {
                isCreating = false
            }
        }
    }

    fun getMyShoppingLists(){
        viewModelScope.launch {

            try {

                shoppingLists.clear()

                val shoppingListsNew = shoppingListService.getByUser(user?.id!!)

                shoppingLists.addAll(shoppingListsNew)

            } catch (e: Exception) {
                e.printStackTrace()
            }

        }
    }

    fun addProductToList(shoppingList: ShoppingListModel, item: ItemModel) {
        viewModelScope.launch {
            try {


                listItemsService.create(ListItems(
                    list = shoppingList.id,
                    item = item.id,
                    // Cambiar quantity con menú de selección a posteriori
                    quantity = 1,
                    is_bought = false
                ))



            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}