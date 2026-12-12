package com.nhom3.wordstep.data.content

/** Seed content owned by P2. Map to P5's shared models when integrating Room. */
data class TopicContent(
    val id: String,
    val titleVi: String,
    val titleEn: String,
    val icon: String,
)

/** Not a Room entity or a replacement for the shared Word model. IDs must stay stable. */
data class WordContent(
    val id: String,
    val topicId: String,
    val english: String,
    val vietnamese: String,
    val exampleSentence: String,
    val icon: String,
)

/** Single source for the 30 seed words; screens receive data rather than reading this object. */
object VocabularyCatalog {
    val topics: List<TopicContent> = listOf(
        TopicContent("food-drinks", "Đồ ăn và thức uống", "Food & Drinks", "🍎"),
        TopicContent("daily-life", "Đời sống hằng ngày", "Daily Life", "🏠"),
        TopicContent("school-work", "Trường học và công việc", "School & Work", "📚"),
    )

    val words: List<WordContent> = listOf(
        // Agreed Food & Drinks content supplied by the team; preserve these IDs when seeding Room.
        WordContent("food-drinks-apple", "food-drinks", "apple", "Quả táo", "This apple is very sweet.", "🍎"),
        WordContent("food-drinks-bread", "food-drinks", "bread", "Bánh mì", "Can I have some bread, please?", "🍞"),
        WordContent("food-drinks-rice", "food-drinks", "rice", "Cơm / Gạo", "We usually eat rice for dinner.", "🍚"),
        WordContent("food-drinks-chicken", "food-drinks", "chicken", "Thịt gà", "My mother is cooking chicken.", "🍗"),
        WordContent("food-drinks-egg", "food-drinks", "egg", "Trứng", "There are three eggs in the fridge.", "🥚"),
        WordContent("food-drinks-water", "food-drinks", "water", "Nước", "I'm thirsty. I need some water.", "💧"),
        WordContent("food-drinks-milk", "food-drinks", "milk", "Sữa", "The baby is drinking milk.", "🥛"),
        WordContent("food-drinks-juice", "food-drinks", "juice", "Nước ép", "Do you want some orange juice?", "🧃"),
        WordContent("food-drinks-coffee", "food-drinks", "coffee", "Cà phê", "She doesn't like coffee.", "☕"),
        WordContent("food-drinks-tea", "food-drinks", "tea", "Trà", "My grandfather drinks tea every morning.", "🍵"),

        WordContent("daily-life-home", "daily-life", "home", "nhà", "I go home after school.", "🏠"),
        WordContent("daily-life-morning", "daily-life", "morning", "buổi sáng", "I study in the morning.", "☀️"),
        WordContent("daily-life-clock", "daily-life", "clock", "đồng hồ", "There is a clock on the wall.", "🕒"),
        WordContent("daily-life-family", "daily-life", "family", "gia đình", "My family eats dinner together.", "👪"),
        WordContent("daily-life-door", "daily-life", "door", "cửa ra vào", "Please close the door.", "🚪"),
        WordContent("daily-life-bed", "daily-life", "bed", "giường", "My bed is next to the window.", "🛏️"),
        WordContent("daily-life-shirt", "daily-life", "shirt", "áo sơ mi", "I wear a blue shirt today.", "👕"),
        WordContent("daily-life-bus", "daily-life", "bus", "xe buýt", "I take the bus to school.", "🚌"),
        WordContent("daily-life-park", "daily-life", "park", "công viên", "We walk in the park every evening.", "🌳"),
        WordContent("daily-life-sleep", "daily-life", "sleep", "ngủ", "I sleep for eight hours every night.", "🌙"),

        WordContent("school-work-notebook", "school-work", "notebook", "vở ghi", "I write new words in my notebook.", "📒"),
        WordContent("school-work-pencil", "school-work", "pencil", "bút chì", "This is my pencil.", "✏️"),
        WordContent("school-work-desk", "school-work", "desk", "bàn học, bàn làm việc", "My bag is on the desk.", "🪑"),
        WordContent("school-work-book", "school-work", "book", "quyển sách", "I read a book after class.", "📖"),
        WordContent("school-work-teacher", "school-work", "teacher", "giáo viên", "Our teacher helps us learn English.", "🧑‍🏫"),
        WordContent("school-work-student", "school-work", "student", "học sinh, sinh viên", "She is a student at this school.", "🧑‍🎓"),
        WordContent("school-work-lesson", "school-work", "lesson", "bài học", "The English lesson starts at nine.", "📝"),
        WordContent("school-work-computer", "school-work", "computer", "máy tính", "I use a computer at work.", "💻"),
        WordContent("school-work-office", "school-work", "office", "văn phòng", "My father works in an office.", "🏢"),
        WordContent("school-work-meeting", "school-work", "meeting", "cuộc họp", "We have a meeting on Monday.", "🤝"),
    )

    /** Unknown IDs deliberately return no content; never fall back to another topic. */
    fun wordsForTopic(topicId: String): List<WordContent> = words.filter { it.topicId == topicId }
}
