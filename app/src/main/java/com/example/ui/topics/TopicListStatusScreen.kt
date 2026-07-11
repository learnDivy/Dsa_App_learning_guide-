package com.example.ui.topics

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DsaTopic
import com.example.data.TopicStatus
import com.example.ui.dashboard.CosmicGambitViewModel
import com.example.ui.theme.CyberPink
import com.example.ui.theme.DeepSpaceBlue
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.MidnightBlue
import com.example.ui.theme.NebulaPurple
import com.example.ui.theme.StarGold
import com.example.ui.theme.StarWhite

@Composable
fun TopicListStatusScreen(
    viewModel: CosmicGambitViewModel,
    modifier: Modifier = Modifier
) {
    val topicStatuses by viewModel.allTopicStatuses.collectAsState()
    val statusMap = topicStatuses.associateBy { it.topicId }

    // Compute progress stats
    val totalTopics = DsaTopic.values().size
    val doneOrCompletedCount = DsaTopic.values().count { topic ->
        val status = statusMap[topic.id]
        status?.done == true || status?.completed == true
    }
    val inProcessCount = DsaTopic.values().count { topic ->
        val status = statusMap[topic.id]
        status?.process == true
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Track Status Header Card with progress
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0x0DFFFFFF)),
                border = BorderStroke(1.dp, Color(0x1AFFFFFF))
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Assignment,
                            contentDescription = null,
                            tint = ElectricCyan,
                            modifier = Modifier.size(28.dp)
                        )
                        Text(
                            text = "COSMIC ROADMAP STATUS",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = StarWhite,
                            letterSpacing = 1.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Track your conceptual understanding for each key DSA constellation topic. Mark them as To Do, In Process, Done, or fully Completed to align your knowledge base.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Gray
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Progress indicators
                    val progressValue = if (totalTopics > 0) doneOrCompletedCount.toFloat() / totalTopics else 0f
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Total Track Progress",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = ElectricCyan
                        )
                        Text(
                            text = "$doneOrCompletedCount / $totalTopics Done",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = CyberPink
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    LinearProgressIndicator(
                        progress = { progressValue },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(CircleShape),
                        color = CyberPink,
                        trackColor = Color(0x1AFFFFFF)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = "🔄 $inProcessCount in Process",
                            style = MaterialTheme.typography.bodySmall,
                            color = StarGold,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "⭐ $doneOrCompletedCount Done/Completed",
                            style = MaterialTheme.typography.bodySmall,
                            color = ElectricCyan,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // List of Dsa Topics with Checkboxes
        items(DsaTopic.values()) { topic ->
            val status = statusMap[topic.id] ?: TopicStatus(
                topicId = topic.id,
                toDo = true,
                process = false,
                done = false,
                completed = false
            )
            val topicThemeColor = Color(android.graphics.Color.parseColor(topic.pieceColor))

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("topic_status_card_${topic.id}"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0x0AFFFFFF)),
                border = BorderStroke(1.dp, Color(0x15FFFFFF))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Header row: Icon, Piece and Title
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        // Styled circle containing chess piece symbol
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(topicThemeColor.copy(alpha = 0.15f))
                                .border(1.dp, topicThemeColor, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = topic.piece.symbol,
                                fontSize = 20.sp,
                                color = topicThemeColor,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = topic.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = StarWhite
                            )
                            Text(
                                text = topic.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Gray
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Divider
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(Color(0x10FFFFFF))
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Status Checkboxes label
                    Text(
                        text = "TOPIC TRACKING CHECKBOXES",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = topicThemeColor.copy(alpha = 0.8f),
                        letterSpacing = 0.5.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Row of 4 Checkboxes (mutually exclusive)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusCheckboxItem(
                            label = "To Do",
                            checked = status.toDo,
                            themeColor = ElectricCyan,
                            onCheckedChange = {
                                viewModel.updateTopicStatus(
                                    topicId = topic.id,
                                    toDo = true,
                                    process = false,
                                    done = false,
                                    completed = false
                                )
                            },
                            modifier = Modifier.testTag("checkbox_todo_${topic.id}")
                        )

                        StatusCheckboxItem(
                            label = "Process",
                            checked = status.process,
                            themeColor = StarGold,
                            onCheckedChange = {
                                viewModel.updateTopicStatus(
                                    topicId = topic.id,
                                    toDo = false,
                                    process = true,
                                    done = false,
                                    completed = false
                                )
                            },
                            modifier = Modifier.testTag("checkbox_process_${topic.id}")
                        )

                        StatusCheckboxItem(
                            label = "Done",
                            checked = status.done,
                            themeColor = NebulaPurple,
                            onCheckedChange = {
                                viewModel.updateTopicStatus(
                                    topicId = topic.id,
                                    toDo = false,
                                    process = false,
                                    done = true,
                                    completed = false
                                )
                            },
                            modifier = Modifier.testTag("checkbox_done_${topic.id}")
                        )

                        StatusCheckboxItem(
                            label = "Completed",
                            checked = status.completed,
                            themeColor = CyberPink,
                            onCheckedChange = {
                                viewModel.updateTopicStatus(
                                    topicId = topic.id,
                                    toDo = false,
                                    process = false,
                                    done = false,
                                    completed = true
                                )
                            },
                            modifier = Modifier.testTag("checkbox_completed_${topic.id}")
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StatusCheckboxItem(
    label: String,
    checked: Boolean,
    themeColor: Color,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 4.dp, vertical = 6.dp)
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = CheckboxDefaults.colors(
                checkedColor = themeColor,
                uncheckedColor = Color.Gray,
                checkmarkColor = MidnightBlue
            ),
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = if (checked) themeColor else Color.Gray
        )
    }
}
