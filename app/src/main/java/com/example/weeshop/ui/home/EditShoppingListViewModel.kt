package com.example.weeshop.ui.home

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
import kotlinx.coroutines.launch

class EditShoppingListViewModel(
    private val userService: UserService = UserService(),
    private val shoppingListService: ShoppingListService = ShoppingListService(),
    private val itemService: ItemService = ItemService(),
    private val listItemsService: ListItemsService = ListItemsService(),
) : ViewModel() {

    var user: User? by mutableStateOf(null)

    var shoppingList: ShoppingListModel? by mutableStateOf(null)

    var shoppingListName: String by mutableStateOf("")

    var listItems = mutableStateListOf<Pair<ListItems, ItemModel>>()

    var products = mutableStateListOf<ItemModel>()


    var isRefreshing: Boolean by mutableStateOf(false)


    init {
        viewModelScope.launch {
            user = userService.getCurrentProfile()
            getAllProducts()
        }
    }


    fun getShoppingList(id: Long) {
        viewModelScope.launch {

            try {

                isRefreshing = true

                val shoppingListRecieved = shoppingListService.getById(id)

                shoppingList = shoppingListRecieved

                shoppingListName = shoppingListRecieved?.name ?: "Lista de la compra"

            } catch (e: Exception) {
                shoppingList = ShoppingListModel(
                    id = 0,
                    name = "Lista de la compra",
                    family = 0
                )

                shoppingListName = shoppingList?.name ?: "Lista de la compra"
            }

            isRefreshing = false
        }
    }

    fun getListItems(shoppingListId: Long) {
        viewModelScope.launch {

            try {

                isRefreshing = true

                val listItemsRecieved = listItemsService.getItemsByList(shoppingListId).distinct()

                listItems.clear()
                if (listItemsRecieved.isNotEmpty()) {
                    listItems.addAll(listItemsRecieved)
                }

            } catch (e: Exception) {
                e.printStackTrace()
            }

            isRefreshing = false

        }
    }

    fun getAllProducts() {
        viewModelScope.launch {

            val allProducts = itemService.getAllItems()

            if (allProducts.isNotEmpty()) {
                products.addAll(allProducts)
            }
        }
    }

    fun buyProduct(item: ListItems) {
        viewModelScope.launch {
            try {
                listItemsService.update(item)
                val index = listItems.indexOfFirst { it.first.id == item.id || (it.first.id == 0L && it.second.id == item.item) }
                if (index != -1) {
                    val (_, itemModel) = listItems[index]
                    listItems[index] = Pair(item, itemModel)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun updateProductQuantity(item: ListItems, newQuantity: Long, onSuccess: () -> Unit) {
        viewModelScope.launch {
            try {

                val updatedItem = ListItems(
                    id = item.id,
                    list = item.list,
                    item = item.item,
                    quantity = newQuantity,
                    is_bought = item.is_bought,
                )

                listItemsService.update(updatedItem)

                val index = listItems.indexOfFirst { it.first.id == item.id || (it.first.id == 0L && it.second.id == item.item) }
                if (index != -1) {
                    val (_, itemModel) = listItems[index]
                    listItems[index] = Pair(updatedItem, itemModel)
                }

                onSuccess()

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun deleteProductFromList(item: ListItems, onSuccess: () -> Unit) {
        viewModelScope.launch {
            try {
                listItemsService.delete(id = item.id)

                listItems.removeAll { it.first.id == item.id || (it.first.id == 0L && it.second.id == item.item) }

                onSuccess()

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun editShoppingList(onSuccess: () -> Unit, onToastShow: () -> Unit) {
        viewModelScope.launch {
            try {

                val updatedShoppingList = ShoppingListModel(
                    id = shoppingList?.id ?: 0L,
                    name = shoppingListName,
                    family = shoppingList?.family ?: 0L
                )

                shoppingListService.update(updatedShoppingList)

                onSuccess()
                onToastShow()

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun addProductToList(shoppingList: ShoppingListModel, item: ItemModel) {
        viewModelScope.launch {
            try {

                val newItemInList = ListItems(
                    list = shoppingList.id,
                    item = item.id,
                    quantity = 1,
                    is_bought = false
                )

                listItemsService.create(newItemInList)

                val existingIndex = listItems.indexOfFirst { it.second.id == item.id }

                if (existingIndex != -1) {

                    val (existingListItem, itemModel) = listItems[existingIndex]

                    val updatedListItem = existingListItem.copy(quantity = existingListItem.quantity + 1)

                    listItems[existingIndex] = Pair(updatedListItem, itemModel)

                } else {

                    listItems.add(Pair(newItemInList, item))

                }

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun deleteShoppingList(onSuccess: () -> Unit) {
        viewModelScope.launch {
            try {
                val listId = shoppingList?.id ?: 0L
                if (listId != 0L) {
                    listItemsService.deleteByList(listId)
                    shoppingListService.delete(listId)
                }
                onSuccess()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}