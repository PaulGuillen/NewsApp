package com.devpaul.shared.ui.components.organisms

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

@Composable
fun BaseContentLayout(
    modifier: Modifier = Modifier,
    isBodyScrollable: Boolean = true,
    applyImePadding: Boolean = true,
    applyStatusBarsPaddingToHeader: Boolean = true,
    applyNavigationBarsPaddingToFooter: Boolean = true,
    header: @Composable (() -> Unit)? = null,
    body: @Composable () -> Unit,
    footer: @Composable (() -> Unit)? = null,
    floatingActionButton: (@Composable () -> Unit)? = null,
    applyBottomPaddingWhenNoFooter: Boolean = true,
    containerColor: Color = MaterialTheme.colorScheme.background,
) {
    val scrollState = rememberScrollState()
    val topSides = if (applyStatusBarsPaddingToHeader) {
        WindowInsetsSides.Horizontal + WindowInsetsSides.Top
    } else {
        WindowInsetsSides.Horizontal
    }
    val bottomSides = if (applyNavigationBarsPaddingToFooter) {
        WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom
    } else {
        WindowInsetsSides.Horizontal
    }
    val contentSides = topSides + if (applyBottomPaddingWhenNoFooter) {
        WindowInsetsSides.Bottom
    } else {
        WindowInsetsSides.Horizontal
    }

    Scaffold(
        containerColor = containerColor,
        modifier = modifier
            .fillMaxSize()
            .then(if (applyImePadding) Modifier.imePadding() else Modifier),
        contentWindowInsets = WindowInsets.safeDrawing.only(contentSides),
        topBar = {
            header?.let { headerContent ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentHeight()
                        .windowInsetsPadding(WindowInsets.safeDrawing.only(topSides)),
                    contentAlignment = Alignment.Center
                ) {
                    headerContent()
                }
            }
        },
        bottomBar = {
            footer?.let { footerContent ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentHeight()
                        .windowInsetsPadding(WindowInsets.safeDrawing.only(bottomSides)),
                    contentAlignment = Alignment.Center
                ) {
                    footerContent()
                }
            }
        },
        floatingActionButton = {
            floatingActionButton?.invoke()
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
                .then(if (isBodyScrollable) Modifier.verticalScroll(scrollState) else Modifier),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.TopCenter
            ) {
                body()
            }
        }
    }
}
