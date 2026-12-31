package com.tengwear.calculator

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.wear.compose.material3.Text
import com.tengwear.calculator.logic.CalculatorViewModel
import com.tengwear.calculator.logic.RecentFeatures
import com.tengwear.calculator.logic.SettingsViewModel
import com.tengwear.calculator.ui.AboutScreen
import com.tengwear.calculator.ui.CalculatorScreen
import com.tengwear.calculator.ui.ChemistryBalanceScreen
import com.tengwear.calculator.ui.ChemistryCalcScreen
import com.tengwear.calculator.ui.DerivativeScreen
import com.tengwear.calculator.ui.EggScreen
import com.tengwear.calculator.ui.EquationSolverScreen
import com.tengwear.calculator.ui.EquationSystemScreen
import com.tengwear.calculator.ui.ExtensionScreen
import com.tengwear.calculator.ui.FunctionPlotScreen
import com.tengwear.calculator.ui.HistoryScreen
import com.tengwear.calculator.ui.InequalityScreen
import com.tengwear.calculator.ui.InequalitySystemScreen
import com.tengwear.calculator.ui.IntegralScreen
import com.tengwear.calculator.ui.LocalScreenStyle
import com.tengwear.calculator.ui.MonotonicityScreen
import com.tengwear.calculator.ui.NotesScreen
import com.tengwear.calculator.ui.NumberBaseScreen
import com.tengwear.calculator.ui.NumberChineseScreen
import com.tengwear.calculator.ui.PeriodicTableScreen
import com.tengwear.calculator.ui.RegressionScreen
import com.tengwear.calculator.ui.ScreenStyle
import com.tengwear.calculator.ui.ScreenStyleScreen
import com.tengwear.calculator.ui.ScientificCalcScreen
import com.tengwear.calculator.ui.ScientificNotationScreen
import com.tengwear.calculator.ui.SettingsOrderScreen
import com.tengwear.calculator.ui.SettingsScreen
import com.tengwear.calculator.ui.TemplatesScreen
import com.tengwear.calculator.ui.UnitConverterScreen
import com.tengwear.calculator.ui.ValenceScreen
import com.tengwear.calculator.ui.KinshipScreen
import com.tengwear.calculator.ui.ColorThemeScreen
import com.tengwear.calculator.ui.theme.calcPaletteById
import com.tengwear.calculator.ui.rememberWearListState
import com.tengwear.calculator.ui.theme.JiSuanQiTheme
import com.tengwear.calculator.ui.theme.md_primary
import kotlinx.coroutines.delay

private const val SCREEN_CALCULATOR         = "calculator"
private const val SCREEN_SETTINGS           = "settings"
private const val SCREEN_SETTINGS_ORDER     = "settings_order"
private const val SCREEN_SCREEN_STYLE       = "screen_style"
private const val SCREEN_COLOR_THEME        = "color_theme"
private const val SCREEN_ABOUT              = "about"
private const val SCREEN_EXTENSION          = "extension"
private const val SCREEN_HISTORY            = "history"
private const val SCREEN_NOTES              = "notes"
private const val SCREEN_TEMPLATES          = "templates"
private const val SCREEN_PLOT               = "plot"
private const val SCREEN_EQUATION           = "equation"
private const val SCREEN_SYSTEM             = "system"
private const val SCREEN_INEQUALITY         = "inequality"
private const val SCREEN_INEQUALITY_SYSTEM  = "inequality_system"
private const val SCREEN_MONOTONICITY       = "monotonicity"
private const val SCREEN_DERIVATIVE         = "derivative"
private const val SCREEN_INTEGRAL           = "integral"
private const val SCREEN_REGRESSION         = "regression"
private const val SCREEN_SCIENTIFIC         = "scientific"
private const val SCREEN_SCIENTIFIC_CALC    = "scientific_calc"
private const val SCREEN_NUMBER_CHINESE     = "number_chinese"
private const val SCREEN_NUMBER_BASE        = "number_base"
private const val SCREEN_UNIT_CONVERTER     = "unit_converter"
private const val SCREEN_CHEMISTRY          = "chemistry"
private const val SCREEN_CHEM_CALC          = "chem_calc"
private const val SCREEN_PERIODIC_TABLE     = "periodic_table"
private const val SCREEN_VALENCE            = "valence"
private const val SCREEN_KINSHIP            = "kinship"
private const val SCREEN_EGG_UPPER          = "egg_upper"
private const val SCREEN_EGG_LOWER          = "egg_lower"

