package app.krafted.jokersmillion.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Remove
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.krafted.jokersmillion.data.db.AppDatabase
import app.krafted.jokersmillion.data.questions.Question
import app.krafted.jokersmillion.data.questions.QuestionRepository
import app.krafted.jokersmillion.ui.components.AnswerOption
import app.krafted.jokersmillion.ui.components.AudienceChart
import app.krafted.jokersmillion.ui.components.JokerReaction
import app.krafted.jokersmillion.ui.components.LifelineBar
import app.krafted.jokersmillion.ui.components.MoneyLadder
import app.krafted.jokersmillion.ui.components.PhoneFriendDialog
import app.krafted.jokersmillion.ui.components.TimerBar
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import kotlinx.coroutines.delay
import app.krafted.jokersmillion.ui.theme.JesterGold
import app.krafted.jokersmillion.viewmodel.AnswerPhase
import app.krafted.jokersmillion.viewmodel.JokerState
import app.krafted.jokersmillion.viewmodel.Lifelines
import app.krafted.jokersmillion.viewmodel.QuizUiState
import app.krafted.jokersmillion.viewmodel.QuizViewModel

private val compactPrizeLadder = listOf(
    100L, 200L, 300L, 500L, 1000L,
    2000L, 4000L, 8000L, 16000L, 32000L,
    64000L, 125000L, 250000L, 500000L, 1000000L
)

@Composable
fun GameScreen(
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val viewModel = remember {
        val db = AppDatabase.getInstance(context)
        QuizViewModel(
            QuestionRepository(context, db.questionDao()),
            db.playerProgressDao(),
            db.scoreRecordDao()
        )
    }

    val uiState by viewModel.uiState.collectAsState()
    val currentQuestion = viewModel.getCurrentQuestion()
    val savedName = remember {
        context.getSharedPreferences("jokers_million", android.content.Context.MODE_PRIVATE)
            .getString("player_name", "") ?: ""
    }

    var showExitDialog by remember { mutableStateOf(false) }

    BackHandler(enabled = uiState.questions.isNotEmpty() && !uiState.loadError && !uiState.sessionComplete) {
        showExitDialog = true
    }

    LaunchedEffect(Unit) {
        if (uiState.questions.isEmpty() && !uiState.loadError) {
            viewModel.startSession(savedName)
        }
    }

    val bgResId = remember {
        context.resources.getIdentifier("bg_quiz", "drawable", context.packageName)
    }

    if (uiState.loadError || uiState.questions.isEmpty()) {
        LoadingOrErrorState(
            bgResId = bgResId,
            loadError = uiState.loadError,
            onRetry = { viewModel.startSession(savedName) }
        )
        return
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (bgResId != 0) {
            androidx.compose.foundation.Image(
                painter = painterResource(id = bgResId),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF212966).copy(alpha = 0.92f),
                            Color(0xFF10142F).copy(alpha = 0.96f),
                            Color(0xFF050510)
                        ),
                        radius = 1500f
                    )
                )
        )

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val compactLayout = maxWidth < 560.dp

            if (compactLayout) {
                QuizMainColumn(
                    uiState = uiState,
                    currentQuestion = currentQuestion,
                    compactLayout = true,
                    onBackClick = { showExitDialog = true },
                    onAnswerSelected = { viewModel.onAnswerSelected(it) },
                    onRevealAnswer = { viewModel.onRevealAnswer() },
                    onNextQuestion = { viewModel.onNextQuestion() },
                    onUseFiftyFifty = { viewModel.useFiftyFifty() },
                    onUseAskFriend = { viewModel.useAskFriend() },
                    onUseAudiencePoll = { viewModel.useAudiencePoll() },
                    onTimerExpired = { viewModel.onTimerExpired() },
                    onWalkAway = { viewModel.walkAway() },
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Row(modifier = Modifier.fillMaxSize()) {
                    QuizMainColumn(
                        uiState = uiState,
                        currentQuestion = currentQuestion,
                        compactLayout = false,
                        onBackClick = { showExitDialog = true },
                        onAnswerSelected = { viewModel.onAnswerSelected(it) },
                        onRevealAnswer = { viewModel.onRevealAnswer() },
                        onNextQuestion = { viewModel.onNextQuestion() },
                        onUseFiftyFifty = { viewModel.useFiftyFifty() },
                        onUseAskFriend = { viewModel.useAskFriend() },
                        onUseAudiencePoll = { viewModel.useAudiencePoll() },
                        onTimerExpired = { viewModel.onTimerExpired() },
                        onWalkAway = { viewModel.walkAway() },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )

                    MoneyLadderPanel(
                        currentRung = uiState.currentIndex,
                        modifier = Modifier
                            .width(200.dp)
                            .fillMaxHeight()
                            .statusBarsPadding()
                            .navigationBarsPadding()
                            .padding(top = 16.dp, end = 18.dp, bottom = 16.dp)
                    )
                }
            }
        }

        uiState.audiencePollResult?.let {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .navigationBarsPadding()
            ) {
                AudienceChart(
                    percentages = it.percentages,
                    onDismiss = { viewModel.clearAudiencePoll() }
                )
            }
        }

        if (uiState.showPhoneDialog) {
            PhoneFriendDialog(
                response = uiState.phoneFriendResponse,
                onDismiss = { viewModel.dismissPhoneDialog() }
            )
        }

        if (uiState.sessionComplete) {
            SessionCompleteDialog(
                uiState = uiState,
                savedName = savedName,
                onSubmitName = { name ->
                    viewModel.submitPlayerName(name)
                    context.getSharedPreferences("jokers_million", android.content.Context.MODE_PRIVATE)
                        .edit().putString("player_name", name).apply()
                },
                onRestart = { viewModel.startSession(savedName) },
                onBack = onBack
            )
        }

        if (showExitDialog) {
            ExitGameDialog(
                onDismiss = { showExitDialog = false },
                onQuit = onBack
            )
        }
    }
}

