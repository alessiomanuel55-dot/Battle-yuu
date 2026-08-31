package com.example.game

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.ui.theme.DarkGameBg
import java.util.Random

@Composable
fun TimoteoGameView() {
    val soundManager = remember { SoundManager() }
    DisposableEffect(Unit) {
        onDispose {
            soundManager.release()
        }
    }

    // Persisted Player Stats
    var crownsCount by remember { mutableIntStateOf(3) }
    var trophiesCount by remember { mutableIntStateOf(340) }
    var gemsCount by remember { mutableIntStateOf(750) }
    var playerXP by remember { mutableIntStateOf(150) } // New state for Battle Pass XP
    val playerLevel = (playerXP / 100) + 1 // 100 XP per level
    var selectedSkin by remember { mutableStateOf(StumbleSkin.NANO_BANANA) }
    var isMuted by remember { mutableStateOf(false) }

    // Screen State
    var screenState by remember { mutableStateOf(GameScreenState.LOBBY) }

    // Tournament Progression State
    var currentTournamentRound by remember { mutableStateOf(TournamentRound.ROUND_1) }
    var currentMap by remember { mutableStateOf(StumbleMapType.LAVA_RUSH) }
    var qualifiedPlayersPool by remember { mutableStateOf<List<StumblePlayer>>(emptyList()) }
    var eliminatedPlayersPool by remember { mutableStateOf<List<StumblePlayer>>(emptyList()) }
    var isPracticeMode by remember { mutableStateOf(false) }

    // Joystick Virtual Input
    var moveInputX by remember { mutableFloatStateOf(0f) }
    var moveInputY by remember { mutableFloatStateOf(0f) }

    // Render Trigger
    var renderFrame by remember { mutableIntStateOf(0) }

    // Stumble Game Engine
    val gameEngine = remember {
        StumbleGameEngine(
            soundManager = soundManager,
            onPlayerQualified = { rank ->
                // Local player qualified
            },
            onPlayerEliminated = {
                // Local player eliminated
            },
            onRoundCompleted = { qualified, eliminated ->
                qualifiedPlayersPool = qualified
                eliminatedPlayersPool = eliminated
                val localIsQualified = qualified.any { it.isLocal }

                if (isPracticeMode) {
                    playerXP += 10
                    if (localIsQualified) {
                        screenState = GameScreenState.VICTORY_ROYALE
                    } else {
                        screenState = GameScreenState.ELIMINATED_GAME_OVER
                    }
                } else {
                    if (currentTournamentRound == TournamentRound.FINAL_ROUND) {
                        if (localIsQualified) {
                            crownsCount++
                            trophiesCount += 100
                            gemsCount += 250
                            playerXP += 50
                            screenState = GameScreenState.VICTORY_ROYALE
                        } else {
                            playerXP += 20
                            screenState = GameScreenState.ELIMINATED_GAME_OVER
                        }
                    } else {
                        if (localIsQualified) {
                            playerXP += 20
                        } else {
                            playerXP += 10
                        }
                        screenState = GameScreenState.ROUND_ELIMINATION_CEREMONY
                    }
                }
            }
        )
    }

    // Helper functions to advance tournament
    fun launchRound(round: TournamentRound, map: StumbleMapType, existingQualified: List<StumblePlayer>? = null) {
        currentTournamentRound = round
        currentMap = map
        gameEngine.startRound(
            round = round,
            mapType = map,
            selectedSkin = selectedSkin,
            existingQualifiedPlayers = existingQualified
        )
        screenState = GameScreenState.ROUND_INTRO
    }

    fun startFullTournament() {
        isPracticeMode = false
        val mapsRound1 = listOf(StumbleMapType.LAVA_RUSH, StumbleMapType.LASER_DASH)
        val selectedMap = mapsRound1[Random().nextInt(mapsRound1.size)]
        launchRound(TournamentRound.ROUND_1, selectedMap)
    }

    // 60 FPS Continuous Game Loop
    // Load all Skin Bitmaps once
    val context = LocalContext.current
    val skinBitmaps = remember {
        val map = mutableMapOf<Int, ImageBitmap>()
        StumbleSkin.entries.forEach { skin ->
            skin.imageRes?.let { resId ->
                try {
                    val bmp = android.graphics.BitmapFactory.decodeResource(context.resources, resId)
                    if (bmp != null) {
                        map[resId] = bmp.asImageBitmap()
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
        map
    }

    LaunchedEffect(screenState) {
        if (screenState == GameScreenState.IN_GAME) {
            var lastTimeNanos = 0L
            while (true) {
                withFrameNanos { nowNanos ->
                    if (lastTimeNanos != 0L) {
                        val dt = ((nowNanos - lastTimeNanos) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
                        gameEngine.update(dt, moveInputX, moveInputY)
                        renderFrame++ // Force recompose
                    }
                    lastTimeNanos = nowNanos
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkGameBg)
    ) {
        when (screenState) {
            GameScreenState.LOBBY -> {
                StumbleLobbyView(
                    crownsCount = crownsCount,
                    trophiesCount = trophiesCount,
                    gemsCount = gemsCount,
                    playerXP = playerXP,
                    playerLevel = playerLevel,
                    currentSkin = selectedSkin,
                    isMuted = isMuted,
                    onToggleMute = {
                        isMuted = !isMuted
                        soundManager.isMuted = isMuted
                    },
                    onStartTournament = {
                        startFullTournament()
                    },
                    onOpenMapSelect = {
                        screenState = GameScreenState.MAP_SELECT
                    },
                    onOpenWardrobe = {
                        screenState = GameScreenState.SKIN_WARDROBE
                    },
                    onOpenBattlePass = {
                        screenState = GameScreenState.BATTLE_PASS
                    },
                    onOpenStore = {
                        screenState = GameScreenState.STORE
                    }
                )
            }

            GameScreenState.STORE -> {
                StumbleStoreView(
                    gemsCount = gemsCount,
                    onBuyGems = { purchasedGems ->
                        gemsCount += purchasedGems
                    },
                    onClose = { screenState = GameScreenState.LOBBY }
                )
            }

            GameScreenState.BATTLE_PASS -> {
                StumbleBattlePassView(
                    playerXP = playerXP,
                    playerLevel = playerLevel,
                    onClose = { screenState = GameScreenState.LOBBY }
                )
            }

            GameScreenState.SKIN_WARDROBE -> {
                StumbleWardrobeView(
                    currentSkin = selectedSkin,
                    playerLevel = playerLevel,
                    onSelectSkin = { skin ->
                        selectedSkin = skin
                    },
                    onClose = {
                        screenState = GameScreenState.LOBBY
                    }
                )
            }

            GameScreenState.MAP_SELECT -> {
                StumbleMapSelectView(
                    onSelectMap = { map ->
                        isPracticeMode = true
                        launchRound(TournamentRound.ROUND_1, map)
                    },
                    onClose = {
                        screenState = GameScreenState.LOBBY
                    }
                )
            }

            GameScreenState.ROUND_INTRO -> {
                StumbleRoundIntroScreen(
                    round = currentTournamentRound,
                    mapType = currentMap,
                    onStart = {
                        screenState = GameScreenState.IN_GAME
                    }
                )
            }

            GameScreenState.IN_GAME -> {
                val currentFrame = renderFrame // Read state to trigger recomposition of the HUD and Canvas

                val localP = gameEngine.localPlayer
                val isLocalQualified = localP?.isQualified == true
                val isLocalEliminated = localP?.isEliminated == true
                val isSpectating = gameEngine.isSpectating || isLocalQualified || isLocalEliminated

                val progressFrac = if (localP != null && currentMap.trackLength > 0f) {
                    (localP.z / currentMap.trackLength).coerceIn(0f, 1f)
                } else 0f

                // 3D Canvas with 360° Touch Drag Gesture Controls
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(Unit) {
                            detectDragGestures { change, dragAmount ->
                                change.consume()
                                gameEngine.camera.yawDeg += dragAmount.x * 0.45f
                                gameEngine.camera.pitchDeg = (gameEngine.camera.pitchDeg - dragAmount.y * 0.3f).coerceIn(5f, 75f)
                            }
                        }
                ) {
                    drawStumble3DWorld(
                        camera = gameEngine.camera,
                        mapType = currentMap,
                        players = gameEngine.players,
                        obstacles = gameEngine.obstacles,
                        particles = gameEngine.particles,
                        screenWidth = size.width,
                        screenHeight = size.height,
                        trackLength = currentMap.trackLength,
                        matchTime = gameEngine.matchTime,
                        skinBitmaps = skinBitmaps
                    )
                }

                // In-Game Top HUD
                StumbleGameHUD(
                    mapType = currentMap,
                    round = currentTournamentRound,
                    qualifiedCount = gameEngine.qualifiedCount,
                    totalToQualify = gameEngine.totalToQualify,
                    localRank = (gameEngine.players.filter { !it.isEliminated }.sortedByDescending { it.z }.indexOfFirst { it.isLocal } + 1).coerceAtLeast(1),
                    isLocalQualified = isLocalQualified,
                    progressFrac = progressFrac,
                    onResetCamera = { gameEngine.camera.resetCamera() }
                )

                // 3-2-1 Countdown Overlay
                if (!gameEngine.isMatchStarted) {
                    StumbleCountdownOverlay(secondsRemaining = gameEngine.countdownSeconds)
                }

                if (isSpectating) {
                    // Spectator Camera Overlay
                    val spectatedPlayer = gameEngine.getActiveSpectatePlayer()
                    StumbleSpectatorOverlay(
                        spectatedPlayerName = spectatedPlayer?.name ?: "Jugador",
                        onNextPlayer = { gameEngine.spectateNextPlayer() },
                        onPrevPlayer = { gameEngine.spectatePrevPlayer() },
                        onResetCamera = { gameEngine.camera.resetCamera() },
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 20.dp)
                    )
                } else {
                    // Active Play Controls (Bottom Left & Right)
                    StumbleVirtualJoystick(
                        onMove = { x, y ->
                            moveInputX = x
                            moveInputY = y
                        },
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(start = 24.dp, bottom = 28.dp)
                    )

                    StumbleActionButtons(
                        onJump = { gameEngine.performJump() },
                        onDive = { gameEngine.performDive() },
                        onSlap = { gameEngine.performSlap() },
                        onEmote = { em -> gameEngine.sendEmote(em) },
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(end = 20.dp, bottom = 28.dp)
                    )
                }
            }

            GameScreenState.ROUND_ELIMINATION_CEREMONY -> {
                val isLocalQual = qualifiedPlayersPool.any { it.isLocal }
                StumbleEliminationScreen(
                    qualifiedPlayers = qualifiedPlayersPool,
                    eliminatedPlayers = eliminatedPlayersPool,
                    isLocalQualified = isLocalQual,
                    isFinalRound = currentTournamentRound == TournamentRound.ROUND_2,
                    onNextRound = {
                        if (currentTournamentRound == TournamentRound.ROUND_1) {
                            // Round 2 (16 -> 8)
                            val nextMap = StumbleMapType.LASER_DASH
                            launchRound(TournamentRound.ROUND_2, nextMap, qualifiedPlayersPool)
                        } else if (currentTournamentRound == TournamentRound.ROUND_2) {
                            // Final Round (8 -> 1)
                            val finalMap = listOf(StumbleMapType.BLOCK_DROP, StumbleMapType.CROWN_MOUNTAIN)[Random().nextInt(2)]
                            launchRound(TournamentRound.FINAL_ROUND, finalMap, qualifiedPlayersPool)
                        }
                    },
                    onLobby = {
                        screenState = GameScreenState.LOBBY
                    }
                )
            }

            GameScreenState.VICTORY_ROYALE -> {
                StumbleVictoryRoyaleScreen(
                    winnerSkin = selectedSkin,
                    trophiesWon = 100,
                    gemsWon = 250,
                    onClaimAndExit = {
                        screenState = GameScreenState.LOBBY
                    }
                )
            }

            GameScreenState.ELIMINATED_GAME_OVER -> {
                StumbleEliminationScreen(
                    qualifiedPlayers = qualifiedPlayersPool,
                    eliminatedPlayers = eliminatedPlayersPool,
                    isLocalQualified = false,
                    isFinalRound = false,
                    onNextRound = {},
                    onLobby = {
                        screenState = GameScreenState.LOBBY
                    }
                )
            }

            else -> {}
        }
    }
}
