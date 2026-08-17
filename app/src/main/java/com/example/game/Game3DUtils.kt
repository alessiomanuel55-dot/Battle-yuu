package com.example.game

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

data class Vec3(val x: Float, val y: Float, val z: Float) {
    operator fun plus(other: Vec3) = Vec3(x + other.x, y + other.y, z + other.z)
    operator fun minus(other: Vec3) = Vec3(x - other.x, y - other.y, z - other.z)
    operator fun times(scalar: Float) = Vec3(x * scalar, y * scalar, z * scalar)

    fun length(): Float = sqrt(x * x + y * y + z * z)
    fun normalized(): Vec3 {
        val len = length()
        return if (len > 0.0001f) Vec3(x / len, y / len, z / len) else Vec3(0f, 0f, 1f)
    }

    fun dot(other: Vec3): Float = x * other.x + y * other.y + z * other.z
    fun cross(other: Vec3): Vec3 = Vec3(
        y * other.z - z * other.y,
        z * other.x - x * other.z,
        x * other.y - y * other.x
    )
}

data class ProjectedPoint(
    val screenX: Float,
    val screenY: Float,
    val scale: Float,
    val depth: Float
)

object Camera3D {
    const val FOV: Float = 650f
    const val MIN_Z: Float = -200f
    const val MAX_Z: Float = 1400f

    fun project(
        worldX: Float,
        worldY: Float,
        worldZ: Float,
        screenWidth: Float,
        screenHeight: Float,
        horizonY: Float = screenHeight * 0.22f
    ): ProjectedPoint {
        val cx = screenWidth / 2f
        val clampedZ = worldZ.coerceAtLeast(-FOV + 50f)
        val scale = FOV / (FOV + clampedZ)
        val sx = cx + (worldX - cx) * scale
        val sy = horizonY + (worldY - horizonY) * scale
        return ProjectedPoint(screenX = sx, screenY = sy, scale = scale, depth = worldZ)
    }
}

fun rotate3D(
    v: Vec3,
    rotXDeg: Float,
    rotYDeg: Float,
    rotZDeg: Float
): Vec3 {
    val radX = Math.toRadians(rotXDeg.toDouble()).toFloat()
    val radY = Math.toRadians(rotYDeg.toDouble()).toFloat()
    val radZ = Math.toRadians(rotZDeg.toDouble()).toFloat()

    // Rotate around X
    val cosX = cos(radX)
    val sinX = sin(radX)
    val y1 = v.y * cosX - v.z * sinX
    val z1 = v.y * sinX + v.z * cosX
    val x1 = v.x

    // Rotate around Y
    val cosY = cos(radY)
    val sinY = sin(radY)
    val x2 = x1 * cosY + z1 * sinY
    val z2 = -x1 * sinY + z1 * cosY
    val y2 = y1

    // Rotate around Z
    val cosZ = cos(radZ)
    val sinZ = sin(radZ)
    val x3 = x2 * cosZ - y2 * sinZ
    val y3 = x2 * sinZ + y2 * cosZ
    val z3 = z2

    return Vec3(x3, y3, z3)
}

data class CubeFace3D(
    val vertexIndices: IntArray,
    val normal: Vec3,
    val faceName: String
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is CubeFace3D) return false
        return vertexIndices.contentEquals(other.vertexIndices) && normal == other.normal
    }

    override fun hashCode(): Int {
        return 31 * vertexIndices.contentHashCode() + normal.hashCode()
    }
}

val CUBE_FACES = arrayOf(
    // Front Face (0, 1, 2, 3)
    CubeFace3D(intArrayOf(0, 1, 2, 3), Vec3(0f, 0f, -1f), "FRONT"),
    // Top Face (4, 5, 1, 0)
    CubeFace3D(intArrayOf(4, 5, 1, 0), Vec3(0f, -1f, 0f), "TOP"),
    // Right Face (1, 5, 6, 2)
    CubeFace3D(intArrayOf(1, 5, 6, 2), Vec3(1f, 0f, 0f), "RIGHT"),
    // Left Face (4, 0, 3, 7)
    CubeFace3D(intArrayOf(4, 0, 3, 7), Vec3(-1f, 0f, 0f), "LEFT"),
    // Bottom Face (3, 2, 6, 7)
    CubeFace3D(intArrayOf(3, 2, 6, 7), Vec3(0f, 1f, 0f), "BOTTOM"),
    // Back Face (5, 4, 7, 6)
    CubeFace3D(intArrayOf(5, 4, 7, 6), Vec3(0f, 0f, 1f), "BACK")
)

