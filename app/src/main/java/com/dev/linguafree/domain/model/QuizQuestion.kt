package com.dev.linguafree.domain.model

enum class QuestionType {
    MULTIPLE_CHOICE,
    WORD_BANK,
    SPEAKING
}


data class QuizQuestion(
    val id: Int,
    val type: QuestionType,
    val prompt: String,              // e.g., "Translate this sentence"
    val sourceText: String,          // e.g., "Good morning"
    val targetLangCode: String,      // e.g., "es", "hi", "ja"
    val correctAnswer: String,       // e.g., "Buenos días"
    val options: List<String>        // MCQ options ya Word Bank ke shuffled words
)
