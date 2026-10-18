package com.example.weeshop.ui.home


import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Store
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.weeshop.data.models.ShoppingListModel
import com.example.weeshop.ui.navigation.NavDestinationRoute
import kotlinx.coroutines.delay


object HomeScreen : NavDestinationRoute {
    override val route = "home"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel = viewModel(),
    onCreateShoppingList: () -> Unit,
    onEditShoppingList: (Long) -> Unit,
    onNavigateToFamily: () -> Unit,
    onNavigateToProducts: () -> Unit,
    onLogOut: () -> Unit,
) {

    LaunchedEffect(viewModel.shoppingListFilter) {
        if (viewModel.shoppingListFilter.isBlank()) {
            viewModel.getMyShoppingLists()
        } else {
            delay(500)
            viewModel.getMyShoppingLists()
        }
    }


    Box() {
        Column(

            modifier = Modifier.fillMaxSize()
                /*
                .pointerInput(Unit) {
                    detectHorizontalDragGestures { change, dragAmount ->
                        change.consume()
                        if (dragAmount > 0) {
                            onNavigateToFamily()
                        } else {
                            onNavigateToProducts()
                        }
                    }
                }*/
        ) {

            if (viewModel.shoppingLists.isNotEmpty() || viewModel.shoppingListFilter.isNotBlank()) {

                OutlinedTextField(
                    value = viewModel.shoppingListFilter,
                    onValueChange = { viewModel.shoppingListFilter = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    placeholder = {
                        Text(
                            "Buscar listas...",
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                        )
                    },
                    leadingIcon = {
                        Icon(
                            Icons.Default.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 1f)
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(
                            alpha = 0.2f
                        ),
                        focusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f),
                        cursorColor = MaterialTheme.colorScheme.primary
                    )
                )
            }

            PullToRefreshBox(
                isRefreshing = viewModel.isRefreshing,
                onRefresh = { viewModel.getMyShoppingLists() },
                modifier = Modifier.fillMaxSize()
            ) {

                if (viewModel.shoppingLists.isEmpty() && !viewModel.isRefreshing) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        EmptyShoppingLists { onCreateShoppingList() }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp)
                    ) {

                        items(viewModel.shoppingLists, key = { it.id }) { shoppingList ->
                            ShoppingList(
                                shoppingList = shoppingList,
                                onEditShoppingList = { onEditShoppingList(shoppingList.id) },
                                viewModel = viewModel
                            )
                        }
                    }
                }
            }
        }


        if (viewModel.shoppingLists.isNotEmpty()) {
            ExtendedFloatingActionButton(
                onClick = { onCreateShoppingList() },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 32.dp),
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                shape = RoundedCornerShape(24.dp),
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Nueva lista", fontWeight = FontWeight.Bold) }
            )
        }

    }
}

/**
 * Data class to get a custom color to a shopping list with the id TODO: Refactor to a single file
 */
private data class ListThemeAccent(
    val primary: Color,
    val container: Color,
    val icon: ImageVector
)

private fun getListThemeAccent(list: ShoppingListModel): ListThemeAccent {
    val themes = listOf(
        ListThemeAccent(Color(0xFF6750A4), Color(0xFFF3EDF7), Icons.Default.ShoppingBag),
        ListThemeAccent(Color(0xFF006874), Color(0xFFE0F7FA), Icons.Default.ShoppingCart),
        ListThemeAccent(Color(0xFF984061), Color(0xFFFCE4EC), Icons.Default.Checklist),
        ListThemeAccent(Color(0xFF386A20), Color(0xFFE8F5E9), Icons.Default.Store),
        ListThemeAccent(Color(0xFF8B5000), Color(0xFFFFF3E0), Icons.Default.ShoppingBag),
        ListThemeAccent(Color(0xFF00639A), Color(0xFFE1F5FE), Icons.Default.ShoppingCart),
        ListThemeAccent(Color(0xFF6B5800), Color(0xFFFFFDE7), Icons.Default.Checklist),
        ListThemeAccent(Color(0xFF7D5260), Color(0xFFF3E5F5), Icons.Default.Store)
    )
    val index = kotlin.math.abs(list.name.hashCode() + list.id.toInt()) % themes.size
    return themes[index]
}

@Composable
fun ShoppingList(
    shoppingList: ShoppingListModel,
    onEditShoppingList: (Long) -> Unit,
    viewModel: HomeViewModel,
) {
    val accent = remember(shoppingList.id, shoppingList.name) {
        getListThemeAccent(shoppingList)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(150.dp)
            .padding(vertical = 8.dp, horizontal = 16.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = androidx.compose.ui.graphics.SolidColor(MaterialTheme.colorScheme.outline.copy(alpha = 0.12f))
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        onClick = { onEditShoppingList(shoppingList.id) }
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Accent bar on the left edge
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(6.dp)
                    .background(accent.primary)
            )

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 18.dp, end = 16.dp, top = 16.dp, bottom = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Unique Icon Avatar
                Surface(
                    modifier = Modifier.size(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = accent.container
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = accent.icon,
                            contentDescription = null,
                            tint = accent.primary,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = shoppingList.name,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.15.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            color = accent.primary.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "12 ítems",
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = accent.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Group,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                            )
                            Text(
                                text = "Familia ${shoppingList.family}",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                                    fontWeight = FontWeight.Medium
                                )
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Action button with list accent color
                Surface(
                    modifier = Modifier.size(36.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = accent.primary
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Abrir lista",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyShoppingLists(
    onCreateList: () -> Unit
){
    val backgroundColor = MaterialTheme.colorScheme.surface
    val contentColor = MaterialTheme.colorScheme.onSurfaceVariant

    Box(
        modifier = Modifier
            .size(width = 200.dp, height = 240.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(backgroundColor)
            .border(
                width = 1.dp,
                color = contentColor.copy(alpha = 0.4f),
                shape = RoundedCornerShape(24.dp)
            )
            .clickable { onCreateList() }
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.AddCircleOutline,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(56.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Crear\nlista",
                textAlign = TextAlign.Center,
                color = contentColor,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 0.5.sp,
                    lineHeight = 20.sp
                )
            )
        }
    }
}