@Composable
private fun QuizMainColumn(
    uiState: QuizUiState,
    currentQuestion: Question?,
    compactLayout: Boolean,
    onBackClick: () -> Unit,
    onAnswerSelected: (Int) -> Unit,
    onRevealAnswer: () -> Unit,
    onNextQuestion: () -> Unit,
    onUseFiftyFifty: () -> Unit,
    onUseAskFriend: () -> Unit,
    onUseAudiencePoll: () -> Unit,
    onTimerExpired: () -> Unit,
    onWalkAway: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showCompactPrizeLadder by remember(uiState.currentIndex) { mutableStateOf(false) }
    var showCompactLifelines by remember(uiState.currentIndex) { mutableStateOf(false) }
    var showWalkAwayDialog by remember { mutableStateOf(false) }

    val timerDurationMs = remember(uiState.timerKey) {
        when (currentQuestion?.difficulty) {
            "EASY" -> 45_000L
            "MEDIUM" -> 30_000L
            "HARD" -> 20_000L
            else -> 30_000L
        }
    }
    var timerProgress by remember(uiState.timerKey) { mutableStateOf(1f) }
    val animatedTimerProgress by animateFloatAsState(
        targetValue = timerProgress,
        animationSpec = tween(80),
        label = "timerAnim"
    )

    val currentUiState by rememberUpdatedState(uiState)

    LaunchedEffect(uiState.timerKey) {
        val tickMs = 100L
        var elapsed = 0L
        while (elapsed < timerDurationMs && !currentUiState.sessionComplete) {
            delay(tickMs)
            if (currentUiState.answerPhase == AnswerPhase.QUESTION && currentUiState.selectedAnswer == null) {
                elapsed += tickMs
                timerProgress = 1f - (elapsed.toFloat() / timerDurationMs)
            }
        }
        if (currentUiState.answerPhase == AnswerPhase.QUESTION && currentUiState.selectedAnswer == null && !currentUiState.sessionComplete) {
            onTimerExpired()
        }
    }

    LaunchedEffect(uiState.selectedAnswer, uiState.answerPhase) {
        if (uiState.selectedAnswer != null || uiState.answerPhase != AnswerPhase.QUESTION) {
            showCompactPrizeLadder = false
            showCompactLifelines = false
            showWalkAwayDialog = false
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(
                horizontal = if (compactLayout) 16.dp else 24.dp,
                vertical = if (compactLayout) 12.dp else 16.dp
            )
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(if (compactLayout) 10.dp else 16.dp)
        ) {
            QuizTopBar(
                currentIndex = uiState.currentIndex,
                totalQuestions = uiState.questions.size,
                difficulty = currentQuestion?.difficulty.orEmpty(),
                prizeMoney = uiState.prizeMoney,
                compactMode = compactLayout,
                onBackClick = onBackClick
            )

            TimerRow(
                progress = animatedTimerProgress,
                durationMs = timerDurationMs,
                active = uiState.answerPhase == AnswerPhase.QUESTION && uiState.selectedAnswer == null
            )

            if (compactLayout) {
                CompactPrizeSummaryStrip(uiState = uiState)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CompactPrizeLadderMenu(
                        currentRung = uiState.currentIndex,
                        expanded = showCompactPrizeLadder,
                        onToggleExpanded = {
                            showCompactLifelines = false
                            showCompactPrizeLadder = !showCompactPrizeLadder
                        },
                        onDismiss = { showCompactPrizeLadder = false },
                        modifier = Modifier.weight(1f)
                    )
                    CompactLifelineMenu(
                        lifelines = uiState.lifelines,
                        selectedAnswer = uiState.selectedAnswer,
                        expanded = showCompactLifelines,
                        onToggleExpanded = {
                            showCompactPrizeLadder = false
                            showCompactLifelines = !showCompactLifelines
                        },
                        onDismiss = { showCompactLifelines = false },
                        onFiftyFiftyClick = {
                            showCompactLifelines = false
                            onUseFiftyFifty()
                        },
                        onAskFriendClick = {
                            showCompactLifelines = false
                            onUseAskFriend()
                        },
                        onAudiencePollClick = {
                            showCompactLifelines = false
                            onUseAudiencePoll()
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            } else {
                PrizeSummaryRow(uiState = uiState)
                LifelineBar(
                    lifelines = uiState.lifelines,
                    selectedAnswer = uiState.selectedAnswer,
                    onFiftyFiftyClick = onUseFiftyFifty,
                    onAskFriendClick = onUseAskFriend,
                    onAudiencePollClick = onUseAudiencePoll
                )
            }

            AnimatedContent(
                targetState = uiState.currentIndex,
                transitionSpec = {
                    (scaleIn(initialScale = 0.97f, animationSpec = tween(260)) + fadeIn(tween(260))) togetherWith
                        fadeOut(tween(140))
                },
                label = "questionCard",
                modifier = if (compactLayout) Modifier.fillMaxWidth() else Modifier.weight(0.92f, fill = true)
            ) {
                QuestionCard(
                    question = currentQuestion?.question.orEmpty(),
                    compactMode = compactLayout,
                    modifier = if (compactLayout) Modifier.fillMaxWidth() else Modifier.fillMaxSize()
                )
            }

            if (uiState.answerPhase == AnswerPhase.REVEALED) {
                if (compactLayout) {
                    CompactReactionBanner(state = uiState.jokerState, quote = currentQuestion?.funFact.orEmpty())
                } else {
                    JokerReaction(state = uiState.jokerState, quote = currentQuestion?.funFact.orEmpty())
                }
            }

            Column(
                modifier = if (compactLayout) Modifier.fillMaxWidth() else Modifier.fillMaxWidth().weight(1.35f, fill = true),
                verticalArrangement = Arrangement.spacedBy(if (compactLayout) 8.dp else 12.dp)
            ) {
                for (i in 0..3) {
                    AnswerOption(
                        text = currentQuestion?.options?.get(i).orEmpty(),
                        optionIndex = i,
                        selectedAnswer = uiState.selectedAnswer,
                        correctIndex = currentQuestion?.correctIndex ?: 0,
                        isRevealed = uiState.answerPhase == AnswerPhase.REVEALED,
                        isHidden = uiState.fiftyFiftyRemaining.contains(i),
                        compactMode = compactLayout,
                        onClick = { onAnswerSelected(i) },
                        modifier = if (compactLayout) Modifier else Modifier.weight(1f, fill = true)
                    )
                }
            }

            if (uiState.answerPhase == AnswerPhase.QUESTION && uiState.selectedAnswer == null) {
                GameActionButton(
                    text = "WALK AWAY  •  ${formatPrize(uiState.prizeMoney)}",
                    compactMode = compactLayout,
                    onClick = { showWalkAwayDialog = true },
                    secondary = true
                )
            }

            if (uiState.answerPhase == AnswerPhase.SELECTED) {
                GameActionButton(
                    text = "LOCK IN ANSWER",
                    compactMode = compactLayout,
                    onClick = onRevealAnswer
                )
            }

            if (uiState.answerPhase == AnswerPhase.REVEALED && !uiState.sessionComplete) {
                GameActionButton(
                    text = "CONTINUE",
                    compactMode = compactLayout,
                    onClick = onNextQuestion
                )
            }
        }

        if (showWalkAwayDialog) {
            WalkAwayDialog(
                amount = uiState.prizeMoney,
                onDismiss = { showWalkAwayDialog = false },
                onConfirm = {
                    showWalkAwayDialog = false
                    onWalkAway()
                }
            )
        }
    }
}

@Composable
private fun LoadingOrErrorState(
    bgResId: Int,
    loadError: Boolean,
    onRetry: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        if (bgResId != 0) {
            androidx.compose.foundation.Image(
                painter = painterResource(id = bgResId),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xF2000820), Color(0xCC000C2A), Color(0xF5000510))
                    )
                )
        )

        if (loadError) {
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Couldn't load questions",
                    color = Color(0xFFFFF8E8).copy(0.84f),
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "Check your device storage and try again.",
                    color = Color(0xFFFFF8E8).copy(0.45f),
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(JesterGold)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { onRetry() }
                        .padding(horizontal = 32.dp, vertical = 14.dp)
                ) {
                    Text(
                        text = "Try Again",
                        color = Color(0xFF1A1A2E),
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                CircularProgressIndicator(color = JesterGold, strokeWidth = 3.dp, modifier = Modifier.size(40.dp))
                Text(
                    text = "Loading questions…",
                    color = Color(0xFFFFF8E8).copy(0.45f),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun QuizTopBar(
    currentIndex: Int,
    totalQuestions: Int,
    difficulty: String,
    prizeMoney: Long,
    compactMode: Boolean = false,
    onBackClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(if (compactMode) 42.dp else 46.dp)
                .shadow(10.dp, CircleShape, ambientColor = Color.White.copy(0.14f))
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(Color.White.copy(0.14f), Color.White.copy(0.05f))))
                .border(1.dp, Color.White.copy(0.16f), CircleShape)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { onBackClick() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(Modifier.size(if (compactMode) 12.dp else 14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Question ${currentIndex + 1} of $totalQuestions",
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                fontSize = if (compactMode) 15.sp else 16.sp
            )
            Text(
                text = formatDifficulty(difficulty),
                color = JesterGold.copy(0.78f),
                fontWeight = FontWeight.ExtraBold,
                fontSize = if (compactMode) 10.sp else 11.sp,
                letterSpacing = if (compactMode) 1.2.sp else 1.6.sp
            )
        }

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(999.dp))
                .background(Brush.horizontalGradient(listOf(JesterGold.copy(0.28f), JesterGold.copy(0.12f))))
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(listOf(JesterGold, JesterGold.copy(0.35f))),
                    shape = RoundedCornerShape(999.dp)
                )
                .padding(horizontal = if (compactMode) 12.dp else 14.dp, vertical = if (compactMode) 8.dp else 10.dp)
        ) {
            Text(
                text = formatPrize(prizeMoney),
                color = JesterGold,
                fontWeight = FontWeight.Black,
                fontSize = if (compactMode) 14.sp else 15.sp
            )
        }
    }
}

