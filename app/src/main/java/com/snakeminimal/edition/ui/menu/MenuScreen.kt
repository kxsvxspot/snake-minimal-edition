package com.snakeminimal.edition.ui.menu

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.snakeminimal.edition.R
import com.snakeminimal.edition.domain.ControlScheme
import com.snakeminimal.edition.domain.UserData
import com.snakeminimal.edition.ui.i18n.tr

@Composable
fun MenuScreen(
    userData: UserData,
    onPlay: () -> Unit,
    onShop: () -> Unit,
    onSettings: () -> Unit,
) {
    val account = userData.account
    val progress = account.progress
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .widthIn(max = 440.dp)
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Wallet(account.coins, Modifier.align(Alignment.End))

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = tr(R.string.title),
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 52.sp,
                    fontWeight = FontWeight.Light,
                    letterSpacing = 12.sp,
                )
                Text(
                    text = tr(R.string.subtitle),
                    color = MaterialTheme.colorScheme.tertiary,
                    style = MaterialTheme.typography.labelLarge,
                    letterSpacing = 5.sp,
                )
            }

            Button(onClick = onPlay, modifier = Modifier.fillMaxWidth().height(60.dp)) {
                Text(tr(R.string.play).uppercase(), style = MaterialTheme.typography.titleMedium)
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = onShop, modifier = Modifier.weight(1f).height(52.dp)) {
                    Text(tr(R.string.shop))
                }
                OutlinedButton(onClick = onSettings, modifier = Modifier.weight(1f).height(52.dp)) {
                    Text(tr(R.string.settings))
                }
            }

            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    tr(R.string.statistics).uppercase(),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelMedium,
                )
                Row(Modifier.fillMaxWidth()) {
                    Stat(tr(R.string.best), progress.bestScore, Modifier.weight(1f))
                    Stat(tr(R.string.max_level), progress.bestLevel, Modifier.weight(1f))
                    Stat(tr(R.string.games), progress.gamesPlayed, Modifier.weight(1f))
                }
                Row(Modifier.fillMaxWidth()) {
                    Stat(tr(R.string.food_eaten), progress.totalFood, Modifier.weight(1f))
                    Stat(tr(R.string.wins), progress.gamesWon, Modifier.weight(1f))
                    Stat(tr(R.string.coins_earned), progress.coinsEarned, Modifier.weight(1f))
                }
            }
        }
    }
}

/** Saldo de monedas. */
@Composable
fun Wallet(coins: Int, modifier: Modifier = Modifier) {
    Row(
        modifier
            .clip(RoundedCornerShape(50))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Canvas(Modifier.size(16.dp)) {
            drawCircle(Color(0xFFE5B53B))
            drawCircle(Color(0xFFFFE08A), radius = size.minDimension * 0.27f)
        }
        Text(
            "$coins ${tr(R.string.coins)}",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelLarge,
        )
    }
}

@Composable
fun Stat(label: String, value: Int, modifier: Modifier = Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value.toString(),
            color = MaterialTheme.colorScheme.onBackground,
            style = MaterialTheme.typography.titleLarge,
        )
        Text(
            text = label.uppercase(),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelSmall,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
fun controlLabel(controls: ControlScheme): String = tr(
    when (controls) {
        ControlScheme.JOYSTICK -> R.string.control_joystick
        ControlScheme.ARROWS -> R.string.control_arrows
        ControlScheme.SWIPE -> R.string.control_swipe
    },
)
