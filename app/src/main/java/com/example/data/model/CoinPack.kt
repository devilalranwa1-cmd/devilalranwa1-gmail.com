package com.example.data.model

data class CoinPack(
    val id: String,
    val title: String,
    val coins: Int,
    val bonusCoins: Int,
    val priceInr: Int,
    val priceLabel: String,
    val badge: String? = null,
    val estimatedMinutes: String
) {
    val totalCoins: Int get() = coins + bonusCoins
}

object CoinCatalog {
    val packs = listOf(
        CoinPack(
            id = "coins_50",
            title = "Starter Pack",
            coins = 50,
            bonusCoins = 0,
            priceInr = 49,
            priceLabel = "₹49",
            badge = null,
            estimatedMinutes = "~5 min call"
        ),
        CoinPack(
            id = "coins_150",
            title = "Popular Pack",
            coins = 150,
            bonusCoins = 20,
            priceInr = 129,
            priceLabel = "₹129",
            badge = "Most Popular",
            estimatedMinutes = "~17 min call"
        ),
        CoinPack(
            id = "coins_400",
            title = "Super Talk",
            coins = 400,
            bonusCoins = 80,
            priceInr = 299,
            priceLabel = "₹299",
            badge = "+20% Bonus",
            estimatedMinutes = "~48 min call"
        ),
        CoinPack(
            id = "coins_1000",
            title = "VIP Lounge",
            coins = 1000,
            bonusCoins = 300,
            priceInr = 699,
            priceLabel = "₹699",
            badge = "Best Value",
            estimatedMinutes = "~130 min call"
        )
    )
}

enum class ProfileCategory(val label: String) {
    ALL("All"),
    GIRLS("Girls"),
    BHABHI("Bhabhi"),
    BOYS("Boys"),
    ONLINE("Online"),
    VERIFIED("Verified")
}