@Composable
private fun CompactPrizeSummaryStrip(uiState: QuizUiState) {
    val progressCard = buildProgressCard(uiState.currentIndex, uiState.securedMoney)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        CompactStatusPill("Prize", formatPrize(uiState.prizeMoney), JesterGold, Modifier.weight(1f))
        CompactStatusPill(progressCard.label, progressCard.value, Color(0xFF9DB0FF), Modifier.weight(1f))
    }
}

@Composable
private fun CompactPrizeLadderMenu(
    currentRung: Int,
    expanded: Boolean,
    onToggleExpanded: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val currentIndex = currentRung.coerceIn(0, compactPrizeLadder.lastIndex)
    Box(modifier = modifier) {
        CompactMenuLauncher(
            title = "Prize Ladder",
            subtitle = "Q${currentIndex + 1} • ${formatPrize(compactPrizeLadder[currentIndex])}",
            icon = Icons.Default.EmojiEvents,
            enabled = true,
            accentActive = true,
            onClick = onToggleExpanded
        )
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = onDismiss,
            modifier = Modifier
                .width(320.dp)
                .background(Color.Transparent)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp)
            ) {
                ExpandedPrizeLadderCard(currentRung = currentIndex)
            }
        }
    }
}

@Composable
private fun ExpandedPrizeLadderCard(
    currentRung: Int
) {
    val securedRungs = setOf(4, 9)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF171B42), Color(0xFF0E122A))))
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(listOf(JesterGold.copy(0.5f), Color.White.copy(0.08f))),
                shape = RoundedCornerShape(22.dp)
            )
            .padding(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Prize Ladder",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                Text(
                    text = "Climb from $100 to $1M. Safe milestones are highlighted.",
                    color = Color.White.copy(0.55f),
                    fontWeight = FontWeight.Medium,
                    fontSize = 11.sp,
                    lineHeight = 15.sp
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PrizeInfoPill("Current", "Q${currentRung + 1} • ${formatPrize(compactPrizeLadder[currentRung])}", Modifier.weight(1f))
                PrizeInfoPill("Safe", "$1K / $32K", Modifier.weight(1f))
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 340.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (index in compactPrizeLadder.indices.reversed()) {
                    PrizeLadderRow(
                        questionNumber = index + 1,
                        prize = compactPrizeLadder[index],
                        isCurrent = index == currentRung,
                        isSecured = securedRungs.contains(index),
                        isPast = index < currentRung
                    )
                }
            }
        }
    }
}

