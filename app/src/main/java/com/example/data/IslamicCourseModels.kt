package com.example.data

import com.example.R

data class Ustadh(
    val id: String,
    val name: String,
    val bio: String,
    val specialty: String,
    val rating: Float
) {
    val description: String get() = "$name ($specialty) • $rating ★"
}

data class Course(
    val id: Int,
    val title: String,
    val category: String,
    val description: String,
    val totalLessons: Int,
    val teachers: List<Ustadh>,
    val imageResId: Int? = null
) {
    val durationHours: Int get() = totalLessons * 40 / 60
}

data class Lesson(
    val id: Int, // 1-based index
    val courseId: Int,
    val title: String,
    val pdfBookName: String,
    val pdfBookSummary: String,
    val durationSeconds: Int = 1800 + (id * 27) % 1800 // 30 - 60 minutes
) {
    val durationString: String get() = "${durationSeconds / 60}:${String.format("%02d", durationSeconds % 60)}"
}

data class MasjidProject(
    val id: Int,
    val name: String,
    val location: String,
    val description: String,
    val targetAmount: Double,
    val raisedAmount: Double,
    val urgent: Boolean = false
) {
    val progress: Float get() = (raisedAmount / targetAmount).toFloat().coerceIn(0f, 1f)
}

object IslamicCourseProvider {

    val teachers = listOf(
        Ustadh("ustadh_abu_obaidah", "Ustadh Abu Obaidah", "A graduate of Medina Islamic University specializing in Aqeedah and classic Fiqh text analyses.", "Aqeedah & Fiqh", 4.9f),
        Ustadh("sheikh_omar_suleiman", "Sheikh Omar Al-Suleiman", "Renowned scholar focusing on prophetic biography (Seerah), moral character, and contemporary issues.", "Seerah & Tazkiyah", 4.9f),
        Ustadh("ustadh_muhammad_sharif", "Ustadh Jibril Al-Masri", "Expert in Quranic science, Tajreed rules, classical Arabic literature and poetry.", "Tajweed & Tafsir", 4.8f),
        Ustadh("sheikh_abdul_hamid", "Sheikh Abdul Hamid", "Senior Hadith instructor specializing in Al-Nawawi, Sahih Al-Bukhari, and traditional narration lines.", "Hadith & Tafsir", 4.7f),
        Ustadh("ustadha_fatima_khaled", "Ustadha Fatima bint Khaled", "Scholar in Fiqh of Worship, history of Muslim women scholars, and parenting principles.", "Fiqh & Adab", 4.9f)
    )

    val premiumCourses = listOf(
        Course(
            1, "Riyad As-Salihin Study", "Hadith",
            "An in-depth moral and spiritual guide through Imam al-Nawawi's garden of authentic prophetic narrations, framing active daily conduct.",
            60, listOf(teachers[3], teachers[1]),
            R.drawable.img_generic_course
        ),
        Course(
            2, "Usool at-Thalathah (Three Foundations)", "Aqeedah",
            "The essential explanation of Usool at-Thalathah (The Three Fundamental Principles of Islam), explaining our connection with Allah, the Prophet, and our faith.",
            55, listOf(teachers[0], teachers[4]),
            R.drawable.img_usool_at_thalathah
        ),
        Course(
            3, "Tafsir of Juz Amma", "Tafsir",
            "Deep exegesis study of the final section of the Holy Qur'an, focusing on reflections, revelation contexts, and spiritual guidance.",
            78, listOf(teachers[2], teachers[3])
        ),
        Course(
            4, "Tajweed Rules for Perfect Recitation", "Tajweed",
            "Practical step-by-step recitation guide from beginner vocal positions to expert articulation regulations (makharij and sifat).",
            50, listOf(teachers[2], teachers[4])
        ),
        Course(
            5, "The Sealed Nectar (Detailed Seerah)", "Seerah",
            "A chronological expedition into the life, character, trials, and triumphs of the Prophet Muhammad (PBUH) from early Arabia.",
            90, listOf(teachers[1], teachers[0])
        ),
        Course(
            6, "Fiqh of Worship (Al-Wajiz)", "Fiqh",
            "Comprehensive review of purification, prayer structures, fasting details, zakat distribution rules, and Hajj guidelines.",
            85, listOf(teachers[4], teachers[0])
        ),
        Course(
            7, "Forty Hadith of Al-Nawawi", "Hadith",
            "A mastercourse analyzing the bedrock concepts of Islamic creed, law, moral behavior, and core intention purification.",
            50, listOf(teachers[3], teachers[1])
        ),
        Course(
            8, "Islamic Ethics and Adab (Manners)", "Adab",
            "Nurturing daily disciplines, spiritual mindfulness, conversational etiquette, and filial duties based on Prophetic guidelines.",
            52, listOf(teachers[1], teachers[4])
        ),
        Course(
            9, "History of the Rightly Guided Caliphs", "History",
            "Detailed political, social, and expansionary review of the eras of Abu Bakr, Umar, Uthman, and Ali (may Allah be pleased with them).",
            65, listOf(teachers[1], teachers[0])
        ),
        Course(
            10, "Arabic Language for Quran Comprehension", "Arabic",
            "Vocabulary building, essential verb conjugations, and sentence analysis designed purely to facilitate direct Quran understanding.",
            75, listOf(teachers[2], teachers[0])
        )
    )

