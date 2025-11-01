package com.dawid.frontend.global.views.addViews

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddAPhoto
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.dawid.frontend.global.permission.PermissionDataStore
import com.dawid.frontend.global.permission.PermissionManager
import com.dawid.frontend.ui.theme.CustomFrontendTheme

@Composable
fun AddImage(imageUri: Uri?, permissionDataStore: PermissionDataStore, updateImage: (Uri) -> Unit) {
    val context = LocalContext.current
    val permissionGranted by permissionDataStore.imagePermissionGranted.collectAsState(initial = false)

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let { updateImage(it) }
    }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                2.dp,
                CustomFrontendTheme.colors.accent,
                RoundedCornerShape(12.dp)
            )
            .padding(vertical = 40.dp, horizontal = 24.dp)
    ) {
        Text(
            "Dodaj zdjęcie przepisu",
            color = CustomFrontendTheme.colors.defaultText,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            textAlign = TextAlign.Center
        )
        Text(
            "Kliknij, aby przesłać lub zrobić zdjęcie",
            color = CustomFrontendTheme.colors.textSecondary,
            fontSize = 13.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
        )
        if (imageUri != null) {
            AsyncImage(
                model = imageUri,
                contentDescription = "Podgląd zdjęcia",
                modifier = Modifier
                    .size(180.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .border(
                        2.dp,
                        CustomFrontendTheme.colors.accent.copy(alpha = 0.5f),
                        RoundedCornerShape(12.dp)
                    ),
                contentScale = ContentScale.Crop
            )

            Text(
                "Kliknij przycisk, aby zmienić zdjęcie",
                color = CustomFrontendTheme.colors.textSecondary,
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 8.dp)
            )

            Spacer(Modifier.height(20.dp))
        }
        Button(
            onClick = {
                if (permissionGranted && PermissionManager.hasImagePermission(
                        context
                    )
                ) {
                    imagePicker.launch("image/*")
                } else {
                    Toast.makeText(
                        context,
                        "Brak uprawnień do zdjęć",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = CustomFrontendTheme.colors.itemCard),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.height(40.dp)
        ) {
            Icon(
                Icons.Outlined.AddAPhoto,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = CustomFrontendTheme.colors.defaultText
            )
            Spacer(Modifier.width(6.dp))
            Text(
                "Dodaj zdjęcie",
                color = CustomFrontendTheme.colors.defaultText,
                fontWeight = FontWeight.Bold
            )
        }
    }
}