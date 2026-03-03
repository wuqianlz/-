package com.example.backgesture

import android.accessibilityservice.AccessibilityService
import android.graphics.PixelFormat
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import kotlin.math.abs

// 通过在屏幕左右边缘添加透明的 Overlay View 来监听滑动手势，并触发返回操作
class EdgeBackAccessibilityService : AccessibilityService() {
    private var windowManager: WindowManager? = null
    private var leftView: View? = null
    private var rightView: View? = null

    // 边缘触摸区的宽度
    private var edgeWidth = 0
    // 触发返回所需的滑动距离
    private var triggerDistance = 0
    // 允许的最大垂直偏移量（超过此值则不视为返回手势）
    private var verticalSlop = 0
    

    // 是否正在追踪当前触摸
    private var tracking = false
    // 当前触摸是否已触发过返回
    private var triggered = false
    // 按下时的原始 X 坐标
    private var downX = 0f
    // 按下时的原始 Y 坐标
    private var downY = 0f
    // 当前处于活动状态的边缘 (-1: 左, 1: 右)
    private var activeSide = 0

    override fun onServiceConnected() {
        super.onServiceConnected()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        
        // 根据屏幕密度计算像素值
        val density = resources.displayMetrics.density
        // 边缘区域宽度 24dp
        edgeWidth = (24 * density).toInt()
        // 滑动 80dp 触发
        triggerDistance = (80 * density).toInt()
        // 垂直偏移限制 120dp
        verticalSlop = (120 * density).toInt()
        
        // 创建并添加边缘视图
        if (leftView == null) {
            leftView = createEdgeView(-1)
        }
        if (rightView == null) {
            rightView = createEdgeView(1)
        }
        addEdgeView(leftView, Gravity.START)
        addEdgeView(rightView, Gravity.END)
    }


     // 将边缘监听视图添加到 WindowManager 中
    private fun addEdgeView(view: View?, gravity: Int) {
        if (view == null || view.parent != null) return
        windowManager?.addView(view, createLayoutParams(gravity))
    }


     // 使用 TYPE_ACCESSIBILITY_OVERLAY 以确保在所有应用之上显示

    private fun createLayoutParams(gravity: Int): WindowManager.LayoutParams {
        return WindowManager.LayoutParams(
            edgeWidth,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT
        ).apply {
            this.gravity = gravity
        }
    }


     // 创建用于监听触摸的透明视图 @param side -1 表示左侧，1 表示右侧
    private fun createEdgeView(side: Int): View {
        val view = View(this)
        view.setOnTouchListener { _, event -> handleTouch(side, event) }
        return view
    }

    /**
     * 处理触摸事件逻辑
     */
    private fun handleTouch(side: Int, event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                tracking = true
                triggered = false
                activeSide = side
                downX = event.rawX
                downY = event.rawY
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                if (!tracking || triggered || activeSide != side) return true
                
                // 计算向内滑动的水平距离
                val deltaX = if (side < 0) event.rawX - downX else downX - event.rawX
                val deltaY = abs(event.rawY - downY)
                
                // 判断是否满足触发条件：水平距离足够且垂直偏移在范围内
                if (deltaX > triggerDistance && deltaY < verticalSlop) {
                    triggered = true
                    tracking = false
                    // 执行全局返回动作
                    performGlobalAction(GLOBAL_ACTION_BACK)
                }
                return true
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                tracking = false
                triggered = false
                activeSide = 0
                return true
            }
        }
        return false
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) = Unit

    override fun onInterrupt() = Unit

    override fun onDestroy() {
        super.onDestroy()
        removeEdgeView(leftView)
        removeEdgeView(rightView)
        leftView = null
        rightView = null
        windowManager = null
    }

    private fun removeEdgeView(view: View?) {
        if (view?.parent != null) {
            windowManager?.removeView(view)
        }
    }
}
