package com.blockblastmaster.game

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.blockblastmaster.game.audio.SoundEngine
import com.blockblastmaster.game.engine.BlockColor
import com.blockblastmaster.game.engine.GRID_SIZE
import com.blockblastmaster.game.engine.GameEngine
import com.blockblastmaster.game.engine.PlacementPreview
import com.blockblastmaster.game.engine.TrayPiece
import com.blockblastmaster.game.storage.GameStorage
import com.blockblastmaster.game.storage.SavedGameSession
import com.blockblastmaster.game.ui.components.BlockTile
import com.blockblastmaster.game.ui.components.BlockTray
import com.blockblastmaster.game.ui.components.FloatingScoreEvent
import com.blockblastmaster.game.ui.components.GameBoard
import com.blockblastmaster.game.ui.components.GameOverModal
import com.blockblastmaster.game.ui.components.MainMenu
import com.blockblastmaster.game.ui.components.PauseModal
import com.blockblastmaster.game.ui.components.ScoreHeader
import com.blockblastmaster.game.ui.components.SplashScreen
import com.blockblastmaster.game.ui.theme.BlockBlastMasterTheme
import com.blockblastmaster.game.ui.theme.GamePalette
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private enum class ScreenState {
    SPLASH,
    MENU,
    PLAYING,
    PAUSED,
    GAME_OVER
}

private data class ActiveDrag(
    val piece: TrayPiece,
    val slotIndex: Int,
    val pointerRootOffset: Offset
)

class MainActivity : ComponentActivity() {
    private lateinit var storage: GameStorage
    private lateinit var soundEngine: SoundEngine

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        storage = GameStorage(applicationContext)
        soundEngine = SoundEngine().apply {
            soundEnabled = storage.loadSoundEnabled()
            musicEnabled = storage.loadMusicEnabled()
        }

        setContent {
            BlockBlastMasterTheme {
                BlockBlastMasterApp(storage = storage, soundEngine = soundEngine)
            }
        }
    }

    override fun onDestroy() {
        soundEngine.release()
        super.onDestroy()
    }
}