    // Procedurally generate exactly 100 courses
    val allCourses: List<Course> by lazy {
        val list = ArrayList<Course>(premiumCourses)
        val categories = listOf("Aqeedah", "Fiqh", "Hadith", "Seerah", "Tajweed", "Tafsir", "Adab", "Arabic", "History")
        val prefixes = listOf("Advanced", "Introduction to", "The Essence of", "Explanation of", "Mastering", "Studies in", "Principles of", "The Golden Gate of")
        val topics = listOf(
            "Purification of the Soul", "Bulugh Al-Maram", "Al-Aqeedah Al-Wasitiyyah", "Islamic Economics",
            "Family Law in Islam", "Stories of the Prophets", "Usool al-Fiqh (Jurisprudence roots)", "Usool al-Hadith",
            "Surah Al-Kahf Reflections", "Quran Memorization Techniques", "Prophetic Duas & Daily Remembrance",
            "The Last 10 Nights of Ramadan", "Sacrifice and Dhul Hijjah", "The Day of Arafah Preparation",
            "Reflecting on Surah Al-Mulk", "Arabic Syntax (An-Nahw)", "Arabic Morphology (As-Sarf)",
            "Prophetic Medicine (Tibb an-Nabawi)", "The Islamic Community (Ummah)", "Manners of the Student",
            "Islamic Wills & Estates", "Sajdah of Forgetfulness Rules", "Fiqh of Fasting", "Charity and Endowment (Waqf)",
            "The Prophet's Intercession", "Names and Attributes of Allah", "Signs of Day of Judgment", "The Hereafter (Akhirah)",
            "Exemplary Muslim Women Scholars", "The Virtues of Friday (Jummuah)", "The Battles of Badr and Uhud", "The Treaty of Hudaybiyyah"
        )
        
        var counter = 11
        var topicIndex = 0
        var categoryIndex = 0
        var prefixIndex = 0
        
        while (list.size < 100) {
            val pref = prefixes[prefixIndex % prefixes.size]
            val topic = topics[topicIndex % topics.size]
            val cat = categories[categoryIndex % categories.size]
            val title = "$pref $topic"
            
            // Avoid duplicates in titles
            if (list.none { it.title.equals(title, ignoreCase = true) }) {
                // Select 2 teachers based on index
                val t1 = teachers[(counter) % teachers.size]
                val t2 = teachers[(counter + 2) % teachers.size]
                val lessonsCount = 50 + (counter * 3) % 51 // 50 to 100 lessons
                
                list.add(
                    Course(
                        id = counter,
                        title = title,
                        category = cat,
                        description = "This intermediate comprehensive track explores detailed perspectives about $topic, designed to elevate professional understanding in $cat.",
                        totalLessons = lessonsCount,
                        teachers = if (t1.id != t2.id) listOf(t1, t2) else listOf(t1)
                    )
                )
                counter++
            }
            topicIndex++
            if (topicIndex % topics.size == 0) {
                categoryIndex++
                prefixIndex++
            }
        }
        list
    }

    // Generate lessons for a course on demand to keep memory light and performant!
    fun getLessonsForCourse(courseId: Int, ustadhName: String): List<Lesson> {
        val course = allCourses.firstOrNull { it.id == courseId } ?: return emptyList()
        return List(course.totalLessons) { index ->
            val lessonNum = index + 1
            Lesson(
                id = lessonNum,
                courseId = courseId,
                title = "Lesson $lessonNum: Al-Hidayah Principles",
                pdfBookName = "Kitab_${course.category}_L_$lessonNum.pdf",
                pdfBookSummary = """
                    --- LESSON BOOK CHAPTER $lessonNum ---
                    Study Topic: Essential teachings governed by $ustadhName.
                    
                    Prophetic Foundation: "Value five before five: your youth before your old age, your health before your sickness, your wealth before your poverty, your free time before your business, and your life before your death."
                    
                    Key Learning Milestones:
                    1. Direct Quranic references and contextual application of knowledge.
                    2. Traditional scholarly commentary on moral responsibilities.
                    3. Purifying intentions (Ikhlas) as the foundation for educational fruit.
                    
                    Review Questions:
                    - How does the student internalize today's spiritual reflection?
                    - List three actionable tips to share with family from this lesson's prophetic wisdom.
                """.trimIndent()
            )
        }
    }

    val charityProjects = listOf(
        MasjidProject(
            1, "Masjid Al-Taqwa Building Fund", "Harar Regional Province",
            "Expansion of a multi-story prayer hall, clean water well installation, and integrated children's Madrasah classrooms.",
            150000.0, 92000.0, true
        ),
        MasjidProject(
            2, "Noor Al-Iman Community Mosq", "Addis Ababa outskirts",
            "Urgent structural concrete roof completion and solar panel arrays to secure uninterrupted power for community study classes.",
            80000.0, 48500.0, false
        ),
        MasjidProject(
            3, "Al-Huda Islamic Centre", "Dessie Town Outpost",
            "Purchasing immediate surrounding plot of land to prevent commercial encroachment and establish permanent Islamic library archives.",
            50000.0, 39900.0, true
        ),
        MasjidProject(
            4, "As-Saliheen Academy Masjid", "Rural Amhara Region",
            "Building high-capacity prayer spaces, teacher housing, and clean washrooms/wudhu facilities for 250 local students.",
            120000.0, 51000.0, false
        )
    )
}
