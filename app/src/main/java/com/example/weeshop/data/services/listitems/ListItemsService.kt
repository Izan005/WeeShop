package com.example.weeshop.data.services.listitems

import com.example.weeshop.data.models.ItemModel
import com.example.weeshop.data.models.ListItems
import com.example.weeshop.data.supabase.SupabaseClient.supabase
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import kotlinx.serialization.Serializable

class ListItemsService {

    @Serializable
    private data class ListItemDto(
        val id: Long,
        val list: Long,
        val quantity: Long,
        val is_bought: Boolean,
        val item: ItemModel
    )

    suspend fun create(listItem: ListItems) {

        val existsItemInList = supabase.from("list_items").select {
            filter {
                eq("list", listItem.list)
                eq("item", listItem.item)
            }
        }.decodeSingleOrNull<ListItems>()

        if (existsItemInList == null) {
            supabase.from("list_items").insert(listItem)
        } else {

            val updatedItem = existsItemInList.copy(quantity = existsItemInList.quantity + listItem.quantity)

            supabase.from("list_items").update(updatedItem) {
                filter {
                    eq("id", existsItemInList.id)
                }
            }
        }

    }

    suspend fun getItemsByList(listId: Long): List<Pair<ListItems, ItemModel>> {
        return try {
            val result = supabase.from("list_items").select(
                columns = Columns.raw("id, list, quantity, is_bought, item(*)")
            ) {
                filter {
                    eq("list", listId)
                }
            }.decodeList<ListItemDto>()

            result.map { dto ->
                Pair(
                    ListItems(
                        id = dto.id,
                        list = dto.list,
                        item = dto.item.id,
                        quantity = dto.quantity,
                        is_bought = dto.is_bought
                    ),
                    dto.item
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    suspend fun update(listItem: ListItems) {
        supabase.from("list_items").update(listItem) {
            filter {
                eq("id", listItem.id)
            }
        }
    }

    suspend fun delete(id: Long) {
        supabase.from("list_items").delete {
            filter {
                eq("id", id)
            }
        }
    }

    suspend fun delete(list: List<Long>) {
        if (list.isEmpty()) return
        supabase.from("list_items").delete {
            filter {
                isIn("id", list)
            }
        }
    }

    suspend fun deleteByList(listId: Long) {
        supabase.from("list_items").delete {
            filter {
                eq("list", listId)
            }
        }
    }
}
