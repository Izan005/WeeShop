package com.example.weeshop.ui.family

import android.graphics.drawable.AnimatedImageDrawable
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Group
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.weeshop.data.models.ListMembers
import com.example.weeshop.ui.components.loading.LoadingWheel
import com.example.weeshop.ui.family.EditFamilyScreen.familyIdArg
import com.example.weeshop.ui.navigation.NavDestinationRoute

object EditFamilyScreen : NavDestinationRoute {
    override val route = "edit_family"
    const val familyIdArg = "id_family"
    val routeWithArgs = "$route/{$familyIdArg}"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditFamilyScreen(
    familyId: Long,
    viewModel: EditFamilyViewModel = viewModel(),
    onBackNavigation: () -> Unit,
    onEditFamily: () -> Unit,
    onLeaveFamily: () -> Unit,
) {

    var addUsersExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(familyId) {
        viewModel.getCurrentFamily(familyId)
        viewModel.getFamilyMembers(familyId)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 80.dp)
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBackNavigation) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Volver atrás",
                        modifier = Modifier.size(24.dp)
                    )
                }
                Text(
                    text = "Editar Familia",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier.padding(start = 8.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // TextField para el nombre de la familia
            OutlinedTextField(
                value = viewModel.familyName,
                onValueChange = { viewModel.familyName = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                placeholder = {
                    Text(
                        "Nombre de la familia",
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                    )
                },
                leadingIcon = {
                    Icon(
                        Icons.Default.Group,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                    )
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

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = "Miembros (${viewModel.familyMembers.size})",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier.padding(horizontal = 24.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Column(modifier = Modifier.fillMaxSize()) {

                if (viewModel.isRefreshing){

                    LoadingWheel()

                } else {
                    AnimatedVisibility(
                        visible = viewModel.familyMembers.isNotEmpty() ,
                        enter = expandVertically(animationSpec = tween(500)) + fadeIn(animationSpec = tween(500)),
                        exit = shrinkVertically(animationSpec = tween(500)) + fadeOut(animationSpec = tween(500))
                    ) {
                        LazyColumn() {
                            items(viewModel.familyMembers, key = { it.id ?: it.name }) { user ->

                                Column {
                                    SelectedUserItem(user = user)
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


                AddUsers { addUsersExpanded = !addUsersExpanded }

                if (addUsersExpanded) {
                    AnimatedVisibility(
                        visible = addUsersExpanded,
                        enter = expandVertically(animationSpec = tween(500)) + fadeIn(animationSpec = tween(500)),
                        exit = shrinkVertically(animationSpec = tween(500)) + fadeOut(animationSpec = tween(500))
                    ) {

                        Spacer(modifier = Modifier.padding(top = 100.dp))
                        AddMemberBottomCard(onDismiss = { addUsersExpanded = false })
                    }
                }
                LeaveFamilyButton(viewModel, onLeaveFamily)
            }
        }

        if (viewModel.familyName.isNotEmpty()) {
            FloatingActionButton(
                onClick = { viewModel.editFamily(onSuccess = onEditFamily) },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Editar familia",
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}




@Composable
fun LeaveFamilyButton(
    viewModel: EditFamilyViewModel,
    onLeaveFamily: () -> Unit
) {

    var familyToLeave by remember { mutableStateOf<ListMembers?>(null) }

    OutlinedButton(
        onClick = { familyToLeave = viewModel.family },
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .height(56.dp),
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.error
        ),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = MaterialTheme.colorScheme.error
        )
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.ExitToApp,
            contentDescription = null,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.size(8.dp))
        Text(
            text = "Abandonar Familia",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold
            )
        )
    }

    familyToLeave?.let {
        AlertDialog(
            onDismissRequest = {
                familyToLeave = null
            },
            title = { Text("Abandonar Familia") },
            text = { Text("¿Estás seguro de querer abandonar la familia?") },
            confirmButton = {
                TextButton(
                    onClick = { viewModel.leaveCurrentFamily( { onLeaveFamily() }) }
                ) {
                    Text("Abandonar")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        familyToLeave = null
                    }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddMemberBottomCard(
    onDismiss: () -> Unit,
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        modifier = Modifier.fillMaxHeight(0.9f)
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(text = "Añadir usuarios", style = MaterialTheme.typography.titleLarge)

        }
    }
}




