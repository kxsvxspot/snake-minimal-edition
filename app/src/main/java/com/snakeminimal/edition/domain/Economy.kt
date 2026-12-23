package com.snakeminimal.edition.domain

/** Foto acumulada de una partida. Puede enviarse varias veces. */
data class GameReport(
    val gameId: String,
    val score: Int,
    val level: Int,
    val foodEaten: Int,
    /** La partida se cerró (perdida, ganada o abandonada). */
    val ended: Boolean = false,
    /** Terminó jugando (perdida o ganada), no abandonada. */
    val completed: Boolean = false,
    val won: Boolean = false,
)

/** Lo que ya se abonó de una partida, para no repetirlo. */
data class GameReceipt(
    val gameId: String,
    val coins: Int,
    val food: Int,
    val ended: Boolean,
)

data class Account(
    val coins: Int = 0,
    val owned: Set<String> = emptySet(),
    val equipped: Map<ItemCategory, String> = emptyMap(),
    val progress: Progress = Progress(),
    val receipts: List<GameReceipt> = emptyList(),
) {
    fun owns(item: ShopItem): Boolean = item.isDefault || item.id in owned

    fun equippedId(category: ItemCategory): String =
        equipped[category] ?: Catalog.defaultFor(category).id

    fun isUnlocked(item: ShopItem): Boolean = progress.bestLevel >= item.unlockLevel
}

enum class PurchaseResult { SUCCESS, ALREADY_OWNED, NOT_ENOUGH_COINS, LOCKED, UNKNOWN_ITEM }

object Economy {
    const val COINS_PER_FOOD = 1
    /** Sin este mínimo no hay premio por terminar: evita ganar muriendo adrede. */
    const val MIN_FOOD_FOR_BONUS = 5
    const val MAX_FINISH_BONUS = 25
    const val WIN_BONUS = 50
    const val MAX_COINS_PER_GAME = 150
    private const val KEPT_RECEIPTS = 10

    fun rewardFor(report: GameReport): Int {
        var coins = report.foodEaten * COINS_PER_FOOD
        if (report.completed && report.foodEaten >= MIN_FOOD_FOR_BONUS) {
            coins += (5 + 2 * (report.level - 1)).coerceAtMost(MAX_FINISH_BONUS)
        }
        if (report.won) coins += WIN_BONUS
        return coins.coerceIn(0, MAX_COINS_PER_GAME)
    }

    /** Abona solo la diferencia respecto a lo ya registrado de esa partida. */
    fun settle(account: Account, report: GameReport): Account {
        val previous = account.receipts.firstOrNull { it.gameId == report.gameId }
            ?: GameReceipt(report.gameId, coins = 0, food = 0, ended = false)
        if (previous.ended) return account

        val coins = maxOf(previous.coins, rewardFor(report))
        val food = maxOf(previous.food, report.foodEaten)
        val gained = coins - previous.coins
        val old = account.progress
        val progress = old.copy(
            bestScore = maxOf(old.bestScore, report.score),
            bestLevel = maxOf(old.bestLevel, report.level),
            gamesPlayed = old.gamesPlayed + if (report.ended) 1 else 0,
            totalFood = old.totalFood + (food - previous.food),
            gamesWon = old.gamesWon + if (report.ended && report.won) 1 else 0,
            coinsEarned = old.coinsEarned + gained,
        )
        val receipt = GameReceipt(report.gameId, coins, food, report.ended)
        return account.copy(
            coins = account.coins + gained,
            progress = progress,
            receipts = (account.receipts.filterNot { it.gameId == report.gameId } + receipt)
                .takeLast(KEPT_RECEIPTS),
        )
    }

    fun purchase(account: Account, itemId: String): Pair<Account, PurchaseResult> {
        val item = Catalog.find(itemId) ?: return account to PurchaseResult.UNKNOWN_ITEM
        return when {
            account.owns(item) -> account to PurchaseResult.ALREADY_OWNED
            !account.isUnlocked(item) -> account to PurchaseResult.LOCKED
            account.coins < item.price -> account to PurchaseResult.NOT_ENOUGH_COINS
            else -> account.copy(
                coins = account.coins - item.price,
                owned = account.owned + item.id,
            ) to PurchaseResult.SUCCESS
        }
    }

    fun equip(account: Account, itemId: String): Account {
        val item = Catalog.find(itemId) ?: return account
        if (!account.owns(item)) return account
        return account.copy(equipped = account.equipped + (item.category to item.id))
    }

    /** Vuelve al artículo base de la categoría. */
    fun unequip(account: Account, category: ItemCategory): Account =
        account.copy(equipped = account.equipped - category)
}
