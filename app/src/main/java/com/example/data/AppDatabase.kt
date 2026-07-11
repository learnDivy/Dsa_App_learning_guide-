package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

@Dao
interface ProblemDao {
    @Query("SELECT * FROM leetcode_problems ORDER BY number ASC")
    fun getAllProblems(): Flow<List<LeetCodeProblem>>

    @Query("SELECT * FROM leetcode_problems WHERE topicId = :topicId ORDER BY number ASC")
    fun getProblemsByTopic(topicId: String): Flow<List<LeetCodeProblem>>

    @Query("SELECT * FROM leetcode_problems WHERE solved = 1")
    fun getSolvedProblems(): Flow<List<LeetCodeProblem>>

    @Query("SELECT * FROM leetcode_problems WHERE id = :id LIMIT 1")
    suspend fun getProblemById(id: Int): LeetCodeProblem?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProblem(problem: LeetCodeProblem)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProblems(problems: List<LeetCodeProblem>)

    @Query("UPDATE leetcode_problems SET solved = :solved, pastedCode = :code, timestamp = :timestamp WHERE id = :id")
    suspend fun updateProblemSolvedStatus(id: Int, solved: Boolean, code: String, timestamp: Long)

    @Query("UPDATE leetcode_problems SET aiHintCount = aiHintCount + 1 WHERE id = :id")
    suspend fun incrementHintCount(id: Int)
}

@Dao
interface NoteDao {
    @Query("SELECT * FROM cosmic_notes")
    fun getAllNotes(): Flow<List<CosmicNote>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotes(notes: List<CosmicNote>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: CosmicNote)

    @Query("UPDATE cosmic_notes SET content = :content WHERE id = :id")
    suspend fun updateNoteContent(id: String, content: String)
}

