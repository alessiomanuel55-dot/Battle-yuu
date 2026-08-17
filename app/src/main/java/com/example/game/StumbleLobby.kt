package com.example.game

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.VolumeMute
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.DarkGameBg
import com.example.ui.theme.DarkGameCard
import com.example.ui.theme.LaserOrange
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.YellowLaser
import kotlin.math.cos
import kotlin.math.sin

/**
 * Main Stumble Guys Battle Royale Lobby Hub
 */
@Composable
fun StumbleLobbyView(
    crownsCount: Int,
    trophiesCount: Int,
    gemsCount: Int,
    playerXP: Int,
    playerLevel: Int,
    currentSkin: StumbleSkin,
    isMuted: Boolean,
    onToggleMute: () -> Unit,
    onStartTournament: () -> Unit,
    onOpenMapSelect: () -> Unit,
    onOpenWardrobe: () -> Unit,
    onOpenBattlePass: () -> Unit,
    onOpenStore: () -> Unit
) {
    var previewRotDeg by remember { mutableFloatStateOf(0f) }

    val infiniteTransition = rememberInfiniteTransition(label = "lobbyAnim")
    val autoRot by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "autoRot"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF0F172A), Color(0xFF1E1B4B), Color(0xFF0F111A))
                )
            )
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 1. Top Header Profile Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 24.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Profile Avatar & Name
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = DarkGameCard,
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, NeonCyan)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(shape = CircleShape, color = YellowLaser, modifier = Modifier.size(28.dp)) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("🐱", fontSize = 16.sp)
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text("Timoteo", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Black)
                            Text("NV. 24", color = NeonCyan, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Currency & Stats Badges (👑 Crowns, 🏆 Trophies, 💎 Gems)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(shape = RoundedCornerShape(12.dp), color = DarkGameCard, border = androidx.compose.foundation.BorderStroke(1.dp, YellowLaser)) {
                        Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("👑", fontSize = 12.sp)
                            Spacer(modifier = Modifier.width(3.dp))
                            Text("$crownsCount", color = YellowLaser, fontSize = 12.sp, fontWeight = FontWeight.Black)
                        }
                    }
                    Surface(shape = RoundedCornerShape(12.dp), color = DarkGameCard, border = androidx.compose.foundation.BorderStroke(1.dp, NeonCyan)) {
                        Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("🏆", fontSize = 12.sp)
                            Spacer(modifier = Modifier.width(3.dp))
                            Text("$trophiesCount", color = NeonCyan, fontSize = 12.sp, fontWeight = FontWeight.Black)
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp), 
                        color = DarkGameCard, 
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE040FB)),
                        modifier = Modifier.clickable { onOpenStore() }
                    ) {
                        Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("💎", fontSize = 12.sp)
                            Spacer(modifier = Modifier.width(3.dp))
                            Text("$gemsCount", color = Color(0xFFE040FB), fontSize = 12.sp, fontWeight = FontWeight.Black)
                            Spacer(modifier = Modifier.width(3.dp))
                            Text("+", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Black)
                        }
                    }

                    // Battle Pass Button
                    Surface(shape = RoundedCornerShape(12.dp), color = DarkGameCard, border = androidx.compose.foundation.BorderStroke(1.dp, NeonGreen), modifier = Modifier.clickable { onOpenBattlePass() }) {
                        Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("🎟️", fontSize = 12.sp)
                            Spacer(modifier = Modifier.width(3.dp))
                            Text("PASE NV.$playerLevel", color = NeonGreen, fontSize = 12.sp, fontWeight = FontWeight.Black)
                        }
                    }

                    // Mute Button
                    IconButton(
                        onClick = onToggleMute,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = if (isMuted) Icons.Default.VolumeMute else Icons.Default.VolumeUp,
                            contentDescription = "Sonido",
                            tint = if (isMuted) Color.Gray else Color.White
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 2. Central 3D Podium & Character Stage
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .pointerInput(Unit) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            previewRotDeg += dragAmount.x * 0.7f
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                val currentRot = previewRotDeg + autoRot

                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width / 2f
                    val cy = size.height * 0.58f

                    // Glowing Stage Pedestal
                    drawOval(
                        brush = Brush.radialGradient(
                            colors = listOf(NeonCyan.copy(alpha = 0.6f), Color.Transparent),
                            center = Offset(cx, cy + 90f),
                            radius = 160f
                        ),
                        topLeft = Offset(cx - 160f, cy + 50f),
                        size = Size(320f, 80f)
                    )
                    drawOval(
                        color = Color(0xFF1E293B),
                        topLeft = Offset(cx - 110f, cy + 65f),
                        size = Size(220f, 50f)
                    )
                    drawOval(
                        color = NeonCyan,
                        topLeft = Offset(cx - 110f, cy + 65f),
                        size = Size(220f, 50f),
                        style = Stroke(width = 3.5f)
                    )

                    // 3D Stumble Cat Render on Podium
                    val scale = 2.4f
                    val rotRad = Math.toRadians(currentRot.toDouble()).toFloat()
                    val rotSin = sin(rotRad)

                    // Ground Shadow
                    drawOval(
                        color = Color.Black.copy(alpha = 0.5f),
                        topLeft = Offset(cx - 45f * scale, cy + 30f * scale),
                        size = Size(90f * scale, 24f * scale)
                    )

                    if (currentSkin.imageRes == null) {
                        // Cape
                        val capeW = 28f * scale
                        val capePath = Path().apply {
                            moveTo(cx - 16f * scale, cy - 10f * scale)
                            lineTo(cx - capeW + rotSin * 10f, cy + 32f * scale)
                            lineTo(cx + capeW + rotSin * 10f, cy + 32f * scale)
                            lineTo(cx + 16f * scale, cy - 10f * scale)
                            close()
                        }
                        drawPath(path = capePath, color = currentSkin.capeColor, style = Fill)
                        drawPath(path = capePath, color = Color.White.copy(alpha = 0.5f), style = Stroke(width = 2f))

                        // Paws
                        drawCircle(color = currentSkin.primaryColor, center = Offset(cx - 24f * scale, cy + 30f * scale), radius = 12f * scale)
                        drawCircle(color = currentSkin.primaryColor, center = Offset(cx + 24f * scale, cy + 30f * scale), radius = 12f * scale)

                        // Main Chubby Body
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(currentSkin.primaryColor, currentSkin.secondaryColor),
                                center = Offset(cx - 8f * scale, cy - 8f * scale),
                                radius = 38f * scale
                            ),
                            center = Offset(cx, cy),
                            radius = 38f * scale
                        )
                        drawCircle(color = Color.White.copy(alpha = 0.3f), center = Offset(cx, cy), radius = 38f * scale, style = Stroke(width = 2f * scale))

                        // Ears
                        val earL = Path().apply {
                            moveTo(cx - 30f * scale, cy - 20f * scale)
                            lineTo(cx - 22f * scale, cy - 54f * scale)
                            lineTo(cx - 10f * scale, cy - 26f * scale)
                            close()
                        }
                        val earR = Path().apply {
                            moveTo(cx + 10f * scale, cy - 26f * scale)
                            lineTo(cx + 22f * scale, cy - 54f * scale)
                            lineTo(cx + 30f * scale, cy - 20f * scale)
                            close()
                        }
                        drawPath(path = earL, color = currentSkin.primaryColor, style = Fill)
                        drawPath(path = earR, color = currentSkin.primaryColor, style = Fill)
                        drawPath(path = earL, color = Color(0xFFFF4081), style = Stroke(width = 2.5f * scale))
                        drawPath(path = earR, color = Color(0xFFFF4081), style = Stroke(width = 2.5f * scale))

                        // Big Expressive Eyes (facing with rotation)
                        val eyeShiftX = rotSin * 14f * scale
                        val eyeSpacing = 14f * scale
                        val eyeY = cy - 6f * scale

                        drawCircle(color = currentSkin.eyeColor, center = Offset(cx - eyeSpacing + eyeShiftX, eyeY), radius = 9f * scale)
                        drawCircle(color = Color.White, center = Offset(cx - eyeSpacing + eyeShiftX - 2f * scale, eyeY - 2f * scale), radius = 4f * scale)

                        drawCircle(color = currentSkin.eyeColor, center = Offset(cx + eyeSpacing + eyeShiftX, eyeY), radius = 9f * scale)
                        drawCircle(color = Color.White, center = Offset(cx + eyeSpacing + eyeShiftX - 2f * scale, eyeY - 2f * scale), radius = 4f * scale)

                        // Pink Nose
                        drawCircle(color = Color(0xFFFF4081), center = Offset(cx + eyeShiftX, cy + 6f * scale), radius = 5f * scale)

                        // Crown for VIP/Winners
                        if (currentSkin.hasCrown) {
                            val crownY = cy - 54f * scale
                            val crown = Path().apply {
                                moveTo(cx - 20f * scale, crownY + 12f * scale)
                                lineTo(cx - 18f * scale, crownY - 14f * scale)
                                lineTo(cx - 8f * scale, crownY)
                                lineTo(cx, crownY - 18f * scale)
                                lineTo(cx + 8f * scale, crownY)
                                lineTo(cx + 18f * scale, crownY - 14f * scale)
                                lineTo(cx + 20f * scale, crownY + 12f * scale)
                                close()
                            }
                            drawPath(path = crown, color = Color(0xFFFFD700), style = Fill)
                            drawPath(path = crown, color = Color.White, style = Stroke(width = 2f * scale))
                        }
                    }
                }

                if (currentSkin.imageRes != null) {
                    Image(
                        painter = painterResource(id = currentSkin.imageRes),
                        contentDescription = currentSkin.title,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .offset(y = (-20).dp)
                            .size(190.dp)
                            .clip(CircleShape)
                            .border(4.dp, currentSkin.capeColor, CircleShape),
                        contentScale = ContentScale.Crop
                    )
                }

                // Skin Title Badge below character
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.Black.copy(alpha = 0.75f),
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, currentSkin.capeColor),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 12.dp)
                ) {
                    Text(
                        text = currentSkin.badge,
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 3. Navigation & Wardrobe Shortcut Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Wardrobe Button
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = DarkGameCard,
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, NeonCyan),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("wardrobe_button")
                        .clickable { onOpenWardrobe() }
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(imageVector = Icons.Default.Checkroom, contentDescription = "Armario", tint = NeonCyan)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("ASPECTOS 3D", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Black)
                    }
                }

                // Map Select Practice Button
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = DarkGameCard,
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, LaserOrange),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("map_select_button")
                        .clickable { onOpenMapSelect() }
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(imageVector = Icons.Default.Map, contentDescription = "Mapas", tint = LaserOrange)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("ELEGIR PISTA", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Black)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 4. Giant "¡JUGAR TORNEO!" Play Button
            Button(
                onClick = onStartTournament,
                colors = ButtonDefaults.buttonColors(containerColor = NeonGreen),
                shape = RoundedCornerShape(22.dp),
                border = androidx.compose.foundation.BorderStroke(2.5.dp, Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .testTag("play_tournament_button")
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Jugar Torneo",
                        tint = Color.Black,
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "¡JUGAR TORNEO 32 JUGADORES!",
                            color = Color.Black,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Black
                        )
                        Text(
                            text = "3 Rondas Eliminatorias por la Corona 👑",
                            color = Color.DarkGray,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

/**
 * 3D Skin Wardrobe Customizer View
 */
@Composable
fun StumbleWardrobeView(
    currentSkin: StumbleSkin,
    playerLevel: Int,
    onSelectSkin: (StumbleSkin) -> Unit,
    onClose: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkGameBg)
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ARMARIO DE ASPECTOS 3D",
                    color = YellowLaser,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black
                )
                Button(
                    onClick = onClose,
                    colors = ButtonDefaults.buttonColors(containerColor = DarkGameCard),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("CERRAR", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Grid of Available Skins
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(StumbleSkin.entries.toTypedArray()) { skin ->
                    val isSelected = skin == currentSkin
                    val isUnlocked = playerLevel >= skin.requiredLevel
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = if (isSelected) Color(0xFF1E293B) else DarkGameCard),
                        border = androidx.compose.foundation.BorderStroke(if (isSelected) 2.5.dp else 1.dp, if (isSelected) YellowLaser else Color.Gray.copy(alpha = 0.3f)),
                        modifier = Modifier
                            .width(180.dp)
                            .height(280.dp)
                            .clickable(enabled = isUnlocked) { onSelectSkin(skin) }
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = skin.badge, color = YellowLaser, fontSize = 11.sp, fontWeight = FontWeight.Black)

                            // Skin Avatar Preview Circle
                            Surface(
                                shape = CircleShape,
                                color = if (isUnlocked) skin.primaryColor else Color.DarkGray,
                                border = androidx.compose.foundation.BorderStroke(2.dp, if (isUnlocked) skin.capeColor else Color.Gray),
                                modifier = Modifier.size(75.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    if (skin.imageRes != null) {
                                        Image(
                                            painter = painterResource(id = skin.imageRes),
                                            contentDescription = skin.title,
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .clip(CircleShape),
                                            contentScale = ContentScale.Crop,
                                            colorFilter = if (!isUnlocked) androidx.compose.ui.graphics.ColorFilter.tint(Color.Gray, blendMode = androidx.compose.ui.graphics.BlendMode.Saturation) else null
                                        )
                                    } else {
                                        Text(if (isUnlocked) "🐱" else "🔒", fontSize = 36.sp)
                                    }
                                }
                            }

                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(text = skin.title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Text(
                                    text = if (isUnlocked) skin.description else "Requiere Nivel ${skin.requiredLevel}",
                                    color = if (isUnlocked) Color.LightGray else Color.Red,
                                    fontSize = 10.sp,
                                    textAlign = TextAlign.Center,
                                    maxLines = 2,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }

                            Button(
                                onClick = { if (isUnlocked) onSelectSkin(skin) },
                                colors = ButtonDefaults.buttonColors(containerColor = if (isSelected) NeonGreen else if (isUnlocked) YellowLaser else Color.Gray),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = if (!isUnlocked) "BLOQUEADO" else if (isSelected) "EQUIPADO ✓" else "EQUIPAR",
                                    color = Color.Black,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Map Selection Practice View
 */
@Composable
fun StumbleMapSelectView(
    onSelectMap: (StumbleMapType) -> Unit,
    onClose: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkGameBg)
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "SELECCIÓN DE PISTAS",
                    color = YellowLaser,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black
                )
                Button(
                    onClick = onClose,
                    colors = ButtonDefaults.buttonColors(containerColor = DarkGameCard),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("CERRAR", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                for (map in StumbleMapType.values()) {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = DarkGameCard),
                        border = androidx.compose.foundation.BorderStroke(1.5.dp, map.floorColors.first),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectMap(map) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = map.title, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Black)
                                Text(text = map.subtitle, color = NeonCyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text(text = map.description, color = Color.LightGray, fontSize = 10.sp, maxLines = 2)
                            }
                            Button(
                                onClick = { onSelectMap(map) },
                                colors = ButtonDefaults.buttonColors(containerColor = map.floorColors.first),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("JUGAR", color = Color.White, fontWeight = FontWeight.Black)
                            }
                        }
                    }
                }
            }
        }
    }
}
