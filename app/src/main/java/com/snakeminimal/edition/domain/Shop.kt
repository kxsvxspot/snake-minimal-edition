package com.snakeminimal.edition.domain

enum class ItemCategory { COLOR, SKIN, ACCESSORY }

data class ShopItem(
    val id: String,
    val category: ItemCategory,
    val price: Int,
    /** Nivel máximo que hay que haber alcanzado para poder comprarlo. */
    val unlockLevel: Int = 1,
) {
    /** Los artículos base son gratis y siempre están disponibles. */
    val isDefault: Boolean get() = price == 0
}

/** Catálogo fijo. Los ids se guardan en disco: no deben cambiar. */
object Catalog {
    const val COLOR_CLASSIC = "color_classic"
    const val COLOR_EMERALD = "color_emerald"
    const val COLOR_OCEAN = "color_ocean"
    const val COLOR_CORAL = "color_coral"
    const val COLOR_VIOLET = "color_violet"
    const val COLOR_GOLD = "color_gold"
    const val SKIN_SOLID = "skin_solid"
    const val SKIN_STRIPES = "skin_stripes"
    const val SKIN_DOTS = "skin_dots"
    const val SKIN_GRADIENT = "skin_gradient"
    const val SKIN_SCALES = "skin_scales"
    const val ACCESSORY_NONE = "accessory_none"
    const val ACCESSORY_GLASSES = "accessory_glasses"
    const val ACCESSORY_HORNS = "accessory_horns"
    const val ACCESSORY_CROWN = "accessory_crown"

    val items: List<ShopItem> = listOf(
        ShopItem(COLOR_CLASSIC, ItemCategory.COLOR, 0),
        ShopItem(COLOR_EMERALD, ItemCategory.COLOR, 40),
        ShopItem(COLOR_OCEAN, ItemCategory.COLOR, 60),
        ShopItem(COLOR_CORAL, ItemCategory.COLOR, 90),
        ShopItem(COLOR_VIOLET, ItemCategory.COLOR, 120, unlockLevel = 2),
        ShopItem(COLOR_GOLD, ItemCategory.COLOR, 200, unlockLevel = 4),
        ShopItem(SKIN_SOLID, ItemCategory.SKIN, 0),
        ShopItem(SKIN_STRIPES, ItemCategory.SKIN, 80),
        ShopItem(SKIN_DOTS, ItemCategory.SKIN, 120),
        ShopItem(SKIN_GRADIENT, ItemCategory.SKIN, 180, unlockLevel = 2),
        ShopItem(SKIN_SCALES, ItemCategory.SKIN, 250, unlockLevel = 3),
        ShopItem(ACCESSORY_NONE, ItemCategory.ACCESSORY, 0),
        ShopItem(ACCESSORY_GLASSES, ItemCategory.ACCESSORY, 100),
        ShopItem(ACCESSORY_HORNS, ItemCategory.ACCESSORY, 160, unlockLevel = 2),
        ShopItem(ACCESSORY_CROWN, ItemCategory.ACCESSORY, 300, unlockLevel = 5),
    )

    fun find(id: String): ShopItem? = items.firstOrNull { it.id == id }

    fun defaultFor(category: ItemCategory): ShopItem =
        items.first { it.category == category && it.isDefault }
}