@Dao
interface TopicStatusDao {
    @Query("SELECT * FROM topic_statuses")
    fun getAllTopicStatuses(): Flow<List<TopicStatus>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTopicStatuses(statuses: List<TopicStatus>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTopicStatus(status: TopicStatus)
}

@Database(entities = [LeetCodeProblem::class, CosmicNote::class, TopicStatus::class], version = 3, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun problemDao(): ProblemDao
    abstract fun noteDao(): NoteDao
    abstract fun topicStatusDao(): TopicStatusDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "cosmic_gambit_db"
                )
                .addCallback(AppDatabaseCallback(scope))
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class AppDatabaseCallback(
        private val scope: CoroutineScope
    ) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch(Dispatchers.IO) {
                    populateDatabase(database.problemDao(), database.noteDao(), database.topicStatusDao())
                }
            }
        }

        suspend fun populateDatabase(dao: ProblemDao, noteDao: NoteDao, topicStatusDao: TopicStatusDao) {
            val initialProblems = listOf(
                // Arrays
                LeetCodeProblem(number = 1, title = "Two Sum", difficulty = "Easy", topicId = "arrays"),
                LeetCodeProblem(number = 53, title = "Maximum Subarray (Kadane's)", difficulty = "Medium", topicId = "arrays"),
                LeetCodeProblem(number = 121, title = "Best Time to Buy & Sell Stock", difficulty = "Easy", topicId = "arrays"),
                LeetCodeProblem(number = 152, title = "Maximum Product Subarray", difficulty = "Medium", topicId = "arrays"),
                LeetCodeProblem(number = 15, title = "3Sum", difficulty = "Medium", topicId = "arrays"),

                // Strings
                LeetCodeProblem(number = 242, title = "Valid Anagram", difficulty = "Easy", topicId = "strings"),
                LeetCodeProblem(number = 20, title = "Valid Parentheses", difficulty = "Easy", topicId = "strings"),
                LeetCodeProblem(number = 3, title = "Longest Substring Without Repeating", difficulty = "Medium", topicId = "strings"),
                LeetCodeProblem(number = 49, title = "Group Anagrams", difficulty = "Medium", topicId = "strings"),

                // Linked Lists
                LeetCodeProblem(number = 206, title = "Reverse Linked List", difficulty = "Easy", topicId = "linked_lists"),
                LeetCodeProblem(number = 141, title = "Linked List Cycle Detection", difficulty = "Easy", topicId = "linked_lists"),
                LeetCodeProblem(number = 21, title = "Merge Two Sorted Lists", difficulty = "Easy", topicId = "linked_lists"),
                LeetCodeProblem(number = 19, title = "Remove Nth Node From End", difficulty = "Medium", topicId = "linked_lists"),

                // Stacks & Queues
                LeetCodeProblem(number = 225, title = "Implement Stack using Queues", difficulty = "Easy", topicId = "stacks_queues"),
                LeetCodeProblem(number = 232, title = "Implement Queue using Stacks", difficulty = "Easy", topicId = "stacks_queues"),
                LeetCodeProblem(number = 155, title = "Min Stack Architecture", difficulty = "Medium", topicId = "stacks_queues"),
                LeetCodeProblem(number = 84, title = "Largest Rectangle in Histogram", difficulty = "Hard", topicId = "stacks_queues"),

                // Trees
                LeetCodeProblem(number = 104, title = "Maximum Depth of Binary Tree", difficulty = "Easy", topicId = "trees"),
                LeetCodeProblem(number = 226, title = "Invert Binary Tree", difficulty = "Easy", topicId = "trees"),
                LeetCodeProblem(number = 100, title = "Same Binary Tree", difficulty = "Easy", topicId = "trees"),
                LeetCodeProblem(number = 98, title = "Validate Binary Search Tree", difficulty = "Medium", topicId = "trees"),
                LeetCodeProblem(number = 102, title = "Binary Tree Level Order", difficulty = "Medium", topicId = "trees"),

                // Graphs
                LeetCodeProblem(number = 200, title = "Number of Islands", difficulty = "Medium", topicId = "graphs"),
                LeetCodeProblem(number = 133, title = "Clone Graph Map", difficulty = "Medium", topicId = "graphs"),
                LeetCodeProblem(number = 207, title = "Course Schedule (Topological Sort)", difficulty = "Medium", topicId = "graphs"),
                LeetCodeProblem(number = 787, title = "Cheapest Flights Within K Stops", difficulty = "Medium", topicId = "graphs"),

                // Recursion
                LeetCodeProblem(number = 78, title = "Subsets Generation", difficulty = "Medium", topicId = "recursion"),
                LeetCodeProblem(number = 46, title = "Permutations", difficulty = "Medium", topicId = "recursion"),
                LeetCodeProblem(number = 51, title = "N-Queens Constellation Solver", difficulty = "Hard", topicId = "recursion"),

                // Dynamic Programming
                LeetCodeProblem(number = 70, title = "Climbing Stairs Pathing", difficulty = "Easy", topicId = "dp"),
                LeetCodeProblem(number = 322, title = "Coin Change Optimization", difficulty = "Medium", topicId = "dp"),
                LeetCodeProblem(number = 300, title = "Longest Increasing Subsequence", difficulty = "Medium", topicId = "dp"),
                LeetCodeProblem(number = 1143, title = "Longest Common Subsequence", difficulty = "Medium", topicId = "dp")
            )
            dao.insertProblems(initialProblems)

            val initialNotes = listOf(
                CosmicNote(
                    id = "1",
                    title = "DP Subproblem Nebula",
                    category = "Algorithm Concept",
                    content = """
                        🌌 **DYNAMIC PROGRAMMING MEMOIZATION**
                        
                        Memoization is like caching the astronomical moves you have already calculated. 
                        In Chess, if you analyze a coordinate line once, you do not recalculate it from scratch; you record the evaluation.
                        
                        **Space Analogy**: Think of state variables like gravitational wells. Once you calculate the escape velocity for state ${'$'}(i, j)${'$'}, map it directly to prevent falling into an infinite loop black hole.
                        
                        **Java Core Implementation Pattern:**
                        ```java
                        int[][] memo = new int[m][n];
                        // Initialize with -1 sentinel state
                        Arrays.stream(memo).forEach(r -> Arrays.fill(r, -1));
                        ```
                        
                        Solving subproblems is how we bridge the astronomical scale of ${'$'}O(2^n) down to a stable ${'$'}O(n \cdot m) celestial orbit! 🚀
                    """.trimIndent(),
                    x = 0.25f,
                    y = 0.3f,
                    connections = "2,3"
                ),
                CosmicNote(
                    id = "2",
                    title = "Topological Constellations",
                    category = "Algorithm Concept",
                    content = """
                        ☄️ **GRAPH TOPOLOGICAL SORT (DFS & KAHN'S)**
                        
                        Topological Sort represents the chronological launching sequence of celestial missions.
                        You cannot launch the booster rocket before aligning the satellites!
                        
                        **Chess Analogy**: You must develop your minor pieces (Knights & Bishops) before organizing a coordinated middle-game attack.
                        
                        **Java Key Concept**:
                        Use a stack for DFS post-ordering or an in-degree array for Kahn's Breadth-First search.
                        
                        ```java
                        Queue<Integer> queue = new LinkedList<>();
                        for (int i = 0; i < numCourses; i++) {
                            if (inDegree[i] == 0) queue.add(i);
                        }
                        ```
                        
                        Ensure you watch for cycle constellations (directed cycles), which represent infinite loops of dependencies where launch is impossible! 🌌
                    """.trimIndent(),
                    x = 0.5f,
                    y = 0.15f,
                    connections = "1,4"
                ),
                CosmicNote(
                    id = "3",
                    title = "Binary Search Galactic Boundaries",
                    category = "Algorithm Concept",
                    content = """
                        🔭 **BINARY SEARCH & BOUNDARY PATTERNS**
                        
                        Searching an ordered galaxy requires halving the searchable space-time coordinate at each step. 
                        By looking at the median star, we can instantly discard an entire hemisphere of unviable planets.
                        
                        **Complexity**: ${'$'}O(\log N) — our search shrinks with exponential speed!
                        
                        **Socratic Checklist for Java code**:
                        1. Did you write `low + (high - low) / 2` to prevent binary integer overflow?
                        2. Are your pointers shifting correctly with `mid + 1` or `mid - 1` to prevent getting trapped in gravity locks?
                        
                        ```java
                        int mid = low + (high - low) / 2;
                        if (nums[mid] == target) return mid;
                        ```
                        
                        Keep your search boundaries aligned with cosmic precision! ♟️
                    """.trimIndent(),
                    x = 0.4f,
                    y = 0.5f,
                    connections = "1,5"
                ),
                CosmicNote(
                    id = "4",
                    title = "Recursion Escape Velocity",
                    category = "Algorithm Concept",
                    content = """
                        🌀 **RECURSION & BACKTRACKING HORIZONS**
                        
                        Recursion is the nesting of cosmic universes. Backtracking is the safety protocol to return home after exploring a dead-end star system.
                        
                        **Chess Analogy**: Calculating lines 5 moves ahead. You simulate the pawn charge, and if it fails, you "backtrack" the moves in your mind to try a knight maneuver instead.
                        
                        **The Critical Escape Condition**:
                        Without a base case, your execution stack frames accumulate mass until they collapse into a stack overflow black hole.
                        
                        ```java
                        // Escape base case
                        if (row == board.length) {
                            addConstellation(board);
                            return;
                        }
                        ```
                        
                        Always declare your escape coordinates first before engaging jump drives! 🚀
                    """.trimIndent(),
                    x = 0.75f,
                    y = 0.4f,
                    connections = "2,5"
                ),
                CosmicNote(
                    id = "5",
                    title = "Space-Chess DSA Analogies",
                    category = "Article Draft",
                    content = """
                        ✍️ **TECHNICAL ARTICLE DRAFT: CELESTIAL STRATEGY**
                        
                        Exploring the symmetric beauty of Chess algorithms and Astro-dynamics in software architecture:
                        
                        1. **Minimax Decision Trees**: The chess computer calculates moves as expanding planetary galaxies. Alpha-Beta pruning is like destroying unviable asteroid paths early.
                        2. **Nodes and Edges**: Star maps are literal vertices connected by lines. Navigating with Dijkstra's algorithm determines the shortest warp path across the galaxy.
                        3. **Linked List Orbits**: Pointer links hold lists in orbit. When you break a link, the node floats away into garbage-collected space unless immediately tethered.
                        
                        *Conclusion idea*: Competitive chess matches are solved using state space searches, identical to how space missions navigate gravity assist nodes.
                    """.trimIndent(),
                    x = 0.6f,
                    y = 0.75f,
                    connections = "3,4"
                )
            )
            noteDao.insertNotes(initialNotes)

            val initialStatuses = listOf(
                TopicStatus(topicId = "arrays", toDo = true, process = false, done = false, completed = false),
                TopicStatus(topicId = "strings", toDo = true, process = false, done = false, completed = false),
                TopicStatus(topicId = "linked_lists", toDo = true, process = false, done = false, completed = false),
                TopicStatus(topicId = "stacks_queues", toDo = true, process = false, done = false, completed = false),
                TopicStatus(topicId = "trees", toDo = true, process = false, done = false, completed = false),
                TopicStatus(topicId = "graphs", toDo = true, process = false, done = false, completed = false),
                TopicStatus(topicId = "recursion", toDo = true, process = false, done = false, completed = false),
                TopicStatus(topicId = "dp", toDo = true, process = false, done = false, completed = false)
            )
            topicStatusDao.insertTopicStatuses(initialStatuses)
        }
    }
}

