package com.example.weeshop.data.services.shoppinglist

import com.example.weeshop.data.models.ItemModel
import com.example.weeshop.data.models.ListItems
import com.example.weeshop.data.models.ListMembers
import com.example.weeshop.data.models.ShoppingListModel
import com.example.weeshop.data.models.UserListMembers
import com.example.weeshop.data.supabase.SupabaseClient.supabase
import io.github.jan.supabase.postgrest.from
import kotlinx.serialization.Serializable

class ShoppingListService {

    
    suspend fun create(shoppingList: ShoppingListModel): ShoppingListModel {
        return supabase.from("shopping_list").insert(shoppingList) {
            select()
        }.decodeSingle<ShoppingListModel>()
    }

    suspend fun getById(id: Long): ShoppingListModel? {
        return try {
            supabase.from("shopping_list").select {
                filter {
                    eq("id", id)
                }
            }.decodeSingleOrNull<ShoppingListModel>()
        } catch (e: Exception) {
            null
        }
    }

    suspend fun getByFamily(familyId: Long): List<ShoppingListModel> {
        return try {
            supabase.from("shopping_list").select {
                filter {
                    eq("family", familyId)
                }
            }.decodeList<ShoppingListModel>()
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun getByUser(userId: String): List<ShoppingListDto> {
        return try {
            val familyIds = supabase.from("user_list_members").select {
                filter {
                    eq("user", userId)
                }
            }.decodeList<UserListMembers>().map { it.family }

            if (familyIds.isEmpty()) return emptyList()

            val shoppingLists = supabase.from("shopping_list").select {
                filter {
                    isIn("family", familyIds)
                }
            }.decodeList<ShoppingListModel>()

            if (shoppingLists.isEmpty()) return emptyList()

            val families = supabase.from("list_members").select {
                filter {
                    isIn("id", familyIds)
                }
            }.decodeList<ListMembers>().associateBy { it.id }

            val listIds = shoppingLists.map { it.id }
            val listItems = supabase.from("list_items").select {
                filter {
                    isIn("list", listIds)
                }
            }.decodeList<ListItems>()

            val itemCounts = listItems.groupBy { it.list }.mapValues { it.value.size }

            shoppingLists.mapNotNull { list ->
                val family = families[list.family] ?: return@mapNotNull null
                ShoppingListDto(
                    id = list.id,
                    name = list.name,
                    family = family,
                    items = itemCounts[list.id] ?: 0
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun update(shoppingList: ShoppingListModel) {
        supabase.from("shopping_list").update(shoppingList) {
            filter {
                eq("id", shoppingList.id)
            }
        }
    }

    suspend fun delete(id: Long) {
        supabase.from("shopping_list").delete {
            filter {
                eq("id", id)
            }
        }
    }
}
