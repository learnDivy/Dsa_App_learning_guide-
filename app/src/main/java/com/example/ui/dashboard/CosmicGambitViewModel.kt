package com.example.ui.dashboard

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.auth.AuthManager
import com.example.data.AppDatabase
import com.example.data.LeetCodeProblem
import com.example.data.ProblemRepository
import com.example.data.CosmicNote
import com.example.data.NoteRepository
import com.example.data.TopicStatus
import com.example.data.TopicStatusRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CosmicGambitViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ProblemRepository
    private val noteRepository: NoteRepository
    private val topicStatusRepository: TopicStatusRepository
    
    // UI Navigation tabs: 0 = Chessboard, 1 = Apna Hub, 2 = Notes, 3 = Topics, 4 = Auth/Profile
    private val _currentTab = MutableStateFlow(0)
    val currentTab: StateFlow<Int> = _currentTab

    // The currently highlighted DSA topic id on the dashboard (e.g. "arrays", "strings")
    private val _selectedTopicId = MutableStateFlow("arrays")
    val selectedTopicId: StateFlow<String> = _selectedTopicId

    // The active problem being sent to Socratic AI review
    private val _activeProblem = MutableStateFlow<LeetCodeProblem?>(null)
    val activeProblem: StateFlow<LeetCodeProblem?> = _activeProblem

    init {
        val database = AppDatabase.getDatabase(application, viewModelScope)
        repository = ProblemRepository(database.problemDao())
        noteRepository = NoteRepository(database.noteDao())
        topicStatusRepository = TopicStatusRepository(database.topicStatusDao())
    }

    // Expose all topic statuses as reactive state
    val allTopicStatuses: StateFlow<List<TopicStatus>> = topicStatusRepository.allTopicStatuses
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun updateTopicStatus(topicId: String, toDo: Boolean, process: Boolean, done: Boolean, completed: Boolean) {
        viewModelScope.launch {
            topicStatusRepository.updateTopicStatus(
                TopicStatus(
                    topicId = topicId,
                    toDo = toDo,
                    process = process,
                    done = done,
                    completed = completed
                )
            )
        }
    }

    // Expose all notes as reactive state
    val allNotes: StateFlow<List<CosmicNote>> = noteRepository.allNotes
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun updateNoteContent(id: String, content: String) {
        viewModelScope.launch {
            noteRepository.updateNoteContent(id, content)
        }
    }

    fun insertNote(note: CosmicNote) {
        viewModelScope.launch {
            noteRepository.insertNote(note)
        }
    }

    // Expose all problems as reactive state
    val allProblems: StateFlow<List<LeetCodeProblem>> = repository.allProblems
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Expose solved problems
    val solvedProblems: StateFlow<List<LeetCodeProblem>> = repository.solvedProblems
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun setTab(tabIndex: Int) {
        _currentTab.value = tabIndex
    }

    fun selectTopic(topicId: String) {
        _selectedTopicId.value = topicId
    }

    fun setActiveProblem(problem: LeetCodeProblem) {
        _activeProblem.value = problem
    }

    fun toggleProblemSolved(problem: LeetCodeProblem) {
        viewModelScope.launch {
            val updatedStatus = !problem.solved
            // If marked as solved, save a default Java template code snippet if empty
            val defaultCode = if (updatedStatus && problem.pastedCode.isBlank()) {
                getJavaTemplateForProblem(problem)
            } else {
                problem.pastedCode
            }
            repository.updateProblemSolved(problem.id, updatedStatus, defaultCode)
        }
    }

    fun updateProblemCode(problemId: Int, newCode: String) {
        viewModelScope.launch {
            val problem = repository.getProblemById(problemId)
            if (problem != null) {
                repository.updateProblemSolved(problem.id, problem.solved, newCode)
                _activeProblem.value = problem.copy(pastedCode = newCode)
            }
        }
    }

    private fun getJavaTemplateForProblem(problem: LeetCodeProblem): String {
        return when (problem.topicId) {
            "arrays" -> """
                // Solution for ${problem.title}
                class Solution {
                    public int[] twoSum(int[] nums, int target) {
                        // TODO: Implement contiguous array scan
                        return new int[]{};
                    }
                }
            """.trimIndent()
            "strings" -> """
                // Solution for ${problem.title}
                class Solution {
                    public boolean isAnagram(String s, String t) {
                        // TODO: Implement string character checks
                        return false;
                    }
                }
            """.trimIndent()
            "linked_lists" -> """
                // Solution for ${problem.title}
                /**
                 * Definition for singly-linked list.
                 * public class ListNode {
                 *     int val;
                 *     ListNode next;
                 *     ListNode(int x) { val = x; }
                 * }
                 */
                class Solution {
                    public ListNode reverseList(ListNode head) {
                        // TODO: Reverse node pointers
                        return null;
                    }
                }
            """.trimIndent()
            "dp" -> """
                // Solution for ${problem.title}
                class Solution {
                    public int climbStairs(int n) {
                        // TODO: Memoize optimal subproblems
                        return 0;
                    }
                }
            """.trimIndent()
            else -> """
                // Solution for ${problem.title}
                class Solution {
                    public void solve() {
                        // Enter your Java algorithm code
                    }
                }
            """.trimIndent()
        }
    }
}
