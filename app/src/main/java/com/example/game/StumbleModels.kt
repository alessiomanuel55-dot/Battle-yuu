package com.example.game

import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.ui.theme.LaserOrange
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.YellowLaser

enum class StumbleSkin(
    val title: String,
    val badge: String,
    val description: String,
    val primaryColor: Color,
    val secondaryColor: Color,
    val capeColor: Color,
    val eyeColor: Color,
    val isVip: Boolean = false,
    val hasCrown: Boolean = false,
    val hasSpikes: Boolean = false,
    val hasSpaceHelmet: Boolean = false,
    val imageRes: Int? = null,
    val requiredLevel: Int = 0
) {
    NANO_BANANA_2D(
        title = "Timoteo Banana Clásico",
        badge = "🍌 NANO BANANA 2D",
        description = "El diseño 2D original del gatito con el Banana Blaster.",
        primaryColor = Color(0xFF1E212B),
        secondaryColor = Color(0xFF141720),
        capeColor = YellowLaser,
        eyeColor = NeonCyan,
        imageRes = R.drawable.ic_timoteo_nanobanana
    ),
    NANO_BANANA(
        title = "Timoteo Banana 3D",
        badge = "🍌 NANO BANANA 3D",
        description = "El gatito negro 3D original con ojos dorados brillantes, traje táctico y Banana Blaster.",
        primaryColor = Color(0xFF1B1D26),
        secondaryColor = Color(0xFF0F1118),
        capeColor = YellowLaser,
        eyeColor = YellowLaser,
        imageRes = R.drawable.timoteo_nanobanana_3d_1786931918168
    ),
    WHITE_VIP_CAT(
        title = "Rey Blanco VIP",
        badge = "👑 REY VIP",
        description = "Noble felino real con corona de oro macizo y capa de seda carmesí.",
        primaryColor = Color(0xFFF8FAFC),
        secondaryColor = Color(0xFFE2E8F0),
        capeColor = Color(0xFFFF1744),
        eyeColor = NeonCyan,
        isVip = true,
        hasCrown = true,
        imageRes = R.drawable.img_timoteo_white_vip_1785984795061
    ),
    CYBER_NINJA(
        title = "Gato Ninja Cyber",
        badge = "⚡ NINJA 3D",
        description = "Maestro de las sombras con visor holográfico y estela cibernética.",
        primaryColor = Color(0xFF0F172A),
        secondaryColor = Color(0xFF00E5FF),
        capeColor = Color(0xFF7C4DFF),
        eyeColor = Color(0xFFFF0055)
    ),
    DINO_CAT(
        title = "Gato Dinosaurio",
        badge = "🦖 DINO GUY",
        description = "Disfraz de T-Rex prehistórico con escamas y cola con púas.",
        primaryColor = Color(0xFF00E676),
        secondaryColor = Color(0xFF1B5E20),
        capeColor = Color(0xFFFF9100),
        eyeColor = Color(0xFFFFEB3B),
        hasSpikes = true
    ),
    ASTRONAUT_CAT(
        title = "Astro Michi",
        badge = "🚀 ASTRONAUTA",
        description = "Traje espacial presurizado para dar saltos de gravedad cero.",
        primaryColor = Color(0xFFECEFF1),
        secondaryColor = Color(0xFF29B6F6),
        capeColor = Color(0xFFFF5252),
        eyeColor = Color(0xFF00E5FF),
        hasSpaceHelmet = true
    ),
    GOLDEN_CHAMPION(
        title = "Campeón Dorado 3D",
        badge = "🏆 CAMPEÓN ORO",
        description = "Edición legendaria bañada en oro puro para los vencedores supremos.",
        primaryColor = Color(0xFFFFD700),
        secondaryColor = Color(0xFFFFB300),
        capeColor = Color(0xFFFF6D00),
        eyeColor = Color(0xFFFFFFFF),
        isVip = true,
        hasCrown = true
    ),
    LAVA_DEMON(
        title = "Michi Magmático",
        badge = "🔥 LAVA DEMON",
        description = "Forjado en las profundidades de Lava Rush con fuego eterno.",
        primaryColor = Color(0xFFB71C1C),
        secondaryColor = Color(0xFFFF5722),
        capeColor = Color(0xFFFFEB3B),
        eyeColor = Color(0xFFFFD600)
    ),
    MECHA_CAT(
        title = "Mecha Timoteo 3D",
        badge = "🤖 NIVEL 5",
        description = "Traje robótico futurista brillante con ojos de neón azul. Recompensa del Pase de Batalla.",
        primaryColor = Color(0xFFB0BEC5),
        secondaryColor = Color(0xFF78909C),
        capeColor = NeonCyan,
        eyeColor = NeonCyan,
        imageRes = R.drawable.timoteo_mecha_3d_1786933172056,
        requiredLevel = 5
    ),
    PIRATE_CAT(
        title = "Capitán Timoteo 3D",
        badge = "🏴‍☠️ NIVEL 10",
        description = "El terror de los siete mares con su parche y sombrero. Recompensa máxima del Pase de Batalla.",
        primaryColor = Color(0xFF212121),
        secondaryColor = Color(0xFF141414),
        capeColor = Color(0xFFD32F2F),
        eyeColor = YellowLaser,
        imageRes = R.drawable.timoteo_pirate_3d_1786933185411,
        requiredLevel = 10
    )
}

