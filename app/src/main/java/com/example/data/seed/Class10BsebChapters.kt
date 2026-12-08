package com.example.data.seed

import com.example.data.local.ChapterEntity
import com.example.data.local.ExerciseEntity

object Class10BsebChapters {
    const val BOOK_ID = "bseb_c10_ganit"
    const val BOARD_ID = "BSEB"
    const val CLASS_NUM = 10

    fun chapters(): List<ChapterEntity> = listOf(
        ChapterEntity(
            id = "bseb_c10_ch1",
            bookId = BOOK_ID,
            boardId = BOARD_ID,
            classNumber = CLASS_NUM,
            orderIndex = 1,
            titleEn = "Real Numbers",
            titleHi = "वास्तविक संख्याएँ",
            topicTag = "Number System",
            introEn = "Explore Euclid's Division Lemma, the Fundamental Theorem of Arithmetic, irrationality proofs, and decimal expansions of rational numbers.",
            introHi = "यूक्लिड विभाजन प्रमेयिका, अंकगणित की आधारभूत प्रमेय, अपरिमेय संख्याओं की सिद्धि और परिमेय संख्याओं के दशमलव प्रसार को समझें।",
            definitionsPipeEn = "Euclid's Division Lemma: For positive integers a and b, there exist unique integers q and r such that a = bq + r, 0 ≤ r < b.||Fundamental Theorem of Arithmetic: Every composite number can be expressed uniquely as a product of primes (ignoring order).||Rational Number: A number expressible as p/q where p, q are integers and q ≠ 0.",
            definitionsPipeHi = "यूक्लिड विभाजन प्रमेयिका: दो धनात्मक पूर्णांक a और b के लिए अद्वितीय पूर्णांक q और r ऐसे होते हैं कि a = bq + r, 0 ≤ r < b।||अंकगणित की आधारभूत प्रमेय: प्रत्येक भाज्य संख्या को अभाज्य संख्याओं के गुणनफल के रूप में अद्वितीय रूप से व्यक्त किया जा सकता है।||परिमेय संख्या: वह संख्या जिसे p/q के रूप में लिखा जा सके जहाँ p, q पूर्णांक और q ≠ 0 हों।",
            formulasPipe = "a = bq + r  (0 ≤ r < b)||HCF(a, b) × LCM(a, b) = a × b||Terminating decimal iff q = 2ⁿ × 5ᵐ (in lowest form)"
        ),
        ChapterEntity(
            id = "bseb_c10_ch2",
            bookId = BOOK_ID,
            boardId = BOARD_ID,
            classNumber = CLASS_NUM,
            orderIndex = 2,
            titleEn = "Polynomials",
            titleHi = "बहुपद",
            topicTag = "Algebra",
            introEn = "Study geometrical meaning of zeroes of a polynomial, relationship between zeroes and coefficients, and the division algorithm for polynomials.",
            introHi = "बहुपद के शून्यकों का ज्यामितीय अर्थ, शून्यकों और गुणांकों में संबंध तथा बहुपदों के लिए विभाजन एल्गोरिथ्म का अध्ययन करें।",
            definitionsPipeEn = "Zero of a Polynomial: A real number k such that p(k) = 0.||Degree: Highest power of variable x in p(x).||Quadratic Polynomial: Degree 2 polynomial ax² + bx + c (a ≠ 0).",
            definitionsPipeHi = "बहुपद का शून्यक: वह वास्तविक संख्या k जिसके लिए p(k) = 0 हो।||घात: बहुपद p(x) में चर x की अधिकतम घात।||द्विघात बहुपद: घात 2 का बहुपद ax² + bx + c (a ≠ 0)।",
            formulasPipe = "α + β = -b / a||α · β = c / a||p(x) = k[x² - (α + β)x + αβ]||p(x) = g(x) · q(x) + r(x)"
        ),
        ChapterEntity(
            id = "bseb_c10_ch3",
            bookId = BOOK_ID,
            boardId = BOARD_ID,
            classNumber = CLASS_NUM,
            orderIndex = 3,
            titleEn = "Pair of Linear Equations in Two Variables",
            titleHi = "दो चर वाले रैखिक समीकरण युग्म",
            topicTag = "Algebra",
            introEn = "Solve systems of linear equations graphically and algebraically using substitution, elimination, and cross-multiplication methods.",
            introHi = "दो चर वाले रैखिक समीकरण युग्मों को ग्राफीय, प्रतिस्थापन, विलोपन तथा वज्र-गुणन विधियों से हल करना सीखें।",
            definitionsPipeEn = "Consistent Pair: A pair of linear equations with at least one solution.||Inconsistent Pair: Parallel lines with no common solution.||Dependent Pair: Coincident lines having infinitely many solutions.",
            definitionsPipeHi = "संगत युग्म: ऐसा रैखिक समीकरण युग्म जिसका कम से कम एक हल हो।||असंगत युग्म: समांतर रेखाएँ जिनका कोई हल नहीं होता।||आश्रित युग्म: संपाती रेखाएँ जिनके अपरिमित रूप से अनेक हल होते हैं।",
            formulasPipe = "a₁/a₂ ≠ b₁/b₂ ⇒ Unique solution (Intersecting)||a₁/a₂ = b₁/b₂ = c₁/c₂ ⇒ Infinite solutions (Coincident)||a₁/a₂ = b₁/b₂ ≠ c₁/c₂ ⇒ No solution (Parallel)"
        ),
        ChapterEntity(
            id = "bseb_c10_ch4",
            bookId = BOOK_ID,
            boardId = BOARD_ID,
            classNumber = CLASS_NUM,
            orderIndex = 4,
            titleEn = "Quadratic Equations",
            titleHi = "द्विघात समीकरण",
            topicTag = "Algebra",
            introEn = "Master factorisation, completing the square, the quadratic formula, and discriminant analysis for real-world word problems.",
            introHi = "गुणनखंडन, पूर्ण वर्ग विधि, द्विघाती सूत्र और विविक्तकर द्वारा मूलों की प्रकृति का विश्लेषण सीखें।",
            definitionsPipeEn = "Standard Form: ax² + bx + c = 0 where a ≠ 0.||Discriminant (D): D = b² - 4ac, determines the nature of roots.",
            definitionsPipeHi = "मानक रूप: ax² + bx + c = 0 जहाँ a ≠ 0।||विविक्तकर (D): D = b² - 4ac, जो मूलों की प्रकृति बताता है।",
            formulasPipe = "x = (-b ± √(b² - 4ac)) / 2a||D = b² - 4ac||D > 0: Two distinct real roots||D = 0: Two equal real roots (-b/2a)||D < 0: No real roots"
        ),
        ChapterEntity(
            id = "bseb_c10_ch5",
            bookId = BOOK_ID,
            boardId = BOARD_ID,
            classNumber = CLASS_NUM,
            orderIndex = 5,
            titleEn = "Arithmetic Progressions",
            titleHi = "समांतर श्रेढ़ियाँ",
            topicTag = "Algebra",
            introEn = "Understand sequences with constant common difference, compute the nth term, and find sums of finite arithmetic series.",
            introHi = "समान सार्व अंतर वाली श्रेढ़ियों को समझें, nवाँ पद निकालें और प्रथम n पदों का योग ज्ञात करें।",
            definitionsPipeEn = "Arithmetic Progression (AP): List of numbers where each term is obtained by adding a fixed number d to the preceding term.||Common Difference (d): d = aₙ - aₙ₋₁ (can be positive, negative, or zero).",
            definitionsPipeHi = "समांतर श्रेढ़ी (AP): संख्याओं की वह सूची जिसमें प्रत्येक पद पहले पद में एक निश्चित संख्या d जोड़ने पर मिलता है।||सार्व अंतर (d): d = aₙ - aₙ₋₁ (धनात्मक, ऋणात्मक या शून्य हो सकता है)।",
            formulasPipe = "aₙ = a + (n - 1)d||Sₙ = (n / 2)[2a + (n - 1)d]||Sₙ = (n / 2)(a + l)||Sum of first n natural numbers = n(n + 1)/2"
        ),
        ChapterEntity(
            id = "bseb_c10_ch6",
            bookId = BOOK_ID,
            boardId = BOARD_ID,
            classNumber = CLASS_NUM,
            orderIndex = 6,
            titleEn = "Triangles",
            titleHi = "त्रिभुज",
            topicTag = "Geometry",
            introEn = "Prove similarity of triangles using Thales' Basic Proportionality Theorem (BPT), AAA/SAS/SSS criteria, areas theorem, and Pythagoras theorem.",
            introHi = "थेल्स प्रमेय (आधारभूत समानुपातिकता प्रमेय), समरूपता की कसौटियाँ, क्षेत्रफल प्रमेय और पाइथागोरस प्रमेय का अध्ययन करें।",
            definitionsPipeEn = "Similar Triangles: Corresponding angles are equal and corresponding sides are in the same ratio.||BPT (Thales Theorem): A line drawn parallel to one side of a triangle divides the other two sides in the same ratio.",
            definitionsPipeHi = "समरूप त्रिभुज: संगत कोण बराबर हों और संगत भुजाएँ एक ही अनुपात में हों।||थेल्स प्रमेय: किसी त्रिभुज की एक भुजा के समांतर खींची गई रेखा अन्य दो भुजाओं को समान अनुपात में विभाजित करती है।",
            formulasPipe = "DE ∥ BC ⇒ AD/DB = AE/EC||ar(△ABC)/ar(△DEF) = (AB/DE)²||Right △: AC² = AB² + BC²"
        ),
        ChapterEntity(
            id = "bseb_c10_ch7",
            bookId = BOOK_ID,
            boardId = BOARD_ID,
            classNumber = CLASS_NUM,
            orderIndex = 7,
            titleEn = "Coordinate Geometry",
            titleHi = "निर्देशांक ज्यामिति",
            topicTag = "Coordinate Geometry",
            introEn = "Calculate distances between points on the Cartesian plane, internal section ratios, midpoints, and areas of triangles.",
            introHi = "कार्तीय तल में दो बिंदुओं के बीच की दूरी, विभाजन सूत्र, मध्यबिंदु और त्रिभुज का क्षेत्रफल निकालें।",
            definitionsPipeEn = "Abscissa & Ordinate: x-coordinate is abscissa; y-coordinate is ordinate.||Collinear Points: Three points lying on the same straight line (triangle area = 0).",
            definitionsPipeHi = "भुज और कोटि: x-निर्देशांक को भुज और y-निर्देशांक को कोटि कहते हैं।||संरेख बिंदु: एक ही सरल रेखा पर स्थित बिंदु (त्रिभुज का क्षेत्रफल = 0)।",
            formulasPipe = "d = √[(x₂ - x₁)² + (y₂ - y₁)²]||Section: ((m₁x₂ + m₂x₁)/(m₁+m₂), (m₁y₂ + m₂y₁)/(m₁+m₂))||Midpoint: ((x₁+x₂)/2, (y₁+y₂)/2)||Area = ½|x₁(y₂-y₃) + x₂(y₃-y₁) + x₃(y₁-y₂)|"
        ),
        ChapterEntity(
            id = "bseb_c10_ch8",
            bookId = BOOK_ID,
            boardId = BOARD_ID,
            classNumber = CLASS_NUM,
            orderIndex = 8,
            titleEn = "Introduction to Trigonometry",
            titleHi = "त्रिकोणमिति का परिचय",
            topicTag = "Trigonometry",
            introEn = "Learn the six trigonometric ratios, standard angle values (0° to 90°), complementary angle identities, and fundamental Pythagorean identities.",
            introHi = "छह त्रिकोणमितीय अनुपात, विशिष्ट कोणों (0° से 90°) के मान, पूरक कोण और मूल त्रिकोणमितीय सर्वसमिकाएँ सीखें।",
            definitionsPipeEn = "sin θ: Opposite side / Hypotenuse.||cos θ: Adjacent side / Hypotenuse.||tan θ: Opposite side / Adjacent side = sin θ / cos θ.",
            definitionsPipeHi = "sin θ: लंब / कर्ण।||cos θ: आधार / कर्ण।||tan θ: लंब / आधार = sin θ / cos θ।",
            formulasPipe = "sin²θ + cos²θ = 1||1 + tan²θ = sec²θ||1 + cot²θ = cosec²θ||sin(90° - θ) = cos θ||tan(90° - θ) = cot θ"
        ),
        ChapterEntity(
            id = "bseb_c10_ch9",
            bookId = BOOK_ID,
            boardId = BOARD_ID,
            classNumber = CLASS_NUM,
            orderIndex = 9,
            titleEn = "Some Applications of Trigonometry",
            titleHi = "त्रिकोणमिति के कुछ अनुप्रयोग",
            topicTag = "Trigonometry",
            introEn = "Apply angles of elevation and depression to measure heights of towers, buildings, and distances across rivers.",
            introHi = "उन्नयन कोण और अवनमन कोण का उपयोग करके मीनारों, भवनों की ऊँचाई और दूरियाँ ज्ञात करें।",
            definitionsPipeEn = "Line of Sight: Straight line from the observer's eye to the viewed object.||Angle of Elevation: Angle above horizontal when looking upward.||Angle of Depression: Angle below horizontal when looking downward.",
            definitionsPipeHi = "दृष्टि रेखा: प्रेक्षक की आँख से देखी जा रही वस्तु को मिलाने वाली रेखा।||उन्नयन कोण: क्षैतिज स्तर से ऊपर देखने पर बना कोण।||अवनमन कोण: क्षैतिज स्तर से नीचे देखने पर बना कोण।",
            formulasPipe = "tan 30° = 1/√3||tan 45° = 1||tan 60° = √3||Height = Distance × tan(θ)"
        ),
        ChapterEntity(
            id = "bseb_c10_ch10",
            bookId = BOOK_ID,
            boardId = BOARD_ID,
            classNumber = CLASS_NUM,
            orderIndex = 10,
            titleEn = "Circles",
            titleHi = "वृत्त",
            topicTag = "Geometry",
            introEn = "Master tangent properties: perpendicularity to the radius at point of contact and equality of tangents from an external point.",
            introHi = "वृत्त की स्पर्श रेखा, स्पर्श बिंदु पर त्रिज्या से लंबवत संबंध और बाह्य बिंदु से खींची स्पर्श रेखाओं की समान लंबाई सीखें।",
            definitionsPipeEn = "Secant: A line intersecting a circle at two distinct points.||Tangent: A line intersecting a circle at exactly one point (point of contact).",
            definitionsPipeHi = "छेदक रेखा: वृत्त को दो अलग बिंदुओं पर काटने वाली रेखा।||स्पर्श रेखा: वृत्त को केवल एक बिंदु (स्पर्श बिंदु) पर छूने वाली रेखा।",
            formulasPipe = "OP ⊥ tangent PQ at contact point P||Length of tangents from external point: PT = QT||∠PTQ + ∠POQ = 180°"
        ),
        ChapterEntity(
            id = "bseb_c10_ch11",
            bookId = BOOK_ID,
            boardId = BOARD_ID,
            classNumber = CLASS_NUM,
            orderIndex = 11,
            titleEn = "Constructions",
            titleHi = "रचनाएँ",
            topicTag = "Geometry",
            introEn = "Step-by-step compass and straightedge constructions: dividing a line segment in a ratio, similar triangles, and tangents to a circle.",
            introHi = "परकार और पटरी से रेखाखंड का विभाजन, समरूप त्रिभुज की रचना और वृत्त पर स्पर्श रेखाओं की रचना करना सीखें।",
            definitionsPipeEn = "Scale Factor: Ratio of sides of the constructed triangle to the given triangle.||Angle/Perpendicular Bisector: Divides a segment into two equal halves at 90°.",
            definitionsPipeHi = "स्केल गुणक: रचित त्रिभुज और दिए गए त्रिभुज की संगत भुजाओं का अनुपात।||लंब समद्विभाजक: रेखाखंड को 90° पर दो बराबर भागों में बाँटने वाली रेखा।",
            formulasPipe = "Dividing AB in m:n ⇒ mark m + n equal arcs on ray AX||Tangent from external P ⇒ bisect OP at M, draw circle (M, MO)"
        ),
        ChapterEntity(
            id = "bseb_c10_ch12",
            bookId = BOOK_ID,
            boardId = BOARD_ID,
            classNumber = CLASS_NUM,
            orderIndex = 12,
            titleEn = "Areas Related to Circles",
            titleHi = "वृत्तों से संबंधित क्षेत्रफल",
            topicTag = "Mensuration",
            introEn = "Compute perimeter and area of circles, arc lengths, areas of sectors and segments, and combinations of plane figures.",
            introHi = "वृत्त की परिधि व क्षेत्रफल, चाप की लंबाई, त्रिज्यखंड व वृत्तखंड के क्षेत्रफल और संयुक्त आकृतियों के क्षेत्रफल निकालें।",
            definitionsPipeEn = "Sector: Region enclosed by two radii and the corresponding arc.||Segment: Region between a chord and its corresponding arc.",
            definitionsPipeHi = "त्रिज्यखंड: दो त्रिज्याओं और संगत चाप से घिरा क्षेत्र।||वृत्तखंड: जीवा और संगत चाप के बीच का क्षेत्र।",
            formulasPipe = "C = 2πr,  A = πr²||Arc length = (θ / 360°) × 2πr||Sector area = (θ / 360°) × πr²||Segment area = Sector area - △ area"
        ),
        ChapterEntity(
            id = "bseb_c10_ch13",
            bookId = BOOK_ID,
            boardId = BOARD_ID,
            classNumber = CLASS_NUM,
            orderIndex = 13,
            titleEn = "Surface Areas and Volumes",
            titleHi = "पृष्ठीय क्षेत्रफल और आयतन",
            topicTag = "Mensuration",
            introEn = "Solve problems involving combined solids (cuboids, cylinders, cones, spheres, hemispheres), shape conversion, and frustum of a cone.",
            introHi = "संयुक्त ठोसों (घनाभ, बेलन, शंकु, गोला, अर्धगोला) के पृष्ठीय क्षेत्रफल व आयतन, रूपांतरण और शंकु का छिन्नक सीखें।",
            definitionsPipeEn = "Frustum of a Cone: Solid left when the top part of a right circular cone is sliced parallel to its base.",
            definitionsPipeHi = "शंकु का छिन्नक: जब किसी लंबवृत्तीय शंकु को आधार के समांतर काटकर ऊपरी भाग हटाया जाता है तो बचा हुआ ठोस।",
            formulasPipe = "Cylinder: V = πr²h, CSA = 2πrh||Cone: V = ⅓πr²h, CSA = πrl, l = √(r²+h²)||Sphere: V = (4/3)πr³, TSA = 4πr²||Frustum: V = ⅓πh(r₁² + r₂² + r₁r₂)"
        ),
        ChapterEntity(
            id = "bseb_c10_ch14",
            bookId = BOOK_ID,
            boardId = BOARD_ID,
            classNumber = CLASS_NUM,
            orderIndex = 14,
            titleEn = "Statistics",
            titleHi = "सांख्यिकी",
            topicTag = "Statistics",
            introEn = "Compute mean (direct, assumed mean, step-deviation), mode, and median of grouped data, plus cumulative frequency ogives.",
            introHi = "वर्गीकृत आँकड़ों का माध्य (प्रत्यक्ष, कल्पित, पग-विचलन), बहुलक, माध्यक और संचयी बारंबारता वक्र (तोरण) समझें।",
            definitionsPipeEn = "Modal Class: Class interval with the highest frequency.||Median Class: Class interval whose cumulative frequency is just greater than or equal to n/2.",
            definitionsPipeHi = "बहुलक वर्ग: अधिकतम बारंबारता वाला वर्ग अंतराल।||माध्यक वर्ग: वह वर्ग जिसकी संचयी बारंबारता n/2 से ठीक बड़ी या बराबर हो।",
            formulasPipe = "Mean x̄ = Σfᵢxᵢ / Σfᵢ||Mode = l + [(f₁ - f₀)/(2f₁ - f₀ - f₂)] × h||Median = l + [(n/2 - cf)/f] × h||3 Median = Mode + 2 Mean"
        ),
        ChapterEntity(
            id = "bseb_c10_ch15",
            bookId = BOOK_ID,
            boardId = BOARD_ID,
            classNumber = CLASS_NUM,
            orderIndex = 15,
            titleEn = "Probability",
            titleHi = "प्रायिकता",
            topicTag = "Probability",
            introEn = "Calculate theoretical probability for coins, dice, cards, and balls, understanding complementary, sure, and impossible events.",
            introHi = "सिक्के, पासे, ताश और गेंदों पर आधारित सैद्धांतिक प्रायिकता, पूरक, निश्चित और असंभव घटनाएँ सीखें।",
            definitionsPipeEn = "Elementary Event: An event having only one outcome of an experiment.||Complementary Event (Ē): Event 'not E'; P(E) + P(Ē) = 1.",
            definitionsPipeHi = "प्रारंभिक घटना: वह घटना जिसका केवल एक ही परिणाम हो।||पूरक घटना (Ē): 'E नहीं' की घटना; P(E) + P(Ē) = 1।",
            formulasPipe = "P(E) = Favourable outcomes / Total outcomes||0 ≤ P(E) ≤ 1||P(E) + P(not E) = 1||P(Sure) = 1,  P(Impossible) = 0"
        )
    )