@Composable
private fun PrizeInfoPill(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(0.05f))
            .border(1.dp, Color.White.copy(0.08f), RoundedCornerShape(16.dp))
            .padding(horizontal = 10.dp, vertical = 10.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(text = label, color = JesterGold.copy(0.85f), fontWeight = FontWeight.SemiBold, fontSize = 10.sp)
            Text(text = value, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
        }
    }
}

@Composable
private fun PrizeLadderRow(
    questionNumber: Int,
    prize: Long,
    isCurrent: Boolean,
    isSecured: Boolean,
    isPast: Boolean
) {
    val background = when {
        isCurrent -> Brush.horizontalGradient(listOf(Color(0xFFFFE684), JesterGold))
        isSecured -> Brush.horizontalGradient(listOf(JesterGold.copy(0.22f), Color(0xFF151936)))
        isPast -> Brush.horizontalGradient(listOf(Color(0xFF3A2E69), Color(0xFF1C1736)))
        else -> Brush.horizontalGradient(listOf(Color(0xFF1A1F44), Color(0xFF10142A)))
    }
    val borderColor = when {
        isCurrent -> Color.White.copy(0.95f)
        isSecured -> JesterGold.copy(0.75f)
        else -> Color.White.copy(0.08f)
    }
    val contentColor = if (isCurrent) Color(0xFF111224) else Color.White

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(background)
            .border(if (isCurrent) 1.5.dp else 1.dp, borderColor, RoundedCornerShape(18.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(if (isCurrent) Color.Black.copy(0.12f) else Color.White.copy(0.06f))
                        .padding(horizontal = 9.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = "Q$questionNumber",
                        color = contentColor.copy(if (isCurrent) 1f else 0.8f),
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(text = formatPrize(prize), color = contentColor, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                    Text(
                        text = when {
                            isCurrent -> "Current question"
                            isSecured -> "Safe milestone"
                            isPast -> "Completed"
                            else -> "Upcoming"
                        },
                        color = contentColor.copy(if (isCurrent) 0.75f else 0.55f),
                        fontWeight = FontWeight.Medium,
                        fontSize = 10.sp
                    )
                }
            }

            if (isCurrent || isSecured) {
                Text(
                    text = if (isCurrent) "ACTIVE" else "SAFE",
                    color = if (isCurrent) Color(0xFF111224) else JesterGold,
                    fontWeight = FontWeight.Black,
                    fontSize = 10.sp,
                    letterSpacing = 0.6.sp
                )
            }
        }
    }
}

