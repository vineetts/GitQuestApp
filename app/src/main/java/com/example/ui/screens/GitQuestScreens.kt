@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.spring
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.ui.graphics.SolidColor
import com.example.data.local.*
import com.example.data.models.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.AppScreen
import com.example.ui.viewmodel.GitQuestViewModel
import com.example.ui.viewmodel.LiveGitState
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GitQuestAppContent(viewModel: GitQuestViewModel) {
    val screen by viewModel.currentScreen.collectAsState()
    val stats by viewModel.userStats.collectAsState()
    val newlyUnlockedAch by viewModel.newlyUnlockedAchievement.collectAsState()

    Box(modifier = Modifier.fillMaxSize()) {
        when (screen) {
            is AppScreen.Welcome -> WelcomeScreen(viewModel)
            is AppScreen.Dashboard -> DashboardScreen(viewModel, stats)
            is AppScreen.PathDetail -> PathDetailScreen(viewModel, stats)
            is AppScreen.LessonPlayer -> LessonPlayerScreen(viewModel, stats)
            is AppScreen.Achievements -> AchievementsScreen(viewModel)
            is AppScreen.GitGuide -> GitGuideScreen(viewModel)
        }

        // Newly Unlocked Achievement Popup
        if (newlyUnlockedAch != null) {
            AchievementUnlockDialog(
                achievement = newlyUnlockedAch!!,
                onDismiss = { viewModel.dismissAchievementNotification() }
            )
        }
    }
}

