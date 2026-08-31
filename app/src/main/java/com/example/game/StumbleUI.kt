package com.example.game

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PanTool
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.DarkGameBg
import com.example.ui.theme.DarkGameCard
import com.example.ui.theme.LaserOrange
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.YellowLaser
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * On-screen Floating Virtual Joystick for 360° analog character movement
 */
@Composable
fun StumbleVirtualJoystick(
    onMove: (Float, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    var knobOffset by remember { mutableStateOf(Offset.Zero) }
    val maxRadius = 55f

    Box(
        modifier = modifier
            .size(130.dp)
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.45f))
            .border(2.5.dp, NeonCyan.copy(alpha = 0.6f), CircleShape)
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { offset ->
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val delta = offset - center
                        val dist = delta.getDistance()
                        val clamped = if (dist > maxRadius) delta * (maxRadius / dist) else delta
                        knobOffset = clamped
                        onMove(clamped.x / maxRadius, clamped.y / maxRadius)
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        val newOffset = knobOffset + dragAmount
                        val dist = newOffset.getDistance()
                        val clamped = if (dist > maxRadius) newOffset * (maxRadius / dist) else newOffset
                        knobOffset = clamped
                        onMove(clamped.x / maxRadius, clamped.y / maxRadius)
                    },
                    onDragEnd = {
                        knobOffset = Offset.Zero
                        onMove(0f, 0f)
                    },
                    onDragCancel = {
                        knobOffset = Offset.Zero
                        onMove(0f, 0f)
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        // Inner base circle
        Box(
            modifier = Modifier
                .size(45.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.15f))
        )
        // Movable Joystick Thumb Knob
        Box(
            modifier = Modifier
                .offset { IntOffset(knobOffset.x.toInt(), knobOffset.y.toInt()) }
                .size(54.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(NeonCyan, Color(0xFF0091EA))
                    )
                )
                .border(2.dp, Color.White, CircleShape)
        )
    }
}

/**
 * In-game Action Buttons: Jump, Stumble Dive / Dash, Push Slap & Emotes
 */
@Composable
fun StumbleActionButtons(
    onJump: () -> Unit,
    onDive: () -> Unit,
    onSlap: () -> Unit,
    onEmote: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Quick Emotes Row
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(bottom = 6.dp)
        ) {
            val emojis = listOf("👑", "😂", "🚀", "🐱", "❤️")
            for (em in emojis) {
                Surface(
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.6f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, YellowLaser),
                    modifier = Modifier
                        .size(36.dp)
                        .clickable { onEmote(em) }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(text = em, fontSize = 16.sp)
                    }
                }
            }
        }

        // Action Buttons Row (Slap, Dive, Jump)
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            // Push / Slap Button (C)
            Surface(
                shape = CircleShape,
                color = Color(0xFFFF1744),
                shadowElevation = 6.dp,
                border = androidx.compose.foundation.BorderStroke(2.5.dp, Color.White),
                modifier = Modifier
                    .size(56.dp)
                    .testTag("action_slap")
                    .clickable { onSlap() }
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.PanTool,
                        contentDescription = "Empujar",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                    Text("GOLPE", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Black)
                }
            }

            // Dive / Plancha Button (B)
            Surface(
                shape = CircleShape,
                color = Color(0xFFFF9100),
                shadowElevation = 6.dp,
                border = androidx.compose.foundation.BorderStroke(2.5.dp, Color.White),
                modifier = Modifier
                    .size(62.dp)
                    .testTag("action_dive")
                    .clickable { onDive() }
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.FastForward,
                        contentDescription = "Plancha",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                    Text("PLANCHA", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Black)
                }
            }

            // Jump Button (A)
            Surface(
                shape = CircleShape,
                color = NeonGreen,
                shadowElevation = 8.dp,
                border = androidx.compose.foundation.BorderStroke(3.dp, Color.White),
                modifier = Modifier
                    .size(76.dp)
                    .testTag("action_jump")
                    .clickable { onJump() }
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.FlashOn,
                        contentDescription = "Saltar",
                        tint = Color.Black,
                        modifier = Modifier.size(32.dp)
                    )
                    Text("SALTAR", color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.Black)
                }
            }
        }
    }
}

/**
 * Top Battle Royale In-Game HUD: Qualified counter, Live rank, Round, Progress
 */
