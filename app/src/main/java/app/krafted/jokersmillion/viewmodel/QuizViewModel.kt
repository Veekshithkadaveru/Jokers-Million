package app.krafted.jokersmillion.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.krafted.jokersmillion.data.db.PlayerProgress
import app.krafted.jokersmillion.data.db.PlayerProgressDao
import app.krafted.jokersmillion.data.db.ScoreRecord
import app.krafted.jokersmillion.data.db.ScoreRecordDao
import app.krafted.jokersmillion.data.questions.Question
import app.krafted.jokersmillion.data.questions.QuestionRepository
import app.krafted.jokersmillion.data.questions.QuestionShuffler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class Lifelines(
    val fiftyFifty: Boolean = true,
    val askFriend: Boolean = true,
    val audiencePoll: Boolean = true
)

data class AudiencePollResult(
    val percentages: List<Int>
)

enum class JokerState { IDLE, HAPPY, SAD, TIMEOUT }

enum class AnswerPhase { QUESTION, SELECTED, REVEALED }

data class QuizUiState(
    val questions: List<Question> = emptyList(),
    val currentIndex: Int = 0,
    val selectedAnswer: Int? = null,
    val answerPhase: AnswerPhase = AnswerPhase.QUESTION,
    val prizeMoney: Long = 0,
    val securedMoney: Long = 0,
    val correctCount: Int = 0,
    val lifelines: Lifelines = Lifelines(),
    val fiftyFiftyRemaining: List<Int> = emptyList(),
    val audiencePollResult: AudiencePollResult? = null,
    val phoneFriendResponse: String = "",
    val showPhoneDialog: Boolean = false,
    val jokerState: JokerState = JokerState.IDLE,
    val sessionComplete: Boolean = false,
    val isVictory: Boolean = false,
    val isPersonalBest: Boolean = false,
    val starsEarned: Int = 0,
    val timerKey: Int = 0,
    val loadError: Boolean = false,
    val lastRecordId: Int = 0
)

