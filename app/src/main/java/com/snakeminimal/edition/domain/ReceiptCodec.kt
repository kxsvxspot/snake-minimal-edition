package com.snakeminimal.edition.domain

/** Texto compacto para guardar los recibos. Las entradas dañadas se ignoran. */
object ReceiptCodec {
    fun encode(receipts: List<GameReceipt>): String =
        receipts.joinToString(";") { "${it.gameId},${it.coins},${it.food},${if (it.ended) 1 else 0}" }

    fun decode(text: String): List<GameReceipt> = text.split(";").mapNotNull { entry ->
        val parts = entry.split(",")
        if (parts.size != 4) return@mapNotNull null
        val coins = parts[1].toIntOrNull() ?: return@mapNotNull null
        val food = parts[2].toIntOrNull() ?: return@mapNotNull null
        GameReceipt(parts[0], coins, food, parts[3] == "1")
    }
}
