package app.krafted.jokersmillion.data.questions

data class Question(
    val id: Int,
    val difficulty: String,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val funFact: String,
    val timeLimit: Int
)