    fun exercises(): List<ExerciseEntity> {
        val map = listOf(
            "bseb_c10_ch1" to listOf("Ex 1.1", "Ex 1.2", "Ex 1.3", "Ex 1.4"),
            "bseb_c10_ch2" to listOf("Ex 2.1", "Ex 2.2", "Ex 2.3"),
            "bseb_c10_ch3" to listOf("Ex 3.1", "Ex 3.2", "Ex 3.3", "Ex 3.4", "Ex 3.5", "Ex 3.6"),
            "bseb_c10_ch4" to listOf("Ex 4.1", "Ex 4.2", "Ex 4.3", "Ex 4.4"),
            "bseb_c10_ch5" to listOf("Ex 5.1", "Ex 5.2", "Ex 5.3"),
            "bseb_c10_ch6" to listOf("Ex 6.1", "Ex 6.2", "Ex 6.3", "Ex 6.4", "Ex 6.5"),
            "bseb_c10_ch7" to listOf("Ex 7.1", "Ex 7.2", "Ex 7.3"),
            "bseb_c10_ch8" to listOf("Ex 8.1", "Ex 8.2", "Ex 8.3", "Ex 8.4"),
            "bseb_c10_ch9" to listOf("Ex 9.1"),
            "bseb_c10_ch10" to listOf("Ex 10.1", "Ex 10.2"),
            "bseb_c10_ch11" to listOf("Ex 11.1", "Ex 11.2"),
            "bseb_c10_ch12" to listOf("Ex 12.1", "Ex 12.2", "Ex 12.3"),
            "bseb_c10_ch13" to listOf("Ex 13.1", "Ex 13.2", "Ex 13.3", "Ex 13.4"),
            "bseb_c10_ch14" to listOf("Ex 14.1", "Ex 14.2", "Ex 14.3", "Ex 14.4"),
            "bseb_c10_ch15" to listOf("Ex 15.1")
        )
        val out = mutableListOf<ExerciseEntity>()
        map.forEach { (chId, exCodes) ->
            out += ExerciseEntity(
                id = "${chId}_examples",
                chapterId = chId,
                code = "Examples",
                titleEn = "Solved Examples",
                titleHi = "हल किए गए उदाहरण",
                isSolvedExampleSet = true
            )
            exCodes.forEach { code ->
                val clean = code.lowercase().replace(" ", "").replace(".", "_")
                out += ExerciseEntity(
                    id = "${chId}_$clean",
                    chapterId = chId,
                    code = code,
                    titleEn = "Exercise ${code.removePrefix("Ex ")}",
                    titleHi = "प्रश्नावली ${code.removePrefix("Ex ")}"
                )
            }
        }
        return out
    }
}
