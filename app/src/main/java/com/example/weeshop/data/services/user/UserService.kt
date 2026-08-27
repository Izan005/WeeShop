package com.example.weeshop.data.services.user

import com.example.weeshop.data.models.User
import com.example.weeshop.data.supabase.SupabaseClient.supabase
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.postgrest.from
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlin.collections.emptyList
import kotlin.collections.mutableListOf

class UserService {

    suspend fun login(email: String, pass: String) {
        supabase.auth.signInWith(Email) {
            this.email = email
            this.password = pass
        }
    }

    suspend fun logout() {
        supabase.auth.signOut()
    }

    suspend fun addUser(email: String, pass: String, name: String){
        supabase.auth.signUpWith(Email) {
            this.email = email
            this.password = pass
            data = buildJsonObject { 
                put("name", name) 
            }
        }
    }

    suspend fun getCurrentProfile(): User? {
        val userId = supabase.auth.currentUserOrNull()?.id ?: return null

        return try {
            supabase.from("user").select {
                filter { 
                    eq("id", userId) 
                }
            }.decodeSingleOrNull<User>()
        } catch (e: Exception) {
            null
        }
    }

    suspend fun getAllUsers(): List<User> {
        return try {
            supabase.from("user").select().decodeList<User>()
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun getUsersById(ids: List<String>): List<User> {
        return try {
            supabase.from("user").select {
               filter { isIn("id", ids) }
            }.decodeList<User>()
        } catch (e: Exception) {
            mutableListOf()
        }
    }

    suspend fun getUsersLeft(ids: List<String>): List<User> {
        return try {
            supabase.from("user").select {
                filter {
                    if (ids.isNotEmpty()) {
                        and(negate = true) {
                            isIn("id", ids)
                        }
                    }
                }
            }.decodeList<User>()
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun updateUser(updatedUser: User){
        val userId = supabase.auth.currentUserOrNull()?.id ?: return

        supabase.from("user").update(updatedUser) {
            filter { 
                eq("id", userId) 
            }
        }
    }

    suspend fun deleteUser() {
        val userId = supabase.auth.currentUserOrNull()?.id ?: return

        supabase.from("user").delete { 
            filter { 
                eq("id", userId) 
            } 
        }
    }
}