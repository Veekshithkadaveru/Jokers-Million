package app.krafted.jokersmillion.data.questions

import android.content.Context
import app.krafted.jokersmillion.data.db.QuestionDao
import app.krafted.jokersmillion.data.db.QuestionEntity
import com.google.gson.Gson
import com.google.gson.JsonParseException

class QuestionRepository(
    private val context: Context,
    private val questionDao: QuestionDao
) {
    suspend fun loadQuestions(): List<Question> {
        val assetQuestions = loadQuestionsFromAssets()
        syncCache(assetQuestions)
        return assetQuestions
    }

    suspend fun loadAll(): List<Question> = loadQuestions()

    private suspend fun syncCache(assetQuestions: List<Question>) {
        val normalizedAssets = assetQuestions.sortedBy { it.id }
        val normalizedCache = questionDao.getAllQuestions()
            .map { it.toQuestion() }
            .sortedBy { it.id }

        if (normalizedCache != normalizedAssets) {
            questionDao.clearAll()
            questionDao.insertAll(normalizedAssets.map { it.toEntity() })
        }
    }

    private fun loadQuestionsFromAssets(): List<Question> {
        val json = try {
            context.assets.open("questions.json").bufferedReader().use { it.readText() }
        } catch (e: Exception) {
            throw Exception("Could not read questions file", e)
        }

        val parsed = try {
            Gson().fromJson(json, QuestionBank::class.java)
                ?: throw JsonParseException("Parsed result was null")
        } catch (e: Exception) {
            throw Exception("Could not parse questions", e)
        }

        require(parsed.questions.isNotEmpty()) { "Question bank is empty" }

        return parsed.questions
    }
}

private fun QuestionEntity.toQuestion() = Question(
    id = id,
    difficulty = difficulty,
    question = question,
    options = listOf(option0, option1, option2, option3),
    correctIndex = correctIndex,
    funFact = funFact,
    timeLimit = timeLimit
)

private fun Question.toEntity() = QuestionEntity(
    id = id,
    difficulty = difficulty,
    question = question,
    option0 = options[0],
    option1 = options[1],
    option2 = options[2],
    option3 = options[3],
    correctIndex = correctIndex,
    funFact = funFact,
    timeLimit = timeLimit
)
