package com.example.ui.notes

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CosmicNote
import com.example.ui.dashboard.CosmicGambitViewModel
import com.example.ui.theme.*
import kotlin.math.pow
import kotlin.math.sqrt
import kotlin.random.Random

@Composable
fun ConstellationNotesScreen(
    viewModel: CosmicGambitViewModel,
    modifier: Modifier = Modifier
) {
    val notes by viewModel.allNotes.collectAsState()
    var selectedNote by remember { mutableStateOf<CosmicNote?>(null) }
    var isEditing by remember { mutableStateOf(false) }
    var editedContent by remember { mutableStateOf("") }
    
    // For creating new nodes
    var isCreatingNode by remember { mutableStateOf(false) }
    var tapX by remember { mutableFloatStateOf(0.5f) }
    var tapY by remember { mutableFloatStateOf(0.5f) }
    var newTitle by remember { mutableStateOf("") }
    var newCategory by remember { mutableStateOf("Algorithm Concept") }
    var newContent by remember { mutableStateOf("") }

    // Pulsing animation for lines and glowing nodes
    val infiniteTransition = rememberInfiniteTransition(label = "constellation_pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.8f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )
    val pulseRadius by infiniteTransition.animateFloat(
        initialValue = 4f,
        targetValue = 14f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_radius"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // Screen Title & Subtitle
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = ElectricCyan,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "Cosmic Codex",
                        style = MaterialTheme.typography.headlineMedium,
                        color = StarWhite,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.SansSerif,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "Interactive Constellation of DSA & Strategy Notes",
                        style = MaterialTheme.typography.labelSmall,
                        color = StarSilver
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Help Banner (frosted)
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0x0AFFFFFF)),
                border = BorderStroke(1.dp, Color(0x13FFFFFF)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = ElectricCyan,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Tapping nodes expands glassmorphic codex cards. Tap empty space on the star-map to anchor a new custom constellation node!",
                        style = MaterialTheme.typography.bodySmall,
                        color = StarSilver,
                        fontSize = 11.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Constellation Node Graph Canvas container
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0x08FFFFFF)) // very slight glass container
                    .border(BorderStroke(1.dp, Color(0x14FFFFFF)), RoundedCornerShape(24.dp))
                    .testTag("constellation_canvas_container")
            ) {
                // Background Starfield simulation
                Canvas(
                    modifier = Modifier.fillMaxSize()
                ) {
                    val random = Random(42)
                    for (i in 0..60) {
                        val sx = random.nextFloat() * size.width
                        val sy = random.nextFloat() * size.height
                        val sSize = random.nextFloat() * 1.5f + 0.5f
                        val sAlpha = random.nextFloat() * 0.6f + 0.2f
                        drawCircle(
                            color = StarWhite.copy(alpha = sAlpha),
                            radius = sSize,
                            center = Offset(sx, sy)
                        )
                    }
                }

                // Interactive Node Canvas
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(notes) {
                            detectTapGestures { offset ->
                                val w = size.width
                                val h = size.height
                                
                                // Find if user tapped near an existing node
                                var clickedNode: CosmicNote? = null
                                var minDistance = Float.MAX_VALUE
                                val touchThreshold = 45f // touch target sensitivity in pixels

                                notes.forEach { note ->
                                    val nx = note.x * w
                                    val ny = note.y * h
                                    val dist = sqrt((nx - offset.x).pow(2) + (ny - offset.y).pow(2))
                                    if (dist < minDistance && dist <= touchThreshold) {
                                        minDistance = dist
                                        clickedNode = note
                                    }
                                }

                                if (clickedNode != null) {
                                    selectedNote = clickedNode
                                    isEditing = false
                                    editedContent = clickedNode!!.content
                                } else {
                                    // Trigger creating a new node at normalized tap positions
                                    tapX = offset.x / w
                                    tapY = offset.y / h
                                    isCreatingNode = true
                                }
                            }
                        }
                ) {
                    val w = size.width
                    val h = size.height

                    // 1. Draw connections (lines between nodes)
                    notes.forEach { note ->
                        val startX = note.x * w
                        val startY = note.y * h
                        
                        if (note.connections.isNotBlank()) {
                            val connIds = note.connections.split(",")
                            connIds.forEach { targetId ->
                                val targetNode = notes.find { it.id == targetId.trim() }
                                if (targetNode != null) {
                                    val endX = targetNode.x * w
                                    val endY = targetNode.y * h
                                    
                                    // Beautiful dual color gradient line
                                    val isConcept = note.category == "Algorithm Concept"
                                    val startColor = if (isConcept) ElectricCyan else CyberPink
                                    val endColor = if (targetNode.category == "Algorithm Concept") ElectricCyan else CyberPink

                                    drawLine(
                                        brush = Brush.linearGradient(
                                            colors = listOf(startColor.copy(alpha = pulseAlpha), endColor.copy(alpha = pulseAlpha)),
                                            start = Offset(startX, startY),
                                            end = Offset(endX, endY)
                                        ),
                                        start = Offset(startX, startY),
                                        end = Offset(endX, endY),
                                        strokeWidth = 1.5.dp.toPx()
                                    )
                                }
                            }
                        }
                    }

                    // 2. Draw nodes (Glow circles and main dots)
                    notes.forEach { note ->
                        val nx = note.x * w
                        val ny = note.y * h
                        val isConcept = note.category == "Algorithm Concept"
                        val nodeColor = if (isConcept) ElectricCyan else CyberPink

                        // Outer glowing aura
                        drawCircle(
                            color = nodeColor.copy(alpha = 0.15f * pulseAlpha),
                            radius = (10.dp.toPx()) + pulseRadius,
                            center = Offset(nx, ny)
                        )

                        // Outer thin stroke ring
                        drawCircle(
                            color = nodeColor.copy(alpha = 0.5f),
                            radius = 7.dp.toPx(),
                            center = Offset(nx, ny),
                            style = Stroke(width = 1.dp.toPx())
                        )

                        // Core solid dot
                        drawCircle(
                            color = if (selectedNote?.id == note.id) StarWhite else nodeColor,
                            radius = 4.dp.toPx(),
                            center = Offset(nx, ny)
                        )
                    }
                }

                // Node Floating Labels (overlayed over the Canvas)
                notes.forEach { note ->
                    val isConcept = note.category == "Algorithm Concept"
                    Box(
                        modifier = Modifier
                            .offset(
                                x = (note.x * LocalConfiguration.current.screenWidthDp - 50).dp,
                                y = (note.y * (LocalConfiguration.current.screenHeightDp - 260) + 12).dp
                            )
                            .width(100.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = note.title,
                            color = if (selectedNote?.id == note.id) StarWhite else StarSilver,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center,
                            fontFamily = FontFamily.SansSerif,
                            lineHeight = 10.sp,
                            modifier = Modifier
                                .background(Color(0x40000000), RoundedCornerShape(4.dp))
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        }

        // Expanded Glassmorphic Note Reading Card (Animated Overlay)
        AnimatedVisibility(
            visible = selectedNote != null,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            selectedNote?.let { note ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(0.7f)
                        .padding(16.dp)
                        .border(BorderStroke(1.dp, Color(0x2BFFFFFF)), RoundedCornerShape(24.dp))
                        .testTag("glass_reading_card"),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0x1F0D1527) // highly frosted translucent space navy
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp)
                    ) {
                        // Header actions
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(RoundedCornerShape(5.dp))
                                        .background(if (note.category == "Algorithm Concept") ElectricCyan else CyberPink)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = note.category.uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = StarSilver,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                )
                            }

                            Row {
                                IconButton(
                                    onClick = { 
                                        if (isEditing) {
                                            viewModel.updateNoteContent(note.id, editedContent)
                                            selectedNote = note.copy(content = editedContent)
                                            isEditing = false
                                        } else {
                                            isEditing = true
                                        }
                                    },
                                    modifier = Modifier.testTag("edit_note_button")
                                ) {
                                    Icon(
                                        imageVector = if (isEditing) Icons.Default.Save else Icons.Default.Edit,
                                        contentDescription = "Edit",
                                        tint = ElectricCyan
                                    )
                                }

                                IconButton(
                                    onClick = { selectedNote = null },
                                    modifier = Modifier.testTag("close_note_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Close",
                                        tint = StarWhite
                                    )
                                }
                            }
                        }

                        Text(
                            text = note.title,
                            style = MaterialTheme.typography.titleLarge,
                            color = StarWhite,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )

                        Divider(color = Color(0x1AFFFFFF), modifier = Modifier.padding(vertical = 8.dp))

                        if (isEditing) {
                            OutlinedTextField(
                                value = editedContent,
                                onValueChange = { editedContent = it },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                                    .testTag("edit_note_input"),
                                textStyle = LocalTextStyle.current.copy(fontFamily = FontFamily.Monospace, fontSize = 13.sp, color = StarWhite),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = ElectricCyan,
                                    unfocusedBorderColor = Color(0x1AFFFFFF),
                                    focusedContainerColor = Color(0x14000000),
                                    unfocusedContainerColor = Color(0x14000000)
                                ),
                                shape = RoundedCornerShape(12.dp)
                            )
                        } else {
                            // Distraction-free reader view
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                                    .verticalScroll(rememberScrollState())
                            ) {
                                Text(
                                    text = note.content,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = StarWhite.copy(alpha = 0.9f),
                                    lineHeight = 22.sp,
                                    modifier = Modifier.padding(vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // New Custom Node Anchoring Dialog Overlay
        AnimatedVisibility(
            visible = isCreatingNode,
            enter = scaleIn() + fadeIn(),
            exit = scaleOut() + fadeOut(),
            modifier = Modifier.align(Alignment.Center)
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .wrapContentHeight()
                    .padding(16.dp)
                    .border(BorderStroke(1.dp, Color(0x2BFFFFFF)), RoundedCornerShape(24.dp))
                    .testTag("create_node_dialog"),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xF10F172E))
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "🛰️ ANCHOR STELLAR NODE",
                        style = MaterialTheme.typography.titleMedium,
                        color = ElectricCyan,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Anchor a new DSA note draft onto star-map coordinates",
                        style = MaterialTheme.typography.labelSmall,
                        color = StarSilver
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    OutlinedTextField(
                        value = newTitle,
                        onValueChange = { newTitle = it },
                        label = { Text("Note Title") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("new_node_title"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ElectricCyan,
                            unfocusedBorderColor = Color(0x1AFFFFFF)
                        ),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Category Toggle Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { newCategory = "Algorithm Concept" },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (newCategory == "Algorithm Concept") ElectricCyan else Color(0x1AFFFFFF)
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Concept", fontSize = 11.sp, color = if (newCategory == "Algorithm Concept") MidnightBlue else StarWhite)
                        }

                        Button(
                            onClick = { newCategory = "Article Draft" },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (newCategory == "Article Draft") CyberPink else Color(0x1AFFFFFF)
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Draft", fontSize = 11.sp, color = StarWhite)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = newContent,
                        onValueChange = { newContent = it },
                        label = { Text("Note Content / Socratic Space Draft") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                            .testTag("new_node_content"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ElectricCyan,
                            unfocusedBorderColor = Color(0x1AFFFFFF)
                        )
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { isCreatingNode = false },
                            modifier = Modifier.weight(1f),
                            border = BorderStroke(1.dp, Color(0x33FFFFFF)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = StarWhite)
                        ) {
                            Text("Abort")
                        }

                        Button(
                            onClick = {
                                if (newTitle.isNotBlank()) {
                                    val newId = (notes.size + 1).toString()
                                    // Connect to the nearest existing node automatically to draw the line
                                    var nearestId = "1"
                                    var minDist = Float.MAX_VALUE
                                    notes.forEach { note ->
                                        val dist = sqrt((note.x - tapX).pow(2) + (note.y - tapY).pow(2))
                                        if (dist < minDist) {
                                            minDist = dist
                                            nearestId = note.id
                                        }
                                    }
                                    
                                    val newNode = CosmicNote(
                                        id = newId,
                                        title = newTitle,
                                        category = newCategory,
                                        content = newContent.ifBlank { "🛸 Floating draft of $newTitle." },
                                        x = tapX,
                                        y = tapY,
                                        connections = nearestId
                                    )
                                    viewModel.insertNote(newNode)
                                    
                                    // Reset fields
                                    newTitle = ""
                                    newContent = ""
                                    isCreatingNode = false
                                }
                            },
                            enabled = newTitle.isNotBlank(),
                            modifier = Modifier.weight(1.5f),
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan)
                        ) {
                            Text("Anchor Node", color = MidnightBlue, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
