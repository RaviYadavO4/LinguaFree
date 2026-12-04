package com.dev.linguafree.data.repository

import com.dev.linguafree.data.local.db.SavedWordDao
import com.dev.linguafree.data.local.db.SavedWordEntity
import com.dev.linguafree.data.remote.CurriculumData
import com.dev.linguafree.data.remote.TranslationApiService
import com.dev.linguafree.domain.model.QuestionType
import com.dev.linguafree.domain.model.QuizQuestion
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LessonRepository @Inject constructor(
    private val api: TranslationApiService,
    private val wordDao: SavedWordDao
) {
    suspend fun getQuestionsForLesson(lessonId: Int, targetLangCode: String): List<QuizQuestion> {
        val isLearningEnglish = targetLangCode == "en"
        val langPair = if (isLearningEnglish) "hi|en" else "en|$targetLangCode"

        val displayPhrases = if (isLearningEnglish) {
            CurriculumData.hindiToEnglishChapters[lessonId]
                ?: CurriculumData.allChapters[lessonId]
                ?: CurriculumData.allChapters[1]!!
        } else {
            CurriculumData.allChapters[lessonId] ?: CurriculumData.allChapters[1]!!
        }

        val cachedMap = wordDao.getWordsByLanguage(targetLangCode)
            .first()
            .associateBy { it.originalWord }

        val newlyFetchedWords = mutableListOf<SavedWordEntity>()

        val translatedList = displayPhrases.map { phrase ->
            val cached = cachedMap[phrase]
            if (cached != null) {
                cached.translatedWord
            } else {
                try {
                    val res = api.translate(phrase, langPair)
                    val apiText = res.responseData?.translatedText
                    val finalTranslated = if (!apiText.isNullOrBlank() && !apiText.equals(phrase, ignoreCase = true)) {
                        apiText
                    } else {
                        com.dev.linguafree.data.remote.OfflineFallbackDictionary.getFallback(phrase, targetLangCode)
                    }

                    if (!finalTranslated.equals(phrase, ignoreCase = true)) {
                        newlyFetchedWords.add(
                            SavedWordEntity(
                                translatedWord = finalTranslated,
                                originalWord = phrase,
                                langCode = targetLangCode
                            )
                        )
                    }
                    finalTranslated
                } catch (e: Exception) {
                    com.dev.linguafree.data.remote.OfflineFallbackDictionary.getFallback(phrase, targetLangCode)
                }
            }
        }


        if (newlyFetchedWords.isNotEmpty()) {
            wordDao.insertWords(newlyFetchedWords)
        }

        return displayPhrases.mapIndexed { index, source ->
            val correct = translatedList[index]
            val words = correct.split(" ")

            when {
                index == displayPhrases.lastIndex -> {
                    QuizQuestion(
                        id = index + 1,
                        type = QuestionType.SPEAKING,
                        prompt = "Speak this sentence",
                        sourceText = correct,
                        targetLangCode = targetLangCode,
                        correctAnswer = correct,
                        options = emptyList()
                    )
                }
                words.size >= 2 -> {
                    val distractors = listOf("no", "si", "la", "un").take(2)
                    QuizQuestion(
                        id = index + 1,
                        type = QuestionType.WORD_BANK,
                        prompt = "Tap the words to translate",
                        sourceText = source,
                        targetLangCode = targetLangCode,
                        correctAnswer = correct,
                        options = (words + distractors).shuffled()
                    )
                }
                else -> {
                    val wrongOptions = translatedList.filter { it != correct }.take(2)
                    QuizQuestion(
                        id = index + 1,
                        type = QuestionType.MULTIPLE_CHOICE,
                        prompt = "Select the correct meaning",
                        sourceText = source,
                        targetLangCode = targetLangCode,
                        correctAnswer = correct,
                        options = (wrongOptions + correct).distinct().shuffled()
                    )
                }
            }
        }
    }
}
