package com.example.weeshop.ui.family

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItemDefaults.contentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.weeshop.data.models.User
import com.example.weeshop.ui.components.avatars.SimpleAvatar
import com.example.weeshop.ui.navigation.NavDestinationRoute
import kotlinx.coroutines.delay

object CreateFamilyScreen : NavDestinationRoute {
    override var route = "create_family"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateFamilyScreen(
    viewModel: FamilyViewModel,
    onNavigateToNaming: () -> Unit,
    onBackNavigation: () -> Unit,
){
    LaunchedEffect(viewModel.userFilter) {
        if (viewModel.userFilter.isBlank()) {
            viewModel.getAllUsers()
        } else {
            delay(500)
            viewModel.getAllUsers()
        }
    }
    
    Box() {
        Column(modifier = Modifier.fillMaxSize()) {

            OutlinedTextField(
                value = viewModel.userFilter,
                onValueChange = { viewModel.userFilter = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                placeholder = {
                    Text(
                        "Buscar usuarios...",
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                    )
                },
                leadingIcon = {
                    IconButton(
                        onClick = { onBackNavigation() }
                    ) {
                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 1f))
                    }

                },
                singleLine = true,
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f),
                    focusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f),
                    cursorColor = MaterialTheme.colorScheme.primary
                )
            )


            AnimatedVisibility(
                visible = viewModel.usersSelected.isNotEmpty(),
                enter = expandVertically(animationSpec = tween(500)) + fadeIn(animationSpec = tween(500)),
                exit = shrinkVertically(animationSpec = tween(500)) + fadeOut(animationSpec = tween(500))
            ) {

                Text(
                    text = "Usuarios a añadir:",
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = contentColor
                    ),
                    fontSize = 15.sp,
                    modifier = Modifier.padding(start = 10.dp)
                )

                LazyRow(
                    modifier = Modifier.padding(top = 20.dp, bottom = 20.dp, start = 10.dp),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 16.dp)
                ) {
                    items(items = viewModel.usersSelected, key = { it.id ?: it.name }) { user ->
                        UserInList(user) {
                            viewModel.usersSelected.remove(user)
                        }
                    }
                }
            }


            PullToRefreshBox(
                isRefreshing = viewModel.isRefreshing,
                onRefresh = { viewModel.getAllUsers() },
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.TopStart
            ) {

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 16.dp),
                ) {
                    items(viewModel.userList, key = { it.id ?: it.name }) { user ->

                        Column {
                            UserComposable(
                                user = user,
                                viewModel = viewModel
                            )
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 24.dp),
                                thickness = 0.5.dp,
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                            )
                        }

                    }
                }
            }
        }

        if (viewModel.usersSelected.isNotEmpty()) {
            FloatingActionButton(
                onClick = { onNavigateToNaming() },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowForward,
                    contentDescription = "Añadir producto",
                    modifier = Modifier.size(24.dp)
                )
            }
        }

    }
}


@Composable
fun UserComposable(
    user: User,
    viewModel: FamilyViewModel,
) {

    val primaryColor = MaterialTheme.colorScheme.primary

    val isPressed by remember {
        derivedStateOf { viewModel.usersSelected.contains(user) }
    }

    val backgroundColor = if (isPressed) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surface
    }

    val contentColor = if (isPressed) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurface
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp, horizontal = 8.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(backgroundColor)
            .clickable {
                viewModel.toggleUserSelection(user)
            }
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween

    ) {

        Column(

        ) {
            Text(
                text = user.name,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = contentColor
                ),
                fontSize = 15.sp
            )
            user.email?.let { email ->
                Text(
                    text = email,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = contentColor.copy(alpha = 0.6f),
                        fontSize = 12.sp
                    )
                )
            }
        }

        // Custom Round Checkbox
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(if (isPressed) MaterialTheme.colorScheme.primary else Color.Transparent)
                .border(
                    width = 2.dp,
                    color = if (isPressed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                    shape = CircleShape
                ),
            contentAlignment = androidx.compose.ui.Alignment.Center
        ) {
            if (isPressed) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.onPrimary
                )
            }
        }

    }

}

@Composable
fun UserInList(
    user: User,
    onClick: () -> Unit
) {
    AssistChip(
        onClick = onClick,
        label = { Text(user.name, fontSize = 12.sp) },
        trailingIcon = {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Eliminar",
                modifier = Modifier.size(16.dp)
            )
        },
        colors = AssistChipDefaults.assistChipColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
            labelColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ),
        border = null,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.padding(horizontal = 4.dp)
    )
}