@Composable
private fun CompactLifelineMenu(
    lifelines: Lifelines,
    selectedAnswer: Int?,
    expanded: Boolean,
    onToggleExpanded: () -> Unit,
    onDismiss: () -> Unit,
    onFiftyFiftyClick: () -> Unit,
    onAskFriendClick: () -> Unit,
    onAudiencePollClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val availableCount = listOf(lifelines.fiftyFifty, lifelines.askFriend, lifelines.audiencePoll).count { it }
    Box(modifier = modifier) {
        CompactMenuLauncher(
            title = "Lifelines",
            subtitle = if (selectedAnswer == null) "$availableCount available" else "Locked for this question",
            icon = Icons.Default.Groups,
            enabled = selectedAnswer == null,
            accentActive = selectedAnswer == null && availableCount > 0,
            onClick = onToggleExpanded
        )
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = onDismiss,
            modifier = Modifier
                .width(224.dp)
                .background(Color(0xFF171B42))
        ) {
            CompactLifelineMenuItem(Icons.Default.Remove, "50:50", lifelines.fiftyFifty, lifelines.fiftyFifty && selectedAnswer == null, onFiftyFiftyClick)
            CompactLifelineMenuItem(Icons.Default.Call, "Ask Friend", lifelines.askFriend, lifelines.askFriend && selectedAnswer == null, onAskFriendClick)
            CompactLifelineMenuItem(Icons.Default.Groups, "Audience Poll", lifelines.audiencePoll, lifelines.audiencePoll && selectedAnswer == null, onAudiencePollClick)
        }
    }
}

