package com.example.ui.dashboard

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.FormatListBulleted
import androidx.compose.material.icons.filled.OfflineBolt
import androidx.compose.material.icons.filled.OpenInBrowser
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.auth.AuthManager
import com.example.data.ChessPiece
import com.example.data.DsaTopic
import com.example.data.LeetCodeProblem
import com.example.ui.theme.CyberPink
import com.example.ui.theme.DeepSpaceBlue
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.MidnightBlue
import com.example.ui.theme.NebulaPurple
import com.example.ui.theme.StarGold
import com.example.ui.theme.StarSilver
import com.example.ui.theme.StarWhite

@Composable
fun ChessboardScreen(
    viewModel: CosmicGambitViewModel,
    modifier: Modifier = Modifier
) {
    val problems by viewModel.allProblems.collectAsState()
    val solvedProblems by viewModel.solvedProblems.collectAsState()
    val selectedTopicId by viewModel.selectedTopicId.collectAsState()
    val authState by AuthManager.authState.collectAsState()
    val topicStatuses by viewModel.allTopicStatuses.collectAsState()
    val statusMap = topicStatuses.associateBy { it.topicId }
 
    // Determine current highlighted topic details
    val currentTopic = DsaTopic.values().find { it.id == selectedTopicId } ?: DsaTopic.ARRAYS
    val topicProblems = problems.filter { it.topicId == selectedTopicId }
 
    // Chessboard completion mapping (Check if at least one problem is solved in each topic)
    val completedTopicIds = DsaTopic.values().filter { topic ->
        problems.any { it.topicId == topic.id && it.solved }
    }.map { it.id }.toSet()
 
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Upper Progress Stats banner
        item {
            ProgressionBanner(
                solvedCount = solvedProblems.size,
                totalCount = problems.size,
                constellationCount = completedTopicIds.size,
                isLocal = authState.isLocalSimulation,
                username = authState.localUsername
            )
        }
 
        // Interactive DSA Topic Roadmap Hub (Highly productive replacement for 8x8 Chessboard)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "ACTIVE LEARNING ROADMAP",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = ElectricCyan,
                    letterSpacing = 1.sp
                )

                val topics = DsaTopic.values()
                for (i in topics.indices step 2) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        for (j in 0..1) {
                            val topicIndex = i + j
                            if (topicIndex < topics.size) {
                                val topic = topics[topicIndex]
                                val isSelected = topic.id == selectedTopicId
                                val currentTopicProblems = problems.filter { it.topicId == topic.id }
                                val solvedCount = currentTopicProblems.count { it.solved }
                                val totalCount = currentTopicProblems.size
                                val progress = if (totalCount > 0) solvedCount.toFloat() / totalCount else 0f
                                
                                val status = statusMap[topic.id]
                                val statusText = when {
                                    status?.completed == true -> "COMPLETED"
                                    status?.done == true -> "DONE"
                                    status?.process == true -> "IN PROCESS"
                                    else -> "TO DO"
                                }
                                val statusColor = when {
                                    status?.completed == true -> CyberPink
                                    status?.done == true -> NebulaPurple
                                    status?.process == true -> StarGold
                                    else -> ElectricCyan
                                }

                                val themeColor = Color(android.graphics.Color.parseColor(topic.pieceColor))

                                Card(
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("dashboard_topic_card_${topic.id}")
                                        .clickable { viewModel.selectTopic(topic.id) },
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isSelected) Color(0x1CFFFFFF) else Color(0x0AFFFFFF)
                                    ),
                                    border = BorderStroke(
                                        width = if (isSelected) 2.dp else 1.dp,
                                        color = if (isSelected) themeColor else Color(0x15FFFFFF)
                                    )
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            // Topic piece symbol in glowing circle
                                            Box(
                                                modifier = Modifier
                                                    .size(28.dp)
                                                    .clip(CircleShape)
                                                    .background(themeColor.copy(alpha = 0.15f))
                                                    .border(1.dp, themeColor, CircleShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = topic.piece.symbol,
                                                    fontSize = 14.sp,
                                                    color = themeColor,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }

                                            // Status Badge
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(4.dp))
                                                    .background(statusColor.copy(alpha = 0.12f))
                                                    .border(0.5.dp, statusColor.copy(alpha = 0.3f), RoundedCornerShape(4.dp))
                                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                                            ) {
                                                Text(
                                                    text = statusText,
                                                    fontSize = 8.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = statusColor
                                                )
                                            }
                                        }

                                        Text(
                                            text = topic.title,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = StarWhite
                                        )

                                        // Progress bar & numeric label
                                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(
                                                    text = "Solved",
                                                    fontSize = 9.sp,
                                                    color = Color.Gray
                                                )
                                                Text(
                                                    text = "$solvedCount/$totalCount",
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = StarGold
                                                )
                                            }
                                            LinearProgressIndicator(
                                                progress = { progress },
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(4.dp)
                                                    .clip(CircleShape),
                                                color = themeColor,
                                                trackColor = Color(0x12FFFFFF)
                                            )
                                        }
                                    }
                                }
                            } else {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
 
        // Active highlighted topic info
        item {
            TopicHeaderCard(topic = currentTopic, completed = completedTopicIds.contains(currentTopic.id))
        }
 
        // Problem checklist for selected topic
        items(topicProblems, key = { it.id }) { problem ->
            ProblemItemRow(
                problem = problem,
                onSolvedToggle = { viewModel.toggleProblemSolved(problem) },
                onLaunchWebView = {
                    viewModel.setActiveProblem(problem)
                    viewModel.setTab(1) // Switches to WebView
                },
                onTrackStatus = {
                    viewModel.setActiveProblem(problem)
                    viewModel.setTab(3) // Switches to Topics tab (index 3)
                }
            )
        }
    }
}
 
