package com.example.nova.ui

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.speech.tts.TextToSpeech
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import android.os.Handler
import com.example.nova.commands.CommandRouter
import com.example.nova.commands.NovaDeps
import com.example.nova.managers.AppLauncher
import com.example.nova.managers.SearchManager
import com.example.nova.services.SpeechInputManager
import com.example.nova.speech.NovaSpeechController
import com.example.nova.speech.SpeechPriority
import com.example.nova.storage.MemoryStore
import com.example.nova.storage.SecurePrefs

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun AssistantScreen(
    context: Context,
    tts: TextToSpeech
) {

    // ---------------- STATE ----------------
    var status by remember { mutableStateOf("Waiting") }
    var command by remember { mutableStateOf("") }
    var orbState by remember { mutableStateOf("idle") }
    var currentScreen by remember { mutableStateOf("assistant") }
    var lastOpenedApp by remember { mutableStateOf("") }

    val prefs = SecurePrefs.get(context)
    val memory = remember { MemoryStore(prefs) }

    val notes = remember {
        mutableStateListOf<String>().apply {
            addAll(memory.loadNotes())
        }
    }

    val reminders = remember {
        mutableStateListOf<String>().apply {
            addAll(memory.loadReminders())
        }
    }

    // ---------------- SPEAK ----------------
    val speak: (String) -> Unit = {
        NovaSpeechController.speak(context, it)
    }

    // ---------------- DEPS ----------------
    val deps = remember {

        NovaDeps(

            context = context,

            speak = speak,

            setStatus = { status = it },

            notes = notes,

            reminders = reminders,

            prefs = prefs,

            getApps = {
                AppLauncher.getInstalledApps(context)
            },

            openApp = { pkg ->
                AppLauncher.openApp(context, pkg)
            },

            searchWeb = {
                SearchManager.searchWeb(context, it)
            },

            getLastOpenedApp = {
                lastOpenedApp
            },

            setLastOpenedApp = {
                lastOpenedApp = it
            }

        )

    }

    // ---------------- ORB ANIMATION ----------------
    val scale by animateFloatAsState(
        targetValue = when (orbState) {
            "listening" -> 1.15f
            "thinking" -> 1.08f
            "speaking" -> 1.2f
            else -> 1f
        },
        label = "orbScale"
    )

    // ---------------- WAKE RECEIVER ----------------
    // ---------------- WAKE RECEIVER ----------------
    val wakeReceiver = remember {

        object : BroadcastReceiver() {

            override fun onReceive(
                receiverContext: Context?,
                intent: Intent?
            ) {


                Log.d(
                    "NOVA_UI",
                    "Wake received"
                )


                status = "Listening..."



                NovaSpeechController.speak(
                    context,
                    "Yes?",
                    SpeechPriority.INTERRUPT
                )



                Handler(
                    android.os.Looper.getMainLooper()
                )
                    .postDelayed({


                        SpeechInputManager.startListening(
                            context
                        ) { spoken ->



                            Log.d(
                                "NOVA_UI",
                                "COMMAND AFTER WAKE = $spoken"
                            )



                            status =
                                "Running: $spoken"



                            CommandRouter.execute(
                                spoken,
                                deps
                            )

                        }



                    },1500)

            }
        }
    }


// ---------------- REGISTER RECEIVER ----------------

    DisposableEffect(Unit) {

        context.registerReceiver(
            wakeReceiver,
            IntentFilter("com.example.nova.NOVA_WAKE_TRIGGER"),
            Context.RECEIVER_NOT_EXPORTED
        )

        Log.d(
            "NOVA_UI",
            "Wake receiver registered"
        )


        onDispose {

            try {
                context.unregisterReceiver(
                    wakeReceiver
                )
            } catch (_: Exception) {

            }
        }
    }

    // ---------------- UI ROUTING ----------------
    when (currentScreen) {

        "assistant" -> {

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color(0xFF030014),
                                Color(0xFF0A0822),
                                Color(0xFF000000)
                            )
                        )
                    )
            ) {

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Spacer(Modifier.weight(1f))

                    // ---------------- ORB (RESTORED) ----------------
                    Box(
                        modifier = Modifier.scale(scale),
                        contentAlignment = Alignment.Center
                    ) {

                        Box(
                            Modifier
                                .size(170.dp)
                                .background(Color(0x221A73E8), CircleShape)
                        )

                        Box(
                            Modifier
                                .size(130.dp)
                                .background(Color(0x333A86FF), CircleShape)
                        )

                        val orbColor = when (orbState) {
                            "listening" -> Color(0xFF4FC3F7)
                            "thinking" -> Color(0xFF7C4DFF)
                            "speaking" -> Color(0xFF00E676)
                            else -> Color(0xFF8B5CFF)
                        }

                        Box(
                            Modifier
                                .size(90.dp)
                                .background(orbColor, CircleShape)
                        )
                    }

                    Spacer(Modifier.height(28.dp))

                    Text(
                        "NOVA",
                        style = MaterialTheme.typography.headlineLarge,
                        color = Color(0xFF8B5CFF)
                    )

                    Text(
                        "Personal AI Assistant",
                        color = Color.Gray
                    )

                    Spacer(Modifier.height(24.dp))

                    // ---------------- STATUS CARD ----------------
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFF111827)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            Modifier.padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(status, color = Color.White)
                        }
                    }

                    Spacer(Modifier.height(20.dp))

                    // ---------------- INPUT ----------------
                    OutlinedTextField(
                        value = command,
                        onValueChange = { command = it },
                        label = { Text("Type command") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF8B5CFF),
                            unfocusedBorderColor = Color(0xFF404040),
                            cursorColor = Color(0xFF8B5CFF)
                        )
                    )

                    Spacer(Modifier.height(20.dp))

                    // ---------------- MIC ----------------
                    Button(
                        onClick = {
                            SpeechInputManager.startListening(context) { spoken ->
                                CommandRouter.execute(
                                    spoken,
                                    deps
                                )
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(58.dp),
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Text("🎤 TALK")
                    }

                    Spacer(Modifier.height(10.dp))

                    TextButton(
                        onClick = {
                            CommandRouter.execute(
                                command,
                                deps
                            )
                        }
                    ) {
                        Text("Run Command")
                    }

                    Spacer(Modifier.height(20.dp))

                    TextButton(
                        onClick = {
                            currentScreen = "settings"
                        }
                    ) {
                        Text("Settings", color = Color.Gray)
                    }

                    Spacer(Modifier.weight(1f))
                }
            }
        }

        "settings" -> SettingsScreen(
            context = context,
            onBack = { currentScreen = "assistant" },
            onOpenMemory = { currentScreen = "memory" },
            onOpenReminders = { currentScreen = "reminders" }
        )

        "memory" -> MemoryScreen(
            notes = notes,
            onBack = { currentScreen = "settings" },
            onDelete = { i ->
                notes.removeAt(i)
                memory.saveNotes(notes)
            },
            onDeleteAll = {
                notes.clear()
                memory.saveNotes(emptyList())
            }
        )

        "reminders" -> ReminderScreen(
            reminders = reminders,
            onBack = { currentScreen = "settings" },
            onDelete = { i ->
                reminders.removeAt(i)
                memory.saveReminders(reminders)
            },
            onDeleteAll = {
                reminders.clear()
                memory.saveReminders(emptyList())
            }
        )
    }
}