package com.dawid.frontend.recipe.add.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AddCircle
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dawid.frontend.recipe.add.controller.InventoryItemDto
import com.dawid.frontend.recipe.add.controller.RecipeAddViewModel
import com.dawid.frontend.ui.theme.CustomFrontendTheme

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3Api::class)
@Composable
fun AddIngredientBottomSheet(
    viewModel: RecipeAddViewModel,
    onDismiss: () -> Unit,
    onConfirm: (Int, String, String, String) -> Unit // productId, name, amount, unit
) {
    val selectionState by viewModel.ingredientSelectionState.collectAsState()
    val product = selectionState.selectedProduct ?: return // Jeśli brak produktu, nie rysujemy

    // Lista dostępnych jednostek (możesz to przenieść do VM)
    val units = listOf("g", "kg", "ml", "l", "szt", "op")

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF1E221E), // Ciemny kolor tła z przykładu
        contentColor = Color.White,
        dragHandle = { BottomSheetDefaults.DragHandle(color = Color.White.copy(alpha = 0.2f)) }
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp), // Odstęp od dołu
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // --- NAGŁÓWEK (Zdjęcie i Nazwa) ---
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Wybrany produkt",
                        color = CustomFrontendTheme.colors.accent, // Zielony
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = product.name,
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        lineHeight = 32.sp
                    )
                }

                // Miniatura (opcjonalnie)
                // Jeśli masz ImageItemCard, użyj go tu. Tutaj placeholder:
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White.copy(alpha = 0.1f),
                    modifier = Modifier.size(56.dp)
                ) {
                    Icon(
                        Icons.Default.Inventory2,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.5f),
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            // --- ILOŚĆ (Stepper) ---
            Column {
                Text(
                    text = "Ilość",
                    color = Color.White.copy(alpha = 0.6f),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .background(Color.Black.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                        .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
                        .padding(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Przycisk MINUS
                    IconButton(
                        onClick = {
                            // Logika odejmowania (np. parsujemy string na int/double)
                            val current = selectionState.amount.toDoubleOrNull() ?: 0.0
                            if (current > 0) viewModel.updateSelectionAmount((current - 1).toString())
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.Transparent)
                    ) {
                        Icon(
                            Icons.Outlined.Remove,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.7f)
                        )
                    }

                    // Input (Środek)
                    BasicTextField(
                        value = selectionState.amount,
                        onValueChange = { viewModel.updateSelectionAmount(it) },
                        textStyle = LocalTextStyle.current.copy(
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        ),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        cursorBrush = SolidColor(CustomFrontendTheme.colors.accent),
                        modifier = Modifier.weight(1f)
                    )

                    // Przycisk PLUS
                    IconButton(
                        onClick = {
                            val current = selectionState.amount.toDoubleOrNull() ?: 0.0
                            viewModel.updateSelectionAmount((current + 1).toString())
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White.copy(alpha = 0.1f))
                    ) {
                        Icon(Icons.Outlined.Add, contentDescription = null, tint = Color.White)
                    }
                }
            }

            // --- JEDNOSTKA (Chips) ---
            Column {
                Text(
                    text = "Jednostka",
                    color = Color.White.copy(alpha = 0.6f),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState())
                ) {
                    units.forEach { unit ->
                        val isSelected = unit == selectionState.unit
                        val bgColor =
                            if (isSelected) CustomFrontendTheme.colors.accent else Color.Transparent
                        val contentColor = if (isSelected) Color.Black else Color.White
                        val borderColor =
                            if (isSelected) Color.Transparent else Color.White.copy(alpha = 0.1f)

                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .height(40.dp)
                                .widthIn(min = 60.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(bgColor)
                                .border(1.dp, borderColor, RoundedCornerShape(8.dp))
                                .clickable { viewModel.updateSelectionUnit(unit) }
                                .padding(horizontal = 16.dp)
                        ) {
                            Text(
                                text = unit,
                                color = contentColor,
                                fontSize = 14.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }
            }

            // --- PRZYCISKI AKCJI ---
            Row(
                modifier = Modifier.padding(top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Anuluj
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp)
                ) {
                    Text("Anuluj", fontWeight = FontWeight.Bold)
                }

                // Dodaj
                Button(
                    onClick = {
                        if (selectionState.amount.isNotBlank()) {
                            onConfirm(
                                product.id.toInt(),
                                product.name,
                                selectionState.amount,
                                selectionState.unit
                            )
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CustomFrontendTheme.colors.accent,
                        contentColor = Color.Black
                    ),
                    modifier = Modifier
                        .weight(2f)
                        .height(56.dp)
                ) {
                    Icon(
                        Icons.Outlined.AddCircle,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Dodaj składnik", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun IngredientItem(
    name: String,
    amount: String,
    unit: String, // Ten parametr teraz zostanie użyty
    onAmountChange: (String) -> Unit,
    onDelete: () -> Unit,
    itemBg: Color,
    textWhite: Color,
    textMuted: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(itemBg, RoundedCornerShape(8.dp))
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 1. Nazwa produktu
        Text(
            name,
            color = textWhite,
            modifier = Modifier
                .weight(1f)
                .padding(start = 8.dp),
            fontWeight = FontWeight.Medium
        )

        // 2. Pionowa linia
        Box(
            modifier = Modifier
                .width(1.dp)
                .height(24.dp)
                .background(textMuted.copy(alpha = 0.3f))
        )
        Spacer(Modifier.width(8.dp))

        // 3. Pole do wpisywania ilości
        TextField(
            value = amount,
            onValueChange = onAmountChange,
            placeholder = { Text("0", color = textMuted, textAlign = TextAlign.Center) },
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                focusedTextColor = textWhite,
                unfocusedTextColor = textWhite
            ),
            singleLine = true,
            // Wyrównanie tekstu do prawej, żeby "stykał się" z jednostką
            textStyle = LocalTextStyle.current.copy(textAlign = TextAlign.End, fontSize = 14.sp),
            modifier = Modifier
                .width(70.dp) // Zmniejszyłem nieco szerokość, żeby zmieściła się jednostka
                .height(48.dp)
        )

        // --- TU BYŁ BRAKUJĄCY ELEMENT ---
        // 4. Wyświetlanie jednostki (np. "kg", "szt")
        Text(
            text = unit,
            color = textMuted,
            fontSize = 14.sp,
            modifier = Modifier.padding(start = 4.dp, end = 4.dp)
        )
        // --------------------------------

        // 5. Przycisk usuwania
        IconButton(onClick = onDelete) {
            Icon(
                Icons.Outlined.Delete,
                contentDescription = "Usuń",
                tint = CustomFrontendTheme.colors.accent
            )
        }
    }
}

@Composable
fun SearchIngredientDialog(
    viewModel: RecipeAddViewModel,
    onDismiss: () -> Unit,
    onProductSelected: (InventoryItemDto) -> Unit
) {
    // Obserwujemy stany z ViewModelu
    val searchResults by viewModel.searchResults.collectAsState()
    val isSearching by viewModel.isSearching.collectAsState()

    // Lokalny stan pola tekstowego
    var queryText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = {
            viewModel.clearSearch() // Czyścimy wyniki przy zamknięciu
            onDismiss()
        },
        title = {
            Text(
                text = "Znajdź produkt",
                color = CustomFrontendTheme.colors.defaultText,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    // Ograniczamy wysokość, żeby na małych ekranach klawiatura nie zasłoniła wszystkiego
                    .heightIn(min = 300.dp, max = 500.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 1. POLE WYSZUKIWANIA
                OutlinedTextField(
                    value = queryText,
                    onValueChange = {
                        queryText = it
                        viewModel.searchProducts(it) // Wywołanie logiki debounce w VM
                    },
                    placeholder = { Text("Nazwa produktu lub magazyn...") },
                    leadingIcon = {
                        Icon(
                            Icons.Default.Search,
                            contentDescription = null,
                            tint = CustomFrontendTheme.colors.textSecondary
                        )
                    },
                    trailingIcon = {
                        if (queryText.isNotEmpty()) {
                            IconButton(onClick = {
                                queryText = ""
                                viewModel.searchProducts("") // Czyścimy szukanie
                            }) {
                                Icon(Icons.Default.Close, contentDescription = "Wyczyść")
                            }
                        }
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CustomFrontendTheme.colors.accent,
                        focusedTextColor = CustomFrontendTheme.colors.defaultText,
                        cursorColor = CustomFrontendTheme.colors.accent
                    )
                )

                HorizontalDivider(color = CustomFrontendTheme.colors.itemCard)

                // 2. LISTA WYNIKÓW / LOADING / BRAK WYNIKÓW
                Box(modifier = Modifier.fillMaxSize()) {
                    if (isSearching) {
                        // Kółko ładowania
                        CircularProgressIndicator(
                            modifier = Modifier.align(Alignment.Center),
                            color = CustomFrontendTheme.colors.accent
                        )
                    } else if (searchResults.isEmpty() && queryText.isNotEmpty()) {
                        // Brak wyników
                        Text(
                            text = "Nie znaleziono produktów",
                            color = CustomFrontendTheme.colors.textSecondary,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    } else if (searchResults.isEmpty()) {
                        // Stan początkowy
                        Text(
                            text = "Wpisz frazę aby wyszukać...",
                            color = CustomFrontendTheme.colors.textSecondary.copy(alpha = 0.5f),
                            modifier = Modifier.align(Alignment.Center),
                            fontSize = 12.sp
                        )
                    } else {
                        // Lista wyników
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(searchResults) { item ->
                                SearchItemRow(
                                    item = item,
                                    onClick = {
                                        // KLUCZOWE: Kliknięcie wybiera produkt i zamyka ten dialog
                                        onProductSelected(item)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {}, // Brak przycisku "OK", bo wybór następuje przez kliknięcie w listę
        dismissButton = {
            TextButton(onClick = {
                viewModel.clearSearch()
                onDismiss()
            }) {
                Text("Anuluj", color = CustomFrontendTheme.colors.defaultText)
            }
        },
        containerColor = CustomFrontendTheme.colors.background
    )
}

@Composable
fun SearchItemRow(
    item: InventoryItemDto,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Ikona / Miniatura
        Surface(
            shape = MaterialTheme.shapes.small,
            color = CustomFrontendTheme.colors.itemCard,
            modifier = Modifier.size(40.dp)
        ) {
            // Tutaj możesz dać ImageItemCard jeśli masz URL w DTO
            Icon(
                imageVector = Icons.Default.Inventory2,
                contentDescription = null,
                modifier = Modifier.padding(8.dp),
                tint = CustomFrontendTheme.colors.textSecondary
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.name,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = CustomFrontendTheme.colors.defaultText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${item.quantity} ${item.unit} | ${item.inventoryName}",
                style = MaterialTheme.typography.bodySmall,
                color = CustomFrontendTheme.colors.textSecondary,
                maxLines = 1
            )
        }
    }
}