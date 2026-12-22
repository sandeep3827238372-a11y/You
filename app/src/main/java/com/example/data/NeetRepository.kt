package com.example.data

import kotlinx.coroutines.flow.Flow

class NeetRepository(private val dao: NeetDao) {
    val allQuestions: Flow<List<QuestionEntity>> = dao.observeAllQuestions()
    val allHighlights: Flow<List<HighlightEntity>> = dao.observeAllHighlights()
    val allAttempts: Flow<List<TestAttemptEntity>> = dao.observeAllAttempts()

    suspend fun ensureSeeded() {
        val allSeedQuestions =
            PyqBotanyData.questions +
                PyqZoologyData.questions +
                PyqChemistryData.questions +
                PyqPhysicsData.questions
        if (dao.getQuestionCount() < allSeedQuestions.size) {
            dao.insertQuestions(allSeedQuestions)
        }
        if (dao.getHighlightCount() < HighlightsData.highlights.size) {
            dao.insertHighlights(HighlightsData.highlights)
        }
    }

    suspend fun setQuestionBookmark(questionId: Int, bookmarked: Boolean) {
        dao.updateQuestionBookmark(questionId, bookmarked)
    }

    suspend fun setHighlightBookmark(highlightId: Int, bookmarked: Boolean) {
        dao.updateHighlightBookmark(highlightId, bookmarked)
    }

    suspend fun setHighlightRevised(highlightId: Int, revised: Boolean) {
        dao.updateHighlightRevised(highlightId, revised)
    }

    suspend fun saveAttempt(attempt: TestAttemptEntity): Long = dao.insertAttempt(attempt)

    suspend fun deleteAttempt(attemptId: Long) = dao.deleteAttemptById(attemptId)

