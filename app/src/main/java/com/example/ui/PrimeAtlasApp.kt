package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoGraph
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Hub
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.ui.screens.AlgebraScreen
import com.example.ui.screens.AtlasScreen
import com.example.ui.screens.ComputeScreen
import com.example.ui.screens.GeometryScreen
import com.example.ui.screens.ResearchScreen
import com.example.ui.theme.PrimeAtlasTheme
import com.example.ui.viewmodel.PrimeAtlasUiState
import com.example.ui.viewmodel.PrimeAtlasViewModel

private data class NavDestination(
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
)

private val Destinations = listOf(
    NavDestination(R.string.nav_atlas, Icons.Rounded.AutoGraph, Icons.Outlined.AutoGraph, "nav_atlas"),
    NavDestination(R.string.nav_algebra, Icons.Rounded.Calculate, Icons.Outlined.Calculate, "nav_algebra"),
    NavDestination(R.string.nav_visuals, Icons.Rounded.Hub, Icons.Outlined.Hub, "nav_visuals"),
    NavDestination(R.string.nav_compute, Icons.Rounded.Memory, Icons.Outlined.Memory, "nav_compute"),
    NavDestination(R.string.nav_research, Icons.Rounded.Science, Icons.Outlined.Science, "nav_research")
)

@Composable
fun PrimeAtlasApp(
    viewModel: PrimeAtlasViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.lastSavedBanner) {
        val msg = state.lastSavedBanner
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSavedBanner()
        }
    }

    BackHandler(enabled = state.selectedTab != 0) {
        viewModel.selectTab(0)
    }

    PrimeAtlasTheme(darkTheme = state.darkTheme) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            val useRail = maxWidth >= 700.dp

            if (useRail) {
                Row(modifier = Modifier.fillMaxSize()) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxHeight()
                            .statusBarsPadding()
                    ) {
                        Destinations.forEachIndexed { idx, dest ->
                            val selected = state.selectedTab == idx
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(idx) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                ),
                                modifier = Modifier.testTag(dest.tag)
                            )
                        }
                    }

                    Scaffold(
                        contentWindowInsets = WindowInsets.safeDrawing,
                        snackbarHost = { SnackbarHost(snackbarHostState) },
                        topBar = {
                            if (state.selectedTab != 0) {
                                CompactSecondaryTopBar(
                                    state = state,
                                    onToggleTheme = viewModel::toggleTheme
                                )
                            }
                        }
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding),
                            contentAlignment = Alignment.TopCenter
                        ) {
                            PrimeAtlasTabContent(
                                state = state,
                                viewModel = viewModel,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .widthIn(max = 800.dp)
                            )
                        }
                    }
                }
            } else {
                Scaffold(
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    topBar = {
                        if (state.selectedTab != 0) {
                            CompactSecondaryTopBar(
                                state = state,
                                onToggleTheme = viewModel::toggleTheme
                            )
                        }
                    },
                    bottomBar = {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 3.dp
                        ) {
                            Destinations.forEachIndexed { idx, dest ->
                                val selected = state.selectedTab == idx
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(idx) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = stringResource(dest.labelRes)
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = stringResource(dest.labelRes),
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                    ),
                                    modifier = Modifier.testTag(dest.tag)
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    PrimeAtlasTabContent(
                        state = state,
                        viewModel = viewModel,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
private fun CompactSecondaryTopBar(
    state: PrimeAtlasUiState,
    onToggleTheme: () -> Unit
) {
    val tabTitle = stringResource(Destinations[state.selectedTab].labelRes)
    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = tabTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (state.isComputing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(12.dp),
                                strokeWidth = 1.8.dp,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Text(
                            text = "N = ${com.example.math.PrimeSieveEngine.formatCompact(state.upperBoundN)}  ·  π = %,d".format(state.dataset.count),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                IconButton(
                    onClick = onToggleTheme,
                    modifier = Modifier.testTag("secondary_toggle_theme_button")
                ) {
                    Icon(
                        imageVector = if (state.darkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                        contentDescription = stringResource(R.string.toggle_theme_cd),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
private fun PrimeAtlasTabContent(
    state: PrimeAtlasUiState,
    viewModel: PrimeAtlasViewModel,
    modifier: Modifier = Modifier
) {
    Crossfade(
        targetState = state.selectedTab,
        animationSpec = tween(durationMillis = 200),
        label = "prime_atlas_tab_crossfade",
        modifier = modifier
    ) { tab ->
        when (tab) {
            0 -> AtlasScreen(
                state = state,
                onSelectUpperBound = viewModel::setUpperBound,
                onToggleTheme = viewModel::toggleTheme,
                onSelectWindowWidth = viewModel::setWindowWidth,
                onSelectModulo = viewModel::setModuloN,
                onSelectQuadraticPrime = viewModel::setQuadraticModPrime,
                onSelectArithmeticProgression = viewModel::setArithmeticProgression,
                onSelectZetaZeros = viewModel::setZetaZeroCount,
                onSelectMultiplicativeLimit = viewModel::setMultiplicativeLimit,
                onSaveNotebook = { mod, title, params, formula, res ->
                    viewModel.saveNotebookEntry(mod, title, params, formula, res)
                }
            )
            1 -> AlgebraScreen(
                state = state,
                onUpdateModularLab = viewModel::updateModularLab,
                onSelectQuadraticField = viewModel::selectQuadraticField,
                onUpdateEllipticCurve = viewModel::updateEllipticCurve,
                onUpdatePAdic = viewModel::updatePAdic,
                onSelectCyclotomicN = viewModel::selectCyclotomicN,
                onSaveNotebook = { mod, title, params, formula, res ->
                    viewModel.saveNotebookEntry(mod, title, params, formula, res)
                }
            )
            2 -> GeometryScreen(
                state = state,
                onSelectModularPlotMod = viewModel::setModularPlotMod
            )
            3 -> ComputeScreen(
                state = state,
                onSetGoldbachTarget = viewModel::setGoldbachTarget,
                onSetConstellationOffsets = viewModel::setConstellationOffsets,
                onRunFactorization = viewModel::runFactorization,
                onRunSieveBenchmarks = viewModel::runSieveBenchmarks,
                onRunPrimalityBenchmark = viewModel::runLiveBenchmark,
                onToggleAllowedDigit = viewModel::toggleAllowedDigit,
                onSelectDigitPreset = viewModel::setAllowedDigitPreset,
                onSelectBase = viewModel::setSelectedBase,
                onSelectHammingWeight = viewModel::setSelectedHammingWeight,
                onSaveNotebook = { mod, title, params, formula, res ->
                    viewModel.saveNotebookEntry(mod, title, params, formula, res)
                }
            )
            else -> ResearchScreen(
                state = state,
                onRunConjectures = viewModel::runConjectureTests,
                onSaveNotebook = viewModel::saveNotebookEntry,
                onDeleteNotebookEntry = viewModel::deleteNotebookEntry,
                onBuildMarkdownReport = viewModel::buildNotebookMarkdownReport,
                onUpdateFilterQuery = viewModel::updateFilterQuery,
                onResetFilters = viewModel::resetFilters,
                onJumpToTab = viewModel::selectTab
            )
        }
    }
}
