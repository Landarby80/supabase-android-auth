package com.example.supabase.data

import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.compose.auth.ComposeAuth
import io.github.jan.supabase.compose.auth.googleNativeLogin

object SupabaseModule {
    val client = createSupabaseClient(
        supabaseUrl = "https://tfozffyhswhhpozapnvw.supabase.co",
        supabaseKey = "sb_publishable_kQ7Cfsn7U1B0DBUwflpaKA_Byvmwil3",
    ) {
        install(Auth)
        install(ComposeAuth) {
            googleNativeLogin(
                serverClientId = "75230136613-pak7558b14oq0i9s4qj72kuupvtm1hcj.apps.googleusercontent.com",
            )
        }
    }
}