/**
 * Draws a fully volumetric 3D Crate with perspective projection,
 * realistic lighting, bevels, depth shading, and wood/metal details.
 */
fun DrawScope.draw3DCrate(
    crate: Crate,
    crateBitmap: ImageBitmap?,
    screenWidth: Float,
    screenHeight: Float,
    horizonY: Float
) {
    val halfW = crate.width / 2f
    val halfH = crate.height / 2f
    val halfD = (crate.width * 0.95f) / 2f

    // 8 local vertices of the 3D cube
    val localVertices = arrayOf(
        Vec3(-halfW, -halfH, -halfD), // 0: Top-Left-Front
        Vec3( halfW, -halfH, -halfD), // 1: Top-Right-Front
        Vec3( halfW,  halfH, -halfD), // 2: Bottom-Right-Front
        Vec3(-halfW,  halfH, -halfD), // 3: Bottom-Left-Front
        Vec3(-halfW, -halfH,  halfD), // 4: Top-Left-Back
        Vec3( halfW, -halfH,  halfD), // 5: Top-Right-Back
        Vec3( halfW,  halfH,  halfD), // 6: Bottom-Right-Back
        Vec3(-halfW,  halfH,  halfD)  // 7: Bottom-Left-Back
    )

    // Rotate vertices in 3D around center (crate.x, crate.y, crate.z)
    val rotatedVerticesWorld = Array(8) { i ->
        val rotV = rotate3D(localVertices[i], crate.rotationX, crate.rotationY, crate.rotationZ)
        Vec3(crate.x + rotV.x, crate.y + rotV.y, crate.z + rotV.z)
    }

    // Project rotated 3D vertices to 2D screen coordinates
    val projectedVertices = Array(8) { i ->
        val v = rotatedVerticesWorld[i]
        Camera3D.project(v.x, v.y, v.z, screenWidth, screenHeight, horizonY)
    }

    // 3D Directional Light from top-front-right (normalized)
    val lightDir = Vec3(0.35f, -0.75f, -0.55f).normalized()

    // Sort visible faces by average transformed depth (painter's algorithm)
    data class VisibleFace(
        val face: CubeFace3D,
        val rotNormal: Vec3,
        val avgDepth: Float,
        val lightFactor: Float,
        val path: Path
    )

    val visibleFaces = mutableListOf<VisibleFace>()

    for (cubeFace in CUBE_FACES) {
        val rotNormal = rotate3D(cubeFace.normal, crate.rotationX, crate.rotationY, crate.rotationZ).normalized()

        // Vector from camera center to face center
        val centerIdx0 = cubeFace.vertexIndices[0]
        val centerIdx2 = cubeFace.vertexIndices[2]
        val faceCenterX = (rotatedVerticesWorld[centerIdx0].x + rotatedVerticesWorld[centerIdx2].x) / 2f
        val faceCenterY = (rotatedVerticesWorld[centerIdx0].y + rotatedVerticesWorld[centerIdx2].y) / 2f
        val faceCenterZ = (rotatedVerticesWorld[centerIdx0].z + rotatedVerticesWorld[centerIdx2].z) / 2f

        val viewDir = Vec3(
            faceCenterX - (screenWidth / 2f),
            faceCenterY - horizonY,
            faceCenterZ + Camera3D.FOV
        ).normalized()

        // Back-face culling: Dot product of normal and view direction
        if (rotNormal.dot(viewDir) < 0.15f) {
            // Face is visible to camera
            val lightDot = -rotNormal.dot(lightDir)
            val lightFactor = (0.35f + 0.65f * lightDot.coerceIn(0f, 1f)).coerceIn(0.2f, 1.25f)

            var sumDepth = 0f
            val facePath = Path()
            val firstP = projectedVertices[cubeFace.vertexIndices[0]]
            facePath.moveTo(firstP.screenX, firstP.screenY)
            sumDepth += firstP.depth

            for (k in 1 until cubeFace.vertexIndices.size) {
                val p = projectedVertices[cubeFace.vertexIndices[k]]
                facePath.lineTo(p.screenX, p.screenY)
                sumDepth += p.depth
            }
            facePath.close()

            visibleFaces.add(
                VisibleFace(
                    face = cubeFace,
                    rotNormal = rotNormal,
                    avgDepth = sumDepth / cubeFace.vertexIndices.size,
                    lightFactor = lightFactor,
                    path = facePath
                )
            )
        }
    }

    // Sort furthest to closest (descending depth)
    visibleFaces.sortByDescending { it.avgDepth }

    // 1. Draw 3D Ground Shadow under Crate
    val groundY = screenHeight - 160f
    val shadowProj = Camera3D.project(crate.x, groundY, crate.z, screenWidth, screenHeight, horizonY)
    val shadowRadiusX = (crate.width * 0.7f) * shadowProj.scale
    val shadowRadiusY = (crate.width * 0.28f) * shadowProj.scale
    val shadowAlpha = ((1f - (groundY - crate.y) / (screenHeight * 0.8f)).coerceIn(0.15f, 0.65f) * shadowProj.scale).coerceIn(0.05f, 0.5f)

    drawOval(
        color = Color.Black.copy(alpha = shadowAlpha),
        topLeft = Offset(shadowProj.screenX - shadowRadiusX, shadowProj.screenY - shadowRadiusY),
        size = Size(shadowRadiusX * 2f, shadowRadiusY * 2f)
    )

    // 2. Render all 3D Faces
    val baseColor = crate.type.color
    val borderColor = crate.type.borderColors.first
    val highlightColor = crate.type.borderColors.second

    for (vf in visibleFaces) {
        val litR = (baseColor.red * vf.lightFactor).coerceIn(0f, 1f)
        val litG = (baseColor.green * vf.lightFactor).coerceIn(0f, 1f)
        val litB = (baseColor.blue * vf.lightFactor).coerceIn(0f, 1f)
        val shadedFaceColor = Color(litR, litG, litB, baseColor.alpha)

        // Draw solid 3D face with lighting
        drawPath(path = vf.path, color = shadedFaceColor, style = Fill)

        // Special 3D Surface Patterns per face
        when (crate.type) {
            CrateType.WOOD -> {
                // Wooden plank stripes and cross bracing on 3D faces
                drawPath(path = vf.path, color = borderColor.copy(alpha = 0.4f), style = Stroke(width = 2.5f * (Camera3D.FOV / (Camera3D.FOV + crate.z))))
            }
            CrateType.STEEL -> {
                // Metal bevels with high-tech cyan/steel borders
                drawPath(path = vf.path, color = highlightColor.copy(alpha = 0.5f), style = Stroke(width = 2f * (Camera3D.FOV / (Camera3D.FOV + crate.z))))
            }
            CrateType.GOLD -> {
                // Glowing golden edges
                drawPath(path = vf.path, color = Color(0xFFFFF59D).copy(alpha = 0.7f), style = Stroke(width = 3f * (Camera3D.FOV / (Camera3D.FOV + crate.z))))
            }
            CrateType.BOMB -> {
                // Danger hazard stripes / glow
                drawPath(path = vf.path, color = Color(0xFFFF5252).copy(alpha = 0.8f), style = Stroke(width = 3f * (Camera3D.FOV / (Camera3D.FOV + crate.z))))
            }
            CrateType.EXP -> {
                // Neon green energy core edges
                drawPath(path = vf.path, color = Color(0xFF69F0AE).copy(alpha = 0.85f), style = Stroke(width = 3f * (Camera3D.FOV / (Camera3D.FOV + crate.z))))
            }
        }

        // Draw crisp 3D outline per face
        drawPath(
            path = vf.path,
            color = if (vf.lightFactor > 0.8f) highlightColor.copy(alpha = 0.8f) else borderColor.copy(alpha = 0.9f),
            style = Stroke(width = 2f)
        )
    }

    // 3. 3D HP Bar floating above Crate if multiple HP
    if (crate.maxHp > 1) {
        val hpProj = Camera3D.project(crate.x, crate.y - halfH - 20f, crate.z, screenWidth, screenHeight, horizonY)
        val barWidth = 70f * hpProj.scale
        val barHeight = 8f * hpProj.scale
        val currentHpWidth = barWidth * (crate.hp.toFloat() / crate.maxHp)

        drawRect(
            color = Color.Black.copy(alpha = 0.6f),
            topLeft = Offset(hpProj.screenX - barWidth / 2f, hpProj.screenY),
            size = Size(barWidth, barHeight)
        )
        drawRect(
            color = Color(0xFF00E676),
            topLeft = Offset(hpProj.screenX - barWidth / 2f, hpProj.screenY),
            size = Size(currentHpWidth, barHeight)
        )
        drawRect(
            color = Color.White.copy(alpha = 0.8f),
            topLeft = Offset(hpProj.screenX - barWidth / 2f, hpProj.screenY),
            size = Size(barWidth, barHeight),
            style = Stroke(width = 1f)
        )
    }
}

