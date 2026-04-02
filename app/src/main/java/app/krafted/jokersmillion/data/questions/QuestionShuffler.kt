package app.krafted.jokersmillion.data.questions

object QuestionShuffler {

    fun getSessionQuestions(allQuestions: List<Question>): List<Question> {
        val easy = allQuestions.filter { it.difficulty == "EASY" }.shuffled().take(5)
        val medium = allQuestions.filter { it.difficulty == "MEDIUM" }.shuffled().take(5)
        val hard = allQuestions.filter { it.difficulty == "HARD" }.shuffled().take(5)

        return (easy + medium + hard).map { shuffleOptions(it) }
    }

    private fun shuffleOptions(q: Question): Question {
        if (q.options.isEmpty() || q.correctIndex !in q.options.indices) return q
        val shuffled = q.options.shuffled()
        val correctAnswer = q.options[q.correctIndex]
        val newIndex = shuffled.indexOf(correctAnswer).takeIf { it >= 0 } ?: 0
        return q.copy(options = shuffled, correctIndex = newIndex)
    }
}