enum class StumbleMapType(
    val title: String,
    val subtitle: String,
    val roundName: String,
    val bgColors: List<Color>,
    val floorColors: Pair<Color, Color>,
    val trackLength: Float,
    val isSurvival: Boolean = false,
    val description: String
) {
    LAVA_RUSH(
        title = "Lava Rush",
        subtitle = "Rodillos y Martillos Giratorios",
        roundName = "CARRERA",
        bgColors = listOf(Color(0xFF2A0808), Color(0xFF4A1010), Color(0xFF6B1D1D)),
        floorColors = Pair(Color(0xFFFF5722), Color(0xFFBF360C)),
        trackLength = 2200f,
        description = "¡Esquiva los gigantescos martillos y no caigas al río de lava hirviente!"
    ),
    LASER_DASH(
        title = "Laser Dash",
        subtitle = "Balancines y Láseres Giratorios",
        roundName = "SUPERVIVENCIA & CARRERA",
        bgColors = listOf(Color(0xFF0A0E2A), Color(0xFF151D4A), Color(0xFF281845)),
        floorColors = Pair(Color(0xFF00E5FF), Color(0xFF6200EA)),
        trackLength = 2000f,
        description = "¡Salta los lásers a ras de suelo y mantén el equilibrio en las plataformas basculantes!"
    ),
    BLOCK_DROP(
        title = "Block Drop",
        subtitle = "Suelos Hexagonales que Caen",
        roundName = "SUPERVIVENCIA EXTREMA",
        bgColors = listOf(Color(0xFF1A0B2E), Color(0xFF2D144E), Color(0xFF4A1A6B)),
        floorColors = Pair(Color(0xFFFF007F), Color(0xFF7B1FA2)),
        trackLength = 800f,
        isSurvival = true,
        description = "¡Los bloques se destruyen tras pisarlos! Sé el último gatito en pie sobre el vacío."
    ),
    CROWN_MOUNTAIN(
        title = "Montaña de la Corona",
        subtitle = "Rocas Rodantes y Meta Final",
        roundName = "GRAN FINAL POR LA CORONA",
        bgColors = listOf(Color(0xFF09203F), Color(0xFF1E3C72), Color(0xFF2A5298)),
        floorColors = Pair(Color(0xFFFFD700), Color(0xFF00E676)),
        trackLength = 2400f,
        description = "¡Sube la pendiente esquivando rocas gigantes y sé el primero en atrapar la Corona Dorada 👑!"
    )
}

enum class TournamentRound(val roundIndex: Int, val maxPlayers: Int, val qualifyTarget: Int, val roundLabel: String) {
    ROUND_1(roundIndex = 1, maxPlayers = 32, qualifyTarget = 16, roundLabel = "RONDA 1: 32 JUGADORES"),
    ROUND_2(roundIndex = 2, maxPlayers = 16, qualifyTarget = 8, roundLabel = "RONDA 2: 16 JUGADORES"),
    FINAL_ROUND(roundIndex = 3, maxPlayers = 8, qualifyTarget = 1, roundLabel = "¡RONDA FINAL: POR LA CORONA 👑!")
}

enum class GameScreenState {
    LOBBY,
    STORE,
    SKIN_WARDROBE,
    MAP_SELECT,
    BATTLE_PASS,
    ROUND_INTRO,
    IN_GAME,
    ROUND_QUALIFIED_WAIT,
    ROUND_ELIMINATION_CEREMONY,
    VICTORY_ROYALE,
    ELIMINATED_GAME_OVER
}