@Composable
fun ProgressionBanner(
    solvedCount: Int,
    totalCount: Int,
    constellationCount: Int,
    isLocal: Boolean,
    username: String
) {
    val progressPercent = if (totalCount > 0) (solvedCount.toFloat() / totalCount.toFloat()) else 0f
     
    // Chess Rank system depending on LeetCode solving density
    val chessRank = when {
        solvedCount >= 20 -> "🌌 cosmic Grandmaster (2400 ELO)"
        solvedCount >= 12 -> "♞ Stellar Candidate Master (2000 ELO)"
        solvedCount >= 6 -> "♖ Nebula Expert (1600 ELO)"
        solvedCount >= 2 -> "♟ Star Cadet (1200 ELO)"
        else -> "☄️ Chess Apprentice (800 ELO)"
    }
 
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0x0DFFFFFF)), // glass bg white/5
        border = BorderStroke(1.dp, Color(0x1AFFFFFF)) // glass border white/10
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Simulator banner if in local mode
            if (isLocal) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(CyberPink.copy(alpha = 0.15f))
                        .border(BorderStroke(1.dp, CyberPink.copy(alpha = 0.3f)), RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.OfflineBolt,
                        contentDescription = "Offline Mode",
                        tint = CyberPink,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "🚀 SECURE LOCAL SPACE SIMULATOR (OFFLINE ON)",
                        style = MaterialTheme.typography.labelMedium,
                        color = CyberPink,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
 
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Welcome, $username",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = StarWhite
                    )
                    Text(
                        text = "RANK: $chessRank",
                        style = MaterialTheme.typography.labelSmall,
                        color = ElectricCyan,
                        fontWeight = FontWeight.Bold
                    )
                }
                 
                Box(
                    modifier = Modifier
                        .background(Color(0x1AFFFFFF), CircleShape) // glass bg white/10
                        .border(1.dp, Color(0x33FFFFFF), CircleShape)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "$solvedCount / $totalCount SOLVED",
                        style = MaterialTheme.typography.labelMedium,
                        color = StarGold,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
 
            Spacer(modifier = Modifier.height(14.dp))
 
            // Progress bar
            LinearProgressIndicator(
                progress = { progressPercent },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = ElectricCyan,
                trackColor = Color(0x1AFFFFFF) // frosted trail
            )
 
            Spacer(modifier = Modifier.height(10.dp))
 
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Constellations Unified: $constellationCount / 8",
                    style = MaterialTheme.typography.bodySmall,
                    color = StarSilver
                )
                Text(
                    text = "${(progressPercent * 100).toInt()}% Unlocked",
                    style = MaterialTheme.typography.bodySmall,
                    color = ElectricCyan,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
 
@Composable
fun ChessBoardGrid(
    completedTopicIds: Set<String>,
    selectedTopicId: String,
    onTopicClick: (String) -> Unit
) {
    val ranks = 8 downTo 1
    val files = 'A'..'H'
 
    // Interactive blinking glow for unlocked chess pieces
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val alphaPulse by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )
 
    Column(modifier = Modifier.fillMaxSize()) {
        for (rank in ranks) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                // Find if there is a topic mapped to this specific board rank
                val topicForRank = DsaTopic.values().find { it.rank == rank }
                val isTopicCompleted = topicForRank != null && completedTopicIds.contains(topicForRank.id)
                val isRowSelected = topicForRank != null && selectedTopicId == topicForRank.id
 
                for (colIndex in 0..7) {
                    val file = files.elementAt(colIndex)
                    val isLightSquare = (rank + colIndex) % 2 != 0
                     
                    // Base square background
                    val squareColor = when {
                        isRowSelected -> Color(0x33818CF8) // glowing translucent indigo
                        isLightSquare -> Color(0x1AFFFFFF) // translucent lighter glass
                        else -> Color(0x0DFFFFFF) // translucent darker glass
                    }
 
                    // Border highlighting to show connected constellations
                    val borderModifier = when {
                        isRowSelected -> Modifier.border(1.dp, CyberPink, RoundedCornerShape(1.dp))
                        isTopicCompleted -> Modifier.border(0.5.dp, ElectricCyan.copy(alpha = 0.5f), RoundedCornerShape(1.dp))
                        else -> Modifier.border(0.2.dp, Color(0x0DFFFFFF), RoundedCornerShape(1.dp))
                    }
 
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .background(squareColor)
                            .then(borderModifier)
                            .clickable {
                                if (topicForRank != null) {
                                    onTopicClick(topicForRank.id)
                                }
                            }
                            .testTag("square_${file}${rank}"),
                        contentAlignment = Alignment.Center
                    ) {
                        // Place a chess piece in its strategic cell on the rank
                        val placePieceHere = shouldPlacePiece(rank, colIndex, topicForRank?.piece)
                        if (placePieceHere != null) {
                            val pieceColorState by animateColorAsState(
                                targetValue = if (isTopicCompleted) ElectricCyan else StarSilver.copy(alpha = 0.5f),
                                label = "color"
                            )
                            val sizeMultiplier = if (isTopicCompleted) 22.sp else 16.sp
                            val pulsingAlpha = if (isTopicCompleted) alphaPulse else 1f
 
                            Text(
                                text = placePieceHere.symbol,
                                color = pieceColorState,
                                fontSize = sizeMultiplier,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .alpha(pulsingAlpha)
                                    .testTag("chess_piece_${file}${rank}")
                            )
                        }
 
                        // Super subtle coordinate label in the bottom corner of squares
                        if (colIndex == 0) {
                            Text(
                                text = "$rank",
                                color = StarSilver.copy(alpha = 0.4f),
                                fontSize = 8.sp,
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(2.dp),
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                        if (rank == 1) {
                            Text(
                                text = "$file",
                                color = StarSilver.copy(alpha = 0.4f),
                                fontSize = 8.sp,
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(2.dp),
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }
            }
        }
    }
}
 
// Maps chess piece placement strategically on ranks
fun shouldPlacePiece(rank: Int, colIndex: Int, piece: ChessPiece?): ChessPiece? {
    if (piece == null) return null
    return when (piece) {
        ChessPiece.ROOK -> if (colIndex == 0 || colIndex == 7) piece else null
        ChessPiece.KNIGHT -> if (colIndex == 1 || colIndex == 6) piece else null
        ChessPiece.BISHOP -> if (colIndex == 2 || colIndex == 5) piece else null
        ChessPiece.QUEEN -> if (colIndex == 3) piece else null
        ChessPiece.KING -> if (colIndex == 4) piece else null
        ChessPiece.PAWN -> if (colIndex == 0 || colIndex == 2 || colIndex == 4 || colIndex == 6 || colIndex == 7) piece else null
        ChessPiece.STAR -> if (colIndex == 3 || colIndex == 4) piece else null
        ChessPiece.PORTAL -> if (colIndex == 2 || colIndex == 5) piece else null
    }
}
 
@Composable
fun TopicHeaderCard(topic: DsaTopic, completed: Boolean) {
    val gradientColors = if (completed) {
        listOf(ElectricCyan.copy(alpha = 0.25f), Color(0x1AFFFFFF))
    } else {
        listOf(Color(0x0DFFFFFF), Color(0x1AFFFFFF))
    }
 
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Brush.horizontalGradient(gradientColors))
            .border(
                1.dp,
                if (completed) ElectricCyan.copy(alpha = 0.6f) else Color(0x1AFFFFFF),
                RoundedCornerShape(20.dp)
            )
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .background(Color(0x1AFFFFFF), CircleShape)
                    .border(
                        1.dp,
                        if (completed) ElectricCyan else Color(0x33FFFFFF),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = topic.piece.symbol,
                    color = if (completed) ElectricCyan else StarWhite,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }
 
            Spacer(modifier = Modifier.width(14.dp))
 
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = topic.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = StarWhite,
                        fontWeight = FontWeight.Bold
                    )
                    if (completed) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Topic Cleared",
                            tint = ElectricCyan,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = topic.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = StarSilver
                )
            }
        }
    }
}
 
