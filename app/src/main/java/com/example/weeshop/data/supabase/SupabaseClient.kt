package com.example.weeshop.data.supabase

import android.content.Context
import io.github.jan.supabase.SupabaseClient as JanSupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.realtime.Realtime
import java.util.Properties

object SupabaseClient {
    private var client: JanSupabaseClient? = null

    val supabase: JanSupabaseClient
        get() = client ?: throw IllegalStateException(
            "SupabaseClient no ha sido inicializado. Debes llamar a SupabaseClient.init(context) antes de usarlo."
        )

    /**
     * Inicializa el cliente de Supabase cargando las credenciales desde la carpeta Assets.
     */
    fun init(context: Context) {
        if (client != null) return // Si ya está inicializado, no hace nada

        val credentials = readProperties(context)

        client = createSupabaseClient(
            supabaseUrl = credentials.first,
            supabaseKey = credentials.second
        ) {
            install(Postgrest)
            install(Auth)
            install(Realtime)
        }
    }
}

private fun readProperties(context: Context): Pair<String, String> {
    val props = Properties()
    val file = "supabase.properties"

    try {
        // La forma correcta de abrir un archivo dentro de la carpeta 'assets'
        context.assets.open(file).use { input ->
            props.load(input)
        }
    } catch (e: Exception) {
        e.printStackTrace()
    }

    val url = props.getProperty("SUPABASE_URL") ?: ""
    val key = props.getProperty("SUPABASE_KEY") ?: ""

    return Pair(url, key)
}