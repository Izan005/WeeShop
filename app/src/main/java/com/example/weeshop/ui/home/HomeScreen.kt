package com.example.weeshop.ui.home


import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.weeshop.ui.navigation.NavDestinationRoute


object HomeScreen : NavDestinationRoute {
    override val route = "home"
}

@Composable
fun HomeScreen(
    viewModel: HomeViewModel = viewModel(),
    onLogOut: () -> Unit,
) {

    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.Start
    ) {
        Text(
            text = viewModel.email ?: "Error en email: NULL"
        )

        Text(
            text = viewModel.userName ?: "Error en user: NULL"
        )

        Button(onClick = { viewModel.logOut(onLogOut) }) {
            Text("Cerrar Sesión")
        }
    }

}

@Composable
fun ShoppingList(
    viewModel: HomeViewModel,
){
    // TODO: Hacer item de lista de la compra basado en la screenshot tomada. Retomar cuando el apartado
    // familia esté hecho

}