@Composable
private fun BlockBlastMasterApp(
    storage: GameStorage,
    soundEngine: SoundEngine
) {
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val touchLiftPx = with(density) { (-72).dp.toPx() }
    val dragCellGapPx = with(density) { 4.dp.toPx() }

    var screen by remember { mutableStateOf(ScreenState.SPLASH) }
    var board by remember { mutableStateOf(GameEngine.createEmptyBoard()) }
    var displayBoard by remember { mutableStateOf(GameEngine.createEmptyBoard()) }
    var tray by remember { mutableStateOf<List<TrayPiece?>>(GameEngine.generateTray()) }

    var score by remember { mutableIntStateOf(0) }
    var highScore by remember { mutableIntStateOf(storage.loadHighScore()) }
    var isNewBest by remember { mutableStateOf(false) }
    var combo by remember { mutableIntStateOf(0) }
    var bestCombo by remember { mutableIntStateOf(1) }
    var linesClearedTotal by remember { mutableIntStateOf(0) }

    var soundEnabled by remember { mutableStateOf(storage.loadSoundEnabled()) }
    var musicEnabled by remember { mutableStateOf(storage.loadMusicEnabled()) }
    var savedSession by remember { mutableStateOf(storage.loadSession()) }

    var activeDrag by remember { mutableStateOf<ActiveDrag?>(null) }
    var preview by remember { mutableStateOf<PlacementPreview?>(null) }
    var clearingRows by remember { mutableStateOf<Set<Int>>(emptySet()) }
    var clearingCols by remember { mutableStateOf<Set<Int>>(emptySet()) }
    var justPlacedKeys by remember { mutableStateOf<Set<String>>(emptySet()) }
    var floatingEvents by remember { mutableStateOf<List<FloatingScoreEvent>>(emptyList()) }
    var floatingCounter by remember { mutableLongStateOf(0L) }

    var gridCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }
    var clearAnimJob by remember { mutableStateOf<Job?>(null) }
    var placeAnimJob by remember { mutableStateOf<Job?>(null) }
    var gameOverJob by remember { mutableStateOf<Job?>(null) }

    // Pause/resume music with Android lifecycle and game screen
    DisposableEffect(lifecycleOwner, screen, musicEnabled) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> soundEngine.stopMusic()
                Lifecycle.Event.ON_RESUME -> {
                    if (screen == ScreenState.PLAYING && musicEnabled) {
                        soundEngine.startMusic()
                    }
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    LaunchedEffect(screen, musicEnabled) {
        if (screen == ScreenState.PLAYING && musicEnabled) {
            soundEngine.startMusic()
        } else {
            soundEngine.stopMusic()
        }
    }

    fun cancelJobs() {
        clearAnimJob?.cancel()
        placeAnimJob?.cancel()
        gameOverJob?.cancel()
    }

    fun toggleSound() {
        val next = !soundEnabled
        soundEnabled = next
        soundEngine.soundEnabled = next
        storage.saveSoundEnabled(next)
        if (next) soundEngine.playButtonClick()
    }

    fun toggleMusic() {
        val next = !musicEnabled
        musicEnabled = next
        soundEngine.musicEnabled = next
        storage.saveMusicEnabled(next)
        soundEngine.playButtonClick()
        if (next && screen == ScreenState.PLAYING) {
            soundEngine.startMusic()
        }
    }

    fun startFreshGame() {
        soundEngine.playButtonClick()
        cancelJobs()

        val freshBoard = GameEngine.createEmptyBoard()
        val freshTray = GameEngine.generateTray(freshBoard)

        board = freshBoard
        displayBoard = freshBoard
        tray = freshTray
        score = 0
        combo = 0
        bestCombo = 1
        linesClearedTotal = 0
        isNewBest = false
        clearingRows = emptySet()
        clearingCols = emptySet()
        justPlacedKeys = emptySet()
        floatingEvents = emptyList()
        activeDrag = null
        preview = null

        val session = SavedGameSession(
            board = freshBoard,
            tray = freshTray,
            score = 0,
            combo = 0,
            linesClearedTotal = 0,
            bestCombo = 1
        )
        storage.saveSession(session)
        savedSession = session
        screen = ScreenState.PLAYING
    }

    fun resumeSavedGame() {
        soundEngine.playButtonClick()
        val session = storage.loadSession()
        if (session == null) {
            startFreshGame()
            return
        }
        cancelJobs()
        board = session.board
        displayBoard = session.board
        tray = session.tray
        score = session.score
        combo = session.combo
        bestCombo = session.bestCombo
        linesClearedTotal = session.linesClearedTotal
        isNewBest = false
        clearingRows = emptySet()
        clearingCols = emptySet()
        justPlacedKeys = emptySet()
        floatingEvents = emptyList()
        activeDrag = null
        preview = null
        screen = ScreenState.PLAYING
    }

    fun computePreviewForDrag(drag: ActiveDrag): PlacementPreview? {
        val coords = gridCoords ?: return null
        if (!coords.isAttached || coords.size.width <= 0) return null

        val gridTopLeft = coords.positionInRoot()
        val cellSize = coords.size.width.toFloat() / GRID_SIZE.toFloat()

        val pieceW = drag.piece.shape.cols * cellSize
        val pieceH = drag.piece.shape.rows * cellSize
        val pieceLeft = drag.pointerRootOffset.x - pieceW / 2f
        val pieceTop = drag.pointerRootOffset.y + touchLiftPx - pieceH / 2f

        val anchorCol = ((pieceLeft - gridTopLeft.x) / cellSize).roundToInt()
        val anchorRow = ((pieceTop - gridTopLeft.y) / cellSize).roundToInt()

        if (anchorRow < -2 || anchorRow > GRID_SIZE + 1 || anchorCol < -2 || anchorCol > GRID_SIZE + 1) {
            return null
        }

        return GameEngine.getPlacementPreview(board, drag.piece.shape, anchorRow, anchorCol)
    }

    fun commitDrop(drag: ActiveDrag, dropPreview: PlacementPreview?) {
        if (dropPreview == null || !dropPreview.valid) {
            val coords = gridCoords
            if (coords != null && coords.isAttached) {
                val tl = coords.positionInRoot()
                val cy = drag.pointerRootOffset.y + touchLiftPx
                if (drag.pointerRootOffset.x in tl.x..(tl.x + coords.size.width) &&
                    cy in tl.y..(tl.y + coords.size.height)
                ) {
                    soundEngine.playInvalid()
                }
            }
            return
        }

        val result = GameEngine.placePiece(
            board = board,
            shape = drag.piece.shape,
            anchorRow = dropPreview.anchorRow,
            anchorCol = dropPreview.anchorCol,
            currentCombo = combo
        )

        if (!result.valid) {
            soundEngine.playInvalid()
            return
        }

        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        val preClearBoard = GameEngine.buildBoardWithPlacedPiece(board, drag.piece.shape, result.placedCells)
        board = result.nextBoard

        justPlacedKeys = result.placedCells.map { "${it.r}-${it.c}" }.toSet()
        placeAnimJob?.cancel()
        placeAnimJob = scope.launch {
            delay(220)
            justPlacedKeys = emptySet()
        }

        if (result.linesCleared > 0) {
            clearAnimJob?.cancel()
            displayBoard = preClearBoard
            clearingRows = result.clearedRows.toSet()
            clearingCols = result.clearedCols.toSet()
            soundEngine.playLineClear(result.linesCleared, result.nextCombo)
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)

            clearAnimJob = scope.launch {
                delay(240)
                displayBoard = result.nextBoard
                clearingRows = emptySet()
                clearingCols = emptySet()
            }
        } else {
            clearAnimJob?.cancel()
            clearingRows = emptySet()
            clearingCols = emptySet()
            displayBoard = result.nextBoard
            soundEngine.playPlace()
        }

        val nextScore = score + result.totalEarned
        score = nextScore
        if (nextScore > highScore) {
            highScore = nextScore
            isNewBest = true
            storage.saveHighScore(nextScore)
        }

        combo = result.nextCombo
        val updatedBestCombo = maxOf(bestCombo, result.nextCombo)
        bestCombo = updatedBestCombo
        val updatedLines = linesClearedTotal + result.linesCleared
        linesClearedTotal = updatedLines

        val avgRow = dropPreview.anchorRow + drag.piece.shape.rows / 2f
        val avgCol = dropPreview.anchorCol + drag.piece.shape.cols / 2f
        floatingCounter += 1L
        val evId = floatingCounter
        val ev = FloatingScoreEvent(
            id = evId,
            points = result.totalEarned,
            praise = result.praise,
            multiplier = result.multiplier,
            xFraction = avgCol / GRID_SIZE.toFloat(),
            yFraction = avgRow / GRID_SIZE.toFloat()
        )
        floatingEvents = (floatingEvents.takeLast(3) + ev)
        scope.launch {
            delay(1000)
            floatingEvents = floatingEvents.filterNot { it.id == evId }
        }

        val mutableTray = tray.toMutableList()
        mutableTray[drag.slotIndex] = null
        val allUsed = mutableTray.all { it == null }
        val resolvedTray = if (allUsed) GameEngine.generateTray(result.nextBoard) else mutableTray.toList()
        tray = resolvedTray

        if (allUsed) {
            scope.launch {
                delay(120)
                soundEngine.playTrayDeal()
            }
        }

        if (!GameEngine.canAnyPieceFit(result.nextBoard, resolvedTray)) {
            storage.clearSession()
            savedSession = null
            gameOverJob?.cancel()
            gameOverJob = scope.launch {
                delay(480)
                soundEngine.playGameOver()
                screen = ScreenState.GAME_OVER
            }
        } else {
            val updatedSession = SavedGameSession(
                board = result.nextBoard,
                tray = resolvedTray,
                score = nextScore,
                combo = result.nextCombo,
                linesClearedTotal = updatedLines,
                bestCombo = updatedBestCombo
            )
            storage.saveSession(updatedSession)
            savedSession = updatedSession
        }
    }

    when (screen) {
        ScreenState.SPLASH -> {
            SplashScreen(onComplete = { screen = ScreenState.MENU })
        }

        ScreenState.MENU -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(GamePalette.DeepNavy)
                    .safeDrawingPadding()
            ) {
                MainMenu(
                    highScore = highScore,
                    hasSavedSession = savedSession != null,
                    savedScore = savedSession?.score ?: 0,
                    soundEnabled = soundEnabled,
                    musicEnabled = musicEnabled,
                    onStartNewGame = ::startFreshGame,
                    onResumeSavedGame = ::resumeSavedGame,
                    onToggleSound = ::toggleSound,
                    onToggleMusic = ::toggleMusic
                )
            }
        }

        ScreenState.PLAYING, ScreenState.PAUSED, ScreenState.GAME_OVER -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFF172544), GamePalette.DeepNavy)
                        )
                    )
                    .safeDrawingPadding()
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    ScoreHeader(
                        score = score,
                        highScore = highScore,
                        combo = combo,
                        soundEnabled = soundEnabled,
                        musicEnabled = musicEnabled,
                        onToggleSound = ::toggleSound,
                        onToggleMusic = ::toggleMusic,
                        onRestart = ::startFreshGame,
                        onPause = {
                            soundEngine.playButtonClick()
                            screen = ScreenState.PAUSED
                        }
                    )

                    Spacer(modifier = Modifier.weight(1f))

                    GameBoard(
                        board = displayBoard,
                        preview = preview,
                        previewColor = activeDrag?.piece?.shape?.color,
                        clearingRows = clearingRows,
                        clearingCols = clearingCols,
                        justPlacedKeys = justPlacedKeys,
                        floatingEvents = floatingEvents,
                        onGridPositioned = { coords -> gridCoords = coords }
                    )

                    Spacer(modifier = Modifier.weight(1f))

                    BlockTray(
                        tray = tray,
                        board = board,
                        activeDragInstanceId = activeDrag?.piece?.instanceId,
                        disabled = screen != ScreenState.PLAYING,
                        onDragStart = { piece, slotIdx, rootStartOffset ->
                            soundEngine.playPickup()
                            val drag = ActiveDrag(piece, slotIdx, rootStartOffset)
                            activeDrag = drag
                            preview = computePreviewForDrag(drag)
                        },
                        onDragMove = { dragDelta ->
                            val current = activeDrag ?: return@BlockTray
                            val updated = current.copy(
                                pointerRootOffset = current.pointerRootOffset + dragDelta
                            )
                            activeDrag = updated
                            preview = computePreviewForDrag(updated)
                        },
                        onDragEnd = {
                            val current = activeDrag
                            val dropPreview = if (current != null) computePreviewForDrag(current) else null
                            activeDrag = null
                            preview = null
                            if (current != null) {
                                commitDrop(current, dropPreview)
                            }
                        },
                        onDragCancel = {
                            activeDrag = null
                            preview = null
                        }
                    )
                }

                // Floating Dragged Block Overlay matching exact 8x8 cell size
                val currentDrag = activeDrag
                val coords = gridCoords
                if (currentDrag != null && coords != null && coords.isAttached && coords.size.width > 0) {
                    val cellPx = coords.size.width.toFloat() / GRID_SIZE.toFloat()
                    val tilePx = (cellPx - dragCellGapPx).coerceAtLeast(20f)
                    val tileDp = with(density) { tilePx.toDp() }
                    val gapDp = with(density) { dragCellGapPx.toDp() }
                    val totalW = currentDrag.piece.shape.cols * cellPx
                    val totalH = currentDrag.piece.shape.rows * cellPx
                    val drawX = (currentDrag.pointerRootOffset.x - totalW / 2f).roundToInt()
                    val drawY = (currentDrag.pointerRootOffset.y + touchLiftPx - totalH / 2f).roundToInt()

                    Column(
                        modifier = Modifier
                            .offset { IntOffset(drawX, drawY) }
                            .graphicsLayer { alpha = 0.96f },
                        verticalArrangement = Arrangement.spacedBy(gapDp)
                    ) {
                        for (r in 0 until currentDrag.piece.shape.rows) {
                            Row(horizontalArrangement = Arrangement.spacedBy(gapDp)) {
                                for (c in 0 until currentDrag.piece.shape.cols) {
                                    Box(modifier = Modifier.size(tileDp)) {
                                        if (currentDrag.piece.shape.matrix[r][c] == 1) {
                                            BlockTile(color = currentDrag.piece.shape.color)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (screen == ScreenState.PAUSED) {
                    PauseModal(
                        score = score,
                        highScore = highScore,
                        soundEnabled = soundEnabled,
                        musicEnabled = musicEnabled,
                        onResume = {
                            soundEngine.playButtonClick()
                            screen = ScreenState.PLAYING
                        },
                        onRestart = ::startFreshGame,
                        onMainMenu = {
                            soundEngine.playButtonClick()
                            activeDrag = null
                            preview = null
                            savedSession = storage.loadSession()
                            screen = ScreenState.MENU
                        },
                        onToggleSound = ::toggleSound,
                        onToggleMusic = ::toggleMusic
                    )
                }

                if (screen == ScreenState.GAME_OVER) {
                    GameOverModal(
                        score = score,
                        highScore = highScore,
                        isNewBest = isNewBest,
                        linesClearedTotal = linesClearedTotal,
                        bestCombo = bestCombo,
                        onPlayAgain = ::startFreshGame,
                        onMainMenu = {
                            soundEngine.playButtonClick()
                            activeDrag = null
                            preview = null
                            savedSession = storage.loadSession()
                            screen = ScreenState.MENU
                        }
                    )
                }
            }
        }
    }
}