/** 功能拓展里可以进入、也允许被小组件直接打开/记录的二级页面。 */
private val FEATURE_SCREENS: Set<String> = setOf(
    SCREEN_HISTORY, SCREEN_NOTES, SCREEN_TEMPLATES, SCREEN_PLOT,
    SCREEN_EQUATION, SCREEN_SYSTEM, SCREEN_INEQUALITY, SCREEN_INEQUALITY_SYSTEM,
    SCREEN_MONOTONICITY, SCREEN_DERIVATIVE, SCREEN_INTEGRAL, SCREEN_REGRESSION,
    SCREEN_SCIENTIFIC, SCREEN_SCIENTIFIC_CALC, SCREEN_NUMBER_CHINESE,
    SCREEN_NUMBER_BASE, SCREEN_UNIT_CONVERTER, SCREEN_CHEMISTRY,
    SCREEN_CHEM_CALC, SCREEN_PERIODIC_TABLE, SCREEN_VALENCE, SCREEN_KINSHIP
)

/** 小组件可直达的页面：最近功能 + 「全部功能」入口。 */
private val WIDGET_TARGET_SCREENS: Set<String> = FEATURE_SCREENS + RecentFeatures.FEATURE_ALL

private fun screenDepth(screen: String): Int = when (screen) {
    SCREEN_CALCULATOR -> 0
    SCREEN_SETTINGS, SCREEN_EXTENSION -> 1
    else -> 2
}

private enum class NavDir { H_FORWARD, H_BACKWARD, V_FROM_TOP, V_FROM_BOTTOM }

private fun navDirection(from: String, to: String): NavDir {
    if (from == SCREEN_CALCULATOR && to == SCREEN_SETTINGS) return NavDir.V_FROM_TOP
    if (from == SCREEN_SETTINGS && to == SCREEN_CALCULATOR) return NavDir.V_FROM_BOTTOM
    if (from == SCREEN_CALCULATOR && to == SCREEN_EXTENSION) return NavDir.V_FROM_BOTTOM
    if (from == SCREEN_EXTENSION && to == SCREEN_CALCULATOR) return NavDir.V_FROM_TOP
    return if (screenDepth(to) >= screenDepth(from)) NavDir.H_FORWARD else NavDir.H_BACKWARD
}

private fun backTarget(screen: String): String = when (screen) {
    SCREEN_SETTINGS          -> SCREEN_CALCULATOR
    SCREEN_SETTINGS_ORDER    -> SCREEN_SETTINGS
    SCREEN_SCREEN_STYLE      -> SCREEN_SETTINGS
    SCREEN_COLOR_THEME       -> SCREEN_SETTINGS
    SCREEN_ABOUT             -> SCREEN_SETTINGS
    SCREEN_EXTENSION         -> SCREEN_CALCULATOR
    SCREEN_HISTORY           -> SCREEN_EXTENSION
    SCREEN_NOTES             -> SCREEN_EXTENSION
    SCREEN_TEMPLATES         -> SCREEN_EXTENSION
    SCREEN_PLOT              -> SCREEN_EXTENSION
    SCREEN_EQUATION          -> SCREEN_EXTENSION
    SCREEN_SYSTEM            -> SCREEN_EXTENSION
    SCREEN_INEQUALITY        -> SCREEN_EXTENSION
    SCREEN_INEQUALITY_SYSTEM -> SCREEN_EXTENSION
    SCREEN_MONOTONICITY      -> SCREEN_EXTENSION
    SCREEN_DERIVATIVE        -> SCREEN_EXTENSION
    SCREEN_INTEGRAL          -> SCREEN_EXTENSION
    SCREEN_REGRESSION        -> SCREEN_EXTENSION
    SCREEN_SCIENTIFIC        -> SCREEN_EXTENSION
    SCREEN_SCIENTIFIC_CALC   -> SCREEN_EXTENSION
    SCREEN_NUMBER_CHINESE    -> SCREEN_EXTENSION
    SCREEN_NUMBER_BASE       -> SCREEN_EXTENSION
    SCREEN_UNIT_CONVERTER    -> SCREEN_EXTENSION
    SCREEN_CHEMISTRY         -> SCREEN_EXTENSION
    SCREEN_CHEM_CALC         -> SCREEN_EXTENSION
    SCREEN_PERIODIC_TABLE    -> SCREEN_EXTENSION
    SCREEN_VALENCE           -> SCREEN_EXTENSION
    SCREEN_KINSHIP           -> SCREEN_EXTENSION
    SCREEN_EGG_UPPER         -> SCREEN_CHEMISTRY
    SCREEN_EGG_LOWER         -> SCREEN_CHEMISTRY
    else                     -> SCREEN_CALCULATOR
}

