package com.example.game

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.example.ui.theme.LaserOrange
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.YellowLaser
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * 3D Camera System with 360-Degree Orbit, Pitch Tilt & Dynamic Spectator Follow
 */
data class StumbleCamera(
    var targetX: Float = 0f,
    var targetY: Float = 0f,
    var targetZ: Float = 0f,
    var yawDeg: Float = 0f,        // Horizontal 360° orbit angle
    var pitchDeg: Float = 22f,     // Vertical pitch angle (5° to 75°)
    var orbitDist: Float = 135f,   // Camera distance behind target
    val fov: Float = 550f
) {
    // Backward-compatible properties for target coordinates
    var x: Float
        get() = targetX
        set(value) { targetX = value }
    var y: Float
        get() = targetY
        set(value) { targetY = value }
    var z: Float
        get() = targetZ
        set(value) { targetZ = value }

    fun resetCamera() {
        yawDeg = 0f
        pitchDeg = 22f
    }

    fun project(
        worldX: Float,
        worldY: Float,
        worldZ: Float,
        screenWidth: Float,
        screenHeight: Float
    ): ProjectedPoint {
        val relX = worldX - targetX
        val relY = worldY - targetY
        val relZ = worldZ - targetZ

        // 1. Horizontal 360° Orbit (Yaw)
        val yawRad = Math.toRadians(yawDeg.toDouble())
        val cosY = cos(yawRad).toFloat()
        val sinY = sin(yawRad).toFloat()

        val rotX1 = relX * cosY - relZ * sinY
        val rotZ1 = relX * sinY + relZ * cosY

        // 2. Vertical Pitch Tilt
        val pitchRad = Math.toRadians(pitchDeg.toDouble())
        val cosP = cos(pitchRad).toFloat()
        val sinP = sin(pitchRad).toFloat()

        val rotY2 = relY * cosP - rotZ1 * sinP
        val rotZ2 = relY * sinP + rotZ1 * cosP

        // 3. Eye depth calculation
        val eyeZ = rotZ2 + orbitDist
        val safeRotZ = eyeZ.coerceAtLeast(-fov + 80f)

        // 4. Perspective Projection
        val scale = fov / (fov + safeRotZ)
        val cx = screenWidth / 2f
        val cy = screenHeight * 0.52f

        val sx = cx + rotX1 * scale
        val sy = cy + rotY2 * scale

        return ProjectedPoint(sx, sy, scale, safeRotZ)
    }
}

/**
 * Renders the full 3D Battle Royale Arena, Track, Environment, Obstacles, and all 32 Players!
 */
