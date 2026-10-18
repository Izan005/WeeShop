package com.example.weeshop.ui.components.alerts.toast

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.staticCompositionLocalOf
import co.touchlab.kermit.Message
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch


enum class ToastType(val containerColor: Color, val contentColor: Color) {
    SUCCESS(Color(0xFF4CAF50).copy(alpha = 0.5f), Color.White),
    ERROR(Color(0xFFF44336).copy(alpha = 0.5f), Color.White),
    INFO(Color(0xCC323232).copy(alpha = 0.8f), Color.White)
}


data class InfoToastState(
    val message: String = "",
    val visible: Boolean = false,
    val duration: Long = 2000L,
    val type: ToastType = ToastType.INFO,
)

class InfoToast {
    var state by mutableStateOf(InfoToastState())
        private set

    private var job: Job? = null

    fun show(message: String, scope: CoroutineScope, duration: Long = 2000L, type: ToastType = ToastType.INFO) {
        job?.cancel()
        state = InfoToastState(message, true, duration, type)
        job = scope.launch {
            delay(duration)
            state = state.copy(visible = false)
        }
    }
}


val LocalToastManager = staticCompositionLocalOf<InfoToast> {
    error("No hay toast")
}

@Composable
fun CustomToast(toast: InfoToast, modifier: Modifier = Modifier) {
    val state = toast.state


    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.BottomCenter
    ) {
        AnimatedVisibility(
            visible = state.visible,
            enter = fadeIn() + slideInVertically { it },
            exit = fadeOut() + slideOutVertically { it },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 64.dp)
        ) {
            Box(
                modifier = Modifier
                    .padding(horizontal = 24.dp)
                    .background(state.type.containerColor, RoundedCornerShape(24.dp))
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = state.message,
                    color = state.type.contentColor,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}