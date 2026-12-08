package com.example.data.seed

import com.example.data.local.AcademicSessionEntity
import com.example.data.local.BadgeEntity
import com.example.data.local.BoardEntity
import com.example.data.local.ChapterEntity
import com.example.data.local.ExerciseEntity
import com.example.data.local.MathsMasterDao
import com.example.data.local.QuestionEntity
import com.example.data.local.StudentProfileEntity
import com.example.data.local.TextbookEntity

object AllClassesSeeder {

    suspend fun seedIfNeeded(dao: MathsMasterDao) {
        if (dao.countBoards() > 0) return

        val sessions = listOf(
            AcademicSessionEntity("2026-27", "2026–27", isActive = true),
            AcademicSessionEntity("2025-26", "2025–26", isActive = false)
        )
        dao.insertSessions(sessions)

        val boards = listOf(
            BoardEntity("BSEB", "Bihar Board (BSEB)", "बिहार बोर्ड (BSEB)", "BSEB", "BTBC / SCERT & NCERT-aligned curriculum", "बीटीबीसी / एससीईआरटी व एनसीईआरटी पाठ्यक्रम"),
            BoardEntity("CBSE", "CBSE Board", "सीबीएसई बोर्ड", "CBSE", "NCERT official syllabus framework", "एनसीईआरटी आधिकारिक पाठ्यक्रम"),
            BoardEntity("ICSE", "ICSE / ISC Board", "आईसीएसई / आईएससी बोर्ड", "ICSE", "CISCE Mathematics curriculum framework", "सीआईएससीई गणित पाठ्यक्रम"),
            BoardEntity("STATE", "Other State Boards", "अन्य राज्य बोर्ड", "STATE", "Standard NCERT-aligned State Board syllabus", "मानक राज्य बोर्ड गणित पाठ्यक्रम")
        )
        dao.insertBoards(boards)

        val books = mutableListOf<TextbookEntity>()
        val chapters = mutableListOf<ChapterEntity>()
        val exercises = mutableListOf<ExerciseEntity>()
        val questions = mutableListOf<QuestionEntity>()

        for (board in boards) {
            for (cls in 1..12) {
                val isBseb10 = board.id == "BSEB" && cls == 10
                val bookId = if (isBseb10) Class10BsebChapters.BOOK_ID else "${board.id.lowercase()}_c${cls}_math"
                val publisher = when (board.id) {
                    "BSEB" -> "BTBC / SCERT Bihar"
                    "CBSE" -> "NCERT"
                    "ICSE" -> "CISCE Curriculum"
                    else -> "State Board Textbook"
                }
                val titleEn = when {
                    board.id == "BSEB" && cls == 10 -> "Ganit (Mathematics) – Class 10"
                    cls <= 5 -> "Math-Magic – Class $cls (${board.shortCode})"
                    else -> "Mathematics – Class $cls (${board.shortCode})"
                }
                val titleHi = when {
                    board.id == "BSEB" && cls == 10 -> "गणित (BTBC) – कक्षा 10"
                    cls <= 5 -> "गणित का जादू – कक्षा $cls (${board.shortCode})"
                    else -> "गणित – कक्षा $cls (${board.shortCode})"
                }
                books += TextbookEntity(
                    id = bookId,
                    boardId = board.id,
                    classNumber = cls,
                    titleEn = titleEn,
                    titleHi = titleHi,
                    publisher = publisher,
                    session = "2026-27"
                )

                if (isBseb10) {
                    chapters += Class10BsebChapters.chapters()
                    exercises += Class10BsebChapters.exercises()
                    questions += Class10BsebQuestions.questions()
                } else {
                    val specs = gradeChapters(cls, board.id)
                    specs.forEachIndexed { idx, spec ->
                        val chId = "${bookId}_ch${idx + 1}"
                        chapters += ChapterEntity(
                            id = chId,
                            bookId = bookId,
                            boardId = board.id,
                            classNumber = cls,
                            orderIndex = idx + 1,
                            titleEn = spec.titleEn,
                            titleHi = spec.titleHi,
                            topicTag = spec.topic,
                            introEn = spec.introEn,
                            introHi = spec.introHi,
                            definitionsPipeEn = spec.defEn,
                            definitionsPipeHi = spec.defHi,
                            formulasPipe = spec.formula
                        )
                        val exExampleId = "${chId}_examples"
                        val ex1Id = "${chId}_ex${idx + 1}_1"
                        exercises += ExerciseEntity(exExampleId, chId, "Examples", "Solved Examples", "हल किए गए उदाहरण", isSolvedExampleSet = true)
                        exercises += ExerciseEntity(ex1Id, chId, "Ex ${idx + 1}.1", "Exercise ${idx + 1}.1", "प्रश्नावली ${idx + 1}.1")
                        questions += spec.buildQuestions(board.id, cls, bookId, chId, exExampleId, ex1Id)
                    }
                }
            }
        }

        dao.insertTextbooks(books)
        dao.insertChapters(chapters)
        dao.insertExercises(exercises)
        dao.insertQuestions(questions)

        dao.insertBadges(
            listOf(
                BadgeEntity("first_solve", "First Step", "पहला कदम", "Solve your very first math problem.", "अपना पहला गणित प्रश्न हल करें।", "STAR", 25),
                BadgeEntity("five_streak", "Sharp Mind", "तेज़ दिमाग़", "Solve 5 questions correctly.", "5 प्रश्न सही हल करें।", "BOLT", 60),
                BadgeEntity("hard_conqueror", "Board Warrior", "बोर्ड योद्धा", "Solve a Level 4 or Level 5 hard question.", "स्तर 4 या 5 का कठिन प्रश्न हल करें।", "TROPHY", 100),
                BadgeEntity("test_taker", "Exam Ready", "परीक्षा तैयार", "Complete any practice or mock test.", "कोई भी अभ्यास या मॉडल परीक्षा पूरी करें।", "VERIFIED", 75),
                BadgeEntity("daily_hero", "Daily Scholar", "दैनिक विद्यार्थी", "Complete a Daily Challenge.", "दैनिक चुनौती पूरी करें।", "FLAME", 50),
                BadgeEntity("bookworm", "Chapter Master", "अध्याय मास्टर", "Mark a full textbook chapter complete.", "एक पूरा अध्याय पूर्ण करें।", "BOOK", 90)
            )
        )

        if (dao.getProfileOnce() == null) {
            val today = System.currentTimeMillis() / 86_400_000L
            dao.upsertProfile(
                StudentProfileEntity(
                    id = 1,
                    displayName = "Aarav Kumar",
                    selectedClass = 10,
                    selectedBoardId = "BSEB",
                    selectedMedium = "EN",
                    selectedSession = "2026-27",
                    selectedBookId = Class10BsebChapters.BOOK_ID,
                    xp = 0,
                    coins = 20,
                    streakDays = 1,
                    lastActiveEpochDay = today,
                    level = 1
                )
            )
        }
    }