@Composable
fun ProblemItemRow(
    problem: LeetCodeProblem,
    onSolvedToggle: () -> Unit,
    onLaunchWebView: () -> Unit,
    onTrackStatus: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .testTag("problem_card_${problem.id}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (problem.solved) Color(0x14818CF8) else Color(0x0DFFFFFF)
        ),
        border = BorderStroke(
            1.dp,
            if (problem.solved) ElectricCyan.copy(alpha = 0.4f) else Color(0x1AFFFFFF)
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = problem.solved,
                        onCheckedChange = { onSolvedToggle() },
                        colors = CheckboxDefaults.colors(
                            checkedColor = ElectricCyan,
                            uncheckedColor = StarSilver,
                            checkmarkColor = Color.Black
                        ),
                        modifier = Modifier.testTag("checkbox_${problem.id}")
                    )
 
                    Spacer(modifier = Modifier.width(8.dp))
 
                    Column {
                        Text(
                            text = "${problem.number}. ${problem.title}",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold,
                            color = if (problem.solved) ElectricCyan else StarWhite
                        )
                        
                        Spacer(modifier = Modifier.height(4.dp))
                        // Difficulty badge
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(problem.getDifficultyColor().copy(alpha = 0.15f))
                                .border(BorderStroke(1.dp, problem.getDifficultyColor().copy(alpha = 0.3f)), RoundedCornerShape(6.dp))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = problem.difficulty,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = problem.getDifficultyColor()
                            )
                        }
                    }
                }
            }
 
            Spacer(modifier = Modifier.height(14.dp))
 
            // Action row buttons: Launch Apna WebView or Consult Socratic AI
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0x1AFFFFFF)) // Glass button
                        .border(BorderStroke(1.dp, Color(0x1AFFFFFF)), RoundedCornerShape(12.dp))
                        .clickable { onLaunchWebView() }
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.OpenInBrowser,
                        contentDescription = "Open Apna College",
                        tint = ElectricCyan,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "LAUNCH WEB",
                        color = ElectricCyan,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
 
                Spacer(modifier = Modifier.width(10.dp))
 
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0x1A818CF8)) // Indigo glass action button
                        .border(BorderStroke(1.dp, Color(0x33818CF8)), RoundedCornerShape(12.dp))
                        .clickable { onTrackStatus() }
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.FormatListBulleted,
                        contentDescription = "Track Status",
                        tint = StarGold,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "TRACK STATUS",
                        color = StarWhite,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