class QuizViewModel(
    private val repository: QuestionRepository,
    private val progressDao: PlayerProgressDao,
    private val scoreDao: ScoreRecordDao
) : ViewModel() {

    private val _uiState = MutableStateFlow(QuizUiState())
    val uiState: StateFlow<QuizUiState> = _uiState.asStateFlow()

    private var playerName: String = ""

    val prizeLadder = listOf(
        100L, 200L, 300L, 500L, 1000L,
        2000L, 4000L, 8000L, 16000L, 32000L,
        64000L, 125000L, 250000L, 500000L, 1000000L
    )

    fun startSession(name: String = "") {
        playerName = name
        _uiState.value = QuizUiState()
        viewModelScope.launch {
            try {
                val allQuestions = repository.loadAll()
                val questions = QuestionShuffler.getSessionQuestions(allQuestions)
                _uiState.value = QuizUiState(questions = questions, timerKey = 1)
            } catch (_: Exception) {
                _uiState.update { it.copy(loadError = true) }
            }
        }
    }

    fun getCurrentQuestion(): Question? {
        val state = _uiState.value
        return state.questions.getOrNull(state.currentIndex)
    }

    fun onAnswerSelected(index: Int) {
        val state = _uiState.value
        if (state.selectedAnswer != null || state.sessionComplete || state.answerPhase != AnswerPhase.QUESTION) return
        _uiState.update { it.copy(selectedAnswer = index, answerPhase = AnswerPhase.SELECTED) }
    }

    fun onRevealAnswer() {
        val state = _uiState.value
        if (state.selectedAnswer == null || state.answerPhase != AnswerPhase.SELECTED) return

        val currentQuestion = getCurrentQuestion() ?: return
        val isCorrect = state.selectedAnswer == currentQuestion.correctIndex

        if (isCorrect) {
            val rungReached = state.currentIndex + 1
            val updatedPrize = prizeLadder[rungReached - 1]
            val updatedSecuredMoney = when (rungReached) {
                5 -> 1000L
                10 -> 32000L
                else -> state.securedMoney
            }

            _uiState.update {
                it.copy(
                    answerPhase = AnswerPhase.REVEALED,
                    jokerState = JokerState.HAPPY,
                    prizeMoney = updatedPrize,
                    securedMoney = updatedSecuredMoney,
                    correctCount = rungReached
                )
            }

            if (rungReached >= state.questions.size) {
                onSessionComplete(victory = true, finalPrize = updatedPrize)
            }
        } else {
            _uiState.update {
                it.copy(
                    answerPhase = AnswerPhase.REVEALED,
                    jokerState = JokerState.SAD,
                    prizeMoney = it.securedMoney
                )
            }
            onSessionComplete(victory = false, finalPrize = state.securedMoney)
        }
    }

    fun onNextQuestion() {
        val state = _uiState.value
        if (state.answerPhase != AnswerPhase.REVEALED || state.sessionComplete) return

        val currentQuestion = getCurrentQuestion() ?: return
        val isCorrect = state.selectedAnswer == currentQuestion.correctIndex
        if (!isCorrect) return

        val nextIndex = state.currentIndex + 1
        if (nextIndex >= state.questions.size) {
            onSessionComplete(victory = true, finalPrize = state.prizeMoney)
            return
        }

        _uiState.update {
            it.copy(
                currentIndex = nextIndex,
                selectedAnswer = null,
                answerPhase = AnswerPhase.QUESTION,
                audiencePollResult = null,
                phoneFriendResponse = "",
                showPhoneDialog = false,
                jokerState = JokerState.IDLE,
                fiftyFiftyRemaining = emptyList(),
                timerKey = it.timerKey + 1
            )
        }
    }

    fun onTimerExpired() {
        val state = _uiState.value
        if (state.selectedAnswer != null || state.sessionComplete) return

        _uiState.update {
            it.copy(
                selectedAnswer = -1,
                answerPhase = AnswerPhase.REVEALED,
                jokerState = JokerState.TIMEOUT,
                prizeMoney = it.securedMoney
            )
        }
        onSessionComplete(victory = false, finalPrize = state.securedMoney)
    }

    fun useFiftyFifty() {
        val state = _uiState.value
        if (!state.lifelines.fiftyFifty || state.selectedAnswer != null || state.fiftyFiftyRemaining.isNotEmpty()) return

        val currentQuestion = getCurrentQuestion() ?: return
        val wrongIndices = currentQuestion.options.indices
            .filter { it != currentQuestion.correctIndex }
            .shuffled()
            .take(2)

        _uiState.update {
            it.copy(
                lifelines = it.lifelines.copy(fiftyFifty = false),
                fiftyFiftyRemaining = wrongIndices
            )
        }
    }

    fun useAskFriend() {
        val state = _uiState.value
        if (!state.lifelines.askFriend || state.selectedAnswer != null) return

        val currentQuestion = getCurrentQuestion() ?: return
        val correctOption = currentQuestion.options[currentQuestion.correctIndex]
        val confidence = when (currentQuestion.difficulty) {
            "EASY" -> "I'm pretty sure"
            "MEDIUM" -> "I think"
            else -> "My best guess is"
        }

        _uiState.update {
            it.copy(
                lifelines = it.lifelines.copy(askFriend = false),
                phoneFriendResponse = "$confidence \"$correctOption.\"",
                showPhoneDialog = true
            )
        }
    }

    fun dismissPhoneDialog() {
        _uiState.update { it.copy(showPhoneDialog = false) }
    }

    fun useAudiencePoll() {
        val state = _uiState.value
        if (!state.lifelines.audiencePoll || state.selectedAnswer != null) return

        val currentQuestion = getCurrentQuestion() ?: return
        val percentages = generateAudiencePercentages(currentQuestion.correctIndex)

        _uiState.update {
            it.copy(
                lifelines = it.lifelines.copy(audiencePoll = false),
                audiencePollResult = AudiencePollResult(percentages)
            )
        }
    }

    fun clearAudiencePoll() {
        _uiState.update { it.copy(audiencePollResult = null) }
    }

    fun submitPlayerName(name: String) {
        val recordId = _uiState.value.lastRecordId
        if (recordId == 0 || name.isBlank()) return
        viewModelScope.launch {
            try {
                scoreDao.updatePlayerName(recordId, name.trim())
                playerName = name.trim()
            } catch (_: Exception) {}
        }
    }

    fun walkAway() {
        val state = _uiState.value
        if (state.sessionComplete || state.selectedAnswer != null || state.answerPhase != AnswerPhase.QUESTION) return
        onSessionComplete(victory = false, finalPrize = state.prizeMoney)
    }

    fun resetSession() {
        _uiState.value = QuizUiState()
    }

    private fun generateAudiencePercentages(correctIndex: Int): List<Int> {
        val correctPercentage = (62..84).random()
        val remaining = 100 - correctPercentage
        val others = mutableListOf<Int>()
        var allocated = 0

        for (i in 0 until 3) {
            val min = 1
            val max = remaining - allocated - (2 - i)
            val value = if (max > min) (min..max).random() else min
            others.add(value)
            allocated += value
        }

        others[2] += remaining - allocated

        val result = MutableList(4) { 0 }
        result[correctIndex] = correctPercentage
        var otherIndex = 0
        for (i in 0..3) {
            if (i != correctIndex) {
                result[i] = others[otherIndex++]
            }
        }
        return result
    }

    private fun onSessionComplete(victory: Boolean, finalPrize: Long) {
        viewModelScope.launch {
            val state = _uiState.value
            val finalCorrectCount = if (victory) state.questions.size else state.correctCount
            val stars = calculateStars(finalCorrectCount)

            var isPersonalBest = false
            var recordId = 0
            try {
                val currentProgress = progressDao.getProgress()
                isPersonalBest = finalPrize > (currentProgress?.bestScore ?: 0)

                progressDao.upsert(
                    PlayerProgress(
                        id = 1,
                        stars = maxOf(currentProgress?.stars ?: 0, stars),
                        bestScore = maxOf(currentProgress?.bestScore ?: 0, finalPrize.toInt()),
                        maxCorrect = maxOf(currentProgress?.maxCorrect ?: 0, finalCorrectCount),
                        attempts = (currentProgress?.attempts ?: 0) + 1,
                        wins = (currentProgress?.wins ?: 0) + if (victory) 1 else 0
                    )
                )

                recordId = scoreDao.insert(
                    ScoreRecord(
                        score = finalPrize.toInt(),
                        correctCount = finalCorrectCount,
                        playerName = playerName
                    )
                ).toInt()
            } catch (_: Exception) {
            }

            _uiState.update {
                it.copy(
                    prizeMoney = finalPrize,
                    sessionComplete = true,
                    isVictory = victory,
                    isPersonalBest = isPersonalBest,
                    starsEarned = stars,
                    lastRecordId = recordId
                )
            }
        }
    }

    companion object {
        fun calculateStars(correctCount: Int): Int = when {
            correctCount >= 15 -> 3
            correctCount >= 10 -> 2
            correctCount >= 5 -> 1
            else -> 0
        }
    }
}
