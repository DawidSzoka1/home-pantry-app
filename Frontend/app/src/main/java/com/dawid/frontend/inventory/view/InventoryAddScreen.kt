package com.dawid.frontend.inventory.view

import androidx.compose.runtime.Composable
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddReaction
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.dawid.frontend.Screen
import com.dawid.frontend.global.IconMapper
import com.dawid.frontend.global.views.addViews.AddBottomBar
import com.dawid.frontend.global.views.form.FormEffectHandler
import com.dawid.frontend.global.views.form.FormTextField
import com.dawid.frontend.global.views.screen.BaseScreen
import com.dawid.frontend.global.views.topBar.SimpleTopBar
import com.dawid.frontend.inventory.controller.InventoryAddViewModel
import com.dawid.frontend.inventory.controller.InventoryViewModel
import com.dawid.frontend.global.views.snackbar.SnackbarManager
import com.dawid.frontend.ui.theme.CustomFrontendTheme
import com.dawid.frontend.R
import androidx.compose.ui.res.stringResource


@Composable
fun InventoryAddScreen(
    navController: NavController,
    viewModel: InventoryAddViewModel,
) {
    val context = LocalContext.current
    viewModel.getString = { it -> context.getString(it) }
    val uiState by viewModel.state.collectAsState()
    var showIconPicker by remember { mutableStateOf(false) }
    val currentIconVector = IconMapper.getIconByName(uiState.iconName)
    if (showIconPicker) {
        IconPicker(
            availableIcons = IconMapper.availableIcons,
            onIconSelected = { viewModel.onIconChange(it) },
            onDismiss = { showIconPicker = false }
        )
    }
    val snackbarHostState = remember { SnackbarHostState() }
    val nameRequiredError = stringResource(R.string.name_required)
    val inventoryAddTitle = stringResource(R.string.inventory_add_title)
    FormEffectHandler(
        isSuccess = uiState.isSuccess,
        error = uiState.error,
        navController = navController,
        successRoute = Screen.Inventory.route,
        snackbarHostState = snackbarHostState,
        ignoreErrorMsg = nameRequiredError,
    )
    BaseScreen(
        navController = navController,
        content = { modifier ->
            Column(
                modifier
                    .padding(16.dp)
                    .fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {

                // Nazwa magazynu
                FormTextField(
                    value = uiState.name,
                    onValueChange = { viewModel.onNameChange(it) },
                    label = stringResource(R.string.warehouse_name),
                    placeholder = stringResource(R.string.warehouse_name_placeholder),
                    // Przekazujemy błąd tylko jeśli pole jest puste i mamy error w stanie
                    errorMessage = if (uiState.error != null && uiState.name.isBlank()) uiState.error else null
                )

                // Opis
                FormTextField(
                    value = uiState.description,
                    onValueChange = { viewModel.onDescriptionChange(it) },
                    label = stringResource(R.string.description_optional),
                    placeholder = stringResource(R.string.add_description),
                    singleLine = false,
                    minHeight = 144
                )

                // Ikona magazynu
                Row(
                    Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(CustomFrontendTheme.colors.defaultText.copy(alpha = 0.1f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.AddReaction,
                                contentDescription = null,
                                tint = CustomFrontendTheme.colors.accent,
                                modifier = Modifier.size(32.dp)
                            )
                        }

                        Text(stringResource(R.string.warehouse_icon), color = CustomFrontendTheme.colors.defaultText)
                    }

                    TextButton(onClick = { showIconPicker = true }) {
                        Text(
                            stringResource(R.string.select_icon),
                            color = CustomFrontendTheme.colors.accent,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Box(
                        Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White.copy(alpha = 0.1f)),
                        contentAlignment = Alignment.Center
                    ) {
                            Icon(
                                currentIconVector,
                                contentDescription = null,
                                tint = CustomFrontendTheme.colors.accent,
                                modifier = Modifier.size(32.dp)
                            )
                    }
                }
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier.align(Alignment.End),
                    snackbar = { data ->
                        Snackbar(
                            snackbarData = data,
                            containerColor = MaterialTheme.colorScheme.errorContainer,
                            contentColor = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                )
            }

        },
        topBar = { SimpleTopBar(navController = navController, title = inventoryAddTitle) },
        bottomBar = {
            AddBottomBar(title = if (uiState.isLoading) stringResource(R.string.saving) else stringResource(R.string.save_warehouse)) {
                viewModel.saveInventory {
                    SnackbarManager.showMessage(context.getString(R.string.warehouse_added_success))
                    navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.set("refresh_inventory", true)
                    navController.navigate(
                        Screen.Inventory.route
                    ) {
                        popUpTo(Screen.Inventory.route) { inclusive = true }
                    }
                }
            }
        }

    )

}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IconPicker(
    availableIcons: List<ImageVector>,
    onIconSelected: (ImageVector) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CustomFrontendTheme.colors.itemCard,
        contentColor = CustomFrontendTheme.colors.defaultText
    ) {
        Column(
            Modifier
                .padding(16.dp)
                .fillMaxWidth()
        ) {
            Text(stringResource(R.string.select_icon), fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Spacer(Modifier.height(16.dp))

            val columns = 4
            val rows = (availableIcons.size + columns - 1) / columns

            for (rowIndex in 0 until rows) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    for (colIndex in 0 until columns) {
                        val iconIndex = rowIndex * columns + colIndex
                        if (iconIndex < availableIcons.size) {
                            val icon = availableIcons[iconIndex]
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(CustomFrontendTheme.colors.defaultText.copy(alpha = 0.1f))
                                    .clickable {
                                        onIconSelected(icon)
                                        onDismiss()
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = CustomFrontendTheme.colors.accent,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                        } else {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}
