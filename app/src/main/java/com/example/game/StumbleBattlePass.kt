package com.example.game

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.DarkGameBg
import com.example.ui.theme.DarkGameCard
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.YellowLaser

data class BattlePassTier(
    val level: Int,
    val rewardName: String,
    val rewardIcon: String,
    val isPremium: Boolean,
    val skinReward: StumbleSkin? = null
)

val BATTLE_PASS_TIERS = listOf(
    BattlePassTier(1, "100 Monedas", "🪙", false),
    BattlePassTier(2, "50 Gemas", "💎", true),
    BattlePassTier(3, "Caja Sorpresa", "🎁", false),
    BattlePassTier(4, "Huellas de Fuego", "🔥", true),
    BattlePassTier(5, "Mecha Timoteo", "🤖", true, StumbleSkin.MECHA_CAT),
    BattlePassTier(6, "200 Monedas", "🪙", false),
    BattlePassTier(7, "100 Gemas", "💎", true),
    BattlePassTier(8, "Emote Especial", "🤪", false),
    BattlePassTier(9, "Estela Cibernética", "⚡", true),
    BattlePassTier(10, "Capitán Timoteo", "🏴‍☠️", true, StumbleSkin.PIRATE_CAT)
)

@Composable
fun StumbleBattlePassView(
    playerXP: Int,
    playerLevel: Int,
    onClose: () -> Unit
) {
    val xpForNextLevel = playerLevel * 100
    val currentLevelXP = playerXP % 100
    val progress = currentLevelXP.toFloat() / 100f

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
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "PASE DE BATALLA",
                    color = NeonCyan,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black
                )
                IconButton(onClick = onClose) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = "Cerrar", tint = Color.White)
                }
            }

            // Progress Section
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = DarkGameCard),
                border = androidx.compose.foundation.BorderStroke(2.dp, YellowLaser),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("NIVEL ACTUAL", color = Color.LightGray, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text("PRÓXIMO NIVEL", color = Color.LightGray, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(shape = CircleShape, color = YellowLaser, modifier = Modifier.size(48.dp)) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("$playerLevel", color = Color.Black, fontSize = 20.sp, fontWeight = FontWeight.Black)
                            }
                        }
                        
                        Box(modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 16.dp)) {
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(16.dp)
                                    .clip(RoundedCornerShape(8.dp)),
                                color = NeonGreen,
                                trackColor = Color(0xFF1E293B)
                            )
                            Text(
                                "$currentLevelXP / 100 XP",
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.align(Alignment.Center)
                            )
                        }

                        Surface(shape = CircleShape, color = Color(0xFF1E293B), modifier = Modifier.size(48.dp)) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("${playerLevel + 1}", color = Color.Gray, fontSize = 20.sp, fontWeight = FontWeight.Black)
                            }
                        }
                    }
                    Text("¡Juega partidas para ganar más XP!", color = NeonCyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }

            // Tiers List
            Text("RECOMPENSAS DE TEMPORADA", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Black, modifier = Modifier.padding(bottom = 12.dp))
            
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(BATTLE_PASS_TIERS) { tier ->
                    val isUnlocked = playerLevel >= tier.level
                    val isCurrent = playerLevel == tier.level - 1
                    
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isUnlocked) Color(0xFF1E293B) else DarkGameCard
                        ),
                        border = androidx.compose.foundation.BorderStroke(
                            width = if (isCurrent) 3.dp else 1.dp,
                            color = if (isCurrent) NeonGreen else if (isUnlocked) YellowLaser else Color.DarkGray
                        ),
                        modifier = Modifier
                            .width(160.dp)
                            .height(260.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            // Level Badge
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (isUnlocked) YellowLaser else Color.DarkGray,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    "NIVEL ${tier.level}",
                                    color = if (isUnlocked) Color.Black else Color.LightGray,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Black,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(4.dp)
                                )
                            }
                            
                            // Premium Badge
                            if (tier.isPremium) {
                                Text("⭐ PREMIUM", color = YellowLaser, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            } else {
                                Text("GRATIS", color = Color.LightGray, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }

                            // Reward Icon/Image
                            Box(
                                modifier = Modifier
                                    .size(80.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isUnlocked) Color(0xFF2D3748) else Color(0xFF1A202C))
                                    .border(2.dp, if (tier.isPremium) YellowLaser else Color.Gray, RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                if (tier.skinReward?.imageRes != null) {
                                    Image(
                                        painter = painterResource(id = tier.skinReward.imageRes),
                                        contentDescription = tier.rewardName,
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop,
                                        colorFilter = if (!isUnlocked) androidx.compose.ui.graphics.ColorFilter.tint(Color.Gray, blendMode = androidx.compose.ui.graphics.BlendMode.Saturation) else null
                                    )
                                } else {
                                    Text(tier.rewardIcon, fontSize = 40.sp)
                                }
                                
                                if (!isUnlocked) {
                                    Icon(
                                        imageVector = Icons.Default.Lock,
                                        contentDescription = "Locked",
                                        tint = Color.White.copy(alpha = 0.8f),
                                        modifier = Modifier.size(32.dp)
                                    )
                                }
                            }

                            Text(
                                text = tier.rewardName,
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )

                            // Status
                            if (isUnlocked) {
                                Text("¡DESBLOQUEADO!", color = NeonGreen, fontSize = 12.sp, fontWeight = FontWeight.Black)
                            } else {
                                Text("Requiere NV.${tier.level}", color = Color.Gray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}