    private data class ChapterSeedSpec(
        val titleEn: String,
        val titleHi: String,
        val topic: String,
        val introEn: String,
        val introHi: String,
        val defEn: String,
        val defHi: String,
        val formula: String,
        val qPromptEn: String,
        val qPromptHi: String,
        val qAnswer: String,
        val qAccept: String,
        val qHintEn: String,
        val qHintHi: String,
        val qStepsEn: String,
        val qStepsHi: String,
        val qDiff: Int,
        val qType: String = "NUMERICAL",
        val qHardPromptEn: String? = null,
        val qHardPromptHi: String? = null,
        val qHardAns: String? = null,
        val qHardStepsEn: String? = null,
        val qHardStepsHi: String? = null
    ) {
        fun buildQuestions(
            boardId: String,
            cls: Int,
            bookId: String,
            chId: String,
            exExampleId: String,
            ex1Id: String
        ): List<QuestionEntity> {
            val list = mutableListOf(
                QuestionEntity(
                    id = "${chId}_q1",
                    boardId = boardId,
                    classNumber = cls,
                    bookId = bookId,
                    chapterId = chId,
                    exerciseId = exExampleId,
                    sourceRef = "Syllabus-Aligned Practice (Class $cls $boardId)",
                    isVerifiedTextbook = false,
                    questionType = qType,
                    difficulty = qDiff,
                    isSolvedExample = true,
                    promptEn = qPromptEn,
                    promptHi = qPromptHi,
                    correctAnswer = qAnswer,
                    acceptableAnswersPipe = qAccept,
                    hintEn = qHintEn,
                    hintHi = qHintHi,
                    givenEn = "Class $cls • $titleEn problem statement.",
                    givenHi = "कक्षा $cls • $titleHi प्रश्न विवरण।",
                    toFindEn = "Evaluate the required exact value.",
                    toFindHi = "वांछित सटीक मान ज्ञात करें।",
                    formulaText = formula.substringBefore("||"),
                    stepsPipeEn = qStepsEn,
                    stepsPipeHi = qStepsHi,
                    finalAnswerEn = qAnswer,
                    finalAnswerHi = qAnswer,
                    verificationEn = "Re-check each arithmetic/algebraic operation to confirm $qAnswer.",
                    verificationHi = "प्रत्येक चरण की पुनः जाँच से उत्तर $qAnswer सत्यापित है।"
                )
            )
            if (qHardPromptEn != null && qHardAns != null) {
                list += QuestionEntity(
                    id = "${chId}_q2",
                    boardId = boardId,
                    classNumber = cls,
                    bookId = bookId,
                    chapterId = chId,
                    exerciseId = ex1Id,
                    sourceRef = "Syllabus-Aligned Practice (Class $cls $boardId)",
                    isVerifiedTextbook = false,
                    questionType = "NUMERICAL",
                    difficulty = if (cls >= 9) 5 else 4,
                    isSolvedExample = false,
                    promptEn = qHardPromptEn,
                    promptHi = qHardPromptHi ?: qHardPromptEn,
                    correctAnswer = qHardAns,
                    acceptableAnswersPipe = qHardAns,
                    hintEn = qHintEn,
                    hintHi = qHintHi,
                    givenEn = "Given conditions in the $titleEn challenge.",
                    givenHi = "$titleHi प्रश्न की दी गई शर्तें।",
                    toFindEn = "Compute the exact final answer.",
                    toFindHi = "सटीक अंतिम उत्तर ज्ञात करें।",
                    formulaText = formula.substringBefore("||"),
                    stepsPipeEn = qHardStepsEn ?: "Apply the chapter formula carefully to obtain $qHardAns.",
                    stepsPipeHi = qHardStepsHi ?: "अध्याय के सूत्र से उत्तर $qHardAns प्राप्त होता है।",
                    finalAnswerEn = qHardAns,
                    finalAnswerHi = qHardAns,
                    verificationEn = "Substitute $qHardAns back into the condition to verify.",
                    verificationHi = "शर्त में $qHardAns रखकर सत्यापित किया गया।"
                )
            }
            return list
        }
    }