fun DrawScope.drawStumble3DWorld(
    camera: StumbleCamera,
    mapType: StumbleMapType,
    players: List<StumblePlayer>,
    obstacles: List<Obstacle3D>,
    particles: List<StumbleParticle>,
    screenWidth: Float,
    screenHeight: Float,
    trackLength: Float,
    matchTime: Float,
    skinBitmaps: Map<Int, androidx.compose.ui.graphics.ImageBitmap> = emptyMap()
) {
    val horizonY = screenHeight * 0.30f

    // 1. DYNAMIC THEMATIC SKYBOX
    drawRect(
        brush = Brush.verticalGradient(
            colors = mapType.bgColors,
            startY = 0f,
            endY = screenHeight * 0.55f
        ),
        topLeft = Offset(0f, 0f),
        size = Size(screenWidth, screenHeight)
    )

    // Floating sky elements (clouds, stars, hot-air balloons)
    val timeMod = (matchTime * 15f) % screenWidth
    for (i in 0..4) {
        val cloudX = (i * 180f + timeMod) % (screenWidth + 100f) - 50f
        val cloudY = 40f + (i * 35f) % 120f
        val cloudAlpha = if (mapType == StumbleMapType.LAVA_RUSH) 0.25f else 0.45f
        drawOval(
            color = Color.White.copy(alpha = cloudAlpha),
            topLeft = Offset(cloudX, cloudY),
            size = Size(110f, 38f)
        )
    }

    // 2. LAVA / VOID ABYSS FLOOR
    val isLava = mapType == StumbleMapType.LAVA_RUSH || mapType == StumbleMapType.BLOCK_DROP
    val abyssColors = if (isLava) {
        listOf(Color(0xFFFF3D00), Color(0xFFDD2C00), Color(0xFF3E0808))
    } else {
        listOf(Color(0xFF00B0FF), Color(0xFF651FFF), Color(0xFF0A0E2A))
    }

    drawRect(
        brush = Brush.verticalGradient(
            colors = abyssColors,
            startY = horizonY,
            endY = screenHeight
        ),
        topLeft = Offset(0f, horizonY),
        size = Size(screenWidth, screenHeight - horizonY)
    )

    // 3. TRACK FLOOR SEGMENTS (Candy Racetrack)
    val trackWidth = 320f
    val segmentLength = 120f
    val numSegments = (trackLength / segmentLength).toInt() + 2

    for (s in -4 until numSegments) {
        val z1 = s * segmentLength
        val z2 = (s + 1) * segmentLength

        // If block drop map, skip drawing static track (tiles are drawn as obstacles)
        if (mapType == StumbleMapType.BLOCK_DROP) continue

        val pTL = camera.project(-trackWidth / 2f, 0f, z2, screenWidth, screenHeight)
        val pTR = camera.project(trackWidth / 2f, 0f, z2, screenWidth, screenHeight)
        val pBR = camera.project(trackWidth / 2f, 0f, z1, screenWidth, screenHeight)
        val pBL = camera.project(-trackWidth / 2f, 0f, z1, screenWidth, screenHeight)

        if (pTL.depth > -400f && pBL.depth > -400f) {
            val trackPath = Path().apply {
                moveTo(pTL.screenX, pTL.screenY)
                lineTo(pTR.screenX, pTR.screenY)
                lineTo(pBR.screenX, pBR.screenY)
                lineTo(pBL.screenX, pBL.screenY)
                close()
            }

            // Alternating checkerboard / road colors
            val isEven = (s % 2 == 0)
            val segColor = if (isEven) mapType.floorColors.first else mapType.floorColors.second

            drawPath(path = trackPath, color = segColor, style = Fill)
            drawPath(path = trackPath, color = Color.White.copy(alpha = 0.25f), style = Stroke(width = 1.5f))

            // Safety Rails / Neon Borders
            val railL_Top = camera.project(-trackWidth / 2f, -25f, z2, screenWidth, screenHeight)
            val railL_Bot = camera.project(-trackWidth / 2f, -25f, z1, screenWidth, screenHeight)
            val railR_Top = camera.project(trackWidth / 2f, -25f, z2, screenWidth, screenHeight)
            val railR_Bot = camera.project(trackWidth / 2f, -25f, z1, screenWidth, screenHeight)

            val railColor = if (isEven) YellowLaser else NeonCyan
            if (railL_Top.depth > -400f && railL_Bot.depth > -400f) {
                drawLine(color = railColor, start = Offset(railL_Bot.screenX, railL_Bot.screenY), end = Offset(railL_Top.screenX, railL_Top.screenY), strokeWidth = 3f * railL_Bot.scale)
                drawLine(color = railColor, start = Offset(railR_Bot.screenX, railR_Bot.screenY), end = Offset(railR_Top.screenX, railR_Top.screenY), strokeWidth = 3f * railR_Bot.scale)
            }
        }
    }

    // 4. DRAW 3D OBSTACLES
    for (obs in obstacles) {
        when (obs) {
            is Obstacle3D.RotatingHammer -> {
                // Base column
                val baseProj = camera.project(obs.x, 0f, obs.z, screenWidth, screenHeight)
                val topProj = camera.project(obs.x, -120f, obs.z, screenWidth, screenHeight)
                if (baseProj.depth > 10f) {
                    drawLine(
                        color = Color(0xFF37474F),
                        start = Offset(baseProj.screenX, baseProj.screenY),
                        end = Offset(topProj.screenX, topProj.screenY),
                        strokeWidth = 18f * baseProj.scale
                    )
                    // Rotating Arm
                    val armEndX = obs.x + cos(obs.currentAngleRad) * obs.armLength
                    val armEndY = -110f + sin(obs.currentAngleRad) * 20f
                    val armEndZ = obs.z + sin(obs.currentAngleRad) * obs.armLength
                    val armEndProj = camera.project(armEndX, armEndY, armEndZ, screenWidth, screenHeight)

                    drawLine(
                        color = YellowLaser,
                        start = Offset(topProj.screenX, topProj.screenY),
                        end = Offset(armEndProj.screenX, armEndProj.screenY),
                        strokeWidth = 10f * armEndProj.scale
                    )

                    // Hammer Head
                    drawCircle(
                        color = Color(0xFFFF1744),
                        center = Offset(armEndProj.screenX, armEndProj.screenY),
                        radius = obs.hammerRadius * armEndProj.scale
                    )
                    drawCircle(
                        color = Color.White,
                        center = Offset(armEndProj.screenX, armEndProj.screenY),
                        radius = (obs.hammerRadius * 0.4f) * armEndProj.scale
                    )
                }
            }

            is Obstacle3D.SpinningLog -> {
                val pL = camera.project(obs.x - obs.length / 2f, obs.y, obs.z, screenWidth, screenHeight)
                val pR = camera.project(obs.x + obs.length / 2f, obs.y, obs.z, screenWidth, screenHeight)
                if (pL.depth > 10f && pR.depth > 10f) {
                    drawLine(
                        color = Color(0xFFE65100),
                        start = Offset(pL.screenX, pL.screenY),
                        end = Offset(pR.screenX, pR.screenY),
                        strokeWidth = obs.radius * 2f * pL.scale
                    )
                    drawLine(
                        color = YellowLaser,
                        start = Offset(pL.screenX, pL.screenY),
                        end = Offset(pR.screenX, pR.screenY),
                        strokeWidth = 4f * pL.scale
                    )
                }
            }

            is Obstacle3D.BouncyBumper -> {
                val pBumper = camera.project(obs.x, obs.y, obs.z, screenWidth, screenHeight)
                if (pBumper.depth > 10f) {
                    val r = (obs.radius + obs.bouncePulse * 12f) * pBumper.scale
                    // Base ring
                    drawCircle(
                        color = Color(0xFF263238),
                        center = Offset(pBumper.screenX, pBumper.screenY + 5f * pBumper.scale),
                        radius = r * 1.15f
                    )
                    // Dome cap
                    drawCircle(
                        color = obs.color,
                        center = Offset(pBumper.screenX, pBumper.screenY),
                        radius = r
                    )
                    // Star pattern on bumper
                    drawCircle(
                        color = Color.White,
                        center = Offset(pBumper.screenX, pBumper.screenY),
                        radius = r * 0.45f
                    )
                }
            }

            is Obstacle3D.RollingBoulder -> {
                val pBoulder = camera.project(obs.x, obs.y, obs.z, screenWidth, screenHeight)
                if (pBoulder.depth > 10f) {
                    val r = obs.radius * pBoulder.scale
                    // Ground shadow
                    drawOval(
                        color = Color.Black.copy(alpha = 0.5f),
                        topLeft = Offset(pBoulder.screenX - r * 1.1f, pBoulder.screenY + r * 0.7f),
                        size = Size(r * 2.2f, r * 0.6f)
                    )
                    // 3D Stone Body
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFF90A4AE), Color(0xFF455A64), Color(0xFF263238)),
                            center = Offset(pBoulder.screenX - r * 0.3f, pBoulder.screenY - r * 0.3f),
                            radius = r
                        ),
                        center = Offset(pBoulder.screenX, pBoulder.screenY),
                        radius = r
                    )
                    drawCircle(
                        color = Color.Black.copy(alpha = 0.3f),
                        center = Offset(pBoulder.screenX, pBoulder.screenY),
                        radius = r,
                        style = Stroke(width = 3f * pBoulder.scale)
                    )
                }
            }

            is Obstacle3D.TiltingSeesaw -> {
                val rad = Math.toRadians(obs.tiltDeg.toDouble()).toFloat()
                val halfW = obs.width / 2f
                val leftY = obs.y - sin(rad) * halfW
                val rightY = obs.y + sin(rad) * halfW

                val pTL = camera.project(obs.x - halfW, leftY, obs.z + obs.length / 2f, screenWidth, screenHeight)
                val pTR = camera.project(obs.x + halfW, rightY, obs.z + obs.length / 2f, screenWidth, screenHeight)
                val pBR = camera.project(obs.x + halfW, rightY, obs.z - obs.length / 2f, screenWidth, screenHeight)
                val pBL = camera.project(obs.x - halfW, leftY, obs.z - obs.length / 2f, screenWidth, screenHeight)

                if (pTL.depth > 10f) {
                    val path = Path().apply {
                        moveTo(pTL.screenX, pTL.screenY)
                        lineTo(pTR.screenX, pTR.screenY)
                        lineTo(pBR.screenX, pBR.screenY)
                        lineTo(pBL.screenX, pBL.screenY)
                        close()
                    }
                    drawPath(path = path, color = Color(0xFF00E5FF), style = Fill)
                    drawPath(path = path, color = Color.White, style = Stroke(width = 2f))

                    // Center pivot column
                    val pPivot = camera.project(obs.x, 0f, obs.z, screenWidth, screenHeight)
                    val pPivotTop = camera.project(obs.x, obs.y, obs.z, screenWidth, screenHeight)
                    drawLine(color = Color(0xFF1E293B), start = Offset(pPivot.screenX, pPivot.screenY), end = Offset(pPivotTop.screenX, pPivotTop.screenY), strokeWidth = 14f * pPivot.scale)
                }
            }

            is Obstacle3D.FallingHexTile -> {
                if (!obs.isDropped) {
                    val pTile = camera.project(obs.x, obs.y, obs.z, screenWidth, screenHeight)
                    if (pTile.depth > -400f) {
                        val s = obs.size * pTile.scale
                        val tilePath = Path()
                        for (i in 0 until 6) {
                            val a = Math.toRadians((i * 60.0 + 30.0)).toFloat()
                            val px = pTile.screenX + cos(a) * s
                            val py = pTile.screenY + sin(a) * (s * 0.7f)
                            if (i == 0) tilePath.moveTo(px, py) else tilePath.lineTo(px, py)
                        }
                        tilePath.close()

                        val tileColor = when {
                            obs.stepTimer > 0.4f -> Color(0xFFFF1744) // Danger Red
                            obs.stepTimer > 0.1f -> Color(0xFFFF9100) // Warning Orange
                            else -> Color(0xFFE040FB) // Normal Purple
                        }

                        drawPath(path = tilePath, color = tileColor, style = Fill)
                        drawPath(path = tilePath, color = Color.White, style = Stroke(width = 2.5f * pTile.scale))
                    }
                }
            }

            is Obstacle3D.LaserSweep -> {
                val pCenter = camera.project(obs.x, obs.y, obs.z, screenWidth, screenHeight)
                if (pCenter.depth > 10f) {
                    // Laser Beam
                    val halfW = obs.width / 2f
                    val lx1 = obs.x + cos(obs.currentAngleRad) * halfW
                    val lz1 = obs.z + sin(obs.currentAngleRad) * halfW
                    val lx2 = obs.x - cos(obs.currentAngleRad) * halfW
                    val lz2 = obs.z - sin(obs.currentAngleRad) * halfW

                    val pL1 = camera.project(lx1, obs.y, lz1, screenWidth, screenHeight)
                    val pL2 = camera.project(lx2, obs.y, lz2, screenWidth, screenHeight)

                    drawLine(
                        color = Color(0xFFFF0055).copy(alpha = 0.4f),
                        start = Offset(pL1.screenX, pL1.screenY),
                        end = Offset(pL2.screenX, pL2.screenY),
                        strokeWidth = 14f * pCenter.scale
                    )
                    drawLine(
                        color = Color(0xFF00E5FF),
                        start = Offset(pL1.screenX, pL1.screenY),
                        end = Offset(pL2.screenX, pL2.screenY),
                        strokeWidth = 5f * pCenter.scale
                    )
                    drawCircle(color = Color.White, center = Offset(pCenter.screenX, pCenter.screenY), radius = 12f * pCenter.scale)
                }
            }

            is Obstacle3D.SpeedBoostPad -> {
                val pPad = camera.project(obs.x, obs.y, obs.z, screenWidth, screenHeight)
                if (pPad.depth > 10f) {
                    val w = obs.width * pPad.scale
                    val l = obs.length * pPad.scale
                    drawRoundRect(
                        color = NeonGreen.copy(alpha = 0.85f),
                        topLeft = Offset(pPad.screenX - w / 2f, pPad.screenY - l / 2f),
                        size = Size(w, l),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(8f)
                    )
                    // Chevron arrows
                    val arrowPath = Path().apply {
                        moveTo(pPad.screenX - w * 0.35f, pPad.screenY + l * 0.25f)
                        lineTo(pPad.screenX, pPad.screenY - l * 0.35f)
                        lineTo(pPad.screenX + w * 0.35f, pPad.screenY + l * 0.25f)
                    }
                    drawPath(path = arrowPath, color = Color.White, style = Stroke(width = 4f * pPad.scale))
                }
            }

            is Obstacle3D.FinishLineArch -> {
                val pArchL = camera.project(obs.x - obs.width / 2f, 0f, obs.z, screenWidth, screenHeight)
                val pArchR = camera.project(obs.x + obs.width / 2f, 0f, obs.z, screenWidth, screenHeight)
                val pArchTL = camera.project(obs.x - obs.width / 2f, -obs.height, obs.z, screenWidth, screenHeight)
                val pArchTR = camera.project(obs.x + obs.width / 2f, -obs.height, obs.z, screenWidth, screenHeight)

                if (pArchL.depth > 10f) {
                    // Left & Right Pillars
                    drawLine(color = YellowLaser, start = Offset(pArchL.screenX, pArchL.screenY), end = Offset(pArchTL.screenX, pArchTL.screenY), strokeWidth = 14f * pArchL.scale)
                    drawLine(color = YellowLaser, start = Offset(pArchR.screenX, pArchR.screenY), end = Offset(pArchTR.screenX, pArchTR.screenY), strokeWidth = 14f * pArchR.scale)

                    // Top Arch Banner (Checkered Finish)
                    drawLine(color = Color.Black, start = Offset(pArchTL.screenX, pArchTL.screenY), end = Offset(pArchTR.screenX, pArchTR.screenY), strokeWidth = 24f * pArchTL.scale)
                    drawLine(color = Color.White, start = Offset(pArchTL.screenX, pArchTL.screenY), end = Offset(pArchTR.screenX, pArchTR.screenY), strokeWidth = 12f * pArchTL.scale)

                    // FINISH text badge on arch
                    val pMid = camera.project(obs.x, -obs.height, obs.z, screenWidth, screenHeight)
                    drawCircle(color = YellowLaser, center = Offset(pMid.screenX, pMid.screenY), radius = 24f * pMid.scale)
                    drawCircle(color = Color.White, center = Offset(pMid.screenX, pMid.screenY), radius = 18f * pMid.scale)
                }
            }

            is Obstacle3D.FloatingCrown -> {
                if (!obs.isClaimed) {
                    val pCrown = camera.project(obs.x, obs.y, obs.z, screenWidth, screenHeight)
                    if (pCrown.depth > 10f) {
                        val s = 34f * pCrown.scale
                        // Golden Glow
                        drawCircle(
                            color = YellowLaser.copy(alpha = 0.5f),
                            center = Offset(pCrown.screenX, pCrown.screenY),
                            radius = s * 1.8f
                        )
                        // 3D Crown Shape
                        val crownPath = Path().apply {
                            moveTo(pCrown.screenX - s, pCrown.screenY + s * 0.6f)
                            lineTo(pCrown.screenX - s * 0.9f, pCrown.screenY - s * 0.6f)
                            lineTo(pCrown.screenX - s * 0.4f, pCrown.screenY)
                            lineTo(pCrown.screenX, pCrown.screenY - s * 0.9f)
                            lineTo(pCrown.screenX + s * 0.4f, pCrown.screenY)
                            lineTo(pCrown.screenX + s * 0.9f, pCrown.screenY - s * 0.6f)
                            lineTo(pCrown.screenX + s, pCrown.screenY + s * 0.6f)
                            close()
                        }
                        drawPath(path = crownPath, color = Color(0xFFFFD700), style = Fill)
                        drawPath(path = crownPath, color = Color.White, style = Stroke(width = 2.5f * pCrown.scale))
                    }
                }
            }
        }
    }

    // 5. RENDER ALL 32 STUMBLE PLAYERS IN DEPTH ORDER
    // Filter active players and depth sort
    val sortedPlayers = players.filter { !it.isEliminated || it.respawnTimer > 0f }.sortedByDescending { it.z }

    for (player in sortedPlayers) {
        val proj = camera.project(player.x, player.y, player.z, screenWidth, screenHeight)
        if (proj.depth > 10f) {
            val scale = proj.scale
            val cx = proj.screenX
            val cy = proj.screenY

            // A. Ground Shadow & 3rd-Person Local Player Ring
            val shadowProj = camera.project(player.x, 0f, player.z, screenWidth, screenHeight)
            val shadowW = 54f * shadowProj.scale
            val shadowH = 18f * shadowProj.scale
            drawOval(
                color = Color.Black.copy(alpha = 0.45f),
                topLeft = Offset(shadowProj.screenX - shadowW / 2f, shadowProj.screenY - shadowH / 2f),
                size = Size(shadowW, shadowH)
            )

            if (player.isLocal) {
                val ringW = 68f * shadowProj.scale
                val ringH = 24f * shadowProj.scale
                drawOval(
                    color = YellowLaser.copy(alpha = 0.85f),
                    topLeft = Offset(shadowProj.screenX - ringW / 2f, shadowProj.screenY - ringH / 2f),
                    size = Size(ringW, ringH),
                    style = Stroke(width = 3.5f * shadowProj.scale)
                )
                drawOval(
                    color = NeonCyan.copy(alpha = 0.4f),
                    topLeft = Offset(shadowProj.screenX - (ringW + 12f * shadowProj.scale) / 2f, shadowProj.screenY - (ringH + 6f * shadowProj.scale) / 2f),
                    size = Size(ringW + 12f * shadowProj.scale, ringH + 6f * shadowProj.scale),
                    style = Stroke(width = 1.5f * shadowProj.scale)
                )
            }

            // B. Render Character Model (Bitmap or Vector)
            if (player.skin.imageRes != null && skinBitmaps.containsKey(player.skin.imageRes)) {
                val bmp = skinBitmaps[player.skin.imageRes]!!
                val targetWidth = 60f * scale
                val srcWidth = bmp.width.toFloat()
                val srcHeight = bmp.height.toFloat()
                val scaleRatio = targetWidth / srcWidth
                val drawWidth = srcWidth * scaleRatio
                val drawHeight = srcHeight * scaleRatio
                
                translate(left = cx - drawWidth / 2f, top = cy - drawHeight / 2f) {
                    scale(scaleRatio, scaleRatio, pivot = Offset.Zero) {
                        drawImage(image = bmp)
                    }
                }
            } else {
                // B. Tail waving & Cape
                val tailWave = sin((player.runCycle * 2f).toDouble()).toFloat() * 10f * scale
                val tailBaseX = cx - 18f * scale
                val tailBaseY = cy + 8f * scale
                val tailMidX = cx - 30f * scale + tailWave
                val tailMidY = cy - 2f * scale
                val tailTipX = cx - 26f * scale + tailWave * 1.3f
                val tailTipY = cy - 18f * scale
    
                val tailPath = Path().apply {
                    moveTo(tailBaseX, tailBaseY)
                    quadraticTo(tailMidX, tailMidY, tailTipX, tailTipY)
                }
                drawLine(
                    color = player.skin.primaryColor,
                    start = Offset(tailBaseX, tailBaseY),
                    end = Offset(tailMidX, tailMidY),
                    strokeWidth = 6f * scale,
                    cap = androidx.compose.ui.graphics.StrokeCap.Round
                )
                drawLine(
                    color = player.skin.capeColor,
                    start = Offset(tailMidX, tailMidY),
                    end = Offset(tailTipX, tailTipY),
                    strokeWidth = 6f * scale,
                    cap = androidx.compose.ui.graphics.StrokeCap.Round
                )
                // Glowing tip
                drawCircle(
                    color = player.skin.capeColor,
                    center = Offset(tailTipX, tailTipY),
                    radius = 4.5f * scale
                )
    
                // Cape waving in wind
                val capeWave = sin((player.runCycle * 2.5f).toDouble()).toFloat() * 12f * scale
                val capePath = Path().apply {
                    moveTo(cx - 16f * scale, cy - 8f * scale)
                    lineTo(cx - 24f * scale + capeWave, cy + 24f * scale)
                    lineTo(cx + 24f * scale + capeWave, cy + 24f * scale)
                    lineTo(cx + 16f * scale, cy - 8f * scale)
                    close()
                }
                drawPath(path = capePath, color = player.skin.capeColor, style = Fill)
                drawPath(path = capePath, color = Color.White.copy(alpha = 0.6f), style = Stroke(width = 1.5f * scale))
    
                // C. 3D Body & Legs Animation
                val bodyRadius = 26f * scale
                val legBob = if (player.isDiving) 0f else sin(player.runCycle.toDouble()).toFloat() * 8f * scale
    
                // Draw cute paws
                val pawL_X = cx - 12f * scale
                val pawR_X = cx + 12f * scale
                val pawY = cy + 18f * scale + (if (player.isGrounded) legBob else -10f * scale)
    
                drawCircle(color = player.skin.primaryColor, center = Offset(pawL_X, pawY), radius = 8f * scale)
                drawCircle(color = player.skin.primaryColor, center = Offset(pawR_X, cy + 18f * scale - legBob), radius = 8f * scale)
    
                // Main chubby cat body
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(player.skin.primaryColor, player.skin.secondaryColor),
                        center = Offset(cx - 6f * scale, cy - 6f * scale),
                        radius = bodyRadius
                    ),
                    center = Offset(cx, cy),
                    radius = bodyRadius
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.2f),
                    center = Offset(cx, cy),
                    radius = bodyRadius,
                    style = Stroke(width = 1.8f * scale)
                )
    
                // D. 3D Ears (Left & Right Pyramids)
                val earLPath = Path().apply {
                    moveTo(cx - 20f * scale, cy - 14f * scale)
                    lineTo(cx - 14f * scale, cy - 36f * scale)
                    lineTo(cx - 6f * scale, cy - 18f * scale)
                    close()
                }
                val earRPath = Path().apply {
                    moveTo(cx + 6f * scale, cy - 18f * scale)
                    lineTo(cx + 14f * scale, cy - 36f * scale)
                    lineTo(cx + 20f * scale, cy - 14f * scale)
                    close()
                }
                drawPath(path = earLPath, color = player.skin.primaryColor, style = Fill)
                drawPath(path = earRPath, color = player.skin.primaryColor, style = Fill)
                drawPath(path = earLPath, color = Color(0xFFFF4081), style = Stroke(width = 2f * scale))
                drawPath(path = earRPath, color = Color(0xFFFF4081), style = Stroke(width = 2f * scale))
    
                // E. Cute Big Eyes & Snout
                val eyeSpacing = 10f * scale
                val eyeRadius = 6f * scale
                val eyeY = cy - 4f * scale
    
                drawCircle(color = player.skin.eyeColor, center = Offset(cx - eyeSpacing, eyeY), radius = eyeRadius)
                drawCircle(color = Color.White, center = Offset(cx - eyeSpacing - 2f * scale, eyeY - 2f * scale), radius = eyeRadius * 0.45f)
    
                drawCircle(color = player.skin.eyeColor, center = Offset(cx + eyeSpacing, eyeY), radius = eyeRadius)
                drawCircle(color = Color.White, center = Offset(cx + eyeSpacing - 2f * scale, eyeY - 2f * scale), radius = eyeRadius * 0.45f)
    
                // Pink Nose
                drawCircle(color = Color(0xFFFF4081), center = Offset(cx, cy + 4f * scale), radius = 4f * scale)
    
                // F. Custom Accessories (Crown for VIP/Winner, Dino Spikes, Astronaut Helmet)
                if (player.skin.hasCrown) {
                    val crownY = cy - 34f * scale
                    val crownPath = Path().apply {
                        moveTo(cx - 14f * scale, crownY + 8f * scale)
                        lineTo(cx - 12f * scale, crownY - 8f * scale)
                        lineTo(cx - 5f * scale, crownY)
                        lineTo(cx, crownY - 12f * scale)
                        lineTo(cx + 5f * scale, crownY)
                        lineTo(cx + 12f * scale, crownY - 8f * scale)
                        lineTo(cx + 14f * scale, crownY + 8f * scale)
                        close()
                    }
                    drawPath(path = crownPath, color = Color(0xFFFFD700), style = Fill)
                    drawPath(path = crownPath, color = Color.White, style = Stroke(width = 1.5f * scale))
                }
    
                if (player.skin.hasSpaceHelmet) {
                    drawCircle(
                        color = NeonCyan.copy(alpha = 0.4f),
                        center = Offset(cx, cy - 2f * scale),
                        radius = bodyRadius * 1.25f,
                        style = Stroke(width = 2.5f * scale)
                    )
                }
            }

            // G. Stumble Dizzy Stars Effect ⭐
            if (player.isStumbled) {
                val starsRadius = 26f * scale
                for (s in 0..2) {
                    val ang = player.starsRot + (s * 120.0f)
                    val starX = cx + cos(Math.toRadians(ang.toDouble()).toFloat()) * starsRadius
                    val starY = (cy - 30f * scale) + sin(Math.toRadians(ang.toDouble()).toFloat()) * (starsRadius * 0.4f)
                    drawCircle(color = YellowLaser, center = Offset(starX, starY), radius = 4.5f * scale)
                }
            }

            // H. Stumble Slap Punch Paw
            if (player.isSlapping) {
                val slapX = cx + 28f * scale
                val slapY = cy - 2f * scale
                drawCircle(color = Color(0xFFFF1744), center = Offset(slapX, slapY), radius = 10f * scale)
                drawCircle(color = Color.White, center = Offset(slapX, slapY), radius = 5f * scale)
            }

            // I. Overhead Name Tag & Highlight (YOU / QUALIFIED)
            val nameTagY = cy - 48f * scale
            val tagColor = if (player.isLocal) YellowLaser else if (player.isQualified) NeonGreen else Color.White
            val tagBg = if (player.isLocal) Color.Black.copy(alpha = 0.75f) else Color.Black.copy(alpha = 0.5f)

            val tagW = if (player.isLocal) 84f * scale else 68f * scale
            val tagH = 16f * scale

            drawRoundRect(
                color = tagBg,
                topLeft = Offset(cx - tagW / 2f, nameTagY - tagH / 2f),
                size = Size(tagW, tagH),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f)
            )
            drawRoundRect(
                color = tagColor,
                topLeft = Offset(cx - tagW / 2f, nameTagY - tagH / 2f),
                size = Size(tagW, tagH),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f),
                style = Stroke(width = if (player.isLocal) 2f else 1f)
            )

            // Overhead Emote Speech Bubble
            player.emoteText?.let { emote ->
                val bubbleY = cy - 70f * scale
                drawCircle(color = Color.White, center = Offset(cx, bubbleY), radius = 14f * scale)
                drawCircle(color = Color.Black, center = Offset(cx, bubbleY), radius = 14f * scale, style = Stroke(width = 1.5f))
            }
        }
    }

    // 6. RENDER PARTICLES & CONFETTI
    for (p in particles) {
        val pProj = camera.project(p.x, p.y, p.z, screenWidth, screenHeight)
        if (pProj.depth > 10f) {
            val alpha = (p.life / p.maxLife).coerceIn(0f, 1f)
            if (p.isConfetti) {
                drawRect(
                    color = p.color.copy(alpha = alpha),
                    topLeft = Offset(pProj.screenX - p.size / 2f, pProj.screenY - p.size / 2f),
                    size = Size(p.size * pProj.scale, p.size * 0.6f * pProj.scale)
                )
            } else {
                drawCircle(
                    color = p.color.copy(alpha = alpha),
                    center = Offset(pProj.screenX, pProj.screenY),
                    radius = p.size * pProj.scale
                )
            }
        }
    }
}