// =============================================================================
//  1. WELCOME / PROFILE SETUP SCREEN
// =============================================================================
@Composable
fun WelcomeScreen(viewModel: GitQuestViewModel) {
    var name by remember { mutableStateOf("") }
    var selectedPersona by remember { mutableStateOf("school") }

    val personas = listOf(
        Triple("school", "High School", "👨‍🏫 Ideal for CS class coursework & projects"),
        Triple("uni", "University Student", "🎓 Formatted for collaborative group assignments"),
        Triple("working", "Professional Dev", "💼 Focused on enterprise deployment strategies"),
        Triple("learner", "Lifelong Learner", "🚀 Broad, visual, and practical application")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(SpaceDark, SpaceDark.copy(alpha = 0.8f))
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // App Logo Icon
        Box(
            modifier = Modifier
                .size(100.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(Brush.radialGradient(listOf(GitQuestPrimary, SpaceCard)))
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Text("⎇", color = TerminalGreen, fontSize = 54.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "GitQuest",
            color = Color.White,
            fontSize = 36.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.SansSerif,
            letterSpacing = 1.sp
        )

        Text(
            text = "An educational RPG to master Git and GitHub.",
            color = TextSecondary,
            fontSize = 16.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Spacer(modifier = Modifier.height(36.dp))

        // Name input
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("What's your handle?", color = TextSecondary) },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = GitQuestPrimary,
                unfocusedBorderColor = SpaceCardBorder,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedContainerColor = SpaceCard,
                unfocusedContainerColor = SpaceCard
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("username_input"),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done)
        )

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            text = "Choose your path profile:",
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.align(Alignment.Start)
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Personas selection
        personas.forEach { (id, label, desc) ->
            val isSelected = selectedPersona == id
            Card(
                onClick = { selectedPersona = id },
                colors = CardDefaults.cardColors(
                    containerColor = if (isSelected) GitQuestSecondary.copy(alpha = 0.5f) else SpaceCard
                ),
                border = BorderStroke(
                    width = 2.dp,
                    color = if (isSelected) GitQuestPrimary else SpaceCardBorder
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
                    .testTag("persona_card_$id"),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = isSelected,
                        onClick = { selectedPersona = id },
                        colors = RadioButtonDefaults.colors(selectedColor = GitQuestPrimary)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = label,
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = desc,
                            color = TextSecondary,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(36.dp))

        Button(
            onClick = { viewModel.setupUser(name, selectedPersona) },
            colors = ButtonDefaults.buttonColors(containerColor = GitQuestPrimary),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .testTag("start_quest_button")
        ) {
            Text("Initialize Quest ⚡", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
    }
}

// =============================================================================
//  2. DASHBOARD SCREEN
// =============================================================================
@Composable
fun DashboardScreen(viewModel: GitQuestViewModel, stats: UserStatsEntity?) {
    if (stats == null) return

    val completedList by viewModel.completedLevels.collectAsState()
    val unlockedAch by viewModel.unlockedAchievements.collectAsState()

    val paths = listOf(
        viewModel.bundle.gameData["beginner"],
        viewModel.bundle.gameData["intermediate"],
        viewModel.bundle.gameData["expert"],
        viewModel.bundle.gameData["innovator"]
    ).filterNotNull()

    val totalXp = stats.xp
    val currentLevel = stats.level
    val nextLevelXpThreshold = currentLevel * 500
    val previousLevelXpThreshold = (currentLevel - 1) * 500
    val levelXpProgress = totalXp - previousLevelXpThreshold
    val levelXpPercentage = (levelXpProgress.toFloat() / 500f).coerceIn(0f, 1f)

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
        containerColor = SpaceDark,
        bottomBar = { DashboardBottomBar(viewModel, "dashboard") }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Profile Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Hello, ${stats.name}! 👋",
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Profile: ${stats.selectedPersona.uppercase()}",
                        color = GitPurple,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                IconButton(
                    onClick = { viewModel.resetGame() },
                    modifier = Modifier.testTag("reset_profile_button")
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = "Reset stats", tint = GitOrange)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Level Progress Card
            Card(
                colors = CardDefaults.cardColors(containerColor = SpaceCard),
                border = BorderStroke(1.dp, SpaceCardBorder),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Lvl $currentLevel",
                                color = TerminalGreen,
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "Git Explorer",
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Text(
                            text = "$totalXp total XP",
                            color = TextSecondary,
                            fontSize = 14.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    LinearProgressIndicator(
                        progress = { levelXpPercentage },
                        color = GitQuestPrimary,
                        trackColor = SpaceCardBorder,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(CircleShape)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${levelXpProgress}/500 XP to Level ${currentLevel + 1}",
                            color = TextSecondary,
                            fontSize = 12.sp
                        )
                        Text(
                            text = "${unlockedAch.size}/19 achievements",
                            color = GitPurple,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Learning Paths Title
            Text(
                text = "Learning Quests",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Learning Paths List
            paths.forEach { path ->
                val pathId = path.id
                val pathLevels = path.levels
                val completedCount = pathLevels.count { level -> completedList.any { it.levelId == level.id } }
                val progressFrac = if (pathLevels.isNotEmpty()) completedCount.toFloat() / pathLevels.size else 0f
                val pathColor = Color(android.graphics.Color.parseColor(path.color))

                Card(
                    onClick = { viewModel.selectPath(pathId) },
                    colors = CardDefaults.cardColors(containerColor = SpaceCard),
                    border = BorderStroke(1.dp, SpaceCardBorder),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                        .testTag("path_card_$pathId")
                ) {
                    Row(
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Path Icon circle
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(pathColor.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(path.icon, fontSize = 28.sp)
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = path.title,
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = path.subtitle,
                                color = TextSecondary,
                                fontSize = 13.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                LinearProgressIndicator(
                                    progress = { progressFrac },
                                    color = pathColor,
                                    trackColor = SpaceCardBorder,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(6.dp)
                                        .clip(CircleShape)
                                )
                                Spacer(modifier = Modifier.width(16.dp))
                                Text(
                                    text = "$completedCount/${pathLevels.size} Lvl",
                                    color = pathColor,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Quick Daily Quiz Widget
            Card(
                colors = CardDefaults.cardColors(containerColor = GitQuestSecondary.copy(alpha = 0.2f)),
                border = BorderStroke(1.dp, GitQuestPrimary.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Lightbulb, contentDescription = "Daily tip", tint = TerminalGreen)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Daily Challenge",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Which git command switches branches without changing any files, preserving unstaged work?",
                        color = TextPrimary,
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(
                            onClick = { viewModel.navigateTo(AppScreen.GitGuide) }
                        ) {
                            Text("Solve in Command Guide ➔", color = TerminalGreen)
                        }
                    }
                }
            }
        }
    }
}

// =============================================================================
//  3. PATH DETAIL (LEVEL LIST - DUOLINGO STYLE)
// =============================================================================
@Composable
fun PathDetailScreen(viewModel: GitQuestViewModel, stats: UserStatsEntity?) {
    if (stats == null) return

    val selectedPathId by viewModel.selectedPathId.collectAsState()
    val completedList by viewModel.completedLevels.collectAsState()

    val path = viewModel.bundle.gameData[selectedPathId] ?: return
    val pathColor = Color(android.graphics.Color.parseColor(path.color))

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
        containerColor = SpaceDark,
        topBar = {
            TopAppBar(
                title = { Text(path.title, color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { viewModel.navigateTo(AppScreen.Dashboard) }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SpaceDark),
                modifier = Modifier.testTag("path_top_bar")
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = path.subtitle,
                    color = TextSecondary,
                    fontSize = 15.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 24.dp)
                )
                Spacer(modifier = Modifier.height(24.dp))
            }

            itemsIndexed(path.levels) { index, level ->
                val isCompleted = completedList.any { it.levelId == level.id }
                // Level is unlocked if it's the first level, or if the previous level is completed
                val isUnlocked = index == 0 || completedList.any { it.levelId == path.levels[index - 1].id }

                // Align nodes left/right/center like Duolingo
                val alignmentOffset = when (index % 3) {
                    0 -> 0.dp
                    1 -> 40.dp
                    else -> (-40.dp)
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp)
                        .offset(x = alignmentOffset),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .clip(CircleShape)
                            .background(
                                if (isCompleted) pathColor
                                else if (isUnlocked) pathColor.copy(alpha = 0.25f)
                                else SpaceCardBorder
                            )
                            .border(
                                width = 3.dp,
                                color = if (isCompleted || isUnlocked) pathColor else SpaceCardBorder.copy(alpha = 0.5f),
                                shape = CircleShape
                            )
                            .clickable(enabled = isUnlocked) { viewModel.startLevel(level) }
                            .testTag("level_node_${level.id}"),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isCompleted) {
                            Icon(Icons.Default.Check, contentDescription = "Completed", tint = SpaceDark, modifier = Modifier.size(36.dp))
                        } else if (isUnlocked) {
                            Text(level.icon, fontSize = 32.sp)
                        } else {
                            Icon(Icons.Default.Lock, contentDescription = "Locked", tint = TextSecondary, modifier = Modifier.size(24.dp))
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Lvl ${level.num}: ${level.title}",
                        color = if (isUnlocked) Color.White else TextSecondary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.widthIn(max = 180.dp)
                    )
                    Text(
                        text = "+${level.xp} XP",
                        color = if (isUnlocked) pathColor else TextSecondary.copy(alpha = 0.5f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(48.dp))
            }
        }
    }
}

// =============================================================================
//  4. LESSON PLAYER SCREEN
// =============================================================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LessonPlayerScreen(viewModel: GitQuestViewModel, stats: UserStatsEntity?) {
    if (stats == null) return

    val activeLevel by viewModel.activeLevel.collectAsState()
    val currentStepIndex by viewModel.currentStepIndex.collectAsState()
    val liveGitState by viewModel.liveGitState.collectAsState()

    val level = activeLevel ?: return
    val step = level.steps.getOrNull(currentStepIndex) ?: return
    val progress = (currentStepIndex.toFloat() / level.steps.size.toFloat()).coerceIn(0f, 1f)

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
        containerColor = SpaceDark,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = level.title,
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Step ${currentStepIndex + 1} of ${level.steps.size}",
                            color = TextSecondary,
                            fontSize = 12.sp
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { viewModel.exitLevel() }) {
                        Icon(Icons.Default.Close, contentDescription = "Exit lesson", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SpaceDark)
            )
        },
        bottomBar = {
            LessonPlayerBottomBar(
                viewModel = viewModel,
                step = step,
                liveGitState = liveGitState
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            // Level progress bar
            LinearProgressIndicator(
                progress = { progress },
                color = GitQuestPrimary,
                trackColor = SpaceCardBorder,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape)
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Body rendering depending on Step Type
            Box(modifier = Modifier.weight(1f)) {
                when (step.type) {
                    "story" -> StoryStepView(step, stats)
                    "concept" -> ConceptStepView(step, stats, viewModel)
                    "quiz" -> QuizStepView(step, viewModel)
                    "terminal-practice", "interactive" -> TerminalPracticeStepView(step, viewModel, liveGitState)
                    "crisis" -> CrisisStepView(step, viewModel)
                    else -> DefaultStepView(step)
                }
            }
        }
    }
}

// Subcomponents for Steps
@Composable
fun StoryStepView(step: LessonStep, stats: UserStatsEntity?) {
    // Attempt to load lifestage context if present
    val lifestageContext = step.context ?: "Welcome to this lesson adventure!"

    Card(
        colors = CardDefaults.cardColors(containerColor = SpaceCard),
        border = BorderStroke(1.dp, SpaceCardBorder),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Narrative Character Avatar
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(GitQuestSecondary),
                contentAlignment = Alignment.Center
            ) {
                Text(step.icon ?: "🤖", fontSize = 48.sp)
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = step.title,
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Narrative Chat Bubble
            Card(
                colors = CardDefaults.cardColors(containerColor = SpaceDark),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, SpaceCardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = lifestageContext,
                    color = TextPrimary,
                    fontSize = 15.sp,
                    lineHeight = 22.sp,
                    modifier = Modifier.padding(16.dp)
                )
            }

            if (step.objective != null) {
                Spacer(modifier = Modifier.height(24.dp))
                Card(
                    colors = CardDefaults.cardColors(containerColor = GitQuestSecondary.copy(alpha = 0.2f)),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, GitQuestPrimary.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = step.objective!!,
                            color = GitPurple,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ConceptStepView(step: LessonStep, stats: UserStatsEntity?, viewModel: GitQuestViewModel) {
    val rawBody = step.body ?: ""
    val formattedBody = remember(rawBody) {
        // Simple HTML tags renderer for Compose Text
        rawBody
            .replace("<code>", "【")
            .replace("</code>", "】")
            .replace("<strong>", "*")
            .replace("</strong>", "*")
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = SpaceCard),
        border = BorderStroke(1.dp, SpaceCardBorder),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(step.icon ?: "📖", fontSize = 28.sp)
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = step.title,
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Body text
            Text(
                text = formattedBody,
                color = TextPrimary,
                fontSize = 15.sp,
                lineHeight = 22.sp
            )

            // Render custom diagrams if applicable
            if (step.diagram.isNotEmpty()) {
                Spacer(modifier = Modifier.height(24.dp))
                Text("Visual Flow:", color = GitPurple, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(8.dp))
                
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    step.diagram.forEachIndexed { idx, item ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(CircleShape)
                                    .background(SpaceDark)
                                    .border(1.dp, SpaceCardBorder, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(item.icon, fontSize = 24.sp)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(item.label, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            if (item.sub.isNotEmpty()) {
                                Text(item.sub, color = TextSecondary, fontSize = 10.sp)
                            }
                        }
                        if (idx < step.diagram.size - 1) {
                            Text(" ➔ ", color = TerminalGreen, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        }
                    }
                }
            }

            // Render Persona-Specific Examples ("Your World")
            if (stats != null) {
                // Find matching lifestage example key: beginner_b1_1
                val levelId = viewModel.activeLevel.value?.id ?: ""
                val stepIdx = viewModel.currentStepIndex.value
                val key = "${stats.selectedPersona}_${levelId}_$stepIdx"
                val personaExampleText = viewModel.bundle.lifestageExamples[key]
                
                if (personaExampleText != null) {
                    Spacer(modifier = Modifier.height(24.dp))
                    Card(
                        colors = CardDefaults.cardColors(containerColor = GitQuestSecondary.copy(alpha = 0.15f)),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, GitQuestPrimary.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("💡", fontSize = 16.sp)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("In Your World:", color = GitPurple, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(text = personaExampleText, color = TextPrimary, fontSize = 13.sp, lineHeight = 18.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun QuizStepView(step: LessonStep, viewModel: GitQuestViewModel) {
    val activeQuestion = step.questions.firstOrNull() ?: return
    val selectedAnswer by viewModel.selectedQuizAnswer.collectAsState()
    val isCorrect by viewModel.isQuizCorrect.collectAsState()

    Card(
        colors = CardDefaults.cardColors(containerColor = SpaceCard),
        border = BorderStroke(1.dp, SpaceCardBorder),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = "⚡ Knowledge Check",
                color = GitPurple,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = activeQuestion.q,
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(20.dp))

            activeQuestion.options.forEachIndexed { idx, option ->
                val isSelected = selectedAnswer == idx
                val optionBorderColor = if (isSelected) {
                    if (isCorrect == true) GitGreen else GitOrange
                } else SpaceCardBorder

                val optionBgColor = if (isSelected) {
                    if (isCorrect == true) GitGreen.copy(alpha = 0.1f) else GitOrange.copy(alpha = 0.1f)
                } else SpaceDark

                Card(
                    onClick = {
                        if (selectedAnswer == null) {
                            viewModel.selectQuizAnswer(idx, activeQuestion.correct)
                        }
                    },
                    colors = CardDefaults.cardColors(containerColor = optionBgColor),
                    border = BorderStroke(2.dp, optionBorderColor),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                        .testTag("quiz_option_$idx")
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${'A' + idx}.  $option",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            // Show explanation once answered
            if (selectedAnswer != null) {
                Spacer(modifier = Modifier.height(24.dp))
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (isCorrect == true) GitGreen.copy(alpha = 0.15f) else GitOrange.copy(alpha = 0.15f)
                    ),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, if (isCorrect == true) GitGreen else GitOrange),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = if (isCorrect == true) "🎉 Correct!" else "❌ Not quite!",
                            color = if (isCorrect == true) GitGreen else GitOrange,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = activeQuestion.explanation,
                            color = TextPrimary,
                            fontSize = 14.sp,
                            lineHeight = 20.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TerminalPracticeStepView(step: LessonStep, viewModel: GitQuestViewModel, liveGitState: LiveGitState) {
    val currentTaskIndex by viewModel.currentTaskIndex.collectAsState()
    val currentTask = step.tasks.getOrNull(currentTaskIndex)

    val logs by viewModel.terminalLogs.collectAsState()
    val terminalInput by viewModel.terminalInput.collectAsState()
    val coroutineScope = rememberCoroutineScope()
    val logListState = rememberScrollState()

    // Scroll to bottom on new terminal logs
    LaunchedEffect(logs.size) {
        logListState.animateScrollTo(logListState.maxValue)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Objective/Task Description Card
        if (currentTask != null) {
            Card(
                colors = CardDefaults.cardColors(containerColor = SpaceCard),
                border = BorderStroke(1.dp, GitQuestPrimary.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "MISSION TASK (${currentTaskIndex + 1}/${step.tasks.size}):",
                        color = GitPurple,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = currentTask.instruction,
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Hint: Run '${currentTask.command}'",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Live Git Graph Visualizer Panel
        Card(
            colors = CardDefaults.cardColors(containerColor = SpaceCard),
            border = BorderStroke(1.dp, SpaceCardBorder),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
        ) {
            Column(modifier = Modifier.padding(8.dp)) {
                Text(
                    text = "REACTIVE REPO GRAPH (HEAD: ${liveGitState.HEAD})",
                    color = GitPurple,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))

                if (!liveGitState.gitInitialized) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Uninitialized folder. Run 'git init' to track.",
                            color = TextSecondary,
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .horizontalScroll(rememberScrollState()),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Empty commits state
                        if (liveGitState.commits.isEmpty()) {
                            Text(
                                text = "Initialized but empty. Make your first commit! (git add . -> git commit)",
                                color = TextSecondary,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                modifier = Modifier.padding(8.dp)
                            )
                        } else {
                            liveGitState.commits.forEachIndexed { index, commit ->
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.padding(horizontal = 4.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (liveGitState.branches[liveGitState.HEAD] == commit.id) GitQuestPrimary
                                                    else GitQuestSecondary
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = commit.id,
                                                color = Color.White,
                                                fontSize = 9.sp,
                                                fontFamily = FontFamily.Monospace,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = commit.msg,
                                            color = Color.White,
                                            fontSize = 9.sp,
                                            maxLines = 1,
                                            fontFamily = FontFamily.SansSerif,
                                            modifier = Modifier.widthIn(max = 70.dp),
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    if (index < liveGitState.commits.size - 1) {
                                        Text("──", color = TerminalGreen, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Interactive Monospace Terminal Simulator
        Card(
            colors = CardDefaults.cardColors(containerColor = TerminalBlack),
            border = BorderStroke(1.dp, SpaceCardBorder),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                // Logs scrolling block
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(logListState)
                ) {
                    Column {
                        logs.forEach { log ->
                            Text(
                                text = log,
                                color = if (log.startsWith("\$")) Color.White else if (log.contains("🎯") || log.contains("✅")) TerminalGreen else TextPrimary,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 13.sp,
                                lineHeight = 18.sp,
                                modifier = Modifier.padding(vertical = 2.dp)
                            )
                        }
                    }
                }

                Divider(color = SpaceCardBorder, modifier = Modifier.padding(vertical = 8.dp))

                // Suggestion chips scrollbar
                if (currentTask != null) {
                    LazyRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 6.dp)
                    ) {
                        val suggestions = listOf("git status", "git log", "help", currentTask.command)
                        items(suggestions.distinct()) { suggestion ->
                            SuggestionChip(
                                onClick = { viewModel.executeTerminalCommand(suggestion) },
                                label = { Text(suggestion, color = TerminalGreen, fontFamily = FontFamily.Monospace, fontSize = 12.sp) },
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                        }
                    }
                }

                // Input Box
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("\$ ", color = TerminalGreen, fontFamily = FontFamily.Monospace, fontSize = 16.sp)
                    BasicTextField(
                        value = terminalInput,
                        onValueChange = { viewModel.onTerminalInputChange(it) },
                        textStyle = LocalTextStyle.current.copy(
                            color = Color.White,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 15.sp
                        ),
                        cursorBrush = SolidColor(TerminalGreen),
                        keyboardOptions = KeyboardOptions(
                            imeAction = ImeAction.Send
                        ),
                        keyboardActions = KeyboardActions(
                            onSend = {
                                if (terminalInput.isNotEmpty()) {
                                    viewModel.executeTerminalCommand(terminalInput)
                                }
                            }
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("terminal_input_field")
                    )

                    IconButton(
                        onClick = {
                            if (terminalInput.isNotEmpty()) {
                                viewModel.executeTerminalCommand(terminalInput)
                            }
                        },
                        enabled = terminalInput.isNotEmpty()
                    ) {
                        Icon(
                            Icons.Default.Send,
                            contentDescription = "Send command",
                            tint = if (terminalInput.isNotEmpty()) TerminalGreen else TextSecondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CrisisStepView(step: LessonStep, viewModel: GitQuestViewModel) {
    val selectedChoice by viewModel.selectedCrisisChoice.collectAsState()

    Card(
        colors = CardDefaults.cardColors(containerColor = SpaceDark),
        border = BorderStroke(3.dp, if (selectedChoice == null) GitOrange else if (selectedChoice?.outcome == "correct") GitGreen else GitOrange),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            // Alarm Title
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Warning, contentDescription = "Alarm", tint = GitOrange, modifier = Modifier.size(32.dp))
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "CRISIS INTERVENTION",
                    color = GitOrange,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = FontFamily.Monospace
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = step.title,
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Situation narrative bubble
            Card(
                colors = CardDefaults.cardColors(containerColor = SpaceCard),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, SpaceCardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = step.situation ?: "",
                    color = TextPrimary,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    modifier = Modifier.padding(16.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (selectedChoice == null) {
                Text(
                    text = "Choose your action:",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(10.dp))

                step.choices.forEachIndexed { index, choice ->
                    Card(
                        onClick = { viewModel.selectCrisisChoice(choice) },
                        colors = CardDefaults.cardColors(containerColor = SpaceCard),
                        border = BorderStroke(1.dp, SpaceCardBorder),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                            .testTag("crisis_choice_$index")
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = choice.label,
                                color = TerminalGreen,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = choice.desc,
                                color = TextSecondary,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            } else {
                val choice = selectedChoice!!
                val isSuccess = choice.outcome == "correct"

                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSuccess) GitGreen.copy(alpha = 0.15f) else GitOrange.copy(alpha = 0.15f)
                    ),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(2.dp, if (isSuccess) GitGreen else GitOrange),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(if (isSuccess) "🎉" else "🚨", fontSize = 24.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isSuccess) "SUCCESS RESOLUTION" else "CRITICAL DANGER!",
                                color = if (isSuccess) GitGreen else GitOrange,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = choice.result,
                            color = TextPrimary,
                            fontSize = 14.sp,
                            lineHeight = 22.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DefaultStepView(step: LessonStep) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text("Unknown step type: ${step.type}", color = Color.White)
    }
}

// Bottom bars for Lesson navigation
@Composable
fun LessonPlayerBottomBar(
    viewModel: GitQuestViewModel,
    step: LessonStep,
    liveGitState: LiveGitState
) {
    val currentStepIndex by viewModel.currentStepIndex.collectAsState()
    val activeLevel by viewModel.activeLevel.collectAsState()
    val level = activeLevel ?: return

    val selectedAnswer by viewModel.selectedQuizAnswer.collectAsState()
    val isQuizCorrect by viewModel.isQuizCorrect.collectAsState()
    val selectedCrisisChoice by viewModel.selectedCrisisChoice.collectAsState()
    val currentTaskIndex by viewModel.currentTaskIndex.collectAsState()

    // Control enable of Next step
    val isNextEnabled = when (step.type) {
        "story" -> true
        "concept" -> true
        "quiz" -> selectedAnswer != null && isQuizCorrect == true
        "terminal-practice", "interactive" -> currentTaskIndex >= step.tasks.size
        "crisis" -> selectedCrisisChoice != null
        else -> true
    }

    Surface(
        color = SpaceDark,
        border = BorderStroke(1.dp, SpaceCardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(
                onClick = { viewModel.exitLevel() }
            ) {
                Text("Quit Lesson", color = TextSecondary)
            }

            Button(
                onClick = { viewModel.nextStep() },
                enabled = isNextEnabled,
                colors = ButtonDefaults.buttonColors(
                    containerColor = GitQuestPrimary,
                    disabledContainerColor = SpaceCardBorder
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .width(140.dp)
                    .height(48.dp)
                    .testTag("lesson_next_button")
            ) {
                Text(
                    text = if (currentStepIndex >= level.steps.size - 1) "Complete! 🎓" else "Next Step ➔",
                    color = if (isNextEnabled) Color.White else TextSecondary,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// =============================================================================
//  5. ACHIEVEMENTS SCREEN
// =============================================================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AchievementsScreen(viewModel: GitQuestViewModel) {
    val achievements = viewModel.bundle.achievements
    val unlockedList by viewModel.unlockedAchievements.collectAsState()

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
        containerColor = SpaceDark,
        bottomBar = { DashboardBottomBar(viewModel, "achievements") },
        topBar = {
            TopAppBar(
                title = { Text("Unlocked Achievements", color = Color.White, fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SpaceDark)
            )
        }
    ) { innerPadding ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(achievements) { ach ->
                val isUnlocked = unlockedList.any { it.achievementId == ach.id }

                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (isUnlocked) SpaceCard else SpaceCard.copy(alpha = 0.4f)
                    ),
                    border = BorderStroke(
                        1.dp,
                        if (isUnlocked) GitQuestPrimary.copy(alpha = 0.6f) else SpaceCardBorder.copy(alpha = 0.3f)
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .testTag("achievement_card_${ach.id}")
                ) {
                    Column(
                        modifier = Modifier
                            .padding(12.dp)
                            .fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(if (isUnlocked) GitQuestSecondary else SpaceCardBorder.copy(alpha = 0.5f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = ach.icon,
                                fontSize = 24.sp,
                                modifier = Modifier.drawBehind {
                                    if (!isUnlocked) {
                                        // Draw a subtle lock symbol overlay or gray out
                                    }
                                }
                            )
                            if (!isUnlocked) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color.Black.copy(alpha = 0.4f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Lock, contentDescription = "Locked", tint = TextSecondary, modifier = Modifier.size(16.dp))
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = ach.name,
                            color = if (isUnlocked) Color.White else TextSecondary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = ach.desc,
                            color = TextSecondary,
                            fontSize = 11.sp,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            lineHeight = 14.sp,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

// =============================================================================
//  6. COMMAND GUIDE SCREEN
// =============================================================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GitGuideScreen(viewModel: GitQuestViewModel) {
    var searchQuery by remember { mutableStateOf("") }

    val commands = listOf(
        GitCommand("git init", "Initializes a brand-new local Git repository in the current folder, creating the hidden .git directory."),
        GitCommand("git status", "Displays the state of your working directory and staging area, highlighting tracked, untracked, and modified files."),
        GitCommand("git add <file>", "Stages a specific file's changes, preparing it to be included in the next commit snapshot."),
        GitCommand("git add .", "Stages ALL changes (modified, deleted, and untracked files) in the entire current directory and subdirectories."),
        GitCommand("git commit -m \"message\"", "Records a permanent snapshot of all staged files in the local repository history, with a descriptive message."),
        GitCommand("git log", "Displays a chronological list of commits made on the current branch, showing their hashes, authors, dates, and messages."),
        GitCommand("git branch <name>", "Creates a new branch pointer at your current commit. If run with no name, lists your local branches."),
        GitCommand("git checkout <branch>", "Switches your working directory to target another branch, updating your files to match that branch's snapshot."),
        GitCommand("git checkout -b <branch>", "Convenience shortcut that creates a brand-new branch and immediately switches to it in one command."),
        GitCommand("git switch -c <branch>", "Modern standard equivalent of git checkout -b; creates a new branch and switches to it safely."),
        GitCommand("git merge <branch>", "Integrates all history and commits from the target branch directly into your currently active branch."),
        GitCommand("git push origin <branch>", "Uploads and syncs all of your local branch's commits to your remote repository host (like GitHub)."),
        GitCommand("git pull origin <branch>", "Fetches and immediately merges all incoming commits from the remote repository branch into your local branch."),
        GitCommand("git stash", "Temporarily saves your half-finished, unstaged changes to a draft clipboard, cleaning your working directory."),
        GitCommand("git stash pop", "Restores your stashed changes back into your working directory, removing them from the stash draft clipboard."),
        GitCommand("git revert <commit-hash>", "Safely undoes a previous commit by creating a brand-new commit that applies the exact inverse changes."),
        GitCommand("git reset --hard <commit>", "Forcefully rewinds your branch pointer to a previous commit, completely erasing all uncommitted work.")
    )

    val filteredCommands = remember(searchQuery) {
        if (searchQuery.isEmpty()) commands
        else commands.filter {
            it.cmd.contains(searchQuery, ignoreCase = true) ||
            it.desc.contains(searchQuery, ignoreCase = true)
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
        containerColor = SpaceDark,
        bottomBar = { DashboardBottomBar(viewModel, "guide") },
        topBar = {
            TopAppBar(
                title = { Text("Git Cheat Sheet", color = Color.White, fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SpaceDark)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search command (e.g. stash, init)...", color = TextSecondary) },
                singleLine = true,
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TextSecondary) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = GitQuestPrimary,
                    unfocusedBorderColor = SpaceCardBorder,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedContainerColor = SpaceCard,
                    unfocusedContainerColor = SpaceCard
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("guide_search_bar")
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (filteredCommands.isEmpty()) {
                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Info, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("No matching commands found.", color = TextSecondary)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredCommands) { cmd ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = SpaceCard),
                            border = BorderStroke(1.dp, SpaceCardBorder),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = cmd.cmd,
                                    color = TerminalGreen,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = cmd.desc,
                                    color = TextPrimary,
                                    fontSize = 13.sp,
                                    lineHeight = 18.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// =============================================================================
//  7. DIALOGS & UTILS
// =============================================================================
@Composable
fun AchievementUnlockDialog(achievement: Achievement, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = GitQuestPrimary),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Incredible! 🚀", color = Color.White)
            }
        },
        title = {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Text("🏆 ACHIEVEMENT UNLOCKED!", color = TerminalGreen, fontSize = 16.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                Spacer(modifier = Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(GitQuestSecondary),
                    contentAlignment = Alignment.Center
                ) {
                    Text(achievement.icon, fontSize = 42.sp)
                }
            }
        },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Text(achievement.name, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                Spacer(modifier = Modifier.height(4.dp))
                Text(achievement.desc, color = TextPrimary, fontSize = 14.sp, textAlign = TextAlign.Center)
                Spacer(modifier = Modifier.height(8.dp))
                Text("+150 XP bonus awarded!", color = TerminalGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        },
        containerColor = SpaceCard,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.testTag("achievement_unlock_dialog")
    )
}

@Composable
fun DashboardBottomBar(viewModel: GitQuestViewModel, activeTab: String) {
    Surface(
        color = SpaceCard,
        border = BorderStroke(1.dp, SpaceCardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButtonWithLabel(
                onClick = { viewModel.navigateTo(AppScreen.Dashboard) },
                icon = Icons.Default.Home,
                label = "Dashboard",
                isActive = activeTab == "dashboard",
                testTag = "nav_tab_dashboard"
            )

            IconButtonWithLabel(
                onClick = { viewModel.navigateTo(AppScreen.Achievements) },
                icon = Icons.Default.EmojiEvents,
                label = "Awards",
                isActive = activeTab == "achievements",
                testTag = "nav_tab_achievements"
            )

            IconButtonWithLabel(
                onClick = { viewModel.navigateTo(AppScreen.GitGuide) },
                icon = Icons.Default.Book,
                label = "Guide",
                isActive = activeTab == "guide",
                testTag = "nav_tab_guide"
            )
        }
    }
}

@Composable
fun IconButtonWithLabel(
    onClick: () -> Unit,
    icon: ImageVector,
    label: String,
    isActive: Boolean,
    testTag: String
) {
    val activeColor = GitQuestPrimary
    val inactiveColor = TextSecondary

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .testTag(testTag)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (isActive) activeColor else inactiveColor,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            color = if (isActive) Color.White else inactiveColor,
            fontSize = 11.sp,
            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal
        )
    }
}