@Composable
private fun CompactLifelineMenuItem(
    icon: ImageVector,
    title: String,
    available: Boolean,
    enabled: Boolean,
    onClick: () -> Unit
) {
    DropdownMenuItem(
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(text = title, color = if (enabled) Color.White else Color.White.copy(0.42f), fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                Text(
                    text = if (available) "Ready to use" else "Already used",
                    color = if (available) JesterGold.copy(0.8f) else Color(0xFFFF8B97),
                    fontWeight = FontWeight.Medium,
                    fontSize = 10.sp
                )
            }
        },
        leadingIcon = {
            Icon(imageVector = icon, contentDescription = title, tint = if (enabled) JesterGold else Color.White.copy(0.25f))
        },
        enabled = enabled,
        onClick = onClick
    )
}

@Composable
private fun CompactMenuLauncher(
    title: String,
    subtitle: String,
    icon: ImageVector,
    enabled: Boolean,
    accentActive: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(66.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Brush.horizontalGradient(listOf(JesterGold.copy(0.18f), Color(0xFF10142E).copy(0.96f))))
            .border(
                width = 1.dp,
                color = if (accentActive) JesterGold.copy(0.5f) else Color.White.copy(0.08f),
                shape = RoundedCornerShape(18.dp)
            )
            .clickable(
                enabled = enabled,
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onClick() }
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(JesterGold.copy(0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = title, tint = JesterGold, modifier = Modifier.size(16.dp))
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    color = if (enabled) Color.White else Color.White.copy(0.55f),
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    color = Color.White.copy(0.5f),
                    fontWeight = FontWeight.Medium,
                    fontSize = 10.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun CompactStatusPill(
    label: String,
    value: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(Brush.horizontalGradient(listOf(accentColor.copy(0.18f), Color(0xFF10142E).copy(0.94f))))
            .border(1.dp, accentColor.copy(0.45f), RoundedCornerShape(18.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = label, color = Color.White.copy(0.55f), fontWeight = FontWeight.Medium, fontSize = 10.sp)
            Text(text = value, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
        }
    }
}

@Composable
private fun CompactReactionBanner(
    state: JokerState,
    quote: String
) {
    if (state == JokerState.IDLE) return

    val (title, accentColor) = when (state) {
        JokerState.HAPPY -> "Correct" to JesterGold
        JokerState.SAD -> "Wrong" to Color(0xFFFF8B97)
        JokerState.TIMEOUT -> "Time's Up" to Color.White.copy(0.7f)
        JokerState.IDLE -> "" to Color.Transparent
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Brush.horizontalGradient(listOf(accentColor.copy(0.18f), Color(0xFF11152E).copy(0.92f))))
            .border(1.dp, accentColor.copy(0.4f), RoundedCornerShape(18.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(text = title, color = accentColor, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            if (quote.isNotBlank()) {
                Text(
                    text = quote,
                    color = Color.White.copy(0.85f),
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 16.sp
                )
            }
        }
    }
}

@Composable
private fun PrizeSummaryRow(uiState: QuizUiState) {
    val progressCard = buildProgressCard(uiState.currentIndex, uiState.securedMoney)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SummaryCard("Current Prize", formatPrize(uiState.prizeMoney), "Walk away anytime to keep it", JesterGold, Modifier.weight(1f))
        SummaryCard(progressCard.label, progressCard.value, progressCard.supporting, Color(0xFF9DB0FF), Modifier.weight(1f))
    }
}

@Composable
private fun SummaryCard(
    label: String,
    value: String,
    supporting: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .shadow(12.dp, RoundedCornerShape(22.dp), ambientColor = accentColor.copy(0.18f))
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.linearGradient(
                    listOf(
                        accentColor.copy(0.16f),
                        Color(0xFF14183B).copy(0.94f),
                        Color(0xFF0D1026).copy(0.94f)
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(listOf(accentColor.copy(0.72f), Color.White.copy(0.08f))),
                shape = RoundedCornerShape(22.dp)
            )
            .padding(horizontal = 16.dp, vertical = 15.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(text = label, color = Color.White.copy(0.56f), fontWeight = FontWeight.Medium, fontSize = 11.sp)
            Text(text = value, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 21.sp)
            Text(text = supporting, color = Color.White.copy(0.52f), fontWeight = FontWeight.Medium, fontSize = 11.sp, lineHeight = 15.sp)
        }
    }
}

@Composable
private fun QuestionCard(
    question: String,
    compactMode: Boolean = false,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 18.dp,
                shape = RoundedCornerShape(28.dp),
                ambientColor = JesterGold.copy(0.2f),
                spotColor = JesterGold.copy(0.15f)
            ),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.linearGradient(listOf(Color(0xFF171B42).copy(0.95f), Color(0xFF0D1128).copy(0.95f))))
                .border(
                    width = 1.6.dp,
                    brush = Brush.verticalGradient(listOf(JesterGold, JesterGold.copy(0.24f), Color.White.copy(0.08f))),
                    shape = RoundedCornerShape(28.dp)
                )
                .padding(horizontal = if (compactMode) 18.dp else 22.dp, vertical = if (compactMode) 16.dp else 24.dp)
        ) {
            Column(
                modifier = if (compactMode) Modifier.fillMaxWidth() else Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(if (compactMode) 8.dp else 10.dp)
            ) {
                Text(
                    text = "Choose the best answer",
                    color = JesterGold.copy(0.76f),
                    fontWeight = FontWeight.Bold,
                    fontSize = if (compactMode) 10.sp else 11.sp
                )
                Text(
                    text = question,
                    color = Color.White,
                    fontSize = if (compactMode) 18.sp else 21.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    lineHeight = if (compactMode) 25.sp else 31.sp
                )
            }
        }
    }
}

