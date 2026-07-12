package com.example.data.parser

import android.content.Context
import com.example.data.models.*
import org.json.JSONArray
import org.json.JSONObject
import java.io.InputStream
import java.nio.charset.Charset

object GitQuestParser {

    fun loadAndParseBundle(context: Context): BundleData? {
        return try {
            val jsonString = loadJsonFromAsset(context, "git_quest_data.json") ?: return null
            val root = JSONObject(jsonString)

            // 1. Achievements
            val achievementsList = mutableListOf<Achievement>()
            val achArray = root.optJSONArray("achievements")
            if (achArray != null) {
                for (i in 0 until achArray.length()) {
                    val obj = achArray.getJSONObject(i)
                    achievementsList.add(
                        Achievement(
                            id = obj.optString("id"),
                            icon = obj.optString("icon", "🏆"),
                            name = obj.optString("name"),
                            desc = obj.optString("desc")
                        )
                    )
                }
            }

            // 2. Game Data (Paths)
            val pathsMap = mutableMapOf<String, LearningPath>()
            val gdObj = root.optJSONObject("game_data")
            if (gdObj != null) {
                val pathKeys = gdObj.keys()
                while (pathKeys.hasNext()) {
                    val pathId = pathKeys.next()
                    val pObj = gdObj.getJSONObject(pathId)
                    
                    val levelsList = mutableListOf<LessonLevel>()
                    val lvArray = pObj.optJSONArray("levels")
                    if (lvArray != null) {
                        for (i in 0 until lvArray.length()) {
                            val lvlObj = lvArray.getJSONObject(i)
                            
                            // Commands
                            val cmdList = mutableListOf<GitCommand>()
                            val cmdArr = lvlObj.optJSONArray("commands")
                            if (cmdArr != null) {
                                for (j in 0 until cmdArr.length()) {
                                    val cObj = cmdArr.getJSONObject(j)
                                    cmdList.add(
                                        GitCommand(
                                            cmd = cObj.optString("cmd"),
                                            desc = cObj.optString("desc")
                                        )
                                    )
                                }
                            }

                            // GitState
                            val gsObj = lvlObj.optJSONObject("gitState")
                            var gitState: GitState? = null
                            if (gsObj != null) {
                                val commitsList = mutableListOf<CommitSim>()
                                val cArr = gsObj.optJSONArray("commits")
                                if (cArr != null) {
                                    for (j in 0 until cArr.length()) {
                                        val commitObj = cArr.getJSONObject(j)
                                        commitsList.add(
                                            CommitSim(
                                                id = commitObj.optString("id"),
                                                msg = commitObj.optString("msg"),
                                                branch = commitObj.optString("branch", null),
                                                parent = commitObj.optString("parent", null)
                                            )
                                        )
                                    }
                                }

                                val branchesMap = mutableMapOf<String, String?>()
                                val bObj = gsObj.optJSONObject("branches")
                                if (bObj != null) {
                                    val bKeys = bObj.keys()
                                    while (bKeys.hasNext()) {
                                        val bKey = bKeys.next()
                                        val bVal = if (bObj.isNull(bKey)) null else bObj.optString(bKey)
                                        branchesMap[bKey] = bVal
                                    }
                                }

                                gitState = GitState(
                                    focus = gsObj.optString("focus", null),
                                    commits = commitsList,
                                    branches = branchesMap,
                                    HEAD = gsObj.optString("HEAD", null)
                                )
                            }

                            // Steps
                            val stepsList = mutableListOf<LessonStep>()
                            val sArr = lvlObj.optJSONArray("steps")
                            if (sArr != null) {
                                for (j in 0 until sArr.length()) {
                                    val stepObj = sArr.getJSONObject(j)

                                    // Diagram
                                    val diagList = mutableListOf<DiagramItem>()
                                    val diagArr = stepObj.optJSONArray("diagram")
                                    if (diagArr != null) {
                                        for (k in 0 until diagArr.length()) {
                                            val dObj = diagArr.getJSONObject(k)
                                            diagList.add(
                                                DiagramItem(
                                                    icon = dObj.optString("icon"),
                                                    label = dObj.optString("label"),
                                                    sub = dObj.optString("sub")
                                                )
                                            )
                                        }
                                    }

                                    // Questions
                                    val qList = mutableListOf<QuizQuestion>()
                                    val qArr = stepObj.optJSONArray("questions")
                                    if (qArr != null) {
                                        for (k in 0 until qArr.length()) {
                                            val qObj = qArr.getJSONObject(k)
                                            val optionsArr = qObj.optJSONArray("options")
                                            val options = mutableListOf<String>()
                                            if (optionsArr != null) {
                                                for (o in 0 until optionsArr.length()) {
                                                    options.add(optionsArr.getString(o))
                                                }
                                            }
                                            qList.add(
                                                QuizQuestion(
                                                    q = qObj.optString("q"),
                                                    options = options,
                                                    correct = qObj.optInt("correct"),
                                                    explanation = qObj.optString("explanation")
                                                )
                                            )
                                        }
                                    }

                                    // Actions
                                    val actList = mutableListOf<StepAction>()
                                    val actArr = stepObj.optJSONArray("actions")
                                    if (actArr != null) {
                                        for (k in 0 until actArr.length()) {
                                            val aObj = actArr.getJSONObject(k)
                                            actList.add(
                                                StepAction(
                                                    label = aObj.optString("label"),
                                                    id = aObj.optString("id"),
                                                    result = aObj.optString("result")
                                                )
                                            )
                                        }
                                    }

                                    // Tasks
                                    val taskList = mutableListOf<TerminalTask>()
                                    val taskArr = stepObj.optJSONArray("tasks")
                                    if (taskArr != null) {
                                        for (k in 0 until taskArr.length()) {
                                            val tObj = taskArr.getJSONObject(k)
                                            taskList.add(
                                                TerminalTask(
                                                    instruction = tObj.optString("instruction"),
                                                    command = tObj.optString("command"),
                                                    acceptPartial = tObj.optBoolean("acceptPartial", false),
                                                    hint = tObj.optString("hint")
                                                )
                                            )
                                        }
                                    }

                                    // Choices
                                    val choiceList = mutableListOf<CrisisChoice>()
                                    val choiceArr = stepObj.optJSONArray("choices")
                                    if (choiceArr != null) {
                                        for (k in 0 until choiceArr.length()) {
                                            val cObj = choiceArr.getJSONObject(k)
                                            choiceList.add(
                                                CrisisChoice(
                                                    label = cObj.optString("label"),
                                                    desc = cObj.optString("desc"),
                                                    outcome = cObj.optString("outcome"),
                                                    result = cObj.optString("result")
                                                )
                                            )
                                        }
                                    }

                                    stepsList.add(
                                        LessonStep(
                                            type = stepObj.optString("type"),
                                            title = stepObj.optString("title"),
                                            context = stepObj.optString("context", null),
                                            objective = stepObj.optString("objective", null),
                                            icon = stepObj.optString("icon", null),
                                            body = stepObj.optString("body", null),
                                            diagram = diagList,
                                            questions = qList,
                                            actions = actList,
                                            instructions = stepObj.optString("instructions", null),
                                            tasks = taskList,
                                            urgency = stepObj.optString("urgency", null),
                                            situation = stepObj.optString("situation", null),
                                            clue = stepObj.optString("clue", null),
                                            choices = choiceList
                                        )
                                    )
                                }
                            }

                            levelsList.add(
                                LessonLevel(
                                    id = lvlObj.optString("id"),
                                    num = lvlObj.optInt("num"),
                                    icon = lvlObj.optString("icon", "📖"),
                                    xp = lvlObj.optInt("xp", 100),
                                    title = lvlObj.optString("title"),
                                    subtitle = lvlObj.optString("subtitle"),
                                    type = lvlObj.optString("type"),
                                    tip = lvlObj.optString("tip"),
                                    commands = cmdList,
                                    gitState = gitState,
                                    steps = stepsList
                                )
                            )
                        }
                    }

                    pathsMap[pathId] = LearningPath(
                        id = pathId,
                        title = pObj.optString("title"),
                        subtitle = pObj.optString("subtitle"),
                        color = pObj.optString("color", "#3fb950"),
                        icon = pObj.optString("icon", "🌱"),
                        levels = levelsList
                    )
                }
            }

            // 3. Lifestage Examples
            val leMap = mutableMapOf<String, String>()
            val leObj = root.optJSONObject("lifestage_examples")
            if (leObj != null) {
                val personas = leObj.keys()
                while (personas.hasNext()) {
                    val persona = personas.next()
                    val pObj = leObj.getJSONObject(persona)
                    val keys = pObj.keys()
                    while (keys.hasNext()) {
                        val key = keys.next()
                        leMap["${persona}_${key}"] = pObj.getString(key)
                    }
                }
            }

            BundleData(
                achievements = achievementsList,
                gameData = pathsMap,
                lifestageExamples = leMap
            )

        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun loadJsonFromAsset(context: Context, fileName: String): String? {
        return try {
            val inputStream: InputStream = context.assets.open(fileName)
            val size: Int = inputStream.available()
            val buffer = ByteArray(size)
            inputStream.read(buffer)
            inputStream.close()
            String(buffer, Charset.forName("UTF-8"))
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}

data class BundleData(
    val achievements: List<Achievement>,
    val gameData: Map<String, LearningPath>,
    val lifestageExamples: Map<String, String> // Map of "${persona}_${levelId}_${stepIndex}" -> Example text
)
