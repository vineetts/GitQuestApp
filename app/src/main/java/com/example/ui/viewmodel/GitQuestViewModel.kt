package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.*
import com.example.data.models.*
import com.example.data.repository.GitQuestRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID

sealed class AppScreen {
    object Welcome : AppScreen()
    object Dashboard : AppScreen()
    object PathDetail : AppScreen()
    object LessonPlayer : AppScreen()
    object Achievements : AppScreen()
    object GitGuide : AppScreen()
}

data class LiveGitState(
    val folderExists: Boolean = false,
    val inFolder: Boolean = false,
    val gitInitialized: Boolean = false,
    val configName: String = "",
    val configEmail: String = "",
    val workingDirectoryFiles: List<String> = emptyList(),
    val stagedFiles: List<String> = emptyList(),
    val commits: List<CommitSim> = emptyList(),
    val branches: Map<String, String?> = mapOf("main" to null),
    val HEAD: String = "main",
    val remoteRepo: List<CommitSim> = emptyList()
)

class GitQuestViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: GitQuestRepository

    init {
        val database = GitQuestDatabase.getDatabase(application)
        repository = GitQuestRepository(application, database.gitQuestDao())
    }

    // Load static game data (bundles achievements, lessons, and examples once)
    val bundle = repository.getBundle()

    // --- Database states ---
    val userStats: StateFlow<UserStatsEntity?> = repository.userStats
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val completedLevels: StateFlow<List<CompletedLevelEntity>> = repository.completedLevels
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val unlockedAchievements: StateFlow<List<UnlockedAchievementEntity>> = repository.unlockedAchievements
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Local Screen & Session states ---
    private val _currentScreen = MutableStateFlow<AppScreen>(AppScreen.Welcome)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    private val _selectedPathId = MutableStateFlow<String>("beginner")
    val selectedPathId: StateFlow<String> = _selectedPathId.asStateFlow()

    private val _activeLevel = MutableStateFlow<LessonLevel?>(null)
    val activeLevel: StateFlow<LessonLevel?> = _activeLevel.asStateFlow()

    private val _currentStepIndex = MutableStateFlow(0)
    val currentStepIndex: StateFlow<Int> = _currentStepIndex.asStateFlow()

    // Step-specific interaction states
    private val _selectedQuizAnswer = MutableStateFlow<Int?>(null)
    val selectedQuizAnswer: StateFlow<Int?> = _selectedQuizAnswer.asStateFlow()

    private val _isQuizCorrect = MutableStateFlow<Boolean?>(null)
    val isQuizCorrect: StateFlow<Boolean?> = _isQuizCorrect.asStateFlow()

    private val _selectedCrisisChoice = MutableStateFlow<CrisisChoice?>(null)
    val selectedCrisisChoice: StateFlow<CrisisChoice?> = _selectedCrisisChoice.asStateFlow()

    // Terminal Practice States
    private val _terminalLogs = MutableStateFlow<List<String>>(listOf("GitQuest Terminal Simulator v1.0.0", "Type a command or tap a suggestion below."))
    val terminalLogs: StateFlow<List<String>> = _terminalLogs.asStateFlow()

    private val _terminalInput = MutableStateFlow("")
    val terminalInput: StateFlow<String> = _terminalInput.asStateFlow()

    private val _liveGitState = MutableStateFlow(LiveGitState())
    val liveGitState: StateFlow<LiveGitState> = _liveGitState.asStateFlow()

    private val _currentTaskIndex = MutableStateFlow(0)
    val currentTaskIndex: StateFlow<Int> = _currentTaskIndex.asStateFlow()

    // Notification states
    private val _newlyUnlockedAchievement = MutableStateFlow<Achievement?>(null)
    val newlyUnlockedAchievement: StateFlow<Achievement?> = _newlyUnlockedAchievement.asStateFlow()

    init {
        // Automatically route to Dashboard if user profile already exists
        viewModelScope.launch {
            userStats.collect { stats ->
                if (stats != null && _currentScreen.value == AppScreen.Welcome) {
                    _currentScreen.value = AppScreen.Dashboard
                }
            }
        }
    }

    // --- Action Methods ---

    fun navigateTo(screen: AppScreen) {
        _currentScreen.value = screen
    }

    fun selectPath(pathId: String) {
        _selectedPathId.value = pathId
        navigateTo(AppScreen.PathDetail)
    }

    fun setupUser(name: String, persona: String) {
        viewModelScope.launch {
            val defaultStats = UserStatsEntity(
                name = name.ifEmpty { "Adventurer" },
                xp = 0,
                level = 1,
                currentPathId = "beginner",
                selectedPersona = persona
            )
            repository.saveUserStats(defaultStats)
            _currentScreen.value = AppScreen.Dashboard
        }
    }

    fun startLevel(level: LessonLevel) {
        _activeLevel.value = level
        _currentStepIndex.value = 0
        resetStepInteractionStates()
        initializeGitStateForLevel(level)
        navigateTo(AppScreen.LessonPlayer)
    }

    fun exitLevel() {
        _activeLevel.value = null
        _currentStepIndex.value = 0
        resetStepInteractionStates()
        navigateTo(AppScreen.PathDetail)
    }

    private fun resetStepInteractionStates() {
        _selectedQuizAnswer.value = null
        _isQuizCorrect.value = null
        _selectedCrisisChoice.value = null
        _terminalInput.value = ""
        _currentTaskIndex.value = 0
    }

    private fun initializeGitStateForLevel(level: LessonLevel) {
        // Start fresh simulator, or copy pre-configured state
        val initialLiveState = LiveGitState(
            workingDirectoryFiles = listOf("index.html", "styles.css"),
            gitInitialized = level.num > 2,
            folderExists = level.num > 1,
            inFolder = level.num > 1,
            commits = level.gitState?.commits ?: emptyList(),
            branches = level.gitState?.branches ?: mapOf("main" to null),
            HEAD = level.gitState?.HEAD ?: "main"
        )
        _liveGitState.value = initialLiveState
        _terminalLogs.value = listOf(
            "Welcome to Level ${level.num}: ${level.title}",
            "Working directory: /my-app",
            if (initialLiveState.gitInitialized) "Git repository initialized." else "No Git repo initialized. Run 'git init' to start."
        )
    }

    fun selectQuizAnswer(answerIndex: Int, correctAnswerIndex: Int) {
        _selectedQuizAnswer.value = answerIndex
        val isCorrect = answerIndex == correctAnswerIndex
        _isQuizCorrect.value = isCorrect
    }

    fun selectCrisisChoice(choice: CrisisChoice) {
        _selectedCrisisChoice.value = choice
        if (choice.outcome == "correct") {
            awardXP(100) // Give 100 bonus XP for correct crisis resolution
            checkAchievementUnlockOnCrisis(choice)
        }
    }

    fun onTerminalInputChange(input: String) {
        _terminalInput.value = input
    }

    fun executeTerminalCommand(cmdString: String) {
        val trimmed = cmdString.trim()
        if (trimmed.isEmpty()) return

        val logList = _terminalLogs.value.toMutableList()
        logList.add("\$ $trimmed")

        // Parse command and args
        val parts = trimmed.split("\\s+".toRegex())
        val command = parts[0]
        val args = parts.drop(1)

        val activeLevel = _activeLevel.value ?: return
        val activeStep = activeLevel.steps.getOrNull(_currentStepIndex.value) ?: return
        val currentTasks = activeStep.tasks

        // Check if command matches active task requirement
        val currentTask = currentTasks.getOrNull(_currentTaskIndex.value)
        val matchesTask = currentTask != null && (
            trimmed.equals(currentTask.command, ignoreCase = true) ||
            (currentTask.acceptPartial && trimmed.startsWith(currentTask.command, ignoreCase = true))
        )

        var output = ""
        val state = _liveGitState.value
        var nextState = state

        when (command) {
            "mkdir" -> {
                val dirName = args.getOrNull(0) ?: "project"
                output = "Created directory $dirName"
                nextState = state.copy(folderExists = true)
            }
            "cd" -> {
                val dirName = args.getOrNull(0) ?: ""
                if (dirName.isEmpty()) {
                    output = "Moved to home directory"
                    nextState = state.copy(inFolder = false)
                } else if (state.folderExists) {
                    output = "Moved into $dirName"
                    nextState = state.copy(inFolder = true)
                } else {
                    output = "cd: no such file or directory: $dirName"
                }
            }
            "git" -> {
                val sub = args.getOrNull(0) ?: ""
                if (!state.inFolder && sub != "config") {
                    output = "fatal: Not a directory (run cd my-project first)"
                } else {
                    when (sub) {
                        "init" -> {
                            output = "Initialized empty Git repository in /my-app/.git/"
                            nextState = state.copy(gitInitialized = true)
                        }
                        "config" -> {
                            val flag = args.getOrNull(1) ?: ""
                            val key = args.getOrNull(2) ?: ""
                            val value = args.getOrNull(3) ?: ""
                            if (flag == "--global") {
                                output = ""
                                nextState = if (key.contains("name")) {
                                    state.copy(configName = value.replace("\"", ""))
                                } else {
                                    state.copy(configEmail = value.replace("\"", ""))
                                }
                            } else {
                                output = "error: unknown option"
                            }
                        }
                        "status" -> {
                            output = if (!state.gitInitialized) {
                                "fatal: not a git repository (or any of the parent directories): .git"
                            } else {
                                buildStatusOutput(state)
                            }
                        }
                        "add" -> {
                            val target = args.getOrNull(1) ?: ""
                            if (target.isEmpty()) {
                                output = "Nothing specified, nothing added."
                            } else if (target == "." || target == "-A") {
                                output = "Staged all changes."
                                nextState = state.copy(stagedFiles = state.workingDirectoryFiles)
                            } else {
                                output = "Staged file $target"
                                val currentStaged = state.stagedFiles.toMutableList()
                                if (!currentStaged.contains(target)) currentStaged.add(target)
                                nextState = state.copy(stagedFiles = currentStaged)
                            }
                        }
                        "commit" -> {
                            val flag = args.getOrNull(1) ?: ""
                            val msg = args.drop(2).joinToString(" ").replace("\"", "")
                            if (flag != "-m" || msg.isEmpty()) {
                                output = "error: switch `-m` is required with commit message"
                            } else if (state.stagedFiles.isEmpty()) {
                                output = "On branch ${state.HEAD}\nnothing to commit, working tree clean"
                            } else {
                                val commitId = UUID.randomUUID().toString().substring(0, 7)
                                output = "[$state.HEAD $commitId] $msg\n ${state.stagedFiles.size} files changed"
                                val newCommits = state.commits.toMutableList()
                                val parent = state.branches[state.HEAD]
                                val newCommit = CommitSim(
                                    id = commitId,
                                    msg = msg,
                                    branch = state.HEAD,
                                    parent = parent
                                )
                                newCommits.add(newCommit)
                                
                                val newBranches = state.branches.toMutableMap()
                                newBranches[state.HEAD] = commitId

                                nextState = state.copy(
                                    commits = newCommits,
                                    stagedFiles = emptyList(),
                                    branches = newBranches
                                )
                            }
                        }
                        "branch" -> {
                            val bName = args.getOrNull(1) ?: ""
                            if (bName.isEmpty()) {
                                output = state.branches.keys.joinToString("\n") { if (it == state.HEAD) "* $it" else "  $it" }
                            } else {
                                output = "Created branch '$bName'"
                                val newBranches = state.branches.toMutableMap()
                                newBranches[bName] = state.branches[state.HEAD]
                                nextState = state.copy(branches = newBranches)
                            }
                        }
                        "checkout", "switch" -> {
                            val bName = args.getOrNull(1) ?: ""
                            val isNew = args.getOrNull(0) == "-b" || args.getOrNull(0) == "-c"
                            val targetBranch = if (isNew) args.getOrNull(1) ?: "" else bName
                            
                            if (targetBranch.isEmpty()) {
                                output = "error: branch name required"
                            } else {
                                val newBranches = state.branches.toMutableMap()
                                if (isNew) {
                                    newBranches[targetBranch] = state.branches[state.HEAD]
                                    output = "Switched to a new branch '$targetBranch'"
                                    nextState = state.copy(branches = newBranches, HEAD = targetBranch)
                                } else if (state.branches.containsKey(targetBranch)) {
                                    output = "Switched to branch '$targetBranch'"
                                    nextState = state.copy(HEAD = targetBranch)
                                } else {
                                    output = "error: pathspec '$targetBranch' did not match any file(s) known to git"
                                }
                            }
                        }
                        "merge" -> {
                            val targetBranch = args.getOrNull(1) ?: ""
                            if (targetBranch.isEmpty()) {
                                output = "fatal: branch to merge required"
                            } else if (!state.branches.containsKey(targetBranch)) {
                                output = "merge: $targetBranch - not something we can merge"
                            } else {
                                output = "Updating ${state.branches[state.HEAD]}..${state.branches[targetBranch]}\nFast-forward\nMerged '$targetBranch' into '${state.HEAD}'"
                                val newBranches = state.branches.toMutableMap()
                                newBranches[state.HEAD] = state.branches[targetBranch]
                                nextState = state.copy(branches = newBranches)
                            }
                        }
                        "push" -> {
                            val remote = args.getOrNull(1) ?: ""
                            val branch = args.getOrNull(2) ?: ""
                            if (remote == "origin" && branch.isNotEmpty()) {
                                output = "To github.com/username/my-app.git\n * [new branch]      $branch -> $branch"
                                nextState = state.copy(remoteRepo = state.commits)
                            } else {
                                output = "fatal: remote destination required (e.g., git push origin main)"
                            }
                        }
                        else -> {
                            output = "git: '$sub' is not a git command. See 'git --help'."
                        }
                    }
                }
            }
            "clear" -> {
                logList.clear()
                output = "Terminal cleared."
            }
            "help" -> {
                output = "Available commands: mkdir, cd, git init, git status, git add, git commit, git branch, git checkout, git switch, git merge, git push, clear"
            }
            else -> {
                output = "bash: $command: command not found"
            }
        }

        _liveGitState.value = nextState
        logList.add(output)
        _terminalLogs.value = logList
        _terminalInput.value = ""

        // If command was correct, advance task index
        if (matchesTask) {
            val nextIdx = _currentTaskIndex.value + 1
            _currentTaskIndex.value = nextIdx
            if (nextIdx >= currentTasks.size) {
                // Completed all tasks for this terminal-practice step!
                appendTerminalSystemLog("🎯 MISSION ACCOMPLISHED! Tap 'Next' to continue.")
            } else {
                appendTerminalSystemLog("✅ Step completed! Next: ${currentTasks[nextIdx].instruction}")
            }
        }
    }

    private fun appendTerminalSystemLog(log: String) {
        val currentLogs = _terminalLogs.value.toMutableList()
        currentLogs.add(log)
        _terminalLogs.value = currentLogs
    }

    private fun buildStatusOutput(state: LiveGitState): String {
        val sb = StringBuilder()
        sb.append("On branch ${state.HEAD}\n")
        val commit = state.branches[state.HEAD]
        if (commit == null) {
            sb.append("No commits yet\n\n")
        }
        
        val unstaged = state.workingDirectoryFiles.filter { !state.stagedFiles.contains(it) }
        
        if (state.stagedFiles.isNotEmpty()) {
            sb.append("Changes to be committed:\n")
            sb.append("  (use \"git rm --cached <file>...\" to unstage)\n")
            for (f in state.stagedFiles) {
                sb.append("\tnew file:   $f\n")
            }
            sb.append("\n")
        }
        
        if (unstaged.isNotEmpty()) {
            sb.append("Untracked files:\n")
            sb.append("  (use \"git add <file>...\" to include in what will be committed)\n")
            for (f in unstaged) {
                sb.append("\t$f\n")
            }
            sb.append("\n")
        }
        
        if (state.stagedFiles.isEmpty() && unstaged.isEmpty()) {
            sb.append("nothing to commit, working tree clean")
        }
        return sb.toString()
    }

    fun nextStep() {
        val active = _activeLevel.value ?: return
        val nextIdx = _currentStepIndex.value + 1
        if (nextIdx < active.steps.size) {
            _currentStepIndex.value = nextIdx
            resetStepInteractionStates()
        } else {
            // Level is fully completed!
            completeActiveLevel()
        }
    }

    private fun completeActiveLevel() {
        val active = _activeLevel.value ?: return
        viewModelScope.launch {
            repository.addCompletedLevel(active.id, _selectedPathId.value)
            awardXP(active.xp)
            checkAchievementUnlockOnLevelComplete(active.id)
            
            // Go to completed screen / back to detail
            exitLevel()
        }
    }

    private fun awardXP(amount: Int) {
        viewModelScope.launch {
            val stats = repository.getUserStatsDirect() ?: return@launch
            val newXp = stats.xp + amount
            // Every 500 XP is a level
            val newLevel = (newXp / 500) + 1
            repository.saveUserStats(stats.copy(xp = newXp, level = newLevel))
        }
    }

    private fun checkAchievementUnlockOnLevelComplete(levelId: String) {
        viewModelScope.launch {
            val unlockedList = repository.getUserStatsDirect() ?: return@launch
            // Map level completion to achievement IDs
            val achievementIdToUnlock = when (levelId) {
                "b2" -> "first_commit"
                "b5" -> "branch_out"
                "b6" -> "merge_master"
                "i2" -> "conflict_hero"
                "i4" -> "stash_ninja"
                "i5" -> "pr_hero"
                "i6" -> "time_traveler"
                "e2" -> "cherry_picker"
                "e5" -> "bisect_detective"
                "e7" -> "hook_architect"
                "e8" -> "rebaser"
                "n1" -> "trunk_master"
                "n3" -> "gitops_engineer"
                "n5" -> "cc_author"
                "n7" -> "ai_reviewer"
                "n8" -> "agent_pilot"
                "n9" -> "mcp_builder"
                else -> null
            }

            if (achievementIdToUnlock != null) {
                unlockAndNotifyAchievement(achievementIdToUnlock)
            }
            
            // Check paths completed
            val completed = repository.getUserStatsDirect() // refresh
            val completedList = repository.dao.getCompletedLevelsDirect()
            
            val expertLevelsCompletedCount = completedList.count { it.pathId == "expert" }
            if (expertLevelsCompletedCount >= 8) {
                unlockAndNotifyAchievement("git_master")
            }
            val innovatorLevelsCompletedCount = completedList.count { it.pathId == "innovator" }
            if (innovatorLevelsCompletedCount >= 11) {
                unlockAndNotifyAchievement("innovator")
            }
        }
    }

    private fun checkAchievementUnlockOnCrisis(choice: CrisisChoice) {
        // Solving crisis safely can unlock specific hero/ninja achievements
        viewModelScope.launch {
            if (choice.label.contains("cached", ignoreCase = true)) {
                unlockAndNotifyAchievement("conflict_hero")
            }
        }
    }

    private suspend fun unlockAndNotifyAchievement(id: String) {
        val alreadyUnlocked = repository.dao.getUnlockedAchievementsFlow().first().any { it.achievementId == id }
        if (!alreadyUnlocked) {
            repository.unlockAchievement(id)
            val ach = bundle.achievements.find { it.id == id }
            if (ach != null) {
                _newlyUnlockedAchievement.value = ach
                awardXP(150) // Bonus 150 XP for achievements!
            }
        }
    }

    fun dismissAchievementNotification() {
        _newlyUnlockedAchievement.value = null
    }

    fun resetGame() {
        viewModelScope.launch {
            repository.resetGameData()
            _currentScreen.value = AppScreen.Welcome
        }
    }
}