/**
 * Draws the 3D Perspective Cyber Floor Grid and Horizon Skybox
 */
fun DrawScope.draw3DEnvironment(
    screenWidth: Float,
    screenHeight: Float,
    horizonY: Float,
    gridOffsetZ: Float
) {
    val cx = screenWidth / 2f
    val groundY = screenHeight - 160f

    // 1. Cyber Skybox Horizon Glow
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                Color(0xFF070A14),
                Color(0xFF0D1426),
                Color(0xFF141F3C),
                Color(0xFF1E2E55)
            ),
            startY = 0f,
            endY = horizonY
        ),
        topLeft = Offset(0f, 0f),
        size = Size(screenWidth, horizonY)
    )

    // Horizon glowing neon line
    drawLine(
        brush = Brush.horizontalGradient(
            colors = listOf(Color(0xFF00E5FF).copy(alpha = 0.1f), Color(0xFF00E5FF), Color(0xFFFF4081), Color(0xFF00E5FF).copy(alpha = 0.1f))
        ),
        start = Offset(0f, horizonY),
        end = Offset(screenWidth, horizonY),
        strokeWidth = 2.5f
    )

    // 2. 3D Perspective Ground Floor
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                Color(0xFF0E1528),
                Color(0xFF0B0F1D),
                Color(0xFF05070D)
            ),
            startY = horizonY,
            endY = screenHeight
        ),
        topLeft = Offset(0f, horizonY),
        size = Size(screenWidth, screenHeight - horizonY)
    )

    // 3. 3D Receding Longitudinal Grid Lines (vanishing towards center horizon)
    val numLines = 14
    val lineSpacingWorld = (screenWidth * 1.8f) / numLines
    for (i in -numLines / 2..numLines / 2) {
        val worldX = cx + i * lineSpacingWorld
        val nearProj = Camera3D.project(worldX, groundY, 0f, screenWidth, screenHeight, horizonY)
        val farProj = Camera3D.project(worldX, groundY, 1200f, screenWidth, screenHeight, horizonY)

        val alpha = (1f - kotlin.math.abs(i) / (numLines / 2f)).coerceIn(0.15f, 0.75f)
        val lineColor = if (i % 2 == 0) Color(0xFF00E5FF).copy(alpha = alpha * 0.45f) else Color(0xFF7C4DFF).copy(alpha = alpha * 0.35f)

        drawLine(
            color = lineColor,
            start = Offset(nearProj.screenX, nearProj.screenY),
            end = Offset(farProj.screenX, farProj.screenY),
            strokeWidth = if (i == 0) 2.5f else 1.2f
        )
    }

    // 4. 3D Moving Latitudinal Grid Stripes (Z-axis depth rings advancing)
    val zStep = 100f
    var z = (gridOffsetZ % zStep)
    while (z <= 1200f) {
        if (z > 0f) {
            val pLeft = Camera3D.project(cx - 900f, groundY, z, screenWidth, screenHeight, horizonY)
            val pRight = Camera3D.project(cx + 900f, groundY, z, screenWidth, screenHeight, horizonY)
            val zAlpha = ((1200f - z) / 1200f).coerceIn(0f, 1f) * 0.40f

            drawLine(
                color = Color(0xFF00E5FF).copy(alpha = zAlpha),
                start = Offset(pLeft.screenX, pLeft.screenY),
                end = Offset(pRight.screenX, pRight.screenY),
                strokeWidth = (1.8f * pLeft.scale).coerceAtLeast(0.8f)
            )
        }
        z += zStep
    }

    // 5. 3D Ground Danger Safety Line
    val dangerLeft = Camera3D.project(0f, groundY, 0f, screenWidth, screenHeight, horizonY)
    val dangerRight = Camera3D.project(screenWidth, groundY, 0f, screenWidth, screenHeight, horizonY)

    drawLine(
        color = Color(0xFFFF1744).copy(alpha = 0.75f),
        start = Offset(0f, dangerLeft.screenY),
        end = Offset(screenWidth, dangerRight.screenY),
        strokeWidth = 3.5f
    )
}
