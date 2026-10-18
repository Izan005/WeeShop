package com.example.weeshop.desktop_widgets

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.lazy.LazyColumn
import androidx.glance.appwidget.lazy.items
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextDecoration
import androidx.glance.text.TextStyle
import com.example.weeshop.MainActivity

class WidgetEngine : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val prefs = WidgetPreferences(context)
        val isEnabled = prefs.isWidgetEnabled()
        val shoppingListName = prefs.getShoppingListName()

        provideContent {
            GlanceTheme {
                if (isEnabled) ShoppingListWidget(
                    shoppingListName = shoppingListName
                )
            }
        }
    }

    @Composable
    fun ShoppingListWidget(
        shoppingListName: String,
    ) {


        val sampleItems = listOf(
            WidgetItem("Leche desnatada", "2x • 1.80€", isBought = true),
            WidgetItem("Pan de molde", "1x • 1.25€", isBought = false),
            WidgetItem("Manzanas Fuji", "1kg • 2.10€", isBought = false),
            WidgetItem("Café molido", "1x • 3.40€", isBought = true),
            WidgetItem("Aceite de oliva", "1L • 6.90€", isBought = false)
        )

        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(GlanceTheme.colors.surface)
                .cornerRadius(16.dp)
                .padding(10.dp)
        ) {
            // Título de la lista
            Text(
                text = shoppingListName,
                style = TextStyle(
                    color = GlanceTheme.colors.onSurface,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                ),
                modifier = GlanceModifier.fillMaxWidth()
            )

            Spacer(modifier = GlanceModifier.height(6.dp))

            // Lista de productos
            LazyColumn(
                modifier = GlanceModifier.fillMaxWidth().defaultWeight()
            ) {
                items(sampleItems) { item ->
                    WidgetProductRow(item = item)
                }
            }

            Spacer(modifier = GlanceModifier.height(6.dp))

            // Barra de Total Estimado + Botón Abrir App
            Row(
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .background(GlanceTheme.colors.primaryContainer)
                    .cornerRadius(10.dp)
                    .padding(horizontal = 10.dp, vertical = 6.dp)
                    .clickable(actionStartActivity<MainActivity>()),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Total: 15.45 €",
                    style = TextStyle(
                        color = GlanceTheme.colors.onPrimaryContainer,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = GlanceModifier.defaultWeight()
                )

                Text(
                    text = "Abrir app ›",
                    style = TextStyle(
                        color = GlanceTheme.colors.primary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }
    }

    @Composable
    private fun WidgetProductRow(item: WidgetItem) {
        Row(
            modifier = GlanceModifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                provider = ImageProvider(
                    if (item.isBought) android.R.drawable.checkbox_on_background
                    else android.R.drawable.checkbox_off_background
                ),
                contentDescription = null,
                modifier = GlanceModifier.size(16.dp)
            )

            Spacer(modifier = GlanceModifier.width(8.dp))

            Text(
                text = item.name,
                style = TextStyle(
                    color = if (item.isBought) GlanceTheme.colors.onSurfaceVariant else GlanceTheme.colors.onSurface,
                    fontSize = 12.sp,
                    fontWeight = if (item.isBought) FontWeight.Normal else FontWeight.Medium,
                    textDecoration = if (item.isBought) TextDecoration.LineThrough else TextDecoration.None
                ),
                modifier = GlanceModifier.defaultWeight()
            )

            Spacer(modifier = GlanceModifier.width(4.dp))

            Text(
                text = item.subtitle,
                style = TextStyle(
                    color = GlanceTheme.colors.onSurfaceVariant,
                    fontSize = 10.sp
                )
            )
        }
    }

    private data class WidgetItem(
        val name: String,
        val subtitle: String,
        val isBought: Boolean
    )
}
