package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Kitchen
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.KitchenEntity
import com.example.data.model.UserEntity
import com.example.ui.theme.BrandBlueActive
import com.example.ui.theme.BrandCyan
import com.example.ui.theme.BrandMint
import com.example.ui.theme.BrandNavy
import com.example.ui.theme.BrandOrange

import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.AppStrings

@Composable
fun TopKitchenBar(
    currentUser: UserEntity,
    activeKitchen: KitchenEntity?,
    kitchens: List<KitchenEntity>,
    onSelectKitchen: (KitchenEntity) -> Unit,
    onAddKitchen: (String) -> Unit,
    onLogout: () -> Unit,
    onUpgradeClick: () -> Unit = {},
    language: AppLanguage = AppLanguage.ES_LATAM,
    onToggleLanguage: () -> Unit = {},
    onStartTourClick: () -> Unit = {}
) {
    val strings = AppStrings.get(language)
    var kitchenMenuExpanded by remember { mutableStateOf(false) }
    var showAddKitchenDialog by remember { mutableStateOf(false) }
    var newKitchenName by remember { mutableStateOf("") }
    var showLogoutConfirm by remember { mutableStateOf(false) }
    var showPrivacyModal by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(BrandNavy)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Kitchen Selector Pill
        Box {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.15f)),
                modifier = Modifier
                    .clickable { kitchenMenuExpanded = true }
                    .testTag("kitchen_selector_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Kitchen,
                        contentDescription = "Kitchen",
                        tint = BrandCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = activeKitchen?.name ?: if (language == AppLanguage.ES_LATAM) "Seleccionar Cocina" else "Select Kitchen",
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Default.ArrowDropDown,
                        contentDescription = "Dropdown",
                        tint = Color.White.copy(alpha = 0.8f),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            DropdownMenu(
                expanded = kitchenMenuExpanded,
                onDismissRequest = { kitchenMenuExpanded = false },
                modifier = Modifier.testTag("kitchen_dropdown_menu")
            ) {
                Text(
                    text = if (language == AppLanguage.ES_LATAM) "TUS COCINAS" else "YOUR KITCHENS",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Gray,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )

                kitchens.forEach { kitchen ->
                    val isSelected = kitchen.id == activeKitchen?.id
                    DropdownMenuItem(
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = kitchen.name,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) BrandNavy else Color.Black
                                )
                                if (isSelected) {
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "Selected",
                                        tint = BrandMint,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        },
                        onClick = {
                            onSelectKitchen(kitchen)
                            kitchenMenuExpanded = false
                        }
                    )
                }

                HorizontalDivider()

                DropdownMenuItem(
                    leadingIcon = {
                        Icon(Icons.Default.Add, contentDescription = null, tint = BrandNavy)
                    },
                    text = {
                        Text(strings.addKitchen, color = BrandNavy, fontWeight = FontWeight.SemiBold)
                    },
                    onClick = {
                        kitchenMenuExpanded = false
                        showAddKitchenDialog = true
                    }
                )

                HorizontalDivider()

                DropdownMenuItem(
                    leadingIcon = {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = BrandCyan, modifier = Modifier.size(18.dp))
                    },
                    text = {
                        Text(if (language == AppLanguage.ES_LATAM) "Guía de Funciones (Tour)" else "Feature Walkthrough Tour", color = BrandNavy, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    },
                    onClick = {
                        kitchenMenuExpanded = false
                        onStartTourClick()
                    }
                )

                HorizontalDivider()

                DropdownMenuItem(
                    leadingIcon = {
                        Icon(Icons.Default.Security, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(18.dp))
                    },
                    text = {
                        Text(strings.privacyPolicyTitle, color = Color.DarkGray, fontSize = 13.sp)
                    },
                    onClick = {
                        kitchenMenuExpanded = false
                        showPrivacyModal = true
                    }
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // Interactive Feature Tour Pill Button
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(BrandCyan.copy(alpha = 0.25f))
                .border(0.5.dp, BrandCyan.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                .clickable { onStartTourClick() }
                .padding(horizontal = 7.dp, vertical = 4.dp)
                .testTag("tour_button")
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = "Feature Tour",
                    tint = BrandCyan,
                    modifier = Modifier.size(11.dp)
                )
                Spacer(modifier = Modifier.width(3.dp))
                Text(
                    text = "Tour",
                    color = BrandCyan,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.width(6.dp))

        // Language Switcher Toggle Pill (ES 🇲🇽 / EN 🇺🇸)
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(Color.White.copy(alpha = 0.2f))
                .border(0.5.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                .clickable { onToggleLanguage() }
                .padding(horizontal = 7.dp, vertical = 4.dp)
                .testTag("language_toggle_button")
        ) {
            Text(
                text = if (language == AppLanguage.ES_LATAM) "🇲🇽 ES" else "🇺🇸 EN",
                color = Color.White,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        // Ad-Free PRO Status Badge or Upgrade Button
        if (currentUser.isPaidOwner) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(BrandCyan.copy(alpha = 0.25f))
                    .border(0.5.dp, BrandCyan, RoundedCornerShape(12.dp))
                    .padding(horizontal = 7.dp, vertical = 3.dp)
                    .testTag("pro_badge")
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "Ad-Free Pro",
                        tint = BrandCyan,
                        modifier = Modifier.size(11.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = if (language == AppLanguage.ES_LATAM) "PRO • SIN ANUNCIOS" else "PRO • NO ADS",
                        color = BrandCyan,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        } else {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(BrandOrange)
                    .clickable { onUpgradeClick() }
                    .padding(horizontal = 7.dp, vertical = 3.dp)
                    .testTag("topbar_upgrade_button"),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(11.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = if (language == AppLanguage.ES_LATAM) "$8.99 Sin Anuncios" else "$8.99 No Ads",
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        // User Avatar & Name
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(end = 4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(BrandCyan),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    tint = BrandNavy,
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = currentUser.username,
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1
            )
        }

        // Logout Button
        IconButton(
            onClick = { showLogoutConfirm = true },
            modifier = Modifier.testTag("logout_button")
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                contentDescription = strings.logout,
                tint = Color.White.copy(alpha = 0.85f)
            )
        }
    }

    // Add Kitchen Dialog
    if (showAddKitchenDialog) {
        AlertDialog(
            onDismissRequest = { showAddKitchenDialog = false },
            title = {
                Text(
                    text = if (language == AppLanguage.ES_LATAM) "Agregar Nueva Cocina o Despensa" else "Add Kitchen Location",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column {
                    Text(
                        text = if (language == AppLanguage.ES_LATAM)
                            "Cada cocina cuenta con su propio inventario independiente (ej. Cocina Principal, Refrigerador de Oficina, Despensa Familiar)."
                        else
                            "Each kitchen has its own separate inventory (e.g. Home Pantry, Office Fridge, Cabin).",
                        fontSize = 13.sp,
                        color = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = newKitchenName,
                        onValueChange = { newKitchenName = it },
                        label = { Text(if (language == AppLanguage.ES_LATAM) "Nombre de la Cocina" else "Kitchen Name") },
                        placeholder = { Text(if (language == AppLanguage.ES_LATAM) "Ej. Refrigerador Oficina" else "e.g., Office Mini-Fridge") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newKitchenName.isNotBlank()) {
                            onAddKitchen(newKitchenName.trim())
                            newKitchenName = ""
                            showAddKitchenDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (newKitchenName.isNotBlank()) BrandBlueActive else BrandNavy
                    )
                ) {
                    Text(strings.confirm)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddKitchenDialog = false }) {
                    Text(strings.cancel)
                }
            }
        )
    }

    // Logout Confirmation Dialog
    if (showLogoutConfirm) {
        AlertDialog(
            onDismissRequest = { showLogoutConfirm = false },
            title = { Text(strings.logout, fontWeight = FontWeight.Bold) },
            text = {
                Text(strings.logoutConfirm)
            },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutConfirm = false
                        onLogout()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandNavy)
                ) {
                    Text(strings.logout)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutConfirm = false }) {
                    Text(strings.cancel)
                }
            }
        )
    }

    // Privacy Policy Modal
    if (showPrivacyModal) {
        PrivacyPolicyModal(
            language = language,
            onDismiss = { showPrivacyModal = false }
        )
    }
}