    companion object {
        val pyqYears: List<Int> = (2025 downTo 2016).toList()

        val dailyPearls: List<DailyPearl> =
            listOf(
                DailyPearl(
                    subject = Subject.BOTANY,
                    title = "C4 बनाम C3 ATP लागत",
                    fact = "1 ग्लूकोज़ बनाने में C3 चक्र को 18 ATP व 12 NADPH लगते हैं, जबकि C4 चक्र को 30 ATP व 12 NADPH लगते हैं (प्रकाश श्वसन से बचने हेतु 2 अतिरिक्त ATP प्रति CO₂)।",
                    tag = "वनस्पति • प्रकाश संश्लेषण",
                ),
                DailyPearl(
                    subject = Subject.ZOOLOGY,
                    title = "ECG तरंगों का आसान अर्थ",
                    fact = "P-तरंग = आलिंद विध्रुवण • QRS सम्मिश्र = निलय विध्रुवण • T-तरंग = निलय पुनःध्रुवण। T-तरंग का अंत प्रकुंचन (systole) समाप्ति दर्शाता है।",
                    tag = "जन्तु • परिसंचरण",
                ),
                DailyPearl(
                    subject = Subject.CHEMISTRY,
                    title = "इलेक्ट्रॉन लब्धि अपवाद",
                    fact = "क्लोरीन की इलेक्ट्रॉन लब्धि एन्थैल्पी फ्लोरीन से अधिक ऋणात्मक होती है क्योंकि F के छोटे 2p उपकोश में इलेक्ट्रॉन प्रतिकर्षण अधिक होता है।",
                    tag = "रसायन • आवर्तिता",
                ),
                DailyPearl(
                    subject = Subject.PHYSICS,
                    title = "तार खींचने का सूत्र",
                    fact = "यदि किसी बेलनाकार तार को समान आयतन पर खींचकर n गुना लंबा कर दिया जाए, तो नया प्रतिरोध n² गुना (R' = n²R) हो जाता है।",
                    tag = "भौतिकी • विद्युत धारा",
                ),
            )

        fun buildMockTemplates(): List<MockTestTemplate> =
            listOf(
                MockTestTemplate(
                    id = "full_mock_1",
                    title = "NEET फुल पैटर्न मॉक 01",
                    subtitle = "जीव विज्ञान, रसायन एवं भौतिकी के प्रमुख प्रश्नों का संतुलित टेस्ट",
                    badge = "फुल मॉक",
                    mode = "FULL_MOCK",
                    subjectFilter = SubjectFilter.ALL,
                    yearFilter = null,
                    questionCount = 24,
                    durationMinutes = 30,
                ),
                MockTestTemplate(
                    id = "full_mock_marathon",
                    title = "ग्रैंड 60-प्रश्न रिविज़न टेस्ट",
                    subtitle = "15 वनस्पति + 15 जन्तु + 15 रसायन + 15 भौतिकी",
                    badge = "240 अंक",
                    mode = "FULL_MOCK",
                    subjectFilter = SubjectFilter.ALL,
                    yearFilter = null,
                    questionCount = 60,
                    durationMinutes = 75,
                ),
                MockTestTemplate(
                    id = "subj_biology",
                    title = "जीव विज्ञान मास्टरी टेस्ट",
                    subtitle = "वनस्पति + जन्तु विज्ञान के महत्वपूर्ण NCERT प्रश्न",
                    badge = "जीव विज्ञान",
                    mode = "SUBJECT",
                    subjectFilter = SubjectFilter.BIOLOGY,
                    yearFilter = null,
                    questionCount = 20,
                    durationMinutes = 20,
                ),
                MockTestTemplate(
                    id = "subj_botany",
                    title = "वनस्पति विज्ञान स्प्रिंट टेस्ट",
                    subtitle = "प्रकाश संश्लेषण, आनुवंशिकी, कोशिका विभाजन व पारिस्थितिकी",
                    badge = "वनस्पति",
                    mode = "SUBJECT",
                    subjectFilter = SubjectFilter.BOTANY,
                    yearFilter = null,
                    questionCount = 15,
                    durationMinutes = 15,
                ),
                MockTestTemplate(
                    id = "subj_zoology",
                    title = "जन्तु विज्ञान स्प्रिंट टेस्ट",
                    subtitle = "मानव कार्यिकी, जनन, जैव अणु व मानव स्वास्थ्य",
                    badge = "जन्तु",
                    mode = "SUBJECT",
                    subjectFilter = SubjectFilter.ZOOLOGY,
                    yearFilter = null,
                    questionCount = 15,
                    durationMinutes = 15,
                ),
                MockTestTemplate(
                    id = "subj_chemistry",
                    title = "रसायन विज्ञान स्प्रिंट टेस्ट",
                    subtitle = "भौतिक, कार्बनिक व अकार्बनिक 10-वर्षीय सार",
                    badge = "रसायन",
                    mode = "SUBJECT",
                    subjectFilter = SubjectFilter.CHEMISTRY,
                    yearFilter = null,
                    questionCount = 15,
                    durationMinutes = 20,
                ),
                MockTestTemplate(
                    id = "subj_physics",
                    title = "भौतिक विज्ञान स्प्रिंट टेस्ट",
                    subtitle = "यांत्रिकी, प्रकाशिकी, आधुनिक भौतिकी व विद्युत",
                    badge = "भौतिकी",
                    mode = "SUBJECT",
                    subjectFilter = SubjectFilter.PHYSICS,
                    yearFilter = null,
                    questionCount = 15,
                    durationMinutes = 25,
                ),
            )

        fun encodeAnswers(selectedAnswers: Map<Int, Int>, questions: List<QuestionEntity>): String =
            questions.joinToString(";") { q ->
                val ans = selectedAnswers[q.id] ?: -1
                "${q.id}:$ans"
            }

        fun decodeAnswers(encoded: String): Map<Int, Int> {
            if (encoded.isBlank()) return emptyMap()
            return encoded.split(";")
                .mapNotNull { pair ->
                    val parts = pair.split(":")
                    if (parts.size == 2) {
                        val qId = parts[0].toIntOrNull()
                        val sel = parts[1].toIntOrNull()
                        if (qId != null && sel != null && sel >= 0) qId to sel else null
                    } else null
                }
                .toMap()
        }

        fun parseQuestionIds(csv: String): List<Int> =
            csv.split(",").mapNotNull { it.trim().toIntOrNull() }

        fun buildSubjectBreakdowns(
            questions: List<QuestionEntity>,
            selectedAnswers: Map<Int, Int>,
        ): List<SubjectBreakdown> {
            return Subject.entries.mapNotNull { subject ->
                val subjQuestions = questions.filter { it.subjectEnum == subject }
                if (subjQuestions.isEmpty()) return@mapNotNull null
                var correct = 0
                var wrong = 0
                var skipped = 0
                subjQuestions.forEach { q ->
                    val sel = selectedAnswers[q.id]
                    when {
                        sel == null -> skipped++
                        sel == q.correctIndex -> correct++
                        else -> wrong++
                    }
                }
                SubjectBreakdown(subject, subjQuestions.size, correct, wrong, skipped)
            }
        }
    }
}
