package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.CyberPink
import com.example.ui.theme.StarGold
import com.example.ui.theme.StarSilver
import androidx.compose.ui.graphics.Color

// Chess Pieces representing different DSA topics
enum class ChessPiece(val symbol: String, val label: String) {
    PAWN("♙", "Pawn"),
    KNIGHT("♘", "Knight"),
    BISHOP("♗", "Bishop"),
    ROOK("♖", "Rook"),
    QUEEN("♕", "Queen"),
    KING("♔", "King"),
    STAR("✦", "Stellar Peak"),
    PORTAL("🌀", "DP Portal")
}

// 8 Primary Java DSA topics mapping to chess columns/ranks for our Cosmic Chessboard
enum class DsaTopic(
    val id: String,
    val title: String,
    val piece: ChessPiece,
    val pieceColor: String,
    val rank: Int, // Chess board row (1-8)
    val description: String
) {
    ARRAYS("arrays", "Arrays & Vectors", ChessPiece.ROOK, "#00F2FE", 8, "The contiguous castle of memory grids."),
    STRINGS("strings", "Strings & Hashing", ChessPiece.PAWN, "#FFA500", 7, "Infantry streams of alphanumeric code."),
    LINKED_LISTS("linked_lists", "Linked Lists", ChessPiece.KNIGHT, "#F5007F", 6, "Dynamic nodes leaping through pointer memory."),
    STACKS_QUEUES("stacks_queues", "Stacks & Queues", ChessPiece.BISHOP, "#A5ABC0", 5, "Ordered structures processing diagonals of commands."),
    TREES("trees", "Trees & BSTs", ChessPiece.QUEEN, "#E0C3FC", 4, "Queen of hierarchical branches and recursive paths."),
    GRAPHS("graphs", "Graphs & Networks", ChessPiece.KING, "#90D5FF", 3, "The supreme king of interconnected nodes."),
    RECURSION("recursion", "Recursion & Backtracking", ChessPiece.STAR, "#FFD700", 2, "Stellar reflections and backtracking pathways."),
    DYNAMIC_PROGRAMMING("dp", "Dynamic Programming", ChessPiece.PORTAL, "#80FF00", 1, "The grandmaster of subproblem memoization.")
}

// Room Database Entity for local tracking
@Entity(tableName = "leetcode_problems")
data class LeetCodeProblem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val number: Int,
    val title: String,
    val difficulty: String, // "Easy", "Medium", "Hard"
    val topicId: String, // Maps to DsaTopic.id
    val solved: Boolean = false,
    val pastedCode: String = "",
    val aiHintCount: Int = 0,
    val notes: String = "",
    val timestamp: Long = System.currentTimeMillis()
) {
    // Helper to get Color based on difficulty
    fun getDifficultyColor(): Color {
        return when (difficulty.uppercase()) {
            "EASY" -> Color(0xFF00E676)
            "MEDIUM" -> Color(0xFFFFB300)
            "HARD" -> Color(0xFFFF5252)
            else -> StarSilver
        }
    }
}

// Firestore-compatible mirror models to easily sync progress to Cloud Firestore
data class FirestoreUserProgress(
    val userId: String = "",
    val email: String = "",
    val solvedProblemIds: List<Int> = emptyList(),
    val totalSolvedCount: Int = 0,
    val lastActiveTimestamp: Long = System.currentTimeMillis()
)

data class FirestoreProblemSubmission(
    val userId: String = "",
    val problemId: Int = 0,
    val topicId: String = "",
    val codeSnippet: String = "",
    val aiFeedback: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "cosmic_notes")
data class CosmicNote(
    @PrimaryKey val id: String,
    val title: String,
    val category: String, // "Algorithm Concept", "Article Draft"
    val content: String,
    val x: Float, // 0.0f to 1.0f
    val y: Float, // 0.0f to 1.0f
    val connections: String // Comma-separated IDs
)

@Entity(tableName = "topic_statuses")
data class TopicStatus(
    @PrimaryKey val topicId: String,
    val toDo: Boolean = true,
    val process: Boolean = false,
    val done: Boolean = false,
    val completed: Boolean = false
)

