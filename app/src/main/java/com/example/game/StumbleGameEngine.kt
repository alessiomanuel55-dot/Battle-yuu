package com.example.game

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.LaserOrange
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.YellowLaser
import java.util.Random
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

class StumbleGameEngine(
    val soundManager: SoundManager,
    var onPlayerQualified: (rank: Int) -> Unit = {},
    var onPlayerEliminated: () -> Unit = {},
    var onRoundCompleted: (qualified: List<StumblePlayer>, eliminated: List<StumblePlayer>) -> Unit = { _, _ -> }
) {
    private val random = Random()

    var activeMap: StumbleMapType = StumbleMapType.LAVA_RUSH
    var currentRound: TournamentRound = TournamentRound.ROUND_1

    val players = mutableListOf<StumblePlayer>()
    val obstacles = mutableListOf<Obstacle3D>()
    val particles = mutableListOf<StumbleParticle>()

    val camera = StumbleCamera()

    var localPlayerId: Int = 0
    val localPlayer: StumblePlayer?
        get() = players.find { it.id == localPlayerId }

    var matchTime: Float = 0f
    var countdownSeconds: Float = 3.5f
    var isMatchStarted: Boolean = false
    var isRoundOver: Boolean = false

    var qualifiedCount: Int = 0
    val totalToQualify: Int
        get() = currentRound.qualifyTarget

    val BOT_NAMES = listOf(
        "GatitoPro", "NinjaCat", "SpeedyPaws", "StumbleKing", "MichiGamer",
        "BananaGuy", "DinoBoy", "AstroPaws", "SuperMichi", "LavaRunner",
        "CrownHunter", "MeowMaster", "Whiskers99", "FastFeline", "TumbleCat",
        "BouncyPaws", "ShadowClaw", "PixelCat", "TurboKitty", "JumpMaster",
        "DashChampion", "RocketCat", "GoldenPaws", "ChaosMichi", "StumbleStar",
        "VipCat", "GlitchKitten", "StormPaws", "OmegaGato", "ZippyKitty", "LuckyCat"
    )

    fun startRound(
        round: TournamentRound,
        mapType: StumbleMapType,
        selectedSkin: StumbleSkin,
        existingQualifiedPlayers: List<StumblePlayer>? = null
    ) {
        currentRound = round
        activeMap = mapType
        matchTime = 0f
        countdownSeconds = 3.8f
        isMatchStarted = false
        isRoundOver = false
        qualifiedCount = 0

        players.clear()
        obstacles.clear()
        particles.clear()

        // 1. Generate Players
        val numPlayers = round.maxPlayers
        val allSkins = StumbleSkin.values()

        // Local Player
        localPlayerId = 1
        val startSpreadX = 220f
        val localStartX = (random.nextFloat() - 0.5f) * (startSpreadX * 0.5f)
        val player = StumblePlayer(
            id = localPlayerId,
            name = "Timoteo (TÚ)",
            isLocal = true,
            skin = selectedSkin,
            x = localStartX,
            y = 0f,
            z = 20f
        )
        players.add(player)

        // Bot Players
        for (i in 2..numPlayers) {
            val botName = if (existingQualifiedPlayers != null && i - 2 < existingQualifiedPlayers.size && !existingQualifiedPlayers[i - 2].isLocal) {
                existingQualifiedPlayers[i - 2].name
            } else {
                BOT_NAMES[(i - 2) % BOT_NAMES.size]
            }

            val botSkin = if (existingQualifiedPlayers != null && i - 2 < existingQualifiedPlayers.size && !existingQualifiedPlayers[i - 2].isLocal) {
                existingQualifiedPlayers[i - 2].skin
            } else {
                allSkins[random.nextInt(allSkins.size)]
            }

            val botX = (random.nextFloat() - 0.5f) * startSpreadX
            val botZ = (random.nextFloat() * 40f) + 10f
            players.add(
                StumblePlayer(
                    id = i,
                    name = botName,
                    isLocal = false,
                    skin = botSkin,
                    x = botX,
                    y = 0f,
                    z = botZ,
                    aiSpeedMult = 0.82f + random.nextFloat() * 0.36f,
                    aiAggressiveness = random.nextFloat()
                )
            )
        }

        // 2. Generate Map Obstacles
        generateMapObstacles(mapType)

        // Reset camera
        camera.x = player.x
        camera.y = player.y - 200f
        camera.z = player.z - 260f
    }

    private fun generateMapObstacles(mapType: StumbleMapType) {
        when (mapType) {
            StumbleMapType.LAVA_RUSH -> {
                // Spinning Hammers
                obstacles.add(Obstacle3D.RotatingHammer(x = -50f, y = 0f, z = 350f, armLength = 85f, rotSpeedRad = 2.8f))
                obstacles.add(Obstacle3D.RotatingHammer(x = 50f, y = 0f, z = 550f, armLength = 85f, rotSpeedRad = -2.8f))

                // Bouncy Bumpers
                obstacles.add(Obstacle3D.BouncyBumper(x = -70f, y = 0f, z = 750f, radius = 34f))
                obstacles.add(Obstacle3D.BouncyBumper(x = 70f, y = 0f, z = 750f, radius = 34f))
                obstacles.add(Obstacle3D.BouncyBumper(x = 0f, y = 0f, z = 850f, radius = 40f))

                // Spinning Logs
                obstacles.add(Obstacle3D.SpinningLog(x = 0f, y = -14f, z = 1100f, length = 280f, rotSpeed = 160f))
                obstacles.add(Obstacle3D.SpinningLog(x = 0f, y = -14f, z = 1350f, length = 280f, rotSpeed = -180f))

                // Speed Boost Pads
                obstacles.add(Obstacle3D.SpeedBoostPad(x = 0f, y = 0f, z = 1550f))

                // Giant Rotating Hammer Pair
                obstacles.add(Obstacle3D.RotatingHammer(x = -70f, y = 0f, z = 1750f, armLength = 95f, rotSpeedRad = 3.2f))
                obstacles.add(Obstacle3D.RotatingHammer(x = 70f, y = 0f, z = 1900f, armLength = 95f, rotSpeedRad = -3.2f))

                // Finish Line Arch
                obstacles.add(Obstacle3D.FinishLineArch(x = 0f, y = 0f, z = mapType.trackLength))
            }

            StumbleMapType.LASER_DASH -> {
                // Tilting Seesaw Bridge 1
                obstacles.add(Obstacle3D.TiltingSeesaw(x = 0f, y = -10f, z = 400f, width = 260f, length = 200f))

                // Laser Sweep 1
                obstacles.add(Obstacle3D.LaserSweep(x = 0f, y = -8f, z = 700f, width = 260f, rotSpeedRad = 2.2f))

                // Tilting Seesaw Bridge 2
                obstacles.add(Obstacle3D.TiltingSeesaw(x = 0f, y = -10f, z = 1050f, width = 260f, length = 200f))

                // Dual Laser Sweeps
                obstacles.add(Obstacle3D.LaserSweep(x = -60f, y = -8f, z = 1350f, width = 180f, rotSpeedRad = -2.5f))
                obstacles.add(Obstacle3D.LaserSweep(x = 60f, y = -8f, z = 1550f, width = 180f, rotSpeedRad = 2.5f))

                // Bouncy Bumpers on final stretch
                obstacles.add(Obstacle3D.BouncyBumper(x = -55f, y = 0f, z = 1750f, radius = 35f))
                obstacles.add(Obstacle3D.BouncyBumper(x = 55f, y = 0f, z = 1750f, radius = 35f))

                // Finish Line Arch
                obstacles.add(Obstacle3D.FinishLineArch(x = 0f, y = 0f, z = mapType.trackLength))
            }

            StumbleMapType.BLOCK_DROP -> {
                // Grid of 15x7 Hexagonal Tiles that fall when stepped on
                val rows = 15
                val cols = 7
                val tileSize = 52f
                val spacingX = 48f
                val spacingZ = 48f
                val startX = -((cols - 1) * spacingX) / 2f
                val startZ = -50f

                for (r in 0 until rows) {
                    for (c in 0 until cols) {
                        val tileX = startX + c * spacingX + (if (r % 2 == 1) spacingX * 0.5f else 0f)
                        val tileZ = startZ + r * spacingZ
                        obstacles.add(
                            Obstacle3D.FallingHexTile(
                                x = tileX,
                                y = 0f,
                                z = tileZ,
                                size = tileSize,
                                initialY = 0f
                            )
                        )
                    }
                }
            }

            StumbleMapType.CROWN_MOUNTAIN -> {
                // Rolling Boulders rolling down the hill
                obstacles.add(Obstacle3D.RollingBoulder(x = -60f, y = -20f, z = 1800f, startZ = 2000f, endZ = 300f, speedZ = 220f))
                obstacles.add(Obstacle3D.RollingBoulder(x = 60f, y = -20f, z = 1500f, startZ = 2000f, endZ = 300f, speedZ = 200f))
                obstacles.add(Obstacle3D.RollingBoulder(x = 0f, y = -20f, z = 1200f, startZ = 2000f, endZ = 300f, speedZ = 240f))

                // Spinning Logs
                obstacles.add(Obstacle3D.SpinningLog(x = 0f, y = -14f, z = 600f, length = 260f, rotSpeed = 170f))
                obstacles.add(Obstacle3D.SpinningLog(x = 0f, y = -14f, z = 1100f, length = 260f, rotSpeed = -170f))

                // Bouncy Bumpers
                obstacles.add(Obstacle3D.BouncyBumper(x = -80f, y = 0f, z = 1450f, radius = 35f))
                obstacles.add(Obstacle3D.BouncyBumper(x = 80f, y = 0f, z = 1450f, radius = 35f))

                // Boost Pad before summit
                obstacles.add(Obstacle3D.SpeedBoostPad(x = 0f, y = 0f, z = 1850f))

                // Finish Line Arch & Floating Crown
                obstacles.add(Obstacle3D.FinishLineArch(x = 0f, y = 0f, z = mapType.trackLength))
                obstacles.add(Obstacle3D.FloatingCrown(x = 0f, y = -30f, z = mapType.trackLength + 30f, baseFloatingY = -30f))
            }
        }
    }

    fun update(dt: Float, moveInputX: Float, moveInputY: Float) {
        matchTime += dt

        // 1. Countdown Logic
        if (!isMatchStarted) {
            val prevCount = countdownSeconds.toInt()
            countdownSeconds -= dt
            val newCount = countdownSeconds.toInt()
            if (newCount in 1..3 && newCount != prevCount) {
                soundManager.playCountdownBeep(isGo = false)
            }
            if (countdownSeconds <= 0f) {
                isMatchStarted = true
                soundManager.playCountdownBeep(isGo = true)
                soundManager.startBackgroundMusic()
            }
            return
        }

        if (isRoundOver) return

        // 2. Update 3D Obstacles
        for (obs in obstacles) {
            when (obs) {
                is Obstacle3D.RotatingHammer -> {
                    obs.currentAngleRad += obs.rotSpeedRad * dt
                }
                is Obstacle3D.SpinningLog -> {
                    obs.rotationDeg += obs.rotSpeed * dt
                }
                is Obstacle3D.BouncyBumper -> {
                    if (obs.bouncePulse > 0f) {
                        obs.bouncePulse = (obs.bouncePulse - dt * 4f).coerceAtLeast(0f)
                    }
                }
                is Obstacle3D.RollingBoulder -> {
                    obs.z -= obs.speedZ * dt
                    obs.rotX += obs.speedZ * dt * 0.8f
                    if (obs.z < obs.endZ) {
                        obs.z = obs.startZ
                        obs.x = (random.nextFloat() - 0.5f) * 160f
                    }
                }
                is Obstacle3D.TiltingSeesaw -> {
                    // Tilt interpolation
                    obs.tiltDeg += (obs.tiltTargetDeg - obs.tiltDeg) * (dt * 3.5f)
                }
                is Obstacle3D.LaserSweep -> {
                    obs.currentAngleRad += obs.rotSpeedRad * dt
                }
                is Obstacle3D.FallingHexTile -> {
                    if (obs.stepTimer > 0f && !obs.isDropped) {
                        obs.stepTimer += dt
                        obs.isShaking = true
                        if (obs.stepTimer >= 0.65f) {
                            obs.isDropped = true
                        }
                    }
                    if (obs.isDropped) {
                        obs.y += 350f * dt // Fall into lava
                    }
                }
                is Obstacle3D.FloatingCrown -> {
                    obs.rotY += 90f * dt
                    obs.y = obs.baseFloatingY + sin((matchTime * 3f).toDouble()).toFloat() * 10f
                }
                else -> {}
            }
        }

        // 3. Update Players Physics & AI
        val alivePlayers = players.filter { !it.isEliminated }

        for (player in alivePlayers) {
            // Respawn timer
            if (player.respawnTimer > 0f) {
                player.respawnTimer -= dt
                continue
            }

            // Stumble timer
            if (player.isStumbled) {
                player.stumbleTimer -= dt
                player.starsRot += 280f * dt
                if (player.stumbleTimer <= 0f) {
                    player.isStumbled = false
                }
            }

            // Dive timer
            if (player.isDiving) {
                player.diveTimer -= dt
                if (player.diveTimer <= 0f) {
                    player.isDiving = false
                }
            }

            // Slap timer
            if (player.isSlapping) {
                player.slapTimer -= dt
                if (player.slapTimer <= 0f) {
                    player.isSlapping = false
                }
            }

            // Emote timer
            if (player.emoteTimer > 0f) {
                player.emoteTimer -= dt
                if (player.emoteTimer <= 0f) {
                    player.emoteText = null
                }
            }

            // Controls / AI Input
            var inputX = 0f
            var inputZ = 0f

            if (player.isLocal) {
                if (!player.isStumbled && !player.isQualified) {
                    inputX = moveInputX
                    inputZ = -moveInputY // Virtual joystick up is forward (+Z)
                }
            } else {
                // BOT AI BEHAVIOR
                if (!player.isStumbled && !player.isQualified) {
                    // Target forward movement (+Z)
                    inputZ = 1.0f

                    // AI Pathing & obstacle avoidance
                    if (activeMap == StumbleMapType.BLOCK_DROP) {
                        // In Block Drop, move towards active unfallen tiles
                        val nearestStableTile = obstacles.filterIsInstance<Obstacle3D.FallingHexTile>()
                            .filter { !it.isDropped && it.stepTimer < 0.3f }
                            .minByOrNull {
                                val dx = it.x - player.x
                                val dz = it.z - player.z
                                dx * dx + dz * dz
                            }
                        if (nearestStableTile != null) {
                            val dx = nearestStableTile.x - player.x
                            val dz = nearestStableTile.z - player.z
                            val dist = sqrt(dx * dx + dz * dz)
                            if (dist > 15f) {
                                inputX = (dx / dist).coerceIn(-1f, 1f)
                                inputZ = (dz / dist).coerceIn(-1f, 1f)
                            }
                        }
                    } else {
                        // General Race AI: steer slightly to avoid edges & obstacles
                        val trackHalfW = 120f
                        if (player.x > trackHalfW) inputX = -0.8f
                        else if (player.x < -trackHalfW) inputX = 0.8f
                        else {
                            // Small random wandering
                            if (random.nextFloat() < 0.05f) {
                                player.aiTargetX = (random.nextFloat() - 0.5f) * 160f
                            }
                            inputX = ((player.aiTargetX - player.x) * 0.02f).coerceIn(-0.6f, 0.6f)
                        }

                        // Bot jumping logic (jump over lasers / logs)
                        player.aiJumpCooldown -= dt
                        if (player.aiJumpCooldown <= 0f && player.isGrounded) {
                            val nearbyObstacle = obstacles.any {
                                val dz = it.z - player.z
                                val dx = kotlin.math.abs(it.x - player.x)
                                (it is Obstacle3D.SpinningLog || it is Obstacle3D.LaserSweep) && dz in 20f..80f && dx < 120f
                            }
                            if (nearbyObstacle || random.nextFloat() < 0.03f) {
                                player.vy = -180f
                                player.isGrounded = false
                                player.aiJumpCooldown = 1.2f + random.nextFloat() * 1.5f
                            }
                        }
                    }
                }
            }

            // Normalize input
            val inputLen = sqrt(inputX * inputX + inputZ * inputZ)
            if (inputLen > 0.001f) {
                inputX /= inputLen
                inputZ /= inputLen
            }

            val baseSpeed = (if (player.isLocal) 230f else 200f * player.aiSpeedMult) * (if (player.isDiving) 1.6f else 1.0f)

            if (!player.isStumbled && !player.isQualified) {
                player.vx = inputX * baseSpeed
                player.vz = inputZ * baseSpeed

                if (inputLen > 0.1f) {
                    player.facingAngle = atan2(inputX, inputZ)
                    player.runCycle += dt * 16f
                }
            } else {
                // Apply friction if stumbled or qualified
                player.vx *= 0.88f
                player.vz *= 0.88f
            }

            // Gravity & Vertical Physics
            val gravity = 550f
            player.vy += gravity * dt

            player.x += player.vx * dt
            player.y += player.vy * dt
            player.z += player.vz * dt

            // Ground Floor Collision
            val groundY = 0f
            if (player.y >= groundY) {
                // Check if on track floor
                var hasFloor = false

                if (activeMap == StumbleMapType.BLOCK_DROP) {
                    // Check falling tiles
                    val standingTile = obstacles.filterIsInstance<Obstacle3D.FallingHexTile>()
                        .find {
                            !it.isDropped &&
                            kotlin.math.abs(it.x - player.x) < it.size * 0.8f &&
                            kotlin.math.abs(it.z - player.z) < it.size * 0.8f
                        }

                    if (standingTile != null) {
                        hasFloor = true
                        player.y = standingTile.y
                        player.vy = 0f
                        player.isGrounded = true
                        if (standingTile.stepTimer == 0f) {
                            standingTile.stepTimer = 0.01f // Trigger tile shake
                        }
                    }
                } else {
                    // Standard Track Floor Bounds
                    val trackHalfW = 150f
                    if (player.x in -trackHalfW..trackHalfW && player.z >= -200f && player.z <= activeMap.trackLength + 100f) {
                        hasFloor = true
                        player.y = groundY
                        player.vy = 0f
                        player.isGrounded = true
                    }
                }

                // If no floor under player -> Falling into Abyss/Lava!
                if (!hasFloor && player.y > 60f) {
                    // Splash particles
                    spawnSplash(player.x, player.y, player.z, if (activeMap == StumbleMapType.LAVA_RUSH) Color(0xFFFF3D00) else NeonCyan)

                    if (activeMap.isSurvival) {
                        // Elimination in survival mode!
                        player.isEliminated = true
                        if (player.isLocal) {
                            soundManager.playEliminatedSound()
                            onPlayerEliminated()
                        }
                    } else {
                        // Respawn at checkpoint in race mode
                        player.x = 0f
                        player.y = -30f
                        player.z = player.checkpointZ.coerceAtLeast(20f)
                        player.vx = 0f
                        player.vy = 0f
                        player.vz = 0f
                        player.respawnTimer = 0.8f
                        player.isStumbled = true
                        player.stumbleTimer = 0.5f
                        if (player.isLocal) {
                            soundManager.playBonkSound()
                        }
                    }
                }
            }

            // Checkpoints in race maps
            if (player.z > player.checkpointZ + 400f && player.y <= 10f) {
                player.checkpointZ = player.z
                if (player.isLocal) {
                    soundManager.playCheckpointSound()
                }
            }

            // 4. OBSTACLE COLLISIONS
            for (obs in obstacles) {
                when (obs) {
                    is Obstacle3D.RotatingHammer -> {
                        val armEndX = obs.x + cos(obs.currentAngleRad) * obs.armLength
                        val armEndZ = obs.z + sin(obs.currentAngleRad) * obs.armLength
                        val dx = armEndX - player.x
                        val dz = armEndZ - player.z
                        val dist = sqrt(dx * dx + dz * dz)

                        if (dist < obs.hammerRadius + 22f && kotlin.math.abs(player.y) < 60f) {
                            // Bonk hammer hit!
                            val knockDirX = -sin(obs.currentAngleRad)
                            val knockDirZ = cos(obs.currentAngleRad)
                            player.vx = knockDirX * 380f
                            player.vz = knockDirZ * 380f
                            player.vy = -160f
                            player.isStumbled = true
                            player.stumbleTimer = 1.0f

                            if (player.isLocal) {
                                soundManager.playBonkSound()
                            }
                            spawnHitStars(player.x, player.y, player.z)
                        }
                    }

                    is Obstacle3D.SpinningLog -> {
                        val dz = kotlin.math.abs(obs.z - player.z)
                        val dx = kotlin.math.abs(obs.x - player.x)
                        if (dz < obs.radius + 18f && dx < obs.length / 2f && kotlin.math.abs(player.y - obs.y) < 35f) {
                            player.vz -= 300f
                            player.vy = -140f
                            player.isStumbled = true
                            player.stumbleTimer = 0.8f
                            if (player.isLocal) soundManager.playBonkSound()
                            spawnHitStars(player.x, player.y, player.z)
                        }
                    }

                    is Obstacle3D.BouncyBumper -> {
                        val dx = player.x - obs.x
                        val dz = player.z - obs.z
                        val dist = sqrt(dx * dx + dz * dz)
                        if (dist < obs.radius + 22f && kotlin.math.abs(player.y) < 40f) {
                            val pushX = if (dist > 0.001f) dx / dist else 1f
                            val pushZ = if (dist > 0.001f) dz / dist else 1f
                            player.vx = pushX * 420f
                            player.vz = pushZ * 420f
                            player.vy = -200f
                            player.isGrounded = false
                            obs.bouncePulse = 1.0f
                            if (player.isLocal) soundManager.playBumperSound()
                            spawnHitStars(obs.x, obs.y, obs.z)
                        }
                    }

                    is Obstacle3D.RollingBoulder -> {
                        val dx = player.x - obs.x
                        val dz = player.z - obs.z
                        val dist = sqrt(dx * dx + dz * dz)
                        if (dist < obs.radius + 24f && kotlin.math.abs(player.y) < 50f) {
                            player.vz = -obs.speedZ * 1.5f
                            player.vx = (if (dx > 0) 1f else -1f) * 200f
                            player.vy = -150f
                            player.isStumbled = true
                            player.stumbleTimer = 1.2f
                            if (player.isLocal) soundManager.playBonkSound()
                            spawnHitStars(player.x, player.y, player.z)
                        }
                    }

                    is Obstacle3D.LaserSweep -> {
                        val halfW = obs.width / 2f
                        val lx = obs.x + cos(obs.currentAngleRad) * halfW
                        val lz = obs.z + sin(obs.currentAngleRad) * halfW
                        val dist = distToSegment(player.x, player.z, obs.x - cos(obs.currentAngleRad) * halfW, obs.z - sin(obs.currentAngleRad) * halfW, lx, lz)

                        if (dist < 20f && player.y > -25f) {
                            player.vz -= 250f
                            player.vy = -180f
                            player.isStumbled = true
                            player.stumbleTimer = 0.9f
                            if (player.isLocal) soundManager.playBonkSound()
                            spawnHitStars(player.x, player.y, player.z)
                        }
                    }

                    is Obstacle3D.SpeedBoostPad -> {
                        val dx = kotlin.math.abs(player.x - obs.x)
                        val dz = kotlin.math.abs(player.z - obs.z)
                        if (dx < obs.width / 2f && dz < obs.length / 2f && player.isGrounded) {
                            player.vz = obs.boostPower * 2.5f
                            spawnSpeedTrail(player.x, player.y, player.z)
                        }
                    }

                    is Obstacle3D.FinishLineArch -> {
                        if (player.z >= obs.z && !player.isQualified && !player.isEliminated) {
                            player.isQualified = true
                            qualifiedCount++
                            player.qualifiedOrder = qualifiedCount

                            if (player.isLocal) {
                                soundManager.playQualifiedSound()
                                onPlayerQualified(qualifiedCount)
                            }
                            spawnConfetti(player.x, player.y - 40f, player.z)
                        }
                    }

                    is Obstacle3D.FloatingCrown -> {
                        if (!obs.isClaimed && kotlin.math.abs(player.x - obs.x) < 40f && kotlin.math.abs(player.z - obs.z) < 40f) {
                            obs.isClaimed = true
                            player.isQualified = true
                            qualifiedCount++
                            player.qualifiedOrder = 1

                            if (player.isLocal) {
                                soundManager.playVictorySound()
                                onPlayerQualified(1)
                            }
                            spawnConfetti(obs.x, obs.y, obs.z)
                        }
                    }

                    else -> {}
                }
            }
        }

        // 5. CHECK SURVIVAL MODE WINNER / QUALIFIED
        if (activeMap.isSurvival) {
            val remaining = players.filter { !it.isEliminated }
            if (remaining.size <= totalToQualify) {
                remaining.forEach { it.isQualified = true }
                finishRound()
            }
        } else {
            // Race Mode: check if all qualification slots filled
            if (qualifiedCount >= totalToQualify) {
                finishRound()
            }
        }

        // 6. Camera Smooth Follow (Follows local player or spectates 1st place)
        val targetPlayer = localPlayer ?: players.firstOrNull { !it.isEliminated }
        if (targetPlayer != null) {
            val targetCamX = targetPlayer.x
            val targetCamY = targetPlayer.y - 180f
            val targetCamZ = targetPlayer.z - 260f

            camera.x += (targetCamX - camera.x) * (dt * 8f)
            camera.y += (targetCamY - camera.y) * (dt * 6f)
            camera.z += (targetCamZ - camera.z) * (dt * 8f)
        }

        // 7. Update Particles
        val particleIter = particles.iterator()
        while (particleIter.hasNext()) {
            val p = particleIter.next()
            p.life -= dt
            p.x += p.vx * dt
            p.y += p.vy * dt
            p.z += p.vz * dt
            if (p.isConfetti) {
                p.vy += 60f * dt // Gentle gravity
            }
            if (p.life <= 0f) {
                particleIter.remove()
            }
        }
    }

    private fun finishRound() {
        isRoundOver = true
        val qualified = players.filter { it.isQualified }
        val eliminated = players.filter { !it.isQualified }
        onRoundCompleted(qualified, eliminated)
    }

    // Player Actions (Jump, Dive, Slap, Emote)
    fun performJump() {
        val p = localPlayer ?: return
        if (p.isGrounded && !p.isStumbled) {
            p.vy = -260f
            p.isGrounded = false
            soundManager.playJumpSound()
            spawnDustPuff(p.x, p.y, p.z)
        }
    }

    fun performDive() {
        val p = localPlayer ?: return
        if (!p.isDiving && !p.isStumbled) {
            p.isDiving = true
            p.diveTimer = 0.5f
            p.vz += 260f
            p.vy = -120f
            soundManager.playDiveSound()
            spawnSpeedTrail(p.x, p.y, p.z)
        }
    }

    fun performSlap() {
        val p = localPlayer ?: return
        if (!p.isSlapping && !p.isStumbled) {
            p.isSlapping = true
            p.slapTimer = 0.35f
            soundManager.playSlapSound()

            // Push nearby opponents
            val nearby = players.filter { it.id != p.id && !it.isEliminated && kotlin.math.abs(it.x - p.x) < 45f && kotlin.math.abs(it.z - p.z) < 45f }
            for (bot in nearby) {
                val dx = bot.x - p.x
                val dz = bot.z - p.z
                bot.vx += (if (dx >= 0) 1f else -1f) * 220f
                bot.vz += (if (dz >= 0) 1f else -1f) * 220f
                bot.isStumbled = true
                bot.stumbleTimer = 0.7f
                spawnHitStars(bot.x, bot.y, bot.z)
            }
        }
    }

    fun sendEmote(emoji: String) {
        val p = localPlayer ?: return
        p.emoteText = emoji
        p.emoteTimer = 2.5f
    }

    // Particle Spawners
    private fun spawnHitStars(x: Float, y: Float, z: Float) {
        for (i in 0..5) {
            particles.add(
                StumbleParticle(
                    x = x,
                    y = y,
                    z = z,
                    vx = (random.nextFloat() - 0.5f) * 120f,
                    vy = -random.nextFloat() * 140f,
                    vz = (random.nextFloat() - 0.5f) * 120f,
                    color = YellowLaser,
                    size = 7f,
                    life = 0.4f,
                    maxLife = 0.4f
                )
            )
        }
    }

    private fun spawnDustPuff(x: Float, y: Float, z: Float) {
        for (i in 0..4) {
            particles.add(
                StumbleParticle(
                    x = x,
                    y = y,
                    z = z,
                    vx = (random.nextFloat() - 0.5f) * 80f,
                    vy = -random.nextFloat() * 40f,
                    vz = (random.nextFloat() - 0.5f) * 80f,
                    color = Color.White.copy(alpha = 0.6f),
                    size = 8f,
                    life = 0.3f,
                    maxLife = 0.3f
                )
            )
        }
    }

    private fun spawnSpeedTrail(x: Float, y: Float, z: Float) {
        for (i in 0..3) {
            particles.add(
                StumbleParticle(
                    x = x + (random.nextFloat() - 0.5f) * 20f,
                    y = y,
                    z = z - 20f,
                    vx = (random.nextFloat() - 0.5f) * 30f,
                    vy = 0f,
                    vz = -80f,
                    color = NeonCyan,
                    size = 6f,
                    life = 0.25f,
                    maxLife = 0.25f
                )
            )
        }
    }

    private fun spawnSplash(x: Float, y: Float, z: Float, color: Color) {
        for (i in 0..12) {
            particles.add(
                StumbleParticle(
                    x = x,
                    y = y,
                    z = z,
                    vx = (random.nextFloat() - 0.5f) * 160f,
                    vy = -random.nextFloat() * 220f,
                    vz = (random.nextFloat() - 0.5f) * 160f,
                    color = color,
                    size = 9f,
                    life = 0.6f,
                    maxLife = 0.6f
                )
            )
        }
    }

    private fun spawnConfetti(x: Float, y: Float, z: Float) {
        val confettiColors = listOf(YellowLaser, NeonCyan, Color(0xFFFF1744), Color(0xFF00E676), Color(0xFFE040FB))
        for (i in 0..40) {
            particles.add(
                StumbleParticle(
                    x = x,
                    y = y,
                    z = z,
                    vx = (random.nextFloat() - 0.5f) * 240f,
                    vy = -random.nextFloat() * 320f - 100f,
                    vz = (random.nextFloat() - 0.5f) * 240f,
                    color = confettiColors[random.nextInt(confettiColors.size)],
                    size = 10f,
                    life = 1.8f,
                    maxLife = 1.8f,
                    isConfetti = true
                )
            )
        }
    }

    private fun distToSegment(px: Float, pz: Float, x1: Float, z1: Float, x2: Float, z2: Float): Float {
        val l2 = (x2 - x1) * (x2 - x1) + (z2 - z1) * (z2 - z1)
        if (l2 == 0f) return sqrt((px - x1) * (px - x1) + (pz - z1) * (pz - z1))
        val t = (((px - x1) * (x2 - x1) + (pz - z1) * (z2 - z1)) / l2).coerceIn(0f, 1f)
        val projX = x1 + t * (x2 - x1)
        val projZ = z1 + t * (z2 - z1)
        return sqrt((px - projX) * (px - projX) + (pz - projZ) * (pz - projZ))
    }
}
