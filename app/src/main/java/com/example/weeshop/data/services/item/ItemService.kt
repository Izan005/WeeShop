package com.example.weeshop.data.services.item

import com.example.weeshop.data.models.ItemModel
import com.example.weeshop.data.supabase.SupabaseClient.supabase
import io.github.jan.supabase.postgrest.from

class ItemService {

    suspend fun create(item: ItemModel) {
        supabase.from("item").insert(item)
    }

    suspend fun getItemsByList(listId: Long): List<ItemModel> {
        return try {
            supabase.from("item").select {
                filter {
                    eq("list_id", listId)
                }
            }.decodeList<ItemModel>()
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun getAllItems(): List<ItemModel> {
        return try {
            supabase.from("item").select().decodeList<ItemModel>()
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun getItemById(id: Long): ItemModel? {
        return try {
            supabase.from("item").select {
                filter {
                    eq("id", id)
                }
            }.decodeSingleOrNull<ItemModel>()
        } catch (e: Exception) {
            null
        }
    }

    suspend fun update(item: ItemModel) {
        item.id?.let { id ->
            supabase.from("item").update(item) {
                filter {
                    eq("id", id)
                }
            }
        }
    }

    suspend fun delete(itemId: Long) {
        supabase.from("item").delete {
            filter {
                eq("id", itemId)
            }
        }
    }

}