@Composable
private fun GameActionButton(
    text: String,
    compactMode: Boolean = false,
    onClick: () -> Unit,
    secondary: Boolean = false
) {
    val background = if (secondary)
        Brush.horizontalGradient(listOf(Color(0xFF1E1A2E), Color(0xFF2A2040), Color(0xFF1E1A2E)))
    else
        Brush.horizontalGradient(listOf(Color(0xFFFFE47A), JesterGold, Color(0xFFFFC726)))
    val textColor = if (secondary) Color.White.copy(0.55f) else Color(0xFF101221)
    val shadowColor = if (secondary) Color.Transparent else JesterGold.copy(0.45f)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(if (secondary) 0.dp else 12.dp, RoundedCornerShape(20.dp), ambientColor = shadowColor)
            .clip(RoundedCornerShape(20.dp))
            .background(background)
            .border(
                width = if (secondary) 1.dp else 0.dp,
                color = if (secondary) Color.White.copy(0.1f) else Color.Transparent,
                shape = RoundedCornerShape(20.dp)
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onClick() }
            .padding(vertical = if (compactMode) 12.dp else 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = textColor,
            fontWeight = if (secondary) FontWeight.Medium else FontWeight.Black,
            fontSize = if (compactMode) 13.sp else 14.sp,
            letterSpacing = if (compactMode) 0.8.sp else 1.2.sp
        )
    }
}

