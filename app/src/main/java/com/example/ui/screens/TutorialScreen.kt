package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Gamepad
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AttackerAmber
import com.example.ui.theme.DefenderCyan
import com.example.ui.theme.TacticalBgDark
import com.example.ui.theme.TacticalBorder
import com.example.ui.theme.TacticalCrimson
import com.example.ui.theme.TacticalEmerald
import com.example.ui.theme.TacticalSurface
import com.example.ui.theme.TacticalTextSecondary

@Composable
fun TutorialScreen(onBack: () -> Unit) {
    BackHandler(onBack = onBack)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TacticalBgDark)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("tutorial_back_button")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Orqaga")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "O'YIN QO'LLANMASI",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                GuideCard(
                    title = "1. HARAKAT VA NISHON",
                    body = "Chap burchakdagi joystik bilan oldinga, orqaga va yonlarga yuring. O'ng ekran bo'ylab barmoqni surib nishonni boshqaring.",
                    icon = Icons.Filled.Gamepad,
                    accent = DefenderCyan,
                    modifier = Modifier.weight(1f).fillMaxHeight()
                )
                GuideCard(
                    title = "2. OTISH VA QUROLLAR",
                    body = "O'ng tomondagi otish tugmasini bosing. Qayta o'qlash, sakrash va o'tirish (aniqroq otish uchun) tugmalari yonida joylashgan. Mergan X9 snayperida durbin tugmasi bor.",
                    icon = Icons.Filled.GpsFixed,
                    accent = AttackerAmber,
                    modifier = Modifier.weight(1f).fillMaxHeight()
                )
            }
            Row(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                GuideCard(
                    title = "3. C4 BOMBA REJIMI",
                    body = "Hujumchilar A yoki B nuqtaga kirib 'C4 o'rnatish' tugmasini bosib turadi (40 soniyada portlaydi). Himoyachilar bombani zararsizlantirishi shart!",
                    icon = Icons.Filled.WarningAmber,
                    accent = TacticalCrimson,
                    modifier = Modifier.weight(1f).fillMaxHeight()
                )
                GuideCard(
                    title = "4. DO'KON VA IQTISOD",
                    body = "Har raund boshida yuqori o'ngdagi 'Do'kon' tugmasini oching. Dushmanni yo'q qilish va raund yutish uchun $ beriladi — avtomat, drobovik, snayper va zirh oling.",
                    icon = Icons.Filled.ShoppingCart,
                    accent = TacticalEmerald,
                    modifier = Modifier.weight(1f).fillMaxHeight()
                )
            }
        }
    }
}

@Composable
private fun GuideCard(
    title: String,
    body: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = TacticalSurface,
        border = BorderStroke(1.dp, TacticalBorder)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = title, style = MaterialTheme.typography.titleLarge, color = accent)
            }
            Text(
                text = body,
                style = MaterialTheme.typography.bodyLarge,
                color = TacticalTextSecondary
            )
        }
    }
}
