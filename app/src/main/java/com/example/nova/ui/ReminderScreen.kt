package com.example.nova.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.CardDefaults
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton

private val NovaPurple = Color(0xFF8B5CFF)
private val NovaBlue = Color(0xFF4FC3F7)
private val NovaCard = Color(0xFF121212)
private val NovaText = Color.White
private val NovaSubText = Color(0xFF9E9E9E)

@Composable
fun ReminderScreen(
    reminders: MutableList<String>,
    onBack: () -> Unit,
    onDelete: (Int) -> Unit,
    onDeleteAll: () -> Unit
) {

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xFF050505)
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp)
        ) {

            TextButton(
                onClick = onBack
            ) {
                Text(
                    "← Back",
                    color = NovaBlue
                )
            }

            Spacer(
                modifier = Modifier.height(8.dp)
            )

            Text(
                text = "Reminders",
                color = NovaText,
                style = MaterialTheme.typography.headlineLarge
            )

            Text(
                text = "${reminders.size} saved reminders",
                color = NovaSubText
            )

            Spacer(
                modifier = Modifier.height(20.dp)
            )

            if (reminders.isEmpty()) {

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = NovaCard
                    ),
                    shape = RoundedCornerShape(24.dp)
                ) {

                    Column(
                        modifier = Modifier.padding(24.dp)
                    ) {

                        Text(
                            text = "No reminders yet",
                            color = NovaText,
                            style = MaterialTheme.typography.titleMedium
                        )

                        Spacer(
                            modifier = Modifier.height(6.dp)
                        )

                        Text(
                            text = "Ask Nova to create one.",
                            color = NovaSubText
                        )
                    }
                }

            } else {

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    itemsIndexed(reminders) { index, reminder ->

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = NovaCard
                            ),
                            shape = RoundedCornerShape(24.dp)
                        ) {

                            Column(
                                modifier = Modifier.padding(18.dp)
                            ) {

                                Text(
                                    text = reminder,
                                    color = NovaText
                                )

                                Spacer(
                                    modifier = Modifier.height(14.dp)
                                )

                                Button(
                                    onClick = {
                                        onDelete(index)
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = NovaPurple
                                    )
                                ) {
                                    Text("Delete")
                                }
                            }
                        }
                    }
                }

                Spacer(
                    modifier = Modifier.height(16.dp)
                )

                Button(
                    onClick = onDeleteAll,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFB00020)
                    )
                ) {
                    Text("Delete All Reminders")
                }
            }
        }
    }
}