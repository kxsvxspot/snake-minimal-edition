package com.snakeminimal.edition.ui.shop

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.snakeminimal.edition.R
import com.snakeminimal.edition.domain.Account
import com.snakeminimal.edition.domain.Catalog
import com.snakeminimal.edition.domain.ItemCategory
import com.snakeminimal.edition.domain.ShopItem
import com.snakeminimal.edition.ui.game.GraphicsStyle
import com.snakeminimal.edition.ui.game.SnakeGeometry
import com.snakeminimal.edition.ui.game.SnakeLook
import com.snakeminimal.edition.ui.game.Vec
import com.snakeminimal.edition.ui.game.drawSnake
import com.snakeminimal.edition.ui.i18n.tr
import com.snakeminimal.edition.ui.menu.Selector
import com.snakeminimal.edition.ui.menu.Wallet

@Composable
fun ShopScreen(
    account: Account,
    style: GraphicsStyle,
    onPurchase: (String) -> Unit,
    onEquip: (String) -> Unit,
    onUnequip: (ItemCategory) -> Unit,
    onBack: () -> Unit,
) {
    var category by rememberSaveable { mutableStateOf(ItemCategory.COLOR) }
    var pendingId by rememberSaveable { mutableStateOf<String?>(null) }

    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            Modifier.widthIn(max = 840.dp).fillMaxSize().padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                TextButton(onClick = onBack) { Text("‹ " + tr(R.string.back)) }
                Wallet(account.coins)
            }
            Selector(
                title = tr(R.string.shop),
                options = ItemCategory.entries,
                selected = category,
                label = { tr(categoryName(it)) },
                onSelect = { category = it },
            )
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 150.dp),
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(Catalog.items.filter { it.category == category }, key = { it.id }) { item ->
                    ItemCard(
                        item = item,
                        account = account,
                        style = style,
                        onBuy = { pendingId = item.id },
                        onEquip = { onEquip(item.id) },
                        onUnequip = { onUnequip(item.category) },
                    )
                }
            }
        }
    }

    pendingId?.let { Catalog.find(it) }?.let { item ->
        AlertDialog(
            onDismissRequest = { pendingId = null },
            title = { Text(tr(R.string.confirm_title)) },
            text = { Text(tr(R.string.confirm_message, tr(itemName(item.id)), item.price)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        onPurchase(item.id)
                        pendingId = null
                    },
                ) { Text(tr(R.string.confirm)) }
            },
            dismissButton = {
                TextButton(onClick = { pendingId = null }) { Text(tr(R.string.cancel)) }
            },
        )
    }
}

@Composable
private fun ItemCard(
    item: ShopItem,
    account: Account,
    style: GraphicsStyle,
    onBuy: () -> Unit,
    onEquip: () -> Unit,
    onUnequip: () -> Unit,
) {
    val equipped = account.equippedId(item.category) == item.id
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceVariant,
    ) {
        Column(
            Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Preview(previewLook(account, item), style)
            Text(tr(itemName(item.id)), style = MaterialTheme.typography.titleSmall)
            val button = Modifier.fillMaxWidth()
            when {
                equipped && !item.isDefault -> OutlinedButton(onUnequip, button) {
                    Text(tr(R.string.unequip))
                }
                equipped -> OutlinedButton(onClick = {}, modifier = button, enabled = false) {
                    Text(tr(R.string.equipped))
                }
                account.owns(item) -> Button(onEquip, button) { Text(tr(R.string.equip)) }
                !account.isUnlocked(item) -> OutlinedButton(onClick = {}, modifier = button, enabled = false) {
                    Text(tr(R.string.locked, item.unlockLevel), textAlign = TextAlign.Center)
                }
                account.coins < item.price -> OutlinedButton(onClick = {}, modifier = button, enabled = false) {
                    Text(
                        "${item.price} · " + tr(R.string.missing_coins, item.price - account.coins),
                        textAlign = TextAlign.Center,
                    )
                }
                else -> Button(onBuy, button) { Text(tr(R.string.buy, item.price)) }
            }
        }
    }
}

/** La serpiente actual con el artículo probado. */
private fun previewLook(account: Account, item: ShopItem): SnakeLook {
    val look = SnakeLook.of(account)
    return when (item.category) {
        ItemCategory.COLOR -> look.copy(colorId = item.id)
        ItemCategory.SKIN -> look.copy(skinId = item.id)
        ItemCategory.ACCESSORY -> look.copy(accessoryId = item.id)
    }
}

private val previewTrail = SnakeGeometry.smooth(
    listOf(Vec(4.8f, 1f), Vec(3f, 1f), Vec(3f, 2f), Vec(0.8f, 2f)),
)

@Composable
private fun Preview(look: SnakeLook, style: GraphicsStyle) {
    val color = MaterialTheme.colorScheme.primary
    Canvas(Modifier.fillMaxWidth().height(72.dp)) {
        // Lienzo lógico de 6 x 3 casillas, centrado.
        val cell = minOf(size.width / 6f, size.height / 3f)
        val dx = (size.width / cell - 5.6f) / 2f
        val dy = (size.height / cell - 3f) / 2f
        val points = previewTrail.map { Vec(it.x + dx, it.y + dy + 0.1f) }
        drawSnake(points, Vec(1f, 0f), cell, look, color, style)
    }
}

private fun categoryName(category: ItemCategory): Int = when (category) {
    ItemCategory.COLOR -> R.string.category_color
    ItemCategory.SKIN -> R.string.category_skin
    ItemCategory.ACCESSORY -> R.string.category_accessory
}

private fun itemName(id: String): Int = when (id) {
    Catalog.COLOR_CLASSIC -> R.string.color_classic
    Catalog.COLOR_EMERALD -> R.string.color_emerald
    Catalog.COLOR_OCEAN -> R.string.color_ocean
    Catalog.COLOR_CORAL -> R.string.color_coral
    Catalog.COLOR_VIOLET -> R.string.color_violet
    Catalog.COLOR_GOLD -> R.string.color_gold
    Catalog.SKIN_SOLID -> R.string.skin_solid
    Catalog.SKIN_STRIPES -> R.string.skin_stripes
    Catalog.SKIN_DOTS -> R.string.skin_dots
    Catalog.SKIN_GRADIENT -> R.string.skin_gradient
    Catalog.SKIN_SCALES -> R.string.skin_scales
    Catalog.ACCESSORY_GLASSES -> R.string.accessory_glasses
    Catalog.ACCESSORY_HORNS -> R.string.accessory_horns
    Catalog.ACCESSORY_CROWN -> R.string.accessory_crown
    else -> R.string.accessory_none
}
