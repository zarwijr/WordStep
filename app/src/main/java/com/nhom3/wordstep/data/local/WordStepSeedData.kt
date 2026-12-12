package com.nhom3.wordstep.data.local

import com.nhom3.wordstep.data.model.Topic
import com.nhom3.wordstep.data.model.Word

object WordStepSeedData {
    val topics: List<Topic> = listOf(
        Topic(
            id = "food-drinks",
            titleVi = "Đồ ăn và thức uống",
            titleEn = "Food & Drinks",
            icon = "🍽️",
        ),
        Topic(
            id = "daily-life",
            titleVi = "Đời sống hằng ngày",
            titleEn = "Daily Life",
            icon = "☀️",
        ),
        Topic(
            id = "school-work",
            titleVi = "Trường học và công việc",
            titleEn = "School & Work",
            icon = "📚",
        ),
    )

    val words: List<Word> = listOf(
        Word(
            id = "food-drinks-apple",
            topicId = "food-drinks",
            english = "Apple",
            vietnamese = "Quả táo",
            exampleSentence = "This apple is very sweet.",
            exampleVi = "Quả táo này rất ngọt.",
            icon = "🍎",
        ),
        Word(
            id = "food-drinks-bread",
            topicId = "food-drinks",
            english = "Bread",
            vietnamese = "Bánh mì",
            exampleSentence = "Can I have some bread, please?",
            exampleVi = "Cho tôi một ít bánh mì được không?",
            icon = "🍞",
        ),
        Word(
            id = "food-drinks-rice",
            topicId = "food-drinks",
            english = "Rice",
            vietnamese = "Cơm / gạo",
            exampleSentence = "We usually eat rice for dinner.",
            exampleVi = "Chúng tôi thường ăn cơm vào bữa tối.",
            icon = "🍚",
        ),
        Word(
            id = "food-drinks-chicken",
            topicId = "food-drinks",
            english = "Chicken",
            vietnamese = "Thịt gà",
            exampleSentence = "My mother is cooking chicken.",
            exampleVi = "Mẹ tôi đang nấu thịt gà.",
            icon = "🍗",
        ),
        Word(
            id = "food-drinks-egg",
            topicId = "food-drinks",
            english = "Egg",
            vietnamese = "Trứng",
            exampleSentence = "There are three eggs in the fridge.",
            exampleVi = "Có ba quả trứng trong tủ lạnh.",
            icon = "🥚",
        ),
        Word(
            id = "food-drinks-water",
            topicId = "food-drinks",
            english = "Water",
            vietnamese = "Nước",
            exampleSentence = "I'm thirsty. I need some water.",
            exampleVi = "Tôi khát nước. Tôi cần một ít nước.",
            icon = "💧",
        ),
        Word(
            id = "food-drinks-milk",
            topicId = "food-drinks",
            english = "Milk",
            vietnamese = "Sữa",
            exampleSentence = "The baby is drinking milk.",
            exampleVi = "Em bé đang uống sữa.",
            icon = "🥛",
        ),
        Word(
            id = "food-drinks-juice",
            topicId = "food-drinks",
            english = "Juice",
            vietnamese = "Nước ép",
            exampleSentence = "Do you want some orange juice?",
            exampleVi = "Bạn có muốn uống một ít nước cam không?",
            icon = "🧃",
        ),
        Word(
            id = "food-drinks-coffee",
            topicId = "food-drinks",
            english = "Coffee",
            vietnamese = "Cà phê",
            exampleSentence = "She doesn't like coffee.",
            exampleVi = "Cô ấy không thích cà phê.",
            icon = "☕",
        ),
        Word(
            id = "food-drinks-tea",
            topicId = "food-drinks",
            english = "Tea",
            vietnamese = "Trà",
            exampleSentence = "My grandfather drinks tea every morning.",
            exampleVi = "Ông tôi uống trà mỗi sáng.",
            icon = "🍵",
        ),
    )
}
