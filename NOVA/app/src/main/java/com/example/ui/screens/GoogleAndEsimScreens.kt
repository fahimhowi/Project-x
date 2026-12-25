package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material.icons.rounded.SimCard
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import coil.compose.AsyncImage
import com.example.auth.launchGoogleSignIn
import com.example.auth.performGoogleSignOut
import com.example.data.AppCatalog
import com.example.model.EsimProfile
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.NovaEmerald
import com.example.ui.theme.NovaIndigo
import com.example.ui.theme.NovaRose
import com.example.ui.theme.NovaSapphire
import com.google.firebase.auth.FirebaseUser

@Composable
fun GoogleAccountSectionContent(
    googleUser: FirebaseUser?,
    onSignedIn: (String, String) -> Unit,
    onSignedOut: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }
    var isLoading by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surfaceContainer
        ) {
            Column(
                modifier = Modifier
                    .background(
                        Brush.linearGradient(listOf(Color(0xFF0C2340), Color(0xFF1A1C3E)))
                    )
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (googleUser != null) {
                    val photoUrl = googleUser.photoUrl
                    if (photoUrl != null) {
                        AsyncImage(
                            model = photoUrl,
                            contentDescription = "Google Profile Photo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(76.dp)
                                .clip(CircleShape)
                                .border(2.dp, NovaEmerald, CircleShape)
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(76.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(NovaSapphire, NovaIndigo))),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = (googleUser.displayName ?: googleUser.email ?: "G").take(1).uppercase(),
                                style = MaterialTheme.typography.displayMedium.copy(color = Color.White)
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = googleUser.displayName ?: "Google User",
                        style = MaterialTheme.typography.headlineMedium.copy(color = Color.White)
                    )
                    Text(
                        text = googleUser.email.orEmpty(),
                        style = MaterialTheme.typography.bodyMedium.copy(color = NovaSapphire)
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(NovaEmerald.copy(alpha = 0.2f))
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = NovaEmerald, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("Google Account Active", style = MaterialTheme.typography.labelSmall.copy(color = NovaEmerald))
                    }
                    Spacer(Modifier.height(16.dp))
                    OutlinedButton(
                        onClick = {
                            performGoogleSignOut(credentialManager, scope) {
                                onSignedOut()
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().testTag("google_sign_out_btn")
                    ) {
                        Icon(Icons.Rounded.Logout, contentDescription = null, tint = NovaRose, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Sign Out", color = NovaRose)
                    }
                } else {
                    Icon(
                        Icons.Rounded.AccountCircle,
                        contentDescription = null,
                        tint = NovaSapphire,
                        modifier = Modifier.size(72.dp)
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        "Sign in with Google",
                        style = MaterialTheme.typography.headlineMedium.copy(color = Color.White)
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Connect your real Google Account to Nova Ultra 5G for profile sync, Nova Store identity, and personalized AI assistance.",
                        style = MaterialTheme.typography.bodyMedium.copy(color = Color.White.copy(alpha = 0.78f))
                    )
                    Spacer(Modifier.height(16.dp))
                    Button(
                        onClick = {
                            isLoading = true
                            authError = null
                            launchGoogleSignIn(
                                context = context,
                                credentialManager = credentialManager,
                                scope = scope,
                                onSuccess = { name, email ->
                                    isLoading = false
                                    onSignedIn(name, email)
                                },
                                onError = { msg ->
                                    isLoading = false
                                    authError = msg
                                },
                                onCancelled = {
                                    isLoading = false
                                }
                            )
                        },
                        enabled = !isLoading,
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color(0xFF0F172A)),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("google_sign_in_btn")
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(Modifier.size(22.dp), color = Color(0xFF0F172A), strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Rounded.AccountCircle, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Continue with Google", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        authError?.let { msg ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = NovaRose.copy(alpha = 0.14f)
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = NovaRose)
                    Spacer(Modifier.width(8.dp))
                    Text(msg, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                }
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surfaceContainer
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Authentication Method", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Powered by Jetpack Credential Manager & Firebase Authentication using your Google Account.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun EsimManagerContent(
    esims: List<EsimProfile>,
    onAddPreset: (EsimProfile) -> Unit,
    onAddCustom: (carrier: String, lpa: String, number: String) -> Unit,
    onToggleActive: (String) -> Unit,
    onSetDataDefault: (String) -> Unit,
    onSetCallDefault: (String) -> Unit,
    onRemove: (String) -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Active eSIM Summary Banner
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surfaceContainer
        ) {
            Row(
                modifier = Modifier
                    .background(Brush.linearGradient(listOf(Color(0xFF0A2A3B), Color(0xFF142038))))
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.SimCard, contentDescription = null, tint = NovaSapphire, modifier = Modifier.size(34.dp))
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Dual/Multi eSIM Ready", style = MaterialTheme.typography.titleLarge.copy(color = Color.White))
                    Text(
                        "${esims.count { it.isActive }} active line(s) • ${esims.size} installed profiles",
                        style = MaterialTheme.typography.labelSmall.copy(color = NovaEmerald)
                    )
                }
                Button(
                    onClick = { showAddDialog = true },
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier.testTag("esim_add_custom_btn")
                ) {
                    Icon(Icons.Rounded.QrCode2, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Add eSIM")
                }
            }
        }

        Text("Installed SIM & eSIM Profiles", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)

        esims.forEach { sim ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainer
            ) {
                Column(
                    modifier = Modifier
                        .border(
                            1.dp,
                            if (sim.isActive) Color(sim.accentHex).copy(alpha = 0.45f) else Color.Transparent,
                            RoundedCornerShape(20.dp)
                        )
                        .padding(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(sim.accentHex).copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.SignalCellularAlt, contentDescription = null, tint = Color(sim.accentHex))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(sim.carrierName, style = MaterialTheme.typography.titleMedium)
                                if (sim.is5g) {
                                    Spacer(Modifier.width(6.dp))
                                    Text("5G eSIM", style = MaterialTheme.typography.labelSmall, color = NovaEmerald)
                                }
                            }
                            Text(sim.phoneNumber, style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily), color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(checked = sim.isActive, onCheckedChange = { onToggleActive(sim.id) })
                    }

                    Spacer(Modifier.height(8.dp))
                    Text(sim.planLabel, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { (sim.dataUsedGb / sim.dataTotalGb).coerceIn(0.02f, 1f) },
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                        color = Color(sim.accentHex)
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "%.1f / %.0f GB used • ICCID ...${sim.iccid.takeLast(6)}".format(sim.dataUsedGb, sim.dataTotalGb),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = { onSetDataDefault(sim.id) },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(if (sim.isDefaultData) "✓ Data Line" else "Use for Data", style = MaterialTheme.typography.labelSmall)
                        }
                        OutlinedButton(
                            onClick = { onSetCallDefault(sim.id) },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(if (sim.isDefaultCall) "✓ Call Line" else "Use for Calls", style = MaterialTheme.typography.labelSmall)
                        }
                        Spacer(Modifier.weight(1f))
                        if (esims.size > 1) {
                            IconButton(onClick = { onRemove(sim.id) }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove eSIM", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(4.dp))
        Text("Install Carrier 5G eSIM (One-Tap)", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)

        AppCatalog.esimCarrierPresets.forEach { preset ->
            val installed = esims.any { it.carrierName.equals(preset.carrierName, true) }
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainer
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier.size(12.dp).clip(CircleShape).background(Color(preset.accentHex))
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(preset.carrierName, style = MaterialTheme.typography.titleMedium)
                        Text(preset.planLabel, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (installed) {
                        Text("Active", style = MaterialTheme.typography.labelSmall, color = NovaEmerald)
                    } else {
                        Button(
                            onClick = { onAddPreset(preset) },
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Install")
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var carrier by remember { mutableStateOf("") }
        var lpa by remember { mutableStateOf("LPA:1\$smdp.nova5g.net\$NOVA-2026") }
        var number by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Activate Custom eSIM") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Enter carrier details or an SM-DP+ activation code (LPA) to provision a new eSIM profile.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    OutlinedTextField(
                        value = carrier,
                        onValueChange = { carrier = it },
                        label = { Text("Carrier Name") },
                        placeholder = { Text("e.g., Grameenphone, Teletalk") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = number,
                        onValueChange = { number = it },
                        label = { Text("Mobile Number (optional)") },
                        placeholder = { Text("+880 17XX-XXXXXX") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = lpa,
                        onValueChange = { lpa = it },
                        label = { Text("LPA Activation Code") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onAddCustom(carrier, lpa, number)
                        showAddDialog = false
                    },
                    enabled = carrier.isNotBlank()
                ) {
                    Text("Activate eSIM")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Cancel") }
            }
        )
    }
}
