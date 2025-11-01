package com.dawid.frontend.inventoryItem.add.view


import android.Manifest
import android.app.DatePickerDialog
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.dawid.frontend.global.permission.PermissionDataStore
import com.dawid.frontend.global.views.addViews.AddImage
import com.dawid.frontend.global.views.addViews.CustomTextField
import com.dawid.frontend.global.views.screen.BaseScreen
import com.dawid.frontend.global.views.topBar.SimpleTopBar
import com.dawid.frontend.ui.theme.CustomFrontendTheme
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InventoryItemAddScreen(
    navController: NavController,
    permissionDataStore: PermissionDataStore
) {
    val context = LocalContext.current

    var imageUri by remember { mutableStateOf<Uri?>(null) }
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") }
    var protein by remember { mutableStateOf("") }
    var carbs by remember { mutableStateOf("") }
    var fats by remember { mutableStateOf("") }
    var expiryDate by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var unit by remember { mutableStateOf("szt") }
    var warehouse by remember { mutableStateOf("") }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (!granted) {
            Toast.makeText(context, "Brak uprawnień do zdjęć", Toast.LENGTH_SHORT).show()
        }
    }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        imageUri = uri
    }
    BaseScreen(
        navController = navController,
        primaryScreenName = "Item add",
        topTitle = "Item add",
        content = { modifier ->
            LazyColumn(
                modifier = modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                item {
                    AddImage(
                        null,
                        permissionDataStore
                    ) { uri ->
//                        recipeAddViewModel.updateImage(uri)
                    }
                }

                item {
                    CustomTextField(
                        value = name,
                        onValueChange = { name = it },
                        modifier = Modifier.fillMaxWidth(),
                        title = "Nazwa produktu",
                        placeholder = "Wprowadż nazwę produktu",
                    )
                }
                item {
                    CustomTextField(
                        value = description,
                        onValueChange = { description = it },
                        modifier = Modifier.fillMaxWidth(),
                        title = "Opis",
                        placeholder = "Wprowadż opis produktu",
                        singleLine = false,

                        )
                }

                item {
                    Text(
                        "Makroskładniki (na 100g)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )


                    MacroField("Białko", protein) { protein = it }
                    MacroField("Węgle", carbs) { carbs = it }
                    MacroField("Tłuszcze", fats) { fats = it }

                }
                item {
                    val calendar = Calendar.getInstance()
                    val datePicker = DatePickerDialog(
                        context,
                        { _, year, month, day ->
                            expiryDate = "$day.${month + 1}.$year"
                        },
                        calendar.get(Calendar.YEAR),
                        calendar.get(Calendar.MONTH),
                        calendar.get(Calendar.DAY_OF_MONTH)
                    )
                    Text(
                        text = "Termin ważności",
                        color = CustomFrontendTheme.colors.defaultText,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = expiryDate,
                        onValueChange = {},
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { datePicker.show() },
                        enabled = false,
                        trailingIcon = {
                            Icon(Icons.Outlined.CalendarToday, contentDescription = null)
                        }
                    )
                }

                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = amount,
                            onValueChange = { amount = it },
                            modifier = Modifier.weight(2f),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                        )
                        OutlinedTextField(
                            value = unit,
                            onValueChange = { unit = it },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                item {
                    CustomTextField(
                        value = warehouse,
                        onValueChange = { warehouse = it },
                        title = "Magazyn docelowy",
                        placeholder = "Wybierz magazyn",
                        modifier = Modifier
                    )
                }
            }

        },
        topBar = { SimpleTopBar(navController = navController, title = "Item add") },
    )
}

@Composable
fun MacroField(label: String, value: String, onValueChange: (String) -> Unit) {
    CustomTextField(
        value = value,
        onValueChange = onValueChange,
//        label = { Text(label) },
        title = label,
        placeholder = "Podaj ${label}",
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
    )
}
