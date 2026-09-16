package com.example.weeshop

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.navigation.compose.rememberNavController
import com.example.weeshop.data.supabase.SupabaseClient
import com.example.weeshop.ui.components.alerts.toast.CustomToast
import com.example.weeshop.ui.components.alerts.toast.InfoToast
import com.example.weeshop.ui.components.alerts.toast.LocalToastManager
import com.example.weeshop.ui.components.alerts.toast.ToastType
import com.example.weeshop.ui.navbar.BottomNavBar
import com.example.weeshop.ui.navigation.AppNavigator
import com.example.weeshop.ui.theme.WeeShopTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        SupabaseClient.init(applicationContext)
        setContent {
            WeeShopTheme {
                val toast = remember { InfoToast() }

                CompositionLocalProvider(LocalToastManager provides toast) {
                    val navController = rememberNavController()
                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        bottomBar = { BottomNavBar(navController) }
                    ) { innerPadding ->
                        Box(modifier = Modifier.fillMaxSize()) {
                            AppNavigator(
                                navController = navController,
                                modifier = Modifier.padding(innerPadding)
                            )
                            CustomToast(
                                toast = toast,
                                modifier = Modifier.padding(innerPadding)
                            )
                        }
                    }
                }
            }
        }
    }
}
