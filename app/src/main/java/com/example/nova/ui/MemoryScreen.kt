package com.example.nova.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ButtonDefaults

private val NovaPurple = Color(0xFF8B5CFF)
private val NovaBlue = Color(0xFF4FC3F7)
private val NovaCard = Color(0xFF121212)
private val NovaText = Color.White
private val NovaSubText = Color(0xFF9E9E9E)

@Composable
fun MemoryScreen(
    notes: MutableList<String>,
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

            Text(
                text = "← Back",
                color = NovaBlue
            )

            Spacer(
                modifier = Modifier.height(8.dp)
            )

            Text(
                text = "Memory",
                color = NovaText,
                style = MaterialTheme.typography.headlineLarge
            )

            Text(
                text = "${notes.size} saved memories",
                color = NovaSubText
            )

            Spacer(
                modifier = Modifier.height(20.dp)
            )

            if (notes.isEmpty()) {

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
                            text = "No memories yet",
                            color = NovaText,
                            style = MaterialTheme.typography.titleMedium
                        )

                        Spacer(
                            modifier = Modifier.height(6.dp)
                        )

                        Text(
                            text = "Nova hasn't stored anything yet.",
                            color = NovaSubText
                        )
                    }
                }

            } else {

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    itemsIndexed(notes) { index, note ->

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
                                    text = note,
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
                    Text("Delete All Memories")
                }
            }
        }
    }
}