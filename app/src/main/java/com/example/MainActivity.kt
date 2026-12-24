package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.CredentialManager
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.attemptAutoSignIn
import com.example.model.Screen
import com.example.ui.BlixoraViewModel
import com.example.ui.components.GiftCodeCelebrationModal
import com.example.ui.screens.GamePlayScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LevelSelectScreen
import com.example.ui.screens.RecordsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.BlixoraTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BlixoraTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    BlixoraApp()
                }
            }
        }
    }
}

@Composable
fun BlixoraApp(
    viewModel: BlixoraViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    // Automatically play background music when app is visible and pause when backgrounded
    DisposableEffect(lifecycleOwner, viewModel) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> viewModel.onAppForeground()
                Lifecycle.Event.ON_PAUSE -> viewModel.onAppBackground()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
            viewModel.onAppForeground()
        }
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            viewModel.onAppBackground()
        }
    }

    // Keep ViewModel synced with Firebase Auth state (no anonymous auth; Google Sign-In only)
    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            viewModel.onAuthStateChanged(auth.currentUser?.uid)
        }
        try {
            Firebase.auth.addAuthStateListener(listener)
        } catch (_: Exception) {
        }
        onDispose {
            try {
                Firebase.auth.removeAuthStateListener(listener)
            } catch (_: Exception) {
            }
        }
    }

    // Attempt silent Google auto sign-in for previously authorized accounts
    LaunchedEffect(Unit) {
        try {
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                scope = scope,
                onAuthSuccess = { viewModel.onAuthStateChanged(Firebase.auth.currentUser?.uid) },
                onUnauthenticated = { viewModel.onAuthStateChanged(null) }
            )
        } catch (_: Exception) {
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
    when (state.currentScreen) {
        Screen.HOME -> {
            HomeScreen(
                classicHighScore = state.classicHighScore,
                totalAdventureScore = state.totalAdventureScore,
                totalStars = state.totalStars,
                unlockedLevel = state.unlockedLevel,
                playerAlias = state.playerAlias,
                difficultyMode = state.difficultyMode,
                animationLevel = state.animationLevel,
                isCloudSignedIn = state.isSignedIn,
                coins = state.coins,
                dailyStreakDay = state.dailyStreakDay,
                canClaimDaily = state.canClaimDaily,
                dailyChallengeCompletedToday = state.dailyChallengeCompletedToday,
                hasClaimableMission = state.hasClaimableMission,
                hasSavedMatch = state.hasSavedMatch,
                claimedMissions = state.claimedMissions,
                metaSnapshot = state.metaSnapshot,
                selectedBlockStyle = state.blockStyle,
                unlockedBlockStyles = state.unlockedBlockStyles,
                selectedCharacterSkin = state.characterSkin,
                unlockedSkins = state.unlockedSkins,
                selectedBoardTheme = state.boardTheme,
                unlockedRealms = state.unlockedRealms,
                powerUps = state.powerUps,
                rewardToast = state.lastRewardToast,
                isRedeemingGiftCode = state.isRedeemingGiftCode,
                giftCodeFeedback = state.giftCodeFeedback,
                giftCodeSuccess = state.giftCodeSuccess,
                onStartClassic = { viewModel.startClassicGame() },
                onContinueSavedGame = { viewModel.continueSavedGame() },
                onStartDailyChallenge = { viewModel.startDailyChallenge() },
                onClaimDailyReward = { viewModel.claimDailyReward() },
                onClaimMission = { viewModel.claimMission(it) },
                onSelectOrUnlockBlockStyle = { viewModel.selectOrUnlockBlockStyle(it) },
                onSelectOrUnlockSkin = { viewModel.selectOrUnlockCharacterSkin(it) },
                onSelectOrUnlockRealm = { viewModel.selectOrUnlockBoardTheme(it) },
                onBuyPowerUp = { viewModel.buyPowerUp(it) },
                onRedeemGiftCode = { viewModel.redeemGiftCode(it) },
                onClearGiftCodeFeedback = { viewModel.clearGiftCodeFeedback() },
                onGoToAdventure = { viewModel.navigateTo(Screen.LEVEL_SELECT) },
                onGoToRecords = { viewModel.navigateTo(Screen.RECORDS) },
                onGoToSettings = { viewModel.navigateTo(Screen.SETTINGS) }
            )
        }

        Screen.LEVEL_SELECT -> {
            LevelSelectScreen(
                unlockedLevel = state.unlockedLevel,
                totalStars = state.totalStars,
                levelStarsMap = state.levelStarsMap,
                currentBoardTheme = state.boardTheme,
                unlockedRealms = state.unlockedRealms,
                coins = state.coins,
                animationLevel = state.animationLevel,
                onApplyBoardTheme = { theme -> viewModel.selectOrUnlockBoardTheme(theme) },
                onLevelSelected = { levelId ->
                    viewModel.startAdventureLevel(levelId)
                },
                onBack = { viewModel.navigateTo(Screen.HOME) }
            )
        }

        Screen.GAMEPLAY -> {
            GamePlayScreen(viewModel = viewModel)
        }

        Screen.RECORDS -> {
            RecordsScreen(
                state = state,
                onSyncNow = { viewModel.syncAndMergeCloudNow() },
                onRerollAlias = { viewModel.rerollPlayerAlias() },
                onSelectSort = { sort -> viewModel.setLeaderboardSort(sort) },
                onAuthChanged = { uid -> viewModel.onAuthStateChanged(uid) },
                onDetachListenersBeforeSignOut = { viewModel.detachCloudListenersBeforeSignOut() },
                onDeleteCloudData = { onDone -> viewModel.deleteCloudDataAndReset(onDone) },
                onBack = { viewModel.navigateTo(Screen.HOME) }
            )
        }

        Screen.SETTINGS -> {
            SettingsScreen(
                state = state,
                onToggleSound = { viewModel.toggleSound() },
                onToggleMusic = { viewModel.toggleMusic() },
                onSetMusicVolume = { viewModel.setMusicVolume(it) },
                onToggleHaptic = { viewModel.toggleHaptic() },
                onSetDifficulty = { viewModel.setDifficultyMode(it) },
                onSetBoardTheme = { viewModel.setBoardTheme(it) },
                onToggleGhostPreview = { viewModel.toggleGhostPreview() },
                onToggleGridCoords = { viewModel.toggleGridCoords() },
                onToggleParticles = { viewModel.toggleParticles() },
                onSetAnimationLevel = { viewModel.setAnimationLevel(it) },
                onToggleCloudPublic = { viewModel.toggleCloudLeaderboardPublic() },
                onToggleAutoSync = { viewModel.toggleAutoCloudSync() },
                onRerollAlias = { viewModel.rerollPlayerAlias() },
                onOpenRecords = { viewModel.navigateTo(Screen.RECORDS) },
                onResetProgress = { viewModel.resetProgress() },
                onRedeemGiftCode = { viewModel.redeemGiftCode(it) },
                onClearGiftCodeFeedback = { viewModel.clearGiftCodeFeedback() },
                onBack = { viewModel.navigateTo(Screen.HOME) }
            )
        }
    }

    state.pendingGiftCelebration?.let { celebrationReward ->
        GiftCodeCelebrationModal(
            reward = celebrationReward,
            onPlaySfx = { cue -> viewModel.playGiftSfx(cue) },
            onDismiss = { viewModel.dismissGiftCelebration() }
        )
    }
    }
}
