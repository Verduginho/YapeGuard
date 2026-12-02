package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddBusiness
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.RolUsuario
import com.example.ui.components.FintechBackdrop
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientActionButton
import com.example.ui.components.satinTextFieldColors
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.BgDeepPrimary
import com.example.ui.theme.BgDeepSecondary
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CoralFraudRed
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.YapeDeepPurple
import com.example.ui.theme.YapeNeonPurple
import kotlin.math.roundToInt

@Composable
fun AnimatedSplashScreen() {
    val transition = rememberInfiniteTransition(label = "splashPulse")
    val scale by transition.animateFloat(
        initialValue = 0.97f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(tween(1100), RepeatMode.Reverse),
        label = "logoScale"
    )

    FintechBackdrop {
        Image(
            painter = painterResource(id = R.drawable.img_fintech_hero_mesh_1794708264843),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .alpha(0.18f)
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .scale(scale)
                    .size(136.dp)
                    .shadow(22.dp, CircleShape, ambientColor = ChampagneGold, spotColor = YapeNeonPurple)
                    .clip(CircleShape)
                    .border(
                        1.5.dp,
                        Brush.linearGradient(listOf(ChampagneGold, YapeNeonPurple)),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_shield_emblem_1794708266166),
                    contentDescription = "YapeGuard Pro Logo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Spacer(modifier = Modifier.height(28.dp))
            Text(
                text = "YapeGuard Pro",
                style = MaterialTheme.typography.displayMedium,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                color = ChampagneGold.copy(alpha = 0.12f),
                shape = RoundedCornerShape(50),
                border = BorderStroke(0.75.dp, ChampagneGold.copy(alpha = 0.35f))
            ) {
                Text(
                    text = "PRIVATE FINTECH SECURITY",
                    style = MaterialTheme.typography.labelSmall,
                    color = ChampagneGold,
                    letterSpacing = 1.4.sp,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }
            Spacer(modifier = Modifier.height(30.dp))
            CircularProgressIndicator(
                color = ChampagneGold,
                strokeWidth = 2.5.dp,
                modifier = Modifier.size(26.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DualAuthScreen(
    isBusy: Boolean,
    authError: String?,
    kickedMessage: String?,
    supabaseConfigured: Boolean,
    onClearError: () -> Unit,
    onLogin: (username: String, password: String) -> Unit,
    onRegisterBoss: (nombre: String, username: String, password: String, nombreTienda: String, ruc: String) -> Unit
) {
    var selectedRoleTab by remember { mutableStateOf(RolUsuario.JEFE) }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var showRegisterModal by remember { mutableStateOf(false) }

    val shakeOffset = remember { Animatable(0f) }
    val errorToShow = authError ?: kickedMessage

    LaunchedEffect(authError, kickedMessage) {
        if (!errorToShow.isNullOrBlank()) {
            val offsets = listOf(-16f, 16f, -12f, 12f, -6f, 6f, 0f)
            offsets.forEach { target ->
                shakeOffset.animateTo(
                    targetValue = target,
                    animationSpec = tween(durationMillis = 45)
                )
            }
        }
    }

    FintechBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Editorial Luxury Header (sin caja recargada)
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .shadow(16.dp, CircleShape, ambientColor = ChampagneGold.copy(alpha = 0.45f))
                    .clip(CircleShape)
                    .border(
                        1.2.dp,
                        Brush.linearGradient(listOf(ChampagneGold, YapeNeonPurple)),
                        CircleShape
                    )
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_shield_emblem_1794708266166),
                    contentDescription = "Escudo YapeGuard",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Surface(
                color = ChampagneGold.copy(alpha = 0.10f),
                shape = RoundedCornerShape(50),
                border = BorderStroke(0.6.dp, ChampagneGold.copy(alpha = 0.35f))
            ) {
                Text(
                    text = "BLINDAJE EN TIEMPO REAL",
                    style = MaterialTheme.typography.labelSmall,
                    color = ChampagneGold,
                    letterSpacing = 1.2.sp,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "YapeGuard Pro",
                style = MaterialTheme.typography.displayMedium,
                color = TextPrimary
            )
            Text(
                text = "Verificación instantánea y voz elegante en caja",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(22.dp))

            if (!supabaseConfigured) {
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 500.dp),
                    accentBorder = AmberWarning
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Aviso configuración",
                            tint = AmberWarning
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Configura SUPABASE_URL y SUPABASE_ANON_KEY en el panel Secrets de AI Studio para conectar tu base en tiempo real.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = AmberWarning
                        )
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
            }

            // Segmented Pill Switcher
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 500.dp),
                shape = RoundedCornerShape(20.dp),
                color = SurfaceElevated.copy(alpha = 0.65f),
                border = BorderStroke(0.75.dp, Color.White.copy(alpha = 0.08f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(5.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    RoleTabButton(
                        label = "Soy Jefe / Dueño",
                        icon = Icons.Default.Business,
                        selected = selectedRoleTab == RolUsuario.JEFE,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tab_role_jefe"),
                        onClick = {
                            selectedRoleTab = RolUsuario.JEFE
                            onClearError()
                        }
                    )
                    RoleTabButton(
                        label = "Soy Cajero",
                        icon = Icons.Default.PointOfSale,
                        selected = selectedRoleTab == RolUsuario.EMPLEADO,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tab_role_empleado"),
                        onClick = {
                            selectedRoleTab = RolUsuario.EMPLEADO
                            onClearError()
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Tarjeta Satinada de Login
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 500.dp)
                    .offset { IntOffset(shakeOffset.value.roundToInt(), 0) },
                accentBorder = if (errorToShow != null) CoralFraudRed else null,
                cornerRadius = 28.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (selectedRoleTab == RolUsuario.JEFE)
                                    "Acceso de Administrador"
                                else
                                    "Acceso de Mostrador",
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimary
                            )
                            Text(
                                text = if (selectedRoleTab == RolUsuario.JEFE)
                                    "Supervisa cobros, voz TTS y equipo en vivo"
                                else
                                    "Sincroniza el altavoz oficial de tu tienda",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(
                                    (if (selectedRoleTab == RolUsuario.JEFE) ChampagneGold else ElectricCyan)
                                        .copy(alpha = 0.14f)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.VerifiedUser,
                                contentDescription = null,
                                tint = if (selectedRoleTab == RolUsuario.JEFE) ChampagneGold else ElectricCyan,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    if (selectedRoleTab == RolUsuario.EMPLEADO) {
                        Surface(
                            color = ElectricCyan.copy(alpha = 0.09f),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(0.6.dp, ElectricCyan.copy(alpha = 0.28f))
                        ) {
                            Text(
                                text = "Tu jefe configura el usuario, clave y voz del altavoz. Si tu acceso es pausado, la sesión se cerrará automáticamente.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = ElectricCyan,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    OutlinedTextField(
                        value = username,
                        onValueChange = {
                            username = it
                            onClearError()
                        },
                        label = { Text("Usuario") },
                        leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = ChampagneGold) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("login_username_input"),
                        colors = satinTextFieldColors(),
                        shape = RoundedCornerShape(16.dp)
                    )

                    OutlinedTextField(
                        value = password,
                        onValueChange = {
                            password = it
                            onClearError()
                        },
                        label = { Text("Contraseña") },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = ChampagneGold) },
                        trailingIcon = {
                            IconButton(
                                onClick = { passwordVisible = !passwordVisible },
                                modifier = Modifier.testTag("toggle_password_visibility")
                            ) {
                                Icon(
                                    imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = if (passwordVisible) "Ocultar clave" else "Mostrar clave",
                                    tint = TextSecondary
                                )
                            }
                        },
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("login_password_input"),
                        colors = satinTextFieldColors(),
                        shape = RoundedCornerShape(16.dp)
                    )

                    AnimatedVisibility(visible = !errorToShow.isNullOrBlank()) {
                        Surface(
                            color = CoralFraudRed.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(0.8.dp, CoralFraudRed.copy(alpha = 0.45f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Warning, contentDescription = null, tint = CoralFraudRed, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = errorToShow.orEmpty(),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = CoralFraudRed
                                )
                            }
                        }
                    }

                    if (isBusy) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = ChampagneGold, strokeWidth = 2.5.dp)
                        }
                    } else {
                        GradientActionButton(
                            text = if (selectedRoleTab == RolUsuario.JEFE) "Ingresar como Jefe" else "Conectar Altavoz de Caja",
                            onClick = { onLogin(username, password) },
                            colors = if (selectedRoleTab == RolUsuario.JEFE) {
                                listOf(YapeNeonPurple, YapeDeepPurple)
                            } else {
                                listOf(ElectricCyan, EmeraldVerified)
                            },
                            contentColor = if (selectedRoleTab == RolUsuario.JEFE) TextPrimary else BgDeepPrimary,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("login_submit_button")
                        )
                    }

                    if (selectedRoleTab == RolUsuario.JEFE) {
                        OutlinedButton(
                            onClick = { showRegisterModal = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("open_register_boss_button"),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(0.8.dp, ChampagneGold.copy(alpha = 0.42f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = ChampagneGold)
                        ) {
                            Icon(Icons.Default.AddBusiness, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Crear cuenta de Negocio Principal", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }

    if (showRegisterModal) {
        ModalBottomSheet(
            onDismissRequest = { showRegisterModal = false },
            containerColor = BgDeepSecondary,
            contentColor = TextPrimary
        ) {
            RegisterBossSheetContent(
                isBusy = isBusy,
                onDismiss = { showRegisterModal = false },
                onSubmit = { nombre, user, pass, tienda, ruc ->
                    onRegisterBoss(nombre, user, pass, tienda, ruc)
                    showRegisterModal = false
                }
            )
        }
    }
}

@Composable
private fun RoleTabButton(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .height(46.dp)
            .clip(RoundedCornerShape(15.dp))
            .clickable(onClick = onClick),
        color = if (selected) YapeNeonPurple.copy(alpha = 0.30f) else Color.Transparent,
        border = if (selected) BorderStroke(0.75.dp, ChampagneGold.copy(alpha = 0.42f)) else null,
        shape = RoundedCornerShape(15.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) ChampagneGold else TextMuted,
                modifier = Modifier.size(17.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) TextPrimary else TextMuted,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun RegisterBossSheetContent(
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (String, String, String, String, String) -> Unit
) {
    var nombre by remember { mutableStateOf("") }
    var tienda by remember { mutableStateOf("") }
    var ruc by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Crear Negocio Principal",
            style = MaterialTheme.typography.headlineMedium,
            color = TextPrimary
        )
        Text(
            text = "Esta cuenta administrará el celular receptor de Yape, la voz TTS de las cajas y tu equipo de cajeros.",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )

        OutlinedTextField(
            value = tienda,
            onValueChange = { tienda = it },
            label = { Text("Nombre Comercial de la Tienda") },
            leadingIcon = { Icon(Icons.Default.Storefront, contentDescription = null) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("reg_tienda_input"),
            colors = fintechTextFieldColors(),
            shape = RoundedCornerShape(16.dp)
        )

        OutlinedTextField(
            value = ruc,
            onValueChange = { ruc = it },
            label = { Text("RUC o Alias (opcional)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = fintechTextFieldColors(),
            shape = RoundedCornerShape(16.dp)
        )

        OutlinedTextField(
            value = nombre,
            onValueChange = { nombre = it },
            label = { Text("Tu Nombre Completo (Jefe)") },
            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("reg_nombre_input"),
            colors = fintechTextFieldColors(),
            shape = RoundedCornerShape(16.dp)
        )

        OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            label = { Text("Usuario de Acceso") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("reg_username_input"),
            colors = fintechTextFieldColors(),
            shape = RoundedCornerShape(16.dp)
        )

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Contraseña (mín. 4 caracteres)") },
            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("reg_password_input"),
            colors = fintechTextFieldColors(),
            shape = RoundedCornerShape(16.dp)
        )

        GradientActionButton(
            text = "Crear Negocio y Entrar",
            onClick = { onSubmit(nombre, username, password, tienda, ruc) },
            enabled = !isBusy && tienda.isNotBlank() && nombre.isNotBlank() && username.isNotBlank() && password.length >= 4,
            colors = listOf(ChampagneGold, Color(0xFFD6A858)),
            contentColor = BgDeepPrimary,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("reg_submit_button")
        )

        TextButton(
            onClick = onDismiss,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text("Cancelar", color = TextSecondary)
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
fun fintechTextFieldColors() = satinTextFieldColors()
