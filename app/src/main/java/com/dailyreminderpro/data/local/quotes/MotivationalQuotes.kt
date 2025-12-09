package com.dailyreminderpro.data.local.quotes

/**
 * Collection of motivational quotes to display in notifications.
 */
object MotivationalQuotes {
    
    private val quotes = listOf(
        "The secret of getting ahead is getting started." to "Mark Twain",
        "It's not about having time, it's about making time." to "Unknown",
        "Small daily improvements lead to stunning results." to "Robin Sharma",
        "Your future is created by what you do today." to "Robert Kiyosaki",
        "The only way to do great work is to love what you do." to "Steve Jobs",
        "Success is the sum of small efforts repeated day in and day out." to "Robert Collier",
        "Don't watch the clock; do what it does. Keep going." to "Sam Levenson",
        "The best time to plant a tree was 20 years ago. The second best time is now." to "Chinese Proverb",
        "Believe you can and you're halfway there." to "Theodore Roosevelt",
        "Action is the foundational key to all success." to "Pablo Picasso",
        "The harder you work for something, the greater you'll feel when you achieve it." to "Unknown",
        "Dream big. Start small. Act now." to "Robin Sharma",
        "Consistency is what transforms average into excellence." to "Unknown",
        "Every accomplishment starts with the decision to try." to "John F. Kennedy",
        "You don't have to be great to start, but you have to start to be great." to "Zig Ziglar",
        "A year from now you'll wish you had started today." to "Karen Lamb",
        "The only limit to our realization of tomorrow will be our doubts of today." to "Franklin D. Roosevelt",
        "Motivation gets you going, but habit keeps you growing." to "John Maxwell",
        "Focus on being productive instead of busy." to "Tim Ferriss",
        "The journey of a thousand miles begins with one step." to "Lao Tzu",
        "What you do today can improve all your tomorrows." to "Ralph Marston",
        "Discipline is the bridge between goals and accomplishment." to "Jim Rohn",
        "Your habits shape your future." to "Unknown",
        "Make each day your masterpiece." to "John Wooden",
        "Progress, not perfection." to "Unknown",
        "Stay committed to your decisions, but flexible in your approach." to "Tony Robbins",
        "The best preparation for tomorrow is doing your best today." to "H. Jackson Brown Jr.",
        "Don't let yesterday take up too much of today." to "Will Rogers",
        "Success usually comes to those who are too busy to be looking for it." to "Henry David Thoreau",
        "Wake up with determination. Go to bed with satisfaction." to "Unknown"
    )
    
    /**
     * Get a random motivational quote.
     * @return Pair of (quote, author)
     */
    fun getRandomQuote(): Pair<String, String> {
        return quotes.random()
    }
    
    /**
     * Get a quote for a specific time of day.
     */
    fun getQuoteForTimeOfDay(hour: Int): Pair<String, String> {
        return when (hour) {
            in 5..11 -> morningQuotes.random()
            in 12..17 -> afternoonQuotes.random()
            else -> eveningQuotes.random()
        }
    }
    
    private val morningQuotes = listOf(
        "Rise and shine! Today is full of possibilities." to "Unknown",
        "Good morning! Make today amazing." to "Unknown",
        "Every morning brings new potential." to "Unknown",
        "The secret of getting ahead is getting started." to "Mark Twain",
        "Today is a new day. Don't let your history interfere with your destiny." to "Steve Maraboli"
    )
    
    private val afternoonQuotes = listOf(
        "Keep pushing! The afternoon is where progress happens." to "Unknown",
        "Stay focused and keep going." to "Unknown",
        "You're doing great! Keep up the momentum." to "Unknown",
        "Half the day, double the determination." to "Unknown",
        "Productivity is never an accident." to "Paul J. Meyer"
    )
    
    private val eveningQuotes = listOf(
        "Finish strong! You've got this." to "Unknown",
        "End your day on a positive note." to "Unknown",
        "Reflect on your progress today." to "Unknown",
        "Tomorrow is another chance to shine." to "Unknown",
        "Rest well, you've earned it." to "Unknown"
    )
    
    /**
     * Get a category-specific quote.
     */
    fun getQuoteForCategory(category: String): Pair<String, String> {
        return when (category.uppercase()) {
            "STUDY" -> studyQuotes.random()
            "GYM" -> fitnessQuotes.random()
            "MEDICINE" -> healthQuotes.random()
            else -> quotes.random()
        }
    }
    
    private val studyQuotes = listOf(
        "Education is the most powerful weapon." to "Nelson Mandela",
        "Learning is a treasure that follows its owner everywhere." to "Chinese Proverb",
        "The more you learn, the more you earn." to "Warren Buffett",
        "Study hard, for the well is deep." to "Unknown",
        "Knowledge is power." to "Francis Bacon"
    )
    
    private val fitnessQuotes = listOf(
        "The only bad workout is the one that didn't happen." to "Unknown",
        "Your body can stand almost anything. It's your mind you have to convince." to "Unknown",
        "Fitness is not about being better than someone else. It's about being better than you used to be." to "Unknown",
        "Take care of your body. It's the only place you have to live." to "Jim Rohn",
        "Strength doesn't come from what you can do. It comes from overcoming what you thought you couldn't." to "Unknown"
    )
    
    private val healthQuotes = listOf(
        "Health is wealth." to "Unknown",
        "Take care of yourself first." to "Unknown",
        "Your health is in your hands." to "Unknown",
        "A healthy outside starts from the inside." to "Robert Urich",
        "Prevention is better than cure." to "Desiderius Erasmus"
    )
}
