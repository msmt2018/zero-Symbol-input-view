/*
 * Copyright (C) 2026 android_zero
 *
 * This file is part of zero-Symbol-input-view.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 */
package com.zerostudio.idea.widget.drawer.navigation

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.distinctUntilChanged

/**
 * Composition-native page host. Page content is composed by HorizontalPager;
 * off-screen composition and disposal are managed by Compose itself.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DrawerPageHost(
    pages: List<DrawerPage>,
    selectedPageId: String?,
    onPageSelected: (DrawerPage) -> Unit,
    modifier: Modifier = Modifier
) {
    // Keep page identity separate from list position. Reordering the same
    // pages must synchronize the pager to the selected ID without treating
    // the old numeric index as a user selection.
    val pageIds = remember(pages) { pages.map { it.id } }
    val pagesById = remember(pages) { pages.associateBy { it.id } }
    val latestPagesById = rememberUpdatedState(pagesById)
    val latestOnPageSelected = rememberUpdatedState(onPageSelected)

    val selectedIndex = pageIds.indexOf(selectedPageId).coerceAtLeast(0)
    val pagerState = rememberPagerState(
        initialPage = selectedIndex.coerceAtMost((pages.size - 1).coerceAtLeast(0)),
        pageCount = { pageIds.size }
    )

    LaunchedEffect(selectedPageId, pageIds) {
        if (pageIds.isNotEmpty()) {
            val target = pageIds.indexOf(selectedPageId).takeIf { it >= 0 } ?: 0
            if (pagerState.settledPage != target) {
                pagerState.animateScrollToPage(target)
            }
        }
    }

    // Observe settled user navigation only. Drop the initial emission whenever
    // page identity changes; that emission describes the previous pager
    // position, not a new user choice in the reordered data set.
    LaunchedEffect(pagerState, pageIds) {
        var skipInitialPosition = true
        snapshotFlow { pagerState.settledPage }
            .distinctUntilChanged()
            .collect { page ->
                if (skipInitialPosition) {
                    skipInitialPosition = false
                } else {
                    val pageId = pageIds.getOrNull(page)
                    val selectedPage = pageId?.let { latestPagesById.value[it] }
                    if (selectedPage != null) {
                        latestOnPageSelected.value(selectedPage)
                    }
                }
            }
    }

    if (pages.isEmpty()) {
        Box(modifier.fillMaxSize())
    } else {
        HorizontalPager(
            state = pagerState,
            modifier = modifier.fillMaxSize(),
            key = { index -> pageIds[index] }
        ) { index ->
            Column(Modifier.fillMaxSize()) {
                pages[index].content.content.invoke(this)
            }
        }
    }
}