    private fun gradeChapters(cls: Int, boardId: String): List<ChapterSeedSpec> = when (cls) {
        1 -> listOf(
            ChapterSeedSpec("Numbers 1 to 20", "संख्याएँ 1 से 20", "Numbers", "Count, read, and compare numbers from 1 to 20.", "1 से 20 तक की संख्याएँ गिनना और पहचानना।", "Counting: Finding how many objects are in a group.", "गिनती: किसी समूह में वस्तुओं की संख्या जानना।", "Next number = n + 1", "What number comes right after 14?", "14 के ठीक बाद कौन-सी संख्या आती है?", "15", "15", "Add 1 to 14.", "14 में 1 जोड़ें।", "Step 1: Count 13, 14, 15.||Step 2: 14 + 1 = 15.", "चरण 1: 14 + 1 = 15।", 1),
            ChapterSeedSpec("Addition", "जोड़", "Arithmetic", "Combine two small groups to find the total.", "दो समूहों को मिलाकर कुल संख्या निकालना।", "Sum: The total obtained after adding.", "योग: जोड़ने पर प्राप्त कुल संख्या।", "a + b = Sum", "Find the sum: 7 + 5 = ?", "जोड़ कीजिए: 7 + 5 = ?", "12", "12", "Count 5 steps forward from 7.", "7 से 5 कदम आगे गिनें।", "Step 1: Start at 7.||Step 2: 8, 9, 10, 11, 12.", "चरण 1: 7 + 5 = 12।", 1, qHardPromptEn = "Riya has 9 apples and gets 8 more. How many apples now?", qHardPromptHi = "रिया के पास 9 सेब हैं और उसे 8 और मिले। कुल कितने सेब हैं?", qHardAns = "17", qHardStepsEn = "Step 1: 9 + 8 = 17 apples.", qHardStepsHi = "चरण 1: 9 + 8 = 17 सेब।"),
            ChapterSeedSpec("Subtraction", "घटाव", "Arithmetic", "Take away objects from a group.", "किसी समूह से संख्या कम करना।", "Difference: Result of subtracting one number from another.", "अंतर: घटाने पर प्राप्त परिणाम।", "a - b = Difference", "Subtract: 9 - 4 = ?", "घटाएँ: 9 - 4 = ?", "5", "5", "Count 4 steps back from 9.", "9 से 4 पीछे गिनें।", "Step 1: 9 - 4 = 5.", "चरण 1: 9 - 4 = 5।", 2)
        )
        2 -> listOf(
            ChapterSeedSpec("Place Value (Tens & Ones)", "स्थानीय मान (दहाई और इकाई)", "Numbers", "Break 2-digit numbers into tens and ones.", "दो अंकों की संख्याओं को दहाई और इकाई में समझें।", "Tens place is 10 times a digit.", "दहाई का मान अंक का 10 गुना होता है।", "Number = 10 × Tens + Ones", "What is 4 tens and 7 ones?", "4 दहाई और 7 इकाई कौन-सी संख्या है?", "47", "47", "40 + 7.", "40 + 7।", "Step 1: 4 × 10 = 40.||Step 2: 40 + 7 = 47.", "चरण 1: 40 + 7 = 47।", 1),
            ChapterSeedSpec("2-Digit Addition & Subtraction", "दो अंकों का जोड़ व घटाव", "Arithmetic", "Add and subtract with carrying and borrowing.", "हासिल के साथ जोड़ व घटाव सीखें।", "Carry: Moving 10 ones to 1 ten.", "हासिल: 10 इकाई को 1 दहाई बनाना।", "Sum = a + b", "Solve: 36 + 27 = ?", "हल करें: 36 + 27 = ?", "63", "63", "6 + 7 = 13 (write 3, carry 1).", "6 + 7 = 13 (3 लिखें, हासिल 1)।", "Step 1: Ones: 6+7=13.||Step 2: Tens: 3+2+1=6 ⇒ 63.", "चरण 1: 36 + 27 = 63।", 2, qHardPromptEn = "Solve: 82 - 47 = ?", qHardPromptHi = "हल करें: 82 - 47 = ?", qHardAns = "35", qHardStepsEn = "Step 1: Borrow 1 ten: 12 - 7 = 5.||Step 2: 7 - 4 = 3 ⇒ 35.", qHardStepsHi = "चरण 1: 82 - 47 = 35।")
        )
        3 -> listOf(
            ChapterSeedSpec("3-Digit Numbers", "तीन अंकों की संख्याएँ", "Numbers", "Hundreds, tens, and ones up to 1000.", "1000 तक की संख्याएँ और विस्तारित रूप।", "1 Hundred = 10 Tens = 100 Ones.", "1 सैकड़ा = 100 इकाई।", "100H + 10T + O", "Write the number for 500 + 40 + 9.", "500 + 40 + 9 की संख्या लिखें।", "549", "549", "Combine hundreds, tens, ones.", "तीनों को जोड़ें।", "Step 1: 500 + 40 + 9 = 549.", "चरण 1: 549।", 1),
            ChapterSeedSpec("Multiplication Basics", "गुणा की मूल बातें", "Arithmetic", "Repeated addition and times tables.", "बार-बार जोड़ और पहाड़े।", "Product: Answer of multiplication.", "गुणनफल: गुणा का उत्तर।", "a × b = Product", "Find: 12 × 6 = ?", "गुणा करें: 12 × 6 = ?", "72", "72", "10×6 + 2×6.", "60 + 12।", "Step 1: 10×6 = 60, 2×6 = 12.||Step 2: 60 + 12 = 72.", "चरण 1: 12 × 6 = 72।", 2, qHardPromptEn = "There are 8 rows with 15 chairs each. Total chairs?", qHardPromptHi = "8 पंक्तियों में प्रत्येक में 15 कुर्सियाँ हैं। कुल कुर्सियाँ?", qHardAns = "120", qHardStepsEn = "Step 1: 8 × 15 = 120.", qHardStepsHi = "चरण 1: 8 × 15 = 120।")
        )
        4 -> listOf(
            ChapterSeedSpec("Division & Remainders", "भाग और शेषफल", "Arithmetic", "Share quantities equally and check using Dividend = Divisor × Quotient + Remainder.", "बराबर बाँटना और भाग की जाँच।", "Dividend = Divisor × Quotient + Remainder.", "भाज्य = भाजक × भागफल + शेषफल।", "D = d × q + r", "What is 144 ÷ 12?", "144 ÷ 12 का मान क्या है?", "12", "12", "12 × 12 = ?", "12 का पहाड़ा याद करें।", "Step 1: 12 × 12 = 144 ⇒ 144 ÷ 12 = 12.", "चरण 1: 144 ÷ 12 = 12।", 2),
            ChapterSeedSpec("Perimeter of Shapes", "आकृतियों का परिमाप", "Mensuration", "Measure the boundary length of squares and rectangles.", "वर्ग और आयत की बाहरी सीमा की लंबाई।", "Perimeter: Total length of all sides.", "परिमाप: सभी भुजाओं का योग।", "Rectangle P = 2(l + b)||Square P = 4a", "Find the perimeter of a rectangle of length 9 cm and breadth 5 cm.", "9 cm लंबाई और 5 cm चौड़ाई वाले आयत का परिमाप ज्ञात करें।", "28", "28||28 cm", "Use 2 × (l + b).", "2 × (9 + 5)।", "Step 1: l + b = 14.||Step 2: 2 × 14 = 28 cm.", "चरण 1: 2 × (9 + 5) = 28 cm।", 3)
        )
        5 -> listOf(
            ChapterSeedSpec("Fractions & Decimals", "भिन्न और दशमलव", "Numbers", "Equivalent fractions, addition of fractions, and tenths/hundredths.", "तुल्य भिन्न, भिन्नों का जोड़ और दशमलव।", "Fraction = Numerator / Denominator.", "भिन्न = अंश / हर।", "a/c + b/c = (a+b)/c", "Convert 3/4 to a decimal.", "3/4 को दशमलव में बदलें।", "0.75", "0.75||.75", "Divide 3 by 4 (or multiply top & bottom by 25).", "3 को 4 से भाग दें।", "Step 1: (3×25)/(4×25) = 75/100 = 0.75.", "चरण 1: 75/100 = 0.75।", 2),
            ChapterSeedSpec("Factors & Multiples", "गुणनखंड और गुणज", "Number System", "Find LCM and HCF using multiples and factor trees.", "लघुत्तम और महत्तम समापवर्त्य निकालें।", "LCM: Smallest common multiple.", "LCM: सबसे छोटा उभयनिष्ठ गुणज।", "LCM(a,b)", "Find the LCM of 12 and 18.", "12 और 18 का LCM ज्ञात करें।", "36", "36", "Multiples of 18: 18, 36, 54...", "18 के गुणज: 18, 36...", "Step 1: 12 = 2²×3, 18 = 2×3².||Step 2: LCM = 2²×3² = 36.", "चरण 1: LCM = 36।", 3, qHardPromptEn = "Find the HCF of 24 and 36.", qHardPromptHi = "24 और 36 का HCF ज्ञात करें।", qHardAns = "12", qHardStepsEn = "Step 1: Common factors up to 12. HCF = 12.", qHardStepsHi = "चरण 1: HCF = 12।")
        )
        6 -> listOf(
            ChapterSeedSpec("Integers", "पूर्णांक", "Numbers", "Positive, negative numbers and zero on the number line.", "संख्या रेखा पर धनात्मक, ऋणात्मक और शून्य।", "Additive inverse of a is -a.", "a का योज्य प्रतिलोम -a है।", "a + (-a) = 0", "Evaluate: (-15) + 23", "मान निकालें: (-15) + 23", "8", "8", "23 - 15.", "23 - 15।", "Step 1: 23 - 15 = 8.", "चरण 1: 8।", 2),
            ChapterSeedSpec("Ratio & Proportion", "अनुपात और समानुपात", "Arithmetic", "Compare quantities using ratios and unitary method.", "अनुपात और ऐकिक विधि।", "a : b = c : d ⇒ ad = bc.", "a : b = c : d ⇒ ad = bc।", "a/b = c/d", "If 5 pens cost ₹60, what is the cost of 8 pens?", "यदि 5 कलमों का मूल्य ₹60 है, तो 8 कलमों का मूल्य क्या होगा?", "96", "96||₹96", "First find cost of 1 pen.", "पहले 1 कलम का मूल्य निकालें।", "Step 1: 1 pen = 60/5 = ₹12.||Step 2: 8 pens = 8×12 = ₹96.", "चरण 1: 12 × 8 = ₹96।", 3)
        )
        7 -> listOf(
            ChapterSeedSpec("Simple Equations", "सरल समीकरण", "Algebra", "Balance and solve linear equations in one variable.", "एक चर वाले सरल समीकरण हल करें।", "Transposing changes + to - and × to ÷.", "पक्षांतरण से चिह्न बदल जाता है।", "ax + b = c ⇒ x = (c-b)/a", "Solve for x: 3x + 7 = 22", "x के लिए हल करें: 3x + 7 = 22", "5", "5", "Subtract 7 from both sides first.", "पहले 22 से 7 घटाएँ।", "Step 1: 3x = 22 - 7 = 15.||Step 2: x = 15/3 = 5.", "चरण 1: 3x = 15 ⇒ x = 5।", 2),
            ChapterSeedSpec("Comparing Quantities", "राशियों की तुलना", "Arithmetic", "Percentages, profit/loss, and simple interest.", "प्रतिशत, लाभ-हानि और साधारण ब्याज।", "SI = (P × R × T) / 100.", "साधारण ब्याज = (मूलधन × दर × समय)/100।", "SI = PRT / 100", "Find simple interest on ₹2000 at 5% p.a. for 3 years.", "₹2000 पर 5% वार्षिक दर से 3 वर्ष का साधारण ब्याज ज्ञात करें।", "300", "300||₹300", "Multiply 2000 × 5 × 3 and divide by 100.", "2000 × 5 × 3 / 100।", "Step 1: SI = (2000×5×3)/100 = ₹300.", "चरण 1: SI = ₹300।", 3)
        )
        8 -> listOf(
            ChapterSeedSpec("Squares & Square Roots", "वर्ग और वर्गमूल", "Number System", "Perfect squares, Pythagorean triplets, and prime factorisation roots.", "पूर्ण वर्ग, पाइथागोरस त्रिक और वर्गमूल।", "If n² = m then √m = n (n ≥ 0).", "यदि n² = m तो √m = n।", "√(a×b) = √a × √b", "Find the square root of 1764.", "1764 का वर्गमूल ज्ञात करें।", "42", "42", "1764 = 4 × 441 = 2² × 21².", "1764 = 2² × 3² × 7²।", "Step 1: 1764 = 2² × 3² × 7².||Step 2: √1764 = 2×3×7 = 42.", "चरण 1: √1764 = 42।", 3),
            ChapterSeedSpec("Algebraic Identities", "बीजीय सर्वसमिकाएँ", "Algebra", "Expand and factorise using standard identities.", "मानक सर्वसमिकाओं का प्रयोग।", "(a+b)² = a² + 2ab + b².", "(a+b)² = a² + 2ab + b²।", "a² - b² = (a-b)(a+b)", "Evaluate using identity: 51² - 49².", "सर्वसमिका से मान निकालें: 51² - 49²।", "200", "200", "Use (51 - 49)(51 + 49).", "(51 - 49)(51 + 49) लगाएँ।", "Step 1: (51 - 49)(51 + 49) = 2 × 100 = 200.", "चरण 1: 2 × 100 = 200।", 3, qHardPromptEn = "If x + 1/x = 5, find x² + 1/x².", qHardPromptHi = "यदि x + 1/x = 5, तो x² + 1/x² ज्ञात करें।", qHardAns = "23", qHardStepsEn = "Step 1: Square both sides: x² + 2 + 1/x² = 25.||Step 2: x² + 1/x² = 23.", qHardStepsHi = "चरण 1: 25 - 2 = 23।")
        )
        9 -> listOf(
            ChapterSeedSpec("Number Systems", "संख्या पद्धति", "Number System", "Rational, irrational numbers, laws of exponents for real numbers.", "परिमेय, अपरिमेय और घातांक नियम।", "aᵐ · aⁿ = aᵐ⁺ⁿ.", "aᵐ · aⁿ = aᵐ⁺ⁿ।", "(aᵐ)ⁿ = aᵐⁿ", "Evaluate: 64^(1/2) + 32^(1/5).", "मान निकालें: 64^(1/2) + 32^(1/5)।", "10", "10", "√64 = 8 and ⁵√32 = 2.", "√64 = 8 और ⁵√32 = 2।", "Step 1: 64^(1/2) = 8; 32^(1/5) = 2.||Step 2: 8 + 2 = 10.", "चरण 1: 8 + 2 = 10।", 2),
            ChapterSeedSpec("Polynomials & Remainder Theorem", "बहुपद और शेषफल प्रमेय", "Algebra", "Factor theorem, remainder theorem, and cubic identities.", "गुणनखंड व शेषफल प्रमेय।", "Remainder when p(x) is divided by (x - a) is p(a).", "(x-a) से भाग देने पर शेषफल p(a) होता है।", "p(a) = Remainder", "Find the remainder when x³ + 3x² + 3x + 1 is divided by x - 1.", "x³ + 3x² + 3x + 1 को x - 1 से भाग देने पर शेषफल ज्ञात करें।", "8", "8", "Put x = 1 into the polynomial.", "बहुपद में x = 1 रखें।", "Step 1: p(1) = 1 + 3 + 3 + 1 = 8.", "चरण 1: p(1) = 8।", 3, qHardPromptEn = "If x - 1 is a factor of kx² - 3x + k, find k (as fraction or decimal).", qHardPromptHi = "यदि x - 1, kx² - 3x + k का गुणनखंड है, तो k ज्ञात करें।", qHardAns = "1.5", qHardStepsEn = "Step 1: p(1) = k - 3 + k = 0 ⇒ 2k = 3 ⇒ k = 3/2 = 1.5.", qHardStepsHi = "चरण 1: 2k = 3 ⇒ k = 1.5।"),
            ChapterSeedSpec("Heron's Formula", "हीरोन का सूत्र", "Mensuration", "Area of a triangle using only its three side lengths.", "तीन भुजाओं से त्रिभुज का क्षेत्रफल।", "Semi-perimeter s = (a + b + c)/2.", "अर्ध-परिमाप s = (a + b + c)/2।", "Area = √[s(s-a)(s-b)(s-c)]", "Find the area of a triangle with sides 13 cm, 14 cm, and 15 cm.", "13 cm, 14 cm और 15 cm भुजाओं वाले त्रिभुज का क्षेत्रफल ज्ञात करें।", "84", "84||84 cm²", "s = (13+14+15)/2 = 21.", "s = 21 निकालें।", "Step 1: s = 21.||Step 2: √(21×8×7×6) = √7056 = 84 cm².", "चरण 1: √(21×8×7×6) = 84 cm²।", 4)
        )
        10 -> listOf(
            // CBSE / ICSE / State Class 10
            ChapterSeedSpec("Real Numbers", "वास्तविक संख्याएँ", "Number System", "Fundamental theorem of arithmetic, HCF/LCM, and irrationality proofs ($boardId syllabus).", "अंकगणित की आधारभूत प्रमेय और HCF/LCM ($boardId)।", "HCF(a,b) × LCM(a,b) = a × b.", "HCF × LCM = दोनों संख्याओं का गुणनफल।", "HCF(a,b) × LCM(a,b) = a × b", "Find HCF(96, 404).", "96 और 404 का HCF ज्ञात करें।", "4", "4", "96 = 2⁵ × 3 and 404 = 2² × 101.", "अभाज्य गुणनखंड करें।", "Step 1: 96 = 2⁵×3, 404 = 2²×101.||Step 2: HCF = 2² = 4.", "चरण 1: HCF = 4।", 2, qHardPromptEn = "Find LCM(96, 404).", qHardPromptHi = "96 और 404 का LCM ज्ञात करें।", qHardAns = "9696", qHardStepsEn = "Step 1: (96 × 404)/4 = 24 × 404 = 9696.", qHardStepsHi = "चरण 1: 24 × 404 = 9696।"),
            ChapterSeedSpec("Quadratic Equations", "द्विघात समीकरण", "Algebra", "Factorisation, quadratic formula, and discriminant nature of roots.", "द्विघाती सूत्र और विविक्तकर।", "D = b² - 4ac.", "D = b² - 4ac।", "x = (-b ± √D) / 2a", "Find the discriminant of 3x² - 2x + 1/3 = 0.", "3x² - 2x + 1/3 = 0 का विविक्तकर ज्ञात करें।", "0", "0", "D = (-2)² - 4(3)(1/3).", "D = 4 - 4।", "Step 1: D = 4 - 4 = 0 (two equal real roots: 1/3).", "चरण 1: D = 0।", 3),
            ChapterSeedSpec("Trigonometry", "त्रिकोणमिति", "Trigonometry", "Trigonometric ratios, standard values, and identities.", "त्रिकोणमितीय अनुपात और सर्वसमिकाएँ।", "sin²θ + cos²θ = 1.", "sin²θ + cos²θ = 1।", "sec²θ - tan²θ = 1", "Evaluate: 9 sec²A - 9 tan²A.", "मान निकालें: 9 sec²A - 9 tan²A।", "9", "9", "Factor out 9.", "9 उभयनिष्ठ लें।", "Step 1: 9(sec²A - tan²A) = 9(1) = 9.", "चरण 1: 9 × 1 = 9।", 3),
            ChapterSeedSpec("Coordinate Geometry", "निर्देशांक ज्यामिति", "Coordinate Geometry", "Distance formula and section formula on Cartesian plane.", "दूरी सूत्र और विभाजन सूत्र।", "d = √[(x₂-x₁)² + (y₂-y₁)²].", "दूरी सूत्र।", "d = √[(x₂-x₁)² + (y₂-y₁)²]", "Find the distance of point (6, 8) from the origin (0, 0).", "मूल बिंदु (0, 0) से बिंदु (6, 8) की दूरी ज्ञात करें।", "10", "10", "√(6² + 8²).", "√(36 + 64)।", "Step 1: √(36 + 64) = √100 = 10.", "चरण 1: 10।", 2)
        )
        11 -> listOf(
            ChapterSeedSpec("Sets & Functions", "समुच्चय और फलन", "Sets", "Union, intersection, complements, domain and range of functions.", "सम्मिलन, सर्वनिष्ठ, प्रांत और परिसर।", "n(A ∪ B) = n(A) + n(B) - n(A ∩ B).", "n(A ∪ B) = n(A) + n(B) - n(A ∩ B)।", "n(A ∪ B) = n(A) + n(B) - n(A ∩ B)", "If n(A) = 17, n(B) = 23, and n(A ∪ B) = 38, find n(A ∩ B).", "यदि n(A)=17, n(B)=23, n(A∪B)=38 तो n(A∩B) ज्ञात करें।", "2", "2", "17 + 23 - 38.", "17 + 23 - 38।", "Step 1: n(A ∩ B) = 17 + 23 - 38 = 40 - 38 = 2.", "चरण 1: 40 - 38 = 2।", 2),
            ChapterSeedSpec("Complex Numbers", "सम्मिश्र संख्याएँ", "Algebra", "Imaginary unit i = √(-1), modulus, and conjugate.", "काल्पनिक इकाई i, मापांक और संयुग्मी।", "|a + ib| = √(a² + b²).", "|a + ib| = √(a² + b²)।", "i² = -1, |z| = √(a²+b²)", "Find the modulus of z = 3 - 4i.", "z = 3 - 4i का मापांक ज्ञात करें।", "5", "5", "√(3² + (-4)²).", "√(9 + 16)।", "Step 1: |z| = √(9 + 16) = √25 = 5.", "चरण 1: |z| = 5।", 3),
            ChapterSeedSpec("Permutations & Combinations", "क्रमचय और संचय", "Combinatorics", "Counting principles, factorials, ⁿPᵣ and ⁿCᵣ.", "गणन सिद्धांत, ⁿPᵣ और ⁿCᵣ।", "ⁿCᵣ = n! / [r!(n-r)!].", "ⁿCᵣ = n! / [r!(n-r)!]।", "ⁿCᵣ = n! / (r!(n-r)!)", "Evaluate ⁸C₃.", "⁸C₃ का मान ज्ञात करें।", "56", "56", "(8 × 7 × 6) / (3 × 2 × 1).", "(8×7×6)/6।", "Step 1: (8×7×6)/6 = 56.", "चरण 1: 56।", 3, qHardPromptEn = "If ⁿC₈ = ⁿC₂, find ⁿC₂ (enter numeric value).", qHardPromptHi = "यदि ⁿC₈ = ⁿC₂, तो ⁿC₂ का मान ज्ञात करें।", qHardAns = "45", qHardStepsEn = "Step 1: n = 8 + 2 = 10.||Step 2: ¹⁰C₂ = (10×9)/2 = 45.", qHardStepsHi = "चरण 1: n = 10 ⇒ ¹⁰C₂ = 45।"),
            ChapterSeedSpec("Limits & Derivatives", "सीमा और अवकलज", "Calculus", "Evaluate limits and differentiate algebraic & trig functions.", "सीमाएँ और अवकलज।", "d/dx (xⁿ) = n·xⁿ⁻¹.", "d/dx (xⁿ) = n·xⁿ⁻¹।", "lim(x→0) (sin x)/x = 1", "Evaluate lim(x→2) (x² - 4)/(x - 2).", "मान निकालें: lim(x→2) (x² - 4)/(x - 2)।", "4", "4", "Factor numerator as (x-2)(x+2).", "(x-2)(x+2) में गुणनखंड करें।", "Step 1: Cancel (x-2) ⇒ lim(x→2)(x+2) = 4.", "चरण 1: 2 + 2 = 4।", 4)
        )
        else -> listOf( // Class 12
            ChapterSeedSpec("Matrices & Determinants", "आव्यूह और सारणिक", "Linear Algebra", "Matrix multiplication, inverse, determinants, and Cramers/matrix method.", "आव्यूह गुणन, व्युत्क्रम और सारणिक।", "det([[a,b],[c,d]]) = ad - bc.", "सारणिक = ad - bc।", "|A| = ad - bc", "Evaluate determinant |2  4 ; -5  -1|.", "सारणिक |2  4 ; -5  -1| का मान ज्ञात करें।", "18", "18", "(2)(-1) - (4)(-5).", "-2 - (-20)।", "Step 1: -2 - (-20) = -2 + 20 = 18.", "चरण 1: -2 + 20 = 18।", 3),
            ChapterSeedSpec("Continuity & Differentiability", "सांतत्य और अवकलनीयता", "Calculus", "Chain rule, implicit differentiation, and logarithmic derivatives.", "श्रृंखला नियम और अवकलनीयता।", "d/dx [f(g(x))] = f'(g(x))·g'(x).", "श्रृंखला नियम।", "d/dx(eˣ) = eˣ, d/dx(ln x) = 1/x", "Find dy/dx at x = 2 if y = 3x² - 5x + 1.", "यदि y = 3x² - 5x + 1 हो, तो x = 2 पर dy/dx ज्ञात करें।", "7", "7", "Differentiate first: dy/dx = 6x - 5.", "dy/dx = 6x - 5।", "Step 1: dy/dx = 6x - 5.||Step 2: At x = 2: 6(2) - 5 = 7.", "चरण 1: 12 - 5 = 7।", 4),
            ChapterSeedSpec("Integrals", "समाकलन", "Calculus", "Indefinite and definite integration by substitution, parts, and partial fractions.", "अनिश्चित और निश्चित समाकलन।", "∫ xⁿ dx = xⁿ⁺¹/(n+1) + C (n ≠ -1).", "घात नियम।", "∫ₐᵇ f(x)dx = F(b) - F(a)", "Evaluate the definite integral ∫₀² (3x²) dx.", "निश्चित समाकलन ∫₀² (3x²) dx का मान ज्ञात करें।", "8", "8", "Antiderivative of 3x² is x³.", "3x² का समाकलन x³ है।", "Step 1: [x³]₀² = 2³ - 0³ = 8.", "चरण 1: 2³ - 0³ = 8।", 4, qHardPromptEn = "Evaluate ∫₁³ (2x + 1) dx.", qHardPromptHi = "∫₁³ (2x + 1) dx का मान ज्ञात करें।", qHardAns = "10", qHardStepsEn = "Step 1: [x² + x]₁³ = (9+3) - (1+1) = 12 - 2 = 10.", qHardStepsHi = "चरण 1: 12 - 2 = 10।"),
            ChapterSeedSpec("Vectors & 3D Geometry", "सदिश और त्रिविमीय ज्यामिति", "Vectors", "Dot product, cross product, direction cosines, and lines/planes in 3D.", "अदिश गुणनफल, सदिश गुणनफल और 3D रेखाएँ।", "a · b = a₁b₁ + a₂b₂ + a₃b₃.", "अदिश गुणनफल।", "|a| = √(x²+y²+z²)", "Find the dot product of a = 2i + 3j - k and b = i - j + 4k.", "a = 2i + 3j - k और b = i - j + 4k का अदिश गुणनफल ज्ञात करें।", "-5", "-5", "2(1) + 3(-1) + (-1)(4).", "2 - 3 - 4।", "Step 1: 2 - 3 - 4 = -5.", "चरण 1: -5।", 4),
            ChapterSeedSpec("Differential Equations", "अवकल समीकरण", "Calculus", "Order, degree, variable separable, and linear differential equations.", "कोटि, घात और अवकल समीकरणों का हल।", "Order = highest derivative present.", "कोटि = उच्चतम अवकलज।", "dy/dx + Py = Q", "What is the order of (d³y/dx³) + 2(d²y/dx²) + y = 0?", "अवकल समीकरण d³y/dx³ + 2d²y/dx² + y = 0 की कोटि क्या है?", "3", "3", "Check the highest derivative.", "सबसे बड़ा अवकलज देखें।", "Step 1: Highest derivative is d³y/dx³, so order = 3.", "चरण 1: कोटि = 3।", 3),
            ChapterSeedSpec("Probability (Bayes & Conditional)", "प्रायिकता (सप्रतिबंध व बेज़)", "Probability", "Conditional probability, independent events, and Bayes' theorem.", "सप्रतिबंध प्रायिकता और बेज़ प्रमेय।", "P(A|B) = P(A ∩ B) / P(B).", "P(A|B) = P(A ∩ B) / P(B)।", "P(A|B) = P(A ∩ B) / P(B)", "If P(A ∩ B) = 0.15 and P(B) = 0.5, find P(A|B).", "यदि P(A ∩ B) = 0.15 और P(B) = 0.5 हो, तो P(A|B) ज्ञात करें।", "0.3", "0.3||3/10", "Divide 0.15 by 0.5.", "0.15 / 0.5।", "Step 1: P(A|B) = 0.15 / 0.5 = 0.3.", "चरण 1: 0.3।", 4)
        )
    }
}
