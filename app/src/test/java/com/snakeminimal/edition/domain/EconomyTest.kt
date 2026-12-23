package com.snakeminimal.edition.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EconomyTest {
    private fun report(food: Int, ended: Boolean = false, completed: Boolean = false, id: String = "a") =
        GameReport(
            gameId = id, score = food * 10, level = Difficulty.levelFor(food),
            foodEaten = food, ended = ended, completed = completed,
        )

    @Test
    fun coinsAreCreditedIncrementally() {
        var account = Economy.settle(Account(), report(1))
        account = Economy.settle(account, report(2))
        assertEquals(2, account.coins)
        assertEquals(2, account.progress.totalFood)
        assertEquals(0, account.progress.gamesPlayed)
    }

    @Test
    fun repeatingAFinalReportPaysOnce() {
        val last = report(6, ended = true, completed = true)
        val once = Economy.settle(Account(), last)
        assertEquals(once, Economy.settle(once, last))
        assertEquals(1, once.progress.gamesPlayed)
        assertEquals(13, once.coins)
    }

    @Test
    fun lateOlderReportAddsNothing() {
        val account = Economy.settle(Account(), report(4))
        assertEquals(account, Economy.settle(account, report(3)))
    }

    @Test
    fun interleavedGamesDoNotPayTwice() {
        var account = Economy.settle(Account(), report(3, id = "a"))
        account = Economy.settle(account, report(2, id = "b"))
        account = Economy.settle(account, report(3, ended = true, id = "a"))
        assertEquals(5, account.coins)
    }

    @Test
    fun noFinishBonusForShortOrAbandonedGames() {
        assertEquals(4, Economy.rewardFor(report(4, ended = true, completed = true)))
        assertEquals(8, Economy.rewardFor(report(8, ended = true)))
    }

    @Test
    fun rewardPerGameIsCapped() {
        assertEquals(
            Economy.MAX_COINS_PER_GAME,
            Economy.rewardFor(report(280, ended = true, completed = true)),
        )
    }

    @Test
    fun purchaseChargesOnce() {
        val (bought, first) = Economy.purchase(Account(coins = 100), Catalog.COLOR_EMERALD)
        assertEquals(PurchaseResult.SUCCESS, first)
        assertEquals(60, bought.coins)
        val (again, second) = Economy.purchase(bought, Catalog.COLOR_EMERALD)
        assertEquals(PurchaseResult.ALREADY_OWNED, second)
        assertEquals(60, again.coins)
    }

    @Test
    fun purchaseRequiresCoinsAndLevel() {
        val poor = Economy.purchase(Account(coins = 1), Catalog.COLOR_EMERALD)
        assertEquals(PurchaseResult.NOT_ENOUGH_COINS, poor.second)
        val locked = Economy.purchase(Account(coins = 999), Catalog.ACCESSORY_CROWN)
        assertEquals(PurchaseResult.LOCKED, locked.second)
        assertEquals(999, locked.first.coins)
    }

    @Test
    fun equipNeedsOwnershipAndUnequipRestoresDefault() {
        val empty = Account()
        assertEquals(empty, Economy.equip(empty, Catalog.SKIN_DOTS))
        val owner = Account(owned = setOf(Catalog.SKIN_DOTS))
        val equipped = Economy.equip(owner, Catalog.SKIN_DOTS)
        assertEquals(Catalog.SKIN_DOTS, equipped.equippedId(ItemCategory.SKIN))
        val plain = Economy.unequip(equipped, ItemCategory.SKIN)
        assertEquals(Catalog.SKIN_SOLID, plain.equippedId(ItemCategory.SKIN))
    }

    @Test
    fun catalogIsConsistent() {
        assertEquals(Catalog.items.size, Catalog.items.map { it.id }.toSet().size)
        ItemCategory.entries.forEach { category ->
            assertTrue(Catalog.defaultFor(category).isDefault)
        }
    }

    @Test
    fun receiptsSurviveEncodingAndIgnoreGarbage() {
        val receipts = listOf(GameReceipt("a", 3, 2, false), GameReceipt("b", 9, 6, true))
        assertEquals(receipts, ReceiptCodec.decode(ReceiptCodec.encode(receipts)))
        assertEquals(emptyList<GameReceipt>(), ReceiptCodec.decode("x;1,2"))
    }
}