@Composable
fun StumbleGameHUD(
    mapType: StumbleMapType,
    round: TournamentRound,
    qualifiedCount: Int,
    totalToQualify: Int,
    localRank: Int,
    isLocalQualified: Boolean,
    progressFrac: Float,
    onResetCamera: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 34.dp, start = 14.dp, end = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left: Map info + 360 Cam Reset
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color.Black.copy(alpha = 0.65f),
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, NeonCyan)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "🏟️ ${mapType.title}",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = NeonCyan,
                    shadowElevation = 4.dp,
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, Color.White),
                    modifier = Modifier.clickable { onResetCamera() }
                ) {
                    Text(
                        text = "🔄 CAM 360°",
                        color = Color.Black,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                    )
                }
            }

            // Right: QUALIFIED COUNTER (Stumble Guys Signature Widget)
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (isLocalQualified) NeonGreen else YellowLaser,
                shadowElevation = 6.dp,
                border = androidx.compose.foundation.BorderStroke(2.dp, Color.White)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isLocalQualified) "¡CLASIFICADO! 🏆" else "CLASIFICADOS:",
                        color = Color.Black,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "$qualifiedCount / $totalToQualify",
                        color = Color.Black,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Live Position & Track Progress Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = Color.Black.copy(alpha = 0.55f),
                modifier = Modifier.padding(horizontal = 4.dp)
            ) {
                Text(
                    text = "POSICIÓN: #$localRank",
                    color = YellowLaser,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }

            // Progress Bar to Finish Line
            Box(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 8.dp)
                    .height(10.dp)
                    .clip(RoundedCornerShape(5.dp))
                    .background(Color.Black.copy(alpha = 0.5f))
                    .border(1.dp, Color.White.copy(alpha = 0.4f), RoundedCornerShape(5.dp))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progressFrac.coerceIn(0f, 1f))
                        .height(10.dp)
                        .background(Brush.horizontalGradient(listOf(NeonCyan, YellowLaser)))
                )
            }

            Text(
                text = "🏁 META",
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

/**
 * 3-2-1-GO! Countdown Animation Overlay
 */
@Composable
fun StumbleCountdownOverlay(secondsRemaining: Float) {
    val countInt = secondsRemaining.toInt()
    val text = when (countInt) {
        3 -> "3"
        2 -> "2"
        1 -> "1"
        else -> "¡CORRE!"
    }
    val color = when (countInt) {
        3 -> Color(0xFFFF1744)
        2 -> Color(0xFFFF9100)
        1 -> YellowLaser
        else -> NeonGreen
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = color,
            fontSize = 72.sp,
            fontWeight = FontWeight.Black,
            textAlign = TextAlign.Center
        )
    }
}

/**
 * Round Announcement / Map Preview Card
 */
@Composable
fun StumbleRoundIntroScreen(
    round: TournamentRound,
    mapType: StumbleMapType,
    onStart: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.85f)),
        contentAlignment = Alignment.Center
    ) {
        Card(
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = DarkGameBg),
            border = androidx.compose.foundation.BorderStroke(3.dp, YellowLaser),
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = round.roundLabel,
                    color = YellowLaser,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.5.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = mapType.title.uppercase(),
                    color = Color.White,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Black,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = mapType.subtitle,
                    color = NeonCyan,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Map description card
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = DarkGameCard,
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "🎯 OBJETIVO:",
                            color = YellowLaser,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = mapType.description,
                            color = Color.White,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = NeonGreen.copy(alpha = 0.2f),
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, NeonGreen)
                ) {
                    Text(
                        text = "¡CLASIFICAN LOS ${round.qualifyTarget} PRIMEROS!",
                        color = NeonGreen,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = onStart,
                    colors = ButtonDefaults.buttonColors(containerColor = YellowLaser),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("start_round_button")
                ) {
                    Icon(imageVector = Icons.Default.PlayArrow, contentDescription = "Comenzar", tint = Color.Black)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "¡A CORRER!",
                        color = Color.Black,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }
        }
    }
}

/**
 * Knockout / Round Elimination Ceremony Screen
 */
