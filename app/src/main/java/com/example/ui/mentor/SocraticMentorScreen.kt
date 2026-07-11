package com.example.ui.mentor

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.network.GeminiClient
import com.example.ui.theme.CyberPink
import com.example.ui.theme.DeepSpaceBlue
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.MidnightBlue
import com.example.ui.theme.NebulaPurple
import com.example.ui.theme.StarGold
import com.example.ui.theme.StarSilver
import com.example.ui.theme.StarWhite
import kotlinx.coroutines.launch

data class MentorMessage(
    val sender: String, // "Cadet" or "Socratic Gambit"
    val content: String,
    val isCode: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

@Composable
fun SocraticMentorScreen(
    initialProblemName: String = "General Java Code Review",
    initialCode: String = "",
    modifier: Modifier = Modifier
) {
    var problemName by remember { mutableStateOf(initialProblemName) }
    var pastedCode by remember { mutableStateOf(initialCode) }
    var userQuestion by remember { mutableStateOf("Why is my code failing or causing an infinite loop?") }
    var isLoading by remember { mutableStateOf(false) }

    val messages = remember {
        mutableStateListOf(
            MentorMessage(
                sender = "Socratic Gambit",
                content = "🌌 Greetings, Commander! I am your Socratic Chess Master. Paste your Java code here, point out your struggle, and let's examine your move sequence. I will guide your pointer without giving away the direct answers! ♟️♞"
            )
        )
    }

    val coroutineScope = rememberCoroutineScope()

    // Interactive buggy templates for CS students to test
    val buggyTemplates = listOf(
        BuggyTemplate(
            name = "Binary Search (Integer Overflow)",
            code = """
                public int binarySearch(int[] arr, int target) {
                    int low = 0;
                    int high = arr.length - 1;
                    while (low <= high) {
                        // BUG: Potential Integer Overflow!
                        int mid = (low + high) / 2; 
                        if (arr[mid] == target) return mid;
                        else if (arr[mid] < target) low = mid + 1;
                        else high = mid - 1;
                    }
                    return -1;
                }
            """.trimIndent(),
            question = "Why does this binary search crash or behave weirdly when sorting massive arrays?"
        ),
        BuggyTemplate(
            name = "Kadane's Array Max (All-Negatives Bug)",
            code = """
                public int maxSubArray(int[] nums) {
                    // BUG: Fails when nums contains only negative numbers!
                    int maxSoFar = 0; 
                    int maxEndingHere = 0;
                    for (int num : nums) {
                        maxEndingHere = maxEndingHere + num;
                        if (maxEndingHere < 0) maxEndingHere = 0;
                        if (maxSoFar < maxEndingHere) maxSoFar = maxEndingHere;
                    }
                    return maxSoFar;
                }
            """.trimIndent(),
            question = "My code returns 0 when the array is all negatives (e.g. [-2, -3, -1]). Why is Kadane breaking here?"
        ),
        BuggyTemplate(
            name = "Reverse Linked List (Cyclic Loop Bug)",
            code = """
                public ListNode reverseList(ListNode head) {
                    ListNode prev = null;
                    ListNode curr = head;
                    while (curr != null) {
                        ListNode nextTemp = curr.next;
                        curr.next = prev;
                        prev = curr;
                        curr = nextTemp;
                    }
                    // BUG: head's next is still linked, creating circular loop if not handled!
                    return prev;
                }
            """.trimIndent(),
            question = "When I traverse my reversed linked list, it triggers a memory OutOfMemoryError. Where is the loop?"
        )
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .padding(16.dp)
    ) {
        // Chat list and quick input screen
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Socratic Chat Display
            items(messages) { message ->
                ChatBubble(message)
            }

            item {
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "🌌 Buggy Java Templates (Test Socratic AI)",
                    style = MaterialTheme.typography.labelMedium,
                    color = StarSilver,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
            }

            // Buggy template row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    buggyTemplates.forEach { template ->
                        Button(
                            onClick = {
                                problemName = template.name
                                pastedCode = template.code
                                userQuestion = template.question
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0x1AFFFFFF)), // frosted
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp)
                                .border(BorderStroke(1.dp, Color(0x1AFFFFFF)), RoundedCornerShape(14.dp)),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(
                                text = template.name.substringBefore(" "),
                                fontSize = 11.sp,
                                color = StarWhite,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(14.dp))
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0x0DFFFFFF)), // glass bg white/5
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Color(0x1AFFFFFF), RoundedCornerShape(24.dp))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Code, contentDescription = null, tint = ElectricCyan)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "JAVA SOURCE CODE CONSOLE",
                                style = MaterialTheme.typography.labelMedium,
                                color = ElectricCyan,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = pastedCode,
                            onValueChange = { pastedCode = it },
                            placeholder = { Text("Paste your buggy Java code here...", color = StarSilver) },
                            textStyle = androidx.compose.ui.text.TextStyle(
                                fontFamily = FontFamily.Monospace,
                                fontSize = 12.sp,
                                color = StarWhite
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .testTag("code_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = ElectricCyan,
                                unfocusedBorderColor = Color(0x1AFFFFFF),
                                focusedContainerColor = Color(0x14000000), // dark translucent glass
                                unfocusedContainerColor = Color(0x14000000)
                            ),
                            shape = RoundedCornerShape(12.dp)
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.HelpOutline, contentDescription = null, tint = CyberPink)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "STAGED QUESTION",
                                style = MaterialTheme.typography.labelMedium,
                                color = CyberPink,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        OutlinedTextField(
                            value = userQuestion,
                            onValueChange = { userQuestion = it },
                            placeholder = { Text("Describe what is wrong or ask for a hint...", color = StarSilver) },
                            textStyle = androidx.compose.ui.text.TextStyle(fontSize = 13.sp, color = StarWhite),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("question_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CyberPink,
                                unfocusedBorderColor = Color(0x1AFFFFFF),
                                focusedContainerColor = Color(0x14000000),
                                unfocusedContainerColor = Color(0x14000000)
                            ),
                            shape = RoundedCornerShape(12.dp)
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = {
                                if (pastedCode.isBlank()) return@Button
                                isLoading = true
                                messages.add(MentorMessage("Cadet", "Code submitted for Socratic review on: $problemName.\nQuestion: $userQuestion"))
                                messages.add(MentorMessage("Cadet", pastedCode, isCode = true))

                                coroutineScope.launch {
                                    val feedback = GeminiClient.getSocraticHint(problemName, pastedCode, userQuestion)
                                    messages.add(MentorMessage("Socratic Gambit", feedback))
                                    isLoading = false
                                }
                            },
                            enabled = !isLoading && pastedCode.isNotBlank(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("submit_to_mentor"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CyberPink,
                                disabledContainerColor = Color(0x1AFFFFFF)
                            ),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(color = ElectricCyan, modifier = Modifier.size(24.dp))
                            } else {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = StarGold)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("INITIATE SOCRATIC REVIEW", fontWeight = FontWeight.Bold, color = StarWhite)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ChatBubble(message: MentorMessage) {
    val isSystem = message.sender == "Socratic Gambit"
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = if (isSystem) Arrangement.Start else Arrangement.End
    ) {
        if (isSystem) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(CyberPink)
                    .border(1.dp, ElectricCyan, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text("♞", color = StarWhite, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }
            Spacer(modifier = Modifier.width(8.dp))
        }

        Card(
            shape = RoundedCornerShape(
                topStart = 16.dp,
                topEnd = 16.dp,
                bottomStart = if (isSystem) 0.dp else 16.dp,
                bottomEnd = if (isSystem) 16.dp else 0.dp
            ),
            colors = CardDefaults.cardColors(
                containerColor = if (isSystem) Color(0x14FFFFFF) else Color(0x1A818CF8) // System is grey-glass, Cadet is indigo-glass
            ),
            modifier = Modifier
                .weight(1f, fill = false)
                .border(
                    1.dp,
                    if (isSystem) Color(0x1AFFFFFF) else Color(0x33818CF8), // subtle glowing white/10 vs subtle indigo/20 border
                    RoundedCornerShape(
                        topStart = 16.dp,
                        topEnd = 16.dp,
                        bottomStart = if (isSystem) 0.dp else 16.dp,
                        bottomEnd = if (isSystem) 16.dp else 0.dp
                    )
                )
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = message.sender,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isSystem) ElectricCyan else CyberPink,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 4.dp)
                )

                if (message.isCode) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0x1F000000)) // deep black glass
                            .padding(8.dp)
                            .border(0.5.dp, Color(0x1AFFFFFF), RoundedCornerShape(6.dp))
                    ) {
                        Text(
                            text = message.content,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            color = StarWhite
                        )
                    }
                } else {
                    Text(
                        text = message.content,
                        style = MaterialTheme.typography.bodyMedium,
                        color = StarWhite,
                        lineHeight = 20.sp
                    )
                }
            }
        }

        if (!isSystem) {
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(ElectricCyan)
                    .border(1.dp, CyberPink, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text("♟", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }
        }
    }
}

data class BuggyTemplate(
    val name: String,
    val code: String,
    val question: String
)