data class StumblePlayer(
    val id: Int,
    val name: String,
    val isLocal: Boolean,
    var skin: StumbleSkin,
    var x: Float,
    var y: Float,
    var z: Float,
    var vx: Float = 0f,
    var vy: Float = 0f,
    var vz: Float = 0f,
    var facingAngle: Float = 0f,
    var isGrounded: Boolean = true,
    var isDiving: Boolean = false,
    var diveTimer: Float = 0f,
    var isStumbled: Boolean = false,
    var stumbleTimer: Float = 0f,
    var isSlapping: Boolean = false,
    var slapTimer: Float = 0f,
    var isQualified: Boolean = false,
    var qualifiedOrder: Int = 0,
    var isEliminated: Boolean = false,
    var respawnTimer: Float = 0f,
    var checkpointZ: Float = 0f,
    var runCycle: Float = 0f,
    var emoteText: String? = null,
    var emoteTimer: Float = 0f,
    var starsRot: Float = 0f,
    // Bot AI variables
    var aiTargetX: Float = 0f,
    var aiSpeedMult: Float = 1.0f,
    var aiJumpCooldown: Float = 0f,
    var aiAggressiveness: Float = 0.5f,
    var lastFloorY: Float = 0f
)

sealed class Obstacle3D {
    abstract val x: Float
    abstract val y: Float
    abstract val z: Float

    data class RotatingHammer(
        override val x: Float,
        override val y: Float,
        override val z: Float,
        val armLength: Float = 90f,
        var currentAngleRad: Float = 0f,
        val rotSpeedRad: Float = 2.4f,
        val hammerRadius: Float = 28f
    ) : Obstacle3D()

    data class SpinningLog(
        override val x: Float,
        override val y: Float,
        override val z: Float,
        val length: Float = 260f,
        val radius: Float = 24f,
        var rotationDeg: Float = 0f,
        val rotSpeed: Float = 180f,
        val hasSpikes: Boolean = true
    ) : Obstacle3D()

    data class BouncyBumper(
        override val x: Float,
        override val y: Float,
        override val z: Float,
        val radius: Float = 36f,
        var bouncePulse: Float = 0f,
        val color: Color = Color(0xFFFF1744)
    ) : Obstacle3D()

    data class RollingBoulder(
        override var x: Float,
        override var y: Float,
        override var z: Float,
        val startZ: Float,
        val endZ: Float,
        var speedZ: Float = 160f,
        val radius: Float = 42f,
        var rotX: Float = 0f
    ) : Obstacle3D()

    data class TiltingSeesaw(
        override val x: Float,
        override val y: Float,
        override val z: Float,
        val width: Float = 240f,
        val length: Float = 180f,
        var tiltDeg: Float = 0f,
        var tiltTargetDeg: Float = 0f
    ) : Obstacle3D()

    data class FallingHexTile(
        override val x: Float,
        override var y: Float,
        override val z: Float,
        val size: Float = 46f,
        var stepTimer: Float = 0f, // 0 = stable, >0 = shaking, >= 0.6 = dropped
        var isDropped: Boolean = false,
        var isShaking: Boolean = false,
        val initialY: Float = 0f
    ) : Obstacle3D()

    data class LaserSweep(
        override val x: Float,
        override val y: Float,
        override val z: Float,
        val width: Float = 240f,
        var currentAngleRad: Float = 0f,
        val rotSpeedRad: Float = 1.8f
    ) : Obstacle3D()

    data class SpeedBoostPad(
        override val x: Float,
        override val y: Float,
        override val z: Float,
        val width: Float = 60f,
        val length: Float = 80f,
        val boostPower: Float = 240f
    ) : Obstacle3D()

    data class FinishLineArch(
        override val x: Float,
        override val y: Float,
        override val z: Float,
        val width: Float = 260f,
        val height: Float = 140f
    ) : Obstacle3D()

    data class FloatingCrown(
        override val x: Float,
        override var y: Float,
        override val z: Float,
        val baseFloatingY: Float,
        var rotY: Float = 0f,
        var isClaimed: Boolean = false
    ) : Obstacle3D()
}

data class StumbleParticle(
    var x: Float,
    var y: Float,
    var z: Float,
    var vx: Float,
    var vy: Float,
    var vz: Float,
    val color: Color,
    var size: Float,
    var life: Float,
    val maxLife: Float,
    val isConfetti: Boolean = false
)
