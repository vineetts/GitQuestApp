package com.example.data.models

data class Achievement(
    val id: String,
    val icon: String,
    val name: String,
    val desc: String
)

data class GitCommand(
    val cmd: String,
    val desc: String
)

data class CommitSim(
    val id: String,
    val msg: String,
    val branch: String?,
    val parent: String?
)

data class GitState(
    val focus: String?,
    val commits: List<CommitSim>,
    val branches: Map<String, String?>,
    val HEAD: String?
)

data class DiagramItem(
    val icon: String,
    val label: String,
    val sub: String
)

data class QuizQuestion(
    val q: String,
    val options: List<String>,
    val correct: Int,
    val explanation: String
)

data class StepAction(
    val label: String,
    val id: String,
    val result: String
)

data class TerminalTask(
    val instruction: String,
    val command: String,
    val acceptPartial: Boolean,
    val hint: String
)

data class CrisisChoice(
    val label: String,
    val desc: String,
    val outcome: String, // "correct", "danger", "warning"
    val result: String
)

data class LessonStep(
    val type: String, // "story", "concept", "quiz", "terminal-practice", "crisis", "dragdrop", "interactive"
    val title: String,
    val context: String? = null,
    val objective: String? = null,
    val icon: String? = null,
    val body: String? = null,
    val diagram: List<DiagramItem> = emptyList(),
    val questions: List<QuizQuestion> = emptyList(),
    val actions: List<StepAction> = emptyList(),
    val instructions: String? = null,
    val tasks: List<TerminalTask> = emptyList(),
    val urgency: String? = null,
    val situation: String? = null,
    val clue: String? = null,
    val choices: List<CrisisChoice> = emptyList()
)

data class LessonLevel(
    val id: String,
    val num: Int,
    val icon: String,
    val xp: Int,
    val title: String,
    val subtitle: String,
    val type: String,
    val tip: String,
    val commands: List<GitCommand> = emptyList(),
    val gitState: GitState? = null,
    val steps: List<LessonStep> = emptyList()
)

data class LearningPath(
    val id: String, // "beginner", "intermediate", "expert", "innovator"
    val title: String,
    val subtitle: String,
    val color: String, // hex color string
    val icon: String,
    val levels: List<LessonLevel>
)
