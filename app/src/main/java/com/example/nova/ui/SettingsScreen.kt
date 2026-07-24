package com.example.nova.ui

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.nova.PermissionManager
import androidx.compose.material3.Switch
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import com.example.nova.MemoryStore
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import com.example.nova.OverlayService
import com.example.nova.SecurePrefs
import com.example.nova.WakeWordService
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.shadow
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val NovaPurple = Color(0xFF8B5CFF)
private val NovaBlue = Color(0xFF4FC3F7)
private val NovaCard = Color(0xFF121212)
private val NovaText = Color.White
private val NovaSubText = Color(0xFF9E9E9E)

@Composable
fun SettingsScreen(
    context: Context,
    onBack: () -> Unit,
    onOpenMemory: () -> Unit,
    onOpenReminders: () -> Unit
) {

    val micGranted =
        PermissionManager.hasMicrophonePermission(context)

    val notificationGranted =
        PermissionManager.hasNotificationPermission(context)

    val batteryDisabled =
        PermissionManager.isBatteryOptimizationDisabled(context)

    val callGranted =
        PermissionManager.hasCallPermission(context)

    val memory = MemoryStore(
        SecurePrefs.get(context)
    )

    var voiceReminderEnabled by remember {
        mutableStateOf(
            memory.isVoiceReminderEnabled()
        )
    }

    var overlayEnabled by remember {
        mutableStateOf(
            memory.isOverlayEnabled()
        )
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xFF050505)
    ) {
        CompositionLocalProvider(
            LocalContentColor provides NovaText
        ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(
                    rememberScrollState()
                )
                .padding(20.dp),

            verticalArrangement =
                Arrangement.spacedBy(18.dp)
        ) {

            // ==========================
            // TOP BAR
            // ==========================

            TextButton(
                onClick = onBack
            ) {
                Text(
                    "← Back",
                    color = NovaBlue
                )
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(32.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF121212)
                )
            ) {

                Column(
                    modifier = Modifier.padding(24.dp)
                ) {

                    Text(
                        text = "NOVA",
                        color = NovaPurple,
                        style = MaterialTheme.typography.headlineLarge
                    )

                    Spacer(
                        modifier = Modifier.height(6.dp)
                    )

                    Text(
                        text = "Your Personal AI Assistant",
                        color = NovaSubText
                    )

                    Spacer(
                        modifier = Modifier.height(12.dp)
                    )

                    Text(
                        text = "Settings & Configuration",
                        color = NovaText
                    )
                }
            }

            HorizontalDivider(
                color = NovaPurple.copy(alpha = 0.25f)
            )

            // ==========================
            // PERMISSIONS
            // ==========================

            @Composable
            fun NovaCard(
                title: String,
                content: @Composable ColumnScope.() -> Unit
            ) {

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(
                            elevation = 12.dp,
                            shape = RoundedCornerShape(24.dp),
                            ambientColor = NovaPurple,
                            spotColor = NovaPurple
                        ),
                    colors = CardDefaults.cardColors(
                        containerColor = NovaCard
                    ),
                    shape = RoundedCornerShape(24.dp)
                ) {

                    Column(
                        modifier = Modifier.padding(18.dp)
                    ) {

                        Text(
                            text = title,
                            color = NovaBlue,
                            style = MaterialTheme.typography.titleLarge
                        )

                        Spacer(
                            modifier = Modifier.height(14.dp)
                        )

                        content()
                    }
                }
            }

            @Composable
            fun PermissionToggle(
                title: String,
                granted: Boolean,
                onClick: () -> Unit
            ) {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement =
                        Arrangement.SpaceBetween,
                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    Column {

                        Text(
                            title,
                            color = NovaText
                        )

                        Text(
                            if(granted)
                                "Enabled"
                            else
                                "Disabled",
                            color = NovaSubText,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    Switch(
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = NovaPurple,
                            checkedTrackColor = NovaPurple.copy(
                                alpha = 0.5f
                            )
                        ),
                        checked = granted,

                        onCheckedChange = {
                            onClick()
                        }
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    "🔒",
                    fontSize = 22.sp
                )

                Spacer(
                    modifier = Modifier.width(10.dp)
                )

                Text(
                    text = "Permissions",
                    color = NovaBlue,
                    style = MaterialTheme.typography.titleLarge
                )
            }

                PermissionToggle(
                    "Microphone",
                    micGranted
                ) {
                    PermissionManager.openAppSettings(context)
                }

                PermissionToggle(
                    "Notifications",
                    notificationGranted
                ) {
                    PermissionManager.openAppSettings(context)
                }

                PermissionToggle(
                    "Battery Optimization",
                    batteryDisabled
                ) {
                    PermissionManager.openBatterySettings(context)
                }

                PermissionToggle(
                    "Phone Calls",
                    callGranted
                ) {
                    PermissionManager.openAppSettings(context)
                }


            PermissionToggle(
                title = "Phone State",
                granted = PermissionManager
                    .hasPhoneStatePermission(context)
            ) {
                PermissionManager.openAppSettings(context)
            }

            PermissionToggle(
                title = "Contacts",
                granted = PermissionManager
                    .hasContactsPermission(context)
            ) {
                PermissionManager.openAppSettings(context)
            }

            PermissionToggle(
                title = "Overlay Permission",
                granted = PermissionManager
                    .canDrawOverlays(context)
            ) {
                PermissionManager.openOverlayPermission(context)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {

                Text("Overlay & Wake Word")

                Switch(
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = NovaPurple,
                        checkedTrackColor = NovaPurple.copy(
                            alpha = 0.5f
                        )
                    ),
                    checked = overlayEnabled,

                    onCheckedChange = {

                        overlayEnabled = it

                        memory.setOverlayEnabled(it)

                        if (it) {

                            context.startService(
                                Intent(
                                    context,
                                    OverlayService::class.java
                                )
                            )

                            ContextCompat.startForegroundService(
                                context,
                                Intent(
                                    context,
                                    WakeWordService::class.java
                                )
                            )

                        } else {

                            context.stopService(
                                Intent(
                                    context,
                                    OverlayService::class.java
                                )
                            )

                            context.stopService(
                                Intent(
                                    context,
                                    WakeWordService::class.java
                                )
                            )
                        }
                    }
                )
            }

            var notificationReaderEnabled by remember {
                mutableStateOf(
                    PermissionManager.hasNotificationAccess(context)
                )
            }

            val lifecycleOwner = LocalLifecycleOwner.current

            DisposableEffect(lifecycleOwner) {

                val observer =
                    LifecycleEventObserver { _, event ->

                        if (event == Lifecycle.Event.ON_RESUME) {

                            notificationReaderEnabled =
                                PermissionManager.hasNotificationAccess(
                                    context
                                )
                        }
                    }

                lifecycleOwner.lifecycle.addObserver(observer)

                onDispose {
                    lifecycleOwner.lifecycle.removeObserver(observer)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {

                Text("Notification Reader")

                Switch(
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = NovaPurple,
                        checkedTrackColor = NovaPurple.copy(
                            alpha = 0.5f
                        )
                    ),
                    checked = notificationReaderEnabled,

                    onCheckedChange = {

                        PermissionManager.openNotificationAccess(
                            context
                        )
                    }
                )
            }

            HorizontalDivider(
                color = NovaPurple.copy(alpha = 0.25f)
            )

            // ==========================
            // VOICE
            // ==========================

            Text(
                "Voice",
                style =
                    MaterialTheme.typography.titleLarge
            )

            Text(
                "Wake Word: Coming Soon"
            )

            Text(
                "Always Listening: Coming Soon"
            )

            HorizontalDivider(
                color = NovaPurple.copy(alpha = 0.25f)
            )

            // ==========================
            // MEMORY
            // ==========================

            NovaCard(
                title = "Memory"
            ) {

                Button(
                    onClick = onOpenMemory,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NovaPurple
                    )
                ) {
                    Text("Manage Memories")
                }

                Spacer(
                    modifier = Modifier.height(12.dp)
                )

                Text(
                    text = "View, edit and organize Nova's memories",
                    color = NovaSubText
                )

                Spacer(
                    modifier = Modifier.height(6.dp)
                )

                Text(
                    text = "Memory Search • Coming Soon",
                    color = NovaBlue
                )
            }

            HorizontalDivider(
                color = NovaPurple.copy(alpha = 0.25f)
            )

            // ==========================
            // REMINDERS
            // ==========================

            NovaCard(
                title = "Reminders"
            ) {

                Button(
                    onClick = onOpenReminders,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NovaPurple
                    )
                ) {
                    Text("Manage Reminders")
                }

                Spacer(
                    modifier = Modifier.height(16.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Column {

                        Text(
                            text = "Voice Reminders",
                            color = NovaText
                        )

                        Text(
                            text = "Nova speaks reminders aloud",
                            color = NovaSubText,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    Switch(
                        checked = voiceReminderEnabled,
                        onCheckedChange = {

                            voiceReminderEnabled = it

                            memory.setVoiceReminderEnabled(it)
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = NovaPurple,
                            checkedTrackColor = NovaPurple.copy(alpha = 0.5f)
                        )
                    )
                }
            }

            HorizontalDivider(
                color = NovaPurple.copy(alpha = 0.25f)
            )

            // ==========================
            // AI
            // ==========================

            Text(
                "AI",
                style =
                    MaterialTheme.typography.titleLarge
            )

            Text(
                "Gemini Integration: Coming Soon"
            )

            Text(
                "OpenAI Integration: Coming Soon"
            )

            Text(
                "On-device LLM: Coming Soon"
            )

            HorizontalDivider(
                color = NovaPurple.copy(alpha = 0.25f)
            )

            // ==========================
            // ABOUT
            // ==========================

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF0D0D0D)
                ),
                shape = RoundedCornerShape(28.dp)
            ) {

                Column(
                    modifier = Modifier.padding(20.dp)
                ) {

                    Text(
                        "Nova v1",
                        color = NovaText
                    )

                    Spacer(
                        modifier = Modifier.height(4.dp)
                    )

                    Text(
                        "Built by Tanu 🚀",
                        color = NovaPurple
                    )
                }
            }
        }
    }



    @Composable
    fun PermissionItem(
        title: String,
        granted: Boolean,
        grantedText: String = "Granted",
        deniedText: String = "Not Granted",
        onFix: () -> Unit
    ) {

        Column {

            Text(
                "$title: ${
                    if (granted)
                        grantedText
                    else
                        deniedText
                }"
            )

            if (!granted) {

                Spacer(
                    modifier =
                        Modifier.height(6.dp)
                )

                Button(
                    onClick = onFix
                ) {
                    Text("Fix")
                }
            }
        }
    }
} }