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
package com.zerostudio.idea.widget.editor.symbolinput

import android.content.Context
import android.util.AttributeSet
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator

/**
 * 底部抽屉 + 分页容器的基础抽象组件。
 *
 * 该类用于兼容仍需要 TabLayout + ViewPager2 形态的场景，
 * 同时将布局改为纯代码创建，避免依赖外部 XML 结构。
 *
 * 抽屉绑定只负责同步 BottomSheetBehavior 的展开进度，不接管宿主的触摸事件、
 * 拖动手势或符号管理逻辑。
 *
 * @author android_zero
 * @github msmt2018/zero-Symbol-input-view
 */
abstract class BottomSheetTabPagerContainer @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : FrameLayout(context, attrs, defStyleAttr) {

    protected val viewPager: ViewPager2
    protected val tabLayout: TabLayout
    protected val tabRow: View

    private var tabMediator: TabLayoutMediator? = null
    private var boundTabTitles: List<String>? = null
    private var bottomSheetView: View? = null
    private var bottomSheetBehavior: BottomSheetBehavior<View>? = null
    private var registeredBottomSheetCallback: BottomSheetBehavior.BottomSheetCallback? = null
    private var isBottomSheetCallbackRegistered = false
    private var initialCollapsePending = false
    private var pendingInitialCollapse: Runnable? = null

