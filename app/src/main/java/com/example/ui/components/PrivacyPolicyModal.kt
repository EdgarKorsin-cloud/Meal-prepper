package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.i18n.AppLanguage
import com.example.ui.theme.BrandCyan
import com.example.ui.theme.BrandMint
import com.example.ui.theme.BrandNavy
import com.example.ui.theme.BrandSand

@Composable
fun PrivacyPolicyModal(
    language: AppLanguage = AppLanguage.ES_LATAM,
    onDismiss: () -> Unit
) {
    val isEs = language == AppLanguage.ES_LATAM
    val scrollState = rememberScrollState()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = null,
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(scrollState)
                    .testTag("privacy_policy_modal")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(BrandCyan.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Security,
                            contentDescription = null,
                            tint = BrandNavy,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = if (isEs) "Política de Privacidad y Seguridad" else "Privacy Policy & Data Safety",
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = BrandNavy
                        )
                        Text(
                            text = if (isEs) "Cumplimiento Google Play • Versión 1.0" else "Google Play Compliance • Version 1.0",
                            fontSize = 11.sp,
                            color = Color.Gray
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                PolicySection(
                    title = if (isEs) "1. Almacenamiento y Privacidad" else "1. Data Storage & Privacy",
                    body = if (isEs) {
                        "MealPrepper guarda tus recetas, despensas, inventario y registros de nutrición de forma segura y local en tu dispositivo. Tu información alimentaria siempre permanece privada."
                    } else {
                        "MealPrepper stores your recipes, pantries, inventory logs, and nutrition records securely in an encrypted local database on your device. Your culinary and dietary records remain private."
                    }
                )

                PolicySection(
                    title = if (isEs) "2. Permiso de Cámara del Dispositivo" else "2. Device Camera Permission",
                    body = if (isEs) {
                        "El permiso de cámara se usa únicamente para capturar fotos de recetas, libros o listas de ingredientes y reconocer texto (OCR) en el dispositivo. Las imágenes no se comparten con terceros."
                    } else {
                        "The camera permission is used solely to capture photos of recipes, cookbooks, and ingredient lists for on-device ML Kit OCR and nutritional analysis. Images are processed directly and are never uploaded, sold, or shared with third parties."
                    }
                )

                PolicySection(
                    title = if (isEs) "3. Compras dentro de la App" else "3. In-App Purchases & Billing",
                    body = if (isEs) {
                        "La mejora opcional Sin Anuncios de por Vida ($8.99) se procesa de forma segura mediante Google Play Billing. MealPrepper no recopila ni guarda datos bancarios o tarjetas."
                    } else {
                        "The optional Ad-Free Lifetime upgrade ($8.99) is processed securely by Google Play Billing. MealPrepper does not collect or store credit card or financial information."
                    }
                )

                PolicySection(
                    title = if (isEs) "4. Exportación Médica y CareTaker" else "4. CareTaker & Medical Export",
                    body = if (isEs) {
                        "Los reportes nutricionales semanales para médicos o la app CareTaker se generan solo cuando tú los solicitas al tocar 'Enviar a CareTaker' o 'Exportar para Doctor'."
                    } else {
                        "Weekly nutritional reports exported for doctors or the CareTaker app are generated on-demand by the user. Transmission only occurs when you explicitly tap 'Transmit to CareTaker' or 'Export for Doctor'."
                    }
                )

                PolicySection(
                    title = if (isEs) "5. Cuenta y Eliminación de Datos" else "5. Account & Data Deletion",
                    body = if (isEs) {
                        "Conservas el control total de tus datos. Cerrar sesión, eliminar cocinas o borrar el almacenamiento elimina permanentemente la información asociada de tu dispositivo."
                    } else {
                        "You retain complete ownership of your data. Logging out, removing kitchens, or clearing app storage permanently removes all associated data from your device."
                    }
                )

                Spacer(modifier = Modifier.height(10.dp))

                Card(
                    colors = CardDefaults.cardColors(containerColor = BrandSand),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.VerifiedUser,
                            contentDescription = null,
                            tint = BrandNavy,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isEs) {
                                "Verificado con las políticas de seguridad de datos de Google Play Store."
                            } else {
                                "Verified compliant with Google Play Store Developer & Data Safety policies."
                            },
                            fontSize = 11.sp,
                            color = BrandNavy,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = BrandNavy),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(if (isEs) "Entendido" else "Understood", fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
private fun PolicySection(title: String, body: String) {
    Column(modifier = Modifier.padding(vertical = 6.dp)) {
        Text(
            text = title,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = BrandNavy
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = body,
            fontSize = 12.sp,
            color = Color.DarkGray,
            lineHeight = 16.sp
        )
    }
}