class MainActivity : ComponentActivity() {

    /** 小组件点击后带进来的目标功能；消费后置空，允许再次点击同一个功能。 */
    private var pendingFeature by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // 只在真正新建时消费小组件参数；配置变更/进程恢复交给 rememberSaveable 的 screen。
        pendingFeature = if (savedInstanceState == null) {
            intent.getStringExtra(RecentFeatures.EXTRA_FEATURE)
        } else {
            null
        }
        setContent {
            JiSuanQiTheme {
                AppRoot(
                    pendingFeature = pendingFeature,
                    onPendingFeatureConsumed = { pendingFeature = null },
                    onFinish = { finish() }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        pendingFeature = intent.getStringExtra(RecentFeatures.EXTRA_FEATURE)
    }
}

@Composable
private fun AppRoot(
    pendingFeature: String?,
    onPendingFeatureConsumed: () -> Unit,
    onFinish: () -> Unit
) {
    val settingsViewModel: SettingsViewModel = viewModel()
    val calcViewModel: CalculatorViewModel = viewModel()
    val context = LocalContext.current

    LifecycleEventEffect(Lifecycle.Event.ON_STOP) {
        calcViewModel.onAppBackground()
    }

    val hasPendingFeature = pendingFeature?.let { it in WIDGET_TARGET_SCREENS } == true

    var showIntro by remember {
        // 从小组件直接进入功能时不展示首次启动引导，避免多等 4 秒。
        mutableStateOf(!hasPendingFeature && !settingsViewModel.isFirstLaunchShown())
    }
    LaunchedEffect(hasPendingFeature) {
        if (hasPendingFeature) {
            settingsViewModel.markFirstLaunchShown()
            showIntro = false
        }
    }
    if (showIntro) {
        FirstLaunchIntro(onDismiss = {
            settingsViewModel.markFirstLaunchShown()
            showIntro = false
        })
        return
    }

    var screen by rememberSaveable {
        mutableStateOf(pendingFeature?.takeIf { it in WIDGET_TARGET_SCREENS } ?: SCREEN_CALCULATOR)
    }
    var plotExpression by rememberSaveable { mutableStateOf("sin(x)") }
    var plotXRange by rememberSaveable { mutableFloatStateOf(10f) }

    val extensionListState = rememberWearListState()
    val aboutListState = rememberWearListState()
    val settingsListState = rememberWearListState()
    val pendingExit = remember { mutableStateOf(false) }

    // 屏幕样式：Auto 跟随系统 isScreenRound；Round / Square 可手动覆盖。
    val isScreenRound = LocalConfiguration.current.isScreenRound
    val effectiveScreenStyle = settingsViewModel.screenStyle.resolve(isScreenRound)

    // 小组件点击：直接跳到对应功能页；消费后清空，允许再次打开同一个功能。
    LaunchedEffect(pendingFeature) {
        val feature = pendingFeature ?: return@LaunchedEffect
        if (feature == RecentFeatures.FEATURE_ALL) {
            pendingExit.value = false
            screen = SCREEN_EXTENSION
        } else if (feature in FEATURE_SCREENS) {
            pendingExit.value = false
            if (feature == SCREEN_HISTORY) calcViewModel.commitSession()
            screen = feature
        }
        onPendingFeatureConsumed()
    }

    val currentScreenState = rememberUpdatedState(screen)
    val blockSwipeExitState = rememberUpdatedState(settingsViewModel.blockSwipeExit)

    BackHandler(enabled = true) {
        if (blockSwipeExitState.value) return@BackHandler

        val current = currentScreenState.value
        if (current != SCREEN_CALCULATOR) {
            pendingExit.value = false
            screen = backTarget(current)
            return@BackHandler
        }

        if (!pendingExit.value) {
            pendingExit.value = true
        } else {
            calcViewModel.onAppBackground()
            onFinish()
        }
    }

    CompositionLocalProvider(LocalScreenStyle provides effectiveScreenStyle) {
    AnimatedContent(
        targetState = screen,
        contentKey = { it },
        transitionSpec = {
            val dir = navDirection(initialState, targetState)
            val slideSpec = tween<IntOffset>(durationMillis = 260)
            val fadeSpec = tween<Float>(durationMillis = 220)
            when (dir) {
                NavDir.V_FROM_TOP ->
                    (slideInVertically(slideSpec) { full -> -full } + fadeIn(fadeSpec)) togetherWith
                            (slideOutVertically(slideSpec) { full -> full } + fadeOut(fadeSpec))
                NavDir.V_FROM_BOTTOM ->
                    (slideInVertically(slideSpec) { full -> full } + fadeIn(fadeSpec)) togetherWith
                            (slideOutVertically(slideSpec) { full -> -full } + fadeOut(fadeSpec))
                NavDir.H_FORWARD ->
                    (slideInHorizontally(slideSpec) { full -> full / 2 } + fadeIn(fadeSpec)) togetherWith
                            (slideOutHorizontally(slideSpec) { full -> -full / 3 } + fadeOut(fadeSpec))
                NavDir.H_BACKWARD ->
                    (slideInHorizontally(slideSpec) { full -> -full / 3 } + fadeIn(fadeSpec)) togetherWith
                            (slideOutHorizontally(slideSpec) { full -> full / 2 } + fadeOut(fadeSpec))
            }
        },
        label = "screen_transition"
    ) { currentScreen ->
        // 进入任何一个功能拓展页都记一笔，供腕启小组件显示「最近使用」。
        LaunchedEffect(currentScreen) {
            if (currentScreen in FEATURE_SCREENS) {
                RecentFeatures.record(context, currentScreen)
            }
        }

        when (currentScreen) {
            SCREEN_SETTINGS -> SettingsScreen(
                columnState = settingsListState,
                scaleFactor = settingsViewModel.scaleFactor,
                hapticEnabled = settingsViewModel.hapticEnabled,
                blockSwipeExit = settingsViewModel.blockSwipeExit,
                onIncrease = settingsViewModel::increaseScale,
                onDecrease = settingsViewModel::decreaseScale,
                onReset = settingsViewModel::resetScale,
                onToggleHaptic = settingsViewModel::toggleHaptic,
                onToggleBlockSwipeExit = settingsViewModel::toggleBlockSwipeExit,
                onOpenOrder = {
                    pendingExit.value = false
                    screen = SCREEN_SETTINGS_ORDER
                },
                onOpenAbout = {
                    pendingExit.value = false
                    screen = SCREEN_ABOUT
                },
                screenStyleName = settingsViewModel.screenStyle.displayName,
                onOpenScreenStyle = {
                    pendingExit.value = false
                    screen = SCREEN_SCREEN_STYLE
                },
                colorThemeName = calcPaletteById(settingsViewModel.colorTheme).displayName,
                onOpenColorTheme = {
                    pendingExit.value = false
                    screen = SCREEN_COLOR_THEME
                },
                onDismiss = {
                    pendingExit.value = false
                    screen = SCREEN_CALCULATOR
                }
            )

            SCREEN_SETTINGS_ORDER -> SettingsOrderScreen(
                order = settingsViewModel.currentEffectiveOrder(),
                onMoveUp = settingsViewModel::moveExtensionUp,
                onMoveDown = settingsViewModel::moveExtensionDown,
                onReset = settingsViewModel::resetExtensionOrder,
                onDismiss = {
                    pendingExit.value = false
                    screen = SCREEN_SETTINGS
                }
            )

            SCREEN_SCREEN_STYLE -> ScreenStyleScreen(
                screenStyle = settingsViewModel.screenStyle,
                isScreenRound = isScreenRound,
                onSelect = settingsViewModel::updateScreenStyle,
                onDismiss = {
                    pendingExit.value = false
                    screen = SCREEN_SETTINGS
                }
            )

            SCREEN_COLOR_THEME -> ColorThemeScreen(
                paletteId = settingsViewModel.colorTheme,
                onSelect = settingsViewModel::updateColorTheme,
                onDismiss = {
                    pendingExit.value = false
                    screen = SCREEN_SETTINGS
                }
            )

            SCREEN_ABOUT -> AboutScreen(
                columnState = aboutListState,
                onDismiss = {
                    pendingExit.value = false
                    screen = SCREEN_SETTINGS
                }
            )

            SCREEN_EXTENSION -> ExtensionScreen(
                order = settingsViewModel.currentEffectiveOrder(),
                columnState = extensionListState,
                onOpenHistory = {
                    pendingExit.value = false
                    calcViewModel.commitSession()
                    screen = SCREEN_HISTORY
                },
                onOpenNotes = { pendingExit.value = false; screen = SCREEN_NOTES },
                onOpenTemplates = { pendingExit.value = false; screen = SCREEN_TEMPLATES },
                onOpenPlot = { pendingExit.value = false; screen = SCREEN_PLOT },
                onOpenEquation = { pendingExit.value = false; screen = SCREEN_EQUATION },
                onOpenSystem = { pendingExit.value = false; screen = SCREEN_SYSTEM },
                onOpenInequality = { pendingExit.value = false; screen = SCREEN_INEQUALITY },
                onOpenInequalitySystem = { pendingExit.value = false; screen = SCREEN_INEQUALITY_SYSTEM },
                onOpenMonotonicity = { pendingExit.value = false; screen = SCREEN_MONOTONICITY },
                onOpenDerivative = { pendingExit.value = false; screen = SCREEN_DERIVATIVE },
                onOpenIntegral = { pendingExit.value = false; screen = SCREEN_INTEGRAL },
                onOpenRegression = { pendingExit.value = false; screen = SCREEN_REGRESSION },
                onOpenScientific = { pendingExit.value = false; screen = SCREEN_SCIENTIFIC },
                onOpenScientificCalc = { pendingExit.value = false; screen = SCREEN_SCIENTIFIC_CALC },
                onOpenNumberChinese = { pendingExit.value = false; screen = SCREEN_NUMBER_CHINESE },
                onOpenNumberBase = { pendingExit.value = false; screen = SCREEN_NUMBER_BASE },
                onOpenUnitConverter = { pendingExit.value = false; screen = SCREEN_UNIT_CONVERTER },
                onOpenChemistry = { pendingExit.value = false; screen = SCREEN_CHEMISTRY },
                onOpenChemCalc = { pendingExit.value = false; screen = SCREEN_CHEM_CALC },
                onOpenPeriodicTable = { pendingExit.value = false; screen = SCREEN_PERIODIC_TABLE },
                onOpenValence = { pendingExit.value = false; screen = SCREEN_VALENCE },
                onOpenKinship = { pendingExit.value = false; screen = SCREEN_KINSHIP },
                onDismiss = {
                    pendingExit.value = false
                    screen = SCREEN_CALCULATOR
                }
            )

            SCREEN_HISTORY -> HistoryScreen(
                historyGroups = calcViewModel.historyGroups,
                onInsertResult = { r ->
                    pendingExit.value = false
                    calcViewModel.insertResult(r)
                    screen = SCREEN_CALCULATOR
                },
                onInsertExpression = { e ->
                    pendingExit.value = false
                    calcViewModel.insertExpression(e)
                    screen = SCREEN_CALCULATOR
                },
                onInsertGroup = { g ->
                    pendingExit.value = false
                    calcViewModel.insertGroup(g)
                    screen = SCREEN_CALCULATOR
                },
                onClearHistory = calcViewModel::clearAllHistory,
                onDismiss = {
                    pendingExit.value = false
                    screen = SCREEN_EXTENSION
                }
            )

            SCREEN_NOTES -> NotesScreen(
                onDismiss = {
                    pendingExit.value = false
                    screen = SCREEN_EXTENSION
                }
            )

            SCREEN_TEMPLATES -> TemplatesScreen(
                onDismiss = {
                    pendingExit.value = false
                    screen = SCREEN_EXTENSION
                }
            )

            SCREEN_PLOT -> FunctionPlotScreen(
                expression = plotExpression,
                onExpressionChange = { plotExpression = it },
                xRange = plotXRange,
                onXRangeChange = { plotXRange = it },
                scaleFactor = settingsViewModel.scaleFactor,
                onDismiss = {
                    pendingExit.value = false
                    screen = SCREEN_EXTENSION
                }
            )

            SCREEN_EQUATION -> EquationSolverScreen(
                onDismiss = { pendingExit.value = false; screen = SCREEN_EXTENSION }
            )

            SCREEN_SYSTEM -> EquationSystemScreen(
                onDismiss = { pendingExit.value = false; screen = SCREEN_EXTENSION }
            )

            SCREEN_INEQUALITY -> InequalityScreen(
                onDismiss = { pendingExit.value = false; screen = SCREEN_EXTENSION }
            )

            SCREEN_INEQUALITY_SYSTEM -> InequalitySystemScreen(
                onDismiss = { pendingExit.value = false; screen = SCREEN_EXTENSION }
            )

            SCREEN_MONOTONICITY -> MonotonicityScreen(
                onDismiss = { pendingExit.value = false; screen = SCREEN_EXTENSION }
            )

            SCREEN_DERIVATIVE -> DerivativeScreen(
                onDismiss = { pendingExit.value = false; screen = SCREEN_EXTENSION }
            )

            SCREEN_INTEGRAL -> IntegralScreen(
                onDismiss = { pendingExit.value = false; screen = SCREEN_EXTENSION }
            )

            SCREEN_REGRESSION -> RegressionScreen(
                onDismiss = { pendingExit.value = false; screen = SCREEN_EXTENSION }
            )

            SCREEN_SCIENTIFIC -> ScientificNotationScreen(
                onDismiss = { pendingExit.value = false; screen = SCREEN_EXTENSION }
            )

            SCREEN_SCIENTIFIC_CALC -> ScientificCalcScreen(
                scaleFactor = settingsViewModel.scaleFactor,
                onDismiss = { pendingExit.value = false; screen = SCREEN_EXTENSION }
            )

            SCREEN_NUMBER_CHINESE -> NumberChineseScreen(
                onDismiss = { pendingExit.value = false; screen = SCREEN_EXTENSION }
            )

            SCREEN_NUMBER_BASE -> NumberBaseScreen(
                onDismiss = { pendingExit.value = false; screen = SCREEN_EXTENSION }
            )

            SCREEN_UNIT_CONVERTER -> UnitConverterScreen(
                onDismiss = { pendingExit.value = false; screen = SCREEN_EXTENSION }
            )

            SCREEN_CHEMISTRY -> ChemistryBalanceScreen(
                onDismiss = { pendingExit.value = false; screen = SCREEN_EXTENSION },
                onOpenEggUpper = {
                    pendingExit.value = false
                    screen = SCREEN_EGG_UPPER
                },
                onOpenEggLower = {
                    pendingExit.value = false
                    screen = SCREEN_EGG_LOWER
                }
            )

            SCREEN_CHEM_CALC -> ChemistryCalcScreen(
                onDismiss = { pendingExit.value = false; screen = SCREEN_EXTENSION }
            )

            SCREEN_PERIODIC_TABLE -> PeriodicTableScreen(
                onDismiss = { pendingExit.value = false; screen = SCREEN_EXTENSION }
            )

            SCREEN_VALENCE -> ValenceScreen(
                onDismiss = { pendingExit.value = false; screen = SCREEN_EXTENSION }
            )

            SCREEN_KINSHIP -> KinshipScreen(
                onDismiss = { pendingExit.value = false; screen = SCREEN_EXTENSION }
            )

            SCREEN_EGG_UPPER -> EggScreen(
                variant = 0,
                onDismiss = {
                    pendingExit.value = false
                    screen = SCREEN_CHEMISTRY
                }
            )

            SCREEN_EGG_LOWER -> EggScreen(
                variant = 1,
                onDismiss = {
                    pendingExit.value = false
                    screen = SCREEN_CHEMISTRY
                }
            )

            else -> CalculatorScreen(
                viewModel = calcViewModel,
                scaleFactor = settingsViewModel.scaleFactor,
                hapticEnabled = settingsViewModel.hapticEnabled,
                onSwipeDown = {
                    pendingExit.value = false
                    screen = SCREEN_SETTINGS
                },
                onSwipeUp = {
                    pendingExit.value = false
                    screen = SCREEN_EXTENSION
                }
            )
        }
    }
    }
}

@Composable
private fun FirstLaunchIntro(onDismiss: () -> Unit) {
    LaunchedEffect(Unit) {
        delay(4000)
        onDismiss()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .clickable { onDismiss() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "上下左右滑一滑，\n发现新大陆哟",
            color = md_primary,
            fontSize = 20.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 24.dp)
        )
    }
}

// ============ Preview ============

@androidx.compose.ui.tooling.preview.Preview(
    showBackground = true,
    backgroundColor = 0xFF111318L,
    name = "FirstLaunchIntro"
)
@Composable
private fun FirstLaunchIntroPreview() {
    JiSuanQiTheme { FirstLaunchIntro(onDismiss = {}) }
}