package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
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
import com.example.ui.i18n.AppLanguage
import com.example.ui.theme.BrandCyan
import com.example.ui.theme.BrandMint
import com.example.ui.theme.BrandNavy
import com.example.ui.theme.BrandOrange
import com.example.ui.theme.BrandSand

@Composable
fun MarginAdBanner(
    modifier: Modifier = Modifier,
    language: AppLanguage = AppLanguage.ES_LATAM,
    adText: String? = null,
    sponsorName: String? = null,
    onClick: () -> Unit = {},
    onUpgradeClick: () -> Unit = {}
) {
    val isEs = language == AppLanguage.ES_LATAM
    val effectiveAdText = adText ?: if (isEs) "Ofertas en Despensa y Comida Fresca • Toca aquí" else "Fresh Grocery & Meal Prep Deals • Tap to explore"
    val effectiveSponsor = sponsorName ?: if (isEs) "Socio Patrocinado" else "Sponsored Partner"
    var isDismissed by remember { mutableStateOf(false) }

    if (isDismissed) return

    // Standard mobile banner container: 52.dp height
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.White)
            .border(width = 0.5.dp, color = Color(0xFFE2E8F0))
            .padding(horizontal = 10.dp, vertical = 4.dp)
            .testTag("margin_ad_banner"),
        contentAlignment = Alignment.Center
    ) {
        Card(
            shape = RoundedCornerShape(8.dp),
            colors = CardDefaults.cardColors(containerColor = BrandSand),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp)
                .clickable { onClick() }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(BrandNavy)
                        .padding(horizontal = 5.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = if (isEs) "PUB" else "AD",
                        color = BrandCyan,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.width(6.dp))

                Icon(
                    imageVector = Icons.Default.LocalOffer,
                    contentDescription = null,
                    tint = BrandNavy,
                    modifier = Modifier.size(16.dp)
                )

                Spacer(modifier = Modifier.width(6.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = effectiveAdText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = BrandNavy,
                        maxLines = 1
                    )
                    Text(
                        text = effectiveSponsor,
                        fontSize = 9.sp,
                        color = Color.Gray,
                        maxLines = 1
                    )
                }

                Spacer(modifier = Modifier.width(6.dp))

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(BrandOrange)
                        .clickable { onUpgradeClick() }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                        .testTag("banner_remove_ads_button"),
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
                            text = if (isEs) "Sin Ads $8.99" else "No Ads $8.99",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AdFreeUpgradeDialog(
    currentUsernameOrEmail: String = "",
    language: AppLanguage = AppLanguage.ES_LATAM,
    onDismiss: () -> Unit,
    onConfirmPurchase: () -> Unit,
    onVerifyOwnership: (String) -> Unit,
    onRestorePurchases: (() -> Unit)? = null,
    onViewPrivacyPolicy: (() -> Unit)? = null
) {
    val isEs = language == AppLanguage.ES_LATAM
    var showVerifySection by remember { mutableStateOf(false) }
    var verifyInput by remember { mutableStateOf(currentUsernameOrEmail) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = null,
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ad_free_upgrade_dialog"),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(BrandCyan.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = if (isEs) "Sin Anuncios" else "Ad-Free",
                        tint = BrandNavy,
                        modifier = Modifier.size(28.dp)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = if (isEs) "Actualizar a Sin Anuncios" else "Upgrade to Ad-Free",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = BrandNavy
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "$8.99",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = BrandOrange
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isEs) "pago único" else "one-time payment",
                        fontSize = 13.sp,
                        color = Color.Gray,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                }

                Text(
                    text = if (isEs) "Acceso de por vida • Sin anuncios nunca más" else "Lifetime access • Never see ads again",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = BrandNavy.copy(alpha = 0.8f)
                )

                Spacer(modifier = Modifier.height(14.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(BrandSand)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BenefitRow(text = if (isEs) "Cero anuncios ni interrupciones en toda la app" else "Zero ads or interruptions anywhere in the app")
                    BenefitRow(text = if (isEs) "Insignia de Propietario PRO en tu perfil" else "Verified Paid Owner badge in your kitchen profile")
                    BenefitRow(text = if (isEs) "Escaneo, recetas y despensa sin interrupciones" else "Uninterrupted cooking, timers & pantry management")
                    BenefitRow(text = if (isEs) "Válido para siempre en todas tus cocinas" else "Valid forever across all your kitchens")
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = onConfirmPurchase,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("upgrade_ad_free_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandOrange),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Verified,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isEs) "Actualizar Ahora por $8.99" else "Upgrade Now for $8.99",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (!showVerifySection) {
                    TextButton(
                        onClick = { showVerifySection = true },
                        modifier = Modifier.testTag("toggle_verify_ownership_button")
                    ) {
                        Text(
                            text = if (isEs) "¿Ya lo compraste? Verificar Propietario" else "Already purchased? Verify Paid Ownership",
                            fontSize = 12.sp,
                            color = BrandNavy,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .border(1.dp, BrandCyan, RoundedCornerShape(8.dp))
                            .padding(10.dp)
                    ) {
                        Text(
                            text = if (isEs) "Verificar Cuenta PRO" else "Verify Paid Owner Account",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = BrandNavy
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (isEs) "Ingresa tu correo de propietario (ej. Cuellar171@gmail.com) o código:" else "Enter your owner email (e.g. Cuellar171@gmail.com) or verification code:",
                            fontSize = 11.sp,
                            color = Color.Gray
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = verifyInput,
                            onValueChange = { verifyInput = it },
                            placeholder = { Text("Cuellar171@gmail.com", fontSize = 12.sp) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("verify_owner_input"),
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = { onVerifyOwnership(verifyInput) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("verify_ownership_confirm_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = BrandNavy),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = if (isEs) "Verificar y Quitar Anuncios" else "Verify & Activate No-Ads",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (onRestorePurchases != null) {
                        TextButton(
                            onClick = onRestorePurchases,
                            modifier = Modifier.testTag("restore_purchases_button")
                        ) {
                            Text(
                                text = if (isEs) "Restaurar Compras" else "Restore Purchases",
                                fontSize = 11.sp,
                                color = BrandNavy,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    if (onViewPrivacyPolicy != null) {
                        TextButton(
                            onClick = onViewPrivacyPolicy,
                            modifier = Modifier.testTag("view_privacy_policy_button")
                        ) {
                            Text(
                                text = if (isEs) "Privacidad y Términos" else "Privacy & Terms",
                                fontSize = 11.sp,
                                color = Color.Gray
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("dismiss_upgrade_dialog_button")
            ) {
                Text(
                    text = if (isEs) "Seguir Gratis con Anuncios" else "Keep Free with Ads",
                    color = Color.Gray,
                    fontSize = 12.sp
                )
            }
        }
    )
}

@Composable
private fun BenefitRow(text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Icon(
            imageVector = Icons.Default.CheckCircle,
            contentDescription = null,
            tint = BrandMint,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            fontSize = 12.sp,
            color = BrandNavy,
            fontWeight = FontWeight.Medium
        )
    }
}