class TopicStatusRepository(private val topicStatusDao: TopicStatusDao) {
    val allTopicStatuses: Flow<List<TopicStatus>> = topicStatusDao.getAllTopicStatuses()

    suspend fun updateTopicStatus(status: TopicStatus) {
        topicStatusDao.insertTopicStatus(status)
    }
}

class ProblemRepository(private val problemDao: ProblemDao) {
    val allProblems: Flow<List<LeetCodeProblem>> = problemDao.getAllProblems()
    val solvedProblems: Flow<List<LeetCodeProblem>> = problemDao.getSolvedProblems()

    fun getProblemsByTopic(topicId: String): Flow<List<LeetCodeProblem>> =
        problemDao.getProblemsByTopic(topicId)

    suspend fun getProblemById(id: Int): LeetCodeProblem? =
        problemDao.getProblemById(id)

    suspend fun updateProblemSolved(id: Int, solved: Boolean, code: String) {
        problemDao.updateProblemSolvedStatus(id, solved, code, System.currentTimeMillis())
    }

    suspend fun incrementHintCount(id: Int) {
        problemDao.incrementHintCount(id)
    }

    suspend fun insertProblem(problem: LeetCodeProblem) {
        problemDao.insertProblem(problem)
    }
}

class NoteRepository(private val noteDao: NoteDao) {
    val allNotes: Flow<List<CosmicNote>> = noteDao.getAllNotes()

    suspend fun insertNote(note: CosmicNote) {
        noteDao.insertNote(note)
    }

    suspend fun updateNoteContent(id: String, content: String) {
        noteDao.updateNoteContent(id, content)
    }
}