    init {
        val root = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
        }
        tabLayout = TabLayout(context).apply {
            layoutParams = LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, dp(44))
            tabMode = TabLayout.MODE_SCROLLABLE
        }
        tabRow = tabLayout
        viewPager = ViewPager2(context).apply {
            layoutParams = LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, 0)
            offscreenPageLimit = 1
            isSaveEnabled = false
        }
        root.addView(tabLayout)
        root.addView(viewPager)
        addView(root)
        setExpansionFraction(0f)
    }

    /** 根据抽屉滑动进度更新分页栏显隐效果。 */
    protected fun setExpansionFraction(fraction: Float) {
        val clamped = fraction.coerceIn(0f, 1f)
        if (clamped <= 0f) {
            tabRow.visibility = View.GONE
        } else {
            tabRow.visibility = View.VISIBLE
            tabRow.alpha = clamped
            tabRow.translationY = (1f - clamped) * -8f * resources.displayMetrics.density
        }
    }

    /**
     * 绑定并监听底部抽屉状态变化。
     *
     * 保留原有参数和 BottomSheetBehavior 配置，避免破坏既有调用方。
     * 监听器仅在本容器 attached 时注册；临时 detach 时解绑但保留绑定目标，
     * 重新 attach 后恢复监听。重复调用会先完整释放旧绑定。
     */
    open fun setupWithBottomSheet(rootView: View, bottomSheet: View, followView: View? = null) {
        clearBottomSheetBinding()

        val behavior = BottomSheetBehavior.from(bottomSheet)
        bottomSheetView = bottomSheet
        bottomSheetBehavior = behavior
        behavior.saveFlags = BottomSheetBehavior.SAVE_NONE
        behavior.isHideable = false
        behavior.isDraggable = true
        behavior.skipCollapsed = false
        behavior.isFitToContents = true

        registeredBottomSheetCallback = object : BottomSheetBehavior.BottomSheetCallback() {
            override fun onStateChanged(bottomSheet: View, newState: Int) {
                when (newState) {
                    BottomSheetBehavior.STATE_COLLAPSED -> setExpansionFraction(0f)
                    BottomSheetBehavior.STATE_EXPANDED -> setExpansionFraction(1f)
                    BottomSheetBehavior.STATE_HIDDEN -> behavior.state = BottomSheetBehavior.STATE_COLLAPSED
                }
            }

            override fun onSlide(bottomSheet: View, slideOffset: Float) {
                setExpansionFraction(slideOffset.coerceIn(0f, 1f))
            }
        }

        initialCollapsePending = true
        if (isAttachedToWindow) {
            registerBottomSheetCallbackIfNeeded()
            scheduleInitialCollapse()
        }
    }

    /** 页面恢复时将抽屉重置到折叠态。 */
    fun onHostResume() {
        bottomSheetBehavior?.state = BottomSheetBehavior.STATE_COLLAPSED
    }

    /** 将标题列表绑定到 TabLayout 与 ViewPager2。 */
    protected fun bindTabs(titles: List<String>) {
        boundTabTitles = titles.toList()
        attachTabMediatorIfPossible()
    }

    private fun attachTabMediatorIfPossible() {
        detachTabMediatorSafely()
        val titles = boundTabTitles ?: return
        if (titles.isEmpty()) {
            tabLayout.removeAllTabs()
            return
        }
        // TabLayoutMediator.attach() requires an adapter. A subclass may install
        // its adapter after this view is reattached, then call bindTabs again.
        if (viewPager.adapter == null) return

        tabMediator = TabLayoutMediator(tabLayout, viewPager) { tab, position ->
            tab.text = titles.getOrNull(position) ?: ("Tab " + (position + 1))
        }.apply { attach() }
    }

    private fun registerBottomSheetCallbackIfNeeded() {
        val behavior = bottomSheetBehavior ?: return
        val callback = registeredBottomSheetCallback ?: return
        if (isBottomSheetCallbackRegistered) return

        behavior.addBottomSheetCallback(callback)
        isBottomSheetCallbackRegistered = true
    }

    private fun unregisterBottomSheetCallback() {
        val behavior = bottomSheetBehavior
        val callback = registeredBottomSheetCallback
        if (isBottomSheetCallbackRegistered && behavior != null && callback != null) {
            behavior.removeBottomSheetCallback(callback)
        }
        isBottomSheetCallbackRegistered = false
    }

    private fun cancelInitialCollapse() {
        val target = bottomSheetView
        val runnable = pendingInitialCollapse
        if (target != null && runnable != null) {
            target.removeCallbacks(runnable)
        }
        pendingInitialCollapse = null
    }

    private fun scheduleInitialCollapse() {
        if (!initialCollapsePending || !isAttachedToWindow) return
        val target = bottomSheetView ?: return
        val behavior = bottomSheetBehavior ?: return

        cancelInitialCollapse()
        val runnable = object : Runnable {
            override fun run() {
                if (pendingInitialCollapse !== this) return
                if (bottomSheetView !== target || bottomSheetBehavior !== behavior || !isAttachedToWindow) {
                    return
                }
                if (!target.isAttachedToWindow) {
                    // The sheet may have detached between posting and execution.
                    // Re-posting while detached queues the task for its next attach.
                    target.post(this)
                    return
                }
                pendingInitialCollapse = null
                behavior.state = BottomSheetBehavior.STATE_COLLAPSED
                initialCollapsePending = false
            }
        }
        pendingInitialCollapse = runnable
        target.post(runnable)
    }

    private fun clearBottomSheetBinding() {
        cancelInitialCollapse()
        unregisterBottomSheetCallback()
        registeredBottomSheetCallback = null
        bottomSheetBehavior = null
        bottomSheetView = null
        initialCollapsePending = false
    }

    private fun detachTabMediatorSafely() {
        val mediator = tabMediator ?: return
        try {
            mediator.detach()
        } catch (_: IllegalStateException) {
            // The ViewPager2 may already have released its adapter during teardown.
        }
        tabMediator = null
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        attachTabMediatorIfPossible()
        registerBottomSheetCallbackIfNeeded()
        scheduleInitialCollapse()
    }

    override fun onDetachedFromWindow() {
        cancelInitialCollapse()
        unregisterBottomSheetCallback()
        detachTabMediatorSafely()
        // Keep the target and callback so a temporary detach/attach cycle can rebind.
        super.onDetachedFromWindow()
    }

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()
}