@Composable
fun StumbleEliminationScreen(
    qualifiedPlayers: List<StumblePlayer>,
    eliminatedPlayers: List<StumblePlayer>,
    isLocalQualified: Boolean,
    isFinalRound: Boolean,
    onNextRound: () -> Unit,
    onLobby: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkGameBg)
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = if (isLocalQualified) "¡HAS CLASIFICADO! 🎉" else "¡ELIMINADO! 💀",
                color = if (isLocalQualified) NeonGreen else Color(0xFFFF1744),
                fontSize = 26.sp,
                fontWeight = FontWeight.Black
            )

            Text(
                text = "${qualifiedPlayers.size} Jugadores avanzan a la siguiente ronda",
                color = Color.LightGray,
                fontSize = 13.sp,
                modifier = Modifier.padding(top = 4.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Grid of Qualified Players
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = DarkGameCard),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
                    .padding(8.dp)
            ) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(qualifiedPlayers) { p ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (p.isLocal) YellowLaser.copy(alpha = 0.3f) else Color(0xFF131B2A),
                            border = androidx.compose.foundation.BorderStroke(1.5.dp, if (p.isLocal) YellowLaser else NeonGreen)
                        ) {
                            Column(
                                modifier = Modifier.padding(6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(text = "🐱", fontSize = 20.sp)
                                Text(
                                    text = p.name,
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                                Text(
                                    text = "✓ OK",
                                    color = NeonGreen,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            if (isLocalQualified) {
                Button(
                    onClick = onNextRound,
                    colors = ButtonDefaults.buttonColors(containerColor = if (isFinalRound) YellowLaser else NeonGreen),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth(0.85f)
                        .height(52.dp)
                        .testTag("next_round_button")
                ) {
                    Icon(
                        imageVector = if (isFinalRound) Icons.Default.EmojiEvents else Icons.Default.PlayArrow,
                        contentDescription = "Siguiente",
                        tint = Color.Black
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isFinalRound) "¡IR A LA GRAN FINAL 👑!" else "SIGUIENTE RONDA",
                        color = Color.Black,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            } else {
                Button(
                    onClick = onLobby,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF37474F)),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth(0.85f)
                        .height(52.dp)
                        .testTag("back_to_lobby_button")
                ) {
                    Icon(imageVector = Icons.Default.Home, contentDescription = "Lobby", tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "VOLVER AL LOBBY",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

/**
 * Victory Royale Celebration Screen (Winning the Golden Crown 👑)
 */
@Composable
fun StumbleVictoryRoyaleScreen(
    winnerSkin: StumbleSkin,
    trophiesWon: Int = 100,
    gemsWon: Int = 250,
    onClaimAndExit: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "crownGlow")
    val crownScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "crownScale"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF2A1B00), Color(0xFF0F111A), Color(0xFF000000))
                )
            )
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "👑 VICTORIA ROYALE 👑",
                color = YellowLaser,
                fontSize = 28.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.sp,
                textAlign = TextAlign.Center
            )

            Text(
                text = "¡ERES EL CAMPEÓN DEL TORNEO!",
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 4.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Giant Glowing Crown Emblem
            Surface(
                shape = CircleShape,
                color = YellowLaser.copy(alpha = 0.15f),
                border = androidx.compose.foundation.BorderStroke(3.dp, YellowLaser),
                modifier = Modifier
                    .size(140.dp)
                    .scale(crownScale)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(text = "👑", fontSize = 72.sp)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Rewards Card
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = DarkGameCard),
                border = androidx.compose.foundation.BorderStroke(1.5.dp, YellowLaser),
                modifier = Modifier.fillMaxWidth(0.9f)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "RECOMPENSAS DE CAMPEÓN",
                        color = YellowLaser,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = "👑 +1", color = YellowLaser, fontSize = 18.sp, fontWeight = FontWeight.Black)
                            Text(text = "CORONA", color = Color.LightGray, fontSize = 10.sp)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = "🏆 +$trophiesWon", color = NeonCyan, fontSize = 18.sp, fontWeight = FontWeight.Black)
                            Text(text = "TROFEOS", color = Color.LightGray, fontSize = 10.sp)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = "💎 +$gemsWon", color = Color(0xFFE040FB), fontSize = 18.sp, fontWeight = FontWeight.Black)
                            Text(text = "GEMAS", color = Color.LightGray, fontSize = 10.sp)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(30.dp))

            Button(
                onClick = onClaimAndExit,
                colors = ButtonDefaults.buttonColors(containerColor = YellowLaser),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .height(54.dp)
                    .testTag("claim_victory_button")
            ) {
                Icon(imageVector = Icons.Default.EmojiEvents, contentDescription = "Reclamar", tint = Color.Black)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "RECLAMAR Y VOLVER AL LOBBY",
                    color = Color.Black,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Black
                )
            }
        }
    }
}

/**
 * Spectator Camera Control Overlay (Activates on Elimination or Qualification)
 */
@Composable
fun StumbleSpectatorOverlay(
    spectatedPlayerName: String,
    onNextPlayer: () -> Unit,
    onPrevPlayer: () -> Unit,
    onResetCamera: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Banner
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color.Black.copy(alpha = 0.75f),
            border = androidx.compose.foundation.BorderStroke(2.dp, NeonCyan),
            shadowElevation = 8.dp
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "👁️ MODO ESPECTADOR (360°)",
                    color = YellowLaser,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Viendo a: $spectatedPlayerName",
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Navigation Controls: Prev Player, Reset Cam, Next Player
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = onPrevPlayer,
                colors = ButtonDefaults.buttonColors(containerColor = DarkGameCard),
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.5.dp, Color.White)
            ) {
                Text("◀ ANTERIOR", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.width(10.dp))

            Button(
                onClick = onResetCamera,
                colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.5.dp, Color.White)
            ) {
                Text("🔄 CAM 360°", color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.Black)
            }

            Spacer(modifier = Modifier.width(10.dp))

            Button(
                onClick = onNextPlayer,
                colors = ButtonDefaults.buttonColors(containerColor = DarkGameCard),
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.5.dp, Color.White)
            ) {
                Text("SIGUIENTE ▶", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
