package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserAccountEntity::class,
        ProfileEntity::class,
        MessageEntity::class,
        TransactionEntity::class,
        CallLogEntity::class,
        BlockedProfileEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class SathiDatabase : RoomDatabase() {
    abstract fun accountDao(): AccountDao
    abstract fun profileDao(): ProfileDao
    abstract fun messageDao(): MessageDao
    abstract fun walletDao(): WalletDao
    abstract fun callLogDao(): CallLogDao
    abstract fun safetyDao(): SafetyDao

    companion object {
        @Volatile
        private var INSTANCE: SathiDatabase? = null

        fun getInstance(context: Context): SathiDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SathiDatabase::class.java,
                    "sathi_database.db"
                ).build().also { INSTANCE = it }
            }
        }

        val initialProfiles: List<ProfileEntity> = listOf(
            ProfileEntity(
                id = "priya_sharma",
                name = "Priya Sharma",
                age = 24,
                category = "GIRLS",
                city = "Jaipur",
                languages = "Hindi, English",
                bio = "Coffee lover, late-evening music chats, and warm friendship talks. Always happy to listen.",
                interests = "Music, Travel, Movies, Chai",
                ratePerMinute = 10,
                isOnline = true,
                isVerified = true,
                rating = 4.9f,
                totalCalls = 312,
                avatarResKey = "woman_one",
                moodStatus = "Listening to old Bollywood"
            ),
            ProfileEntity(
                id = "kavita_ji",
                name = "Kavita Verma",
                age = 31,
                category = "BHABHI",
                city = "Lucknow",
                languages = "Hindi, Hinglish",
                bio = "Warm, mature conversation partner. Let's talk about life, food, books, or just unwind after a long day.",
                interests = "Cooking, Shayari, Life Talks, Gardening",
                ratePerMinute = 12,
                isOnline = true,
                isVerified = true,
                rating = 4.9f,
                totalCalls = 428,
                avatarResKey = "woman_two",
                moodStatus = "Free for a cozy chat"
            ),
            ProfileEntity(
                id = "rohan_mehta",
                name = "Rohan Mehta",
                age = 26,
                category = "BOYS",
                city = "Pune",
                languages = "Hindi, Marathi, English",
                bio = "Tech geek by day, stand-up comedy & cricket fan by evening. Up for chill friendly chats!",
                interests = "Cricket, Comedy, Tech, Road Trips",
                ratePerMinute = 8,
                isOnline = true,
                isVerified = true,
                rating = 4.7f,
                totalCalls = 185,
                avatarResKey = "man_one",
                moodStatus = "Ready for fun banter"
            ),
            ProfileEntity(
                id = "sunita_patel",
                name = "Sunita Patel",
                age = 33,
                category = "BHABHI",
                city = "Ahmedabad",
                languages = "Hindi, Gujarati",
                bio = "Kind-hearted homemaker who enjoys respectful friendly chats, recipes, and festival stories.",
                interests = "Stories, Crafts, Family, Tea",
                ratePerMinute = 10,
                isOnline = true,
                isVerified = true,
                rating = 4.8f,
                totalCalls = 264,
                avatarResKey = "monogram_0",
                moodStatus = "Evening chai time"
            ),
            ProfileEntity(
                id = "ananya_singh",
                name = "Ananya Singh",
                age = 23,
                category = "GIRLS",
                city = "Delhi",
                languages = "Hindi, Punjabi, English",
                bio = "Fashion student & podcast addict. Let's chat about dreams, cafes, or favorite web series.",
                interests = "Art, Podcasts, Cafes, Fashion",
                ratePerMinute = 12,
                isOnline = false,
                isVerified = true,
                rating = 4.8f,
                totalCalls = 197,
                avatarResKey = "monogram_1",
                moodStatus = "Back online in 30 mins"
            ),
            ProfileEntity(
                id = "neha_kapoor",
                name = "Neha Kapoor",
                age = 29,
                category = "BHABHI",
                city = "Chandigarh",
                languages = "Punjabi, Hindi, English",
                bio = "Cheerful and honest friend. Always up for thoughtful conversations and sharing a good laugh.",
                interests = "Punjabi Songs, Fitness, Baking, Books",
                ratePerMinute = 15,
                isOnline = true,
                isVerified = true,
                rating = 5.0f,
                totalCalls = 510,
                avatarResKey = "monogram_2",
                moodStatus = "Available for video call"
            ),
            ProfileEntity(
                id = "meera_nair",
                name = "Meera Nair",
                age = 25,
                category = "GIRLS",
                city = "Bengaluru",
                languages = "English, Hindi, Malayalam",
                bio = "Bookworm & sunset chaser. Prefer polite, genuine conversations over video or text.",
                interests = "Reading, Photography, Nature, Music",
                ratePerMinute = 10,
                isOnline = false,
                isVerified = false,
                rating = 4.6f,
                totalCalls = 94,
                avatarResKey = "monogram_3",
                moodStatus = "Reading a mystery novel"
            ),
            ProfileEntity(
                id = "arjun_rawat",
                name = "Arjun Rawat",
                age = 27,
                category = "BOYS",
                city = "Dehradun",
                languages = "Hindi, English",
                bio = "Mountain trekker, guitarist, and friendly listener. Drop a hi anytime!",
                interests = "Guitar, Trekking, Photography, Coffee",
                ratePerMinute = 8,
                isOnline = true,
                isVerified = false,
                rating = 4.5f,
                totalCalls = 112,
                avatarResKey = "monogram_4",
                moodStatus = "Jamming on acoustic"
            )
        )
    }
}