@Composable
private fun MoneyLadderPanel(
    currentRung: Int,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(28.dp))
            .background(Color.Black.copy(0.22f))
            .border(1.dp, Color.White.copy(0.08f), RoundedCornerShape(28.dp))
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(text = "Prize Ladder", color = Color.White.copy(0.92f), fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
            Text(
                text = "Safe milestones stay highlighted in gold.",
                color = Color.White.copy(0.46f),
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
                lineHeight = 16.sp
            )
            MoneyLadder(currentRung = currentRung, modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun ExitGameDialog(
    onDismiss: () -> Unit,
    onQuit: () -> Unit
) {
    OverlayDialogCard {
        Text(text = "Quit Game?", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
        Text(
            text = "You'll lose your progress for this run.",
            color = Color(0xFFFFF8E8).copy(0.55f),
            fontSize = 14.sp,
            textAlign = TextAlign.Center
        )
        DialogButton("Keep Playing", JesterGold, Color(0xFF101221), onDismiss)
        DialogButton("Quit Game", Color(0x29FF5A6A), Color(0xFFFF8B97), onQuit)
    }
}

@Composable
private fun WalkAwayDialog(
    amount: Long,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    OverlayDialogCard {
        Text(text = "Walk Away?", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
        Text(
            text = "Do you want to walk away with ${formatPrize(amount)}?",
            color = Color(0xFFFFF8E8).copy(0.72f),
            fontSize = 14.sp,
            textAlign = TextAlign.Center
        )
        DialogButton("Keep Playing", JesterGold, Color(0xFF101221), onDismiss)
        DialogButton("Walk Away", Color(0x29FF5A6A), Color(0xFFFF8B97), onConfirm)
    }
}

@Composable
private fun SessionCompleteDialog(
    uiState: QuizUiState,
    savedName: String,
    onSubmitName: (String) -> Unit,
    onRestart: () -> Unit,
    onBack: () -> Unit
) {
    val title = if (uiState.isVictory) "You Won!" else "Run Complete"
    val message = if (uiState.isVictory) {
        "Fifteen correct answers. The full million is yours."
    } else {
        "You finished with ${formatPrize(uiState.prizeMoney)} after ${uiState.correctCount} correct answers."
    }

    var nameInput by remember { mutableStateOf(savedName) }
    var nameSaved by remember { mutableStateOf(savedName.isNotBlank()) }

    OverlayDialogCard {
        Text(text = title, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
        Text(text = formatPrize(uiState.prizeMoney), color = JesterGold, fontSize = 28.sp, fontWeight = FontWeight.Black)
        Text(text = message, color = Color.White.copy(0.72f), fontSize = 14.sp, textAlign = TextAlign.Center)
        if (uiState.isPersonalBest) {
            Text(text = "New personal best", color = JesterGold.copy(0.9f), fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(4.dp))

        Text(
            text = "LEADERBOARD NAME",
            color = Color.White.copy(0.45f),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
            modifier = Modifier.fillMaxWidth()
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(Color.White.copy(0.07f))
                .border(
                    1.dp,
                    if (nameSaved) JesterGold.copy(0.5f) else Color.White.copy(0.15f),
                    RoundedCornerShape(10.dp)
                )
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            BasicTextField(
                value = nameInput,
                onValueChange = { nameInput = it.take(20); nameSaved = false },
                singleLine = true,
                textStyle = TextStyle(color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = {
                    if (nameInput.isNotBlank()) { onSubmitName(nameInput); nameSaved = true }
                }),
                decorationBox = { inner ->
                    if (nameInput.isEmpty()) {
                        Text("Enter your name", color = Color.White.copy(0.3f), fontSize = 15.sp)
                    }
                    inner()
                },
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (nameSaved) {
            Text(
                text = "Saved to leaderboard",
                color = JesterGold.copy(0.8f),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        } else {
            DialogButton(
                text = "Save to Leaderboard",
                backgroundColor = JesterGold.copy(0.15f),
                contentColor = JesterGold,
                onClick = {
                    if (nameInput.isNotBlank()) { onSubmitName(nameInput); nameSaved = true }
                }
            )
        }

        DialogButton("Play Again", JesterGold, Color(0xFF101221), onRestart)
        DialogButton("Back Home", Color.White.copy(0.08f), Color.White, onBack)
    }
}

@Composable
private fun OverlayDialogCard(
    content: @Composable ColumnScope.() -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xCC000820)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 28.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xFF20275F))
                .border(1.dp, JesterGold.copy(0.28f), RoundedCornerShape(24.dp))
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
            content = content
        )
    }
}

@Composable
private fun DialogButton(
    text: String,
    backgroundColor: Color,
    contentColor: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(backgroundColor)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onClick() }
            .padding(vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text = text, color = contentColor, fontWeight = FontWeight.Bold, fontSize = 15.sp)
    }
}

private data class ProgressCard(val label: String, val value: String, val supporting: String)

private fun buildProgressCard(currentIndex: Int, securedMoney: Long): ProgressCard = when {
    securedMoney >= 32000L -> ProgressCard("Secured", formatPrize(securedMoney), "Final target: $1M")
    securedMoney >= 1000L -> ProgressCard("Secured", formatPrize(securedMoney), "Next safety net: $32K")
    currentIndex < 5 -> ProgressCard("Next Safety Net", "$1K", "Clear Question 5")
    else -> ProgressCard("Next Safety Net", "$32K", "Clear Question 10")
}

private fun formatDifficulty(difficulty: String): String = when (difficulty.uppercase()) {
    "EASY" -> "EASY ROUND"
    "MEDIUM" -> "MEDIUM ROUND"
    "HARD" -> "HARD ROUND"
    else -> difficulty.replace("_", " ").uppercase()
}

@Composable
private fun TimerRow(progress: Float, durationMs: Long, active: Boolean) {
    val secondsRemaining = (progress * durationMs / 1000).toInt().coerceAtLeast(0)
    val color = when {
        progress > 0.5f -> Color.White.copy(0.55f)
        progress > 0.25f -> Color(0xFFFFEB3B).copy(0.8f)
        else -> Color(0xFFE53935).copy(0.9f)
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        TimerBar(
            progress = progress,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = "${secondsRemaining}s",
            color = if (active) color else Color.White.copy(0.25f),
            fontWeight = FontWeight.Black,
            fontSize = 12.sp,
            modifier = Modifier.width(30.dp),
            textAlign = TextAlign.End
        )
    }
}

private fun formatPrize(amount: Long): String = when {
    amount >= 1_000_000L -> "$${amount / 1_000_000}M"
    amount >= 1_000L -> "$${amount / 1_000}K"
    else -> "$$amount"
}
