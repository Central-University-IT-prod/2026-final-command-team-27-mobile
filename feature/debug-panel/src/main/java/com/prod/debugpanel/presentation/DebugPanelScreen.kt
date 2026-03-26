package com.prod.debugpanel.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.prod.data.debug.model.DebugDataSource
import com.prod.data.debug.model.DebugDomain
import com.prod.debugpanel.presentation.components.DebugPanelLogsSection
import com.prod.debugpanel.presentation.components.DebugPanelSourceSection
import com.prod.debugpanel.presentation.components.DebugPanelSummarySection
import com.prod.debugpanel.presentation.model.DebugLogFilter
import com.prod.debugpanel.presentation.model.matches
import com.prod.designkit.DesignKitTheme
import com.prod.designkit.components.buttons.DesignKitButton
import com.prod.designkit.components.buttons.DesignKitIconButton
import com.prod.designkit.components.layouts.DesignKitCard
import org.koin.androidx.compose.koinViewModel

@Composable
fun DebugPanelScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DebugPanelViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var selectedFilter by remember { mutableStateOf(DebugLogFilter.ALL) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.onPanelOpened()
    }

    LaunchedEffect(state.snackbarMessage) {
        val message = state.snackbarMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        viewModel.onSnackbarConsumed()
    }

    Scaffold(
        modifier = modifier.testTag(DebugPanelTestTags.SCREEN),
        containerColor = DesignKitTheme.color.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(DesignKitTheme.color.background)
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(DesignKitTheme.spacing.screenHorizontal),
                verticalArrangement = Arrangement.spacedBy(DesignKitTheme.spacing.md)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = DesignKitTheme.spacing.xl),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(DesignKitTheme.spacing.sm)
                ) {
                    DesignKitIconButton(
                        onClick = onBackClick,
                        containerColor = DesignKitTheme.color.surface,
                        contentColor = DesignKitTheme.color.onSurface,
                        modifier = Modifier.testTag(DebugPanelTestTags.BACK_BUTTON)
                    )
                    Column(
                        verticalArrangement = Arrangement.spacedBy(DesignKitTheme.spacing.xxs)
                    ) {
                        Text(
                            text = state.title,
                            style = DesignKitTheme.typography.titleLarge,
                            color = DesignKitTheme.color.onBackground,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.testTag(DebugPanelTestTags.TITLE)
                        )
                        Text(
                            text = "Скрытый экран клиентской диагностики",
                            style = DesignKitTheme.typography.bodySmall,
                            color = DesignKitTheme.color.onSurfaceVariant
                        )
                    }
                }

                DebugPanelSummarySection(items = state.summary)

                DebugPanelSourceSection(
                    domains = state.domains,
                    onSourceSelected = { domainState, source ->
                        viewModel.onSourceSelected(domainState.domain, source)
                    },
                    onJsonPresetSelected = { domainState, presetId ->
                        viewModel.onJsonPresetSelected(domainState.domain, presetId)
                    }
                )

                DesignKitCard(
                    containerColor = DesignKitTheme.color.surface
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(DesignKitTheme.spacing.sm)
                    ) {
                        Text(
                            text = "Быстрые действия",
                            style = DesignKitTheme.typography.titleLarge,
                            color = DesignKitTheme.color.onSurface,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Быстро переключай режимы данных и подготавливай экран к тестовым сценариям.",
                            style = DesignKitTheme.typography.bodySmall,
                            color = DesignKitTheme.color.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(DesignKitTheme.spacing.sm)
                        ) {
                            DesignKitButton(
                                text = "Сбросить источники",
                                onClick = viewModel::onResetOverrides,
                                modifier = Modifier.weight(1f).testTag(DebugPanelTestTags.RESET_BUTTON),
                                containerColor = DesignKitTheme.color.surfaceVariant,
                                contentColor = DesignKitTheme.color.onSurface
                            )
                            DesignKitButton(
                                text = "Включить все моки",
                                onClick = {
                                    DebugDomain.entries.forEach { domain ->
                                        viewModel.onSourceSelected(domain, DebugDataSource.MOCK)
                                    }
                                },
                                modifier = Modifier.weight(1f).testTag(DebugPanelTestTags.ENABLE_MOCKS_BUTTON),
                                containerColor = DesignKitTheme.color.secondary,
                                contentColor = DesignKitTheme.color.onSecondary
                            )
                        }
                    }
                }

                DebugPanelLogsSection(
                    logs = state.logs.filter { selectedFilter.matches(it) },
                    selectedFilter = selectedFilter,
                    onFilterSelected = { selectedFilter = it },
                    onClearLogs = viewModel::onClearLogs
                )

                Text(
                    text = "Панель доступна во всех сборках, но открывается только скрытым жестом по аватарке пользователя.",
                    style = DesignKitTheme.typography.bodySmall,
                    color = DesignKitTheme.color.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = DesignKitTheme.spacing.xl)
                )
            }
        }
    }
}
