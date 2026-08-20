package com.example.weeshop.data.services.listmembers

import com.example.weeshop.data.models.ListMembers
import com.example.weeshop.data.supabase.SupabaseClient.supabase
import io.github.jan.supabase.postgrest.from

class ListMembersService {

    suspend fun create(family: ListMembers): ListMembers {
        return supabase.from("list_members").insert(family) {
            select()
        }.decodeSingle<ListMembers>()
    }

    suspend fun getAll(): List<ListMembers> {
        return try {
            supabase.from("list_members").select().decodeList<ListMembers>()
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun getById(id: Long): ListMembers? {
        return try {
            supabase.from("list_members").select {
                filter {
                    eq("id", id)
                }
            }.decodeSingleOrNull<ListMembers>()
        } catch (e: Exception) {
            null
        }
    }

    suspend fun getByIds(ids: List<Long>): List<ListMembers>? {
        return try {
            supabase.from("list_members").select {
                filter {
                    isIn("id", ids)
                }
            }.decodeList<ListMembers>()
            } catch (e: Exception) {
                mutableListOf()
            }
        }
    }

    suspend fun getByName(name: String): ListMembers? {
        return try {
            supabase.from("list_members").select {
                filter {
                    eq("name", name)
                }
            }.decodeSingleOrNull<ListMembers>()
        } catch (e: Exception) {
            null
        }
    }

    suspend fun update(family: ListMembers) {
        supabase.from("list_members").update(family) {
            filter {
                eq("id", family.id)
            }
        }
    }

    suspend fun delete(id: Long) {
        supabase.from("list_members").delete {
            filter {
                eq("id", id)
            }
        }
    }

