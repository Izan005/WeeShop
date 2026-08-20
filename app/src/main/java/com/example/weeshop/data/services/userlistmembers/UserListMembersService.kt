package com.example.weeshop.data.services.userlistmembers

import com.example.weeshop.data.models.UserListMembers
import com.example.weeshop.data.supabase.SupabaseClient.supabase
import io.github.jan.supabase.postgrest.from

class UserListMembersService {

    suspend fun createMember(member: UserListMembers) {
        supabase.from("user_list_members").insert(member)
    }

    suspend fun createMembers(members: List<UserListMembers>) {
        supabase.from("user_list_members").insert(members)
    }

    suspend fun getAllMembers(): List<UserListMembers> {
        return try {
            supabase.from("user_list_members").select().decodeList<UserListMembers>()
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun getMembersByFamily(familyId: Long): List<UserListMembers> {
        return try {
            supabase.from("user_list_members").select {
                filter {
                    eq("family", familyId)
                }
            }.decodeList<UserListMembers>()
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun getMembersByUser(userId: String): List<UserListMembers> {
        return try {
            supabase.from("user_list_members").select {
                filter {
                    eq("user", userId)
                }
            }.decodeList<UserListMembers>()
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun updateMember(member: UserListMembers) {
        supabase.from("user_list_members").update(member) {
            filter {
                eq("id", member.id)
            }
        }
    }

    suspend fun deleteMember(userId: String?, familyId: Long) {
        supabase.from("user_list_members").delete {
            filter {
                eq("user", userId!!)
                eq("family", familyId)
            }
        }
    }
}
