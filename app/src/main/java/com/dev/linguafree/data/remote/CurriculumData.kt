package com.dev.linguafree.data.remote

object CurriculumData {

    val allChapters: Map<Int, List<String>> = mapOf(
        1 to listOf("Hello", "Good morning", "Good night", "Goodbye"),
        2 to listOf("Please", "Thank you", "You are welcome", "Excuse me"),
        3 to listOf("My name is Alex", "What is your name", "Nice to meet you", "I am from India"),
        4 to listOf("One", "Two", "Five", "Ten"),

        5 to listOf("Water", "Hot tea", "Cold coffee", "Milk"),
        6 to listOf("Bread", "Fresh fruit", "Eggs", "Breakfast is ready"),
        7 to listOf("The menu please", "I am hungry", "Vegetarian food", "The bill please"),
        8 to listOf("Very delicious", "Sweet", "Spicy food", "More water please"),

        9 to listOf("Turn left", "Turn right", "Go straight", "Where is the exit"),
        10 to listOf("Train station", "One bus ticket", "To the airport", "Taxi please"),
        11 to listOf("I have a reservation", "Room key", "Free Wi-Fi", "Check out"),
        12 to listOf("Hospital", "Bank", "Local market", "Police station"),

        13 to listOf("Mother", "Father", "My friend", "Happy family"),
        14 to listOf("Today", "Tomorrow", "Yesterday", "What time is it"),
        15 to listOf("It is sunny", "It is raining", "Very cold", "Nice weather"),
        16 to listOf("How much is this", "Too expensive", "Blue shirt", "I want to buy this"),

        17 to listOf("I am happy", "I am tired", "Very excited", "No problem"),
        18 to listOf("I love music", "Reading books", "Playing football", "Watching movies"),
        19 to listOf("Office", "I am a student", "Important meeting", "Good work"),
        20 to listOf("Help me", "Call a doctor", "I am lost", "I need help")
    )

    val hindiToEnglishChapters: Map<Int, List<String>> = mapOf(
        1 to listOf("Namaste", "Suprabhat", "Shubh ratri", "Alvida"),
        2 to listOf("Kripya", "Dhanyawad", "Aapka swagat hai", "Maaf kijiye")
    )
}
